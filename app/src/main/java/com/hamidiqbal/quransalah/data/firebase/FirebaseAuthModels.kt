package com.hamidiqbal.quransalah.data.firebase

data class FirebaseUser(
    val uid: String = "",
    val displayName: String? = null,
    val email: String? = null,
    val photoUrl: String? = null,
    val phoneNumber: String? = null,
    val isAnonymous: Boolean = false
)

sealed class AuthState {
    object Initializing : AuthState()
    object LoggedOut : AuthState()
    data class LoggedIn(val user: FirebaseUser) : AuthState()
}
