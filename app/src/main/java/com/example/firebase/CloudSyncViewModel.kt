package com.example.firebase

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.AutoMessageRepository
import com.example.data.ExtensionProfileEntity
import com.example.data.RecipientEntity
import com.example.data.SmsForwardRuleEntity
import com.google.firebase.Timestamp
import com.google.firebase.firestore.FirebaseFirestoreException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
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

class CloudSyncViewModel(
  private val cloudRepository: FirestoreCloudRepository,
  private val localRepository: AutoMessageRepository,
  private val currentUserId: String,
  private val userDisplayName: String,
  private val userEmail: String,
) : ViewModel() {

  private val busyFlow = MutableStateFlow(false)
  private val statusResultFlow = MutableStateFlow<Pair<Boolean?, String>>(null to "")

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
    ensureInitialUserProfile()
  }

  private fun ensureInitialUserProfile() {
    viewModelScope.launch {
      val defaultExtUrl = withContext(Dispatchers.IO) { localRepository.getDefaultExtensionWebhookUrl() }
      val updateUrl = withContext(Dispatchers.IO) { localRepository.getUpdateCheckUrl() }
      val countryCode = withContext(Dispatchers.IO) { localRepository.defaultCountryCode.first() }
      cloudRepository.saveUserProfile(
        userId = currentUserId,
        profile =
          UserCloudProfile(
            userId = currentUserId,
            displayName = userDisplayName,
            email = userEmail,
            defaultExtensionWebhookUrl = defaultExtUrl,
            updateCheckUrl = updateUrl,
            defaultCountryCode = countryCode,
          ),
      )
    }
  }

  fun backupLocalToCloud(
    rules: List<SmsForwardRuleEntity>,
    extensionProfiles: List<ExtensionProfileEntity>,
    contacts: List<RecipientEntity>,
    defaultExtensionWebhookUrl: String,
    updateCheckUrl: String,
    defaultCountryCode: String,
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
        cloudRepository.backupAllToCloud(
          userId = currentUserId,
          profile = profile,
          rules = rules,
          extensionProfiles = extensionProfiles,
          contacts = contacts,
        )
      busyFlow.value = false
      result.fold(
        onSuccess = { summary ->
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
              payload.contacts.isEmpty() &&
              payload.profile == null
          ) {
            busyFlow.value = false
            statusResultFlow.value = false to emptyCloudMessage
            return@fold
          }

          val restoredCounts =
            withContext(Dispatchers.IO) {
              val existingRules = localRepository.smsForwardRules.first()
              val existingProfiles = localRepository.extensionProfiles.first()
              val existingContacts = localRepository.recipients.first()

              var restoredRules = 0
              for (cloudRule in payload.rules) {
                val duplicate =
                  existingRules.any {
                    it.ruleName.equals(cloudRule.ruleName, ignoreCase = true) &&
                      it.targetPhone == cloudRule.targetPhone &&
                      it.targetWebhookUrl == cloudRule.targetWebhookUrl &&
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
                      it.profileName.equals(cloudProfile.profileName, ignoreCase = true)
                  }
                if (!duplicate) {
                  localRepository.saveExtensionProfile(cloudProfile.toLocalEntity())
                  restoredProfiles++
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

  private companion object {
    const val TAG = "CloudSyncVM"
    const val STOP_TIMEOUT_MILLIS = 5_000L
  }
}
