package com.hamidiqbal.quransalah.data.repository

import com.hamidiqbal.quransalah.data.local.SalahRecordDao
import com.hamidiqbal.quransalah.data.local.SalahRecordEntity
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class SalahCalendarRepository(
    private val salahRecordDao: SalahRecordDao
) {
    fun getRecordForDate(dateString: String): Flow<SalahRecordEntity?> {
        return salahRecordDao.getRecordForDate(dateString)
    }

    fun getRecordsForMonth(yearMonth: String): Flow<Map<String, SalahRecordEntity>> {
        return salahRecordDao.getRecordsForMonth(yearMonth).map { list ->
            list.associateBy { it.dateString }
        }
    }

    fun getAllRecords(): Flow<List<SalahRecordEntity>> {
        return salahRecordDao.getAllRecords()
    }

    suspend fun togglePrayer(
        dateString: String,
        prayerName: String // "Fajr", "Dhuhr", "Asr", "Maghrib", "Isha"
    ) {
        val current = salahRecordDao.getRecordForDateDirect(dateString) ?: SalahRecordEntity(dateString = dateString)
        val updated = when (prayerName.lowercase()) {
            "fajr" -> current.copy(fajr = !current.fajr, updatedAt = System.currentTimeMillis())
            "dhuhr" -> current.copy(dhuhr = !current.dhuhr, updatedAt = System.currentTimeMillis())
            "asr" -> current.copy(asr = !current.asr, updatedAt = System.currentTimeMillis())
            "maghrib" -> current.copy(maghrib = !current.maghrib, updatedAt = System.currentTimeMillis())
            "isha" -> current.copy(isha = !current.isha, updatedAt = System.currentTimeMillis())
            else -> current
        }
        salahRecordDao.insertOrUpdate(updated)
    }

    suspend fun setPrayerPerformed(
        dateString: String,
        prayerName: String,
        performed: Boolean
    ) {
        val current = salahRecordDao.getRecordForDateDirect(dateString) ?: SalahRecordEntity(dateString = dateString)
        val updated = when (prayerName.lowercase()) {
            "fajr" -> current.copy(fajr = performed, updatedAt = System.currentTimeMillis())
            "dhuhr" -> current.copy(dhuhr = performed, updatedAt = System.currentTimeMillis())
            "asr" -> current.copy(asr = performed, updatedAt = System.currentTimeMillis())
            "maghrib" -> current.copy(maghrib = performed, updatedAt = System.currentTimeMillis())
            "isha" -> current.copy(isha = performed, updatedAt = System.currentTimeMillis())
            else -> current
        }
        salahRecordDao.insertOrUpdate(updated)
    }

    suspend fun markAllPrayersForDate(dateString: String, performed: Boolean) {
        val record = SalahRecordEntity(
            dateString = dateString,
            fajr = performed,
            dhuhr = performed,
            asr = performed,
            maghrib = performed,
            isha = performed,
            updatedAt = System.currentTimeMillis()
        )
        salahRecordDao.insertOrUpdate(record)
    }
}
