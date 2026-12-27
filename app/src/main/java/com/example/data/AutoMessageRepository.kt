package com.example.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map

private val Context.dataStore: DataStore<Preferences> by
  preferencesDataStore(name = "barta_auto_prefs")

class AutoMessageRepository(context: Context, private val database: AppDatabase) {
  private val appContext = context.applicationContext ?: context
  private val recipientDao = database.recipientDao()
  private val contactGroupDao = database.contactGroupDao()
  private val scheduleDao = database.scheduledMessageDao()
  private val logDao = database.messageLogDao()
  private val smsForwardRuleDao = database.smsForwardRuleDao()
  private val incomingSmsDao = database.incomingSmsDao()
  private val pendingWebhookRetryDao = database.pendingWebhookRetryDao()
  private val extensionProfileDao = database.extensionProfileDao()
  private val webhookEndpointDao = database.webhookEndpointDao()

  private object PrefKeys {
    val LANGUAGE = stringPreferencesKey("app_language")
    val AUTO_RETURN = booleanPreferencesKey("auto_return_after_send")
    val COUNTRY_CODE = stringPreferencesKey("default_country_code")
    val MONITOR_SIM_1 = booleanPreferencesKey("monitor_sim_1")
    val MONITOR_SIM_2 = booleanPreferencesKey("monitor_sim_2")
    val MONITOR_WHATSAPP = booleanPreferencesKey("monitor_whatsapp")
    val WEBHOOK_AUTO_RETRY = booleanPreferencesKey("webhook_auto_retry")
    val WEBHOOK_AUTH_HEADER_NAME = stringPreferencesKey("webhook_auth_header_name")
    val WEBHOOK_SECRET_TOKEN = stringPreferencesKey("webhook_secret_token")
    val WEBHOOK_CUSTOM_HEADERS = stringPreferencesKey("webhook_custom_headers")
    val WEBHOOK_JSON_TEMPLATE = stringPreferencesKey("webhook_json_template")
    val DEFAULT_EXTENSION_WEBHOOK_URL = stringPreferencesKey("default_extension_webhook_url")
    val UPDATE_CHECK_URL = stringPreferencesKey("app_update_check_url")
    val AUTO_CHECK_UPDATES = booleanPreferencesKey("app_auto_check_updates")
    val DEV_NAME = stringPreferencesKey("developer_name")
    val DEV_ROLE = stringPreferencesKey("developer_role")
    val DEV_EMAIL = stringPreferencesKey("developer_email")
    val DEV_PHONE = stringPreferencesKey("developer_phone")
    val DEV_WEBSITE = stringPreferencesKey("developer_website")
    val THEME_MODE = stringPreferencesKey("app_theme_mode")
    val DEMO_SESSION_EMAIL = stringPreferencesKey("demo_session_email")
  }

  val recipients: Flow<List<RecipientEntity>> = recipientDao.observeAll()
  val contactGroups: Flow<List<ContactGroupEntity>> = contactGroupDao.observeAll()
  val groupMemberships: Flow<List<ContactGroupMemberCrossRef>> =
    contactGroupDao.observeAllMemberships()
  val scheduledMessages: Flow<List<ScheduledMessageEntity>> = scheduleDao.observeAll()
  val recentLogs: Flow<List<MessageLogEntity>> = logDao.observeRecent()
  val smsForwardRules: Flow<List<SmsForwardRuleEntity>> = smsForwardRuleDao.observeAll()
  val incomingSmsList: Flow<List<IncomingSmsEntity>> = incomingSmsDao.observeRecent()
  val pendingWebhookRetries: Flow<List<PendingWebhookRetryEntity>> =
    pendingWebhookRetryDao.observeAll()
  val extensionProfiles: Flow<List<ExtensionProfileEntity>> = extensionProfileDao.observeAll()
  val webhookEndpoints: Flow<List<WebhookEndpointEntity>> = webhookEndpointDao.observeAll()

  val language: Flow<AppLanguage> =
    appContext.dataStore.data.map { prefs ->
      val saved = prefs[PrefKeys.LANGUAGE]
      if (saved == AppLanguage.ENGLISH.name) AppLanguage.ENGLISH else AppLanguage.BENGALI
    }

  val autoReturnAfterSend: Flow<Boolean> =
    appContext.dataStore.data.map { prefs -> prefs[PrefKeys.AUTO_RETURN] ?: true }

  val defaultCountryCode: Flow<String> =
    appContext.dataStore.data.map { prefs -> prefs[PrefKeys.COUNTRY_CODE] ?: "880" }

  val monitorSim1: Flow<Boolean> =
    appContext.dataStore.data.map { prefs -> prefs[PrefKeys.MONITOR_SIM_1] ?: true }

  val monitorSim2: Flow<Boolean> =
    appContext.dataStore.data.map { prefs -> prefs[PrefKeys.MONITOR_SIM_2] ?: true }

  val monitorWhatsApp: Flow<Boolean> =
    appContext.dataStore.data.map { prefs -> prefs[PrefKeys.MONITOR_WHATSAPP] ?: true }

  val webhookAutoRetry: Flow<Boolean> =
    appContext.dataStore.data.map { prefs -> prefs[PrefKeys.WEBHOOK_AUTO_RETRY] ?: true }

  val webhookRequestConfig: Flow<WebhookRequestConfig> =
    appContext.dataStore.data.map { prefs ->
      WebhookRequestConfig(
        authHeaderName = prefs[PrefKeys.WEBHOOK_AUTH_HEADER_NAME] ?: "Authorization",
        secretToken = prefs[PrefKeys.WEBHOOK_SECRET_TOKEN] ?: "",
        customHeadersRaw = prefs[PrefKeys.WEBHOOK_CUSTOM_HEADERS] ?: "",
        customJsonTemplate = prefs[PrefKeys.WEBHOOK_JSON_TEMPLATE] ?: "",
      )
    }

  val defaultExtensionWebhookUrl: Flow<String> =
    appContext.dataStore.data.map { prefs -> prefs[PrefKeys.DEFAULT_EXTENSION_WEBHOOK_URL] ?: "" }

  val updateCheckUrl: Flow<String> =
    appContext.dataStore.data.map { prefs -> prefs[PrefKeys.UPDATE_CHECK_URL] ?: "" }

  val autoCheckUpdates: Flow<Boolean> =
    appContext.dataStore.data.map { prefs -> prefs[PrefKeys.AUTO_CHECK_UPDATES] ?: true }

  val themeMode: Flow<AppThemeMode> =
    appContext.dataStore.data.map { prefs ->
      val saved = prefs[PrefKeys.THEME_MODE]
      if (saved == AppThemeMode.DARK.name) AppThemeMode.DARK else AppThemeMode.LIGHT
    }

  val demoSessionEmail: Flow<String> =
    appContext.dataStore.data.map { prefs ->
      prefs[PrefKeys.DEMO_SESSION_EMAIL]?.trim().orEmpty()
    }

  val developerInfo: Flow<DeveloperInfo> =
    appContext.dataStore.data.map { prefs ->
      val defaults = DeveloperInfo()
      val savedName = prefs[PrefKeys.DEV_NAME]?.trim().orEmpty()
      val resolvedName =
        if (savedName.isBlank() || savedName == "Md. Rasel") defaults.name else savedName
      DeveloperInfo(
        name = resolvedName,
        role = prefs[PrefKeys.DEV_ROLE]?.takeIf { it.isNotBlank() } ?: defaults.role,
        email = prefs[PrefKeys.DEV_EMAIL] ?: defaults.email,
        phone = prefs[PrefKeys.DEV_PHONE] ?: defaults.phone,
        website = prefs[PrefKeys.DEV_WEBSITE] ?: defaults.website,
      )
    }

  suspend fun getWebhookRequestConfig(): WebhookRequestConfig = webhookRequestConfig.first()

  suspend fun getDefaultExtensionWebhookUrl(): String = defaultExtensionWebhookUrl.first()

  suspend fun getUpdateCheckUrl(): String = updateCheckUrl.first()

  suspend fun getEffectiveUpdateCheckUrl(): String =
    com.example.automation.AppUpdateManager.resolveEffectiveUpdateUrl(updateCheckUrl.first())

  suspend fun isAutoCheckUpdatesEnabled(): Boolean = autoCheckUpdates.first()

  suspend fun setLanguage(language: AppLanguage) {
    appContext.dataStore.edit { it[PrefKeys.LANGUAGE] = language.name }
  }

  suspend fun setAutoReturnAfterSend(enabled: Boolean) {
    appContext.dataStore.edit { it[PrefKeys.AUTO_RETURN] = enabled }
  }

  suspend fun setDefaultCountryCode(code: String) {
    appContext.dataStore.edit { it[PrefKeys.COUNTRY_CODE] = code }
  }

  suspend fun setMonitorSim1(enabled: Boolean) {
    appContext.dataStore.edit { it[PrefKeys.MONITOR_SIM_1] = enabled }
  }

  suspend fun setMonitorSim2(enabled: Boolean) {
    appContext.dataStore.edit { it[PrefKeys.MONITOR_SIM_2] = enabled }
  }

  suspend fun setMonitorWhatsApp(enabled: Boolean) {
    appContext.dataStore.edit { it[PrefKeys.MONITOR_WHATSAPP] = enabled }
  }

  suspend fun setWebhookAutoRetry(enabled: Boolean) {
    appContext.dataStore.edit { it[PrefKeys.WEBHOOK_AUTO_RETRY] = enabled }
  }

  suspend fun setDefaultExtensionWebhookUrl(url: String) {
    appContext.dataStore.edit {
      it[PrefKeys.DEFAULT_EXTENSION_WEBHOOK_URL] = WebUrlUtils.normalize(url)
    }
  }

  suspend fun saveWebhookRequestConfig(config: WebhookRequestConfig) {
    appContext.dataStore.edit { prefs ->
      prefs[PrefKeys.WEBHOOK_AUTH_HEADER_NAME] =
        config.authHeaderName.trim().ifBlank { "Authorization" }
      prefs[PrefKeys.WEBHOOK_SECRET_TOKEN] = config.secretToken.trim()
      prefs[PrefKeys.WEBHOOK_CUSTOM_HEADERS] = config.customHeadersRaw.trim()
      prefs[PrefKeys.WEBHOOK_JSON_TEMPLATE] = config.customJsonTemplate.trim()
    }
  }

  suspend fun setUpdateCheckUrl(url: String) {
    appContext.dataStore.edit { prefs ->
      prefs[PrefKeys.UPDATE_CHECK_URL] = url.trim()
    }
  }

  suspend fun setAutoCheckUpdates(enabled: Boolean) {
    appContext.dataStore.edit { prefs ->
      prefs[PrefKeys.AUTO_CHECK_UPDATES] = enabled
    }
  }

  suspend fun setThemeMode(mode: AppThemeMode) {
    appContext.dataStore.edit { prefs ->
      prefs[PrefKeys.THEME_MODE] = mode.name
    }
  }

  suspend fun setDemoSessionEmail(email: String) {
    appContext.dataStore.edit { prefs ->
      prefs[PrefKeys.DEMO_SESSION_EMAIL] = email.trim().lowercase()
    }
  }

  suspend fun saveDeveloperInfo(info: DeveloperInfo) {
    appContext.dataStore.edit { prefs ->
      val defaults = DeveloperInfo()
      prefs[PrefKeys.DEV_NAME] = info.name.trim().ifBlank { defaults.name }
      prefs[PrefKeys.DEV_ROLE] = info.role.trim().ifBlank { defaults.role }
      prefs[PrefKeys.DEV_EMAIL] = info.email.trim()
      prefs[PrefKeys.DEV_PHONE] = info.phone.trim()
      prefs[PrefKeys.DEV_WEBSITE] =
        if (info.website.isNotBlank()) WebUrlUtils.normalize(info.website) else ""
    }
  }

  fun recipientsByPlatform(platform: ForwardChannel): Flow<List<RecipientEntity>> =
    recipientDao.observeByPlatform(platform)

  fun searchRecipients(query: String): Flow<List<RecipientEntity>> =
    recipientDao.searchContacts(query)

  suspend fun getRecipientById(id: Long): RecipientEntity? = recipientDao.getById(id)

  suspend fun saveRecipient(recipient: RecipientEntity): Long {
    return if (recipient.id == 0L) {
      recipientDao.insert(recipient)
    } else {
      recipientDao.update(recipient)
      recipient.id
    }
  }

  suspend fun deleteRecipient(recipient: RecipientEntity) {
    recipientDao.delete(recipient)
  }

  suspend fun getRecipientsForGroup(groupId: Long): List<RecipientEntity> =
    contactGroupDao.getRecipientsForGroup(groupId)

  suspend fun saveContactGroupWithMembers(
    group: ContactGroupEntity,
    memberIds: Set<Long>,
  ): Long {
    val trimmedName = group.name.trim()
    if (trimmedName.isBlank()) return 0L
    val normalizedGroup = group.copy(name = trimmedName, description = group.description.trim())
    val existingWithSameName = contactGroupDao.getGroupByName(trimmedName)
    val savedId =
      when {
        normalizedGroup.id == 0L && existingWithSameName != null -> {
          val updated =
            existingWithSameName.copy(
              name = trimmedName,
              description = normalizedGroup.description,
            )
          contactGroupDao.updateGroup(updated)
          smsForwardRuleDao.updateGroupName(updated.id, updated.name)
          updated.id
        }
        normalizedGroup.id == 0L -> contactGroupDao.insertGroup(normalizedGroup)
        existingWithSameName != null && existingWithSameName.id != normalizedGroup.id -> {
          val deduplicatedName = "$trimmedName (${normalizedGroup.id})"
          val updated = normalizedGroup.copy(name = deduplicatedName)
          contactGroupDao.updateGroup(updated)
          smsForwardRuleDao.updateGroupName(updated.id, updated.name)
          updated.id
        }
        else -> {
          contactGroupDao.updateGroup(normalizedGroup)
          smsForwardRuleDao.updateGroupName(normalizedGroup.id, normalizedGroup.name)
          normalizedGroup.id
        }
      }
    contactGroupDao.replaceGroupMembers(savedId, memberIds)
    return savedId
  }

  suspend fun deleteContactGroup(groupId: Long) {
    smsForwardRuleDao.clearGroupReference(groupId)
    contactGroupDao.deleteGroupById(groupId)
  }

  suspend fun setGroupsForRecipient(recipientId: Long, groupIds: Set<Long>) {
    contactGroupDao.replaceRecipientGroups(recipientId, groupIds)
  }

  suspend fun saveScheduledMessage(message: ScheduledMessageEntity): Long {
    return if (message.id == 0L) {
      scheduleDao.insert(message)
    } else {
      scheduleDao.update(message)
      message.id
    }
  }

  suspend fun getScheduledMessageById(id: Long): ScheduledMessageEntity? = scheduleDao.getById(id)

  suspend fun getAllEnabledSchedules(): List<ScheduledMessageEntity> = scheduleDao.getAllEnabled()

  suspend fun updateScheduledMessage(message: ScheduledMessageEntity) {
    scheduleDao.update(message)
  }

  suspend fun deleteScheduledMessage(id: Long) {
    scheduleDao.deleteById(id)
  }

  suspend fun saveSmsForwardRule(rule: SmsForwardRuleEntity): Long {
    return if (rule.id == 0L) {
      smsForwardRuleDao.insert(rule)
    } else {
      smsForwardRuleDao.update(rule)
      rule.id
    }
  }

  suspend fun getAllEnabledSmsForwardRules(): List<SmsForwardRuleEntity> =
    smsForwardRuleDao.getAllEnabled()

  suspend fun deleteSmsForwardRule(id: Long) {
    smsForwardRuleDao.deleteById(id)
  }

  suspend fun markSmsRuleForwarded(id: Long, timestamp: Long = System.currentTimeMillis()) {
    smsForwardRuleDao.markForwarded(id, timestamp)
  }

  suspend fun insertIncomingSmsIgnore(sms: IncomingSmsEntity): Long = incomingSmsDao.insertIgnore(sms)

  suspend fun insertIncomingSmsAllIgnore(items: List<IncomingSmsEntity>) {
    incomingSmsDao.insertIgnoreAll(items)
  }

  suspend fun getIncomingSmsById(id: Long): IncomingSmsEntity? = incomingSmsDao.getById(id)

  suspend fun updateIncomingSmsStatus(
    id: Long,
    status: SmsSendStatus,
    detail: String,
    targetName: String,
    targetPhone: String,
    updatedAt: Long = System.currentTimeMillis(),
  ) {
    incomingSmsDao.updateStatus(id, status, detail, targetName, targetPhone, updatedAt)
  }

  suspend fun clearIncomingSms() = incomingSmsDao.clearAll()

  suspend fun insertLog(log: MessageLogEntity): Long = logDao.insert(log)

  suspend fun clearLogs() = logDao.clearAll()

  suspend fun getAllPendingWebhookRetries(): List<PendingWebhookRetryEntity> =
    pendingWebhookRetryDao.getAll()

  suspend fun getDueWebhookRetries(nowMillis: Long): List<PendingWebhookRetryEntity> =
    pendingWebhookRetryDao.getDueRetries(nowMillis)

  suspend fun getEarliestWebhookRetryTime(): Long? =
    pendingWebhookRetryDao.getEarliestNextRetryTime()

  suspend fun enqueueWebhookRetry(retry: PendingWebhookRetryEntity): Long =
    pendingWebhookRetryDao.insert(retry)

  suspend fun updateWebhookRetry(retry: PendingWebhookRetryEntity) {
    pendingWebhookRetryDao.update(retry)
  }

  suspend fun deleteWebhookRetry(id: Long) {
    pendingWebhookRetryDao.deleteById(id)
  }

  suspend fun clearPendingWebhookRetries() {
    pendingWebhookRetryDao.clearAll()
  }

  suspend fun saveExtensionProfile(profile: ExtensionProfileEntity): Long {
    return if (profile.id == 0L) {
      extensionProfileDao.insert(profile)
    } else {
      extensionProfileDao.update(profile)
      profile.id
    }
  }

  suspend fun getAllEnabledExtensionProfiles(): List<ExtensionProfileEntity> =
    extensionProfileDao.getAllEnabled()

  suspend fun deleteExtensionProfile(id: Long) {
    extensionProfileDao.deleteById(id)
  }

  suspend fun markExtensionProfileForwarded(id: Long, timestamp: Long = System.currentTimeMillis()) {
    extensionProfileDao.markForwarded(id, timestamp)
  }

  suspend fun saveWebhookEndpoint(endpoint: WebhookEndpointEntity): Long {
    return if (endpoint.id == 0L) {
      webhookEndpointDao.insert(endpoint)
    } else {
      webhookEndpointDao.update(endpoint)
      endpoint.id
    }
  }

  suspend fun getAllEnabledWebhookEndpoints(): List<WebhookEndpointEntity> =
    webhookEndpointDao.getAllEnabled()

  suspend fun deleteWebhookEndpoint(id: Long) {
    webhookEndpointDao.deleteById(id)
  }

  suspend fun recordWebhookEndpointDelivery(
    id: Long,
    statusCode: Int,
    statusDetail: String,
    incrementCount: Boolean,
    timestamp: Long = System.currentTimeMillis(),
  ) {
    if (id <= 0L) return
    webhookEndpointDao.recordDelivery(
      id = id,
      statusCode = statusCode,
      statusDetail = statusDetail.take(180),
      timestamp = timestamp,
      incrementCount = if (incrementCount) 1 else 0,
    )
  }
}
