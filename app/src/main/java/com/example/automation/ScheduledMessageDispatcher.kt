package com.example.automation

import android.content.Context
import android.os.Build
import android.telephony.SmsManager
import com.example.data.AutoMessageRepository
import com.example.data.ForwardChannel
import com.example.data.LogStatus
import com.example.data.MessageLogEntity
import com.example.data.ScheduleStatus
import com.example.data.ScheduledMessageEntity
import com.example.data.WebUrlUtils
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.first

data class ScheduleDispatchSummary(
  val totalChannels: Int,
  val successCount: Int,
  val failedCount: Int,
  val backgroundWhatsAppSent: Int,
  val armedAutoTapCount: Int,
  val primaryDetail: String,
) {
  val allSucceeded: Boolean
    get() = totalChannels > 0 && failedCount == 0 && successCount > 0

  val anySucceeded: Boolean
    get() = successCount > 0
}

/**
 * Unified multi-channel dispatcher for scheduled, manual, quick-test, and retry sends.
 * Executes silent background channels (Webhook, SMS, and Background WhatsApp API when enabled)
 * before any foreground app intents, logging individual delivery status for every channel.
 */
object ScheduledMessageDispatcher {
  private const val TICKET_WAIT_STEP_MS = 350L
  private const val TICKET_MAX_WAIT_MS = 14_000L

  suspend fun dispatch(
    context: Context,
    repository: AutoMessageRepository,
    schedule: ScheduledMessageEntity,
    sourceTag: String,
    telegramHandleOverride: String = "",
    isRetry: Boolean = false,
    updateScheduleRecord: Boolean = false,
  ): ScheduleDispatchSummary {
    val channels = schedule.resolvedChannels()
    val now = System.currentTimeMillis()
    val logScheduleId = schedule.id.takeIf { it > 0L }
    val whatsAppBgConfig = repository.getWhatsAppBackgroundConfig()
    val useBackgroundWhatsApp = whatsAppBgConfig.enabled

    val backgroundChannels = mutableListOf<ForwardChannel>()
    val foregroundChannels = mutableListOf<ForwardChannel>()

    channels.forEach { channel ->
      when {
        channel == ForwardChannel.SMS || channel == ForwardChannel.WEBHOOK ->
          backgroundChannels += channel
        useBackgroundWhatsApp &&
          (channel == ForwardChannel.WHATSAPP || channel == ForwardChannel.WHATSAPP_BUSINESS) ->
          backgroundChannels += channel
        else -> foregroundChannels += channel
      }
    }

    var successCount = 0
    var failedCount = 0
    var backgroundWaSent = 0
    var armedAutoTapCount = 0
    val detailNotes = mutableListOf<String>()

    // 1. Silent background channels first (never open external apps)
    backgroundChannels.forEachIndexed { idx, channel ->
      val eventTime = now + idx
      when (channel) {
        ForwardChannel.SMS -> {
          val (ok, detail) =
            sendSmsBackground(
              context = context,
              repository = repository,
              schedule = schedule,
              logScheduleId = logScheduleId,
              isRetry = isRetry,
              timestamp = eventTime,
            )
          if (ok) successCount++ else failedCount++
          if (detail.isNotBlank()) detailNotes += "SMS: $detail"
        }
        ForwardChannel.WEBHOOK -> {
          val (ok, detail) =
            sendWebhookBackground(
              context = context,
              repository = repository,
              schedule = schedule,
              logScheduleId = logScheduleId,
              sourceTag = sourceTag,
              isRetry = isRetry,
              timestamp = eventTime,
            )
          if (ok) successCount++ else failedCount++
          if (detail.isNotBlank()) detailNotes += "Web Link: $detail"
        }
        ForwardChannel.WHATSAPP,
        ForwardChannel.WHATSAPP_BUSINESS -> {
          val label = channelDisplayName(channel)
          val result =
            WhatsAppBackgroundSender.send(
              config = whatsAppBgConfig,
              recipientPhone = schedule.recipientPhone,
              messageText = schedule.messageText,
              recipientName = schedule.recipientName,
              sender = "SMS- Sender",
              source = sourceTag,
              ruleName = schedule.recipientName,
              timestampMillis = eventTime,
            )
          repository.insertLog(
            MessageLogEntity(
              scheduledMessageId = logScheduleId,
              recipientName = "${schedule.recipientName} ($label BG)",
              recipientPhone = schedule.recipientPhone,
              messageText = schedule.messageText,
              status = if (result.success) LogStatus.WHATSAPP_API_SENT else LogStatus.FAILED,
              detail = result.detail,
              timestamp = eventTime,
            )
          )
          if (result.success) {
            successCount++
            backgroundWaSent++
          } else {
            failedCount++
          }
          detailNotes += "$label BG: ${result.detail}"
        }
        else -> Unit
      }
    }

    // 2. Foreground app channels sequentially (only when needed)
    if (foregroundChannels.isNotEmpty()) {
      val resolvedTelegramHandle =
        telegramHandleOverride.ifBlank {
          schedule.recipientId?.let { id ->
            repository.recipients.first().firstOrNull { it.id == id }?.telegramHandle.orEmpty()
          }.orEmpty()
        }
      val autoReturn = repository.autoReturnAfterSend.first()
      var uiLaunchCount = 0
      var lastLaunchHadAutoTap = false

      foregroundChannels.forEachIndexed { idx, channel ->
        if (uiLaunchCount > 0) {
          if (lastLaunchHadAutoTap) {
            waitForTicketCompletion(context)
          } else {
            delay(1_400L)
          }
        }

        val eventTime = now + backgroundChannels.size + idx
        val label = channelDisplayName(channel)
        val destination =
          if (channel == ForwardChannel.EMAIL) schedule.targetEmail else schedule.recipientPhone

        if (!MessagingChannelLauncher.isChannelAvailable(context, channel)) {
          val err = "$label is not installed on this device"
          repository.insertLog(
            MessageLogEntity(
              scheduledMessageId = logScheduleId,
              recipientName = "${schedule.recipientName} ($label)",
              recipientPhone = destination,
              messageText = schedule.messageText,
              status = LogStatus.FAILED,
              detail = err,
              timestamp = eventTime,
            )
          )
          failedCount++
          detailNotes += "$label: $err"
          return@forEachIndexed
        }

        val launchIntent =
          MessagingChannelLauncher.buildChannelIntent(
            context = context,
            channel = channel,
            phoneDigits = schedule.recipientPhone,
            messageText = schedule.messageText,
            email = schedule.targetEmail,
            telegramHandle = resolvedTelegramHandle,
            emailSubject = "Message for ${schedule.recipientName}",
          )
        if (launchIntent == null) {
          val err = "Missing destination details for $label"
          repository.insertLog(
            MessageLogEntity(
              scheduledMessageId = logScheduleId,
              recipientName = "${schedule.recipientName} ($label)",
              recipientPhone = destination,
              messageText = schedule.messageText,
              status = LogStatus.FAILED,
              detail = err,
              timestamp = eventTime,
            )
          )
          failedCount++
          detailNotes += "$label: $err"
          return@forEachIndexed
        }

        val resolvedPkg = MessagingChannelLauncher.resolveChannelPackage(context, channel)
        val accessibilityReady =
          schedule.autoTapEnabled &&
            MessagingChannelLauncher.supportsAccessibilityAutoTap(channel) &&
            WhatsAppLauncher.isAccessibilityServiceEnabled(context) &&
            resolvedPkg != null

        if (accessibilityReady && resolvedPkg != null) {
          AutoSendStateManager.armAutoSendForPackage(
            context = context,
            scheduleId = if (foregroundChannels.size == 1 && backgroundChannels.isEmpty()) schedule.id else 0L,
            recipientName = schedule.recipientName,
            recipientPhone = schedule.recipientPhone,
            messageText = schedule.messageText,
            targetPackage = resolvedPkg,
            channel = channel,
            autoReturnAfterSend = autoReturn,
          )
        }

        val launched = WhatsAppLauncher.launchChat(context, launchIntent)
        val shouldPostNotification =
          !launched || !accessibilityReady || foregroundChannels.size > 1
        if (shouldPostNotification) {
          NotificationHelper.postSendActionNotification(
            context = context,
            notificationId =
              ((schedule.id.coerceAtLeast(1L) % 10_000L) * 20L + idx + 100L).toInt(),
            recipientName = "${schedule.recipientName} • $label",
            messagePreview = schedule.messageText,
            whatsAppIntent = launchIntent,
          )
        }

        if (launched) {
          uiLaunchCount++
          lastLaunchHadAutoTap = accessibilityReady
          successCount++
          if (accessibilityReady) armedAutoTapCount++
        } else {
          failedCount++
        }

        if (!accessibilityReady) {
          val actionPrefix =
            when {
              isRetry -> "Retry"
              sourceTag == "schedule" -> "Scheduled"
              else -> "Manual Send"
            }
          repository.insertLog(
            MessageLogEntity(
              scheduledMessageId = logScheduleId,
              recipientName = "${schedule.recipientName} ($label)",
              recipientPhone = destination,
              messageText = schedule.messageText,
              status =
                if (!launched) LogStatus.TRIGGERED
                else if (
                  channel == ForwardChannel.WHATSAPP ||
                    channel == ForwardChannel.WHATSAPP_BUSINESS
                ) {
                  LogStatus.OPENED_CHAT
                } else {
                  LogStatus.CHANNEL_SENT
                },
              detail =
                if (launched) "$actionPrefix via $label (tap Send to confirm)"
                else "Notification posted (tap to open $label)",
              timestamp = eventTime,
            )
          )
        }
        detailNotes +=
          if (launched) "$label: Opened"
          else "$label: Notification posted"
      }
    }

    if (updateScheduleRecord && schedule.id > 0L) {
      val shouldWaitForSingleAccessibility =
        foregroundChannels.size == 1 && backgroundChannels.isEmpty() && armedAutoTapCount == 1
      if (!shouldWaitForSingleAccessibility) {
        val nextStatus =
          when {
            successCount > 0 -> ScheduleStatus.SENT
            failedCount > 0 -> ScheduleStatus.FAILED
            else -> ScheduleStatus.PENDING
          }
        val latest = repository.getScheduledMessageById(schedule.id) ?: schedule
        val isRepeating = latest.repeatMode != com.example.data.RepeatMode.ONCE
        repository.updateScheduledMessage(
          latest.copy(
            status = nextStatus,
            isEnabled = if (isRepeating) latest.isEnabled else false,
            lastRunAt = now,
          )
        )
      }
    }

    return ScheduleDispatchSummary(
      totalChannels = channels.size,
      successCount = successCount,
      failedCount = failedCount,
      backgroundWhatsAppSent = backgroundWaSent,
      armedAutoTapCount = armedAutoTapCount,
      primaryDetail = detailNotes.joinToString(" | "),
    )
  }

  private suspend fun sendSmsBackground(
    context: Context,
    repository: AutoMessageRepository,
    schedule: ScheduledMessageEntity,
    logScheduleId: Long?,
    isRetry: Boolean,
    timestamp: Long,
  ): Pair<Boolean, String> {
    val phoneDigits = schedule.recipientPhone.filter { it.isDigit() }
    if (phoneDigits.length < 6) {
      val err = "Missing phone number for SMS"
      repository.insertLog(
        MessageLogEntity(
          scheduledMessageId = logScheduleId,
          recipientName = "${schedule.recipientName} (SMS)",
          recipientPhone = schedule.recipientPhone,
          messageText = schedule.messageText,
          status = LogStatus.FAILED,
          detail = err,
          timestamp = timestamp,
        )
      )
      return false to err
    }
    if (!SmsForwarder.hasSendSmsPermission(context)) {
      val err = "SEND_SMS permission not granted"
      repository.insertLog(
        MessageLogEntity(
          scheduledMessageId = logScheduleId,
          recipientName = "${schedule.recipientName} (SMS)",
          recipientPhone = schedule.recipientPhone,
          messageText = schedule.messageText,
          status = LogStatus.FAILED,
          detail = err,
          timestamp = timestamp,
        )
      )
      return false to err
    }
    return try {
      val smsManager: SmsManager? =
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
          context.getSystemService(SmsManager::class.java)
        } else {
          @Suppress("DEPRECATION")
          SmsManager.getDefault()
        }
      if (smsManager == null) {
        val err = "SMS service unavailable on this device"
        repository.insertLog(
          MessageLogEntity(
            scheduledMessageId = logScheduleId,
            recipientName = "${schedule.recipientName} (SMS)",
            recipientPhone = schedule.recipientPhone,
            messageText = schedule.messageText,
            status = LogStatus.FAILED,
            detail = err,
            timestamp = timestamp,
          )
        )
        return false to err
      }
      val destination = "+$phoneDigits"
      val parts = smsManager.divideMessage(schedule.messageText)
      smsManager.sendMultipartTextMessage(destination, null, parts, null, null)
      val detail =
        if (isRetry) "Retry SMS sent to $destination"
        else "SMS sent to $destination"
      repository.insertLog(
        MessageLogEntity(
          scheduledMessageId = logScheduleId,
          recipientName = "${schedule.recipientName} (SMS)",
          recipientPhone = schedule.recipientPhone,
          messageText = schedule.messageText,
          status = LogStatus.SMS_SENT,
          detail = detail,
          timestamp = timestamp,
        )
      )
      true to detail
    } catch (e: Exception) {
      val err = e.message ?: "SMS send failed"
      repository.insertLog(
        MessageLogEntity(
          scheduledMessageId = logScheduleId,
          recipientName = "${schedule.recipientName} (SMS)",
          recipientPhone = schedule.recipientPhone,
          messageText = schedule.messageText,
          status = LogStatus.FAILED,
          detail = err,
          timestamp = timestamp,
        )
      )
      false to err
    }
  }

  private suspend fun sendWebhookBackground(
    context: Context,
    repository: AutoMessageRepository,
    schedule: ScheduledMessageEntity,
    logScheduleId: Long?,
    sourceTag: String,
    isRetry: Boolean,
    timestamp: Long,
  ): Pair<Boolean, String> {
    val cleanUrl = WebUrlUtils.normalize(schedule.targetWebhookUrl)
    if (!WebUrlUtils.isValid(cleanUrl)) {
      val err = "Invalid Web Link URL"
      repository.insertLog(
        MessageLogEntity(
          scheduledMessageId = logScheduleId,
          recipientName = "${schedule.recipientName} (Web Link)",
          recipientPhone = cleanUrl,
          messageText = schedule.messageText,
          status = LogStatus.FAILED,
          detail = err,
          timestamp = timestamp,
        )
      )
      return false to err
    }
    val eventName =
      when {
        isRetry -> "retry_message"
        sourceTag == "schedule" -> "scheduled_message"
        else -> "manual_or_test_message"
      }
    val webhookConfig = repository.getWebhookRequestConfig()
    val result =
      WebLinkSender.send(
        url = cleanUrl,
        event = eventName,
        sender = "SMS- Sender",
        message = schedule.messageText,
        rawBody = schedule.messageText,
        source = sourceTag,
        recipientName = schedule.recipientName,
        timestampMillis = timestamp,
        config = webhookConfig,
      )
    val queued =
      if (!result.success) {
        WebhookRetryScheduler.enqueueIfEnabled(
          context = context,
          repository = repository,
          targetName = schedule.recipientName,
          webhookUrl = cleanUrl,
          event = eventName,
          sender = "SMS- Sender",
          message = schedule.messageText,
          rawBody = schedule.messageText,
          source = sourceTag,
          originalTimestampMillis = timestamp,
          errorDetail = result.detail,
          scheduledMessageId = logScheduleId,
        )
      } else {
        false
      }
    val logDetail =
      if (queued) "${result.detail} (Auto-retry scheduled)" else result.detail
    repository.insertLog(
      MessageLogEntity(
        scheduledMessageId = logScheduleId,
        recipientName = "${schedule.recipientName} (Web Link)",
        recipientPhone = cleanUrl,
        messageText = schedule.messageText,
        status = if (result.success) LogStatus.WEBHOOK_SENT else LogStatus.FAILED,
        detail = logDetail,
        timestamp = timestamp,
      )
    )
    return result.success to logDetail
  }

  private suspend fun waitForTicketCompletion(context: Context) {
    var waited = 0L
    while (waited < TICKET_MAX_WAIT_MS && AutoSendStateManager.peekActiveTicket(context) != null) {
      delay(TICKET_WAIT_STEP_MS)
      waited += TICKET_WAIT_STEP_MS
    }
    delay(450L)
  }

  private fun channelDisplayName(channel: ForwardChannel): String =
    when (channel) {
      ForwardChannel.WHATSAPP -> "WhatsApp"
      ForwardChannel.WHATSAPP_BUSINESS -> "WA Business"
      ForwardChannel.SMS -> "SMS"
      ForwardChannel.IMO -> "imo"
      ForwardChannel.TELEGRAM -> "Telegram"
      ForwardChannel.MESSENGER -> "Messenger"
      ForwardChannel.VIBER -> "Viber"
      ForwardChannel.EMAIL -> "Email"
      ForwardChannel.WEBHOOK -> "Web Link"
    }
}
