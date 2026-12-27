package com.hamidiqbal.quransalah.data.qibla

import android.content.Context
import android.hardware.GeomagneticField
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlin.math.abs

/**
 * Orientation and compass status data class
 */
data class CompassOrientationState(
    val azimuth: Float = 0f,            // 0..360 degrees (magnetic north)
    val trueAzimuth: Float = 0f,        // 0..360 degrees (True North adjusted via GeomagneticField)
    val pitch: Float = 0f,              // Device tilt front/back in degrees (-90 to 90)
    val roll: Float = 0f,               // Device tilt left/right in degrees (-180 to 180)
    val accuracy: Int = SensorManager.SENSOR_STATUS_ACCURACY_HIGH,
    val hasSensors: Boolean = true,
    val hasAccelerometer: Boolean = true,
    val hasMagnetometer: Boolean = true,
    val isFlat: Boolean = true,         // Device held reasonably flat
    val declination: Float = 0f         // Magnetic declination angle in degrees
)

/**
 * Advanced Qibla Sensor Manager.
 * Uses hardware sensor fusion (TYPE_ROTATION_VECTOR or TYPE_GEOMAGNETIC_ROTATION_VECTOR)
 * with fallback to Accelerometer + Magnetometer.
 * Supports tilt compensation and True North magnetic declination correction.
 */
class QiblaSensorManager(private val context: Context) : SensorEventListener {

    private val sensorManager = context.getSystemService(Context.SENSOR_SERVICE) as? SensorManager

    // Priority 1: Hardware-fused Rotation Vector (Gyro + Accel + Mag)
    private val rotationVectorSensor: Sensor? =
        sensorManager?.getDefaultSensor(Sensor.TYPE_ROTATION_VECTOR)

    // Priority 2: Geomagnetic Rotation Vector (Accel + Mag fused by OS)
    private val geomagneticVectorSensor: Sensor? =
        sensorManager?.getDefaultSensor(Sensor.TYPE_GEOMAGNETIC_ROTATION_VECTOR)

    // Priority 3: Discrete Accelerometer & Magnetometer
    private val accelerometer: Sensor? =
        sensorManager?.getDefaultSensor(Sensor.TYPE_ACCELEROMETER)
    private val magnetometer: Sensor? =
        sensorManager?.getDefaultSensor(Sensor.TYPE_MAGNETIC_FIELD)

    val hasAccelerometer: Boolean = accelerometer != null || rotationVectorSensor != null
    val hasMagnetometer: Boolean = magnetometer != null || rotationVectorSensor != null
    val hasSensors: Boolean = (rotationVectorSensor != null) ||
            (geomagneticVectorSensor != null) ||
            (accelerometer != null && magnetometer != null)

    private val _orientationState = MutableStateFlow(
        CompassOrientationState(
            hasSensors = hasSensors,
            hasAccelerometer = hasAccelerometer,
            hasMagnetometer = hasMagnetometer
        )
    )
    val orientationState: StateFlow<CompassOrientationState> = _orientationState.asStateFlow()

    private var gravity = FloatArray(3)
    private var geomagnetic = FloatArray(3)
    private var hasGravity = false
    private var hasGeomagnetic = false

    private val rotationMatrix = FloatArray(9)
    private val remappedMatrix = FloatArray(9)
    private val orientation = FloatArray(3)

    private var smoothedAzimuth = 0f
    private var isFirstReading = true
    private var currentDeclination = 0f
    private var isListening = false

    fun setUserCoordinates(latitude: Double, longitude: Double) {
        try {
            val geoField = GeomagneticField(
                latitude.toFloat(),
                longitude.toFloat(),
                0f,
                System.currentTimeMillis()
            )
            currentDeclination = geoField.declination
            // Recalculate true azimuth with new declination
            val current = _orientationState.value
            val trueAz = (current.azimuth + currentDeclination + 360f) % 360f
            _orientationState.value = current.copy(
                trueAzimuth = trueAz,
                declination = currentDeclination
            )
        } catch (e: Exception) {
            currentDeclination = 0f
        }
    }

    fun startListening() {
        if (isListening || sensorManager == null) return

        isFirstReading = true

        when {
            rotationVectorSensor != null -> {
                sensorManager.registerListener(this, rotationVectorSensor, SensorManager.SENSOR_DELAY_UI)
            }
            geomagneticVectorSensor != null -> {
                sensorManager.registerListener(this, geomagneticVectorSensor, SensorManager.SENSOR_DELAY_UI)
            }
            else -> {
                accelerometer?.let {
                    sensorManager.registerListener(this, it, SensorManager.SENSOR_DELAY_UI)
                }
                magnetometer?.let {
                    sensorManager.registerListener(this, it, SensorManager.SENSOR_DELAY_UI)
                }
            }
        }
        isListening = true
    }

    fun stopListening() {
        if (!isListening || sensorManager == null) return
        sensorManager.unregisterListener(this)
        isListening = false
    }

    override fun onSensorChanged(event: SensorEvent?) {
        if (event == null) return

        var hasNewOrientation = false

        when (event.sensor.type) {
            Sensor.TYPE_ROTATION_VECTOR, Sensor.TYPE_GEOMAGNETIC_ROTATION_VECTOR -> {
                SensorManager.getRotationMatrixFromVector(rotationMatrix, event.values)
                hasNewOrientation = true
            }
            Sensor.TYPE_ACCELEROMETER -> {
                // Light filter for gravity vector
                for (i in 0..2) {
                    gravity[i] = gravity[i] + 0.35f * (event.values[i] - gravity[i])
                }
                hasGravity = true
                if (hasGravity && hasGeomagnetic) {
                    hasNewOrientation = SensorManager.getRotationMatrix(
                        rotationMatrix,
                        null,
                        gravity,
                        geomagnetic
                    )
                }
            }
            Sensor.TYPE_MAGNETIC_FIELD -> {
                // Light filter for magnetic vector
                for (i in 0..2) {
                    geomagnetic[i] = geomagnetic[i] + 0.35f * (event.values[i] - geomagnetic[i])
                }
                hasGeomagnetic = true
                if (hasGravity && hasGeomagnetic) {
                    hasNewOrientation = SensorManager.getRotationMatrix(
                        rotationMatrix,
                        null,
                        gravity,
                        geomagnetic
                    )
                }
            }
        }

        if (hasNewOrientation) {
            // First check pitch from raw matrix
            SensorManager.getOrientation(rotationMatrix, orientation)
            val rawPitchDeg = Math.toDegrees(orientation[1].toDouble()).toFloat()
            val rawRollDeg = Math.toDegrees(orientation[2].toDouble()).toFloat()

            // Tilt compensation:
            // When device is held upright in portrait mode (pitch tilted between 25° and 80°),
            // remap coordinate system so the screen's Y axis points forward.
            val targetMatrix = if (abs(rawPitchDeg) in 25f..80f) {
                SensorManager.remapCoordinateSystem(
                    rotationMatrix,
                    SensorManager.AXIS_X,
                    SensorManager.AXIS_Z,
                    remappedMatrix
                )
                remappedMatrix
            } else {
                rotationMatrix
            }

            SensorManager.getOrientation(targetMatrix, orientation)

            // Azimuth in degrees [0, 360)
            var rawAzimuthDeg = Math.toDegrees(orientation[0].toDouble()).toFloat()
            if (rawAzimuthDeg < 0) {
                rawAzimuthDeg += 360f
            }

            // Smooth angle
            if (isFirstReading) {
                smoothedAzimuth = rawAzimuthDeg
                isFirstReading = false
            } else {
                smoothedAzimuth = smoothAngle(smoothedAzimuth, rawAzimuthDeg, 0.40f)
            }

            // True North adjustment using local magnetic declination
            var trueAzimuth = (smoothedAzimuth + currentDeclination) % 360f
            if (trueAzimuth < 0) {
                trueAzimuth += 360f
            }

            // Check if device is kept reasonably flat (pitch and roll < 40°)
            val isFlat = abs(rawPitchDeg) < 40f && abs(rawRollDeg) < 40f

            _orientationState.value = _orientationState.value.copy(
                azimuth = smoothedAzimuth,
                trueAzimuth = trueAzimuth,
                pitch = rawPitchDeg,
                roll = rawRollDeg,
                accuracy = event.accuracy,
                isFlat = isFlat,
                declination = currentDeclination
            )
        }
    }

    override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) {
        _orientationState.value = _orientationState.value.copy(accuracy = accuracy)
    }

    /**
     * Circular angle smoothing avoiding spinning across 0/360 boundary.
     */
    private fun smoothAngle(prevAngle: Float, newAngle: Float, factor: Float): Float {
        var diff = (newAngle - prevAngle) % 360f
        if (diff < -180f) diff += 360f
        if (diff > 180f) diff -= 360f
        var result = (prevAngle + diff * factor) % 360f
        if (result < 0) result += 360f
        return result
    }
}
