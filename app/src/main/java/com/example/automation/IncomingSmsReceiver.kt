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

        for ((sender, aggregated) in groupedBySender) {
          val fullBody = aggregated.body.toString()
          val matched =
            enabledRules.filter { rule ->
              SmsForwarder.matchesRule(rule, sender, fullBody, simSlotIndex)
            }

          val contentKey =
            SmsForwarder.buildContentKey(sender, fullBody, aggregated.timestampMillis)
          val initialStatus =
            when {
              !isSimMonitored -> SmsSendStatus.NOT_SENT
              matched.isEmpty() -> SmsSendStatus.NO_MATCHING_RULE
              else -> SmsSendStatus.PENDING
            }
          val initialDetail =
            when {
              !isSimMonitored ->
                if (simSlotIndex in 1..2) "SIM $simSlotIndex monitoring is turned off in Settings"
                else "All SIM monitoring is turned off in Settings"
              matched.isEmpty() -> "No active forward setting matched"
              else -> "Processing forward setting"
            }

          val firstRule = matched.firstOrNull()
          val initialTargetName =
            when {
              firstRule == null -> ""
              firstRule.groupId != null -> firstRule.groupName.ifBlank { firstRule.targetName }
              else -> firstRule.targetName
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
                targetPhone = firstRule?.targetPhone.orEmpty(),
                sendStatus = initialStatus,
                statusDetail = initialDetail,
                updatedAt = System.currentTimeMillis(),
              )
            )

          if (matched.isNotEmpty()) {
            SmsForwarder.forwardIncomingSms(
              context = appContext,
              repository = repository,
              sender = sender,
              body = fullBody,
              matchingRules = matched,
              incomingSmsId = if (insertedId > 0L) insertedId else 0L,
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
