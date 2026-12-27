package com.example.automation

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.os.Build
import android.telephony.SmsManager
import com.example.BartaAutoApplication
import com.example.data.ForwardChannel
import com.example.data.LogStatus
import com.example.data.MessageLogEntity
import com.example.data.RepeatMode
import com.example.data.ScheduleStatus
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

class MessageTriggerReceiver : BroadcastReceiver() {
  override fun onReceive(context: Context, intent: Intent) {
    val scheduleId = intent.getLongExtra(MessageAlarmScheduler.EXTRA_SCHEDULE_ID, -1L)
    if (scheduleId <= 0L) return

    val appContext = context.applicationContext ?: context
    val pendingResult = goAsync()
    CoroutineScope(Dispatchers.IO).launch {
      try {
        val repo = BartaAutoApplication.repositoryFor(appContext)
        val item = repo.getScheduledMessageById(scheduleId) ?: return@launch
        if (!item.isEnabled) return@launch

        val now = System.currentTimeMillis()

        // Reschedule immediately if repeating
        if (item.repeatMode != RepeatMode.ONCE) {
          val nextTime =
            MessageAlarmScheduler.computeNextOccurrence(item.scheduledTimeMillis, item.repeatMode)
          val updated = item.copy(scheduledTimeMillis = nextTime, lastRunAt = now)
          repo.updateScheduledMessage(updated)
          MessageAlarmScheduler.schedule(appContext, updated)
        }

        if (item.channel == ForwardChannel.SMS) {
          if (!SmsForwarder.hasSendSmsPermission(appContext)) {
            repo.updateScheduledMessage(
              item.copy(
                status = ScheduleStatus.FAILED,
                isEnabled = item.repeatMode != RepeatMode.ONCE,
                lastRunAt = now,
              )
            )
            repo.insertLog(
              MessageLogEntity(
                scheduledMessageId = item.id,
                recipientName = item.recipientName,
                recipientPhone = item.recipientPhone,
                messageText = item.messageText,
                status = LogStatus.FAILED,
                detail = "SEND_SMS permission not granted",
                timestamp = now,
              )
            )
            return@launch
          }
          val smsManager: SmsManager? =
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
              appContext.getSystemService(SmsManager::class.java)
            } else {
              @Suppress("DEPRECATION")
              SmsManager.getDefault()
            }
          if (smsManager == null) {
            repo.updateScheduledMessage(
              item.copy(
                status = ScheduleStatus.FAILED,
                isEnabled = item.repeatMode != RepeatMode.ONCE,
                lastRunAt = now,
              )
            )
            repo.insertLog(
              MessageLogEntity(
                scheduledMessageId = item.id,
                recipientName = item.recipientName,
                recipientPhone = item.recipientPhone,
                messageText = item.messageText,
                status = LogStatus.FAILED,
                detail = "SMS service unavailable on this device",
                timestamp = now,
              )
            )
            return@launch
          }
          val destination = "+${item.recipientPhone.filter { it.isDigit() }}"
          val parts = smsManager.divideMessage(item.messageText)
          smsManager.sendMultipartTextMessage(destination, null, parts, null, null)
          if (item.repeatMode == RepeatMode.ONCE) {
            repo.updateScheduledMessage(
              item.copy(status = ScheduleStatus.SENT, isEnabled = false, lastRunAt = now)
            )
          }
          repo.insertLog(
            MessageLogEntity(
              scheduledMessageId = item.id,
              recipientName = item.recipientName,
              recipientPhone = item.recipientPhone,
              messageText = item.messageText,
              status = LogStatus.SMS_SENT,
              detail = "Scheduled SMS sent to $destination",
              timestamp = now,
            )
          )
          return@launch
        }

        if (item.channel == ForwardChannel.WEBHOOK) {
          val webUrl = item.targetWebhookUrl
          val webhookConfig = repo.getWebhookRequestConfig()
          val result =
            WebLinkSender.send(
              url = webUrl,
              event = "scheduled_message",
              sender = "SMS- Sender",
              message = item.messageText,
              rawBody = item.messageText,
              source = "schedule",
              recipientName = item.recipientName,
              timestampMillis = now,
              config = webhookConfig,
            )
          val queuedForRetry =
            if (!result.success && com.example.data.WebUrlUtils.isValid(webUrl)) {
              WebhookRetryScheduler.enqueueIfEnabled(
                context = appContext,
                repository = repo,
                targetName = item.recipientName,
                webhookUrl = webUrl,
                event = "scheduled_message",
                sender = "SMS- Sender",
                message = item.messageText,
                rawBody = item.messageText,
                source = "schedule",
                originalTimestampMillis = now,
                errorDetail = result.detail,
                scheduledMessageId = item.id,
              )
            } else {
              false
            }
          val logDetail =
            if (queuedForRetry) "${result.detail} (Auto-retry scheduled)"
            else result.detail
          if (item.repeatMode == RepeatMode.ONCE) {
            repo.updateScheduledMessage(
              item.copy(
                status = if (result.success) ScheduleStatus.SENT else ScheduleStatus.FAILED,
                isEnabled = false,
                lastRunAt = now,
              )
            )
          } else if (!result.success) {
            repo.updateScheduledMessage(item.copy(status = ScheduleStatus.FAILED, lastRunAt = now))
          }
          repo.insertLog(
            MessageLogEntity(
              scheduledMessageId = item.id,
              recipientName = "${item.recipientName} (Web Link)",
              recipientPhone = webUrl,
              messageText = item.messageText,
              status = if (result.success) LogStatus.WEBHOOK_SENT else LogStatus.FAILED,
              detail = logDetail,
              timestamp = now,
            )
          )
          return@launch
        }

        if (!MessagingChannelLauncher.isChannelAvailable(appContext, item.channel)) {
          repo.updateScheduledMessage(
            item.copy(
              status = ScheduleStatus.FAILED,
              isEnabled = item.repeatMode != RepeatMode.ONCE,
              lastRunAt = now,
            )
          )
          repo.insertLog(
            MessageLogEntity(
              scheduledMessageId = item.id,
              recipientName = item.recipientName,
              recipientPhone =
                when (item.channel) {
                  ForwardChannel.EMAIL -> item.targetEmail
                  ForwardChannel.WEBHOOK -> item.targetWebhookUrl
                  else -> item.recipientPhone
                },
              messageText = item.messageText,
              status = LogStatus.FAILED,
              detail = "${item.channel.name} is not installed on this device",
              timestamp = now,
            )
          )
          return@launch
        }

        val recipientHandle =
          item.recipientId?.let { id ->
            repo.recipients.first().firstOrNull { it.id == id }?.telegramHandle.orEmpty()
          }.orEmpty()

        val launchIntent =
          MessagingChannelLauncher.buildChannelIntent(
            context = appContext,
            channel = item.channel,
            phoneDigits = item.recipientPhone,
            messageText = item.messageText,
            email = item.targetEmail,
            telegramHandle = recipientHandle,
            emailSubject = "Message for ${item.recipientName}",
          )
        if (launchIntent == null) {
          repo.updateScheduledMessage(
            item.copy(
              status = ScheduleStatus.FAILED,
              isEnabled = item.repeatMode != RepeatMode.ONCE,
              lastRunAt = now,
            )
          )
          repo.insertLog(
            MessageLogEntity(
              scheduledMessageId = item.id,
              recipientName = item.recipientName,
              recipientPhone = item.recipientPhone,
              messageText = item.messageText,
              status = LogStatus.FAILED,
              detail = "Missing destination details for ${item.channel.name}",
              timestamp = now,
            )
          )
          return@launch
        }

        val resolvedPkg = MessagingChannelLauncher.resolveChannelPackage(appContext, item.channel)
        val accessibilityReady =
          item.autoTapEnabled &&
            MessagingChannelLauncher.supportsAccessibilityAutoTap(item.channel) &&
            WhatsAppLauncher.isAccessibilityServiceEnabled(appContext) &&
            resolvedPkg != null

        if (accessibilityReady && resolvedPkg != null) {
          val autoReturn = repo.autoReturnAfterSend.first()
          AutoSendStateManager.armAutoSendForPackage(
            context = appContext,
            scheduleId = item.id,
            recipientName = item.recipientName,
            recipientPhone = item.recipientPhone,
            messageText = item.messageText,
            targetPackage = resolvedPkg,
            channel = item.channel,
            autoReturnAfterSend = autoReturn,
          )
        }

        val launched = WhatsAppLauncher.launchChat(appContext, launchIntent)
        if (!launched || !accessibilityReady) {
          NotificationHelper.postSendActionNotification(
            context = appContext,
            notificationId = item.id.toInt(),
            recipientName = "${item.recipientName} • ${item.channel.name}",
            messagePreview = item.messageText,
            whatsAppIntent = launchIntent,
          )
        }

        if (!accessibilityReady) {
          if (item.repeatMode == RepeatMode.ONCE) {
            repo.updateScheduledMessage(
              item.copy(
                status = if (launched) ScheduleStatus.SENT else ScheduleStatus.PENDING,
                isEnabled = false,
                lastRunAt = now,
              )
            )
          }
          repo.insertLog(
            MessageLogEntity(
              scheduledMessageId = item.id,
              recipientName = item.recipientName,
              recipientPhone =
                if (item.channel == ForwardChannel.EMAIL) item.targetEmail else item.recipientPhone,
              messageText = item.messageText,
              status =
                if (!launched) LogStatus.TRIGGERED
                else if (
                  item.channel == ForwardChannel.WHATSAPP ||
                    item.channel == ForwardChannel.WHATSAPP_BUSINESS
                ) {
                  LogStatus.OPENED_CHAT
                } else {
                  LogStatus.CHANNEL_SENT
                },
              detail =
                if (launched) "Opened ${item.channel.name} (tap Send to confirm)"
                else "Notification posted (tap to open ${item.channel.name})",
              timestamp = now,
            )
          )
        }
      } catch (_: Exception) {
      } finally {
        pendingResult.finish()
      }
    }
  }
}
