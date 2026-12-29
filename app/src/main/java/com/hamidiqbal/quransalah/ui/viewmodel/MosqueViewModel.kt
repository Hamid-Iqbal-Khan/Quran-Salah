package com.hamidiqbal.quransalah.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.hamidiqbal.quransalah.data.model.Mosque
import com.hamidiqbal.quransalah.data.model.MosqueStatus
import com.hamidiqbal.quransalah.data.repository.MosqueRepository
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

class MosqueViewModel(private val mosqueRepository: MosqueRepository) : ViewModel() {

    // Current manager's email
    private val _managerEmail = MutableStateFlow("manager@jamamasjid.org")
    val managerEmail: StateFlow<String> = _managerEmail.asStateFlow()

    val myMosques: StateFlow<List<Mosque>> = _managerEmail.flatMapLatest { email ->
        mosqueRepository.getMosquesByManager(email)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // Admin view
    val allMosquesForAdmin: StateFlow<List<Mosque>> = mosqueRepository.allMosquesForAdmin
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val totalMosquesCount: StateFlow<Int> = mosqueRepository.totalMosquesCount
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0)

    val pendingMosquesCount: StateFlow<Int> = mosqueRepository.pendingMosquesCount
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0)

    val defaultMosqueId: StateFlow<Long?> = mosqueRepository.defaultMosqueId

    private val _statusMessage = MutableStateFlow<String?>(null)
    val statusMessage: StateFlow<String?> = _statusMessage.asStateFlow()

    fun setDefaultMosque(mosque: Mosque) {
        mosqueRepository.setDefaultMosqueId(mosque.id)
    }

    fun setManagerEmail(email: String) {
        _managerEmail.value = email
    }

    fun submitNewMosque(mosque: Mosque, onComplete: () -> Unit) {
        viewModelScope.launch {
            mosqueRepository.submitMosqueByManager(
                mosque.copy(managerEmail = _managerEmail.value)
            )
            _statusMessage.value = "Mosque submitted! It will appear after review."
            onComplete()
        }
    }

    fun updateMosqueTimings(mosque: Mosque, onComplete: () -> Unit) {
        viewModelScope.launch {
            mosqueRepository.updateMosqueByManager(mosque)
            _statusMessage.value = "Mosque details and Salah timings updated successfully."
            onComplete()
        }
    }

    fun approveMosque(id: Long) {
        viewModelScope.launch {
            mosqueRepository.approveMosqueByAdmin(id)
            _statusMessage.value = "Mosque listing approved and made public."
        }
    }

    fun rejectMosque(id: Long, reason: String) {
        viewModelScope.launch {
            mosqueRepository.rejectMosqueByAdmin(id, reason)
            _statusMessage.value = "Mosque listing rejected."
        }
    }

    fun toggleVisibility(id: Long, isVisible: Boolean) {
        viewModelScope.launch {
            mosqueRepository.toggleVisibility(id, isVisible)
            _statusMessage.value = if (isVisible) "Mosque listing is now public." else "Mosque listing is temporarily hidden."
        }
    }

    fun deleteMosque(id: Long) {
        viewModelScope.launch {
            mosqueRepository.deleteMosque(id)
            _statusMessage.value = "Mosque removed."
        }
    }

    // ---- Admin: review community-submitted mosques (shared through the cloud) ----

    private val _pendingSubmissions = MutableStateFlow<List<Mosque>>(emptyList())
    val pendingSubmissions: StateFlow<List<Mosque>> = _pendingSubmissions.asStateFlow()

    private val _isLoadingSubmissions = MutableStateFlow(false)
    val isLoadingSubmissions: StateFlow<Boolean> = _isLoadingSubmissions.asStateFlow()

    fun loadPendingSubmissions() {
        viewModelScope.launch {
            _isLoadingSubmissions.value = true
            _pendingSubmissions.value = mosqueRepository.fetchPendingCommunityMosques()
            _isLoadingSubmissions.value = false
        }
    }

    fun reviewSubmission(mosque: Mosque, approve: Boolean, reason: String = "", onDone: (Boolean) -> Unit = {}) {
        if (mosque.remoteId.isBlank()) return
        viewModelScope.launch {
            val ok = mosqueRepository.reviewCommunityMosque(mosque.remoteId, approve, reason)
            onDone(ok)
            _statusMessage.value = when {
                !ok -> "Couldn't update. Check your connection and that you're an Admin."
                approve -> "${mosque.name} approved — now visible to everyone nearby."
                else -> "${mosque.name} rejected."
            }
            if (ok) _pendingSubmissions.value = _pendingSubmissions.value.filterNot { it.remoteId == mosque.remoteId }
        }
    }

    fun clearStatusMessage() {
        _statusMessage.value = null
    }
}
