package com.hamidiqbal.quransalah.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.sqlite.db.SupportSQLiteDatabase
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

@Database(
    entities = [
        BookmarkEntity::class,
        LastReadEntity::class,
        ReadingHistoryEntity::class,
        MosqueEntity::class,
        SalahRecordEntity::class
    ],
    version = 2,
    exportSchema = false
)
abstract class QuranDatabase : RoomDatabase() {
    abstract fun bookmarkDao(): BookmarkDao
    abstract fun lastReadDao(): LastReadDao
    abstract fun readingHistoryDao(): ReadingHistoryDao
    abstract fun mosqueDao(): MosqueDao
    abstract fun salahRecordDao(): SalahRecordDao

    companion object {
        @Volatile
        private var INSTANCE: QuranDatabase? = null

        fun getDatabase(context: Context): QuranDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    QuranDatabase::class.java,
                    "quran_salah_database.db"
                )
                .fallbackToDestructiveMigration()
                .addCallback(DatabaseCallback())
                .build()
                INSTANCE = instance
                instance
            }
        }

        private class DatabaseCallback : Callback() {
            override fun onCreate(db: SupportSQLiteDatabase) {
                super.onCreate(db)
                INSTANCE?.let { database ->
                    CoroutineScope(Dispatchers.IO).launch {
                        populateInitialData(database)
                    }
                }
            }

            override fun onOpen(db: SupportSQLiteDatabase) {
                super.onOpen(db)
                INSTANCE?.let { database ->
                    CoroutineScope(Dispatchers.IO).launch {
                        try {
                            if (database.mosqueDao().getDirectCount() == 0) {
                                populateInitialData(database)
                            }
                        } catch (e: Exception) {
                            // ignore
                        }
                    }
                }
            }
        }

        private suspend fun populateInitialData(database: QuranDatabase) {
            // Initial last read
            database.lastReadDao().setLastRead(
                LastReadEntity(
                    id = 1,
                    surahNumber = 1,
                    surahName = "Al-Fatihah",
                    surahArabicName = "الفاتحة",
                    ayahNumber = 1,
                    juzNumber = 1,
                    previewText = "بِسْمِ ٱللَّهِ ٱلرَّحْمَٰنِ ٱلرَّحِيمِ"
                )
            )

            // Initial rich sample mosques across standard areas with realistic Jama'at timings
            val sampleMosques = listOf(
                MosqueEntity(
                    id = 1,
                    name = "Jama Masjid (Grand Mosque)",
                    address = "Meena Bazaar, Chandni Chowk, Central District",
                    latitude = 28.6507,
                    longitude = 77.2334,
                    mapsUrl = "https://maps.google.com/?q=28.6507,77.2334",
                    fajrTime = "05:15 AM",
                    dhuhrTime = "01:15 PM",
                    asrTime = "05:15 PM",
                    maghribTime = "06:50 PM",
                    ishaTime = "08:15 PM",
                    jumuahTime1 = "01:30 PM",
                    jumuahTime2 = "02:15 PM",
                    contactPhone = "+91 11 2326 8344",
                    hasWuduFacility = true,
                    hasWomenPrayerArea = true,
                    hasParking = true,
                    hasWheelchairAccess = true,
                    status = "APPROVED",
                    managerEmail = "manager@jamamasjid.org",
                    managerName = "Mufti Tariq / Shahi Imam Office",
                    isVisible = true,
                    distanceKm = 0.8
                ),
                MosqueEntity(
                    id = 2,
                    name = "Masjid Al-Noor (Community Center)",
                    address = "42 Green Park Avenue, Near Metro Station",
                    latitude = 28.5584,
                    longitude = 77.2023,
                    mapsUrl = "https://maps.google.com/?q=28.5584,77.2023",
                    fajrTime = "05:30 AM",
                    dhuhrTime = "01:30 PM",
                    asrTime = "05:30 PM",
                    maghribTime = "06:52 PM",
                    ishaTime = "08:30 PM",
                    jumuahTime1 = "01:15 PM",
                    jumuahTime2 = "02:00 PM",
                    contactPhone = "+91 98112 34567",
                    hasWuduFacility = true,
                    hasWomenPrayerArea = true,
                    hasParking = true,
                    hasWheelchairAccess = true,
                    status = "APPROVED",
                    managerEmail = "info@alnoormasjid.com",
                    managerName = "Hafiz Imran Qasmi",
                    isVisible = true,
                    distanceKm = 1.4
                ),
                MosqueEntity(
                    id = 3,
                    name = "Masjid Bilal Habashi",
                    address = "15 Railway Colony Road, North Block",
                    latitude = 28.6692,
                    longitude = 77.2188,
                    mapsUrl = "https://maps.google.com/?q=28.6692,77.2188",
                    fajrTime = "05:15 AM",
                    dhuhrTime = "01:00 PM",
                    asrTime = "05:00 PM",
                    maghribTime = "06:48 PM",
                    ishaTime = "08:15 PM",
                    jumuahTime1 = "01:45 PM",
                    jumuahTime2 = "",
                    contactPhone = "+91 98711 99887",
                    hasWuduFacility = true,
                    hasWomenPrayerArea = false,
                    hasParking = false,
                    hasWheelchairAccess = true,
                    status = "APPROVED",
                    managerEmail = "bilal.masjid@islamic.org",
                    managerName = "Maulana Zaid",
                    isVisible = true,
                    distanceKm = 2.1
                ),
                MosqueEntity(
                    id = 4,
                    name = "Masjid-e-Quba (New Town Extension)",
                    address = "Sector 8, Heritage Enclave",
                    latitude = 28.5355,
                    longitude = 77.2589,
                    mapsUrl = "https://maps.google.com/?q=28.5355,77.2589",
                    fajrTime = "05:25 AM",
                    dhuhrTime = "01:30 PM",
                    asrTime = "05:15 PM",
                    maghribTime = "06:50 PM",
                    ishaTime = "08:20 PM",
                    jumuahTime1 = "01:30 PM",
                    jumuahTime2 = "02:30 PM",
                    contactPhone = "+91 99580 12345",
                    hasWuduFacility = true,
                    hasWomenPrayerArea = true,
                    hasParking = true,
                    hasWheelchairAccess = true,
                    status = "PENDING",
                    managerEmail = "quba.trust@domain.com",
                    managerName = "Brother Faisal (Secretary)",
                    isVisible = true,
                    distanceKm = 3.6
                )
            )

            for (mosque in sampleMosques) {
                database.mosqueDao().insertMosque(mosque)
            }
        }
    }
}
