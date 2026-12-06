package com.example.data.model

data class Mosque(
    val id: Long = 0,
    val name: String,
    val address: String,
    val latitude: Double = 28.6139,
    val longitude: Double = 77.2090,
    val mapsUrl: String = "",
    val fajrTime: String = "05:15 AM",
    val dhuhrTime: String = "01:15 PM",
    val asrTime: String = "05:00 PM",
    val maghribTime: String = "06:45 PM",
    val ishaTime: String = "08:15 PM",
    val jumuahTime1: String = "01:30 PM",
    val jumuahTime2: String = "02:15 PM",
    val contactPhone: String = "+91 98765 43210",
    val hasWuduFacility: Boolean = true,
    val hasWomenPrayerArea: Boolean = true,
    val hasParking: Boolean = true,
    val hasWheelchairAccess: Boolean = true,
    val status: MosqueStatus = MosqueStatus.APPROVED,
    val managerEmail: String = "manager@masjid.org",
    val managerName: String = "Imam / Mosque Committee",
    val isVisible: Boolean = true,
    val rejectionReason: String = "",
    val distanceKm: Double = 1.2,
    val isDefault: Boolean = false
)

data class PrayerTiming(
    val name: String,
    val time: String,
    val arabicName: String,
    val isPassed: Boolean = false,
    val isCurrent: Boolean = false
)

data class DailyPrayerTimes(
    val fajr: String,
    val sunrise: String,
    val dhuhr: String,
    val asr: String,
    val maghrib: String,
    val isha: String,
    val hijriDate: String,
    val gregorianDate: String,
    val nextPrayerName: String,
    val nextPrayerTime: String,
    val timeRemaining: String,
    val qiblaAngle: Double = 277.5
)
