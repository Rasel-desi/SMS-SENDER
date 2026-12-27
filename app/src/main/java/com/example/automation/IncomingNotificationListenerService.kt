package com.example.automation

import android.app.Notification
import android.app.Person
import android.os.Build
import android.os.Bundle
import android.service.notification.NotificationListenerService
import android.service.notification.StatusBarNotification
import com.example.BartaAutoApplication
import com.example.data.IncomingSmsEntity
import com.example.data.SmsSendStatus
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

class IncomingNotificationListenerService : NotificationListenerService() {
  private val serviceScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
  private val recentHandledKeys = object : LinkedHashMap<String, Long>(64, 0.75f, true) {
    override fun removeEldestEntry(eldest: MutableMap.MutableEntry<String, Long>?): Boolean =
      size > 60
  }

  override fun onNotificationPosted(sbn: StatusBarNotification?) {
    if (sbn == null) return
    val notification = sbn.notification ?: return
    val pkg = sbn.packageName ?: return

    if (WhatsAppNotificationParser.sourceSlotForPackage(pkg) == null) return
    if ((notification.flags and Notification.FLAG_ONGOING_EVENT) != 0) return
    if ((notification.flags and Notification.FLAG_FOREGROUND_SERVICE) != 0) return
    if ((notification.flags and Notification.FLAG_GROUP_SUMMARY) != 0) return

    val extras = notification.extras ?: return
    val title = extras.getCharSequence(Notification.EXTRA_TITLE)?.toString()
    val text = extras.getCharSequence(Notification.EXTRA_TEXT)?.toString()
    val bigText = extras.getCharSequence(Notification.EXTRA_BIG_TEXT)?.toString()
    val conversationTitle =
      extras.getCharSequence(Notification.EXTRA_CONVERSATION_TITLE)?.toString()

    var lastMsgSender: String? = null
    var lastMsgText: String? = null
    @Suppress("DEPRECATION")
    val messageBundles = extras.getParcelableArray(Notification.EXTRA_MESSAGES)
    val lastBundle = messageBundles?.lastOrNull() as? Bundle
    if (lastBundle != null) {
      lastMsgText = lastBundle.getCharSequence("text")?.toString()
      lastMsgSender =
        lastBundle.getCharSequence("sender")?.toString()
          ?: if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
            @Suppress("DEPRECATION")
            (lastBundle.getParcelable("sender_person") as? Person)?.name?.toString()
          } else {
            null
          }
    }

    val parsed =
      WhatsAppNotificationParser.parseRawMessage(
        packageName = pkg,
        title = title,
        text = text,
        bigText = bigText,
        conversationTitle = conversationTitle,
        lastMessageSender = lastMsgSender,
        lastMessageText = lastMsgText,
      ) ?: return

    val appContext = applicationContext ?: this
    if (AutoSendStateManager.isRecentForwardedEcho(appContext, parsed.body)) return

    val now = System.currentTimeMillis()
    val dedupKey = "$pkg|${parsed.sender}|${parsed.body}"
    synchronized(recentHandledKeys) {
      val prevTime = recentHandledKeys[dedupKey]
      if (prevTime != null && now - prevTime < 15_000L) {
        return
      }
      recentHandledKeys[dedupKey] = now
    }

    val receivedAt = sbn.postTime.takeIf { it > 0L } ?: now
    serviceScope.launch {
      try {
        val repository = BartaAutoApplication.repositoryFor(appContext)
        val monitorWhatsApp = repository.monitorWhatsApp.first()
        if (!monitorWhatsApp) return@launch

        val enabledRules = repository.getAllEnabledSmsForwardRules()
        val enabledProfiles = repository.getAllEnabledExtensionProfiles()
        val enabledWebhooks = repository.getAllEnabledWebhookEndpoints()
        val matched =
          enabledRules.filter { rule ->
            SmsForwarder.matchesRule(rule, parsed.sender, parsed.body, parsed.sourceSlot)
          }
        val matchedProfiles =
          SmsForwarder.selectMatchingExtensionProfiles(
            profiles = enabledProfiles,
            sender = parsed.sender,
            body = parsed.body,
            simSlotIndex = parsed.sourceSlot,
          )
        val matchedWebhooks =
          enabledWebhooks.filter { endpoint ->
            SmsForwarder.matchesWebhookEndpoint(endpoint, parsed.sender, parsed.body, parsed.sourceSlot)
          }
        val hasAnyMatch =
          matched.isNotEmpty() || matchedProfiles.isNotEmpty() || matchedWebhooks.isNotEmpty()

        val contentKey =
          "WA_${SmsForwarder.buildContentKey(parsed.sender, parsed.body, receivedAt)}"
        val initialStatus =
          if (!hasAnyMatch) SmsSendStatus.NO_MATCHING_RULE else SmsSendStatus.PENDING
        val initialDetail =
          when {
            !hasAnyMatch -> "No active WhatsApp forward setting matched"
            matchedWebhooks.isNotEmpty() && matched.isEmpty() && matchedProfiles.isEmpty() ->
              "Forwarding WhatsApp message to webhook endpoint"
            matchedProfiles.isNotEmpty() && matched.isEmpty() ->
              "Routing WhatsApp OTP to extension profile"
            else -> "Processing WhatsApp forward setting"
          }

        val firstRule = matched.firstOrNull()
        val firstProfile = matchedProfiles.firstOrNull()
        val firstWebhook = matchedWebhooks.firstOrNull()
        val initialTargetName =
          when {
            firstRule != null ->
              if (firstRule.groupId != null) firstRule.groupName.ifBlank { firstRule.targetName }
              else firstRule.targetName
            firstProfile != null -> "${firstProfile.profileName} [${firstProfile.pairingCode}]"
            firstWebhook != null -> firstWebhook.name
            else -> ""
          }

        val insertedId =
          repository.insertIncomingSmsIgnore(
            IncomingSmsEntity(
              smsContentKey = contentKey,
              sender = parsed.sender,
              body = parsed.body,
              receivedAt = receivedAt,
              simSlotIndex = parsed.sourceSlot,
              targetName = initialTargetName,
              targetPhone = firstRule?.targetPhone?.ifBlank { firstWebhook?.url.orEmpty() }.orEmpty(),
              sendStatus = initialStatus,
              statusDetail = initialDetail,
              updatedAt = System.currentTimeMillis(),
            )
          )

        if (insertedId > 0L) {
          if (matchedWebhooks.isNotEmpty()) {
            SmsForwarder.forwardToWebhookEndpoints(
              context = appContext,
              repository = repository,
              sender = parsed.sender,
              body = parsed.body,
              matchingEndpoints = matchedWebhooks,
              incomingSmsId = insertedId,
              simSlotIndex = parsed.sourceSlot,
              updateIncomingSmsStatus = matched.isEmpty() && matchedProfiles.isEmpty(),
            )
          }
          if (matchedProfiles.isNotEmpty()) {
            SmsForwarder.forwardToExtensionProfiles(
              context = appContext,
              repository = repository,
              sender = parsed.sender,
              body = parsed.body,
              matchingProfiles = matchedProfiles,
              incomingSmsId = insertedId,
              simSlotIndex = parsed.sourceSlot,
              updateIncomingSmsStatus = matched.isEmpty(),
            )
          }
          if (matched.isNotEmpty()) {
            SmsForwarder.forwardIncomingSms(
              context = appContext,
              repository = repository,
              sender = parsed.sender,
              body = parsed.body,
              matchingRules = matched,
              incomingSmsId = insertedId,
              simSlotIndex = parsed.sourceSlot,
            )
          }
        }
      } catch (_: Exception) {}
    }
  }

  override fun onDestroy() {
    serviceScope.cancel()
    super.onDestroy()
  }
}
