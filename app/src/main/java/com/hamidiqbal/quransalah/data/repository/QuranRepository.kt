package com.hamidiqbal.quransalah.data.repository

import com.hamidiqbal.quransalah.data.firebase.FirestoreService
import com.hamidiqbal.quransalah.data.local.BookmarkDao
import com.hamidiqbal.quransalah.data.local.BookmarkEntity
import com.hamidiqbal.quransalah.data.local.LastReadDao
import com.hamidiqbal.quransalah.data.local.LastReadEntity
import com.hamidiqbal.quransalah.data.local.ReadingHistoryDao
import com.hamidiqbal.quransalah.data.local.ReadingHistoryEntity
import com.hamidiqbal.quransalah.data.model.Ayah
import com.hamidiqbal.quransalah.data.model.JuzInfo
import com.hamidiqbal.quransalah.data.model.SurahInfo
import com.hamidiqbal.quransalah.data.quran.JuzMetadata
import com.hamidiqbal.quransalah.data.quran.QuranDataProvider
import com.hamidiqbal.quransalah.data.quran.QuranMetadata
import kotlinx.coroutines.flow.Flow

class QuranRepository(
    private val bookmarkDao: BookmarkDao,
    private val lastReadDao: LastReadDao,
    private val readingHistoryDao: ReadingHistoryDao,
    private val firestoreService: FirestoreService? = null
) {
    val allBookmarks: Flow<List<BookmarkEntity>> = bookmarkDao.getAllBookmarks()
    val lastRead: Flow<LastReadEntity?> = lastReadDao.getLastRead()
    val readingHistory: Flow<List<ReadingHistoryEntity>> = readingHistoryDao.getRecentHistory()

    fun getAllSurahs(): List<SurahInfo> = QuranMetadata.surahs

    fun getSurah(surahNumber: Int): SurahInfo = QuranMetadata.getSurah(surahNumber)

    fun getAllJuz(): List<JuzInfo> = JuzMetadata.juzList

    fun getJuz(juzNumber: Int): JuzInfo = JuzMetadata.getJuz(juzNumber)

    suspend fun getAyahsForSurah(surahNumber: Int): List<Ayah> {
        return QuranDataProvider.getAyahsForSurah(surahNumber)
    }

    suspend fun getAyahsForJuz(juzNumber: Int): List<Ayah> {
        return QuranDataProvider.getAyahsForJuz(juzNumber)
    }

    suspend fun searchQuran(query: String): List<Ayah> {
        return QuranDataProvider.searchQuran(query)
    }

    fun isBookmarked(surahNumber: Int, ayahNumber: Int): Flow<Boolean> {
        return bookmarkDao.isBookmarked(surahNumber, ayahNumber)
    }

    suspend fun toggleBookmark(ayah: Ayah, surahName: String, note: String = "", currentUserId: String? = null): Boolean {
        val existing = bookmarkDao.getBookmark(ayah.surahNumber, ayah.numberInSurah)
        return if (existing != null) {
            bookmarkDao.deleteBookmark(ayah.surahNumber, ayah.numberInSurah)
            if (!currentUserId.isNullOrBlank()) {
                firestoreService?.deleteBookmark(currentUserId, ayah.surahNumber, ayah.numberInSurah)
            }
            false
        } else {
            val entity = BookmarkEntity(
                surahNumber = ayah.surahNumber,
                surahName = surahName,
                ayahNumber = ayah.numberInSurah,
                globalAyahNumber = ayah.globalNumber,
                arabicText = ayah.arabicText,
                translationEnglish = ayah.translationEnglish,
                translationHindi = ayah.translationHindi,
                translationUrdu = ayah.translationUrdu,
                note = note
            )
            bookmarkDao.insertBookmark(entity)
            if (!currentUserId.isNullOrBlank()) {
                firestoreService?.uploadBookmark(currentUserId, entity)
            }
            true
        }
    }

    suspend fun removeBookmark(bookmark: BookmarkEntity, currentUserId: String? = null) {
        bookmarkDao.deleteBookmark(bookmark)
        if (!currentUserId.isNullOrBlank()) {
            firestoreService?.deleteBookmark(currentUserId, bookmark.surahNumber, bookmark.ayahNumber)
        }
    }

    suspend fun saveLastRead(
        surahNumber: Int,
        surahName: String,
        surahArabicName: String,
        ayahNumber: Int,
        juzNumber: Int,
        previewText: String,
        currentUserId: String? = null
    ) {
        val entity = LastReadEntity(
            id = 1,
            surahNumber = surahNumber,
            surahName = surahName,
            surahArabicName = surahArabicName,
            ayahNumber = ayahNumber,
            juzNumber = juzNumber,
            previewText = previewText,
            timestamp = System.currentTimeMillis()
        )
        lastReadDao.setLastRead(entity)
        // Record into history
        readingHistoryDao.insertHistory(
            ReadingHistoryEntity(
                surahNumber = surahNumber,
                surahName = surahName,
                ayahNumber = ayahNumber,
                timestamp = System.currentTimeMillis()
            )
        )
        if (!currentUserId.isNullOrBlank()) {
            firestoreService?.saveLastRead(currentUserId, entity)
        }
    }

    suspend fun syncFromCloud(userId: String) {
        if (userId.isBlank() || firestoreService == null) return
        try {
            val remoteLastRead = firestoreService.getLastRead(userId)
            if (remoteLastRead != null) {
                lastReadDao.setLastRead(remoteLastRead)
            }
        } catch (e: Exception) {
            // non-fatal
        }
    }
}
