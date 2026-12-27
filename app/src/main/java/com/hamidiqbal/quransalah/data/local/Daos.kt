package com.hamidiqbal.quransalah.data.local

import androidx.room.*
import kotlinx.coroutines.flow.Flow

@Dao
interface BookmarkDao {
    @Query("SELECT * FROM bookmarks ORDER BY timestamp DESC")
    fun getAllBookmarks(): Flow<List<BookmarkEntity>>

    @Query("SELECT * FROM bookmarks WHERE surahNumber = :surahNumber AND ayahNumber = :ayahNumber LIMIT 1")
    suspend fun getBookmark(surahNumber: Int, ayahNumber: Int): BookmarkEntity?

    @Query("SELECT EXISTS(SELECT 1 FROM bookmarks WHERE surahNumber = :surahNumber AND ayahNumber = :ayahNumber)")
    fun isBookmarked(surahNumber: Int, ayahNumber: Int): Flow<Boolean>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertBookmark(bookmark: BookmarkEntity): Long

    @Query("DELETE FROM bookmarks WHERE surahNumber = :surahNumber AND ayahNumber = :ayahNumber")
    suspend fun deleteBookmark(surahNumber: Int, ayahNumber: Int)

    @Delete
    suspend fun deleteBookmark(bookmark: BookmarkEntity)
}

@Dao
interface LastReadDao {
    @Query("SELECT * FROM last_read WHERE id = 1")
    fun getLastRead(): Flow<LastReadEntity?>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun setLastRead(lastRead: LastReadEntity)
}

@Dao
interface ReadingHistoryDao {
    @Query("SELECT * FROM reading_history ORDER BY timestamp DESC LIMIT 20")
    fun getRecentHistory(): Flow<List<ReadingHistoryEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertHistory(history: ReadingHistoryEntity)
}

@Dao
interface MosqueDao {
    @Query("SELECT * FROM mosques WHERE isVisible = 1 AND status = 'APPROVED' ORDER BY distanceKm ASC")
    fun getPublicMosques(): Flow<List<MosqueEntity>>

    @Query("SELECT * FROM mosques ORDER BY updatedAt DESC")
    fun getAllMosquesForAdmin(): Flow<List<MosqueEntity>>

    @Query("SELECT * FROM mosques WHERE managerEmail = :email ORDER BY updatedAt DESC")
    fun getMosquesByManager(email: String): Flow<List<MosqueEntity>>

    @Query("DELETE FROM mosques")
    suspend fun clearAllMosques()

    @Query("SELECT * FROM mosques WHERE id = :id")
    suspend fun getMosqueById(id: Long): MosqueEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMosque(mosque: MosqueEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMosques(mosques: List<MosqueEntity>): List<Long>

    @Update
    suspend fun updateMosque(mosque: MosqueEntity)

    @Query("UPDATE mosques SET status = :status, rejectionReason = :reason, updatedAt = :updatedAt WHERE id = :id")
    suspend fun updateMosqueStatus(id: Long, status: String, reason: String, updatedAt: Long = System.currentTimeMillis())

    @Query("UPDATE mosques SET isVisible = :isVisible, updatedAt = :updatedAt WHERE id = :id")
    suspend fun toggleMosqueVisibility(id: Long, isVisible: Boolean, updatedAt: Long = System.currentTimeMillis())

    @Delete
    suspend fun deleteMosque(mosque: MosqueEntity)

    @Query("DELETE FROM mosques WHERE id = :id")
    suspend fun deleteMosqueById(id: Long)

    @Query("SELECT COUNT(*) FROM mosques")
    fun getTotalMosquesCount(): Flow<Int>

    @Query("SELECT COUNT(*) FROM mosques")
    suspend fun getDirectCount(): Int

    @Query("SELECT COUNT(*) FROM mosques WHERE status = 'PENDING'")
    fun getPendingMosquesCount(): Flow<Int>
}

@Dao
interface SalahRecordDao {
    @Query("SELECT * FROM salah_records WHERE dateString = :dateString")
    fun getRecordForDate(dateString: String): Flow<SalahRecordEntity?>

    @Query("SELECT * FROM salah_records WHERE dateString = :dateString")
    suspend fun getRecordForDateDirect(dateString: String): SalahRecordEntity?

    @Query("SELECT * FROM salah_records WHERE dateString LIKE :yearMonthPrefix || '%'")
    fun getRecordsForMonth(yearMonthPrefix: String): Flow<List<SalahRecordEntity>>

    @Query("SELECT * FROM salah_records")
    fun getAllRecords(): Flow<List<SalahRecordEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertOrUpdate(record: SalahRecordEntity)

    @Query("DELETE FROM salah_records WHERE dateString = :dateString")
    suspend fun deleteForDate(dateString: String)
}
