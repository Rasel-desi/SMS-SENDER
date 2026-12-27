package com.example.automation

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.provider.Telephony
import com.example.BartaAutoApplication
import com.example.data.IncomingSmsEntity
import com.example.data.SmsSendStatus
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

class IncomingSmsReceiver : BroadcastReceiver() {
  override fun onReceive(context: Context, intent: Intent) {
    if (intent.action != Telephony.Sms.Intents.SMS_RECEIVED_ACTION) return

    val messages = Telephony.Sms.Intents.getMessagesFromIntent(intent)
    if (messages.isNullOrEmpty()) return

    data class AggregatedSms(
      val sender: String,
      val body: StringBuilder,
      val timestampMillis: Long,
    )

    // Group multi-part SMS segments by originating sender address
    val groupedBySender = linkedMapOf<String, AggregatedSms>()
    for (sms in messages) {
      val sender = sms.displayOriginatingAddress ?: sms.originatingAddress ?: "Unknown"
      val body = sms.displayMessageBody ?: sms.messageBody ?: ""
      val timestamp = sms.timestampMillis.takeIf { it > 0L } ?: System.currentTimeMillis()
      val existing = groupedBySender[sender]
      if (existing == null) {
        groupedBySender[sender] = AggregatedSms(sender, StringBuilder(body), timestamp)
      } else {
        existing.body.append(body)
      }
    }

    val appContext = context.applicationContext ?: context
    val simSlotIndex = SimSlotResolver.resolveSimSlotFromIntent(appContext, intent)
    val pendingResult = goAsync()
    CoroutineScope(Dispatchers.IO).launch {
      try {
        val repository = BartaAutoApplication.repositoryFor(appContext)
        val monitorSim1 = repository.monitorSim1.first()
        val monitorSim2 = repository.monitorSim2.first()
        val isSimMonitored = SimSlotResolver.isSimMonitored(simSlotIndex, monitorSim1, monitorSim2)
        val enabledRules =
          if (isSimMonitored) repository.getAllEnabledSmsForwardRules() else emptyList()
        val enabledProfiles =
          if (isSimMonitored) repository.getAllEnabledExtensionProfiles() else emptyList()
        val enabledWebhooks =
          if (isSimMonitored) repository.getAllEnabledWebhookEndpoints() else emptyList()

        for ((sender, aggregated) in groupedBySender) {
          val fullBody = aggregated.body.toString()
          val matched =
            enabledRules.filter { rule ->
              SmsForwarder.matchesRule(rule, sender, fullBody, simSlotIndex)
            }
          val matchedProfiles =
            SmsForwarder.selectMatchingExtensionProfiles(
              profiles = enabledProfiles,
              sender = sender,
              body = fullBody,
              simSlotIndex = simSlotIndex,
            )
          val matchedWebhooks =
            enabledWebhooks.filter { endpoint ->
              SmsForwarder.matchesWebhookEndpoint(endpoint, sender, fullBody, simSlotIndex)
            }
          val hasAnyMatch =
            matched.isNotEmpty() || matchedProfiles.isNotEmpty() || matchedWebhooks.isNotEmpty()

          val contentKey =
            SmsForwarder.buildContentKey(sender, fullBody, aggregated.timestampMillis)
          val initialStatus =
            when {
              !isSimMonitored -> SmsSendStatus.NOT_SENT
              !hasAnyMatch -> SmsSendStatus.NO_MATCHING_RULE
              else -> SmsSendStatus.PENDING
            }
          val initialDetail =
            when {
              !isSimMonitored ->
                if (simSlotIndex in 1..2) "SIM $simSlotIndex monitoring is turned off in Settings"
                else "All SIM monitoring is turned off in Settings"
              !hasAnyMatch -> "No active forward setting matched"
              matchedWebhooks.isNotEmpty() && matched.isEmpty() && matchedProfiles.isEmpty() ->
                "Forwarding SMS to webhook endpoint"
              matchedProfiles.isNotEmpty() && matched.isEmpty() -> "Routing OTP to extension profile"
              else -> "Processing forward setting"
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
                sender = sender,
                body = fullBody,
                receivedAt = aggregated.timestampMillis,
                simSlotIndex = simSlotIndex,
                targetName = initialTargetName,
                targetPhone = firstRule?.targetPhone?.ifBlank { firstWebhook?.url.orEmpty() }.orEmpty(),
                sendStatus = initialStatus,
                statusDetail = initialDetail,
                updatedAt = System.currentTimeMillis(),
              )
            )
          val smsId = if (insertedId > 0L) insertedId else 0L

          if (matchedWebhooks.isNotEmpty()) {
            SmsForwarder.forwardToWebhookEndpoints(
              context = appContext,
              repository = repository,
              sender = sender,
              body = fullBody,
              matchingEndpoints = matchedWebhooks,
              incomingSmsId = smsId,
              simSlotIndex = simSlotIndex,
              updateIncomingSmsStatus = matched.isEmpty() && matchedProfiles.isEmpty(),
            )
          }

          if (matchedProfiles.isNotEmpty()) {
            SmsForwarder.forwardToExtensionProfiles(
              context = appContext,
              repository = repository,
              sender = sender,
              body = fullBody,
              matchingProfiles = matchedProfiles,
              incomingSmsId = smsId,
              simSlotIndex = simSlotIndex,
              updateIncomingSmsStatus = matched.isEmpty(),
            )
          }

          if (matched.isNotEmpty()) {
            SmsForwarder.forwardIncomingSms(
              context = appContext,
              repository = repository,
              sender = sender,
              body = fullBody,
              matchingRules = matched,
              incomingSmsId = smsId,
              simSlotIndex = simSlotIndex,
            )
          }
        }
      } catch (_: Exception) {
      } finally {
        pendingResult.finish()
      }
    }
  }
}
