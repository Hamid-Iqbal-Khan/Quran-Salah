package com.example.data.firebase

import android.content.Context
import android.util.Log
import androidx.credentials.ClearCredentialStateRequest
import androidx.credentials.CredentialManager
import androidx.credentials.CustomCredential
import androidx.credentials.GetCredentialRequest
import androidx.credentials.GetCredentialResponse
import com.example.BuildConfig
import com.google.android.libraries.identity.googleid.GetGoogleIdOption
import com.google.android.libraries.identity.googleid.GoogleIdTokenCredential
import com.google.firebase.FirebaseApp
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.GoogleAuthProvider
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.tasks.await

class FirebaseAuthService(private val context: Context) {

    private val auth: FirebaseAuth? by lazy {
        try {
            if (FirebaseApp.getApps(context).isNotEmpty()) {
                FirebaseAuth.getInstance()
            } else {
                null
            }
        } catch (e: Exception) {
            Log.e("FirebaseAuthService", "FirebaseApp init check failed: ${e.message}")
            null
        }
    }

    private val credentialManager by lazy {
        CredentialManager.create(context)
    }

    val isFirebaseAvailable: Boolean
        get() = auth != null

    val currentFirebaseUser: FirebaseUser?
        get() = auth?.currentUser?.let {
            FirebaseUser(
                uid = it.uid,
                displayName = it.displayName,
                email = it.email,
                photoUrl = it.photoUrl?.toString(),
                isAnonymous = it.isAnonymous
            )
        }

    fun authStateFlow(): Flow<AuthState> = callbackFlow {
        val fbAuth = auth
        if (fbAuth == null) {
            trySend(AuthState.LoggedOut)
            awaitClose { }
            return@callbackFlow
        }

        val listener = FirebaseAuth.AuthStateListener { currentAuth ->
            val user = currentAuth.currentUser
            if (user != null) {
                trySend(
                    AuthState.LoggedIn(
                        FirebaseUser(
                            uid = user.uid,
                            displayName = user.displayName,
                            email = user.email,
                            photoUrl = user.photoUrl?.toString(),
                            isAnonymous = user.isAnonymous
                        )
                    )
                )
            } else {
                trySend(AuthState.LoggedOut)
            }
        }
        fbAuth.addAuthStateListener(listener)
        awaitClose {
            fbAuth.removeAuthStateListener(listener)
        }
    }

    suspend fun signInWithGoogle(webClientId: String? = null): Result<FirebaseUser> {
        val fbAuth = auth ?: return Result.failure(IllegalStateException("Firebase is not initialized"))

        try {
            // Priority: provided webClientId or try default server client ID
            val clientId = webClientId?.takeIf { it.isNotBlank() }
                ?: try {
                    val idRes = context.resources.getIdentifier("default_web_client_id", "string", context.packageName)
                    if (idRes != 0) context.getString(idRes) else null
                } catch (e: Exception) {
                    null
                }

            if (clientId.isNullOrBlank()) {
                // If web client ID isn't configured in Google Services JSON yet, sign in anonymously or with email
                return signInAnonymously()
            }

            val googleIdOption = GetGoogleIdOption.Builder()
                .setFilterByAuthorizedAccounts(false)
                .setServerClientId(clientId)
                .setAutoSelectEnabled(false)
                .build()

            val request = GetCredentialRequest.Builder()
                .addCredentialOption(googleIdOption)
                .build()

            val result: GetCredentialResponse = credentialManager.getCredential(
                request = request,
                context = context
            )

            val credential = result.credential
            if (credential is CustomCredential && credential.type == GoogleIdTokenCredential.TYPE_GOOGLE_ID_TOKEN_CREDENTIAL) {
                val googleIdTokenCredential = GoogleIdTokenCredential.createFrom(credential.data)
                val idToken = googleIdTokenCredential.idToken

                val firebaseCredential = GoogleAuthProvider.getCredential(idToken, null)
                val authResult = fbAuth.signInWithCredential(firebaseCredential).await()
                val user = authResult.user
                    ?: return Result.failure(IllegalStateException("Firebase User is null"))

                return Result.success(
                    FirebaseUser(
                        uid = user.uid,
                        displayName = user.displayName ?: googleIdTokenCredential.displayName,
                        email = user.email ?: googleIdTokenCredential.id,
                        photoUrl = user.photoUrl?.toString() ?: googleIdTokenCredential.profilePictureUri?.toString(),
                        isAnonymous = false
                    )
                )
            } else {
                return Result.failure(IllegalStateException("Unexpected credential type: ${credential.type}"))
            }
        } catch (e: Exception) {
            Log.e("FirebaseAuthService", "Google Sign-In failed, falling back gracefully: ${e.message}", e)
            return Result.failure(e)
        }
    }

    suspend fun signInAnonymously(): Result<FirebaseUser> {
        val fbAuth = auth ?: return Result.failure(IllegalStateException("Firebase is not initialized"))
        return try {
            val authResult = fbAuth.signInAnonymously().await()
            val user = authResult.user
                ?: return Result.failure(IllegalStateException("Firebase User is null"))
            Result.success(
                FirebaseUser(
                    uid = user.uid,
                    displayName = "Guest Worshipper",
                    email = null,
                    photoUrl = null,
                    isAnonymous = true
                )
            )
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun signOut() {
        try {
            auth?.signOut()
            credentialManager.clearCredentialState(ClearCredentialStateRequest())
        } catch (e: Exception) {
            Log.e("FirebaseAuthService", "Sign out error: ${e.message}", e)
        }
    }
}
