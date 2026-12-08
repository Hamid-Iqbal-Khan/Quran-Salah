package com.example.data.firebase

import android.app.Activity
import android.content.Context
import android.util.Log
import androidx.credentials.ClearCredentialStateRequest
import androidx.credentials.CredentialManager
import androidx.credentials.CustomCredential
import androidx.credentials.GetCredentialRequest
import androidx.credentials.GetCredentialResponse
import androidx.credentials.exceptions.GetCredentialCancellationException
import androidx.credentials.exceptions.NoCredentialException
import com.google.android.libraries.identity.googleid.GetGoogleIdOption
import com.google.android.libraries.identity.googleid.GoogleIdTokenCredential
import com.google.firebase.FirebaseApp
import com.google.firebase.FirebaseException
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseAuthInvalidCredentialsException
import com.google.firebase.auth.GoogleAuthProvider
import com.google.firebase.auth.PhoneAuthCredential
import com.google.firebase.auth.PhoneAuthOptions
import com.google.firebase.auth.PhoneAuthProvider
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.tasks.await
import java.util.concurrent.TimeUnit

/**
 * Sign-in for the app: Google account or phone number (SMS one-time code), both via Firebase Auth.
 * Reading the Quran, prayer times, Qibla and Hadith never require an account; signing in only
 * enables cloud backup/sync and staff roles (Mosque Manager / Admin), which are granted by an Admin.
 */
class FirebaseAuthService(private val context: Context) {

    private val auth: FirebaseAuth? by lazy {
        try {
            if (FirebaseApp.getApps(context).isNotEmpty()) FirebaseAuth.getInstance() else null
        } catch (e: Exception) {
            Log.e(TAG, "FirebaseApp init check failed: ${e.message}")
            null
        }
    }

    private val credentialManager: CredentialManager by lazy { CredentialManager.create(context) }

    /** False when the build has no google-services.json (Firebase not configured). */
    val isFirebaseAvailable: Boolean
        get() = auth != null

    val currentFirebaseUser: FirebaseUser?
        get() = auth?.currentUser?.toAppUser()

    private fun com.google.firebase.auth.FirebaseUser.toAppUser() = FirebaseUser(
        uid = uid,
        displayName = displayName,
        email = email,
        photoUrl = photoUrl?.toString(),
        phoneNumber = phoneNumber,
        isAnonymous = isAnonymous
    )

    fun authStateFlow(): Flow<AuthState> = callbackFlow {
        val fbAuth = auth
        if (fbAuth == null) {
            trySend(AuthState.LoggedOut)
            awaitClose { }
            return@callbackFlow
        }
        val listener = FirebaseAuth.AuthStateListener { currentAuth ->
            val user = currentAuth.currentUser
            // Old anonymous "guest" sessions are treated as signed out
            if (user != null && !user.isAnonymous) {
                trySend(AuthState.LoggedIn(user.toAppUser()))
            } else {
                trySend(AuthState.LoggedOut)
            }
        }
        fbAuth.addAuthStateListener(listener)
        awaitClose { fbAuth.removeAuthStateListener(listener) }
    }

    // ------------------------------------------------------------------
    // Google
    // ------------------------------------------------------------------

    /** [activityContext] must be the current Activity: the account picker is shown over it. */
    suspend fun signInWithGoogle(activityContext: Context): Result<FirebaseUser> {
        val fbAuth = auth ?: return Result.failure(IllegalStateException(NOT_CONFIGURED))

        val clientId = try {
            val idRes = context.resources.getIdentifier("default_web_client_id", "string", context.packageName)
            if (idRes != 0) context.getString(idRes) else null
        } catch (e: Exception) {
            null
        }
        if (clientId.isNullOrBlank()) {
            return Result.failure(IllegalStateException("Google sign-in is not enabled for this app yet."))
        }

        return try {
            val googleIdOption = GetGoogleIdOption.Builder()
                .setFilterByAuthorizedAccounts(false)
                .setServerClientId(clientId)
                .setAutoSelectEnabled(false)
                .build()
            val request = GetCredentialRequest.Builder()
                .addCredentialOption(googleIdOption)
                .build()

            val result: GetCredentialResponse = credentialManager.getCredential(
                context = activityContext,
                request = request
            )
            val credential = result.credential
            if (credential is CustomCredential &&
                credential.type == GoogleIdTokenCredential.TYPE_GOOGLE_ID_TOKEN_CREDENTIAL
            ) {
                val googleId = GoogleIdTokenCredential.createFrom(credential.data)
                val firebaseCredential = GoogleAuthProvider.getCredential(googleId.idToken, null)
                val user = fbAuth.signInWithCredential(firebaseCredential).await().user
                    ?: return Result.failure(IllegalStateException("Sign-in failed. Please try again."))
                Result.success(
                    user.toAppUser().copy(
                        displayName = user.displayName ?: googleId.displayName,
                        email = user.email ?: googleId.id,
                        photoUrl = user.photoUrl?.toString() ?: googleId.profilePictureUri?.toString()
                    )
                )
            } else {
                Result.failure(IllegalStateException("Unsupported sign-in option."))
            }
        } catch (e: GetCredentialCancellationException) {
            Result.failure(IllegalStateException(CANCELLED))
        } catch (e: NoCredentialException) {
            Result.failure(IllegalStateException("No Google account found on this phone. Add one in Settings → Accounts."))
        } catch (e: Exception) {
            Log.e(TAG, "Google sign-in failed: ${e.message}", e)
            Result.failure(IllegalStateException("Google sign-in failed. Please try again."))
        }
    }

    // ------------------------------------------------------------------
    // Phone number (SMS one-time code)
    // ------------------------------------------------------------------

    /**
     * Sends an SMS code to [phoneNumber] (E.164, e.g. +919876543210).
     * On some phones Android verifies the SMS automatically, in which case [onAutoVerified] is called.
     */
    fun sendPhoneCode(
        activity: Activity,
        phoneNumber: String,
        resendToken: PhoneAuthProvider.ForceResendingToken? = null,
        onCodeSent: (verificationId: String, token: PhoneAuthProvider.ForceResendingToken) -> Unit,
        onAutoVerified: (Result<FirebaseUser>) -> Unit,
        onError: (String) -> Unit
    ) {
        val fbAuth = auth ?: return onError(NOT_CONFIGURED)
        val callbacks = object : PhoneAuthProvider.OnVerificationStateChangedCallbacks() {
            override fun onVerificationCompleted(credential: PhoneAuthCredential) {
                fbAuth.signInWithCredential(credential)
                    .addOnSuccessListener { res ->
                        val user = res.user
                        if (user != null) onAutoVerified(Result.success(user.toAppUser()))
                        else onAutoVerified(Result.failure(IllegalStateException("Sign-in failed. Please try again.")))
                    }
                    .addOnFailureListener { onAutoVerified(Result.failure(IllegalStateException("Sign-in failed. Please try again."))) }
            }

            override fun onVerificationFailed(e: FirebaseException) {
                Log.e(TAG, "Phone verification failed: ${e.message}", e)
                onError(
                    when (e) {
                        is FirebaseAuthInvalidCredentialsException -> "That phone number doesn't look right. Include the country code, e.g. +91."
                        is com.google.firebase.FirebaseTooManyRequestsException -> "Too many attempts. Please try again later."
                        else -> "Couldn't send the code. Check the number and your internet connection."
                    }
                )
            }

            override fun onCodeSent(verificationId: String, token: PhoneAuthProvider.ForceResendingToken) {
                onCodeSent(verificationId, token)
            }
        }
        val builder = PhoneAuthOptions.newBuilder(fbAuth)
            .setPhoneNumber(phoneNumber)
            .setTimeout(60L, TimeUnit.SECONDS)
            .setActivity(activity)
            .setCallbacks(callbacks)
        if (resendToken != null) builder.setForceResendingToken(resendToken)
        PhoneAuthProvider.verifyPhoneNumber(builder.build())
    }

    /** Confirms the 6-digit SMS [code] for a previously sent [verificationId]. */
    suspend fun verifyPhoneCode(verificationId: String, code: String): Result<FirebaseUser> {
        val fbAuth = auth ?: return Result.failure(IllegalStateException(NOT_CONFIGURED))
        return try {
            val credential = PhoneAuthProvider.getCredential(verificationId, code)
            val user = fbAuth.signInWithCredential(credential).await().user
                ?: return Result.failure(IllegalStateException("Sign-in failed. Please try again."))
            Result.success(user.toAppUser())
        } catch (e: FirebaseAuthInvalidCredentialsException) {
            Result.failure(IllegalStateException("Incorrect code. Please check the SMS and try again."))
        } catch (e: Exception) {
            Log.e(TAG, "Phone code verification failed: ${e.message}", e)
            Result.failure(IllegalStateException("Couldn't verify the code. Please try again."))
        }
    }

    suspend fun signOut() {
        try {
            auth?.signOut()
            credentialManager.clearCredentialState(ClearCredentialStateRequest())
        } catch (e: Exception) {
            Log.e(TAG, "Sign out error: ${e.message}", e)
        }
    }

    companion object {
        private const val TAG = "FirebaseAuthService"
        const val NOT_CONFIGURED = "Sign-in isn't set up in this version of the app yet."
        const val CANCELLED = "Sign-in was cancelled."
    }
}
