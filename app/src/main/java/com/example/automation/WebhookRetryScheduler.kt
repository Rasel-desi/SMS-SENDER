package com.example.automation

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import com.example.data.AutoMessageRepository
import com.example.data.LogStatus
import com.example.data.MessageLogEntity
import com.example.data.PendingWebhookRetryEntity
import com.example.data.ScheduleStatus
import com.example.data.SmsSendStatus
import com.example.data.WebUrlUtils
import kotlinx.coroutines.flow.first

object WebhookRetryScheduler {
  const val ACTION_RETRY_WEBHOOK = "com.example.ACTION_RETRY_WEBHOOK"
  const val DEFAULT_MAX_ATTEMPTS = 5
  private const val REQUEST_CODE_WEBHOOK_RETRY = 91_001
  private const val MIN_ALARM_LEAD_MS = 5_000L
  private const val OFFLINE_RECHECK_DELAY_MS = 60_000L
  private const val MAX_AGE_MILLIS = 24L * 60L * 60L * 1000L

  fun retryDelayMillisForAttempt(nextAttemptNumber: Int): Long =
    when (nextAttemptNumber) {
      1 -> 30_000L
      2 -> 120_000L
      3 -> 300_000L
      4 -> 900_000L
      else -> 1_800_000L
    }

  fun buildRetryEntity(
    targetName: String,
    webhookUrl: String,
    event: String,
    sender: String,
    message: String,
    rawBody: String,
    simSlot: Int,
    source: String,
    ruleName: String,
    originalTimestampMillis: Long,
    errorDetail: String,
    incomingSmsId: Long = 0L,
    scheduledMessageId: Long? = null,
    pairingCode: String = "",
    profileName: String = "",
    extraHeadersRaw: String = "",
    customJsonTemplate: String = "",
    nowMillis: Long = System.currentTimeMillis(),
  ): PendingWebhookRetryEntity {
    val cleanUrl =
      WebLinkSender.resolveTargetUrl(
        rawUrl = webhookUrl,
        pairingCode = pairingCode,
        profileName = profileName,
      )
    return PendingWebhookRetryEntity(
      targetName = targetName,
      webhookUrl = cleanUrl,
      event = event,
      sender = sender,
      message = message,
      rawBody = rawBody,
      simSlot = simSlot,
      source = source,
      ruleName = ruleName,
      pairingCode = pairingCode.trim(),
      profileName = profileName.trim(),
      extraHeadersRaw = extraHeadersRaw.trim(),
      customJsonTemplate = customJsonTemplate.trim(),
      originalTimestampMillis = originalTimestampMillis,
      incomingSmsId = incomingSmsId,
      scheduledMessageId = scheduledMessageId?.takeIf { it > 0L },
      attemptCount = 0,
      maxAttempts = DEFAULT_MAX_ATTEMPTS,
      nextRetryAtMillis = nowMillis + retryDelayMillisForAttempt(1),
      lastError = errorDetail,
      createdAt = nowMillis,
    )
  }

  suspend fun enqueueIfEnabled(
    context: Context,
    repository: AutoMessageRepository,
    targetName: String,
    webhookUrl: String,
    event: String,
    sender: String,
    message: String,
    rawBody: String = message,
    simSlot: Int = 0,
    source: String = "",
    ruleName: String = "",
    originalTimestampMillis: Long = System.currentTimeMillis(),
    errorDetail: String,
    incomingSmsId: Long = 0L,
    scheduledMessageId: Long? = null,
    pairingCode: String = "",
    profileName: String = "",
    extraHeadersRaw: String = "",
    customJsonTemplate: String = "",
  ): Boolean {
    if (!repository.webhookAutoRetry.first()) return false
    val cleanUrl =
      WebLinkSender.resolveTargetUrl(
        rawUrl = webhookUrl,
        pairingCode = pairingCode,
        profileName = profileName,
      )
    if (!WebUrlUtils.isValid(cleanUrl)) return false

    val retryEntity =
      buildRetryEntity(
        targetName = targetName,
        webhookUrl = cleanUrl,
        event = event,
        sender = sender,
        message = message,
        rawBody = rawBody,
        simSlot = simSlot,
        source = source,
        ruleName = ruleName,
        originalTimestampMillis = originalTimestampMillis,
        errorDetail = errorDetail,
        incomingSmsId = incomingSmsId,
        scheduledMessageId = scheduledMessageId,
        pairingCode = pairingCode,
        profileName = profileName,
        extraHeadersRaw = extraHeadersRaw,
        customJsonTemplate = customJsonTemplate,
      )
    repository.enqueueWebhookRetry(retryEntity)
    scheduleNextAlarm(context, repository)
    return true
  }

  suspend fun processDueRetries(
    context: Context,
    repository: AutoMessageRepository,
    forceAll: Boolean = false,
  ): Pair<Int, Int> {
    val autoRetryEnabled = repository.webhookAutoRetry.first()
    if (!forceAll && !autoRetryEnabled) {
      cancelAlarm(context)
      return 0 to 0
    }

    val now = System.currentTimeMillis()
    val items =
      if (forceAll) repository.getAllPendingWebhookRetries()
      else repository.getDueWebhookRetries(now)

    if (items.isEmpty()) {
      scheduleNextAlarm(context, repository)
      return 0 to 0
    }

    val isOnline = WebLinkSender.isNetworkAvailable(context)
    if (!forceAll && !isOnline) {
      items.forEach { item ->
        if (now - item.createdAt > MAX_AGE_MILLIS) {
          repository.deleteWebhookRetry(item.id)
          repository.insertLog(
            MessageLogEntity(
              scheduledMessageId = item.scheduledMessageId,
              recipientName = "${item.targetName} (Web Link)",
              recipientPhone = item.webhookUrl,
              messageText = item.message,
              status = LogStatus.FAILED,
              detail = "Auto-retry expired offline: ${item.lastError}",
              timestamp = now,
            )
          )
        } else {
          repository.updateWebhookRetry(
            item.copy(nextRetryAtMillis = now + OFFLINE_RECHECK_DELAY_MS)
          )
        }
      }
      scheduleNextAlarm(context, repository)
      return 0 to 0
    }

    var sentCount = 0
    var failedCount = 0
    val webhookConfig = repository.getWebhookRequestConfig()

    for (item in items) {
      if (!forceAll && !repository.webhookAutoRetry.first()) {
        cancelAlarm(context)
        break
      }

      val attemptNum = item.attemptCount + 1
      val effectiveConfig =
        if (item.extraHeadersRaw.isNotBlank() || item.customJsonTemplate.isNotBlank()) {
          WebLinkSender.mergeRequestConfig(
            globalConfig = webhookConfig,
            extraHeadersRaw = item.extraHeadersRaw,
            customJsonTemplate = item.customJsonTemplate,
            useGlobalHeaders = true,
          )
        } else {
          webhookConfig
        }
      val result =
        WebLinkSender.send(
          url = item.webhookUrl,
          event = item.event,
          sender = item.sender,
          message = item.message,
          rawBody = item.rawBody,
          simSlot = item.simSlot,
          source = item.source,
          recipientName = item.targetName,
          ruleName = item.ruleName,
          pairingCode = item.pairingCode,
          profileName = item.profileName,
          timestampMillis = item.originalTimestampMillis,
          config = effectiveConfig,
        )
      val attemptTime = System.currentTimeMillis()

      if (result.success) {
        sentCount++
        repository.deleteWebhookRetry(item.id)
        repository.insertLog(
          MessageLogEntity(
            scheduledMessageId = item.scheduledMessageId,
            recipientName = "${item.targetName} (Web Link)",
            recipientPhone = item.webhookUrl,
            messageText = item.message,
            status = LogStatus.WEBHOOK_SENT,
            detail = "Auto-retry #$attemptNum succeeded: ${result.detail}",
            timestamp = attemptTime,
          )
        )
        if (item.incomingSmsId > 0L) {
          val existingSms = repository.getIncomingSmsById(item.incomingSmsId)
          if (existingSms != null) {
            val newStatus =
              if (
                existingSms.sendStatus == SmsSendStatus.SENT_SMS ||
                  existingSms.sendStatus == SmsSendStatus.SENT_BOTH
              ) {
                SmsSendStatus.SENT_BOTH
              } else {
                SmsSendStatus.SENT_WEBHOOK
              }
            repository.updateIncomingSmsStatus(
              id = existingSms.id,
              status = newStatus,
              detail = "Auto-retry #$attemptNum sent to Web Link",
              targetName = existingSms.targetName,
              targetPhone = existingSms.targetPhone.ifBlank { item.webhookUrl },
              updatedAt = attemptTime,
            )
          }
        }
        val schedId = item.scheduledMessageId
        if (schedId != null && schedId > 0L) {
          val existingSched = repository.getScheduledMessageById(schedId)
          if (existingSched != null && existingSched.status == ScheduleStatus.FAILED) {
            repository.updateScheduledMessage(
              existingSched.copy(status = ScheduleStatus.SENT, lastRunAt = attemptTime)
            )
          }
        }
      } else {
        failedCount++
        val exhausted =
          attemptNum >= item.maxAttempts || attemptTime - item.createdAt > MAX_AGE_MILLIS
        if (exhausted) {
          repository.deleteWebhookRetry(item.id)
          repository.insertLog(
            MessageLogEntity(
              scheduledMessageId = item.scheduledMessageId,
              recipientName = "${item.targetName} (Web Link)",
              recipientPhone = item.webhookUrl,
              messageText = item.message,
              status = LogStatus.FAILED,
              detail = "Auto-retry exhausted ($attemptNum/${item.maxAttempts}): ${result.detail}",
              timestamp = attemptTime,
            )
          )
          if (item.incomingSmsId > 0L) {
            val existingSms = repository.getIncomingSmsById(item.incomingSmsId)
            if (existingSms != null && existingSms.sendStatus == SmsSendStatus.FAILED) {
              repository.updateIncomingSmsStatus(
                id = existingSms.id,
                status = SmsSendStatus.FAILED,
                detail = "Auto-retry failed ($attemptNum/${item.maxAttempts}): ${result.detail}",
                targetName = existingSms.targetName,
                targetPhone = existingSms.targetPhone,
                updatedAt = attemptTime,
              )
            }
          }
        } else {
          val nextDelay = retryDelayMillisForAttempt(attemptNum + 1)
          repository.updateWebhookRetry(
            item.copy(
              attemptCount = attemptNum,
              nextRetryAtMillis = attemptTime + nextDelay,
              lastError = result.detail,
            )
          )
          if (item.incomingSmsId > 0L) {
            val existingSms = repository.getIncomingSmsById(item.incomingSmsId)
            if (existingSms != null && existingSms.sendStatus == SmsSendStatus.FAILED) {
              repository.updateIncomingSmsStatus(
                id = existingSms.id,
                status = SmsSendStatus.FAILED,
                detail = "Retry $attemptNum/${item.maxAttempts} pending: ${result.detail}",
                targetName = existingSms.targetName,
                targetPhone = existingSms.targetPhone,
                updatedAt = attemptTime,
              )
            }
          }
        }
      }
    }

    scheduleNextAlarm(context, repository)
    return sentCount to failedCount
  }

  suspend fun scheduleNextAlarm(context: Context, repository: AutoMessageRepository) {
    if (!repository.webhookAutoRetry.first()) {
      cancelAlarm(context)
      return
    }
    val earliest = repository.getEarliestWebhookRetryTime()
    if (earliest == null) {
      cancelAlarm(context)
      return
    }
    val triggerAt = maxOf(earliest, System.currentTimeMillis() + MIN_ALARM_LEAD_MS)
    val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as? AlarmManager ?: return
    val pendingIntent = buildPendingIntent(context)
    try {
      if (MessageAlarmScheduler.canScheduleExactAlarms(context)) {
        alarmManager.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerAt, pendingIntent)
      } else {
        alarmManager.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerAt, pendingIntent)
      }
    } catch (_: SecurityException) {
      try {
        alarmManager.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerAt, pendingIntent)
      } catch (_: Exception) {}
    } catch (_: Exception) {}
  }

  fun cancelAlarm(context: Context) {
    try {
      val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as? AlarmManager ?: return
      alarmManager.cancel(buildPendingIntent(context))
    } catch (_: Exception) {}
  }

  private fun buildPendingIntent(context: Context): PendingIntent {
    val intent =
      Intent(context, WebhookRetryReceiver::class.java).apply {
        action = ACTION_RETRY_WEBHOOK
      }
    return PendingIntent.getBroadcast(
      context,
      REQUEST_CODE_WEBHOOK_RETRY,
      intent,
      PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
    )
  }
}
