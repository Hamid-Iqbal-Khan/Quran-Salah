package com.hamidiqbal.quransalah.data.qibla

import kotlin.math.*

object QiblaCalculator {

    // Holy Kaaba Coordinates (Mecca, Saudi Arabia)
    const val KAABA_LATITUDE = 21.422487
    const val KAABA_LONGITUDE = 39.826206

    // Tolerance in degrees to consider device aligned with Qibla
    const val ALIGNMENT_TOLERANCE_DEGREES = 3.5f

    /**
     * Calculates the great-circle forward bearing to the Holy Kaaba from the user's location.
     * Returns azimuth in degrees [0, 360) clockwise from True North.
     */
    fun calculateQiblaBearing(userLat: Double, userLng: Double): Double {
        val phi1 = Math.toRadians(userLat)
        val lambda1 = Math.toRadians(userLng)
        val phi2 = Math.toRadians(KAABA_LATITUDE)
        val lambda2 = Math.toRadians(KAABA_LONGITUDE)

        val deltaLambda = lambda2 - lambda1

        val y = sin(deltaLambda) * cos(phi2)
        val x = cos(phi1) * sin(phi2) - sin(phi1) * cos(phi2) * cos(deltaLambda)

        var bearing = Math.toDegrees(atan2(y, x))
        // Normalize to [0, 360)
        bearing = (bearing + 360.0) % 360.0
        return bearing
    }

    /**
     * Calculates the great-circle distance to the Holy Kaaba in kilometers.
     */
    fun calculateDistanceToKaabaKm(userLat: Double, userLng: Double): Double {
        val earthRadiusKm = 6371.0
        val dLat = Math.toRadians(KAABA_LATITUDE - userLat)
        val dLon = Math.toRadians(KAABA_LONGITUDE - userLng)

        val a = sin(dLat / 2).pow(2.0) +
                cos(Math.toRadians(userLat)) * cos(Math.toRadians(KAABA_LATITUDE)) *
                sin(dLon / 2).pow(2.0)

        val c = 2 * atan2(sqrt(a), sqrt(1 - a))
        return earthRadiusKm * c
    }

    /**
     * Calculates the shortest angle difference between the current device heading and Qibla bearing.
     * Returns value in range [-180, 180]:
     * Positive = Qibla is to the right (turn clockwise)
     * Negative = Qibla is to the left (turn counter-clockwise)
     */
    fun calculateAngleDifference(currentAzimuth: Float, qiblaBearing: Double): Float {
        var diff = (qiblaBearing.toFloat() - currentAzimuth) % 360f
        if (diff < -180f) diff += 360f
        if (diff > 180f) diff -= 360f
        return diff
    }

    /**
     * Relative angle on the compass dial (0 = pointing straight ahead to top of phone).
     */
    fun calculateRelativeQiblaAngle(currentAzimuth: Float, qiblaBearing: Double): Float {
        var angle = (qiblaBearing.toFloat() - currentAzimuth) % 360f
        if (angle < 0) angle += 360f
        return angle
    }

    /**
     * Checks if current heading is aligned with Qibla within tolerance.
     */
    fun isAligned(currentAzimuth: Float, qiblaBearing: Double): Boolean {
        val diff = abs(calculateAngleDifference(currentAzimuth, qiblaBearing))
        return diff <= ALIGNMENT_TOLERANCE_DEGREES
    }

    /**
     * Turn instruction and advice for user.
     */
    data class TurnAdvice(
        val diffDegrees: Float,
        val isAligned: Boolean,
        val instruction: String,
        val turnAngleAbsolute: Int
    )

    fun getTurnAdvice(currentAzimuth: Float, qiblaBearing: Double): TurnAdvice {
        val diff = calculateAngleDifference(currentAzimuth, qiblaBearing)
        val absDiff = abs(diff)
        val isAligned = absDiff <= ALIGNMENT_TOLERANCE_DEGREES

        val instruction = when {
            isAligned -> "You are facing the Holy Kaaba"
            diff > 0 -> "Turn ${absDiff.roundToInt()}° Right"
            else -> "Turn ${absDiff.roundToInt()}° Left"
        }

        return TurnAdvice(
            diffDegrees = diff,
            isAligned = isAligned,
            instruction = instruction,
            turnAngleAbsolute = absDiff.roundToInt()
        )
    }

    /**
     * Returns 16-point compass cardinal direction label (e.g. N, NNE, NE, E, etc.)
     */
    fun getCardinalDirection(degrees: Float): String {
        val directions = arrayOf(
            "N", "NNE", "NE", "ENE",
            "E", "ESE", "SE", "SSE",
            "S", "SSW", "SW", "WSW",
            "W", "WNW", "NW", "NNW"
        )
        val normalized = ((degrees % 360f) + 360f) % 360f
        val index = ((normalized + 11.25f) / 22.5f).toInt() % 16
        return directions[index]
    }
}
