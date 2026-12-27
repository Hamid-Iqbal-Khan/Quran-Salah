package com.hamidiqbal.quransalah.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "bookmarks")
data class BookmarkEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val surahNumber: Int,
    val surahName: String,
    val ayahNumber: Int,
    val globalAyahNumber: Int,
    val arabicText: String,
    val translationEnglish: String,
    val translationHindi: String,
    val translationUrdu: String,
    val note: String = "",
    val timestamp: Long = System.currentTimeMillis()
)

@Entity(tableName = "last_read")
data class LastReadEntity(
    @PrimaryKey
    val id: Int = 1,
    val surahNumber: Int,
    val surahName: String,
    val surahArabicName: String,
    val ayahNumber: Int,
    val juzNumber: Int,
    val previewText: String,
    val timestamp: Long = System.currentTimeMillis()
)

@Entity(tableName = "reading_history")
data class ReadingHistoryEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val surahNumber: Int,
    val surahName: String,
    val ayahNumber: Int,
    val timestamp: Long = System.currentTimeMillis()
)

@Entity(tableName = "mosques")
data class MosqueEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val name: String,
    val address: String,
    val latitude: Double,
    val longitude: Double,
    val mapsUrl: String,
    val fajrTime: String,
    val dhuhrTime: String,
    val asrTime: String,
    val maghribTime: String,
    val ishaTime: String,
    val jumuahTime1: String,
    val jumuahTime2: String,
    val contactPhone: String,
    val hasWuduFacility: Boolean,
    val hasWomenPrayerArea: Boolean,
    val hasParking: Boolean,
    val hasWheelchairAccess: Boolean,
    val status: String, // "APPROVED", "PENDING", "REJECTED"
    val managerEmail: String,
    val managerName: String,
    val isVisible: Boolean,
    val rejectionReason: String = "",
    val distanceKm: Double = 1.0,
    val updatedAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "salah_records")
data class SalahRecordEntity(
    @PrimaryKey
    val dateString: String, // Format "yyyy-MM-dd", e.g. "2026-09-27"
    val fajr: Boolean = false,
    val dhuhr: Boolean = false,
    val asr: Boolean = false,
    val maghrib: Boolean = false,
    val isha: Boolean = false,
    val updatedAt: Long = System.currentTimeMillis()
) {
    val completedCount: Int
        get() = listOf(fajr, dhuhr, asr, maghrib, isha).count { it }

    val isAllCompleted: Boolean
        get() = completedCount == 5
}
