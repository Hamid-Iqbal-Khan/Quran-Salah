package com.example.data.firebase

import android.content.Context
import android.util.Log
import com.example.data.local.BookmarkEntity
import com.example.data.local.LastReadEntity
import com.example.data.model.Mosque
import com.google.firebase.FirebaseApp
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.SetOptions
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.tasks.await

class FirestoreService(private val context: Context) {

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

    val isAvailable: Boolean
        get() = firestore != null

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
            db.collection("users")
                .document(userId)
                .set(data, SetOptions.merge())
                .await()
            true
        } catch (e: Exception) {
            Log.e("FirestoreService", "saveUserProfile error: ${e.message}", e)
            false
        }
    }

    /**
     * Admin only: gives the user with this email or phone number a role
     * (NORMAL_USER, MOSQUE_MANAGER or ADMIN). The user must have signed in at least once.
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
}
