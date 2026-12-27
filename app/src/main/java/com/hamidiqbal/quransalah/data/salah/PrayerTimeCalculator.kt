package com.hamidiqbal.quransalah.data.salah

import com.hamidiqbal.quransalah.data.model.DailyPrayerTimes
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import kotlin.math.*

object PrayerTimeCalculator {

    data class RawPrayerHours(
        val fajr: Double,
        val sunrise: Double,
        val dhuhr: Double,
        val asr: Double,
        val maghrib: Double,
        val isha: Double
    )

    fun calculateRawHours(
        calendar: Calendar,
        latitude: Double,
        longitude: Double,
        timeZoneOffsetHours: Double
    ): RawPrayerHours {
        val dayOfYear = calendar.get(Calendar.DAY_OF_YEAR)
        val d = dayOfYear.toDouble()
        val b = 2 * Math.PI * (d - 81) / 365
        val eotMinutes = 9.87 * sin(2 * b) - 7.53 * cos(b) - 1.5 * sin(b)
        val declinationDeg = 23.45 * sin(2 * Math.PI * (284 + d) / 365)
        val declinationRad = Math.toRadians(declinationDeg)
        val latRad = Math.toRadians(latitude)

        // Solar noon in hours (local standard time)
        val solarNoonUtc = 12.0 - (longitude / 15.0) - (eotMinutes / 60.0)
        val solarNoon = solarNoonUtc + timeZoneOffsetHours

        // Dhuhr: 2 mins after solar noon
        val dhuhrHours = solarNoon + (2.0 / 60.0)

        // Sunrise & Sunset angle (-0.833 deg)
        val sunriseCos = (sin(Math.toRadians(-0.833)) - sin(latRad) * sin(declinationRad)) /
                (cos(latRad) * cos(declinationRad))
        val sunriseHourAngleRad = if (sunriseCos in -1.0..1.0) acos(sunriseCos) else Math.toRadians(90.0)
        val sunriseHours = solarNoon - Math.toDegrees(sunriseHourAngleRad) / 15.0
        val sunsetHours = solarNoon + Math.toDegrees(sunriseHourAngleRad) / 15.0

        // Fajr (18.0 deg below horizon)
        val fajrCos = (sin(Math.toRadians(-18.0)) - sin(latRad) * sin(declinationRad)) /
                (cos(latRad) * cos(declinationRad))
        val fajrHourAngleRad = if (fajrCos in -1.0..1.0) acos(fajrCos) else sunriseHourAngleRad
        val fajrHours = solarNoon - Math.toDegrees(fajrHourAngleRad) / 15.0

        // Isha (18.0 deg below horizon)
        val ishaHours = solarNoon + Math.toDegrees(fajrHourAngleRad) / 15.0

        // Asr — Hanafi method: shadow length = 2 x object height + noon shadow
        // (as followed in India, Pakistan, Bangladesh and most of South Asia)
        val shadowRatio = 2.0 + tan(abs(latRad - declinationRad))
        val asrAltitudeRad = atan(1.0 / shadowRatio)
        val asrCos = (sin(asrAltitudeRad) - sin(latRad) * sin(declinationRad)) /
                (cos(latRad) * cos(declinationRad))
        val asrHourAngleRad = if (asrCos in -1.0..1.0) acos(asrCos) else Math.toRadians(45.0)
        val asrHours = solarNoon + Math.toDegrees(asrHourAngleRad) / 15.0

        // Maghrib: 3 mins after sunset
        val maghribHours = sunsetHours + (3.0 / 60.0)

        return RawPrayerHours(
            fajr = fajrHours,
            sunrise = sunriseHours,
            dhuhr = dhuhrHours,
            asr = asrHours,
            maghrib = maghribHours,
            isha = ishaHours
        )
    }

    /**
     * Calculates astronomical prayer times and countdown to the upcoming Salah.
     */
    fun calculateTodayPrayerTimes(
        latitude: Double = 28.6139,
        longitude: Double = 77.2090,
        timeZoneOffsetHours: Double = 5.5
    ): DailyPrayerTimes {
        val offsetMillis = (timeZoneOffsetHours * 3600 * 1000).toInt()
        val tz = java.util.SimpleTimeZone(offsetMillis, "LocationZone")
        val calendar = Calendar.getInstance(tz)
        return calculatePrayerTimes(calendar, latitude, longitude, timeZoneOffsetHours)
    }

    fun calculatePrayerTimes(
        calendar: Calendar,
        latitude: Double = 28.6139,
        longitude: Double = 77.2090,
        timeZoneOffsetHours: Double = 5.5
    ): DailyPrayerTimes {
        val now = calendar.time
        val raw = calculateRawHours(calendar, latitude, longitude, timeZoneOffsetHours)

        val fajrStr = formatHoursToTime(raw.fajr)
        val sunriseStr = formatHoursToTime(raw.sunrise)
        val dhuhrStr = formatHoursToTime(raw.dhuhr)
        val asrStr = formatHoursToTime(raw.asr)
        val maghribStr = formatHoursToTime(raw.maghrib)
        val ishaStr = formatHoursToTime(raw.isha)

        // Calculate countdown to next Salah (evaluated exclusively among the 5 daily prayers)
        val currentMinutes = calendar.get(Calendar.HOUR_OF_DAY) * 60 + calendar.get(Calendar.MINUTE)
        val prayerListMinutes = listOf(
            "Fajr" to hoursToMinutes(raw.fajr),
            "Dhuhr" to hoursToMinutes(raw.dhuhr),
            "Asr" to hoursToMinutes(raw.asr),
            "Maghrib" to hoursToMinutes(raw.maghrib),
            "Isha" to hoursToMinutes(raw.isha)
        )

        var nextName = "Fajr"
        var nextTimeStr = fajrStr
        var diffMinutes = 0

        val nextEntry = prayerListMinutes.firstOrNull { it.second > currentMinutes }
        if (nextEntry != null) {
            nextName = nextEntry.first
            nextTimeStr = formatHoursToTime(nextEntry.second / 60.0)
            diffMinutes = nextEntry.second - currentMinutes
        } else {
            // Next is tomorrow's Fajr
            val tomorrowCal = (calendar.clone() as Calendar).apply { add(Calendar.DAY_OF_YEAR, 1) }
            val tomorrowRaw = calculateRawHours(tomorrowCal, latitude, longitude, timeZoneOffsetHours)
            nextName = "Fajr (Tomorrow)"
            nextTimeStr = formatHoursToTime(tomorrowRaw.fajr)
            diffMinutes = (24 * 60 - currentMinutes) + hoursToMinutes(tomorrowRaw.fajr)
        }

        val hoursRemaining = diffMinutes / 60
        val minsRemaining = diffMinutes % 60
        val countdownStr = if (hoursRemaining > 0) "${hoursRemaining}h ${minsRemaining}m" else "${minsRemaining}m"

        // Format dates
        val sdfGregorian = SimpleDateFormat("EEEE, dd MMMM yyyy", Locale.getDefault())
        val gregorianDate = sdfGregorian.format(now)

        // Approximate Hijri Calculation (1447 AH)
        val hijriDate = calculateHijriString(calendar)

        // Qibla direction (Mecca: 21.4225 N, 39.8262 E)
        val qiblaAngle = calculateQiblaAngle(latitude, longitude)

        return DailyPrayerTimes(
            fajr = fajrStr,
            sunrise = sunriseStr,
            dhuhr = dhuhrStr,
            asr = asrStr,
            maghrib = maghribStr,
            isha = ishaStr,
            hijriDate = hijriDate,
            gregorianDate = gregorianDate,
            nextPrayerName = nextName,
            nextPrayerTime = nextTimeStr,
            timeRemaining = countdownStr,
            qiblaAngle = qiblaAngle
        )
    }

    /**
     * Returns a Calendar configured to the exact time of the specified prayer on the given day.
     */
    fun getPrayerCalendarForDate(
        prayerName: String,
        targetDate: Calendar,
        latitude: Double,
        longitude: Double,
        timeZoneOffsetHours: Double
    ): Calendar {
        val raw = calculateRawHours(targetDate, latitude, longitude, timeZoneOffsetHours)
        val hourVal = when (prayerName.lowercase().trim()) {
            "fajr" -> raw.fajr
            "sunrise" -> raw.sunrise
            "dhuhr" -> raw.dhuhr
            "asr" -> raw.asr
            "maghrib" -> raw.maghrib
            "isha" -> raw.isha
            else -> raw.fajr
        }

        var h = hourVal % 24
        if (h < 0) h += 24
        val totalMinutes = (h * 60).roundToInt()
        val hour24 = (totalMinutes / 60) % 24
        val minute = totalMinutes % 60

        return (targetDate.clone() as Calendar).apply {
            set(Calendar.HOUR_OF_DAY, hour24)
            set(Calendar.MINUTE, minute)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }
    }

    private fun hoursToMinutes(h: Double): Int {
        var normalized = h % 24
        if (normalized < 0) normalized += 24
        return (normalized * 60).roundToInt()
    }

    fun formatHoursToTime(hours: Double): String {
        var h = hours % 24
        if (h < 0) h += 24
        val totalMinutes = (h * 60).roundToInt()
        val hour24 = (totalMinutes / 60) % 24
        val minute = totalMinutes % 60
        val amPm = if (hour24 >= 12) "PM" else "AM"
        val hour12 = if (hour24 == 0) 12 else if (hour24 > 12) hour24 - 12 else hour24
        return String.format(Locale.getDefault(), "%02d:%02d %s", hour12, minute, amPm)
    }

    private fun calculateQiblaAngle(lat: Double, lon: Double): Double {
        val meccaLatRad = Math.toRadians(21.422487)
        val meccaLonRad = Math.toRadians(39.826206)
        val userLatRad = Math.toRadians(lat)
        val userLonRad = Math.toRadians(lon)

        val deltaLon = meccaLonRad - userLonRad
        val y = sin(deltaLon)
        val x = cos(userLatRad) * tan(meccaLatRad) - sin(userLatRad) * cos(deltaLon)
        var qiblaBearing = Math.toDegrees(atan2(y, x))
        qiblaBearing = (qiblaBearing + 360) % 360
        return (qiblaBearing * 10).roundToInt() / 10.0
    }

    private fun calculateHijriString(cal: Calendar): String {
        val year = cal.get(Calendar.YEAR)
        val month = cal.get(Calendar.MONTH) + 1
        val day = cal.get(Calendar.DAY_OF_MONTH)

        var a = (14 - month) / 12
        var y = year + 4800 - a
        var m = month + 12 * a - 3
        var jd = day + ((153 * m + 2) / 5) + 365 * y + y / 4 - y / 100 + y / 400 - 32045

        var l = jd - 1948440 + 10632
        var n = ((l - 1) / 10631).toInt()
        l = l - 10631 * n + 354
        var j = ((10985 - l) / 5316).toInt() * ((50 * l) / 17719).toInt() + ((l) / 5670).toInt() * ((43 * l) / 15238).toInt()
        l = l - ((30 - j) / 15).toInt() * ((17719 * j) / 50).toInt() - ((j) / 16).toInt() * ((15238 * j) / 43).toInt() + 29
        val hijriMonth = ((24 * l) / 709).toInt()
        val hijriDay = (l - ((709 * hijriMonth) / 24)).toInt()
        val hijriYear = (30 * n + j - 30).toInt()

        val hijriMonths = listOf(
            "Muharram", "Safar", "Rabi' al-Awwal", "Rabi' al-Thani",
            "Jumada al-Awwal", "Jumada al-Thani", "Rajab", "Sha'ban",
            "Ramadan", "Shawwal", "Dhu al-Qi'dah", "Dhu al-Hijjah"
        )
        val monthName = if (hijriMonth in 1..12) hijriMonths[hijriMonth - 1] else "Safar"
        return "$hijriDay $monthName $hijriYear AH"
    }
}
