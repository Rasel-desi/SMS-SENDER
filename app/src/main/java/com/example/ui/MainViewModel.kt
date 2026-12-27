package com.example.ui

import android.app.Application
import android.os.Build
import android.telephony.SmsManager
import android.widget.Toast
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.BartaAutoApplication
import com.example.BuildConfig
import com.example.automation.AppUpdateManager
import com.example.automation.AutomationDemoRunner
import com.example.automation.AutoSendStateManager
import com.example.automation.MessageAlarmScheduler
import com.example.automation.MessagingChannelLauncher
import com.example.automation.NotificationHelper
import com.example.automation.SimSlotResolver
import com.example.automation.SmsForwarder
import com.example.automation.WebLinkSender
import com.example.automation.WebhookRetryScheduler
import com.example.automation.WhatsAppLauncher
import com.example.data.AppLanguage
import com.example.data.AppThemeMode
import com.example.data.AppUpdateInfo
import com.example.data.AppUpdateState
import com.example.data.AutoMessageRepository
import com.example.data.ContactGroupEntity
import com.example.data.ContactGroupMemberCrossRef
import com.example.data.DemoTestReport
import com.example.data.DeveloperInfo
import com.example.data.ExtensionProfileEntity
import com.example.data.ForwardChannel
import com.example.data.IncomingSmsEntity
import com.example.data.LogStatus
import com.example.data.MessageLogEntity
import com.example.data.PendingWebhookRetryEntity
import com.example.data.PhoneUtils
import com.example.data.RecipientEntity
import com.example.data.RepeatMode
import com.example.data.ScheduleStatus
import com.example.data.ScheduledMessageEntity
import com.example.data.SimSlotFilter
import com.example.data.SmsForwardRuleEntity
import com.example.data.WebUrlUtils
import com.example.data.WebhookEndpointEntity
import com.example.data.WebhookRequestConfig
import com.example.data.WebhookTestState
import com.example.data.WhatsAppType
import com.example.ui.strings.AppStrings
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

data class SystemReadiness(
  val isWhatsAppInstalled: Boolean = false,
  val isWhatsAppBusinessInstalled: Boolean = false,
  val isImoInstalled: Boolean = false,
  val isTelegramInstalled: Boolean = false,
  val isMessengerInstalled: Boolean = false,
  val isViberInstalled: Boolean = false,
  val isEmailAvailable: Boolean = false,
  val isNetworkAvailable: Boolean = true,
  val isAccessibilityEnabled: Boolean = false,
  val canScheduleExactAlarms: Boolean = false,
  val hasNotificationPermission: Boolean = false,
  val hasReceiveSmsPermission: Boolean = false,
  val hasReadSmsPermission: Boolean = false,
  val hasSendSmsPermission: Boolean = false,
  val hasPhoneStatePermission: Boolean = false,
  val hasNotificationListenerAccess: Boolean = false,
  val sim1CarrierName: String = "",
  val sim2CarrierName: String = "",
) {
  val hasAnyWhatsApp: Boolean
    get() = isWhatsAppInstalled || isWhatsAppBusinessInstalled

  val hasIncomingSmsPermissions: Boolean
    get() = hasReceiveSmsPermission && hasReadSmsPermission

  fun isChannelReady(channel: ForwardChannel): Boolean =
    when (channel) {
      ForwardChannel.WHATSAPP -> isWhatsAppInstalled || isWhatsAppBusinessInstalled
      ForwardChannel.WHATSAPP_BUSINESS -> isWhatsAppBusinessInstalled || isWhatsAppInstalled
      ForwardChannel.SMS -> hasSendSmsPermission
      ForwardChannel.IMO -> isImoInstalled
      ForwardChannel.TELEGRAM -> isTelegramInstalled
      ForwardChannel.MESSENGER -> isMessengerInstalled
      ForwardChannel.VIBER -> isViberInstalled
      ForwardChannel.EMAIL -> isEmailAvailable
      ForwardChannel.WEBHOOK -> isNetworkAvailable
    }
}

enum class ScheduleFilter {
  ALL,
  ACTIVE,
  SENT,
}

data class MainUiState(
  val recipients: List<RecipientEntity> = emptyList(),
  val contactGroups: List<ContactGroupEntity> = emptyList(),
  val groupMembersMap: Map<Long, List<RecipientEntity>> = emptyMap(),
  val recipientGroupsMap: Map<Long, List<ContactGroupEntity>> = emptyMap(),
  val schedules: List<ScheduledMessageEntity> = emptyList(),
  val smsRules: List<SmsForwardRuleEntity> = emptyList(),
  val incomingSmsList: List<IncomingSmsEntity> = emptyList(),
  val logs: List<MessageLogEntity> = emptyList(),
  val language: AppLanguage = AppLanguage.BENGALI,
  val autoReturnAfterSend: Boolean = true,
  val defaultCountryCode: String = "880",
  val readiness: SystemReadiness = SystemReadiness(),
  val scheduleFilter: ScheduleFilter = ScheduleFilter.ALL,
  val monitorSim1: Boolean = true,
  val monitorSim2: Boolean = true,
  val monitorWhatsApp: Boolean = true,
  val webhookAutoRetry: Boolean = true,
  val pendingWebhookRetries: List<PendingWebhookRetryEntity> = emptyList(),
  val webhookRequestConfig: WebhookRequestConfig = WebhookRequestConfig(),
  val webhookEndpoints: List<WebhookEndpointEntity> = emptyList(),
  val webhookTestState: WebhookTestState = WebhookTestState.Idle,
  val extensionProfiles: List<ExtensionProfileEntity> = emptyList(),
  val defaultExtensionWebhookUrl: String = "",
  val updateCheckUrl: String = "",
  val autoCheckUpdates: Boolean = true,
  val appUpdateState: AppUpdateState = AppUpdateState.Idle,
  val developerInfo: DeveloperInfo = DeveloperInfo(),
  val themeMode: AppThemeMode = AppThemeMode.LIGHT,
  val lastDemoTestReport: DemoTestReport? = null,
  val demoSessionEmail: String = "",
) {
  val strings: AppStrings
    get() = AppStrings.forLanguage(language)

  val activeExtensionProfileCount: Int
    get() = extensionProfiles.count { it.isEnabled }

  val activeWebhookEndpointCount: Int
    get() = webhookEndpoints.count { it.isEnabled }

  val activeRuleCount: Int
    get() = schedules.count { it.isEnabled } + smsRules.count { it.isEnabled } + activeExtensionProfileCount

  val autoSentCount: Int
    get() =
      logs.count {
        it.status == LogStatus.AUTO_SENT ||
          it.status == LogStatus.OPENED_CHAT ||
          it.status == LogStatus.SMS_FORWARDED ||
          it.status == LogStatus.SMS_SENT ||
          it.status == LogStatus.CHANNEL_SENT ||
          it.status == LogStatus.WEBHOOK_SENT
      }
}

private data class PrefsSnapshot(
  val language: AppLanguage,
  val autoReturn: Boolean,
  val countryCode: String,
  val readiness: SystemReadiness,
  val filter: ScheduleFilter,
  val monitorSim1: Boolean,
  val monitorSim2: Boolean,
  val monitorWhatsApp: Boolean,
  val webhookAutoRetry: Boolean,
  val webhookRequestConfig: WebhookRequestConfig,
  val defaultExtensionWebhookUrl: String,
  val updateCheckUrl: String,
  val autoCheckUpdates: Boolean,
  val appUpdateState: AppUpdateState,
  val developerInfo: DeveloperInfo,
  val themeMode: AppThemeMode,
  val lastDemoTestReport: DemoTestReport?,
  val demoSessionEmail: String,
  val webhookTestState: WebhookTestState,
)

private data class UpdateAndDevBundle(
  val updateCheckUrl: String,
  val autoCheckUpdates: Boolean,
  val appUpdateState: AppUpdateState,
  val developerInfo: DeveloperInfo,
  val themeMode: AppThemeMode,
  val lastDemoTestReport: DemoTestReport?,
  val demoSessionEmail: String,
  val webhookTestState: WebhookTestState,
)

const val DEFAULT_DEMO_EMAIL = "demo@smssender.app"

private val DEMO_EMAIL_REGEX =
  Regex("^[A-Za-z0-9+_.-]+@[A-Za-z0-9-]+\\.[A-Za-z0-9.-]{2,}$")

fun isValidDemoEmail(email: String): Boolean {
  val trimmed = email.trim()
  return trimmed.length in 5..120 && DEMO_EMAIL_REGEX.matches(trimmed)
}

private val knownChannelLabels =
  listOf(
    "WA Business",
    "WhatsApp",
    "SMS",
    "imo",
    "Telegram",
    "Messenger",
    "Viber",
    "Email",
    "Web Link",
    "ওয়েব লিংক",
    "Webhook",
  )

fun stripChannelLabelSuffix(recipientName: String): String {
  var cleaned = recipientName.trim()
  for (label in knownChannelLabels) {
    val suffix = " ($label)"
    if (cleaned.endsWith(suffix, ignoreCase = true)) {
      cleaned = cleaned.dropLast(suffix.length).trim()
      break
    }
  }
  return cleaned
}

fun inferRetryChannel(
  log: MessageLogEntity,
  fallbackRecipients: List<RecipientEntity> = emptyList(),
): ForwardChannel {
  val combined = "${log.detail} ${log.recipientName}"
  val trimmedTarget = log.recipientPhone.trim()

  return when {
    combined.contains("WA Business", ignoreCase = true) ||
      combined.contains("WHATSAPP_BUSINESS", ignoreCase = true) ->
      ForwardChannel.WHATSAPP_BUSINESS
    combined.contains("WhatsApp", ignoreCase = true) -> ForwardChannel.WHATSAPP
    combined.contains("SEND_SMS", ignoreCase = true) ||
      combined.contains("SMS forward", ignoreCase = true) ||
      combined.contains("SMS sent", ignoreCase = true) ||
      combined.contains("SMS send failed", ignoreCase = true) ||
      combined.contains("(SMS)", ignoreCase = true) ||
      combined.contains("via SMS", ignoreCase = true) -> ForwardChannel.SMS
    Regex("""(^|[\s(])imo([\s)]|$)""", RegexOption.IGNORE_CASE).containsMatchIn(combined) ->
      ForwardChannel.IMO
    combined.contains("Telegram", ignoreCase = true) ||
      (trimmedTarget.startsWith("@") && !trimmedTarget.contains(".")) -> ForwardChannel.TELEGRAM
    combined.contains("Messenger", ignoreCase = true) -> ForwardChannel.MESSENGER
    combined.contains("Viber", ignoreCase = true) -> ForwardChannel.VIBER
    combined.contains("Web Link", ignoreCase = true) ||
      combined.contains("ওয়েব লিংক", ignoreCase = true) ||
      combined.contains("Webhook", ignoreCase = true) ||
      trimmedTarget.startsWith("http://", ignoreCase = true) ||
      trimmedTarget.startsWith("https://", ignoreCase = true) -> ForwardChannel.WEBHOOK
    combined.contains("Email", ignoreCase = true) ||
      (trimmedTarget.contains("@") && trimmedTarget.contains(".")) -> ForwardChannel.EMAIL
    else -> {
      val cleanName = stripChannelLabelSuffix(log.recipientName)
      val targetDigits = trimmedTarget.filter { it.isDigit() }
      val matchedRecipient =
        fallbackRecipients.firstOrNull { recipient ->
          (targetDigits.isNotEmpty() && recipient.phoneDigits == targetDigits) ||
            (cleanName.isNotEmpty() && recipient.displayName.equals(cleanName, ignoreCase = true))
        }
      matchedRecipient?.preferredPlatform ?: ForwardChannel.WHATSAPP
    }
  }
}

fun normalizeScheduleTarget(
  rawInput: String,
  countryCode: String,
  channel: ForwardChannel,
): String {
  val trimmed = rawInput.trim()
  if (trimmed.isEmpty()) return ""
  return when (channel) {
    ForwardChannel.TELEGRAM ->
      if (trimmed.startsWith("@") && trimmed.length >= 3) ""
      else PhoneUtils.normalizeDigits(trimmed, countryCode)
    ForwardChannel.MESSENGER ->
      if (trimmed.any { it.isLetter() }) trimmed
      else PhoneUtils.normalizeDigits(trimmed, countryCode)
    ForwardChannel.EMAIL,
    ForwardChannel.WEBHOOK -> ""
    else -> PhoneUtils.normalizeDigits(trimmed, countryCode)
  }
}

fun buildQuickTestSchedule(
  recipient: RecipientEntity,
  channel: ForwardChannel,
  messageText: String,
  autoTapEnabled: Boolean = true,
  nowMillis: Long = System.currentTimeMillis(),
): ScheduledMessageEntity {
  val appType =
    if (channel == ForwardChannel.WHATSAPP_BUSINESS) WhatsAppType.WHATSAPP_BUSINESS
    else WhatsAppType.WHATSAPP
  val targetEmail = if (channel == ForwardChannel.EMAIL) recipient.email.trim() else ""
  val targetWebhookUrl =
    if (channel == ForwardChannel.WEBHOOK) WebUrlUtils.normalize(recipient.webhookUrl) else ""
  val phone =
    when (channel) {
      ForwardChannel.EMAIL,
      ForwardChannel.WEBHOOK -> ""
      ForwardChannel.MESSENGER -> recipient.phoneDigits.ifBlank { recipient.messengerTarget.trim() }
      else -> recipient.phoneDigits
    }
  return ScheduledMessageEntity(
    id = 0L,
    recipientId = recipient.id,
    recipientName = recipient.displayName,
    recipientPhone = phone,
    appType = appType,
    channel = channel,
    targetEmail = targetEmail,
    targetWebhookUrl = targetWebhookUrl,
    messageText = messageText.trim(),
    scheduledTimeMillis = nowMillis,
    autoTapEnabled = autoTapEnabled,
  )
}

class MainViewModel(application: Application) : AndroidViewModel(application) {
  private val appContext = application.applicationContext ?: application
  private val repository: AutoMessageRepository = BartaAutoApplication.repositoryFor(appContext)

  private val readinessFlow = MutableStateFlow(SystemReadiness())
  private val filterFlow = MutableStateFlow(ScheduleFilter.ALL)
  private val appUpdateStateFlow = MutableStateFlow<AppUpdateState>(AppUpdateState.Idle)
  private val lastDemoTestReportFlow = MutableStateFlow<DemoTestReport?>(null)
  private val webhookTestStateFlow = MutableStateFlow<WebhookTestState>(WebhookTestState.Idle)
  private var didAutoCheckUpdates = false

  private val updateAndDevFlow =
    combine(
      repository.updateCheckUrl,
      repository.autoCheckUpdates,
      appUpdateStateFlow,
      repository.developerInfo,
      combine(
        repository.themeMode,
        lastDemoTestReportFlow,
        repository.demoSessionEmail,
        webhookTestStateFlow,
      ) { theme, demoReport, demoEmail, webhookTest ->
        listOf(theme, demoReport, demoEmail, webhookTest)
      },
    ) { updateUrl, autoCheck, updateState, devInfo, extraBundle ->
      UpdateAndDevBundle(
        updateCheckUrl = updateUrl,
        autoCheckUpdates = autoCheck,
        appUpdateState = updateState,
        developerInfo = devInfo,
        themeMode = extraBundle[0] as AppThemeMode,
        lastDemoTestReport = extraBundle[1] as DemoTestReport?,
        demoSessionEmail = extraBundle[2] as String,
        webhookTestState = extraBundle[3] as WebhookTestState,
      )
    }

  private val simMonitoringFlow =
    combine(
      repository.monitorSim1,
      repository.monitorSim2,
      repository.monitorWhatsApp,
      repository.webhookAutoRetry,
      combine(
        repository.webhookRequestConfig,
        repository.defaultExtensionWebhookUrl,
        updateAndDevFlow,
      ) { cfg, url, updateAndDev ->
        Triple(cfg, url, updateAndDev)
      },
    ) { sim1, sim2, wa, webhookRetry, configTriple ->
      Pair(listOf(sim1, sim2, wa, webhookRetry), configTriple)
    }

  private val prefsFlow =
    combine(
      repository.language,
      repository.autoReturnAfterSend,
      repository.defaultCountryCode,
      readinessFlow,
      combine(filterFlow, simMonitoringFlow) { filter, simAndConfig -> filter to simAndConfig },
    ) { language, autoReturn, countryCode, readiness, filterAndSimConfig ->
      val toggles = filterAndSimConfig.second.first
      val (webhookConfig, defaultExtUrl, updateAndDev) = filterAndSimConfig.second.second
      PrefsSnapshot(
        language = language,
        autoReturn = autoReturn,
        countryCode = countryCode,
        readiness = readiness,
        filter = filterAndSimConfig.first,
        monitorSim1 = toggles[0],
        monitorSim2 = toggles[1],
        monitorWhatsApp = toggles[2],
        webhookAutoRetry = toggles[3],
        webhookRequestConfig = webhookConfig,
        defaultExtensionWebhookUrl = defaultExtUrl,
        updateCheckUrl = updateAndDev.updateCheckUrl,
        autoCheckUpdates = updateAndDev.autoCheckUpdates,
        appUpdateState = updateAndDev.appUpdateState,
        developerInfo = updateAndDev.developerInfo,
        themeMode = updateAndDev.themeMode,
        lastDemoTestReport = updateAndDev.lastDemoTestReport,
        demoSessionEmail = updateAndDev.demoSessionEmail,
        webhookTestState = updateAndDev.webhookTestState,
      )
    }

  private data class ContactsBundle(
    val recipients: List<RecipientEntity>,
    val groups: List<ContactGroupEntity>,
    val memberships: List<ContactGroupMemberCrossRef>,
  )

  private val contactsBundleFlow =
    combine(
      repository.recipients,
      repository.contactGroups,
      repository.groupMemberships,
    ) { recipients, groups, memberships ->
      ContactsBundle(recipients, groups, memberships)
    }

  private val smsAndLogsFlow =
    combine(
      repository.smsForwardRules,
      repository.incomingSmsList,
      repository.recentLogs,
      repository.pendingWebhookRetries,
      combine(repository.extensionProfiles, repository.webhookEndpoints) { profiles, endpoints ->
        profiles to endpoints
      },
    ) { rules, incomingSms, logs, pendingRetries, profilesAndEndpoints ->
      listOf(
        rules,
        incomingSms,
        logs,
        pendingRetries,
        profilesAndEndpoints.first,
        profilesAndEndpoints.second,
      )
    }

  @Suppress("UNCHECKED_CAST")
  val uiState: StateFlow<MainUiState> =
    combine(
        contactsBundleFlow,
        repository.scheduledMessages,
        smsAndLogsFlow,
        prefsFlow,
      ) { contactsBundle, schedules, smsAndLogs, prefs ->
        val recipientById = contactsBundle.recipients.associateBy { it.id }
        val groupById = contactsBundle.groups.associateBy { it.id }
        val groupMembersMap =
          contactsBundle.memberships
            .groupBy { it.groupId }
            .mapValues { (_, refs) -> refs.mapNotNull { recipientById[it.recipientId] } }
        val recipientGroupsMap =
          contactsBundle.memberships
            .groupBy { it.recipientId }
            .mapValues { (_, refs) -> refs.mapNotNull { groupById[it.groupId] } }

        MainUiState(
          recipients = contactsBundle.recipients,
          contactGroups = contactsBundle.groups,
          groupMembersMap = groupMembersMap,
          recipientGroupsMap = recipientGroupsMap,
          schedules = schedules,
          smsRules = smsAndLogs[0] as List<SmsForwardRuleEntity>,
          incomingSmsList = smsAndLogs[1] as List<IncomingSmsEntity>,
          logs = smsAndLogs[2] as List<MessageLogEntity>,
          pendingWebhookRetries = smsAndLogs[3] as List<PendingWebhookRetryEntity>,
          extensionProfiles = smsAndLogs[4] as List<ExtensionProfileEntity>,
          webhookEndpoints = smsAndLogs[5] as List<WebhookEndpointEntity>,
          language = prefs.language,
          autoReturnAfterSend = prefs.autoReturn,
          defaultCountryCode = prefs.countryCode,
          readiness = prefs.readiness,
          scheduleFilter = prefs.filter,
          monitorSim1 = prefs.monitorSim1,
          monitorSim2 = prefs.monitorSim2,
          monitorWhatsApp = prefs.monitorWhatsApp,
          webhookAutoRetry = prefs.webhookAutoRetry,
          webhookRequestConfig = prefs.webhookRequestConfig,
          webhookTestState = prefs.webhookTestState,
          defaultExtensionWebhookUrl = prefs.defaultExtensionWebhookUrl,
          updateCheckUrl = prefs.updateCheckUrl,
          autoCheckUpdates = prefs.autoCheckUpdates,
          appUpdateState = prefs.appUpdateState,
          developerInfo = prefs.developerInfo,
          themeMode = prefs.themeMode,
          lastDemoTestReport = prefs.lastDemoTestReport,
          demoSessionEmail = prefs.demoSessionEmail,
        )
      }
      .stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = MainUiState(readiness = readinessFlow.value),
      )

  fun refreshSystemReadiness() {
    viewModelScope.launch {
      val updated = withContext(Dispatchers.IO) { readSystemReadiness() }
      readinessFlow.update { updated }
      if (updated.hasReadSmsPermission) {
        SmsForwarder.syncDeviceInboxSms(appContext, repository)
      }
      if (updated.isNetworkAvailable) {
        withContext(Dispatchers.IO) {
          WebhookRetryScheduler.processDueRetries(appContext, repository)
        }
        if (!didAutoCheckUpdates) {
          val autoEnabled = repository.isAutoCheckUpdatesEnabled()
          val effectiveUrl = repository.getEffectiveUpdateCheckUrl()
          if (autoEnabled && effectiveUrl.isNotBlank()) {
            didAutoCheckUpdates = true
            checkForAppUpdate(manual = false)
          }
        }
      }
    }
  }

  fun syncDeviceInboxSms() {
    viewModelScope.launch { SmsForwarder.syncDeviceInboxSms(appContext, repository) }
  }

  private fun readSystemReadiness(): SystemReadiness =
    try {
      val (sim1Carrier, sim2Carrier) = SimSlotResolver.getSimCarrierNames(appContext)
      SystemReadiness(
        isWhatsAppInstalled =
          WhatsAppLauncher.isPackageInstalled(appContext, WhatsAppType.WHATSAPP.packageName),
        isWhatsAppBusinessInstalled =
          WhatsAppLauncher.isPackageInstalled(
            appContext,
            WhatsAppType.WHATSAPP_BUSINESS.packageName,
          ),
        isImoInstalled =
          MessagingChannelLauncher.resolveChannelPackage(appContext, ForwardChannel.IMO) != null,
        isTelegramInstalled =
          MessagingChannelLauncher.resolveChannelPackage(appContext, ForwardChannel.TELEGRAM) != null,
        isMessengerInstalled =
          MessagingChannelLauncher.resolveChannelPackage(appContext, ForwardChannel.MESSENGER) != null,
        isViberInstalled =
          MessagingChannelLauncher.resolveChannelPackage(appContext, ForwardChannel.VIBER) != null,
        isEmailAvailable = MessagingChannelLauncher.isEmailAvailable(appContext),
        isNetworkAvailable = WebLinkSender.isNetworkAvailable(appContext),
        isAccessibilityEnabled = WhatsAppLauncher.isAccessibilityServiceEnabled(appContext),
        canScheduleExactAlarms = MessageAlarmScheduler.canScheduleExactAlarms(appContext),
        hasNotificationPermission = NotificationHelper.hasNotificationPermission(appContext),
        hasReceiveSmsPermission = SmsForwarder.hasReceiveSmsPermission(appContext),
        hasReadSmsPermission = SmsForwarder.hasReadSmsPermission(appContext),
        hasSendSmsPermission = SmsForwarder.hasSendSmsPermission(appContext),
        hasPhoneStatePermission = SimSlotResolver.hasPhoneStatePermission(appContext),
        hasNotificationListenerAccess = WhatsAppLauncher.isNotificationListenerEnabled(appContext),
        sim1CarrierName = sim1Carrier,
        sim2CarrierName = sim2Carrier,
      )
    } catch (_: Exception) {
      SystemReadiness()
    }

  fun setScheduleFilter(filter: ScheduleFilter) {
    filterFlow.value = filter
  }

  fun setLanguage(language: AppLanguage) {
    viewModelScope.launch { repository.setLanguage(language) }
  }

  fun setAutoReturnAfterSend(enabled: Boolean) {
    viewModelScope.launch { repository.setAutoReturnAfterSend(enabled) }
  }

  fun setMonitorSim1(enabled: Boolean) {
    viewModelScope.launch { repository.setMonitorSim1(enabled) }
  }

  fun setMonitorSim2(enabled: Boolean) {
    viewModelScope.launch { repository.setMonitorSim2(enabled) }
  }

  fun setMonitorWhatsApp(enabled: Boolean) {
    viewModelScope.launch { repository.setMonitorWhatsApp(enabled) }
  }

  fun setWebhookAutoRetry(enabled: Boolean) {
    viewModelScope.launch(Dispatchers.IO) {
      repository.setWebhookAutoRetry(enabled)
      if (enabled) {
        WebhookRetryScheduler.scheduleNextAlarm(appContext, repository)
      } else {
        WebhookRetryScheduler.cancelAlarm(appContext)
      }
    }
  }

  fun retryPendingWebhooksNow() {
    val strings = uiState.value.strings
    if (uiState.value.pendingWebhookRetries.isEmpty()) {
      Toast.makeText(appContext, strings.webhookRetryNonePendingToast, Toast.LENGTH_SHORT).show()
      return
    }
    Toast.makeText(appContext, strings.retryingMessageToast, Toast.LENGTH_SHORT).show()
    viewModelScope.launch(Dispatchers.IO) {
      WebhookRetryScheduler.processDueRetries(appContext, repository, forceAll = true)
    }
  }

  fun clearPendingWebhookRetries() {
    viewModelScope.launch(Dispatchers.IO) {
      repository.clearPendingWebhookRetries()
      WebhookRetryScheduler.cancelAlarm(appContext)
    }
  }

  fun saveWebhookRequestConfig(config: WebhookRequestConfig) {
    val strings = uiState.value.strings
    viewModelScope.launch(Dispatchers.IO) {
      repository.saveWebhookRequestConfig(config)
      withContext(Dispatchers.Main) {
        Toast.makeText(appContext, strings.webhookConfigSavedToast, Toast.LENGTH_SHORT).show()
      }
    }
  }

  fun setDefaultExtensionWebhookUrl(url: String) {
    val strings = uiState.value.strings
    viewModelScope.launch(Dispatchers.IO) {
      repository.setDefaultExtensionWebhookUrl(url)
      withContext(Dispatchers.Main) {
        Toast.makeText(appContext, strings.extServerUrlSavedToast, Toast.LENGTH_SHORT).show()
      }
    }
  }

  fun setAutoCheckUpdates(enabled: Boolean) {
    viewModelScope.launch { repository.setAutoCheckUpdates(enabled) }
  }

  fun saveUpdateCheckUrl(rawUrl: String) {
    val strings = uiState.value.strings
    val normalized = AppUpdateManager.normalizeUpdateCheckUrl(rawUrl)
    viewModelScope.launch(Dispatchers.IO) {
      repository.setUpdateCheckUrl(normalized)
      withContext(Dispatchers.Main) {
        Toast.makeText(appContext, strings.updateUrlSavedToast, Toast.LENGTH_SHORT).show()
      }
      if (normalized.isNotBlank()) {
        checkForAppUpdate(manual = true, overrideUrl = normalized)
      } else {
        appUpdateStateFlow.value = AppUpdateState.Idle
      }
    }
  }

  fun checkForAppUpdate(manual: Boolean = true, overrideUrl: String? = null) {
    val strings = uiState.value.strings
    viewModelScope.launch {
      val targetUrl =
        overrideUrl?.takeIf { it.isNotBlank() } ?: repository.getEffectiveUpdateCheckUrl()
      if (targetUrl.isBlank()) {
        appUpdateStateFlow.value = AppUpdateState.NotConfigured
        if (manual) {
          Toast.makeText(appContext, strings.updateNotConfiguredToast, Toast.LENGTH_SHORT).show()
        }
        return@launch
      }
      if (!WebLinkSender.isNetworkAvailable(appContext)) {
        val err = AppUpdateState.Error(strings.updateNoInternetError)
        appUpdateStateFlow.value = err
        if (manual) {
          Toast.makeText(appContext, strings.updateNoInternetError, Toast.LENGTH_SHORT).show()
        }
        return@launch
      }

      appUpdateStateFlow.value = AppUpdateState.Checking
      val result =
        withContext(Dispatchers.IO) {
          AppUpdateManager.checkForUpdate(
            rawUpdateCheckUrl = targetUrl,
            currentVersionCode = BuildConfig.VERSION_CODE,
            currentVersionName = BuildConfig.VERSION_NAME,
          )
        }
      appUpdateStateFlow.value = result
      if (manual) {
        val toastText =
          when (result) {
            is AppUpdateState.UpToDate -> strings.updateUpToDateToast
            is AppUpdateState.UpdateAvailable ->
              String.format(strings.updateFoundToastFormat, result.info.displayVersion)
            is AppUpdateState.NotConfigured -> strings.updateNotConfiguredToast
            is AppUpdateState.Error ->
              String.format(strings.updateCheckFailedToastFormat, result.message)
            else -> null
          }
        if (toastText != null) {
          Toast.makeText(appContext, toastText, Toast.LENGTH_SHORT).show()
        }
      }
    }
  }

  fun openAppUpdateLink(info: AppUpdateInfo) {
    val strings = uiState.value.strings
    val opened = AppUpdateManager.openUpdateUrl(appContext, info.updateUrl)
    if (!opened) {
      Toast.makeText(appContext, strings.updateOpenLinkFailedToast, Toast.LENGTH_SHORT).show()
    }
  }

  fun saveDeveloperInfo(info: DeveloperInfo) {
    val strings = uiState.value.strings
    viewModelScope.launch(Dispatchers.IO) {
      repository.saveDeveloperInfo(info)
      withContext(Dispatchers.Main) {
        Toast.makeText(appContext, strings.developerInfoSavedToast, Toast.LENGTH_SHORT).show()
      }
    }
  }

  fun toggleThemeMode() {
    val nextMode =
      if (uiState.value.themeMode == AppThemeMode.DARK) AppThemeMode.LIGHT else AppThemeMode.DARK
    viewModelScope.launch { repository.setThemeMode(nextMode) }
  }

  fun runAutomationDemoTest(
    sampleSender: String,
    sampleMessage: String,
    sampleSimSlot: Int,
  ) {
    val current = uiState.value
    val strings = current.strings
    viewModelScope.launch {
      val freshReadiness = withContext(Dispatchers.IO) { readSystemReadiness() }
      readinessFlow.update { freshReadiness }
      val report =
        AutomationDemoRunner.runDiagnostic(
          sampleSender = sampleSender,
          sampleMessage = sampleMessage,
          sampleSimSlot = sampleSimSlot,
          readiness = freshReadiness,
          smsRules = current.smsRules,
          extensionProfiles = current.extensionProfiles,
          defaultExtensionWebhookUrl = current.defaultExtensionWebhookUrl,
          webhookRequestConfig = current.webhookRequestConfig,
          isBengali = current.language == AppLanguage.BENGALI,
        )
      lastDemoTestReportFlow.value = report
      withContext(Dispatchers.IO) {
        repository.insertLog(
          MessageLogEntity(
            recipientName = "Demo Test (${report.sampleSender})",
            recipientPhone =
              if (report.extractedOtp.isNotBlank()) "OTP: ${report.extractedOtp}" else "Diagnostic",
            messageText = report.sampleMessage,
            status = LogStatus.TRIGGERED,
            detail =
              String.format(
                strings.demoTestResultSummaryFormat,
                report.passedCount,
                report.items.size,
              ),
          )
        )
      }
      Toast.makeText(
        appContext,
        String.format(strings.demoTestCompletedToastFormat, report.passedCount, report.items.size),
        Toast.LENGTH_SHORT,
      ).show()
    }
  }

  fun sendDemoTestNotification() {
    val strings = uiState.value.strings
    NotificationHelper.ensureChannel(appContext)
    NotificationHelper.postDemoNotification(
      context = appContext,
      notificationId = 9051,
      title = "${strings.appTitle} • ${strings.demoTestTitle}",
      body = strings.demoTestNotifSentToast,
    )
    Toast.makeText(appContext, strings.demoTestNotifSentToast, Toast.LENGTH_SHORT).show()
  }

  fun saveExtensionProfile(
    existingId: Long = 0L,
    profileName: String,
    pairingCode: String,
    webhookUrl: String,
    simSlotFilter: SimSlotFilter,
    senderFilter: String,
    keywordFilter: String,
    onlyOtpMessages: Boolean,
    existingForwardedCount: Int = 0,
    existingLastForwardedAt: Long? = null,
  ) {
    val cleanName = profileName.trim()
    val cleanCode = pairingCode.trim()
    if (cleanName.isBlank() || cleanCode.isBlank()) return
    val cleanUrl = if (webhookUrl.isNotBlank()) webhookUrl.trim() else ""
    viewModelScope.launch {
      repository.saveExtensionProfile(
        ExtensionProfileEntity(
          id = existingId,
          profileName = cleanName,
          pairingCode = cleanCode,
          webhookUrl = cleanUrl,
          simSlotFilter = simSlotFilter,
          senderFilter = senderFilter.trim(),
          keywordFilter = keywordFilter.trim(),
          onlyOtpMessages = onlyOtpMessages,
          isEnabled = true,
          forwardedCount = existingForwardedCount,
          lastForwardedAt = existingLastForwardedAt,
        )
      )
    }
  }

  fun toggleExtensionProfileEnabled(profile: ExtensionProfileEntity, enabled: Boolean) {
    viewModelScope.launch { repository.saveExtensionProfile(profile.copy(isEnabled = enabled)) }
  }

  fun deleteExtensionProfile(profile: ExtensionProfileEntity) {
    viewModelScope.launch { repository.deleteExtensionProfile(profile.id) }
  }

  fun testExtensionProfileOtp(profile: ExtensionProfileEntity) {
    val strings = uiState.value.strings
    val defaultUrl = uiState.value.defaultExtensionWebhookUrl
    val resolvedUrl = SmsForwarder.resolveProfileWebhookUrl(profile, defaultUrl)
    if (!WebUrlUtils.isValid(resolvedUrl)) {
      Toast.makeText(appContext, strings.extTestOtpMissingUrlToast, Toast.LENGTH_LONG).show()
      return
    }
    Toast.makeText(appContext, strings.smsTestTriggeredToast, Toast.LENGTH_SHORT).show()
    val testSimSlot =
      when (profile.simSlotFilter) {
        SimSlotFilter.SIM_1 -> 1
        SimSlotFilter.SIM_2 -> 2
        SimSlotFilter.WHATSAPP -> SimSlotResolver.SOURCE_WHATSAPP
        SimSlotFilter.ALL -> 1
      }
    val sampleBody = "Your verification OTP code is 482910"
    viewModelScope.launch(Dispatchers.IO) {
      val (sent, _) =
        SmsForwarder.forwardToExtensionProfiles(
          context = appContext,
          repository = repository,
          sender = "Test-OTP",
          body = sampleBody,
          matchingProfiles = listOf(profile.copy(isEnabled = true)),
          incomingSmsId = 0L,
          simSlotIndex = testSimSlot,
          updateIncomingSmsStatus = false,
        )
      withContext(Dispatchers.Main) {
        val toastMsg =
          if (sent > 0) {
            String.format(
              strings.extTestOtpSentToastFormat,
              profile.profileName,
              profile.pairingCode,
            )
          } else {
            String.format(strings.webhookSendFailedToastFormat, resolvedUrl)
          }
        Toast.makeText(appContext, toastMsg, Toast.LENGTH_SHORT).show()
      }
    }
  }

  fun setDefaultCountryCode(code: String) {
    val clean = code.filter { it.isDigit() }.take(4)
    if (clean.isNotEmpty()) {
      viewModelScope.launch { repository.setDefaultCountryCode(clean) }
    }
  }

  fun saveRecipient(
    id: Long = 0L,
    displayName: String,
    rawPhone: String,
    countryCode: String,
    preferredPlatform: ForwardChannel = ForwardChannel.WHATSAPP,
    appType: WhatsAppType =
      if (preferredPlatform == ForwardChannel.WHATSAPP_BUSINESS) WhatsAppType.WHATSAPP_BUSINESS
      else WhatsAppType.WHATSAPP,
    email: String = "",
    telegramHandle: String = "",
    messengerTarget: String = "",
    webhookUrl: String = "",
    note: String,
    groupIds: Set<Long>? = null,
  ) {
    val normalized = PhoneUtils.normalizeDigits(rawPhone, countryCode)
    val cleanEmail = email.trim()
    val cleanHandle = telegramHandle.trim()
    val cleanMessenger = messengerTarget.trim()
    val cleanWebhook = if (webhookUrl.isNotBlank()) WebUrlUtils.normalize(webhookUrl) else ""
    val hasAnyDestination =
      normalized.isNotBlank() ||
        cleanEmail.isNotBlank() ||
        cleanHandle.isNotBlank() ||
        cleanMessenger.isNotBlank() ||
        WebUrlUtils.isValid(cleanWebhook)
    if (displayName.isBlank() || !hasAnyDestination) return

    val resolvedAppType =
      if (preferredPlatform == ForwardChannel.WHATSAPP_BUSINESS) WhatsAppType.WHATSAPP_BUSINESS
      else appType

    viewModelScope.launch {
      val savedId =
        repository.saveRecipient(
          RecipientEntity(
            id = id,
            displayName = displayName.trim(),
            phoneDigits = normalized,
            preferredPlatform = preferredPlatform,
            appType = resolvedAppType,
            email = cleanEmail,
            telegramHandle = cleanHandle,
            messengerTarget = cleanMessenger,
            webhookUrl = cleanWebhook,
            note = note.trim(),
          )
        )
      if (groupIds != null) {
        repository.setGroupsForRecipient(savedId, groupIds)
      }
      repository.setDefaultCountryCode(countryCode)
    }
  }

  fun deleteRecipient(recipient: RecipientEntity) {
    viewModelScope.launch { repository.deleteRecipient(recipient) }
  }

  fun saveContactGroup(
    id: Long = 0L,
    name: String,
    description: String,
    memberIds: Set<Long>,
  ) {
    val cleanName = name.trim()
    if (cleanName.isBlank()) return
    viewModelScope.launch {
      repository.saveContactGroupWithMembers(
        group = ContactGroupEntity(id = id, name = cleanName, description = description.trim()),
        memberIds = memberIds,
      )
    }
  }

  fun deleteContactGroup(group: ContactGroupEntity) {
    viewModelScope.launch { repository.deleteContactGroup(group.id) }
  }

  fun sendMessageToGroup(
    group: ContactGroupEntity,
    channelOverride: ForwardChannel?,
    messageText: String,
    autoTapEnabled: Boolean = true,
  ) {
    val cleanMsg = messageText.trim()
    if (cleanMsg.isBlank()) return
    val members = uiState.value.groupMembersMap[group.id].orEmpty()
    if (members.isEmpty()) return
    val strings = uiState.value.strings
    Toast.makeText(
      appContext,
      String.format(strings.groupMessageSentToastFormat, group.name, members.size),
      Toast.LENGTH_SHORT,
    ).show()
    viewModelScope.launch {
      val (successCount, failedCount) =
        SmsForwarder.sendMessageToGroup(
          context = appContext,
          repository = repository,
          group = group,
          members = members,
          channelOverride = channelOverride,
          messageText = cleanMsg,
          autoTapEnabled = autoTapEnabled,
        )
      withContext(Dispatchers.Main) {
        val summaryToast =
          if (failedCount > 0) {
            String.format(
              strings.groupSendResultWithFailedToastFormat,
              group.name,
              successCount,
              failedCount,
            )
          } else {
            String.format(strings.groupSendResultToastFormat, group.name, successCount)
          }
        Toast.makeText(appContext, summaryToast, Toast.LENGTH_SHORT).show()
      }
    }
  }

  fun saveSchedule(
    existingId: Long = 0L,
    recipientId: Long?,
    recipientName: String,
    rawPhone: String,
    countryCode: String,
    appType: WhatsAppType,
    channel: ForwardChannel =
      if (appType == WhatsAppType.WHATSAPP_BUSINESS) ForwardChannel.WHATSAPP_BUSINESS
      else ForwardChannel.WHATSAPP,
    targetEmail: String = "",
    targetWebhookUrl: String = "",
    messageText: String,
    scheduledTimeMillis: Long,
    repeatMode: RepeatMode,
    autoTapEnabled: Boolean,
  ) {
    val cleanRawTarget = rawPhone.trim()
    val isTelegramUsername =
      channel == ForwardChannel.TELEGRAM && cleanRawTarget.startsWith("@") && cleanRawTarget.length >= 3
    val isMessengerUsername =
      channel == ForwardChannel.MESSENGER &&
        cleanRawTarget.isNotEmpty() &&
        cleanRawTarget.any { it.isLetter() }
    val normalizedPhone = normalizeScheduleTarget(cleanRawTarget, countryCode, channel)
    val cleanEmail = targetEmail.trim()
    val cleanWebhook =
      if (targetWebhookUrl.isNotBlank()) WebUrlUtils.normalize(targetWebhookUrl) else ""
    val existingSelectedRecipient =
      recipientId?.let { id -> uiState.value.recipients.firstOrNull { it.id == id } }
    val hasRecipientTelegramHandle =
      channel == ForwardChannel.TELEGRAM &&
        (isTelegramUsername || existingSelectedRecipient?.telegramHandle?.isNotBlank() == true)
    val hasMessengerTarget =
      channel == ForwardChannel.MESSENGER &&
        (normalizedPhone.isNotBlank() ||
          existingSelectedRecipient?.messengerTarget?.isNotBlank() == true ||
          existingSelectedRecipient?.phoneDigits?.isNotBlank() == true)
    val cleanName =
      recipientName.trim().ifBlank {
        when {
          channel == ForwardChannel.EMAIL && cleanEmail.isNotBlank() -> cleanEmail
          channel == ForwardChannel.WEBHOOK && cleanWebhook.isNotBlank() -> cleanWebhook
          isTelegramUsername -> cleanRawTarget
          isMessengerUsername -> cleanRawTarget
          else -> PhoneUtils.formatDisplay(normalizedPhone)
        }
      }
    val cleanMessage = messageText.trim()
    if (cleanMessage.isBlank()) return
    if (channel == ForwardChannel.EMAIL && cleanEmail.isBlank()) return
    if (channel == ForwardChannel.WEBHOOK && !WebUrlUtils.isValid(cleanWebhook)) return
    if (channel == ForwardChannel.MESSENGER && !hasMessengerTarget) return
    if (
      channel != ForwardChannel.EMAIL &&
        channel != ForwardChannel.WEBHOOK &&
        channel != ForwardChannel.MESSENGER &&
        normalizedPhone.isBlank() &&
        !hasRecipientTelegramHandle
    ) {
      return
    }

    viewModelScope.launch {
      var resolvedRecipientId = recipientId
      if (
        resolvedRecipientId == null &&
          (normalizedPhone.isNotBlank() ||
            cleanEmail.isNotBlank() ||
            WebUrlUtils.isValid(cleanWebhook) ||
            isTelegramUsername)
      ) {
        val existingMatch =
          uiState.value.recipients.firstOrNull {
            (!isMessengerUsername && normalizedPhone.isNotBlank() && it.phoneDigits == normalizedPhone) ||
              (isMessengerUsername && it.messengerTarget.equals(cleanRawTarget, ignoreCase = true)) ||
              (cleanEmail.isNotBlank() && it.email.equals(cleanEmail, ignoreCase = true)) ||
              (cleanWebhook.isNotBlank() && it.webhookUrl.equals(cleanWebhook, ignoreCase = true)) ||
              (isTelegramUsername && it.telegramHandle.equals(cleanRawTarget, ignoreCase = true))
          }
        resolvedRecipientId =
          existingMatch?.id
            ?: repository.saveRecipient(
              RecipientEntity(
                displayName = cleanName,
                phoneDigits = if (isMessengerUsername) "" else normalizedPhone,
                preferredPlatform = channel,
                appType = appType,
                email = cleanEmail,
                telegramHandle = if (isTelegramUsername) cleanRawTarget else "",
                messengerTarget = if (isMessengerUsername) cleanRawTarget else "",
                webhookUrl = cleanWebhook,
              )
            )
      }

      val resolvedAppType =
        when (channel) {
          ForwardChannel.WHATSAPP_BUSINESS -> WhatsAppType.WHATSAPP_BUSINESS
          else -> appType
        }

      val entity =
        ScheduledMessageEntity(
          id = existingId,
          recipientId = resolvedRecipientId,
          recipientName = cleanName,
          recipientPhone = normalizedPhone,
          appType = resolvedAppType,
          channel = channel,
          targetEmail = cleanEmail,
          targetWebhookUrl = cleanWebhook,
          messageText = cleanMessage,
          scheduledTimeMillis = scheduledTimeMillis,
          repeatMode = repeatMode,
          autoTapEnabled = autoTapEnabled,
          isEnabled = true,
          status = ScheduleStatus.PENDING,
        )
      val savedId = repository.saveScheduledMessage(entity)
      MessageAlarmScheduler.schedule(appContext, entity.copy(id = savedId))
    }
  }

  fun toggleScheduleEnabled(schedule: ScheduledMessageEntity, enabled: Boolean) {
    viewModelScope.launch {
      val nextTime =
        if (enabled && schedule.scheduledTimeMillis <= System.currentTimeMillis()) {
          if (schedule.repeatMode == RepeatMode.ONCE) {
            System.currentTimeMillis() + 60_000L
          } else {
            MessageAlarmScheduler.computeNextOccurrence(
              schedule.scheduledTimeMillis,
              schedule.repeatMode,
            )
          }
        } else {
          schedule.scheduledTimeMillis
        }

      val updated =
        schedule.copy(
          isEnabled = enabled,
          scheduledTimeMillis = nextTime,
          status = if (enabled) ScheduleStatus.PENDING else ScheduleStatus.PAUSED,
        )
      repository.updateScheduledMessage(updated)
      if (enabled) {
        MessageAlarmScheduler.schedule(appContext, updated)
      } else {
        MessageAlarmScheduler.cancel(appContext, updated.id)
      }
    }
  }

  fun deleteSchedule(schedule: ScheduledMessageEntity) {
    viewModelScope.launch {
      MessageAlarmScheduler.cancel(appContext, schedule.id)
      repository.deleteScheduledMessage(schedule.id)
    }
  }

  fun saveSmsForwardRule(
    existingId: Long = 0L,
    ruleName: String,
    recipientId: Long?,
    groupId: Long? = null,
    groupName: String = "",
    targetName: String,
    rawPhone: String,
    countryCode: String,
    appType: WhatsAppType,
    forwardToWhatsApp: Boolean,
    forwardViaSms: Boolean,
    forwardViaImo: Boolean,
    forwardViaTelegram: Boolean,
    forwardViaMessenger: Boolean,
    forwardViaViber: Boolean,
    forwardViaEmail: Boolean,
    forwardViaWebhook: Boolean = false,
    whatsAppPhone: String,
    smsPhone: String,
    imoPhone: String,
    telegramPhone: String,
    messengerTarget: String,
    viberPhone: String,
    targetEmail: String,
    telegramHandle: String,
    targetWebhookUrl: String = "",
    senderFilter: String,
    keywordFilter: String,
    simSlotFilter: SimSlotFilter = SimSlotFilter.ALL,
    includeSenderHeader: Boolean,
    autoTapEnabled: Boolean,
    existingForwardedCount: Int = 0,
    existingLastForwardedAt: Long? = null,
  ) {
    val normWa = PhoneUtils.normalizeDigits(whatsAppPhone, countryCode)
    val normSms = PhoneUtils.normalizeDigits(smsPhone, countryCode)
    val normImo = PhoneUtils.normalizeDigits(imoPhone, countryCode)
    val normTg = PhoneUtils.normalizeDigits(telegramPhone, countryCode)
    val normViber = PhoneUtils.normalizeDigits(viberPhone, countryCode)
    val cleanMessenger = messengerTarget.trim()
    val normMessengerDigits =
      if (cleanMessenger.any { it.isDigit() } && !cleanMessenger.any { it.isLetter() }) {
        PhoneUtils.normalizeDigits(cleanMessenger, countryCode)
      } else {
        cleanMessenger
      }
    val fallbackPrimary = PhoneUtils.normalizeDigits(rawPhone, countryCode)
    val normalizedPhone =
      listOf(fallbackPrimary, normWa, normSms, normImo, normTg, normViber)
        .firstOrNull { it.isNotBlank() }
        .orEmpty()
    val cleanEmail = targetEmail.trim()
    val cleanHandle = telegramHandle.trim()
    val cleanWebhook =
      if (targetWebhookUrl.isNotBlank()) WebUrlUtils.normalize(targetWebhookUrl) else ""
    val cleanGroupName = groupName.trim()
    val cleanTargetName =
      if (groupId != null) {
        cleanGroupName.ifBlank { targetName.trim() }
      } else {
        targetName.trim().ifBlank {
          cleanEmail.ifBlank {
            cleanWebhook.ifBlank {
              cleanHandle.ifBlank {
                normMessengerDigits.ifBlank { PhoneUtils.formatDisplay(normalizedPhone) }
              }
            }
          }
        }
      }
    val cleanRuleName = ruleName.trim().ifBlank { cleanTargetName }
    val hasAnyChannel =
      forwardToWhatsApp ||
        forwardViaSms ||
        forwardViaImo ||
        forwardViaTelegram ||
        forwardViaMessenger ||
        forwardViaViber ||
        forwardViaEmail ||
        forwardViaWebhook
    if (!hasAnyChannel) return

    viewModelScope.launch {
      var resolvedRecipientId = if (groupId != null) null else recipientId
      if (
        groupId == null &&
          resolvedRecipientId == null &&
          (normalizedPhone.isNotBlank() ||
            cleanEmail.isNotBlank() ||
            WebUrlUtils.isValid(cleanWebhook))
      ) {
        val existingMatch =
          uiState.value.recipients.firstOrNull {
            (normalizedPhone.isNotBlank() && it.phoneDigits == normalizedPhone) ||
              (cleanEmail.isNotBlank() && it.email.equals(cleanEmail, ignoreCase = true)) ||
              (cleanWebhook.isNotBlank() && it.webhookUrl.equals(cleanWebhook, ignoreCase = true))
          }
        val defaultPlatform =
          when {
            forwardToWhatsApp && appType == WhatsAppType.WHATSAPP_BUSINESS ->
              ForwardChannel.WHATSAPP_BUSINESS
            forwardToWhatsApp -> ForwardChannel.WHATSAPP
            forwardViaViber -> ForwardChannel.VIBER
            forwardViaImo -> ForwardChannel.IMO
            forwardViaTelegram -> ForwardChannel.TELEGRAM
            forwardViaMessenger -> ForwardChannel.MESSENGER
            forwardViaSms -> ForwardChannel.SMS
            forwardViaEmail -> ForwardChannel.EMAIL
            forwardViaWebhook -> ForwardChannel.WEBHOOK
            else -> ForwardChannel.WHATSAPP
          }
        resolvedRecipientId =
          existingMatch?.id
            ?: repository.saveRecipient(
              RecipientEntity(
                displayName = cleanTargetName,
                phoneDigits = normalizedPhone,
                preferredPlatform = defaultPlatform,
                appType = appType,
                email = cleanEmail,
                telegramHandle = cleanHandle,
                messengerTarget = normMessengerDigits,
                webhookUrl = cleanWebhook,
              )
            )
      }

      repository.saveSmsForwardRule(
        SmsForwardRuleEntity(
          id = existingId,
          ruleName = cleanRuleName,
          recipientId = resolvedRecipientId,
          groupId = groupId,
          groupName = cleanGroupName,
          targetName = cleanTargetName,
          targetPhone = if (groupId != null) "" else normalizedPhone,
          appType = appType,
          forwardToWhatsApp = forwardToWhatsApp,
          forwardViaSms = forwardViaSms,
          forwardViaImo = forwardViaImo,
          forwardViaTelegram = forwardViaTelegram,
          forwardViaMessenger = forwardViaMessenger,
          forwardViaViber = forwardViaViber,
          forwardViaEmail = forwardViaEmail,
          forwardViaWebhook = forwardViaWebhook,
          whatsAppPhone = if (groupId != null) "" else normWa,
          smsPhone = if (groupId != null) "" else normSms,
          imoPhone = if (groupId != null) "" else normImo,
          telegramPhone = if (groupId != null) "" else normTg,
          messengerTarget = if (groupId != null) "" else normMessengerDigits,
          viberPhone = if (groupId != null) "" else normViber,
          targetEmail = if (groupId != null) "" else cleanEmail,
          telegramHandle = if (groupId != null) "" else cleanHandle,
          targetWebhookUrl = if (groupId != null) "" else cleanWebhook,
          senderFilter = senderFilter.trim(),
          keywordFilter = keywordFilter.trim(),
          simSlotFilter = simSlotFilter,
          includeSenderHeader = includeSenderHeader,
          autoTapEnabled = autoTapEnabled,
          isEnabled = true,
          forwardedCount = existingForwardedCount,
          lastForwardedAt = existingLastForwardedAt,
        )
      )
      repository.setDefaultCountryCode(countryCode)
    }
  }

  fun toggleSmsRuleEnabled(rule: SmsForwardRuleEntity, enabled: Boolean) {
    viewModelScope.launch { repository.saveSmsForwardRule(rule.copy(isEnabled = enabled)) }
  }

  fun deleteSmsRule(rule: SmsForwardRuleEntity) {
    viewModelScope.launch { repository.deleteSmsForwardRule(rule.id) }
  }

  fun testSmsForwardRule(rule: SmsForwardRuleEntity) {
    val strings = uiState.value.strings
    Toast.makeText(appContext, strings.smsTestTriggeredToast, Toast.LENGTH_SHORT).show()
    val testSimSlot =
      when (rule.simSlotFilter) {
        SimSlotFilter.SIM_1 -> 1
        SimSlotFilter.SIM_2 -> 2
        SimSlotFilter.WHATSAPP -> SimSlotResolver.SOURCE_WHATSAPP
        SimSlotFilter.ALL -> 1
      }
    val sampleBody =
      if (rule.simSlotFilter == SimSlotFilter.WHATSAPP) {
        "Test WhatsApp notification forwarding from SMS- Sender."
      } else {
        "Test SMS forwarding from SMS- Sender."
      }
    viewModelScope.launch {
      SmsForwarder.forwardIncomingSms(
        context = appContext,
        repository = repository,
        sender = "Test Sender (+8801700000000)",
        body = sampleBody,
        matchingRules = listOf(rule.copy(isEnabled = true)),
        simSlotIndex = testSimSlot,
      )
    }
  }

  fun forwardIncomingSmsManually(sms: IncomingSmsEntity) {
    val strings = uiState.value.strings
    val enabledRules = uiState.value.smsRules.filter { it.isEnabled }
    val isWhatsApp = SimSlotResolver.isWhatsAppSource(sms.simSlotIndex)
    val matching =
      enabledRules
        .filter { SmsForwarder.matchesRule(it, sms.sender, sms.body, sms.simSlotIndex) }
        .ifEmpty {
          enabledRules
            .filter {
              when {
                isWhatsApp -> it.simSlotFilter == SimSlotFilter.WHATSAPP
                else ->
                  it.simSlotFilter == SimSlotFilter.ALL ||
                    (it.simSlotFilter == SimSlotFilter.SIM_1 && sms.simSlotIndex == 1) ||
                    (it.simSlotFilter == SimSlotFilter.SIM_2 && sms.simSlotIndex == 2)
              }
            }
            .take(1)
        }
        .ifEmpty { enabledRules.take(1) }
    if (matching.isEmpty()) {
      Toast.makeText(appContext, strings.noActiveRuleToast, Toast.LENGTH_SHORT).show()
      return
    }
    Toast.makeText(appContext, strings.messageTriggeredToast, Toast.LENGTH_SHORT).show()
    viewModelScope.launch {
      SmsForwarder.forwardIncomingSms(
        context = appContext,
        repository = repository,
        sender = sms.sender,
        body = sms.body,
        matchingRules = matching,
        incomingSmsId = sms.id,
        simSlotIndex = sms.simSlotIndex,
      )
    }
  }

  fun sendNow(schedule: ScheduledMessageEntity) {
    executeSendSchedule(schedule = schedule)
  }

  fun sendQuickTestMessage(
    recipient: RecipientEntity,
    channel: ForwardChannel,
    messageText: String,
    autoTapEnabled: Boolean = true,
  ) {
    val cleanMsg = messageText.trim()
    if (cleanMsg.isBlank()) return
    val schedule = buildQuickTestSchedule(recipient, channel, cleanMsg, autoTapEnabled)
    executeSendSchedule(
      schedule = schedule,
      telegramHandleOverride = recipient.telegramHandle.trim(),
      isRetry = false,
    )
  }

  fun retryFailedLog(log: MessageLogEntity) {
    if (log.messageText.isBlank()) return
    val strings = uiState.value.strings
    Toast.makeText(appContext, strings.retryingMessageToast, Toast.LENGTH_SHORT).show()

    viewModelScope.launch {
      val scheduleId = log.scheduledMessageId
      if (scheduleId != null && scheduleId > 0L) {
        val existingSchedule = repository.getScheduledMessageById(scheduleId)
        if (existingSchedule != null) {
          executeSendSchedule(schedule = existingSchedule, isRetry = true)
          return@launch
        }
      }

      val recipients = uiState.value.recipients
      val channel = inferRetryChannel(log, recipients)
      val cleanName =
        stripChannelLabelSuffix(log.recipientName).ifBlank {
          log.recipientPhone.ifBlank { strings.recipientNameLabel }
        }
      val rawTarget = log.recipientPhone.trim()
      val rawDigits = rawTarget.filter { it.isDigit() }
      val matchedRecipient =
        recipients.firstOrNull { recipient ->
          (rawDigits.isNotEmpty() && recipient.phoneDigits == rawDigits) ||
            (rawTarget.contains("@") && recipient.email.equals(rawTarget, ignoreCase = true)) ||
            (rawTarget.startsWith("http", ignoreCase = true) &&
              recipient.webhookUrl.equals(WebUrlUtils.normalize(rawTarget), ignoreCase = true)) ||
            recipient.displayName.equals(cleanName, ignoreCase = true)
        }

      val resolvedEmail =
        if (channel == ForwardChannel.EMAIL) {
          rawTarget.ifBlank { matchedRecipient?.email.orEmpty() }
        } else {
          ""
        }
      val resolvedWebhook =
        if (channel == ForwardChannel.WEBHOOK) {
          WebUrlUtils.normalize(rawTarget.ifBlank { matchedRecipient?.webhookUrl.orEmpty() })
        } else {
          ""
        }
      val resolvedHandle =
        when {
          channel == ForwardChannel.TELEGRAM && rawTarget.startsWith("@") -> rawTarget
          else -> matchedRecipient?.telegramHandle.orEmpty()
        }
      val resolvedPhone =
        when {
          channel == ForwardChannel.EMAIL || channel == ForwardChannel.WEBHOOK -> ""
          channel == ForwardChannel.MESSENGER && rawTarget.any { it.isLetter() } -> rawTarget
          rawDigits.isNotEmpty() ->
            PhoneUtils.normalizeDigits(rawTarget, uiState.value.defaultCountryCode)
          channel == ForwardChannel.MESSENGER ->
            matchedRecipient?.messengerTarget?.ifBlank { matchedRecipient.phoneDigits }.orEmpty()
          else -> matchedRecipient?.phoneDigits.orEmpty()
        }

      val syntheticSchedule =
        ScheduledMessageEntity(
          id = scheduleId ?: 0L,
          recipientId = matchedRecipient?.id,
          recipientName = cleanName,
          recipientPhone = resolvedPhone,
          appType =
            if (channel == ForwardChannel.WHATSAPP_BUSINESS) WhatsAppType.WHATSAPP_BUSINESS
            else WhatsAppType.WHATSAPP,
          channel = channel,
          targetEmail = resolvedEmail,
          targetWebhookUrl = resolvedWebhook,
          messageText = log.messageText,
          scheduledTimeMillis = System.currentTimeMillis(),
          autoTapEnabled = true,
        )
      executeSendSchedule(
        schedule = syntheticSchedule,
        telegramHandleOverride = resolvedHandle,
        isRetry = true,
      )
    }
  }

  private fun executeSendSchedule(
    schedule: ScheduledMessageEntity,
    telegramHandleOverride: String = "",
    isRetry: Boolean = false,
  ) {
    val strings = uiState.value.strings
    val channel = schedule.channel
    val channelLabel = strings.forwardChannelLabel(channel)
    val logScheduleId = schedule.id.takeIf { it > 0L }

    if (channel == ForwardChannel.WEBHOOK) {
      val cleanUrl = WebUrlUtils.normalize(schedule.targetWebhookUrl)
      if (!WebUrlUtils.isValid(cleanUrl)) {
        Toast.makeText(appContext, strings.validationMissingWebhook, Toast.LENGTH_SHORT).show()
        viewModelScope.launch {
          repository.insertLog(
            MessageLogEntity(
              scheduledMessageId = logScheduleId,
              recipientName = "${schedule.recipientName} (Web Link)",
              recipientPhone = cleanUrl,
              messageText = schedule.messageText,
              status = LogStatus.FAILED,
              detail = "Invalid Web Link URL",
            )
          )
        }
        return
      }
      if (!isRetry) {
        Toast.makeText(appContext, strings.messageTriggeredToast, Toast.LENGTH_SHORT).show()
      }
      viewModelScope.launch(Dispatchers.IO) {
        val now = System.currentTimeMillis()
        val eventName = if (isRetry) "retry_message" else "manual_or_test_message"
        val webhookConfig = repository.getWebhookRequestConfig()
        val result =
          WebLinkSender.send(
            url = cleanUrl,
            event = eventName,
            sender = "SMS- Sender",
            message = schedule.messageText,
            recipientName = schedule.recipientName,
            source = "app",
            timestampMillis = now,
            config = webhookConfig,
          )
        val queued =
          if (!result.success) {
            WebhookRetryScheduler.enqueueIfEnabled(
              context = appContext,
              repository = repository,
              targetName = schedule.recipientName,
              webhookUrl = cleanUrl,
              event = eventName,
              sender = "SMS- Sender",
              message = schedule.messageText,
              source = "app",
              originalTimestampMillis = now,
              errorDetail = result.detail,
              scheduledMessageId = logScheduleId,
            )
          } else {
            false
          }
        val logDetail =
          if (queued) "${result.detail} (Auto-retry scheduled)"
          else result.detail
        repository.insertLog(
          MessageLogEntity(
            scheduledMessageId = logScheduleId,
            recipientName = "${schedule.recipientName} (Web Link)",
            recipientPhone = cleanUrl,
            messageText = schedule.messageText,
            status = if (result.success) LogStatus.WEBHOOK_SENT else LogStatus.FAILED,
            detail = logDetail,
            timestamp = now,
          )
        )
        withContext(Dispatchers.Main) {
          val toastText =
            if (result.success) strings.webhookSendSuccessToast
            else String.format(strings.webhookSendFailedToastFormat, logDetail)
          Toast.makeText(appContext, toastText, Toast.LENGTH_SHORT).show()
        }
      }
      return
    }

    if (channel == ForwardChannel.SMS) {
      if (!SmsForwarder.hasSendSmsPermission(appContext)) {
        Toast.makeText(appContext, strings.smsPermissionMissing, Toast.LENGTH_SHORT).show()
        viewModelScope.launch {
          repository.insertLog(
            MessageLogEntity(
              scheduledMessageId = logScheduleId,
              recipientName = schedule.recipientName,
              recipientPhone = schedule.recipientPhone,
              messageText = schedule.messageText,
              status = LogStatus.FAILED,
              detail = "SEND_SMS permission not granted",
            )
          )
        }
        return
      }
      viewModelScope.launch {
        try {
          val smsManager: SmsManager? =
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
              appContext.getSystemService(SmsManager::class.java)
            } else {
              @Suppress("DEPRECATION")
              SmsManager.getDefault()
            }
          if (smsManager == null) {
            repository.insertLog(
              MessageLogEntity(
                scheduledMessageId = logScheduleId,
                recipientName = schedule.recipientName,
                recipientPhone = schedule.recipientPhone,
                messageText = schedule.messageText,
                status = LogStatus.FAILED,
                detail = "SMS service unavailable on this device",
              )
            )
            return@launch
          }
          val destination = "+${schedule.recipientPhone.filter { it.isDigit() }}"
          val parts = smsManager.divideMessage(schedule.messageText)
          smsManager.sendMultipartTextMessage(destination, null, parts, null, null)
          Toast.makeText(appContext, strings.messageTriggeredToast, Toast.LENGTH_SHORT).show()
          repository.insertLog(
            MessageLogEntity(
              scheduledMessageId = logScheduleId,
              recipientName = schedule.recipientName,
              recipientPhone = schedule.recipientPhone,
              messageText = schedule.messageText,
              status = LogStatus.SMS_SENT,
              detail =
                if (isRetry) "Retry SMS sent to $destination"
                else "Manual SMS sent to $destination",
            )
          )
        } catch (e: Exception) {
          repository.insertLog(
            MessageLogEntity(
              scheduledMessageId = logScheduleId,
              recipientName = schedule.recipientName,
              recipientPhone = schedule.recipientPhone,
              messageText = schedule.messageText,
              status = LogStatus.FAILED,
              detail = e.message ?: "SMS send failed",
            )
          )
        }
      }
      return
    }

    if (!MessagingChannelLauncher.isChannelAvailable(appContext, channel)) {
      val notFoundMsg = String.format(strings.channelNotFoundFormat, channelLabel)
      Toast.makeText(appContext, notFoundMsg, Toast.LENGTH_SHORT).show()
      viewModelScope.launch {
        repository.insertLog(
          MessageLogEntity(
            scheduledMessageId = logScheduleId,
            recipientName = schedule.recipientName,
            recipientPhone =
              if (channel == ForwardChannel.EMAIL) schedule.targetEmail
              else schedule.recipientPhone,
            messageText = schedule.messageText,
            status = LogStatus.FAILED,
            detail = notFoundMsg,
          )
        )
      }
      return
    }

    val handle =
      telegramHandleOverride.ifBlank {
        uiState.value.recipients.firstOrNull { it.id == schedule.recipientId }?.telegramHandle.orEmpty()
      }
    val intent =
      MessagingChannelLauncher.buildChannelIntent(
        context = appContext,
        channel = channel,
        phoneDigits = schedule.recipientPhone,
        messageText = schedule.messageText,
        email = schedule.targetEmail,
        telegramHandle = handle,
        emailSubject = "Message for ${schedule.recipientName}",
      )
    if (intent == null) {
      Toast.makeText(appContext, strings.validationMissingNameOrPhone, Toast.LENGTH_SHORT).show()
      viewModelScope.launch {
        repository.insertLog(
          MessageLogEntity(
            scheduledMessageId = logScheduleId,
            recipientName = schedule.recipientName,
            recipientPhone =
              if (channel == ForwardChannel.EMAIL) schedule.targetEmail
              else schedule.recipientPhone,
            messageText = schedule.messageText,
            status = LogStatus.FAILED,
            detail = "Missing destination details for $channelLabel",
          )
        )
      }
      return
    }

    val resolvedPkg = MessagingChannelLauncher.resolveChannelPackage(appContext, channel)
    val accessibilityReady =
      schedule.autoTapEnabled &&
        MessagingChannelLauncher.supportsAccessibilityAutoTap(channel) &&
        WhatsAppLauncher.isAccessibilityServiceEnabled(appContext) &&
        resolvedPkg != null

    if (accessibilityReady && resolvedPkg != null) {
      AutoSendStateManager.armAutoSendForPackage(
        context = appContext,
        scheduleId = schedule.id,
        recipientName = schedule.recipientName,
        recipientPhone = schedule.recipientPhone,
        messageText = schedule.messageText,
        targetPackage = resolvedPkg,
        channel = channel,
        autoReturnAfterSend = uiState.value.autoReturnAfterSend,
      )
    }

    val launched = WhatsAppLauncher.launchChat(appContext, intent)
    if (!isRetry) {
      Toast.makeText(appContext, strings.messageTriggeredToast, Toast.LENGTH_SHORT).show()
    }

    if (!accessibilityReady) {
      val actionPrefix = if (isRetry) "Retry" else "Manual Send"
      viewModelScope.launch {
        repository.insertLog(
          MessageLogEntity(
            scheduledMessageId = logScheduleId,
            recipientName = schedule.recipientName,
            recipientPhone =
              if (channel == ForwardChannel.EMAIL) schedule.targetEmail
              else schedule.recipientPhone,
            messageText = schedule.messageText,
            status =
              if (!launched) LogStatus.FAILED
              else if (
                channel == ForwardChannel.WHATSAPP ||
                  channel == ForwardChannel.WHATSAPP_BUSINESS
              ) {
                LogStatus.OPENED_CHAT
              } else {
                LogStatus.CHANNEL_SENT
              },
            detail =
              if (launched) "$actionPrefix via $channelLabel"
              else "Could not open $channelLabel",
          )
        )
      }
    }
  }

  fun loginWithDemoEmail(email: String): Boolean {
    val normalized = email.trim().lowercase()
    if (!isValidDemoEmail(normalized)) return false
    viewModelScope.launch { repository.setDemoSessionEmail(normalized) }
    return true
  }

  fun signOutDemoSession() {
    viewModelScope.launch { repository.setDemoSessionEmail("") }
  }

  fun clearIncomingSms() {
    viewModelScope.launch { repository.clearIncomingSms() }
  }

  fun clearLogs() {
    viewModelScope.launch { repository.clearLogs() }
  }

  fun saveWebhookEndpoint(
    existingId: Long,
    name: String,
    url: String,
    simSlotFilter: SimSlotFilter,
    senderFilter: String,
    keywordFilter: String,
    customHeadersRaw: String,
    customJsonTemplate: String,
    useGlobalHeaders: Boolean,
    isEnabled: Boolean = true,
    existingForwardedCount: Int = 0,
    existingLastStatusCode: Int = 0,
    existingLastStatusDetail: String = "",
    existingLastForwardedAt: Long? = null,
  ) {
    val strings = uiState.value.strings
    val normalizedUrl = WebUrlUtils.normalize(url)
    if (!WebUrlUtils.isValid(normalizedUrl)) {
      Toast.makeText(appContext, strings.webhookInvalidUrlError, Toast.LENGTH_SHORT).show()
      return
    }
    val cleanName = name.trim().ifBlank { normalizedUrl.removePrefix("https://").removePrefix("http://").take(36) }
    viewModelScope.launch(Dispatchers.IO) {
      repository.saveWebhookEndpoint(
        WebhookEndpointEntity(
          id = existingId,
          name = cleanName,
          url = normalizedUrl,
          isEnabled = isEnabled,
          simSlotFilter = simSlotFilter,
          senderFilter = senderFilter.trim(),
          keywordFilter = keywordFilter.trim(),
          customHeadersRaw = customHeadersRaw.trim(),
          customJsonTemplate = customJsonTemplate.trim(),
          useGlobalHeaders = useGlobalHeaders,
          forwardedCount = existingForwardedCount,
          lastStatusCode = existingLastStatusCode,
          lastStatusDetail = existingLastStatusDetail,
          lastForwardedAt = existingLastForwardedAt,
        )
      )
      withContext(Dispatchers.Main) {
        Toast.makeText(appContext, strings.webhookEndpointSavedToast, Toast.LENGTH_SHORT).show()
      }
    }
  }

  fun toggleWebhookEndpointEnabled(endpoint: WebhookEndpointEntity, enabled: Boolean) {
    viewModelScope.launch(Dispatchers.IO) {
      repository.saveWebhookEndpoint(endpoint.copy(isEnabled = enabled))
    }
  }

  fun deleteWebhookEndpoint(endpoint: WebhookEndpointEntity) {
    val strings = uiState.value.strings
    viewModelScope.launch(Dispatchers.IO) {
      repository.deleteWebhookEndpoint(endpoint.id)
      withContext(Dispatchers.Main) {
        Toast.makeText(appContext, strings.webhookEndpointDeletedToast, Toast.LENGTH_SHORT).show()
      }
    }
  }

  fun testWebhookEndpoint(endpoint: WebhookEndpointEntity) {
    val strings = uiState.value.strings
    val normalizedUrl = WebUrlUtils.normalize(endpoint.url)
    if (!WebUrlUtils.isValid(normalizedUrl)) {
      Toast.makeText(appContext, strings.webhookInvalidUrlError, Toast.LENGTH_SHORT).show()
      return
    }
    webhookTestStateFlow.value = WebhookTestState.Sending(endpoint.id)
    viewModelScope.launch(Dispatchers.IO) {
      val globalConfig = repository.getWebhookRequestConfig()
      val effectiveConfig =
        WebLinkSender.mergeRequestConfig(
          globalConfig = globalConfig,
          extraHeadersRaw = endpoint.customHeadersRaw,
          customJsonTemplate = endpoint.customJsonTemplate,
          useGlobalHeaders = endpoint.useGlobalHeaders,
        )
      val sampleBody = "Test SMS from SMS- Sender. Your verification OTP is 482910."
      val result =
        WebLinkSender.send(
          url = normalizedUrl,
          event = "webhook_test",
          sender = "SMS-TEST",
          message = sampleBody,
          rawBody = sampleBody,
          simSlot = 1,
          source = "sms_test",
          recipientName = endpoint.name,
          ruleName = endpoint.name,
          config = effectiveConfig,
        )
      val now = System.currentTimeMillis()
      if (endpoint.id > 0L) {
        repository.recordWebhookEndpointDelivery(
          id = endpoint.id,
          statusCode = result.statusCode,
          statusDetail = result.detail,
          incrementCount = false,
          timestamp = now,
        )
      }
      repository.insertLog(
        MessageLogEntity(
          recipientName = "${endpoint.name} (Webhook Test)",
          recipientPhone = normalizedUrl,
          messageText = sampleBody,
          status = if (result.success) LogStatus.WEBHOOK_SENT else LogStatus.FAILED,
          detail = "${result.detail} (${result.latencyMs} ms)",
          timestamp = now,
        )
      )
      webhookTestStateFlow.value =
        WebhookTestState.Result(
          endpointId = endpoint.id.takeIf { it > 0L },
          endpointName = endpoint.name,
          url = normalizedUrl,
          success = result.success,
          statusCode = result.statusCode,
          latencyMs = result.latencyMs,
          detail = result.detail,
          testedAtMillis = now,
        )
      withContext(Dispatchers.Main) {
        val toastText =
          if (result.success) {
            String.format(strings.webhookTestSuccessFormat, result.statusCode, result.latencyMs)
          } else {
            String.format(strings.webhookTestFailedFormat, result.detail, result.latencyMs)
          }
        Toast.makeText(appContext, toastText, Toast.LENGTH_SHORT).show()
      }
    }
  }

  fun clearWebhookTestState() {
    webhookTestStateFlow.value = WebhookTestState.Idle
  }
}
