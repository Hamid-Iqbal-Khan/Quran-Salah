package com.hamidiqbal.quransalah.data.repository

import android.content.Context
import com.hamidiqbal.quransalah.data.firebase.FirestoreService
import com.hamidiqbal.quransalah.data.local.MosqueDao
import com.hamidiqbal.quransalah.data.local.MosqueEntity
import com.hamidiqbal.quransalah.data.model.Mosque
import com.hamidiqbal.quransalah.data.model.MosqueStatus
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.map

class MosqueRepository(
    val mosqueDao: MosqueDao,
    private val firestoreService: FirestoreService? = null,
    private val context: Context? = null
) {

    private val prefs = context?.getSharedPreferences("user_mosque_prefs", Context.MODE_PRIVATE)
    private val _defaultMosqueId = MutableStateFlow<Long?>(
        prefs?.getLong("selected_default_mosque_id", -1L)?.takeIf { it != -1L }
    )
    val defaultMosqueId: StateFlow<Long?> = _defaultMosqueId.asStateFlow()

    fun setDefaultMosqueId(id: Long) {
        prefs?.edit()?.putLong("selected_default_mosque_id", id)?.apply()
        _defaultMosqueId.value = id
    }

    val publicMosques: Flow<List<Mosque>> = mosqueDao.getPublicMosques().map { entities ->
        entities.map { it.toDomain() }
    }

    val allMosquesForAdmin: Flow<List<Mosque>> = mosqueDao.getAllMosquesForAdmin().map { entities ->
        entities.map { it.toDomain() }
    }

    val totalMosquesCount: Flow<Int> = mosqueDao.getTotalMosquesCount()
    val pendingMosquesCount: Flow<Int> = mosqueDao.getPendingMosquesCount()

    fun getMosquesByManager(email: String): Flow<List<Mosque>> =
        mosqueDao.getMosquesByManager(email).map { entities ->
            entities.map { it.toDomain() }
        }

    // ---- Community mosques (shared through Firestore, approved by an Admin) ----

    val isCloudAvailable: Boolean
        get() = firestoreService?.isAvailable == true

    suspend fun submitCommunityMosque(mosque: Mosque, userId: String, name: String, contact: String): String? =
        firestoreService?.submitCommunityMosque(mosque, userId, name, contact)
            ?: "Cloud database isn't available."

    suspend fun fetchApprovedCommunityMosques(): List<Mosque> =
        firestoreService?.fetchApprovedCommunityMosques().orEmpty()

    suspend fun fetchPendingCommunityMosques(): List<Mosque> =
        firestoreService?.fetchPendingCommunityMosques().orEmpty()

    suspend fun fetchMyCommunityMosques(userId: String): List<Mosque> =
        firestoreService?.fetchMyCommunityMosques(userId).orEmpty()

    suspend fun reviewCommunityMosque(remoteId: String, approve: Boolean, reason: String = ""): Boolean =
        firestoreService?.reviewCommunityMosque(remoteId, approve, reason) ?: false

    suspend fun getMosqueById(id: Long): Mosque? {
        return mosqueDao.getMosqueById(id)?.toDomain()
    }

    suspend fun submitMosqueByManager(mosque: Mosque): Long {
        val entity = mosque.toEntity(status = "PENDING") // Mosque managers submissions require admin approval
        val id = mosqueDao.insertMosque(entity)
        val saved = mosque.copy(id = id, status = MosqueStatus.PENDING)
        firestoreService?.saveMosqueToCloud(saved)
        return id
    }

    suspend fun updateMosqueByManager(mosque: Mosque) {
        val entity = mosque.toEntity()
        mosqueDao.updateMosque(entity)
        firestoreService?.saveMosqueToCloud(mosque)
    }

    suspend fun approveMosqueByAdmin(id: Long) {
        mosqueDao.updateMosqueStatus(id, status = "APPROVED", reason = "")
        mosqueDao.getMosqueById(id)?.let {
            firestoreService?.saveMosqueToCloud(it.toDomain())
        }
    }

    suspend fun rejectMosqueByAdmin(id: Long, reason: String) {
        mosqueDao.updateMosqueStatus(id, status = "REJECTED", reason = reason)
        mosqueDao.getMosqueById(id)?.let {
            firestoreService?.saveMosqueToCloud(it.toDomain())
        }
    }

    suspend fun toggleVisibility(id: Long, isVisible: Boolean) {
        mosqueDao.toggleMosqueVisibility(id, isVisible)
        mosqueDao.getMosqueById(id)?.let {
            firestoreService?.saveMosqueToCloud(it.toDomain())
        }
    }

    suspend fun deleteMosque(id: Long) {
        mosqueDao.deleteMosqueById(id)
    }

    private fun MosqueEntity.toDomain(): Mosque {
        val st = when (status) {
            "APPROVED" -> MosqueStatus.APPROVED
            "REJECTED" -> MosqueStatus.REJECTED
            else -> MosqueStatus.PENDING
        }
        return Mosque(
            id = id,
            name = name,
            address = address,
            latitude = latitude,
            longitude = longitude,
            mapsUrl = mapsUrl,
            fajrTime = fajrTime,
            dhuhrTime = dhuhrTime,
            asrTime = asrTime,
            maghribTime = maghribTime,
            ishaTime = ishaTime,
            jumuahTime1 = jumuahTime1,
            jumuahTime2 = jumuahTime2,
            contactPhone = contactPhone,
            hasWuduFacility = hasWuduFacility,
            hasWomenPrayerArea = hasWomenPrayerArea,
            hasParking = hasParking,
            hasWheelchairAccess = hasWheelchairAccess,
            status = st,
            managerEmail = managerEmail,
            managerName = managerName,
            isVisible = isVisible,
            rejectionReason = rejectionReason,
            distanceKm = distanceKm
        )
    }

    private fun Mosque.toEntity(status: String = this.status.name): MosqueEntity {
        return MosqueEntity(
            id = id,
            name = name,
            address = address,
            latitude = latitude,
            longitude = longitude,
            mapsUrl = if (mapsUrl.isNotBlank()) mapsUrl else "https://maps.google.com/?q=$latitude,$longitude",
            fajrTime = fajrTime,
            dhuhrTime = dhuhrTime,
            asrTime = asrTime,
            maghribTime = maghribTime,
            ishaTime = ishaTime,
            jumuahTime1 = jumuahTime1,
            jumuahTime2 = jumuahTime2,
            contactPhone = contactPhone,
            hasWuduFacility = hasWuduFacility,
            hasWomenPrayerArea = hasWomenPrayerArea,
            hasParking = hasParking,
            hasWheelchairAccess = hasWheelchairAccess,
            status = status,
            managerEmail = managerEmail,
            managerName = managerName,
            isVisible = isVisible,
            rejectionReason = rejectionReason,
            distanceKm = distanceKm,
            updatedAt = System.currentTimeMillis()
        )
    }
}
