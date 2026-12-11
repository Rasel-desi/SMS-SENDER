package com.example.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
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

  private object PrefKeys {
    val LANGUAGE = stringPreferencesKey("app_language")
    val AUTO_RETURN = booleanPreferencesKey("auto_return_after_send")
    val COUNTRY_CODE = stringPreferencesKey("default_country_code")
    val MONITOR_SIM_1 = booleanPreferencesKey("monitor_sim_1")
    val MONITOR_SIM_2 = booleanPreferencesKey("monitor_sim_2")
    val MONITOR_WHATSAPP = booleanPreferencesKey("monitor_whatsapp")
    val WEBHOOK_AUTO_RETRY = booleanPreferencesKey("webhook_auto_retry")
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
}
