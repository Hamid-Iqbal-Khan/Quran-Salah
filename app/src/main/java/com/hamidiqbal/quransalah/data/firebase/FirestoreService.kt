package com.hamidiqbal.quransalah.data.firebase

import android.content.Context
import android.util.Log
import com.hamidiqbal.quransalah.data.local.BookmarkEntity
import com.hamidiqbal.quransalah.data.local.LastReadEntity
import com.hamidiqbal.quransalah.data.model.Mosque
import com.hamidiqbal.quransalah.data.model.MosqueStatus
import com.google.firebase.FirebaseApp
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.SetOptions
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.tasks.await

class FirestoreService(private val context: Context) {

    /** False when Firebase isn't configured in this build. */
    val isAvailable: Boolean
        get() = firestore != null

    private val firestore: FirebaseFirestore? by lazy {
        try {
            if (FirebaseApp.getApps(context).isNotEmpty()) {
                FirebaseFirestore.getInstance()
            } else {
                null
            }
        } catch (e: Exception) {
            Log.e("FirestoreService", "Firestore init check: ${e.message}")
            null
        }
    }

    // -------------------------------------------------------------
    // USER SYNC: Bookmarks
    // -------------------------------------------------------------
    suspend fun uploadBookmark(userId: String, bookmark: BookmarkEntity): Boolean {
        val db = firestore ?: return false
        return try {
            val docId = "${bookmark.surahNumber}_${bookmark.ayahNumber}"
            val data = hashMapOf(
                "surahNumber" to bookmark.surahNumber,
                "surahName" to bookmark.surahName,
                "ayahNumber" to bookmark.ayahNumber,
                "globalAyahNumber" to bookmark.globalAyahNumber,
                "arabicText" to bookmark.arabicText,
                "translationEnglish" to bookmark.translationEnglish,
                "translationHindi" to bookmark.translationHindi,
                "translationUrdu" to bookmark.translationUrdu,
                "note" to bookmark.note,
                "timestamp" to bookmark.timestamp,
                "userId" to userId
            )
            db.collection("users")
                .document(userId)
                .collection("bookmarks")
                .document(docId)
                .set(data, SetOptions.merge())
                .await()
            true
        } catch (e: Exception) {
            Log.e("FirestoreService", "uploadBookmark error: ${e.message}", e)
            false
        }
    }

    suspend fun deleteBookmark(userId: String, surahNumber: Int, ayahNumber: Int): Boolean {
        val db = firestore ?: return false
        return try {
            val docId = "${surahNumber}_${ayahNumber}"
            db.collection("users")
                .document(userId)
                .collection("bookmarks")
                .document(docId)
                .delete()
                .await()
            true
        } catch (e: Exception) {
            Log.e("FirestoreService", "deleteBookmark error: ${e.message}", e)
            false
        }
    }

    fun observeUserBookmarks(userId: String): Flow<List<BookmarkEntity>> = callbackFlow {
        val db = firestore
        if (db == null || userId.isBlank()) {
            trySend(emptyList())
            awaitClose { }
            return@callbackFlow
        }

        val listener = db.collection("users")
            .document(userId)
            .collection("bookmarks")
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    Log.e("FirestoreService", "observeUserBookmarks snapshot error: ${error.message}")
                    return@addSnapshotListener
                }
                if (snapshot != null) {
                    val list = snapshot.documents.mapNotNull { doc ->
                        try {
                            BookmarkEntity(
                                id = 0,
                                surahNumber = (doc.getLong("surahNumber") ?: 1).toInt(),
                                surahName = doc.getString("surahName") ?: "",
                                ayahNumber = (doc.getLong("ayahNumber") ?: 1).toInt(),
                                globalAyahNumber = (doc.getLong("globalAyahNumber") ?: 1).toInt(),
                                arabicText = doc.getString("arabicText") ?: "",
                                translationEnglish = doc.getString("translationEnglish") ?: "",
                                translationHindi = doc.getString("translationHindi") ?: "",
                                translationUrdu = doc.getString("translationUrdu") ?: "",
                                note = doc.getString("note") ?: "",
                                timestamp = doc.getLong("timestamp") ?: System.currentTimeMillis()
                            )
                        } catch (e: Exception) {
                            null
                        }
                    }
                    trySend(list)
                }
            }

        awaitClose { listener.remove() }
    }

    // -------------------------------------------------------------
    // USER SYNC: Last Read Position
    // -------------------------------------------------------------
    suspend fun saveLastRead(userId: String, lastRead: LastReadEntity): Boolean {
        val db = firestore ?: return false
        return try {
            val data = hashMapOf(
                "surahNumber" to lastRead.surahNumber,
                "surahName" to lastRead.surahName,
                "surahArabicName" to lastRead.surahArabicName,
                "ayahNumber" to lastRead.ayahNumber,
                "juzNumber" to lastRead.juzNumber,
                "previewText" to lastRead.previewText,
                "timestamp" to lastRead.timestamp,
                "userId" to userId
            )
            db.collection("users")
                .document(userId)
                .collection("reading")
                .document("last_read")
                .set(data, SetOptions.merge())
                .await()
            true
        } catch (e: Exception) {
            Log.e("FirestoreService", "saveLastRead error: ${e.message}", e)
            false
        }
    }

    suspend fun getLastRead(userId: String): LastReadEntity? {
        val db = firestore ?: return null
        return try {
            val doc = db.collection("users")
                .document(userId)
                .collection("reading")
                .document("last_read")
                .get()
                .await()

            if (doc.exists()) {
                LastReadEntity(
                    id = 1,
                    surahNumber = (doc.getLong("surahNumber") ?: 1).toInt(),
                    surahName = doc.getString("surahName") ?: "",
                    surahArabicName = doc.getString("surahArabicName") ?: "",
                    ayahNumber = (doc.getLong("ayahNumber") ?: 1).toInt(),
                    juzNumber = (doc.getLong("juzNumber") ?: 1).toInt(),
                    previewText = doc.getString("previewText") ?: "",
                    timestamp = doc.getLong("timestamp") ?: System.currentTimeMillis()
                )
            } else {
                null
            }
        } catch (e: Exception) {
            Log.e("FirestoreService", "getLastRead error: ${e.message}", e)
            null
        }
    }

    // -------------------------------------------------------------
    // USER PROFILE / PREFERENCES
    // -------------------------------------------------------------
    /**
     * Saves the signed-in user's own profile. The "role" field is deliberately NOT written here:
     * roles are granted only by an Admin (see [assignRole]) and protected by Firestore rules.
     */
    suspend fun saveUserProfile(
        userId: String,
        name: String,
        email: String?,
        phone: String?,
        reciter: String
    ): Boolean {
        val db = firestore ?: return false
        return try {
            val data = hashMapOf<String, Any>(
                "name" to name,
                "preferredReciter" to reciter,
                "updatedAt" to System.currentTimeMillis()
            )
            if (!email.isNullOrBlank()) data["email"] = email.lowercase()
            if (!phone.isNullOrBlank()) data["phone"] = phone
            val ref = db.collection("users").document(userId)
            if (!ref.get().await().contains("createdAt")) data["createdAt"] = System.currentTimeMillis()
            ref.set(data, SetOptions.merge()).await()
            true
        } catch (e: Exception) {
            Log.e("FirestoreService", "saveUserProfile error: ${e.message}", e)
            false
        }
    }

    /**
     * Admin only: gives the user with this email or phone number a role
     * (NORMAL_USER or ADMIN). The user must have signed in at least once.
     * Returns null on success, or a message explaining what went wrong.
     */
    suspend fun assignRole(emailOrPhone: String, role: String): String? {
        val db = firestore ?: return "Cloud database isn't available."
        val contact = emailOrPhone.trim()
        if (contact.isBlank()) return "Enter an email or phone number."
        return try {
            val field = if (contact.contains("@")) "email" else "phone"
            val value = if (field == "email") contact.lowercase() else contact
            val match = db.collection("users").whereEqualTo(field, value).limit(1).get().await()
            val doc = match.documents.firstOrNull()
                ?: return "No user found with that $field. They need to sign in to the app once first."
            doc.reference.set(
                hashMapOf("role" to role, "roleUpdatedAt" to System.currentTimeMillis()),
                SetOptions.merge()
            ).await()
            null
        } catch (e: Exception) {
            Log.e("FirestoreService", "assignRole error: ${e.message}", e)
            "Couldn't update the role. Only Admins can do this."
        }
    }

    /** Saves the "Complete your profile" details for the signed-in user (never the role). */
    suspend fun saveProfileDetails(
        userId: String,
        name: String,
        phone: String,
        city: String,
        approxLat: Double?,
        approxLng: Double?
    ): Boolean {
        val db = firestore ?: return false
        return try {
            val data = hashMapOf<String, Any>(
                "phone" to phone,
                "city" to city,
                "profileCompleted" to true,
                "updatedAt" to System.currentTimeMillis()
            )
            if (name.isNotBlank()) data["name"] = name
            if (approxLat != null && approxLng != null) {
                data["approxLat"] = approxLat
                data["approxLng"] = approxLng
            }
            db.collection("users").document(userId).set(data, SetOptions.merge()).await()
            true
        } catch (e: Exception) {
            Log.e("FirestoreService", "saveProfileDetails error: ${e.message}", e)
            false
        }
    }

    /** Admin only (enforced by rules): everyone who has signed up, with their profile fields. */
    suspend fun fetchUsers(limit: Long = 500): List<Pair<String, Map<String, Any>>> {
        val db = firestore ?: return emptyList()
        return try {
            db.collection("users").limit(limit).get().await().documents.mapNotNull { d -> d.data?.let { d.id to it } }
        } catch (e: Exception) {
            Log.e("FirestoreService", "fetchUsers error: ${e.message}", e)
            emptyList()
        }
    }

    /** Removes the user's profile (name, email, phone, city, location). */
    suspend fun deleteUserProfile(userId: String): Boolean {
        val db = firestore ?: return false
        return try {
            db.collection("users").document(userId).delete().await()
            true
        } catch (e: Exception) {
            Log.e("FirestoreService", "deleteUserProfile error: ${e.message}", e)
            false
        }
    }

    suspend fun getUserProfile(userId: String): Map<String, Any>? {
        val db = firestore ?: return null
        return try {
            val doc = db.collection("users").document(userId).get().await()
            if (doc.exists()) doc.data else null
        } catch (e: Exception) {
            Log.e("FirestoreService", "getUserProfile error: ${e.message}", e)
            null
        }
    }

    // -------------------------------------------------------------
    // MOSQUE REPOSITORY CLOUD SYNC
    // -------------------------------------------------------------
    suspend fun saveMosqueToCloud(mosque: Mosque): Boolean {
        val db = firestore ?: return false
        return try {
            val docId = if (mosque.id > 0) mosque.id.toString() else "mosque_${System.currentTimeMillis()}"
            val data = hashMapOf(
                "name" to mosque.name,
                "address" to mosque.address,
                "latitude" to mosque.latitude,
                "longitude" to mosque.longitude,
                "mapsUrl" to mosque.mapsUrl,
                "fajrTime" to mosque.fajrTime,
                "dhuhrTime" to mosque.dhuhrTime,
                "asrTime" to mosque.asrTime,
                "maghribTime" to mosque.maghribTime,
                "ishaTime" to mosque.ishaTime,
                "jumuahTime1" to mosque.jumuahTime1,
                "jumuahTime2" to mosque.jumuahTime2,
                "contactPhone" to mosque.contactPhone,
                "hasWuduFacility" to mosque.hasWuduFacility,
                "hasWomenPrayerArea" to mosque.hasWomenPrayerArea,
                "hasParking" to mosque.hasParking,
                "hasWheelchairAccess" to mosque.hasWheelchairAccess,
                "status" to mosque.status.name,
                "managerEmail" to mosque.managerEmail,
                "managerName" to mosque.managerName,
                "isVisible" to mosque.isVisible,
                "updatedAt" to System.currentTimeMillis()
            )
            db.collection("mosques").document(docId).set(data, SetOptions.merge()).await()
            true
        } catch (e: Exception) {
            Log.e("FirestoreService", "saveMosqueToCloud error: ${e.message}", e)
            false
        }
    }

    // ------------------------------------------------------------------
    // Community mosques (added by any signed-in user, approved by an Admin)
    // ------------------------------------------------------------------

    private fun mosqueToMap(m: Mosque): HashMap<String, Any> = hashMapOf(
        "name" to m.name,
        "address" to m.address,
        "latitude" to m.latitude,
        "longitude" to m.longitude,
        "mapsUrl" to "https://maps.google.com/?q=${m.latitude},${m.longitude}",
        "fajrTime" to m.fajrTime,
        "dhuhrTime" to m.dhuhrTime,
        "asrTime" to m.asrTime,
        "maghribTime" to m.maghribTime,
        "ishaTime" to m.ishaTime,
        "jumuahTime1" to m.jumuahTime1,
        "contactPhone" to m.contactPhone,
        "hasWomenPrayerArea" to m.hasWomenPrayerArea,
        "hasParking" to m.hasParking,
        "hasWheelchairAccess" to m.hasWheelchairAccess
    )

    private fun docToMosque(doc: com.google.firebase.firestore.DocumentSnapshot): Mosque? {
        val name = doc.getString("name") ?: return null
        val lat = doc.getDouble("latitude") ?: return null
        val lon = doc.getDouble("longitude") ?: return null
        val status = when (doc.getString("status")) {
            "APPROVED" -> MosqueStatus.APPROVED
            "REJECTED" -> MosqueStatus.REJECTED
            else -> MosqueStatus.PENDING
        }
        return Mosque(
            // Stable negative id so community mosques never clash with locally cached ones
            id = -((doc.id.hashCode().toLong() and 0x7fffffffL) + 1L),
            name = name,
            address = doc.getString("address").orEmpty(),
            latitude = lat,
            longitude = lon,
            mapsUrl = doc.getString("mapsUrl").orEmpty(),
            fajrTime = doc.getString("fajrTime").orEmpty(),
            dhuhrTime = doc.getString("dhuhrTime").orEmpty(),
            asrTime = doc.getString("asrTime").orEmpty(),
            maghribTime = doc.getString("maghribTime").orEmpty(),
            ishaTime = doc.getString("ishaTime").orEmpty(),
            jumuahTime1 = doc.getString("jumuahTime1").orEmpty(),
            jumuahTime2 = "",
            contactPhone = doc.getString("contactPhone").orEmpty(),
            hasWuduFacility = true,
            hasWomenPrayerArea = doc.getBoolean("hasWomenPrayerArea") ?: false,
            hasParking = doc.getBoolean("hasParking") ?: false,
            hasWheelchairAccess = doc.getBoolean("hasWheelchairAccess") ?: false,
            status = status,
            managerEmail = doc.getString("submittedByContact").orEmpty(),
            managerName = doc.getString("submittedByName").orEmpty(),
            isVisible = true,
            rejectionReason = doc.getString("rejectionReason").orEmpty(),
            distanceKm = 0.0,
            remoteId = doc.id
        )
    }

    /** Any signed-in user: submit a mosque (with optional jamaat times) for Admin approval. */
    suspend fun submitCommunityMosque(
        mosque: Mosque,
        userId: String,
        submitterName: String,
        submitterContact: String
    ): String? {
        val db = firestore ?: return "Cloud database isn't available."
        return try {
            val data = mosqueToMap(mosque)
            data["status"] = "PENDING"
            data["submittedByUid"] = userId
            data["submittedByName"] = submitterName
            data["submittedByContact"] = submitterContact
            data["submittedAt"] = System.currentTimeMillis()
            db.collection(COMMUNITY_MOSQUES).add(data).await()
            null
        } catch (e: Exception) {
            Log.e("FirestoreService", "submitCommunityMosque error: ${e.message}", e)
            "Couldn't send the mosque. Check your internet connection and try again."
        }
    }

    /** Approved community mosques (everyone). Filtered by distance on the phone. */
    suspend fun fetchApprovedCommunityMosques(): List<Mosque> {
        val db = firestore ?: return emptyList()
        return try {
            db.collection(COMMUNITY_MOSQUES)
                .whereEqualTo("status", "APPROVED")
                .limit(1000)
                .get().await()
                .documents.mapNotNull { docToMosque(it) }
        } catch (e: Exception) {
            Log.e("FirestoreService", "fetchApprovedCommunityMosques error: ${e.message}", e)
            emptyList()
        }
    }

    /** Admin: submissions waiting for review (newest first). */
    suspend fun fetchPendingCommunityMosques(): List<Mosque> {
        val db = firestore ?: return emptyList()
        return try {
            db.collection(COMMUNITY_MOSQUES)
                .whereEqualTo("status", "PENDING")
                .limit(200)
                .get().await()
                .documents
                .sortedByDescending { it.getLong("submittedAt") ?: 0L }
                .mapNotNull { docToMosque(it) }
        } catch (e: Exception) {
            Log.e("FirestoreService", "fetchPendingCommunityMosques error: ${e.message}", e)
            emptyList()
        }
    }

    /** The signed-in user's own submissions, so they can see their review status. */
    suspend fun fetchMyCommunityMosques(userId: String): List<Mosque> {
        val db = firestore ?: return emptyList()
        return try {
            db.collection(COMMUNITY_MOSQUES)
                .whereEqualTo("submittedByUid", userId)
                .get().await()
                .documents
                .sortedByDescending { it.getLong("submittedAt") ?: 0L }
                .mapNotNull { docToMosque(it) }
        } catch (e: Exception) {
            Log.e("FirestoreService", "fetchMyCommunityMosques error: ${e.message}", e)
            emptyList()
        }
    }

    /** Admin: approve or reject a submission. */
    suspend fun reviewCommunityMosque(remoteId: String, approve: Boolean, reason: String = ""): Boolean {
        val db = firestore ?: return false
        return try {
            db.collection(COMMUNITY_MOSQUES).document(remoteId).set(
                hashMapOf(
                    "status" to if (approve) "APPROVED" else "REJECTED",
                    "rejectionReason" to reason,
                    "reviewedAt" to System.currentTimeMillis()
                ),
                SetOptions.merge()
            ).await()
            true
        } catch (e: Exception) {
            Log.e("FirestoreService", "reviewCommunityMosque error: ${e.message}", e)
            false
        }
    }

    private companion object {
        const val COMMUNITY_MOSQUES = "community_mosques"
    }
}
