package com.example.data

import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import android.util.Log
import androidx.credentials.ClearCredentialStateRequest
import androidx.credentials.CredentialManager
import androidx.credentials.CustomCredential
import androidx.credentials.GetCredentialRequest
import androidx.credentials.exceptions.GetCredentialCancellationException
import com.example.R
import com.google.android.libraries.identity.googleid.GetGoogleIdOption
import com.google.android.libraries.identity.googleid.GetSignInWithGoogleOption
import com.google.android.libraries.identity.googleid.GoogleIdTokenCredential
import com.google.android.libraries.identity.googleid.GoogleIdTokenCredential.Companion.TYPE_GOOGLE_ID_TOKEN_CREDENTIAL
import com.google.firebase.Firebase
import com.google.firebase.FirebaseApp
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.auth.GoogleAuthProvider
import com.google.firebase.auth.auth
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withContext

private const val AUTH_TAG = "SmartSindhAuth"

tailrec fun Context?.findActivity(): Activity? = when (this) {
    is Activity -> this
    is ContextWrapper -> baseContext.findActivity()
    else -> null
}

/**
 * Safely returns FirebaseAuth only when FirebaseApp has been initialized,
 * preventing IllegalStateException crashes on builds without google-services.json.
 */
fun safeGetFirebaseAuth(context: Context? = null): FirebaseAuth? {
    return try {
        if (context != null && FirebaseApp.getApps(context.applicationContext).isEmpty()) {
            FirebaseApp.initializeApp(context.applicationContext)
        }
        if (context != null && FirebaseApp.getApps(context.applicationContext).isEmpty()) {
            Log.w(AUTH_TAG, "FirebaseApp is not initialized; skipping FirebaseAuth.")
            null
        } else {
            Firebase.auth
        }
    } catch (e: Exception) {
        Log.w(AUTH_TAG, "FirebaseAuth unavailable: ${e.message}")
        null
    }
}

/**
 * Safely resolves default_web_client_id; returns empty string if missing or invalid.
 */
fun resolveWebClientId(context: Context): String {
    return try {
        val raw = context.getString(R.string.default_web_client_id).trim()
        if (raw.isBlank() || raw.equals("null", ignoreCase = true)) "" else raw
    } catch (e: Exception) {
        Log.w(AUTH_TAG, "default_web_client_id unavailable: ${e.message}")
        ""
    }
}

fun safeCreateCredentialManager(context: Context): CredentialManager? {
    return try {
        CredentialManager.create(context)
    } catch (e: Exception) {
        Log.w(AUTH_TAG, "CredentialManager unavailable: ${e.message}")
        null
    }
}

fun attemptAutoGoogleSignIn(
    context: Context,
    credentialManager: CredentialManager?,
    scope: CoroutineScope,
    onAuthSuccess: (FirebaseUser) -> Unit,
    onUnauthenticated: () -> Unit
) {
    try {
        val auth = safeGetFirebaseAuth(context) ?: run {
            onUnauthenticated()
            return
        }
        val existing = try {
            auth.currentUser
        } catch (_: Exception) {
            null
        }
        if (existing != null) {
            onAuthSuccess(existing)
            return
        }
        val cm = credentialManager ?: safeCreateCredentialManager(context) ?: run {
            onUnauthenticated()
            return
        }
        val activity = context.findActivity() ?: run {
            onUnauthenticated()
            return
        }
        val clientId = resolveWebClientId(context)
        if (clientId.isBlank()) {
            Log.w(AUTH_TAG, "Skipping auto Google Sign-In: default_web_client_id is blank or missing.")
            onUnauthenticated()
            return
        }
        val googleIdOption = GetGoogleIdOption.Builder()
            .setFilterByAuthorizedAccounts(true)
            .setServerClientId(clientId)
            .setAutoSelectEnabled(true)
            .build()
        val request = GetCredentialRequest.Builder()
            .addCredentialOption(googleIdOption)
            .build()
        scope.launch {
            try {
                val cred = cm.getCredential(activity, request).credential
                if (cred is CustomCredential && cred.type == TYPE_GOOGLE_ID_TOKEN_CREDENTIAL) {
                    val token = GoogleIdTokenCredential.createFrom(cred.data).idToken
                    val res = auth.signInWithCredential(GoogleAuthProvider.getCredential(token, null)).await()
                    val user = res.user
                    if (user != null) onAuthSuccess(user) else onUnauthenticated()
                } else {
                    onUnauthenticated()
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.w(AUTH_TAG, "Auto Google Sign-In skipped: ${e.message}")
                onUnauthenticated()
            }
        }
    } catch (e: Exception) {
        Log.w(AUTH_TAG, "Auto Google Sign-In failed safely: ${e.message}")
        onUnauthenticated()
    }
}

fun launchInteractiveGoogleSignIn(
    context: Context,
    credentialManager: CredentialManager?,
    scope: CoroutineScope,
    onAuthSuccess: (FirebaseUser) -> Unit,
    onAuthError: (String) -> Unit,
    onAuthCancelled: () -> Unit = {}
) {
    try {
        val auth = safeGetFirebaseAuth(context) ?: run {
            val notConfigured = try {
                FirebaseApp.getApps(context.applicationContext).isEmpty()
            } catch (_: Exception) {
                true
            }
            if (notConfigured) {
                onAuthError("Firebase is not configured in this build. Continue as Guest or use offline mode.")
            } else {
                onAuthError("Authentication service is temporarily unavailable. Please try again.")
            }
            return
        }
        val cm = credentialManager ?: safeCreateCredentialManager(context) ?: run {
            onAuthError("Google Sign-In is unavailable on this device.")
            return
        }
        val activity = context.findActivity() ?: run {
            onAuthError("Unable to launch Google Sign-In without an Activity context.")
            return
        }
        val clientId = resolveWebClientId(context)
        if (clientId.isBlank()) {
            onAuthError("Google Sign-In configuration missing (default_web_client_id). You can continue as Guest.")
            return
        }
        val signInOption = GetSignInWithGoogleOption.Builder(serverClientId = clientId).build()
        val request = GetCredentialRequest.Builder()
            .addCredentialOption(signInOption)
            .build()
        scope.launch {
            try {
                val cred = cm.getCredential(activity, request).credential
                if (cred is CustomCredential && cred.type == TYPE_GOOGLE_ID_TOKEN_CREDENTIAL) {
                    val token = GoogleIdTokenCredential.createFrom(cred.data).idToken
                    val res = auth.signInWithCredential(GoogleAuthProvider.getCredential(token, null)).await()
                    val user = res.user
                    if (user != null) onAuthSuccess(user) else onAuthError("Google authentication returned no user.")
                } else {
                    onAuthError("Unexpected credential type received.")
                }
            } catch (e: GetCredentialCancellationException) {
                Log.w(AUTH_TAG, "Google Sign-In flow cancelled or dismissed: ${e.message}", e)
                onAuthCancelled()
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(AUTH_TAG, "Google Sign-In failed", e)
                onAuthError(e.localizedMessage ?: "Google Sign-In failed.")
            }
        }
    } catch (e: Exception) {
        Log.e(AUTH_TAG, "Interactive Google Sign-In init error", e)
        onAuthError(e.localizedMessage ?: "Google Sign-In is currently unavailable.")
    }
}

fun performGoogleSignOut(
    credentialManager: CredentialManager?,
    scope: CoroutineScope,
    onComplete: () -> Unit = {}
) {
    scope.launch {
        withContext(NonCancellable) {
            try {
                credentialManager?.clearCredentialState(ClearCredentialStateRequest())
            } catch (e: Exception) {
                Log.w(AUTH_TAG, "Failed to clear credential state: ${e.message}")
            } finally {
                try {
                    safeGetFirebaseAuth()?.signOut()
                } catch (e: Exception) {
                    Log.w(AUTH_TAG, "Firebase signOut skipped: ${e.message}")
                }
                onComplete()
            }
        }
    }
}
