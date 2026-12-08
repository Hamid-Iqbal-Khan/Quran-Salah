package com.example.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.firebase.AuthState
import com.example.data.firebase.FirebaseAuthService
import com.example.data.firebase.FirebaseUser
import com.example.data.firebase.FirestoreService
import com.example.data.firebase.PhoneAuthStep
import com.google.firebase.auth.PhoneAuthProvider
import com.example.data.local.SalahRecordEntity
import com.example.data.model.UserRole
import com.example.data.repository.SalahCalendarRepository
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

    private val _phoneAuthStep = MutableStateFlow<PhoneAuthStep>(PhoneAuthStep.Idle)
    val phoneAuthStep: StateFlow<PhoneAuthStep> = _phoneAuthStep.asStateFlow()
    private var phoneResendToken: PhoneAuthProvider.ForceResendingToken? = null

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
        _phoneAuthStep.value = PhoneAuthStep.Idle

        // Restore preferences and the (admin-granted) role from Firestore, then save own profile
        viewModelScope.launch {
            val data = firestoreService?.getUserProfile(user.uid)
            (data?.get("name") as? String)?.let { if (it.isNotBlank()) _userName.value = it }
            _currentUserRole.value = (data?.get("role") as? String)
                ?.let { runCatching { UserRole.valueOf(it) }.getOrNull() }
                ?: UserRole.NORMAL_USER
            (data?.get("preferredReciter") as? String)?.let { if (it.isNotBlank()) _preferredReciter.value = it }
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

    /** Step 1 of phone sign-in: send an SMS code. [phoneNumber] must include the country code. */
    fun sendPhoneCode(activity: android.app.Activity, phoneNumber: String, resend: Boolean = false) {
        val service = authService ?: return
        val number = phoneNumber.filter { it.isDigit() || it == '+' }
        if (!number.startsWith("+") || number.length < 9) {
            _authErrorMessage.value = "Enter your number with country code, e.g. +91 98765 43210."
            return
        }
        _authErrorMessage.value = null
        _phoneAuthStep.value = PhoneAuthStep.SendingCode
        service.sendPhoneCode(
            activity = activity,
            phoneNumber = number,
            resendToken = if (resend) phoneResendToken else null,
            onCodeSent = { verificationId, token ->
                phoneResendToken = token
                _phoneAuthStep.value = PhoneAuthStep.CodeSent(number, verificationId)
            },
            onAutoVerified = { result ->
                result.onSuccess { handleUserLoggedIn(it) }
                    .onFailure { e ->
                        _authErrorMessage.value = e.message
                        _phoneAuthStep.value = PhoneAuthStep.Idle
                    }
            },
            onError = { message ->
                _authErrorMessage.value = message
                _phoneAuthStep.value = PhoneAuthStep.Idle
            }
        )
    }

    /** Step 2 of phone sign-in: confirm the 6-digit SMS code. */
    fun verifyPhoneCode(code: String) {
        val service = authService ?: return
        val step = _phoneAuthStep.value as? PhoneAuthStep.CodeSent ?: return
        val digits = code.filter { it.isDigit() }
        if (digits.length != 6) {
            _authErrorMessage.value = "Enter the 6-digit code from the SMS."
            return
        }
        viewModelScope.launch {
            _authErrorMessage.value = null
            _phoneAuthStep.value = PhoneAuthStep.Verifying
            service.verifyPhoneCode(step.verificationId, digits)
                .onSuccess { handleUserLoggedIn(it) }
                .onFailure { e ->
                    _authErrorMessage.value = e.message
                    _phoneAuthStep.value = step
                }
        }
    }

    fun cancelPhoneSignIn() {
        _phoneAuthStep.value = PhoneAuthStep.Idle
        _authErrorMessage.value = null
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
