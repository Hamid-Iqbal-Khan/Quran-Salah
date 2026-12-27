package com.hamidiqbal.quransalah.data.shop

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import android.util.Base64
import android.util.Log
import com.google.firebase.FirebaseApp
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withContext
import java.io.ByteArrayOutputStream
import java.io.File

/**
 * Shop products, kept in the cloud (Firestore collection "shop_products") and edited by Admins in the app.
 * Until the first product is added, the built-in sample catalogue is shown.
 *
 * Photos picked from the phone are shrunk to a JPEG of at most ~450 KB and stored in "shop_media"
 * (no paid storage needed); products refer to them as "media:<id>". Photo links (https://...) also work.
 * Videos are links (YouTube, Instagram, Drive...) because video files are too large for the database.
 */
object ShopStore {
    private const val TAG = "ShopStore"
    private const val PRODUCTS = "shop_products"
    private const val MEDIA = "shop_media"
    const val MEDIA_PREFIX = "media:"

    private var appContext: Context? = null

    private val db: FirebaseFirestore?
        get() = appContext?.let { ctx ->
            runCatching { if (FirebaseApp.getApps(ctx).isNotEmpty()) FirebaseFirestore.getInstance() else null }.getOrNull()
        }

    val isCloudAvailable: Boolean get() = db != null

    private val _cloudProducts = MutableStateFlow<List<ShopProduct>?>(null)

    /** What shoppers see: cloud products once there are any, otherwise the samples. */
    private val _products = MutableStateFlow(ShopCatalog.products)
    val products: StateFlow<List<ShopProduct>> = _products.asStateFlow()

    private val _usingSamples = MutableStateFlow(true)
    val usingSamples: StateFlow<Boolean> = _usingSamples.asStateFlow()

    private val _loading = MutableStateFlow(false)
    val loading: StateFlow<Boolean> = _loading.asStateFlow()

    fun init(context: Context) {
        appContext = context.applicationContext
    }

    fun product(id: String): ShopProduct? = _products.value.firstOrNull { it.id == id }
    fun productsIn(categoryId: String) = _products.value.filter { it.categoryId == categoryId }
    val offers: List<ShopProduct> get() = _products.value.filter { it.isOnOffer }.sortedByDescending { it.discountPercent }

    /** Loads products from the cloud. [includeHidden] = Admin view (hidden items too). */
    suspend fun refresh(includeHidden: Boolean = false) {
        val database = db ?: return
        _loading.value = true
        try {
            val snap = database.collection(PRODUCTS).orderBy("createdAt", Query.Direction.DESCENDING).get().await()
            val list = snap.documents.mapNotNull { d ->
                runCatching {
                    @Suppress("UNCHECKED_CAST")
                    ShopProduct(
                        id = d.id,
                        categoryId = d.getString("categoryId").orEmpty(),
                        type = d.getString("type").orEmpty(),
                        name = d.getString("name").orEmpty(),
                        description = d.getString("description").orEmpty(),
                        price = (d.getLong("price") ?: 0L).toInt(),
                        mrp = (d.getLong("mrp") ?: 0L).toInt(),
                        imageUrl = (d.get("images") as? List<String>)?.firstOrNull().orEmpty(),
                        extraImages = (d.get("images") as? List<String>)?.drop(1).orEmpty(),
                        sizes = (d.get("sizes") as? List<String>).orEmpty(),
                        inStock = d.getBoolean("inStock") ?: true,
                        videoUrl = d.getString("videoUrl").orEmpty(),
                        storeUrl = d.getString("storeUrl").orEmpty(),
                        hidden = d.getBoolean("hidden") ?: false,
                        fromCloud = true,
                        outletIds = (d.get("availableAt") as? List<String>).orEmpty()
                    )
                }.getOrNull()
            }.filter { it.name.isNotBlank() }
            _cloudProducts.value = list
            val visible = if (includeHidden) list else list.filterNot { it.hidden }
            if (list.isNotEmpty()) {
                _products.value = visible
                _usingSamples.value = false
            } else {
                _products.value = ShopCatalog.products
                _usingSamples.value = true
            }
        } catch (e: Exception) {
            Log.w(TAG, "load products: ${e.message}")
        } finally {
            _loading.value = false
        }
    }

    /** Admin: create or update a product. Returns an error message, or null when saved. */
    suspend fun save(p: ShopProduct): String? {
        val database = db ?: return "Cloud isn't set up in this build."
        return try {
            val data = hashMapOf<String, Any>(
                "categoryId" to p.categoryId,
                "type" to p.type,
                "name" to p.name,
                "description" to p.description,
                "price" to p.price,
                "mrp" to p.mrp,
                "images" to p.images,
                "sizes" to p.sizes,
                "inStock" to p.inStock,
                "videoUrl" to p.videoUrl,
                "storeUrl" to p.storeUrl,
                "hidden" to p.hidden,
                "availableAt" to p.outletIds,
                "updatedAt" to FieldValue.serverTimestamp()
            )
            if (p.fromCloud && p.id.isNotBlank()) {
                database.collection(PRODUCTS).document(p.id).update(data as Map<String, Any>).await()
            } else {
                data["createdAt"] = FieldValue.serverTimestamp()
                database.collection(PRODUCTS).add(data).await()
            }
            refresh(includeHidden = true)
            null
        } catch (e: Exception) {
            Log.w(TAG, "save product: ${e.message}")
            "Couldn't save: ${e.message ?: "check your connection"}"
        }
    }

    /** Admin: delete a product and its uploaded photos. */
    suspend fun delete(p: ShopProduct): String? {
        val database = db ?: return "Cloud isn't set up in this build."
        if (!p.fromCloud) return "Sample items can't be deleted; they disappear once you add your own products."
        return try {
            database.collection(PRODUCTS).document(p.id).delete().await()
            p.images.filter { it.startsWith(MEDIA_PREFIX) }.forEach { ref ->
                runCatching { database.collection(MEDIA).document(ref.removePrefix(MEDIA_PREFIX)).delete().await() }
            }
            refresh(includeHidden = true)
            null
        } catch (e: Exception) {
            "Couldn't delete: ${e.message ?: "check your connection"}"
        }
    }

    // ---------------- Physical stores (shop_outlets) ----------------

    private const val OUTLETS = "shop_outlets"

    private val _outlets = MutableStateFlow<List<ShopOutlet>>(emptyList())
    val outlets: StateFlow<List<ShopOutlet>> = _outlets.asStateFlow()

    fun outlet(id: String) = _outlets.value.firstOrNull { it.id == id }

    suspend fun refreshOutlets() {
        val database = db ?: return
        try {
            _outlets.value = database.collection(OUTLETS).get().await().documents.mapNotNull { d ->
                val lat = d.getDouble("latitude") ?: return@mapNotNull null
                val lng = d.getDouble("longitude") ?: return@mapNotNull null
                ShopOutlet(
                    id = d.id,
                    name = d.getString("name").orEmpty(),
                    address = d.getString("address").orEmpty(),
                    latitude = lat,
                    longitude = lng,
                    phone = d.getString("phone").orEmpty(),
                    hours = d.getString("hours").orEmpty()
                )
            }.filter { it.name.isNotBlank() }
        } catch (e: Exception) {
            Log.w(TAG, "load stores: ${e.message}")
        }
    }

    /** Admin: create or update a store. Returns an error message, or null when saved. */
    suspend fun saveOutlet(o: ShopOutlet): String? {
        val database = db ?: return "Cloud isn't set up in this build."
        return try {
            val data = hashMapOf<String, Any>(
                "name" to o.name,
                "address" to o.address,
                "latitude" to o.latitude,
                "longitude" to o.longitude,
                "phone" to o.phone,
                "hours" to o.hours,
                "updatedAt" to FieldValue.serverTimestamp()
            )
            if (o.id.isBlank()) database.collection(OUTLETS).add(data).await()
            else database.collection(OUTLETS).document(o.id).set(data).await()
            refreshOutlets()
            null
        } catch (e: Exception) {
            "Couldn't save: ${e.message ?: "check your connection"}"
        }
    }

    suspend fun deleteOutlet(o: ShopOutlet): String? {
        val database = db ?: return "Cloud isn't set up in this build."
        return try {
            database.collection(OUTLETS).document(o.id).delete().await()
            refreshOutlets()
            null
        } catch (e: Exception) {
            "Couldn't delete: ${e.message ?: "check your connection"}"
        }
    }

    /** Admin: shrinks a photo from the phone and stores it. Returns "media:<id>", or null on failure. */
    suspend fun uploadPhoto(uri: Uri): String? = withContext(Dispatchers.IO) {
        val ctx = appContext ?: return@withContext null
        val database = db ?: return@withContext null
        try {
            val jpeg = compress(ctx, uri) ?: return@withContext null
            val ref = database.collection(MEDIA).add(
                hashMapOf(
                    "data" to Base64.encodeToString(jpeg, Base64.NO_WRAP),
                    "createdAt" to FieldValue.serverTimestamp()
                )
            ).await()
            // Keep a local copy so it shows straight away
            File(cacheDir(ctx), "${ref.id}.jpg").writeBytes(jpeg)
            MEDIA_PREFIX + ref.id
        } catch (e: Exception) {
            Log.w(TAG, "upload photo: ${e.message}")
            null
        }
    }

    /** Returns a local file for a "media:<id>" photo, downloading it once. */
    suspend fun mediaFile(ref: String): File? = withContext(Dispatchers.IO) {
        val ctx = appContext ?: return@withContext null
        val id = ref.removePrefix(MEDIA_PREFIX)
        val file = File(cacheDir(ctx), "$id.jpg")
        if (file.exists() && file.length() > 0) return@withContext file
        val database = db ?: return@withContext null
        try {
            val b64 = database.collection(MEDIA).document(id).get().await().getString("data") ?: return@withContext null
            file.writeBytes(Base64.decode(b64, Base64.DEFAULT))
            file
        } catch (e: Exception) {
            null
        }
    }

    private fun cacheDir(ctx: Context) = File(ctx.cacheDir, "shop_media").apply { mkdirs() }

    private fun compress(ctx: Context, uri: Uri): ByteArray? {
        val bmp = decodeUpright(ctx, uri) ?: return null
        var quality = 82
        var bytes: ByteArray
        do {
            val out = ByteArrayOutputStream()
            bmp.compress(Bitmap.CompressFormat.JPEG, quality, out)
            bytes = out.toByteArray()
            quality -= 10
        } while (bytes.size > 450_000 && quality > 30)
        return bytes
    }

    /** Decodes at most 1080 px on the long side; on Android 9+ the photo is turned upright from its EXIF data. */
    private fun decodeUpright(ctx: Context, uri: Uri): Bitmap? {
        if (android.os.Build.VERSION.SDK_INT >= 28) {
            return runCatching {
                val source = android.graphics.ImageDecoder.createSource(ctx.contentResolver, uri)
                android.graphics.ImageDecoder.decodeBitmap(source) { decoder, info, _ ->
                    val w = info.size.width
                    val h = info.size.height
                    val scale = minOf(1f, 1080f / maxOf(w, h))
                    decoder.setTargetSize((w * scale).toInt().coerceAtLeast(1), (h * scale).toInt().coerceAtLeast(1))
                    decoder.allocator = android.graphics.ImageDecoder.ALLOCATOR_SOFTWARE
                }
            }.getOrNull()
        }
        val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
        ctx.contentResolver.openInputStream(uri)?.use { BitmapFactory.decodeStream(it, null, bounds) }
        if (bounds.outWidth <= 0) return null
        var sample = 1
        while (bounds.outWidth / (sample * 2) >= 1080 || bounds.outHeight / (sample * 2) >= 1080) sample *= 2
        val decoded = ctx.contentResolver.openInputStream(uri)?.use {
            BitmapFactory.decodeStream(it, null, BitmapFactory.Options().apply { inSampleSize = sample })
        } ?: return null
        val scale = minOf(1f, 1080f / maxOf(decoded.width, decoded.height))
        return if (scale < 1f) {
            Bitmap.createScaledBitmap(decoded, (decoded.width * scale).toInt(), (decoded.height * scale).toInt(), true)
        } else decoded
    }
}
