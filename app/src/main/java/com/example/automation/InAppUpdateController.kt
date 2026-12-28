package com.example.automation

import android.content.Context
import android.util.Log
import androidx.activity.result.ActivityResultLauncher
import androidx.activity.result.IntentSenderRequest
import com.google.android.play.core.appupdate.AppUpdateInfo
import com.google.android.play.core.appupdate.AppUpdateManager
import com.google.android.play.core.appupdate.AppUpdateManagerFactory
import com.google.android.play.core.appupdate.AppUpdateOptions
import com.google.android.play.core.install.InstallStateUpdatedListener
import com.google.android.play.core.install.model.AppUpdateType
import com.google.android.play.core.install.model.InstallStatus
import com.google.android.play.core.install.model.UpdateAvailability
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

sealed interface PlayInAppUpdateUiState {
  data object Idle : PlayInAppUpdateUiState

  data object Checking : PlayInAppUpdateUiState

  data class Available(
    val availableVersionCode: Int,
    val isFlexibleAllowed: Boolean,
    val isImmediateAllowed: Boolean,
  ) : PlayInAppUpdateUiState

  data class Downloading(
    val bytesDownloaded: Long,
    val totalBytesToDownload: Long,
  ) : PlayInAppUpdateUiState {
    val progressFraction: Float
      get() =
        if (totalBytesToDownload > 0L) {
          (bytesDownloaded.toFloat() / totalBytesToDownload.toFloat()).coerceIn(0f, 1f)
        } else {
          0f
        }

    val progressPercent: Int
      get() = (progressFraction * 100f).toInt().coerceIn(0, 100)
  }

  data object Downloaded : PlayInAppUpdateUiState

  data object Installing : PlayInAppUpdateUiState

  data object NotAvailable : PlayInAppUpdateUiState

  data class Unavailable(val reason: String) : PlayInAppUpdateUiState
}

/**
 * Play-Policy-compliant controller for seamless Google Play In-App Updates (Flexible & Immediate)
 * that update the app directly inside the app without uninstalling or losing local data.
 *
 * Gracefully reports [PlayInAppUpdateUiState.NotAvailable] or [PlayInAppUpdateUiState.Unavailable]
 * on sideloaded / debug builds so the UI falls back cleanly to the signed HTTPS release checker.
 */
class InAppUpdateController(context: Context) {

  private val appContext = context.applicationContext
  private val playManager: AppUpdateManager? =
    try {
      AppUpdateManagerFactory.create(appContext)
    } catch (t: Throwable) {
      Log.w(TAG, "Play AppUpdateManager unavailable: ${t.message}")
      null
    }

  private val _state = MutableStateFlow<PlayInAppUpdateUiState>(PlayInAppUpdateUiState.Idle)
  val state: StateFlow<PlayInAppUpdateUiState> = _state.asStateFlow()

  private var latestPlayInfo: AppUpdateInfo? = null
  private var isListenerRegistered = false

  private val installStateListener = InstallStateUpdatedListener { installState ->
    when (installState.installStatus()) {
      InstallStatus.DOWNLOADING -> {
        _state.value =
          PlayInAppUpdateUiState.Downloading(
            bytesDownloaded = installState.bytesDownloaded(),
            totalBytesToDownload = installState.totalBytesToDownload(),
          )
      }
      InstallStatus.DOWNLOADED -> {
        _state.value = PlayInAppUpdateUiState.Downloaded
      }
      InstallStatus.INSTALLING -> {
        _state.value = PlayInAppUpdateUiState.Installing
      }
      InstallStatus.INSTALLED -> {
        _state.value = PlayInAppUpdateUiState.NotAvailable
      }
      InstallStatus.CANCELED -> {
        latestPlayInfo?.let { info ->
          _state.value =
            PlayInAppUpdateUiState.Available(
              availableVersionCode = info.availableVersionCode(),
              isFlexibleAllowed = info.isUpdateTypeAllowed(AppUpdateType.FLEXIBLE),
              isImmediateAllowed = info.isUpdateTypeAllowed(AppUpdateType.IMMEDIATE),
            )
        } ?: run { _state.value = PlayInAppUpdateUiState.Idle }
      }
      InstallStatus.FAILED -> {
        _state.value = PlayInAppUpdateUiState.Unavailable("Install status failed")
      }
      else -> Unit
    }
  }

  init {
    registerListenerSafely()
  }

  fun checkPlayUpdate() {
    val manager = playManager
    if (manager == null) {
      _state.value = PlayInAppUpdateUiState.NotAvailable
      return
    }
    _state.value = PlayInAppUpdateUiState.Checking
    try {
      manager.appUpdateInfo
        .addOnSuccessListener { info ->
          latestPlayInfo = info
          when {
            info.installStatus() == InstallStatus.DOWNLOADED -> {
              _state.value = PlayInAppUpdateUiState.Downloaded
            }
            info.installStatus() == InstallStatus.DOWNLOADING -> {
              _state.value =
                PlayInAppUpdateUiState.Downloading(
                  bytesDownloaded = info.bytesDownloaded(),
                  totalBytesToDownload = info.totalBytesToDownload(),
                )
            }
            info.updateAvailability() == UpdateAvailability.UPDATE_AVAILABLE &&
              (info.isUpdateTypeAllowed(AppUpdateType.FLEXIBLE) ||
                info.isUpdateTypeAllowed(AppUpdateType.IMMEDIATE)) -> {
              _state.value =
                PlayInAppUpdateUiState.Available(
                  availableVersionCode = info.availableVersionCode(),
                  isFlexibleAllowed = info.isUpdateTypeAllowed(AppUpdateType.FLEXIBLE),
                  isImmediateAllowed = info.isUpdateTypeAllowed(AppUpdateType.IMMEDIATE),
                )
            }
            else -> {
              _state.value = PlayInAppUpdateUiState.NotAvailable
            }
          }
        }
        .addOnFailureListener { error ->
          Log.d(TAG, "Play in-app update check fallback: ${error.message}")
          _state.value = PlayInAppUpdateUiState.NotAvailable
        }
    } catch (t: Throwable) {
      Log.w(TAG, "Play in-app update exception: ${t.message}")
      _state.value = PlayInAppUpdateUiState.NotAvailable
    }
  }

  fun startInAppUpdate(
    launcher: ActivityResultLauncher<IntentSenderRequest>,
    preferImmediate: Boolean = false,
  ): Boolean {
    val manager = playManager ?: return false
    val info = latestPlayInfo ?: return false
    val updateType =
      when {
        preferImmediate && info.isUpdateTypeAllowed(AppUpdateType.IMMEDIATE) ->
          AppUpdateType.IMMEDIATE
        info.isUpdateTypeAllowed(AppUpdateType.FLEXIBLE) -> AppUpdateType.FLEXIBLE
        info.isUpdateTypeAllowed(AppUpdateType.IMMEDIATE) -> AppUpdateType.IMMEDIATE
        else -> return false
      }
    return try {
      val options = AppUpdateOptions.newBuilder(updateType).build()
      manager.startUpdateFlowForResult(info, launcher, options)
    } catch (t: Throwable) {
      Log.w(TAG, "Failed to launch Play in-app update flow: ${t.message}")
      false
    }
  }

  fun resumeIfInProgress(launcher: ActivityResultLauncher<IntentSenderRequest>) {
    val manager = playManager ?: return
    try {
      manager.appUpdateInfo.addOnSuccessListener { info ->
        latestPlayInfo = info
        when {
          info.installStatus() == InstallStatus.DOWNLOADED -> {
            _state.value = PlayInAppUpdateUiState.Downloaded
          }
          info.updateAvailability() == UpdateAvailability.DEVELOPER_TRIGGERED_UPDATE_IN_PROGRESS &&
            info.isUpdateTypeAllowed(AppUpdateType.IMMEDIATE) -> {
            try {
              val options = AppUpdateOptions.newBuilder(AppUpdateType.IMMEDIATE).build()
              manager.startUpdateFlowForResult(info, launcher, options)
            } catch (_: Throwable) {}
          }
        }
      }
    } catch (_: Throwable) {}
  }

  fun completeFlexibleUpdate(): Boolean {
    val manager = playManager ?: return false
    return try {
      _state.value = PlayInAppUpdateUiState.Installing
      manager.completeUpdate()
      true
    } catch (t: Throwable) {
      Log.w(TAG, "completeUpdate failed: ${t.message}")
      _state.value = PlayInAppUpdateUiState.Downloaded
      false
    }
  }

  fun dispose() {
    if (isListenerRegistered) {
      try {
        playManager?.unregisterListener(installStateListener)
      } catch (_: Throwable) {}
      isListenerRegistered = false
    }
  }

  private fun registerListenerSafely() {
    if (playManager == null || isListenerRegistered) return
    try {
      playManager.registerListener(installStateListener)
      isListenerRegistered = true
    } catch (_: Throwable) {}
  }

  companion object {
    private const val TAG = "InAppUpdateController"
  }
}
