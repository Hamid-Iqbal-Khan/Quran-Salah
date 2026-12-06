package com.example.ui.viewmodel

import android.content.Context
import android.content.Intent
import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.model.*
import com.example.data.repository.MosqueRepository
import com.example.data.salah.*
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlin.math.*

class SalahViewModel(
    private val mosqueRepository: MosqueRepository,
    val reminderManager: PrayerReminderManager? = null,
    val locationRepository: LocationRepository? = null,
    private val appContext: Context? = null
) : ViewModel() {

    // User Location
    val userLocation: StateFlow<UserLocation> = locationRepository?.userLocation
        ?: MutableStateFlow(UserLocation.getDefault()).asStateFlow()

    private val _isDetectingLocation = MutableStateFlow(false)
    val isDetectingLocation: StateFlow<Boolean> = _isDetectingLocation.asStateFlow()

    private val _locationMessage = MutableStateFlow<String?>(null)
    val locationMessage: StateFlow<String?> = _locationMessage.asStateFlow()

    private val _isFetchingLocalMosques = MutableStateFlow(false)
    val isFetchingLocalMosques: StateFlow<Boolean> = _isFetchingLocalMosques.asStateFlow()

    // Calculated Prayer Times for the user's location
    private val _prayerTimes = MutableStateFlow(calculateCurrentPrayerTimes())
    val prayerTimes: StateFlow<DailyPrayerTimes> = _prayerTimes.asStateFlow()

    val publicMosques: StateFlow<List<Mosque>> = mosqueRepository.publicMosques
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val defaultMosqueId: StateFlow<Long?> = mosqueRepository.defaultMosqueId

    // Prayer Reminders Settings
    val reminderSettings: StateFlow<PrayerReminderSettings> = reminderManager?.reminderSettings
        ?: MutableStateFlow(PrayerReminderSettings()).asStateFlow()

    val isPlayingSoundPreview: StateFlow<AdhanSoundOption?> = reminderManager?.isPlayingPreview
        ?: MutableStateFlow<AdhanSoundOption?>(null).asStateFlow()

    // Active scheduled alarm alerts list
    private val _scheduledAlarms = MutableStateFlow<List<ScheduledAlarmInfo>>(emptyList())
    val scheduledAlarms: StateFlow<List<ScheduledAlarmInfo>> = _scheduledAlarms.asStateFlow()

    // Mosque filters
    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    private val _filterWomenArea = MutableStateFlow(false)
    val filterWomenArea: StateFlow<Boolean> = _filterWomenArea.asStateFlow()

    private val _filterParking = MutableStateFlow(false)
    val filterParking: StateFlow<Boolean> = _filterParking.asStateFlow()

    private val _filterWheelchair = MutableStateFlow(false)
    val filterWheelchair: StateFlow<Boolean> = _filterWheelchair.asStateFlow()

    private val _selectedMosque = MutableStateFlow<Mosque?>(null)
    val selectedMosque: StateFlow<Mosque?> = _selectedMosque.asStateFlow()

    // Dynamic distance calculation helper
    private fun calculateDistanceBetween(lat1: Double, lon1: Double, lat2: Double, lon2: Double): Double {
        val earthRadiusKm = 6371.0
        val dLat = Math.toRadians(lat2 - lat1)
        val dLon = Math.toRadians(lon2 - lon1)
        val a = sin(dLat / 2).pow(2.0) +
                cos(Math.toRadians(lat1)) * cos(Math.toRadians(lat2)) *
                sin(dLon / 2).pow(2.0)
        val c = 2 * atan2(sqrt(a), sqrt(1 - a))
        return earthRadiusKm * c
    }

    // Nearby mosques sorted by real distance from user's current location
    val nearbyMosques: StateFlow<List<Mosque>> = combine(
        publicMosques,
        userLocation,
        defaultMosqueId,
        _searchQuery,
        _filterWomenArea,
        _filterParking,
        _filterWheelchair
    ) { args: Array<Any?> ->
        @Suppress("UNCHECKED_CAST")
        val mosques = args[0] as List<Mosque>
        val loc = args[1] as UserLocation
        val defId = args[2] as? Long
        val query = args[3] as String
        val women = args[4] as Boolean
        val parking = args[5] as Boolean
        val wheelchair = args[6] as Boolean

        mosques.map { mosque ->
            val dist = calculateDistanceBetween(loc.latitude, loc.longitude, mosque.latitude, mosque.longitude)
            mosque.copy(
                distanceKm = (dist * 10).roundToInt() / 10.0,
                isDefault = (defId != null && mosque.id == defId)
            )
        }.filter { mosque ->
            val matchesQuery = query.isBlank() ||
                    mosque.name.contains(query, ignoreCase = true) ||
                    mosque.address.contains(query, ignoreCase = true)
            val matchesWomen = !women || mosque.hasWomenPrayerArea
            val matchesParking = !parking || mosque.hasParking
            val matchesWheelchair = !wheelchair || mosque.hasWheelchairAccess
            matchesQuery && matchesWomen && matchesParking && matchesWheelchair
        }.sortedBy { it.distanceKm }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // Backward compatibility alias for filteredMosques
    val filteredMosques: StateFlow<List<Mosque>> = nearbyMosques

    // Default prayer mosque (user-selected or nearest one)
    val defaultMosque: StateFlow<Mosque?> = combine(
        publicMosques,
        userLocation,
        defaultMosqueId
    ) { mosques, loc, defId ->
        val mapped = mosques.map { m ->
            val dist = calculateDistanceBetween(loc.latitude, loc.longitude, m.latitude, m.longitude)
            m.copy(
                distanceKm = (dist * 10).roundToInt() / 10.0,
                isDefault = (defId != null && m.id == defId)
            )
        }.sortedBy { it.distanceKm }

        if (defId != null) {
            mapped.find { it.id == defId }?.copy(isDefault = true) ?: mapped.firstOrNull()?.copy(isDefault = true)
        } else {
            mapped.firstOrNull()?.copy(isDefault = true)
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    fun setDefaultMosque(mosque: Mosque) {
        mosqueRepository.setDefaultMosqueId(mosque.id)
        _locationMessage.value = "${mosque.name} set as your default prayer mosque"
    }

    fun openMapsDirections(context: Context, mosque: Mosque) {
        val uri = if (mosque.mapsUrl.isNotBlank()) {
            Uri.parse(mosque.mapsUrl)
        } else {
            Uri.parse("google.navigation:q=${mosque.latitude},${mosque.longitude}&mode=d")
        }
        val mapIntent = Intent(Intent.ACTION_VIEW, uri).apply {
            setPackage("com.google.android.apps.maps")
        }
        try {
            context.startActivity(mapIntent)
        } catch (e: Exception) {
            val fallbackUri = Uri.parse("https://www.google.com/maps/dir/?api=1&destination=${mosque.latitude},${mosque.longitude}")
            context.startActivity(Intent(Intent.ACTION_VIEW, fallbackUri))
        }
    }

    init {
        // Observe location changes to recalculate prayer times, refresh alarms and auto-fetch local mosques
        viewModelScope.launch {
            userLocation.collect { loc ->
                _prayerTimes.value = PrayerTimeCalculator.calculateTodayPrayerTimes(
                    latitude = loc.latitude,
                    longitude = loc.longitude,
                    timeZoneOffsetHours = loc.timeZoneOffsetHours
                )
                refreshScheduledAlarms()
                fetchLocalMosques(force = false)
            }
        }

        // Ticker to refresh prayer times countdown every 30 seconds
        viewModelScope.launch {
            while (isActive) {
                val loc = userLocation.value
                _prayerTimes.value = PrayerTimeCalculator.calculateTodayPrayerTimes(
                    latitude = loc.latitude,
                    longitude = loc.longitude,
                    timeZoneOffsetHours = loc.timeZoneOffsetHours
                )
                delay(30_000)
            }
        }

        // Auto-detect device location on startup if permission is already granted
        if (locationRepository?.hasLocationPermission() == true) {
            detectDeviceLocation()
        }

        // Ensure alarms are scheduled on launch
        scheduleAllPrayerAlarms()
        refreshScheduledAlarms()
    }

    /**
     * Automatically fetches mosques around the user's current coordinates/city.
     */
    fun fetchLocalMosques(force: Boolean = false) {
        val ctx = appContext ?: return
        val dao = mosqueRepository.mosqueDao
        val loc = userLocation.value

        viewModelScope.launch {
            _isFetchingLocalMosques.value = true
            try {
                val fetched = LocalMosqueFetcher.fetchAndStoreLocalMosques(ctx, loc, dao, force)
                if (fetched.isNotEmpty()) {
                    _locationMessage.value = "Found ${fetched.size} mosques near ${loc.cityName}"
                }
            } catch (e: Exception) {
                // Ignore network failure
            } finally {
                _isFetchingLocalMosques.value = false
            }
        }
    }

    private fun calculateCurrentPrayerTimes(): DailyPrayerTimes {
        val loc = userLocation.value
        return PrayerTimeCalculator.calculateTodayPrayerTimes(
            latitude = loc.latitude,
            longitude = loc.longitude,
            timeZoneOffsetHours = loc.timeZoneOffsetHours
        )
    }

    fun refreshScheduledAlarms() {
        appContext?.let { ctx ->
            _scheduledAlarms.value = PrayerNotificationScheduler.getNextScheduledAlarms(ctx)
        }
    }

    fun scheduleAllPrayerAlarms() {
        appContext?.let { ctx ->
            PrayerNotificationScheduler.scheduleAllPrayerAlarms(ctx)
            refreshScheduledAlarms()
        }
    }

    // Location controls
    fun updateUserLocation(location: UserLocation) {
        locationRepository?.saveLocation(location)
        _locationMessage.value = "Location updated to ${location.displayName}"
        scheduleAllPrayerAlarms()
        fetchLocalMosques(force = true)
    }

    fun detectDeviceLocation(onResult: (Boolean) -> Unit = {}) {
        val repo = locationRepository ?: run {
            onResult(false)
            return
        }
        _isDetectingLocation.value = true
        _locationMessage.value = "Detecting current GPS/Network location..."
        repo.detectDeviceLocation(viewModelScope) { loc ->
            _isDetectingLocation.value = false
            if (loc != null) {
                _locationMessage.value = "Detected: ${loc.displayName}"
                scheduleAllPrayerAlarms()
                fetchLocalMosques(force = true)
                onResult(true)
            } else {
                _locationMessage.value = "Unable to fetch GPS. Selected: ${userLocation.value.displayName}"
                onResult(false)
            }
        }
    }

    fun clearLocationMessage() {
        _locationMessage.value = null
    }

    fun triggerTestNotification(prayerName: String = "Fajr", soundOption: AdhanSoundOption? = null) {
        appContext?.let { ctx ->
            val sound = soundOption ?: reminderSettings.value.getSoundForPrayer(prayerName)
            PrayerNotificationScheduler.triggerInstantTestNotification(
                context = ctx,
                prayerName = prayerName,
                soundOption = sound
            )
            refreshScheduledAlarms()
        }
    }

    fun onSearchQueryChange(query: String) {
        _searchQuery.value = query
    }

    fun toggleFilterWomenArea() {
        _filterWomenArea.value = !_filterWomenArea.value
    }

    fun toggleFilterParking() {
        _filterParking.value = !_filterParking.value
    }

    fun toggleFilterWheelchair() {
        _filterWheelchair.value = !_filterWheelchair.value
    }

    fun selectMosque(mosque: Mosque?) {
        _selectedMosque.value = mosque
    }

    // Prayer Reminder Actions
    fun togglePrayerReminder(prayerName: String) {
        reminderManager?.togglePrayer(prayerName)
        scheduleAllPrayerAlarms()
    }

    fun setPrayerSound(prayerName: String, sound: AdhanSoundOption) {
        reminderManager?.setPrayerSound(prayerName, sound)
        scheduleAllPrayerAlarms()
    }

    fun setReminderOffset(offset: ReminderOffset) {
        reminderManager?.setOffset(offset)
        scheduleAllPrayerAlarms()
    }

    fun setVibrate(enabled: Boolean) {
        reminderManager?.setVibrate(enabled)
        scheduleAllPrayerAlarms()
    }

    fun previewSound(sound: AdhanSoundOption) {
        reminderManager?.playSoundPreview(sound, viewModelScope)
    }

    fun stopSoundPreview() {
        reminderManager?.stopPreview()
    }

    override fun onCleared() {
        super.onCleared()
        reminderManager?.stopPreview()
    }
}
