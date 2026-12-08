package com.example.data.firebase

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

/** Progress of a phone-number (SMS OTP) sign-in. */
sealed class PhoneAuthStep {
    object Idle : PhoneAuthStep()
    object SendingCode : PhoneAuthStep()
    data class CodeSent(val phoneNumber: String, val verificationId: String) : PhoneAuthStep()
    object Verifying : PhoneAuthStep()
}
