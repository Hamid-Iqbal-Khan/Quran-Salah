package com.hamidiqbal.quransalah.ui.viewmodel

import android.content.Context
import android.content.Intent
import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.hamidiqbal.quransalah.data.model.*
import com.hamidiqbal.quransalah.data.repository.MosqueRepository
import com.hamidiqbal.quransalah.data.salah.*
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

    // Approved community mosques (added by users, verified by an Admin) from the cloud
    private val _communityMosques = MutableStateFlow<List<Mosque>>(emptyList())
    val communityMosques: StateFlow<List<Mosque>> = _communityMosques.asStateFlow()

    /** OpenStreetMap mosques cached on the phone + approved community mosques. */
    val publicMosques: StateFlow<List<Mosque>> = combine(
        mosqueRepository.publicMosques,
        _communityMosques
    ) { osm, community ->
        // A community entry replaces an OpenStreetMap pin for the same building (within ~80 m)
        val osmFiltered = osm.filter { o ->
            community.none { c -> calculateDistanceBetween(o.latitude, o.longitude, c.latitude, c.longitude) < 0.08 }
        }
        community + osmFiltered
    }.stateIn(viewModelScope, SharingStarted.Eagerly, emptyList())

    // Signed-in user (set by MainActivity) — needed to submit a mosque
    private var currentUserId: String? = null
    private var currentUserName: String = ""
    private var currentUserContact: String = ""

    private val _isSignedIn = MutableStateFlow(false)
    val isSignedIn: StateFlow<Boolean> = _isSignedIn.asStateFlow()

    val isCloudAvailable: Boolean
        get() = mosqueRepository.isCloudAvailable

    fun setCurrentUser(userId: String?, name: String, contact: String) {
        currentUserId = userId
        currentUserName = name
        currentUserContact = contact
        _isSignedIn.value = userId != null
    }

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
                    mosque.address.contains(query, ignoreCase = true) ||
                    mosqueMatchesSearch(query, mosque.name, mosque.address)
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

        // Use the chosen mosque while you're near it (within 1 km); after moving away, use the nearest one
        val chosen = defId?.let { id -> mapped.find { it.id == id } }
        if (chosen != null && chosen.distanceKm <= DEFAULT_MOSQUE_RADIUS_KM) {
            chosen.copy(isDefault = true)
        } else {
            mapped.firstOrNull()?.copy(isDefault = true)
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    /**
     * Prayer times to show: the default mosque's own jamaat times when it has them
     * (and you're within 1 km of it), otherwise the calculated Hanafi times.
     */
    val displayPrayerTimes: StateFlow<DailyPrayerTimes> = combine(_prayerTimes, defaultMosque) { times, mosque ->
        if (mosque != null && mosque.distanceKm <= DEFAULT_MOSQUE_RADIUS_KM) times.withMosqueTimes(mosque) else times
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), _prayerTimes.value)

    // ---- Add a mosque (any signed-in user) ----

    private val _submitState = MutableStateFlow<String?>(null)
    /** null = idle, "SENDING", "SENT" or an error message. */
    val submitState: StateFlow<String?> = _submitState.asStateFlow()

    fun submitMosque(mosque: Mosque) {
        val uid = currentUserId
        if (uid == null) {
            _submitState.value = "Please sign in from the Profile tab to add a mosque."
            return
        }
        if (mosque.name.isBlank()) {
            _submitState.value = "Please enter the mosque's name."
            return
        }
        viewModelScope.launch {
            _submitState.value = "SENDING"
            val error = mosqueRepository.submitCommunityMosque(mosque, uid, currentUserName, currentUserContact)
            _submitState.value = error ?: "SENT"
        }
    }

    fun clearSubmitState() {
        _submitState.value = null
    }

    // All approved user-added mosques (last download), kept on the phone so they also show offline
    private var approvedAll: List<Mosque> = loadApprovedCache()
    private var lastApprovedFetch = 0L
    private var lastFetchLat = Double.NaN
    private var lastFetchLng = Double.NaN

    init {
        showApprovedNearby()
    }

    private fun showApprovedNearby() {
        val loc = userLocation.value
        _communityMosques.value = approvedAll.filter {
            calculateDistanceBetween(loc.latitude, loc.longitude, it.latitude, it.longitude) <= COMMUNITY_RADIUS_KM
        }
    }

    /**
     * Loads mosques approved by the Admin (with their jamaat times) for everyone near the user.
     * Downloads again when forced, after 10 minutes, or after moving 5 km; otherwise reuses the last list.
     */
    fun refreshCommunityMosques(force: Boolean = false) {
        showApprovedNearby()
        if (!mosqueRepository.isCloudAvailable) return
        val loc = userLocation.value
        val movedKm = if (lastFetchLat.isNaN()) Double.MAX_VALUE
        else calculateDistanceBetween(lastFetchLat, lastFetchLng, loc.latitude, loc.longitude)
        if (!force && System.currentTimeMillis() - lastApprovedFetch < 10 * 60_000L && movedKm < 5.0) return
        viewModelScope.launch {
            val fresh = mosqueRepository.fetchApprovedCommunityMosques()
            lastApprovedFetch = System.currentTimeMillis()
            lastFetchLat = loc.latitude
            lastFetchLng = loc.longitude
            if (fresh.isNotEmpty() || approvedAll.isEmpty()) {
                approvedAll = fresh
                saveApprovedCache(fresh)
            }
            showApprovedNearby()
        }
    }

    private fun approvedPrefs() = appContext?.getSharedPreferences("community_mosques_cache", Context.MODE_PRIVATE)

    private fun saveApprovedCache(list: List<Mosque>) {
        val arr = org.json.JSONArray()
        list.forEach { m ->
            arr.put(
                org.json.JSONObject()
                    .put("id", m.id).put("remoteId", m.remoteId).put("name", m.name).put("address", m.address)
                    .put("lat", m.latitude).put("lng", m.longitude).put("mapsUrl", m.mapsUrl)
                    .put("fajr", m.fajrTime).put("dhuhr", m.dhuhrTime).put("asr", m.asrTime)
                    .put("maghrib", m.maghribTime).put("isha", m.ishaTime).put("jumuah", m.jumuahTime1)
                    .put("phone", m.contactPhone).put("women", m.hasWomenPrayerArea)
                    .put("parking", m.hasParking).put("wheelchair", m.hasWheelchairAccess)
            )
        }
        approvedPrefs()?.edit()?.putString("list", arr.toString())?.apply()
    }

    private fun loadApprovedCache(): List<Mosque> = runCatching {
        val arr = org.json.JSONArray(approvedPrefs()?.getString("list", null) ?: return emptyList())
        (0 until arr.length()).map { i ->
            val o = arr.getJSONObject(i)
            Mosque(
                id = o.getLong("id"),
                remoteId = o.optString("remoteId"),
                name = o.optString("name"),
                address = o.optString("address"),
                latitude = o.getDouble("lat"),
                longitude = o.getDouble("lng"),
                mapsUrl = o.optString("mapsUrl"),
                fajrTime = o.optString("fajr"),
                dhuhrTime = o.optString("dhuhr"),
                asrTime = o.optString("asr"),
                maghribTime = o.optString("maghrib"),
                ishaTime = o.optString("isha"),
                jumuahTime1 = o.optString("jumuah"),
                contactPhone = o.optString("phone"),
                hasWomenPrayerArea = o.optBoolean("women"),
                hasParking = o.optBoolean("parking"),
                hasWheelchairAccess = o.optBoolean("wheelchair"),
                status = com.hamidiqbal.quransalah.data.model.MosqueStatus.APPROVED
            )
        }
    }.getOrDefault(emptyList())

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
                refreshCommunityMosques()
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
    // ---- Mosque search: the app's own list first, then online around the user ----

    data class MosqueSearchState(
        val query: String = "",
        val inApp: List<Mosque> = emptyList(),
        val online: List<Mosque> = emptyList(),
        val searchingOnline: Boolean = false,
        val onlineSearched: Boolean = false
    )

    private val _mosqueSearch = MutableStateFlow(MosqueSearchState())
    val mosqueSearch: StateFlow<MosqueSearchState> = _mosqueSearch.asStateFlow()
    private var onlineSearchJob: kotlinx.coroutines.Job? = null

    /** Searches the app's list as you type; goes online by itself when nothing is found in the app. */
    fun searchMosques(query: String) {
        val loc = userLocation.value
        val inApp = if (query.isBlank()) emptyList() else publicMosques.value
            .filter { mosqueMatchesSearch(query, it.name, it.address) || it.name.contains(query.trim(), ignoreCase = true) }
            .map { m ->
                val dist = calculateDistanceBetween(loc.latitude, loc.longitude, m.latitude, m.longitude)
                m.copy(distanceKm = (dist * 10).roundToInt() / 10.0, isDefault = m.id == defaultMosqueId.value)
            }
            .sortedBy { it.distanceKm }
        onlineSearchJob?.cancel()
        _mosqueSearch.value = MosqueSearchState(query = query, inApp = inApp)
        if (query.trim().length >= 3 && inApp.isEmpty()) {
            onlineSearchJob = viewModelScope.launch {
                delay(700) // wait until the user stops typing
                runOnlineSearch(query)
            }
        }
    }

    /** "Search online" button: looks the name up on the internet even when the app has matches. */
    fun searchMosquesOnline() {
        val q = _mosqueSearch.value.query
        if (q.isBlank()) return
        onlineSearchJob?.cancel()
        onlineSearchJob = viewModelScope.launch { runOnlineSearch(q) }
    }

    private suspend fun runOnlineSearch(query: String) {
        val ctx = appContext ?: return
        _mosqueSearch.value = _mosqueSearch.value.copy(searchingOnline = true)
        val results = try {
            LocalMosqueFetcher.searchOnline(ctx, query, userLocation.value)
        } catch (e: Exception) {
            emptyList()
        }
        if (_mosqueSearch.value.query != query) return
        val inApp = _mosqueSearch.value.inApp
        val online = results
            // hide results that are the same building as a mosque already shown from the app
            .filter { r -> inApp.none { calculateDistanceBetween(it.latitude, it.longitude, r.latitude, r.longitude) < 0.06 } }
            .mapIndexed { i, e ->
                Mosque(
                    id = -(1000L + i), // temporary id until saved
                    name = e.name,
                    address = e.address,
                    latitude = e.latitude,
                    longitude = e.longitude,
                    mapsUrl = e.mapsUrl,
                    hasWomenPrayerArea = false,
                    hasParking = false,
                    hasWheelchairAccess = false,
                    distanceKm = e.distanceKm
                )
            }
        _mosqueSearch.value = _mosqueSearch.value.copy(online = online, searchingOnline = false, onlineSearched = true)
    }

    fun clearMosqueSearch() {
        onlineSearchJob?.cancel()
        _mosqueSearch.value = MosqueSearchState()
    }

    /**
     * Makes a search result your default mosque. A result found online is saved into the app first,
     * so it shows in your nearby list from now on.
     */
    fun chooseSearchResult(mosque: Mosque, onSaved: (Mosque) -> Unit = {}) {
        viewModelScope.launch {
            val saved = if (mosque.id < 0 && mosque.remoteId.isBlank()) {
                val newId = LocalMosqueFetcher.saveFound(
                    mosqueRepository.mosqueDao,
                    com.hamidiqbal.quransalah.data.local.MosqueEntity(
                        id = 0, name = mosque.name, address = mosque.address,
                        latitude = mosque.latitude, longitude = mosque.longitude, mapsUrl = mosque.mapsUrl,
                        fajrTime = "", dhuhrTime = "", asrTime = "", maghribTime = "", ishaTime = "",
                        jumuahTime1 = "", jumuahTime2 = "", contactPhone = "",
                        hasWuduFacility = true, hasWomenPrayerArea = false, hasParking = false,
                        hasWheelchairAccess = false, status = "APPROVED", managerEmail = "", managerName = "",
                        isVisible = true, distanceKm = mosque.distanceKm
                    )
                )
                mosque.copy(id = newId)
            } else mosque
            setDefaultMosque(saved)
            onSaved(saved)
        }
    }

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
                // Re-fetches automatically when there aren't enough mosques cached near the new spot
                fetchLocalMosques(force = false)
                refreshCommunityMosques()
                onResult(true)
            } else {
                _locationMessage.value = "Unable to fetch GPS. Selected: ${userLocation.value.displayName}"
                onResult(false)
            }
        }
    }

    /** Follow the user while the app is open (called on app start / stop). */
    fun startLiveLocation() {
        locationRepository?.startLiveUpdates(viewModelScope) {
            scheduleAllPrayerAlarms()
            fetchLocalMosques(force = false)
            refreshCommunityMosques()
        }
    }

    fun stopLiveLocation() {
        locationRepository?.stopLiveUpdates()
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

    private companion object {
        /** The chosen default mosque is used while you're within this distance of it. */
        const val DEFAULT_MOSQUE_RADIUS_KM = 1.0
        /** Community mosques shown around you. */
        const val COMMUNITY_RADIUS_KM = 30.0
    }
}
