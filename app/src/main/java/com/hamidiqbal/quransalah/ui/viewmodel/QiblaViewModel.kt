package com.hamidiqbal.quransalah.ui.viewmodel

import android.content.Context
import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.hamidiqbal.quransalah.data.model.UserLocation
import com.hamidiqbal.quransalah.data.qibla.CompassOrientationState
import com.hamidiqbal.quransalah.data.qibla.QiblaCalculator
import com.hamidiqbal.quransalah.data.qibla.QiblaSensorManager
import com.hamidiqbal.quransalah.data.salah.LocationRepository
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

data class QiblaUiState(
    val userLocation: UserLocation = UserLocation.getDefault(),
    val qiblaBearing: Double = 0.0,
    val distanceKm: Double = 0.0,
    val distanceMiles: Double = 0.0,
    val currentHeading: Float = 0f,
    val relativeQiblaAngle: Float = 0f,
    val isAligned: Boolean = false,
    val isDeviceFlat: Boolean = true,
    val pitch: Float = 0f,
    val roll: Float = 0f,
    val accuracy: Int = 3,
    val hasSensors: Boolean = true,
    val hasAccelerometer: Boolean = true,
    val hasMagnetometer: Boolean = true,
    val isSimulationMode: Boolean = false,
    val turnInstruction: String = "",
    val turnAngleAbsolute: Int = 0,
    val turnDifference: Float = 0f,
    val cardinalHeading: String = "N",
    val isDetectingGps: Boolean = false,
    val statusMessage: String? = null
)

class QiblaViewModel(
    val locationRepository: LocationRepository? = null,
    private val appContext: Context? = null
) : ViewModel() {

    private val sensorManager = appContext?.let { QiblaSensorManager(it) }

    val userLocation: StateFlow<UserLocation> = locationRepository?.userLocation
        ?: MutableStateFlow(UserLocation.getDefault()).asStateFlow()

    private val _isSimulationMode = MutableStateFlow(sensorManager?.hasSensors != true)
    val isSimulationMode: StateFlow<Boolean> = _isSimulationMode.asStateFlow()

    private val _simulationHeading = MutableStateFlow(0f)
    val simulationHeading: StateFlow<Float> = _simulationHeading.asStateFlow()

    private val _isDetectingGps = MutableStateFlow(false)
    val isDetectingGps: StateFlow<Boolean> = _isDetectingGps.asStateFlow()

    private val _statusMessage = MutableStateFlow<String?>(null)
    val statusMessage: StateFlow<String?> = _statusMessage.asStateFlow()

    private var lastVibratedTime = 0L
    private var wasPreviouslyAligned = false

    private val vibrator: Vibrator? = appContext?.let { ctx ->
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            val vibratorManager = ctx.getSystemService(Context.VIBRATOR_MANAGER_SERVICE) as? VibratorManager
            vibratorManager?.defaultVibrator
        } else {
            @Suppress("DEPRECATION")
            ctx.getSystemService(Context.VIBRATOR_SERVICE) as? Vibrator
        }
    }

    private val _uiState = MutableStateFlow(QiblaUiState())
    val uiState: StateFlow<QiblaUiState> = _uiState.asStateFlow()

    init {
        // Observe location to recalculate Qibla bearing and update sensor declination
        viewModelScope.launch {
            userLocation.collect { loc ->
                sensorManager?.setUserCoordinates(loc.latitude, loc.longitude)
                updateCalculations()
            }
        }

        // Observe sensor orientation
        sensorManager?.let { sm ->
            viewModelScope.launch {
                sm.orientationState.collect {
                    updateCalculations()
                }
            }
        }

        // Observe simulation heading
        viewModelScope.launch {
            _simulationHeading.collect {
                updateCalculations()
            }
        }

        // Observe simulation mode
        viewModelScope.launch {
            _isSimulationMode.collect {
                updateCalculations()
            }
        }
    }

    fun startSensors() {
        if (!_isSimulationMode.value) {
            sensorManager?.startListening()
        }
    }

    fun stopSensors() {
        sensorManager?.stopListening()
    }

    private fun updateCalculations() {
        val loc = userLocation.value
        val bearing = QiblaCalculator.calculateQiblaBearing(loc.latitude, loc.longitude)
        val distKm = QiblaCalculator.calculateDistanceToKaabaKm(loc.latitude, loc.longitude)
        val distMiles = distKm * 0.621371

        val sensorState = sensorManager?.orientationState?.value ?: CompassOrientationState(
            hasSensors = false,
            hasAccelerometer = false,
            hasMagnetometer = false
        )

        val simMode = _isSimulationMode.value || !sensorState.hasSensors
        val effectiveHeading = if (simMode) {
            _simulationHeading.value
        } else {
            if (sensorState.trueAzimuth != 0f) sensorState.trueAzimuth else sensorState.azimuth
        }

        val relativeAngle = QiblaCalculator.calculateRelativeQiblaAngle(effectiveHeading, bearing)
        val turnAdvice = QiblaCalculator.getTurnAdvice(effectiveHeading, bearing)
        val cardinal = QiblaCalculator.getCardinalDirection(effectiveHeading)

        // Haptic feedback when newly aligned
        if (turnAdvice.isAligned) {
            val now = System.currentTimeMillis()
            if (!wasPreviouslyAligned && (now - lastVibratedTime > 1500)) {
                triggerAlignmentHaptic()
                lastVibratedTime = now
            }
            wasPreviouslyAligned = true
        } else {
            wasPreviouslyAligned = false
        }

        _uiState.value = QiblaUiState(
            userLocation = loc,
            qiblaBearing = bearing,
            distanceKm = distKm,
            distanceMiles = distMiles,
            currentHeading = effectiveHeading,
            relativeQiblaAngle = relativeAngle,
            isAligned = turnAdvice.isAligned,
            isDeviceFlat = if (simMode) true else sensorState.isFlat,
            pitch = sensorState.pitch,
            roll = sensorState.roll,
            accuracy = sensorState.accuracy,
            hasSensors = sensorState.hasSensors,
            hasAccelerometer = sensorState.hasAccelerometer,
            hasMagnetometer = sensorState.hasMagnetometer,
            isSimulationMode = simMode,
            turnInstruction = turnAdvice.instruction,
            turnAngleAbsolute = turnAdvice.turnAngleAbsolute,
            turnDifference = turnAdvice.diffDegrees,
            cardinalHeading = cardinal,
            isDetectingGps = _isDetectingGps.value,
            statusMessage = _statusMessage.value
        )
    }

    private fun triggerAlignmentHaptic() {
        try {
            vibrator?.let { vib ->
                if (vib.hasVibrator()) {
                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                        val effect = VibrationEffect.createWaveform(
                            longArrayOf(0, 70, 50, 90),
                            intArrayOf(0, 180, 0, 255),
                            -1
                        )
                        vib.vibrate(effect)
                    } else {
                        @Suppress("DEPRECATION")
                        vib.vibrate(100)
                    }
                }
            }
        } catch (e: Exception) {
            // Ignore vibration error
        }
    }

    fun setSimulationHeading(degrees: Float) {
        var norm = (degrees % 360f)
        if (norm < 0) norm += 360f
        _simulationHeading.value = norm
    }

    fun toggleSimulationMode() {
        val next = !_isSimulationMode.value
        _isSimulationMode.value = next
        if (next) {
            sensorManager?.stopListening()
            _statusMessage.value = "Manual Compass Calibration Mode enabled"
        } else {
            sensorManager?.startListening()
            _statusMessage.value = "Hardware Sensor Mode enabled"
        }
    }

    fun setLocation(location: UserLocation) {
        locationRepository?.saveLocation(location)
        _statusMessage.value = "Location set to ${location.displayName}"
    }

    fun detectGpsLocation() {
        val repo = locationRepository ?: return
        _isDetectingGps.value = true
        _statusMessage.value = "Detecting current GPS coordinates..."
        repo.detectDeviceLocation(viewModelScope) { loc ->
            _isDetectingGps.value = false
            if (loc != null) {
                _statusMessage.value = "GPS Location set to ${loc.displayName}"
            } else {
                _statusMessage.value = "Could not fetch GPS. Using ${userLocation.value.displayName}"
            }
        }
    }

    fun clearStatusMessage() {
        _statusMessage.value = null
    }

    override fun onCleared() {
        super.onCleared()
        sensorManager?.stopListening()
    }
}
