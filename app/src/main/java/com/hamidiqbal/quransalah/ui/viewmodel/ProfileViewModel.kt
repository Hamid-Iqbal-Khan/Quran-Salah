package com.hamidiqbal.quransalah.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.hamidiqbal.quransalah.data.firebase.AuthState
import com.hamidiqbal.quransalah.data.firebase.FirebaseAuthService
import com.hamidiqbal.quransalah.data.firebase.FirebaseUser
import com.hamidiqbal.quransalah.data.firebase.FirestoreService
import com.hamidiqbal.quransalah.data.local.SalahRecordEntity
import com.hamidiqbal.quransalah.data.model.UserRole
import com.hamidiqbal.quransalah.data.repository.SalahCalendarRepository
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import java.util.Calendar

class ProfileViewModel(
    private val authService: FirebaseAuthService? = null,
    private val firestoreService: FirestoreService? = null,
    private val salahCalendarRepository: SalahCalendarRepository? = null
) : ViewModel() {

    /** Role comes from the user's Firestore document and can only be changed by an Admin. */
    private val _currentUserRole = MutableStateFlow(UserRole.NORMAL_USER)
    val currentUserRole: StateFlow<UserRole> = _currentUserRole.asStateFlow()

    private val _userName = MutableStateFlow("")
    val userName: StateFlow<String> = _userName.asStateFlow()

    private val _userEmail = MutableStateFlow("")
    val userEmail: StateFlow<String> = _userEmail.asStateFlow()

    private val _userPhone = MutableStateFlow("")
    val userPhone: StateFlow<String> = _userPhone.asStateFlow()

    private val _userPhotoUrl = MutableStateFlow<String?>(null)
    val userPhotoUrl: StateFlow<String?> = _userPhotoUrl.asStateFlow()

    private val _isFirebaseAuthenticated = MutableStateFlow(false)
    val isFirebaseAuthenticated: StateFlow<Boolean> = _isFirebaseAuthenticated.asStateFlow()

    private val _isSigningIn = MutableStateFlow(false)
    val isSigningIn: StateFlow<Boolean> = _isSigningIn.asStateFlow()

    private val _authErrorMessage = MutableStateFlow<String?>(null)
    val authErrorMessage: StateFlow<String?> = _authErrorMessage.asStateFlow()

    /** Info message for email actions (e.g. "Password reset link sent"). */
    private val _authInfoMessage = MutableStateFlow<String?>(null)
    val authInfoMessage: StateFlow<String?> = _authInfoMessage.asStateFlow()

    // ---- Profile details asked once after the first sign-in ----
    private val _userCity = MutableStateFlow("")
    val userCity: StateFlow<String> = _userCity.asStateFlow()

    /** true = show the "Complete your profile" step (signed in, profile not filled yet). */
    private val _needsProfile = MutableStateFlow(false)
    val needsProfile: StateFlow<Boolean> = _needsProfile.asStateFlow()

    private val _savingProfile = MutableStateFlow(false)
    val savingProfile: StateFlow<Boolean> = _savingProfile.asStateFlow()

    // ---- Admin: customers (signed-up users) ----
    data class Customer(
        val uid: String,
        val name: String,
        val email: String,
        val phone: String,
        val city: String,
        val role: String,
        val joinedAt: Long
    )

    private val _customers = MutableStateFlow<List<Customer>>(emptyList())
    val customers: StateFlow<List<Customer>> = _customers.asStateFlow()

    /** Result message of the Admin "assign role" action. */
    private val _roleAssignMessage = MutableStateFlow<String?>(null)
    val roleAssignMessage: StateFlow<String?> = _roleAssignMessage.asStateFlow()

    /** True when this build has Firebase configured (google-services.json present). */
    val isSignInAvailable: Boolean = authService?.isFirebaseAvailable == true

    private val _preferredReciter = MutableStateFlow("Mishary Rashid Alafasy")
    val preferredReciter: StateFlow<String> = _preferredReciter.asStateFlow()

    private val _currentUserId = MutableStateFlow<String?>(null)
    val currentUserId: StateFlow<String?> = _currentUserId.asStateFlow()

    val availableReciters = listOf(
        "Mishary Rashid Alafasy",
        "Abdul Basit Abd us-Samad",
        "Saad Al-Ghamidi",
        "Abdur-Rahman as-Sudais"
    )

    // --- Salah Calendar State ---
    private val todayCal: Calendar = Calendar.getInstance()
    private val initialYear = todayCal.get(Calendar.YEAR)
    private val initialMonth = todayCal.get(Calendar.MONTH) // 0-indexed (0=Jan, 8=Sep)
    private val initialDay = todayCal.get(Calendar.DAY_OF_MONTH)
    private val todayDateString = String.format("%04d-%02d-%02d", initialYear, initialMonth + 1, initialDay)

    private val _calendarYear = MutableStateFlow(initialYear)
    val calendarYear: StateFlow<Int> = _calendarYear.asStateFlow()

    private val _calendarMonth = MutableStateFlow(initialMonth)
    val calendarMonth: StateFlow<Int> = _calendarMonth.asStateFlow()

    private val _selectedDateString = MutableStateFlow(todayDateString)
    val selectedDateString: StateFlow<String> = _selectedDateString.asStateFlow()

    private val _monthRecords = MutableStateFlow<Map<String, SalahRecordEntity>>(emptyMap())
    val monthRecords: StateFlow<Map<String, SalahRecordEntity>> = _monthRecords.asStateFlow()

    private val _selectedDateRecord = MutableStateFlow<SalahRecordEntity?>(null)
    val selectedDateRecord: StateFlow<SalahRecordEntity?> = _selectedDateRecord.asStateFlow()

    private var monthJob: Job? = null
    private var dayJob: Job? = null

    init {
        observeMonthRecords()
        observeSelectedDate(_selectedDateString.value)

        authService?.let { service ->
            viewModelScope.launch {
                service.authStateFlow().collect { state ->
                    when (state) {
                        is AuthState.LoggedIn -> {
                            handleUserLoggedIn(state.user)
                        }
                        is AuthState.LoggedOut -> handleLoggedOut()
                        AuthState.Initializing -> {
                            // Initial state
                        }
                    }
                }
            }
        }
    }

    private fun handleUserLoggedIn(user: FirebaseUser) {
        _isFirebaseAuthenticated.value = true
        _currentUserId.value = user.uid
        _userName.value = user.displayName?.takeIf { it.isNotBlank() } ?: ""
        _userEmail.value = user.email ?: ""
        _userPhone.value = user.phoneNumber ?: ""
        _userPhotoUrl.value = user.photoUrl

        // Restore preferences and the (admin-granted) role from Firestore, then save own profile
        viewModelScope.launch {
            val data = firestoreService?.getUserProfile(user.uid)
            (data?.get("name") as? String)?.let { if (it.isNotBlank()) _userName.value = it }
            _currentUserRole.value = (data?.get("role") as? String)
                ?.let { runCatching { UserRole.valueOf(it) }.getOrNull() }
                ?: UserRole.NORMAL_USER
            (data?.get("preferredReciter") as? String)?.let { if (it.isNotBlank()) _preferredReciter.value = it }
            (data?.get("phone") as? String)?.let { if (it.isNotBlank()) _userPhone.value = it }
            _userCity.value = (data?.get("city") as? String).orEmpty()
            // Ask for profile details once (only when the cloud is reachable, so we don't nag offline users)
            _needsProfile.value = firestoreService?.isAvailable == true && data?.get("profileCompleted") != true
            syncProfileToFirestore()
        }
    }

    private fun handleLoggedOut() {
        _isFirebaseAuthenticated.value = false
        _currentUserId.value = null
        _userPhotoUrl.value = null
        _userName.value = ""
        _userEmail.value = ""
        _userPhone.value = ""
        _userCity.value = ""
        _needsProfile.value = false
        _customers.value = emptyList()
        _currentUserRole.value = UserRole.NORMAL_USER
    }

    /** [activityContext] = the current Activity (needed to show Google's account picker). */
    fun signInWithGoogle(activityContext: android.content.Context) {
        val service = authService ?: return
        viewModelScope.launch {
            _isSigningIn.value = true
            _authErrorMessage.value = null
            service.signInWithGoogle(activityContext)
                .onSuccess { handleUserLoggedIn(it) }
                .onFailure { e ->
                    val msg = e.message ?: "Sign-in could not be completed"
                    if (msg != FirebaseAuthService.CANCELLED) _authErrorMessage.value = msg
                }
            _isSigningIn.value = false
        }
    }

    // ---- Email and password ----

    fun signInWithEmail(email: String, password: String) {
        val service = authService ?: return
        if (!email.contains("@") || password.isEmpty()) {
            _authErrorMessage.value = "Enter your email and password."
            return
        }
        viewModelScope.launch {
            _isSigningIn.value = true
            _authErrorMessage.value = null
            _authInfoMessage.value = null
            service.signInWithEmail(email, password)
                .onSuccess { handleUserLoggedIn(it) }
                .onFailure { _authErrorMessage.value = it.message }
            _isSigningIn.value = false
        }
    }

    fun createAccountWithEmail(name: String, email: String, password: String) {
        val service = authService ?: return
        when {
            name.isBlank() -> { _authErrorMessage.value = "Enter your name."; return }
            !email.contains("@") -> { _authErrorMessage.value = "Enter a valid email address."; return }
            password.length < 6 -> { _authErrorMessage.value = "Use a password of at least 6 characters."; return }
        }
        viewModelScope.launch {
            _isSigningIn.value = true
            _authErrorMessage.value = null
            _authInfoMessage.value = null
            service.createAccountWithEmail(name, email, password)
                .onSuccess { handleUserLoggedIn(it) }
                .onFailure { _authErrorMessage.value = it.message }
            _isSigningIn.value = false
        }
    }

    fun sendPasswordReset(email: String) {
        val service = authService ?: return
        if (!email.contains("@")) {
            _authErrorMessage.value = "Type your email address first, then tap \"Forgot password?\"."
            return
        }
        viewModelScope.launch {
            _authErrorMessage.value = null
            val err = service.sendPasswordReset(email)
            if (err == null) _authInfoMessage.value = "We've emailed a link to reset your password to ${email.trim()}."
            else _authErrorMessage.value = err
        }
    }

    fun clearAuthInfo() {
        _authInfoMessage.value = null
    }

    // ---- Complete your profile ----

    /**
     * Saves the details asked after the first sign-in. Location is stored only as the city and an
     * approximate position (about 1 km), used to show nearby mosques and shops.
     */
    fun saveProfileDetails(name: String, phone: String, city: String, latitude: Double?, longitude: Double?) {
        val uid = _currentUserId.value ?: return
        viewModelScope.launch {
            _savingProfile.value = true
            val ok = firestoreService?.saveProfileDetails(
                userId = uid,
                name = name.trim(),
                phone = phone.trim(),
                city = city.trim(),
                approxLat = latitude?.let { Math.round(it * 100) / 100.0 },
                approxLng = longitude?.let { Math.round(it * 100) / 100.0 }
            ) ?: false
            _savingProfile.value = false
            if (ok) {
                if (name.isNotBlank()) _userName.value = name.trim()
                _userPhone.value = phone.trim()
                _userCity.value = city.trim()
                _needsProfile.value = false
            } else {
                _authErrorMessage.value = "Couldn't save your profile. Check your connection and try again."
            }
        }
    }

    /** "Later": hide the profile step for this session. */
    fun skipProfileForNow() {
        _needsProfile.value = false
    }

    /** Opens the profile step again (from "Edit profile"). */
    fun editProfile() {
        _needsProfile.value = true
    }

    // ---- Admin: customers ----

    fun loadCustomers() {
        if (_currentUserRole.value != UserRole.ADMIN) return
        viewModelScope.launch {
            _customers.value = firestoreService?.fetchUsers().orEmpty().map { (uid, d) ->
                Customer(
                    uid = uid,
                    name = (d["name"] as? String).orEmpty(),
                    email = (d["email"] as? String).orEmpty(),
                    phone = (d["phone"] as? String).orEmpty(),
                    city = (d["city"] as? String).orEmpty(),
                    role = (d["role"] as? String) ?: "NORMAL_USER",
                    joinedAt = (d["createdAt"] as? Long) ?: (d["updatedAt"] as? Long) ?: 0L
                )
            }.sortedByDescending { it.joinedAt }
        }
    }

    /** Deletes the profile from the app's database and then the sign-in account itself. */
    fun deleteAccount(onDone: (String?) -> Unit = {}) {
        val service = authService ?: return
        val uid = _currentUserId.value ?: return
        viewModelScope.launch {
            firestoreService?.deleteUserProfile(uid)
            val err = service.deleteAccount()
            if (err == null) handleLoggedOut() else _authErrorMessage.value = err
            onDone(err)
        }
    }

    fun signOut() {
        val service = authService ?: return
        viewModelScope.launch {
            service.signOut()
            handleLoggedOut()
        }
    }

    fun clearAuthError() {
        _authErrorMessage.value = null
    }

    /** Admin only: grant a role to another user by email or phone. */
    fun assignRole(emailOrPhone: String, role: UserRole) {
        if (_currentUserRole.value != UserRole.ADMIN) return
        viewModelScope.launch {
            _roleAssignMessage.value = "Updating…"
            val error = firestoreService?.assignRole(emailOrPhone, role.name)
                ?: if (firestoreService == null) "Cloud database isn't available." else null
            _roleAssignMessage.value = error ?: "${role.displayName} role given to ${emailOrPhone.trim()}."
        }
    }

    fun clearRoleAssignMessage() {
        _roleAssignMessage.value = null
    }

    fun setReciter(reciter: String) {
        _preferredReciter.value = reciter
        syncProfileToFirestore()
    }

    private fun syncProfileToFirestore() {
        val uid = _currentUserId.value ?: return
        viewModelScope.launch {
            firestoreService?.saveUserProfile(
                userId = uid,
                name = _userName.value,
                email = _userEmail.value,
                phone = _userPhone.value,
                reciter = _preferredReciter.value
            )
        }
    }

    // --- Salah Calendar Methods ---
    private fun observeMonthRecords() {
        monthJob?.cancel()
        val yearMonth = String.format("%04d-%02d", _calendarYear.value, _calendarMonth.value + 1)
        monthJob = viewModelScope.launch {
            salahCalendarRepository?.getRecordsForMonth(yearMonth)?.collect { records ->
                _monthRecords.value = records
            }
        }
    }

    private fun observeSelectedDate(dateStr: String) {
        dayJob?.cancel()
        dayJob = viewModelScope.launch {
            salahCalendarRepository?.getRecordForDate(dateStr)?.collect { record ->
                _selectedDateRecord.value = record
            }
        }
    }

    fun selectDate(dateString: String) {
        _selectedDateString.value = dateString
        observeSelectedDate(dateString)
    }

    fun nextMonth() {
        if (_calendarMonth.value == 11) {
            _calendarMonth.value = 0
            _calendarYear.value += 1
        } else {
            _calendarMonth.value += 1
        }
        observeMonthRecords()
    }

    fun prevMonth() {
        if (_calendarMonth.value == 0) {
            _calendarMonth.value = 11
            _calendarYear.value -= 1
        } else {
            _calendarMonth.value -= 1
        }
        observeMonthRecords()
    }

    fun goToToday() {
        val cal = Calendar.getInstance()
        _calendarYear.value = cal.get(Calendar.YEAR)
        _calendarMonth.value = cal.get(Calendar.MONTH)
        val todayStr = String.format("%04d-%02d-%02d", _calendarYear.value, _calendarMonth.value + 1, cal.get(Calendar.DAY_OF_MONTH))
        _selectedDateString.value = todayStr
        observeMonthRecords()
        observeSelectedDate(todayStr)
    }

    fun togglePrayer(prayerName: String) {
        val dateStr = _selectedDateString.value
        viewModelScope.launch {
            salahCalendarRepository?.togglePrayer(dateStr, prayerName)
        }
    }

    fun markAllPrayersForSelectedDate(performed: Boolean) {
        val dateStr = _selectedDateString.value
        viewModelScope.launch {
            salahCalendarRepository?.markAllPrayersForDate(dateStr, performed)
        }
    }
}
