package com.hamidiqbal.quransalah.data.model

import java.util.TimeZone

data class UserLocation(
    val cityName: String = "New Delhi",
    val countryName: String = "India",
    val latitude: Double = 28.6139,
    val longitude: Double = 77.2090,
    val timeZoneOffsetHours: Double = 5.5,
    val isAutoDetected: Boolean = false
) {
    val displayName: String
        get() = if (countryName.isNotBlank()) "$cityName, $countryName" else cityName

    val coordinatesDisplay: String
        get() = String.format(java.util.Locale.US, "%.2f°N, %.2f°E", latitude, longitude)

    companion object {
        fun getDefault(): UserLocation {
            return UserLocation(
                cityName = "New Delhi",
                countryName = "India",
                latitude = 28.6139,
                longitude = 77.2090,
                timeZoneOffsetHours = 5.5,
                isAutoDetected = false
            )
        }

        val PRESET_CITIES = listOf(
            UserLocation("Makkah", "Saudi Arabia", 21.4225, 39.8262, 3.0),
            UserLocation("Madinah", "Saudi Arabia", 24.5247, 39.5692, 3.0),
            UserLocation("Jerusalem", "Palestine", 31.7683, 35.2137, 3.0),
            UserLocation("Cairo", "Egypt", 30.0444, 31.2357, 2.0),
            UserLocation("Istanbul", "Turkey", 41.0082, 28.9784, 3.0),
            UserLocation("Dubai", "United Arab Emirates", 25.2048, 55.2708, 4.0),
            UserLocation("New Delhi", "India", 28.6139, 77.2090, 5.5),
            UserLocation("Karachi", "Pakistan", 24.8607, 67.0011, 5.0),
            UserLocation("Dhaka", "Bangladesh", 23.8103, 90.4125, 6.0),
            UserLocation("Jakarta", "Indonesia", -6.2088, 106.8456, 7.0),
            UserLocation("Kuala Lumpur", "Malaysia", 3.1390, 101.6869, 8.0),
            UserLocation("London", "United Kingdom", 51.5074, -0.1278, 1.0),
            UserLocation("New York", "United States", 40.7128, -74.0060, -4.0),
            UserLocation("Toronto", "Canada", 43.6532, -79.3832, -4.0),
            UserLocation("Sydney", "Australia", -33.8688, 151.2093, 10.0),
            UserLocation("Johannesburg", "South Africa", -26.2041, 28.0473, 2.0)
        )
    }
}
