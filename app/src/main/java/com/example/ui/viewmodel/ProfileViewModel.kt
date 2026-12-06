package com.example.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.firebase.AuthState
import com.example.data.firebase.FirebaseAuthService
import com.example.data.firebase.FirebaseUser
import com.example.data.firebase.FirestoreService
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

    private val _currentUserRole = MutableStateFlow(UserRole.NORMAL_USER)
    val currentUserRole: StateFlow<UserRole> = _currentUserRole.asStateFlow()

    private val _userName = MutableStateFlow("Tariq Mahmood")
    val userName: StateFlow<String> = _userName.asStateFlow()

    private val _userEmail = MutableStateFlow("tariq.user@gmail.com")
    val userEmail: StateFlow<String> = _userEmail.asStateFlow()

    private val _userPhotoUrl = MutableStateFlow<String?>(null)
    val userPhotoUrl: StateFlow<String?> = _userPhotoUrl.asStateFlow()

    private val _isFirebaseAuthenticated = MutableStateFlow(false)
    val isFirebaseAuthenticated: StateFlow<Boolean> = _isFirebaseAuthenticated.asStateFlow()

    private val _isSigningIn = MutableStateFlow(false)
    val isSigningIn: StateFlow<Boolean> = _isSigningIn.asStateFlow()

    private val _authErrorMessage = MutableStateFlow<String?>(null)
    val authErrorMessage: StateFlow<String?> = _authErrorMessage.asStateFlow()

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
                        is AuthState.LoggedOut -> {
                            _isFirebaseAuthenticated.value = false
                            _currentUserId.value = null
                            _userPhotoUrl.value = null
                        }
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
        user.displayName?.let { if (it.isNotBlank()) _userName.value = it }
        user.email?.let { if (it.isNotBlank()) _userEmail.value = it }
        _userPhotoUrl.value = user.photoUrl

        // Try restoring user preferences and role from Firestore
        viewModelScope.launch {
            firestoreService?.getUserProfile(user.uid)?.let { data ->
                (data["name"] as? String)?.let { if (it.isNotBlank()) _userName.value = it }
                (data["role"] as? String)?.let { roleStr ->
                    try {
                        _currentUserRole.value = UserRole.valueOf(roleStr)
                    } catch (e: Exception) {
                        // ignore
                    }
                }
                (data["preferredReciter"] as? String)?.let { reciter ->
                    if (reciter.isNotBlank()) _preferredReciter.value = reciter
                }
            }
        }
    }

    fun signInWithGoogle(webClientId: String? = null) {
        val service = authService ?: return
        viewModelScope.launch {
            _isSigningIn.value = true
            _authErrorMessage.value = null
            val result = service.signInWithGoogle(webClientId)
            result.onSuccess { user ->
                handleUserLoggedIn(user)
                syncProfileToFirestore()
            }.onFailure { exception ->
                _authErrorMessage.value = exception.message ?: "Sign-in could not be completed"
            }
            _isSigningIn.value = false
        }
    }

    fun signInAsGuest() {
        val service = authService ?: return
        viewModelScope.launch {
            _isSigningIn.value = true
            _authErrorMessage.value = null
            val result = service.signInAnonymously()
            result.onSuccess { user ->
                handleUserLoggedIn(user)
                syncProfileToFirestore()
            }.onFailure { exception ->
                _authErrorMessage.value = exception.message ?: "Guest Sign-in failed"
            }
            _isSigningIn.value = false
        }
    }

    fun signOut() {
        val service = authService ?: return
        viewModelScope.launch {
            service.signOut()
            _isFirebaseAuthenticated.value = false
            _currentUserId.value = null
            _userPhotoUrl.value = null
            _userName.value = "Tariq Mahmood"
            _userEmail.value = "tariq.user@gmail.com"
            _currentUserRole.value = UserRole.NORMAL_USER
        }
    }

    fun clearAuthError() {
        _authErrorMessage.value = null
    }

    fun setUserRole(role: UserRole) {
        _currentUserRole.value = role
        if (!_isFirebaseAuthenticated.value) {
            when (role) {
                UserRole.NORMAL_USER -> {
                    _userName.value = "Tariq Mahmood"
                    _userEmail.value = "tariq.user@gmail.com"
                }
                UserRole.MOSQUE_MANAGER -> {
                    _userName.value = "Hafiz Imran (Masjid Manager)"
                    _userEmail.value = "manager@jamamasjid.org"
                }
                UserRole.ADMIN -> {
                    _userName.value = "App Administrator"
                    _userEmail.value = "admin@quransalah.org"
                }
            }
        }
        syncProfileToFirestore()
    }

    fun setReciter(reciter: String) {
        _preferredReciter.value = reciter
        syncProfileToFirestore()
    }

    fun updateProfile(name: String, email: String) {
        _userName.value = name
        _userEmail.value = email
        syncProfileToFirestore()
    }

    private fun syncProfileToFirestore() {
        val uid = _currentUserId.value ?: return
        viewModelScope.launch {
            firestoreService?.saveUserProfile(
                userId = uid,
                name = _userName.value,
                email = _userEmail.value,
                role = _currentUserRole.value.name,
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
