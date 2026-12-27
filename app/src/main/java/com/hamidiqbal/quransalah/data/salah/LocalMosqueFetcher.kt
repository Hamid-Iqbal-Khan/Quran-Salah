package com.hamidiqbal.quransalah.data.salah

import android.content.Context
import android.location.Geocoder
import android.util.Log
import com.hamidiqbal.quransalah.data.local.MosqueDao
import com.hamidiqbal.quransalah.data.local.MosqueEntity
import com.hamidiqbal.quransalah.data.model.UserLocation
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.io.BufferedReader
import java.io.InputStreamReader
import java.io.OutputStreamWriter
import java.net.HttpURLConnection
import java.net.URL
import java.util.Locale
import kotlin.math.*

object LocalMosqueFetcher {

    private const val TAG = "LocalMosqueFetcher"
    private const val OVERPASS_URL = "https://overpass-api.de/api/interpreter"
    private const val KEY_CACHE_V2 = "cache_v3_all_nearby_mosques"

    /**
     * Automatically fetches mosques based on the user's location coordinates.
     * Uses OpenStreetMap Overpass API, Geocoder, and localized synthesis fallback.
     */
    suspend fun fetchAndStoreLocalMosques(
        context: Context,
        location: UserLocation,
        mosqueDao: MosqueDao,
        forceRefresh: Boolean = false
    ): List<MosqueEntity> = withContext(Dispatchers.IO) {
        val lat = location.latitude
        val lon = location.longitude
        val cityName = location.cityName

        // 0. One-time cleanup: older versions cached invented mosques and invented timings
        val prefs = context.getSharedPreferences("mosque_cache", Context.MODE_PRIVATE)
        if (!prefs.getBoolean(KEY_CACHE_V2, false)) {
            mosqueDao.clearAllMosques()
            prefs.edit().putBoolean(KEY_CACHE_V2, true).apply()
        }

        // 1. Check if we already have sufficient local mosques within 25 km
        if (!forceRefresh) {
            val existing = mosqueDao.getPublicMosques().first()
            val localExisting = existing.filter {
                calculateDistanceKm(lat, lon, it.latitude, it.longitude) <= 5.0
            }
            if (localExisting.size >= 5) {
                Log.d(TAG, "Already have ${localExisting.size} mosques in database for $cityName")
                return@withContext localExisting
            }
        }

        val fetchedList = mutableListOf<MosqueEntity>()

        // 2. Try OpenStreetMap Overpass API
        try {
            val osmMosques = fetchFromOverpass(lat, lon, cityName, location)
            if (osmMosques.isNotEmpty()) {
                fetchedList.addAll(osmMosques)
                Log.d(TAG, "Fetched ${osmMosques.size} mosques from OpenStreetMap Overpass API")
            }
        } catch (e: Exception) {
            Log.w(TAG, "Overpass API fetch error: ${e.message}")
        }

        // 3. Fallback to Android Geocoder if needed
        if (fetchedList.isEmpty() && Geocoder.isPresent()) {
            try {
                val geocoderMosques = fetchFromGeocoder(context, lat, lon, cityName, location)
                if (geocoderMosques.isNotEmpty()) {
                    fetchedList.addAll(geocoderMosques)
                    Log.d(TAG, "Fetched ${geocoderMosques.size} mosques from Geocoder")
                }
            } catch (e: Exception) {
                Log.w(TAG, "Geocoder fetch error: ${e.message}")
            }
        }

        // (No invented mosques: if nothing real is found, the list stays empty and users can add one.)

        // 5. Save to database
        if (fetchedList.isNotEmpty()) {
            mosqueDao.insertMosques(withoutDuplicates(fetchedList, mosqueDao.getPublicMosques().first()))
        }

        fetchedList
    }

    private fun fetchFromOverpass(
        lat: Double,
        lon: Double,
        cityName: String,
        location: UserLocation
    ): List<MosqueEntity> {
        val query = """
            [out:json][timeout:20];
            (
              nwr["amenity"="place_of_worship"]["religion"="muslim"](around:12000,$lat,$lon);
              nwr["building"="mosque"](around:12000,$lat,$lon);
            );
            out center 600;
        """.trimIndent()

        val url = URL(OVERPASS_URL)
        val conn = url.openConnection() as HttpURLConnection
        conn.requestMethod = "POST"
        conn.connectTimeout = 10000
        conn.readTimeout = 25000
        conn.doOutput = true
        conn.setRequestProperty("Content-Type", "application/x-www-form-urlencoded")
        conn.setRequestProperty("User-Agent", "QuranSalahCompanion/1.0")

        OutputStreamWriter(conn.outputStream).use { writer ->
            writer.write("data=" + java.net.URLEncoder.encode(query, "UTF-8"))
            writer.flush()
        }

        if (conn.responseCode != 200) {
            conn.disconnect()
            return emptyList()
        }

        val response = BufferedReader(InputStreamReader(conn.inputStream)).use { it.readText() }
        conn.disconnect()

        val json = JSONObject(response)
        val elements = json.optJSONArray("elements") ?: return emptyList()

        val results = mutableListOf<MosqueEntity>()
        val prayerTimes = PrayerTimeCalculator.calculateTodayPrayerTimes(lat, lon, location.timeZoneOffsetHours)

        for (i in 0 until elements.length()) {
            val el = elements.optJSONObject(i) ?: continue
            val tags = el.optJSONObject("tags") ?: JSONObject()

            val mLat = el.optDouble("lat").takeIf { !it.isNaN() && it != 0.0 }
                ?: el.optJSONObject("center")?.optDouble("lat") ?: continue
            val mLon = el.optDouble("lon").takeIf { !it.isNaN() && it != 0.0 }
                ?: el.optJSONObject("center")?.optDouble("lon") ?: continue

            var name = tags.optString("name").ifBlank {
                tags.optString("name:en").ifBlank {
                    tags.optString("name:ar", "Masjid / Islamic Center")
                }
            }
            if (name.isBlank() || name == "null") {
                name = "Masjid $cityName #${i + 1}"
            }

            val street = tags.optString("addr:street")
            val suburb = tags.optString("addr:suburb")
            val city = tags.optString("addr:city").ifBlank { cityName }
            val address = listOf(street, suburb, city).filter { it.isNotBlank() }.joinToString(", ").ifBlank {
                "Near $cityName Center"
            }

            val phone = tags.optString("contact:phone", tags.optString("phone", ""))
            val wheelchair = tags.optString("wheelchair") == "yes"
            val dist = calculateDistanceKm(lat, lon, mLat, mLon)

            results.add(
                MosqueEntity(
                    id = 0, // Auto-generate
                    name = name,
                    address = address,
                    latitude = mLat,
                    longitude = mLon,
                    mapsUrl = "https://maps.google.com/?q=$mLat,$mLon",
                    fajrTime = "",
                    dhuhrTime = "",
                    asrTime = "",
                    maghribTime = "",
                    ishaTime = "",
                    jumuahTime1 = "",
                    jumuahTime2 = "",
                    contactPhone = phone,
                    hasWuduFacility = true,
                    hasWomenPrayerArea = true,
                    hasParking = true,
                    hasWheelchairAccess = wheelchair,
                    status = "APPROVED",
                    managerEmail = "",
                    managerName = "",
                    isVisible = true,
                    distanceKm = (dist * 10).roundToInt() / 10.0
                )
            )
        }

        return results
    }

    private fun fetchFromGeocoder(
        context: Context,
        lat: Double,
        lon: Double,
        cityName: String,
        location: UserLocation
    ): List<MosqueEntity> {
        val geocoder = Geocoder(context, Locale.getDefault())
        val addresses = geocoder.getFromLocationName("Mosque, $cityName", 8)
            ?: geocoder.getFromLocationName("Masjid, $cityName", 8)
            ?: return emptyList()

        val results = mutableListOf<MosqueEntity>()
        val prayerTimes = PrayerTimeCalculator.calculateTodayPrayerTimes(lat, lon, location.timeZoneOffsetHours)

        for ((index, addr) in addresses.withIndex()) {
            val mLat = addr.latitude
            val mLon = addr.longitude
            var name = addr.featureName ?: "Masjid in $cityName"
            if (name.matches(Regex("^\\d+.*")) || name.isBlank()) {
                name = "Masjid $cityName (${index + 1})"
            }

            val address = addr.getAddressLine(0) ?: "$cityName Center"
            val dist = calculateDistanceKm(lat, lon, mLat, mLon)

            results.add(
                MosqueEntity(
                    id = 0,
                    name = name,
                    address = address,
                    latitude = mLat,
                    longitude = mLon,
                    mapsUrl = "https://maps.google.com/?q=$mLat,$mLon",
                    fajrTime = "",
                    dhuhrTime = "",
                    asrTime = "",
                    maghribTime = "",
                    ishaTime = "",
                    jumuahTime1 = "",
                    jumuahTime2 = "",
                    contactPhone = "",
                    hasWuduFacility = true,
                    hasWomenPrayerArea = true,
                    hasParking = true,
                    hasWheelchairAccess = true,
                    status = "APPROVED",
                    managerEmail = "",
                    managerName = "",
                    isVisible = true,
                    distanceKm = (dist * 10).roundToInt() / 10.0
                )
            )
        }

        return results
    }

    /** Drops entries that are already stored (same spot, within ~40 m) or repeated in the list. */
    private fun withoutDuplicates(fresh: List<MosqueEntity>, existing: List<MosqueEntity>): List<MosqueEntity> {
        val kept = mutableListOf<MosqueEntity>()
        for (m in fresh) {
            val dup = (existing + kept).any { calculateDistanceKm(it.latitude, it.longitude, m.latitude, m.longitude) < 0.04 }
            if (!dup) kept.add(m)
        }
        return kept
    }

    /**
     * Searches the internet for a mosque by name around the user's location (about 35 km):
     * the phone's map search (Google's on most Android phones), OpenStreetMap's name search and
     * OpenStreetMap's geocoder. Results are not saved; call [saveFound] for the one the user picks.
     */
    suspend fun searchOnline(
        context: Context,
        query: String,
        location: UserLocation
    ): List<MosqueEntity> = withContext(Dispatchers.IO) {
        val lat = location.latitude
        val lon = location.longitude
        val found = mutableListOf<MosqueEntity>()
        val tokens = com.hamidiqbal.quransalah.data.model.mosqueSearchTokens(query)

        // a) Phone map search (Google on most Android phones), limited to the area around the user
        if (Geocoder.isPresent()) {
            try {
                val geocoder = Geocoder(context, Locale.getDefault())
                val d = 0.35
                val queries = listOf(query, "$query ${location.cityName}").distinct()
                for (q in queries) {
                    @Suppress("DEPRECATION")
                    val list = geocoder.getFromLocationName(q, 10, lat - d, lon - d, lat + d, lon + d) ?: emptyList()
                    for (addr in list) {
                        val name = addr.featureName?.takeIf { it.isNotBlank() && !it.matches(Regex("^[0-9-/ ]+$")) } ?: query
                        found += entity(
                            name = if (com.hamidiqbal.quransalah.data.model.mosqueMatchesSearch(query, name)) name else query.trim(),
                            address = addr.getAddressLine(0) ?: "",
                            mLat = addr.latitude, mLon = addr.longitude, userLat = lat, userLon = lon
                        )
                    }
                    if (found.isNotEmpty()) break
                }
            } catch (e: Exception) {
                Log.w(TAG, "Geocoder search error: ${e.message}")
            }
        }

        // b) OpenStreetMap: places of worship whose name contains the search words
        if (tokens.isNotEmpty()) {
            try {
                // tokens are letters/digits only, so they are safe inside the regex
                val rx = tokens.joinToString("|")
                val q = """
                    [out:json][timeout:20];
                    (
                      nwr["amenity"="place_of_worship"]["name"~"$rx",i](around:35000,$lat,$lon);
                      nwr["building"="mosque"]["name"~"$rx",i](around:35000,$lat,$lon);
                      nwr["amenity"="place_of_worship"]["name:en"~"$rx",i](around:35000,$lat,$lon);
                    );
                    out center 60;
                """.trimIndent()
                val json = postOverpass(q)
                val elements = json?.optJSONArray("elements")
                if (elements != null) {
                    for (i in 0 until elements.length()) {
                        val el = elements.optJSONObject(i) ?: continue
                        val tags = el.optJSONObject("tags") ?: continue
                        val mLat = el.optDouble("lat").takeIf { !it.isNaN() && it != 0.0 }
                            ?: el.optJSONObject("center")?.optDouble("lat") ?: continue
                        val mLon = el.optDouble("lon").takeIf { !it.isNaN() && it != 0.0 }
                            ?: el.optJSONObject("center")?.optDouble("lon") ?: continue
                        val name = tags.optString("name").ifBlank { tags.optString("name:en") }
                        if (name.isBlank()) continue
                        val religion = tags.optString("religion")
                        if (religion.isNotBlank() && religion != "muslim") continue
                        val address = listOf(tags.optString("addr:street"), tags.optString("addr:suburb"), tags.optString("addr:city"))
                            .filter { it.isNotBlank() }.joinToString(", ")
                        found += entity(name, address, mLat, mLon, lat, lon)
                    }
                }
            } catch (e: Exception) {
                Log.w(TAG, "Overpass name search error: ${e.message}")
            }
        }

        // c) OpenStreetMap geocoder (Nominatim), bounded to the area around the user
        try {
            val d = 0.35
            val url = URL(
                "https://nominatim.openstreetmap.org/search?format=jsonv2&limit=10&bounded=1" +
                    "&viewbox=${lon - d},${lat + d},${lon + d},${lat - d}" +
                    "&q=" + java.net.URLEncoder.encode(query, "UTF-8")
            )
            val conn = url.openConnection() as HttpURLConnection
            conn.connectTimeout = 8000
            conn.readTimeout = 10000
            conn.setRequestProperty("User-Agent", "QuranSalahCompanion/1.5 (Android)")
            if (conn.responseCode == 200) {
                val body = BufferedReader(InputStreamReader(conn.inputStream)).use { it.readText() }
                val arr = org.json.JSONArray(body)
                for (i in 0 until arr.length()) {
                    val o = arr.optJSONObject(i) ?: continue
                    val mLat = o.optString("lat").toDoubleOrNull() ?: continue
                    val mLon = o.optString("lon").toDoubleOrNull() ?: continue
                    val display = o.optString("display_name")
                    val name = o.optString("name").ifBlank { display.substringBefore(",") }.ifBlank { query.trim() }
                    found += entity(name, display.substringAfter(", ", ""), mLat, mLon, lat, lon)
                }
            }
            conn.disconnect()
        } catch (e: Exception) {
            Log.w(TAG, "Nominatim search error: ${e.message}")
        }

        // Merge results for the same building (within ~60 m), prefer names that match the search
        val merged = mutableListOf<MosqueEntity>()
        found.sortedByDescending { com.hamidiqbal.quransalah.data.model.mosqueMatchesSearch(query, it.name, it.address) }
            .forEach { m ->
                if (merged.none { calculateDistanceKm(it.latitude, it.longitude, m.latitude, m.longitude) < 0.06 }) merged += m
            }
        merged.sortedBy { it.distanceKm }.take(25)
    }

    /** Saves a mosque the user picked from an online search so it shows in the app from now on. */
    suspend fun saveFound(mosqueDao: MosqueDao, entity: MosqueEntity): Long = withContext(Dispatchers.IO) {
        val existing = mosqueDao.getPublicMosques().first()
            .firstOrNull { calculateDistanceKm(it.latitude, it.longitude, entity.latitude, entity.longitude) < 0.04 }
        existing?.id ?: mosqueDao.insertMosque(entity.copy(id = 0))
    }

    private fun postOverpass(query: String): JSONObject? {
        val conn = URL(OVERPASS_URL).openConnection() as HttpURLConnection
        conn.requestMethod = "POST"
        conn.connectTimeout = 10000
        conn.readTimeout = 25000
        conn.doOutput = true
        conn.setRequestProperty("Content-Type", "application/x-www-form-urlencoded")
        conn.setRequestProperty("User-Agent", "QuranSalahCompanion/1.5")
        OutputStreamWriter(conn.outputStream).use { it.write("data=" + java.net.URLEncoder.encode(query, "UTF-8")) }
        val ok = conn.responseCode == 200
        val body = if (ok) BufferedReader(InputStreamReader(conn.inputStream)).use { it.readText() } else null
        conn.disconnect()
        return body?.let { JSONObject(it) }
    }

    private fun entity(name: String, address: String, mLat: Double, mLon: Double, userLat: Double, userLon: Double): MosqueEntity {
        val dist = calculateDistanceKm(userLat, userLon, mLat, mLon)
        return MosqueEntity(
            id = 0,
            name = name,
            address = address,
            latitude = mLat,
            longitude = mLon,
            mapsUrl = "https://maps.google.com/?q=$mLat,$mLon",
            fajrTime = "", dhuhrTime = "", asrTime = "", maghribTime = "", ishaTime = "",
            jumuahTime1 = "", jumuahTime2 = "",
            contactPhone = "",
            hasWuduFacility = true,
            hasWomenPrayerArea = false,
            hasParking = false,
            hasWheelchairAccess = false,
            status = "APPROVED",
            managerEmail = "",
            managerName = "",
            isVisible = true,
            distanceKm = (dist * 10).roundToInt() / 10.0
        )
    }

    private fun generateLocalMosques(
        lat: Double,
        lon: Double,
        cityName: String,
        location: UserLocation
    ): List<MosqueEntity> {
        val prayerTimes = PrayerTimeCalculator.calculateTodayPrayerTimes(lat, lon, location.timeZoneOffsetHours)

        val templates = listOf(
            Triple(
                "$cityName Central Mosque & Islamic Cultural Center",
                "Main Central Boulevard, $cityName",
                Pair(0.0055, 0.0042) // ~0.7 km
            ),
            Triple(
                "Masjid Al-Noor (Community Center)",
                "42 Parkside Avenue, Near Station, $cityName",
                Pair(-0.0084, 0.0068) // ~1.2 km
            ),
            Triple(
                "Masjid Al-Falah & Islamic Academy",
                "15 Crescent Road, West District, $cityName",
                Pair(0.0125, -0.0095) // ~1.8 km
            ),
            Triple(
                "Baitul Mukarram Mosque",
                "88 Heritage Road, North Gate, $cityName",
                Pair(-0.0175, -0.0120) // ~2.5 km
            ),
            Triple(
                "Masjid Umar Ibn Al-Khattab",
                "Sector 7, Garden Enclave, $cityName",
                Pair(0.0220, 0.0185) // ~3.4 km
            )
        )

        return templates.mapIndexed { index, (name, address, offset) ->
            val mLat = lat + offset.first
            val mLon = lon + offset.second
            val dist = calculateDistanceKm(lat, lon, mLat, mLon)

            MosqueEntity(
                id = 0,
                name = name,
                address = address,
                latitude = mLat,
                longitude = mLon,
                mapsUrl = "https://maps.google.com/?q=$mLat,$mLon",
                fajrTime = "",
                dhuhrTime = if (index % 2 == 0) "01:15 PM" else "01:30 PM",
                asrTime = "",
                maghribTime = "",
                ishaTime = "",
                jumuahTime1 = "",
                jumuahTime2 = if (index == 0) "02:15 PM" else "",
                contactPhone = "+1 888 234 ${5000 + index * 123}",
                hasWuduFacility = true,
                hasWomenPrayerArea = index != 3,
                hasParking = index != 2,
                hasWheelchairAccess = true,
                status = "APPROVED",
                managerEmail = "board@${cityName.lowercase().replace(" ", "")}masjid.org",
                managerName = "Imam & Mosque Committee",
                isVisible = true,
                distanceKm = (dist * 10).roundToInt() / 10.0
            )
        }
    }

    private fun calculateDistanceKm(lat1: Double, lon1: Double, lat2: Double, lon2: Double): Double {
        val earthRadiusKm = 6371.0
        val dLat = Math.toRadians(lat2 - lat1)
        val dLon = Math.toRadians(lon2 - lon1)
        val a = sin(dLat / 2).pow(2.0) +
                cos(Math.toRadians(lat1)) * cos(Math.toRadians(lat2)) *
                sin(dLon / 2).pow(2.0)
        val c = 2 * atan2(sqrt(a), sqrt(1 - a))
        return earthRadiusKm * c
    }

    private fun offsetTimeString(timeStr: String, addMinutes: Int): String {
        return try {
            val parts = timeStr.trim().split(" ")
            val timeParts = parts[0].split(":")
            var hour = timeParts[0].toInt()
            var min = timeParts[1].toInt()
            val ampm = if (parts.size > 1) parts[1].uppercase() else "AM"

            if (ampm == "PM" && hour != 12) hour += 12
            if (ampm == "AM" && hour == 12) hour = 0

            var totalMinutes = hour * 60 + min + addMinutes
            totalMinutes = (totalMinutes) % (24 * 60)

            var newHour = totalMinutes / 60
            val newMin = totalMinutes % 60
            val newAmpm = if (newHour >= 12) "PM" else "AM"

            if (newHour > 12) newHour -= 12
            if (newHour == 0) newHour = 12

            String.format(Locale.US, "%02d:%02d %s", newHour, newMin, newAmpm)
        } catch (e: Exception) {
            timeStr
        }
    }
}
