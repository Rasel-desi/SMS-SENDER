package com.example.firebase

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.AutoMessageRepository
import com.example.data.ExtensionProfileEntity
import com.example.data.RecipientEntity
import com.example.data.SmsForwardRuleEntity
import com.example.data.WebhookEndpointEntity
import com.google.firebase.Timestamp
import com.google.firebase.firestore.FirebaseFirestoreException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.FlowPreview
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.debounce
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext

sealed interface CloudStreamStatus {
  data object Loading : CloudStreamStatus

  data object Connected : CloudStreamStatus

  data class Error(val message: String) : CloudStreamStatus
}

data class CloudSyncUiState(
  val userId: String = "",
  val displayName: String = "",
  val email: String = "",
  val streamStatus: CloudStreamStatus = CloudStreamStatus.Loading,
  val cloudRulesCount: Int = 0,
  val cloudProfilesCount: Int = 0,
  val cloudContactsCount: Int = 0,
  val lastUpdatedAt: Timestamp? = null,
  val isBusy: Boolean = false,
  val lastActionSuccess: Boolean? = null,
  val statusMessage: String = "",
)

private data class CloudSnapshotBundle(
  val profile: UserCloudProfile?,
  val rules: List<CloudSmsRule>,
  val profiles: List<CloudExtensionProfile>,
  val contacts: List<CloudContact>,
  val status: CloudStreamStatus,
)

private data class LocalSyncSnapshot(
  val rules: List<SmsForwardRuleEntity>,
  val extensionProfiles: List<ExtensionProfileEntity>,
  val webhookEndpoints: List<WebhookEndpointEntity>,
  val contacts: List<RecipientEntity>,
  val defaultExtensionWebhookUrl: String,
  val updateCheckUrl: String,
  val defaultCountryCode: String,
)

@OptIn(FlowPreview::class)
class CloudSyncViewModel(
  private val cloudRepository: FirestoreCloudRepository,
  private val localRepository: AutoMessageRepository,
  private val currentUserId: String,
  private val userDisplayName: String,
  private val userEmail: String,
) : ViewModel() {

  private val busyFlow = MutableStateFlow(false)
  private val statusResultFlow = MutableStateFlow<Pair<Boolean?, String>>(null to "")
  private val syncMutex = Mutex()
  private var autoBackupEnabled = false

  private val cloudStreamFlow =
    combine(
      cloudRepository.observeUserProfile(currentUserId),
      cloudRepository.observeCloudRules(currentUserId),
      cloudRepository.observeCloudProfiles(currentUserId),
      cloudRepository.observeCloudContacts(currentUserId),
    ) { profile, rules, profiles, contacts ->
      CloudSnapshotBundle(
        profile = profile,
        rules = rules,
        profiles = profiles,
        contacts = contacts,
        status = CloudStreamStatus.Connected,
      )
    }
      .catch { error ->
        val firestoreError =
          generateSequence(error) { it.cause }
            .filterIsInstance<FirebaseFirestoreException>()
            .firstOrNull()
        if (firestoreError == null && error is CancellationException) throw error
        val rootError = firestoreError ?: error
        if (rootError is Exception) {
          handleFirestoreError(rootError, OperationType.LIST, "users/$currentUserId")
        }
        Log.w(TAG, "Error observing cloud backup data", rootError)
        emit(
          CloudSnapshotBundle(
            profile = null,
            rules = emptyList(),
            profiles = emptyList(),
            contacts = emptyList(),
            status = CloudStreamStatus.Error(rootError.message ?: "Cloud sync unavailable"),
          )
        )
      }

  val uiState: StateFlow<CloudSyncUiState> =
    combine(cloudStreamFlow, busyFlow, statusResultFlow) { bundle, isBusy, statusResult ->
      CloudSyncUiState(
        userId = currentUserId,
        displayName = userDisplayName.ifBlank { bundle.profile?.displayName.orEmpty() },
        email = userEmail.ifBlank { bundle.profile?.email.orEmpty() },
        streamStatus = bundle.status,
        cloudRulesCount = bundle.rules.size,
        cloudProfilesCount = bundle.profiles.size,
        cloudContactsCount = bundle.contacts.size,
        lastUpdatedAt = bundle.profile?.updatedAt,
        isBusy = isBusy,
        lastActionSuccess = statusResult.first,
        statusMessage = statusResult.second,
      )
    }
      .stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
        initialValue =
          CloudSyncUiState(
            userId = currentUserId,
            displayName = userDisplayName,
            email = userEmail,
          ),
      )

  init {
    autoRestoreAndStartSync()
  }

  private fun autoRestoreAndStartSync() {
    viewModelScope.launch {
      // 1. Always restore from Firestore FIRST so a fresh install never overwrites server data.
      val fetchResult = cloudRepository.fetchAllFromCloud(currentUserId)
      fetchResult.fold(
        onSuccess = { payload ->
          val hasCloudData =
            payload.rules.isNotEmpty() ||
              payload.profiles.isNotEmpty() ||
              payload.webhookEndpoints.isNotEmpty() ||
              payload.contacts.isNotEmpty() ||
              payload.profile != null
          if (hasCloudData) {
            mergeCloudPayloadIntoLocal(payload)
          } else {
            val snapshot = readCurrentLocalSnapshot()
            cloudRepository.saveUserProfile(
              userId = currentUserId,
              profile = buildProfile(snapshot),
            )
          }
          // 2. Only enable debounced auto-backup after initial cloud read succeeded.
          autoBackupEnabled = true
          observeLocalChangesForAutoBackup()
        },
        onFailure = { error ->
          Log.w(TAG, "Initial cloud auto-restore skipped; auto-backup paused to protect server data", error)
        },
      )
    }
  }

  private fun observeLocalChangesForAutoBackup() {
    viewModelScope.launch {
      val entitiesFlow =
        combine(
          localRepository.smsForwardRules,
          localRepository.extensionProfiles,
          localRepository.webhookEndpoints,
          localRepository.recipients,
        ) { rules, profiles, webhooks, contacts ->
          Quadruple(rules, profiles, webhooks, contacts)
        }
      val settingsFlow =
        combine(
          localRepository.defaultExtensionWebhookUrl,
          localRepository.updateCheckUrl,
          localRepository.defaultCountryCode,
        ) { extUrl, updateUrl, countryCode ->
          Triple(extUrl, updateUrl, countryCode)
        }
      combine(entitiesFlow, settingsFlow) { entities, settings ->
        LocalSyncSnapshot(
          rules = entities.first,
          extensionProfiles = entities.second,
          webhookEndpoints = entities.third,
          contacts = entities.fourth,
          defaultExtensionWebhookUrl = settings.first,
          updateCheckUrl = settings.second,
          defaultCountryCode = settings.third,
        )
      }
        .distinctUntilChanged()
        .debounce(AUTO_BACKUP_DEBOUNCE_MILLIS)
        .collect { snapshot ->
          if (!autoBackupEnabled) return@collect
          syncMutex.withLock {
            runCatching {
              cloudRepository.backupAllToCloud(
                userId = currentUserId,
                profile = buildProfile(snapshot),
                rules = snapshot.rules,
                extensionProfiles = snapshot.extensionProfiles,
                contacts = snapshot.contacts,
                webhookEndpoints = snapshot.webhookEndpoints,
              )
            }.onFailure { err ->
              Log.w(TAG, "Background auto-backup failed", err)
            }
          }
        }
    }
  }

  private fun buildProfile(snapshot: LocalSyncSnapshot): UserCloudProfile =
    UserCloudProfile(
      userId = currentUserId,
      displayName = userDisplayName,
      email = userEmail,
      defaultExtensionWebhookUrl = snapshot.defaultExtensionWebhookUrl,
      updateCheckUrl = snapshot.updateCheckUrl,
      defaultCountryCode = snapshot.defaultCountryCode,
    )

  private suspend fun readCurrentLocalSnapshot(): LocalSyncSnapshot =
    withContext(Dispatchers.IO) {
      LocalSyncSnapshot(
        rules = localRepository.smsForwardRules.first(),
        extensionProfiles = localRepository.extensionProfiles.first(),
        webhookEndpoints = localRepository.webhookEndpoints.first(),
        contacts = localRepository.recipients.first(),
        defaultExtensionWebhookUrl = localRepository.getDefaultExtensionWebhookUrl(),
        updateCheckUrl = localRepository.getUpdateCheckUrl(),
        defaultCountryCode = localRepository.defaultCountryCode.first(),
      )
    }

  private suspend fun mergeCloudPayloadIntoLocal(
    payload: CloudRestorePayload,
  ): Triple<Int, Int, Int> =
    withContext(Dispatchers.IO) {
      val existingRules = localRepository.smsForwardRules.first()
      val existingProfiles = localRepository.extensionProfiles.first()
      val existingWebhooks = localRepository.webhookEndpoints.first()
      val existingContacts = localRepository.recipients.first()

      var restoredRules = 0
      for (cloudRule in payload.rules) {
        val duplicate =
          existingRules.any {
            it.ruleName.equals(cloudRule.ruleName, ignoreCase = true) &&
              it.targetPhone == cloudRule.targetPhone &&
              it.targetWebhookUrl == cloudRule.targetWebhookUrl &&
              it.webhookPairingNumber == cloudRule.webhookPairingNumber &&
              it.senderFilter == cloudRule.senderFilter
          }
        if (!duplicate) {
          localRepository.saveSmsForwardRule(cloudRule.toLocalEntity())
          restoredRules++
        }
      }

      var restoredProfiles = 0
      for (cloudProfile in payload.profiles) {
        val duplicate =
          existingProfiles.any {
            it.pairingCode.equals(cloudProfile.pairingCode, ignoreCase = true) &&
              it.profileName.equals(cloudProfile.profileName, ignoreCase = true) &&
              it.webhookUrl == cloudProfile.webhookUrl
          }
        if (!duplicate) {
          localRepository.saveExtensionProfile(cloudProfile.toLocalEntity())
          restoredProfiles++
        }
      }

      for (cloudWebhook in payload.webhookEndpoints) {
        val duplicate =
          existingWebhooks.any {
            it.url.equals(cloudWebhook.url, ignoreCase = true) &&
              it.pairingNumber == cloudWebhook.pairingNumber &&
              it.name.equals(cloudWebhook.name, ignoreCase = true)
          }
        if (!duplicate) {
          localRepository.saveWebhookEndpoint(cloudWebhook.toLocalEntity())
        }
      }

      var restoredContacts = 0
      for (cloudContact in payload.contacts) {
        val duplicate =
          existingContacts.any {
            it.displayName.equals(cloudContact.displayName, ignoreCase = true) &&
              it.phoneDigits == cloudContact.phoneDigits &&
              it.webhookUrl == cloudContact.webhookUrl
          }
        if (!duplicate) {
          localRepository.saveRecipient(cloudContact.toLocalEntity())
          restoredContacts++
        }
      }

      payload.profile?.let { prof ->
        if (prof.defaultExtensionWebhookUrl.isNotBlank()) {
          localRepository.setDefaultExtensionWebhookUrl(prof.defaultExtensionWebhookUrl)
        }
        if (
          prof.updateCheckUrl.isNotBlank() &&
            !prof.updateCheckUrl.contains("mdmoniruzzamanrasel/sms-sender-updates", ignoreCase = true) &&
            !prof.updateCheckUrl.contains("raw.githubusercontent.com/rasel-desi/sms-sender/main/update.json", ignoreCase = true)
        ) {
          localRepository.setUpdateCheckUrl(prof.updateCheckUrl)
        }
        if (prof.defaultCountryCode.isNotBlank()) {
          localRepository.setDefaultCountryCode(prof.defaultCountryCode)
        }
      }

      Triple(restoredRules, restoredProfiles, restoredContacts)
    }

  fun backupLocalToCloud(
    rules: List<SmsForwardRuleEntity>,
    extensionProfiles: List<ExtensionProfileEntity>,
    contacts: List<RecipientEntity>,
    defaultExtensionWebhookUrl: String,
    updateCheckUrl: String,
    defaultCountryCode: String,
    webhookEndpoints: List<WebhookEndpointEntity> = emptyList(),
    successMessageFormatter: (Int, Int, Int) -> String,
    errorMessageFormatter: (String) -> String,
  ) {
    if (busyFlow.value) return
    viewModelScope.launch {
      busyFlow.value = true
      statusResultFlow.value = null to ""
      val profile =
        UserCloudProfile(
          userId = currentUserId,
          displayName = userDisplayName,
          email = userEmail,
          defaultExtensionWebhookUrl = defaultExtensionWebhookUrl,
          updateCheckUrl = updateCheckUrl,
          defaultCountryCode = defaultCountryCode,
        )
      val result =
        syncMutex.withLock {
          cloudRepository.backupAllToCloud(
            userId = currentUserId,
            profile = profile,
            rules = rules,
            extensionProfiles = extensionProfiles,
            contacts = contacts,
            webhookEndpoints = webhookEndpoints,
          )
        }
      busyFlow.value = false
      result.fold(
        onSuccess = { summary ->
          autoBackupEnabled = true
          statusResultFlow.value =
            true to
              successMessageFormatter(
                summary.rulesCount,
                summary.profilesCount,
                summary.contactsCount,
              )
        },
        onFailure = { error ->
          statusResultFlow.value =
            false to errorMessageFormatter(error.localizedMessage ?: "Sync error")
        },
      )
    }
  }

  fun restoreCloudToLocal(
    successMessageFormatter: (Int, Int, Int) -> String,
    emptyCloudMessage: String,
    errorMessageFormatter: (String) -> String,
  ) {
    if (busyFlow.value) return
    viewModelScope.launch {
      busyFlow.value = true
      statusResultFlow.value = null to ""
      val result = cloudRepository.fetchAllFromCloud(currentUserId)
      result.fold(
        onSuccess = { payload ->
          if (
            payload.rules.isEmpty() &&
              payload.profiles.isEmpty() &&
              payload.webhookEndpoints.isEmpty() &&
              payload.contacts.isEmpty() &&
              payload.profile == null
          ) {
            busyFlow.value = false
            statusResultFlow.value = false to emptyCloudMessage
            return@fold
          }

          val restoredCounts = mergeCloudPayloadIntoLocal(payload)
          autoBackupEnabled = true

          busyFlow.value = false
          statusResultFlow.value =
            true to
              successMessageFormatter(
                restoredCounts.first,
                restoredCounts.second,
                restoredCounts.third,
              )
        },
        onFailure = { error ->
          busyFlow.value = false
          statusResultFlow.value =
            false to errorMessageFormatter(error.localizedMessage ?: "Restore error")
        },
      )
    }
  }

  private data class Quadruple<A, B, C, D>(
    val first: A,
    val second: B,
    val third: C,
    val fourth: D,
  )

  private companion object {
    const val TAG = "CloudSyncVM"
    const val STOP_TIMEOUT_MILLIS = 5_000L
    const val AUTO_BACKUP_DEBOUNCE_MILLIS = 2_500L
  }
}
