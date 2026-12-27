package com.hamidiqbal.quransalah.data.salah

import android.annotation.SuppressLint
import android.content.Context
import android.location.Geocoder
import android.location.Location
import android.location.LocationListener
import android.location.LocationManager
import android.os.Build
import android.os.Bundle
import android.os.Looper
import androidx.core.content.ContextCompat
import com.hamidiqbal.quransalah.data.model.UserLocation
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.util.Locale
import java.util.TimeZone

class LocationRepository(private val context: Context) {

    private val prefs = context.getSharedPreferences("user_location_prefs", Context.MODE_PRIVATE)

    private val _userLocation = MutableStateFlow(loadLocation())
    val userLocation: StateFlow<UserLocation> = _userLocation.asStateFlow()

    private fun writeLocationToPrefs(location: UserLocation) {
        prefs.edit()
            .putString("user_location_city", location.cityName)
            .putString("user_location_country", location.countryName)
            .putFloat("user_location_lat", location.latitude.toFloat())
            .putFloat("user_location_lon", location.longitude.toFloat())
            .putFloat("user_location_tz_offset", location.timeZoneOffsetHours.toFloat())
            .putBoolean("user_location_auto", location.isAutoDetected)
            .apply()
    }

    private fun loadLocation(): UserLocation {
        val hasSaved = prefs.contains("user_location_lat")
        if (!hasSaved) {
            val def = UserLocation.getDefault()
            writeLocationToPrefs(def)
            return def
        }
        val defaultTz = TimeZone.getDefault().rawOffset / 3600000.0
        val city = prefs.getString("user_location_city", "New Delhi") ?: "New Delhi"
        val preset = UserLocation.PRESET_CITIES.find { it.cityName.equals(city, ignoreCase = true) }
        val tzOffset = preset?.timeZoneOffsetHours ?: prefs.getFloat("user_location_tz_offset", defaultTz.toFloat()).toDouble()

        return UserLocation(
            cityName = city,
            countryName = prefs.getString("user_location_country", "India") ?: "India",
            latitude = prefs.getFloat("user_location_lat", 28.6139f).toDouble(),
            longitude = prefs.getFloat("user_location_lon", 77.2090f).toDouble(),
            timeZoneOffsetHours = tzOffset,
            isAutoDetected = prefs.getBoolean("user_location_auto", false)
        )
    }

    fun saveLocation(location: UserLocation) {
        writeLocationToPrefs(location)
        _userLocation.value = location
    }

    fun hasLocationPermission(): Boolean {
        val fine = ContextCompat.checkSelfPermission(
            context,
            android.Manifest.permission.ACCESS_FINE_LOCATION
        ) == android.content.pm.PackageManager.PERMISSION_GRANTED

        val coarse = ContextCompat.checkSelfPermission(
            context,
            android.Manifest.permission.ACCESS_COARSE_LOCATION
        ) == android.content.pm.PackageManager.PERMISSION_GRANTED

        return fine || coarse
    }

    @SuppressLint("MissingPermission")
    fun detectDeviceLocation(
        scope: CoroutineScope,
        onComplete: (UserLocation?) -> Unit
    ) {
        if (!hasLocationPermission()) {
            onComplete(null)
            return
        }

        val lm = context.getSystemService(Context.LOCATION_SERVICE) as? LocationManager
        if (lm == null) {
            onComplete(null)
            return
        }

        // Try last known location first from GPS or Network
        var bestLocation: Location? = null
        try {
            val gpsLocation = lm.getLastKnownLocation(LocationManager.GPS_PROVIDER)
            val netLocation = lm.getLastKnownLocation(LocationManager.NETWORK_PROVIDER)
            val passiveLocation = lm.getLastKnownLocation(LocationManager.PASSIVE_PROVIDER)

            bestLocation = when {
                gpsLocation != null && netLocation != null -> {
                    if (gpsLocation.time > netLocation.time) gpsLocation else netLocation
                }
                gpsLocation != null -> gpsLocation
                netLocation != null -> netLocation
                else -> passiveLocation
            }
        } catch (e: Exception) {
            // Ignore permission issues
        }

        // Deliver a result exactly once (fresh fix, timeout fallback or error)
        val delivered = java.util.concurrent.atomic.AtomicBoolean(false)
        fun publish(location: Location?) {
            if (!delivered.compareAndSet(false, true)) return
            if (location == null) {
                onComplete(null)
                return
            }
            scope.launch {
                val loc = resolveLocationDetails(location.latitude, location.longitude, true)
                saveLocation(loc)
                withContext(Dispatchers.Main) {
                    onComplete(loc)
                }
            }
        }

        // A recent cached position (under 5 minutes old) is accurate enough for Qibla & prayer times
        val cached = bestLocation
        if (cached != null && System.currentTimeMillis() - cached.time < 5 * 60 * 1000L) {
            publish(cached)
            return
        }

        // Otherwise ask the device for a fresh fix of where it is right now
        try {
            val provider = if (lm.isProviderEnabled(LocationManager.NETWORK_PROVIDER)) {
                LocationManager.NETWORK_PROVIDER
            } else if (lm.isProviderEnabled(LocationManager.GPS_PROVIDER)) {
                LocationManager.GPS_PROVIDER
            } else {
                null
            }

            if (provider != null) {
                val listener = object : LocationListener {
                    override fun onLocationChanged(location: Location) {
                        try {
                            lm.removeUpdates(this)
                        } catch (e: Exception) { }
                        publish(location)
                    }

                    @Deprecated("Deprecated in Java")
                    override fun onStatusChanged(provider: String?, status: Int, extras: Bundle?) { }
                    override fun onProviderEnabled(provider: String) { }
                    override fun onProviderDisabled(provider: String) { }
                }

                lm.requestSingleUpdate(provider, listener, Looper.getMainLooper())

                // No fresh fix within 15 s (e.g. indoors): fall back to the older cached position
                android.os.Handler(Looper.getMainLooper()).postDelayed({
                    if (!delivered.get()) {
                        try {
                            lm.removeUpdates(listener)
                        } catch (e: Exception) { }
                        publish(cached)
                    }
                }, 15_000L)
            } else {
                publish(cached)
            }
        } catch (e: Exception) {
            publish(cached)
        }
    }

    suspend fun resolveLocationDetails(
        lat: Double,
        lon: Double,
        isAuto: Boolean
    ): UserLocation = withContext(Dispatchers.IO) {
        var city = ""
        var country = ""

        try {
            if (Geocoder.isPresent()) {
                val geocoder = Geocoder(context, Locale.getDefault())
                val addresses = geocoder.getFromLocation(lat, lon, 1)
                if (!addresses.isNullOrEmpty()) {
                    val addr = addresses[0]
                    city = addr.locality ?: addr.subAdminArea ?: addr.adminArea ?: ""
                    country = addr.countryName ?: ""
                }
            }
        } catch (e: Exception) {
            // Geocoder may fail without network
        }

        if (city.isBlank()) {
            city = String.format(Locale.US, "%.2f°N, %.2f°E", lat, lon)
        }

        val tzOffset = TimeZone.getDefault().rawOffset / 3600000.0

        UserLocation(
            cityName = city,
            countryName = country,
            latitude = lat,
            longitude = lon,
            timeZoneOffsetHours = tzOffset,
            isAutoDetected = isAuto
        )
    }
}
