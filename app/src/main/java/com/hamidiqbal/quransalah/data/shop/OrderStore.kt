package com.hamidiqbal.quransalah.data.shop

import android.content.Context
import android.util.Log
import com.google.firebase.FirebaseApp
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query
import kotlinx.coroutines.tasks.await

/** Status of an order, in the order it normally moves. */
enum class OrderStatus(val label: String) {
    PLACED("Placed"),
    CONFIRMED("Confirmed"),
    READY("Ready / out for delivery"),
    DELIVERED("Completed"),
    CANCELLED("Cancelled");

    companion object {
        fun of(s: String?) = values().firstOrNull { it.name == s } ?: PLACED
    }
}

data class OrderItem(
    val productId: String,
    val name: String,
    val price: Int,
    val quantity: Int,
    val size: String,
    val image: String
) {
    val total get() = price * quantity
}

data class ShopOrder(
    val id: String = "",
    val uid: String,
    val customerName: String,
    val phone: String,
    val email: String,
    val items: List<OrderItem>,
    val subtotal: Int,
    /** "DELIVERY" or "PICKUP". */
    val fulfilment: String,
    val address: String = "",
    val outletId: String = "",
    val outletName: String = "",
    val note: String = "",
    /** "COD" (cash on delivery) or "PAY_AT_STORE". */
    val payment: String,
    val status: OrderStatus = OrderStatus.PLACED,
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = createdAt,
    val cancelReason: String = ""
) {
    /** Short code shown to the customer and the shop, e.g. "QS-4F7K2A". */
    val code: String get() = "QS-" + id.take(6).uppercase()
}

/**
 * Orders are the only shopping data the app keeps in its own Firebase (collection "orders").
 * Customers see their own orders; Admins see all and update the status.
 */
object OrderStore {
    private const val TAG = "OrderStore"
    private const val ORDERS = "orders"
    private var appContext: Context? = null

    fun init(context: Context) {
        appContext = context.applicationContext
    }

    private val db: FirebaseFirestore?
        get() = appContext?.let { ctx ->
            runCatching { if (FirebaseApp.getApps(ctx).isNotEmpty()) FirebaseFirestore.getInstance() else null }.getOrNull()
        }

    /** Returns the new order (with id), or throws with a readable message. */
    suspend fun place(order: ShopOrder): ShopOrder {
        val database = db ?: throw IllegalStateException("Ordering isn't available in this version.")
        val data = hashMapOf<String, Any>(
            "uid" to order.uid,
            "customerName" to order.customerName,
            "phone" to order.phone,
            "email" to order.email,
            "items" to order.items.map {
                mapOf(
                    "productId" to it.productId, "name" to it.name, "price" to it.price,
                    "quantity" to it.quantity, "size" to it.size, "image" to it.image
                )
            },
            "subtotal" to order.subtotal,
            "fulfilment" to order.fulfilment,
            "address" to order.address,
            "outletId" to order.outletId,
            "outletName" to order.outletName,
            "note" to order.note,
            "payment" to order.payment,
            "status" to OrderStatus.PLACED.name,
            "createdAt" to order.createdAt,
            "updatedAt" to order.createdAt
        )
        return try {
            val ref = database.collection(ORDERS).add(data).await()
            order.copy(id = ref.id)
        } catch (e: Exception) {
            Log.w(TAG, "place order: ${e.message}")
            throw IllegalStateException("Couldn't place the order. Check your internet connection and try again.")
        }
    }

    suspend fun myOrders(uid: String): List<ShopOrder> {
        val database = db ?: return emptyList()
        return try {
            database.collection(ORDERS).whereEqualTo("uid", uid).get().await()
                .documents.mapNotNull { toOrder(it) }.sortedByDescending { it.createdAt }
        } catch (e: Exception) {
            Log.w(TAG, "my orders: ${e.message}")
            emptyList()
        }
    }

    /** Admin: latest orders from everyone. */
    suspend fun allOrders(limit: Long = 300): List<ShopOrder> {
        val database = db ?: return emptyList()
        return try {
            database.collection(ORDERS).orderBy("createdAt", Query.Direction.DESCENDING).limit(limit).get().await()
                .documents.mapNotNull { toOrder(it) }
        } catch (e: Exception) {
            Log.w(TAG, "all orders: ${e.message}")
            emptyList()
        }
    }

    /** Admin: move an order to a new status. Customer: only PLACED → CANCELLED. */
    suspend fun setStatus(orderId: String, status: OrderStatus, reason: String = ""): String? {
        val database = db ?: return "Not available."
        return try {
            val upd = hashMapOf<String, Any>("status" to status.name, "updatedAt" to System.currentTimeMillis())
            if (status == OrderStatus.CANCELLED && reason.isNotBlank()) upd["cancelReason"] = reason
            database.collection(ORDERS).document(orderId).update(upd).await()
            null
        } catch (e: Exception) {
            Log.w(TAG, "set status: ${e.message}")
            "Couldn't update the order. Check your connection."
        }
    }

    @Suppress("UNCHECKED_CAST")
    private fun toOrder(d: com.google.firebase.firestore.DocumentSnapshot): ShopOrder? = runCatching {
        val items = (d.get("items") as? List<Map<String, Any?>>).orEmpty().map { m ->
            OrderItem(
                productId = m["productId"] as? String ?: "",
                name = m["name"] as? String ?: "",
                price = (m["price"] as? Number)?.toInt() ?: 0,
                quantity = (m["quantity"] as? Number)?.toInt() ?: 1,
                size = m["size"] as? String ?: "",
                image = m["image"] as? String ?: ""
            )
        }
        ShopOrder(
            id = d.id,
            uid = d.getString("uid").orEmpty(),
            customerName = d.getString("customerName").orEmpty(),
            phone = d.getString("phone").orEmpty(),
            email = d.getString("email").orEmpty(),
            items = items,
            subtotal = (d.getLong("subtotal") ?: 0L).toInt(),
            fulfilment = d.getString("fulfilment") ?: "DELIVERY",
            address = d.getString("address").orEmpty(),
            outletId = d.getString("outletId").orEmpty(),
            outletName = d.getString("outletName").orEmpty(),
            note = d.getString("note").orEmpty(),
            payment = d.getString("payment") ?: "COD",
            status = OrderStatus.of(d.getString("status")),
            createdAt = d.getLong("createdAt") ?: 0L,
            updatedAt = d.getLong("updatedAt") ?: 0L,
            cancelReason = d.getString("cancelReason").orEmpty()
        )
    }.getOrNull()
}
