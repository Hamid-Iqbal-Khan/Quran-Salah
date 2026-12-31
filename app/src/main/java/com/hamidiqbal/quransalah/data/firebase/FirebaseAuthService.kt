package com.hamidiqbal.quransalah.data.firebase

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
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseAuthInvalidCredentialsException
import com.google.firebase.auth.GoogleAuthProvider
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.tasks.await

/**
 * Sign-in for the app via Firebase Auth: Google account (main) or email and password. Both are free.
 * Reading the Quran, prayer times, Qibla and Hadith never require an account; signing in only
 * enables cloud backup/sync, adding mosques, and the Admin role (granted by another Admin).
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
    // Email and password
    // ------------------------------------------------------------------

    suspend fun signInWithEmail(email: String, password: String): Result<FirebaseUser> {
        val fbAuth = auth ?: return Result.failure(IllegalStateException(NOT_CONFIGURED))
        return try {
            val user = fbAuth.signInWithEmailAndPassword(email.trim(), password).await().user
                ?: return Result.failure(IllegalStateException("Sign-in failed. Please try again."))
            Result.success(user.toAppUser())
        } catch (e: Exception) {
            Log.w(TAG, "Email sign-in failed: ${e.message}")
            Result.failure(IllegalStateException(friendlyEmailError(e)))
        }
    }

    suspend fun createAccountWithEmail(name: String, email: String, password: String): Result<FirebaseUser> {
        val fbAuth = auth ?: return Result.failure(IllegalStateException(NOT_CONFIGURED))
        return try {
            val user = fbAuth.createUserWithEmailAndPassword(email.trim(), password).await().user
                ?: return Result.failure(IllegalStateException("Couldn't create the account. Please try again."))
            if (name.isNotBlank()) {
                runCatching {
                    user.updateProfile(
                        com.google.firebase.auth.UserProfileChangeRequest.Builder().setDisplayName(name.trim()).build()
                    ).await()
                }
            }
            // A confirmation email (free) so we know the address is real
            runCatching { user.sendEmailVerification().await() }
            Result.success(user.toAppUser().copy(displayName = name.trim().ifBlank { user.displayName }))
        } catch (e: Exception) {
            Log.w(TAG, "Create account failed: ${e.message}")
            Result.failure(IllegalStateException(friendlyEmailError(e)))
        }
    }

    /** Emails a password-reset link. Returns null when sent, otherwise a message. */
    suspend fun sendPasswordReset(email: String): String? {
        val fbAuth = auth ?: return NOT_CONFIGURED
        return try {
            fbAuth.sendPasswordResetEmail(email.trim()).await()
            null
        } catch (e: Exception) {
            friendlyEmailError(e)
        }
    }

    private fun friendlyEmailError(e: Exception): String = when (e) {
        is com.google.firebase.auth.FirebaseAuthWeakPasswordException -> "Use a password of at least 6 characters."
        is com.google.firebase.auth.FirebaseAuthUserCollisionException ->
            "An account with this email already exists. Sign in instead (or use \"Continue with Google\" if you signed up with Google)."
        is com.google.firebase.auth.FirebaseAuthInvalidUserException -> "No account found with this email. Create one first."
        is FirebaseAuthInvalidCredentialsException ->
            if (e.message?.contains("email", ignoreCase = true) == true && e.message?.contains("format", ignoreCase = true) == true)
                "That email address doesn't look right."
            else "Wrong email or password."
        is com.google.firebase.FirebaseTooManyRequestsException -> "Too many attempts. Please wait a few minutes and try again."
        is com.google.firebase.FirebaseNetworkException -> "No internet connection."
        else -> "Something went wrong. Please try again."
    }

    /**
     * Permanently deletes the signed-in account. Returns null when done, or a message
     * (Firebase asks for a fresh sign-in if the last one was long ago).
     */
    suspend fun deleteAccount(): String? {
        val user = auth?.currentUser ?: return "You're not signed in."
        return try {
            user.delete().await()
            runCatching { credentialManager.clearCredentialState(ClearCredentialStateRequest()) }
            null
        } catch (e: com.google.firebase.auth.FirebaseAuthRecentLoginRequiredException) {
            "For your security, please sign out, sign in again, and then delete your account."
        } catch (e: Exception) {
            Log.e(TAG, "Delete account error: ${e.message}", e)
            "Couldn't delete the account. Check your internet connection and try again."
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
