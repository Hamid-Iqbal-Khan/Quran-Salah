package com.hamidiqbal.quransalah.data.model

data class Mosque(
    val id: Long = 0,
    val name: String,
    val address: String,
    val latitude: Double = 28.6139,
    val longitude: Double = 77.2090,
    val mapsUrl: String = "",
    val fajrTime: String = "",
    val dhuhrTime: String = "",
    val asrTime: String = "",
    val maghribTime: String = "",
    val ishaTime: String = "",
    val jumuahTime1: String = "",
    val jumuahTime2: String = "",
    val contactPhone: String = "",
    val hasWuduFacility: Boolean = true,
    val hasWomenPrayerArea: Boolean = true,
    val hasParking: Boolean = true,
    val hasWheelchairAccess: Boolean = true,
    val status: MosqueStatus = MosqueStatus.APPROVED,
    val managerEmail: String = "",
    val managerName: String = "",
    val isVisible: Boolean = true,
    val rejectionReason: String = "",
    val distanceKm: Double = 1.2,
    val isDefault: Boolean = false,
    /** Firestore document id for community-added mosques ("" for OpenStreetMap / local ones). */
    val remoteId: String = ""
) {
    /** True when this mosque has its own (jamaat) prayer times entered by the community. */
    val hasOwnTimes: Boolean
        get() = listOf(fajrTime, dhuhrTime, asrTime, maghribTime, ishaTime).any { it.isNotBlank() }
}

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
    val qiblaAngle: Double = 277.5,
    /** Where the times come from, shown to the user. */
    val timesSource: String = "Calculated • Hanafi"
)


/** Parses "05:38 AM" / "5:38 pm" / "17:38" into minutes after midnight, or null. */
fun parseClockMinutes(value: String): Int? {
    val t = value.trim().uppercase()
    if (t.isBlank()) return null
    val m = Regex("""^(\d{1,2}):(\d{2})\s*(AM|PM)?$""").find(t) ?: return null
    var h = m.groupValues[1].toInt()
    val min = m.groupValues[2].toInt()
    val ampm = m.groupValues[3]
    if (ampm == "PM" && h < 12) h += 12
    if (ampm == "AM" && h == 12) h = 0
    if (h !in 0..23 || min !in 0..59) return null
    return h * 60 + min
}

/**
 * The mosque's own jamaat times take priority over calculated (Hanafi) times, prayer by prayer.
 * Next prayer and countdown are recomputed from the resulting times.
 */
fun DailyPrayerTimes.withMosqueTimes(
    mosque: Mosque?,
    now: java.util.Calendar = java.util.Calendar.getInstance()
): DailyPrayerTimes {
    if (mosque == null || !mosque.hasOwnTimes) return this
    val fajrT = mosque.fajrTime.ifBlank { fajr }
    val dhuhrT = mosque.dhuhrTime.ifBlank { dhuhr }
    val asrT = mosque.asrTime.ifBlank { asr }
    val maghribT = mosque.maghribTime.ifBlank { maghrib }
    val ishaT = mosque.ishaTime.ifBlank { isha }

    val nowMin = now.get(java.util.Calendar.HOUR_OF_DAY) * 60 + now.get(java.util.Calendar.MINUTE)
    val list = listOf("Fajr" to fajrT, "Dhuhr" to dhuhrT, "Asr" to asrT, "Maghrib" to maghribT, "Isha" to ishaT)
    val next = list.firstOrNull { (_, t) -> (parseClockMinutes(t) ?: -1) > nowMin }
    val (nextName, nextTime, diff) = if (next != null) {
        Triple(next.first, next.second, (parseClockMinutes(next.second) ?: nowMin) - nowMin)
    } else {
        Triple("Fajr (Tomorrow)", fajrT, 24 * 60 - nowMin + (parseClockMinutes(fajrT) ?: 0))
    }
    val remaining = if (diff >= 60) "${diff / 60}h ${diff % 60}m" else "${diff}m"

    return copy(
        fajr = fajrT,
        dhuhr = dhuhrT,
        asr = asrT,
        maghrib = maghribT,
        isha = ishaT,
        nextPrayerName = nextName,
        nextPrayerTime = nextTime,
        timeRemaining = remaining,
        timesSource = "Jamaat times • ${mosque.name}"
    )
}


// ---------------- Mosque name search ----------------

private val GENERIC_MOSQUE_WORDS = setOf(
    "masjid", "masjide", "masjed", "masjidh", "musjid", "mosque", "mosq", "jama", "jame", "jamia", "jamiya",
    "jamea", "jami", "e", "al", "ul", "the", "of", "near", "shareef", "sharif", "jumma", "juma", "eidgah", "idgah"
)

/**
 * Meaningful words of a mosque search, lower-cased, with generic words ("masjid", "mosque", "jama"...) removed
 * and a light stem so "Alamgiri" also finds "Alamgir" (and the other way round).
 */
fun mosqueSearchTokens(query: String): List<String> {
    val words = query.lowercase().split(Regex("[^\\p{L}\\p{N}]+")).filter { it.isNotBlank() }
    val meaningful = words.filter { it !in GENERIC_MOSQUE_WORDS && it.length >= 3 }
    val base = meaningful.ifEmpty { words.filter { it.length >= 3 } }
    return base.map { w -> if (w.length > 4 && (w.endsWith("i") || w.endsWith("e") || w.endsWith("a"))) w.dropLast(1) else w }
        .distinct()
}

/** True when every meaningful word of [query] appears in the mosque's name or address. */
fun mosqueMatchesSearch(query: String, name: String, address: String = ""): Boolean {
    val tokens = mosqueSearchTokens(query)
    if (tokens.isEmpty()) return query.isBlank() || name.contains(query.trim(), ignoreCase = true)
    val hay = (name + " " + address).lowercase()
    return tokens.all { hay.contains(it) }
}
