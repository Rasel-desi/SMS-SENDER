package com.example.firebase

import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import android.util.Log
import androidx.credentials.ClearCredentialStateRequest
import androidx.credentials.CredentialManager
import androidx.credentials.CustomCredential
import androidx.credentials.GetCredentialRequest
import androidx.credentials.exceptions.GetCredentialCancellationException
import androidx.credentials.exceptions.GetCredentialException
import androidx.credentials.exceptions.NoCredentialException
import com.google.android.libraries.identity.googleid.GetGoogleIdOption
import com.google.android.libraries.identity.googleid.GetSignInWithGoogleOption
import com.google.android.libraries.identity.googleid.GoogleIdTokenCredential
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.auth.GoogleAuthProvider
import com.google.firebase.auth.auth
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withContext

private const val AUTH_TAG = "GoogleAuthHelper"

tailrec fun Context?.findActivity(): Activity? =
  when (this) {
    is Activity -> this
    is ContextWrapper -> baseContext.findActivity()
    else -> null
  }

fun FirebaseAuth.authStateFlow(): Flow<FirebaseUser?> = callbackFlow {
  val listener = FirebaseAuth.AuthStateListener { firebaseAuth ->
    trySend(firebaseAuth.currentUser)
  }
  addAuthStateListener(listener)
  awaitClose { removeAuthStateListener(listener) }
}

sealed interface GoogleSignInResult {
  data class Success(val user: FirebaseUser) : GoogleSignInResult

  data object Cancelled : GoogleSignInResult

  data class Error(val message: String) : GoogleSignInResult
}

object GoogleAuthHelper {
  @Suppress("DiscouragedApi")
  private fun resolveDefaultWebClientId(context: Context): String {
    val resId =
      context.resources.getIdentifier("default_web_client_id", "string", context.packageName)
    return if (resId != 0) context.getString(resId).trim() else ""
  }

  private fun firebaseAuthOrNull(): FirebaseAuth? = runCatching { Firebase.auth }.getOrNull()

  suspend fun attemptAutoSignIn(context: Context): Boolean {
    val auth = firebaseAuthOrNull() ?: return false
    if (auth.currentUser != null) return true
    val activity = context.findActivity() ?: return false
    return try {
      val webClientId = resolveDefaultWebClientId(activity)
      if (webClientId.isBlank()) return false

      val credentialManager = CredentialManager.create(activity)
      val googleIdOption =
        GetGoogleIdOption.Builder()
          .setFilterByAuthorizedAccounts(true)
          .setAutoSelectEnabled(true)
          .setServerClientId(webClientId)
          .build()

      val request =
        GetCredentialRequest.Builder()
          .addCredentialOption(googleIdOption)
          .build()

      val response = credentialManager.getCredential(activity, request)
      val credential = response.credential
      if (
        credential is CustomCredential &&
          credential.type == GoogleIdTokenCredential.TYPE_GOOGLE_ID_TOKEN_CREDENTIAL
      ) {
        val idToken = GoogleIdTokenCredential.createFrom(credential.data).idToken
        val firebaseCredential = GoogleAuthProvider.getCredential(idToken, null)
        auth.signInWithCredential(firebaseCredential).await()
        true
      } else {
        false
      }
    } catch (e: CancellationException) {
      throw e
    } catch (_: NoCredentialException) {
      false
    } catch (e: GetCredentialException) {
      Log.d(AUTH_TAG, "Silent Google auto sign-in skipped: ${e.message}")
      false
    } catch (e: Exception) {
      Log.w(AUTH_TAG, "Silent Google auto sign-in failed", e)
      false
    }
  }

  suspend fun signInWithGoogleInteractive(context: Context): GoogleSignInResult {
    val auth =
      firebaseAuthOrNull()
        ?: return GoogleSignInResult.Error(
          "Google Sign-In is not configured in this build (missing app/google-services.json or matching SHA-1 keystore). Add GOOGLE_SERVICES_JSON & DEBUG_KEYSTORE_BASE64 in GitHub Secrets and rebuild, or use local Email & Password."
        )
    val activity =
      context.findActivity()
        ?: return GoogleSignInResult.Error("Unable to find active Activity for Google Sign-In.")
    return try {
      val webClientId = resolveDefaultWebClientId(activity)
      if (webClientId.isBlank()) {
        return GoogleSignInResult.Error(
          "Missing Google Web Client ID (default_web_client_id). Add app/google-services.json (or GOOGLE_SERVICES_JSON secret) and rebuild, or use local Email & Password."
        )
      }

      val credentialManager = CredentialManager.create(activity)
      val signInOption = GetSignInWithGoogleOption.Builder(webClientId).build()
      val request =
        GetCredentialRequest.Builder()
          .addCredentialOption(signInOption)
          .build()

      val response = credentialManager.getCredential(activity, request)
      val credential = response.credential
      if (
        credential is CustomCredential &&
          credential.type == GoogleIdTokenCredential.TYPE_GOOGLE_ID_TOKEN_CREDENTIAL
      ) {
        val idToken = GoogleIdTokenCredential.createFrom(credential.data).idToken
        val firebaseCredential = GoogleAuthProvider.getCredential(idToken, null)
        val authResult = auth.signInWithCredential(firebaseCredential).await()
        val user = authResult.user
        if (user != null) {
          GoogleSignInResult.Success(user)
        } else {
          GoogleSignInResult.Error("Google authentication returned no user.")
        }
      } else {
        GoogleSignInResult.Error("Unexpected credential type received.")
      }
    } catch (e: GetCredentialCancellationException) {
      Log.w(
        AUTH_TAG,
        "Google Sign-In cancelled by user or play services credential check: ${e.message}",
      )
      GoogleSignInResult.Cancelled
    } catch (e: CancellationException) {
      throw e
    } catch (e: NoCredentialException) {
      Log.w(AUTH_TAG, "No Google account available on device: ${e.message}")
      GoogleSignInResult.Error("No Google account found on this device. Please add a Google account in Settings.")
    } catch (e: GetCredentialException) {
      Log.e(AUTH_TAG, "Credential Manager sign-in error", e)
      GoogleSignInResult.Error(e.localizedMessage ?: "Google Sign-In failed.")
    } catch (e: Exception) {
      Log.e(AUTH_TAG, "Firebase Google Sign-In error", e)
      GoogleSignInResult.Error(e.localizedMessage ?: "Google Sign-In failed.")
    }
  }

  suspend fun signOutSafely(context: Context) {
    withContext(NonCancellable) {
      try {
        firebaseAuthOrNull()?.signOut()
      } catch (e: Exception) {
        Log.w(AUTH_TAG, "Firebase signOut failed", e)
      }
      try {
        CredentialManager.create(context.applicationContext)
          .clearCredentialState(ClearCredentialStateRequest())
      } catch (e: Exception) {
        Log.d(AUTH_TAG, "ClearCredentialState skipped: ${e.message}")
      }
    }
  }
}
