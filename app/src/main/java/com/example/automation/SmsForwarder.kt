package com.example.automation

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.os.Build
import android.provider.Telephony
import android.telephony.SmsManager
import androidx.core.content.ContextCompat
import com.example.data.AutoMessageRepository
import com.example.data.ContactGroupEntity
import com.example.data.ExtensionProfileEntity
import com.example.data.ForwardChannel
import com.example.data.IncomingSmsEntity
import com.example.data.LogStatus
import com.example.data.MessageLogEntity
import com.example.data.PairingNumberUtils
import com.example.data.RecipientEntity
import com.example.data.SimSlotFilter
import com.example.data.SmsForwardRuleEntity
import com.example.data.SmsSendStatus
import com.example.data.WebUrlUtils
import com.example.data.WebhookEndpointEntity
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.withContext

data class ResolvedForwardTarget(
  val recipientName: String,
  val whatsAppPhone: String = "",
  val smsPhone: String = "",
  val imoPhone: String = "",
  val telegramPhone: String = "",
  val messengerTarget: String = "",
  val viberPhone: String = "",
  val targetEmail: String = "",
  val targetWebhookUrl: String = "",
  val telegramHandle: String = "",
  val fallbackPhone: String = "",
) {
  fun destinationForChannel(channel: ForwardChannel): String =
    when (channel) {
      ForwardChannel.WHATSAPP,
      ForwardChannel.WHATSAPP_BUSINESS -> whatsAppPhone.ifBlank { fallbackPhone }
      ForwardChannel.SMS -> smsPhone.ifBlank { fallbackPhone }
      ForwardChannel.IMO -> imoPhone.ifBlank { fallbackPhone }
      ForwardChannel.TELEGRAM ->
        telegramHandle.ifBlank { telegramPhone.ifBlank { fallbackPhone } }
      ForwardChannel.MESSENGER -> messengerTarget.ifBlank { fallbackPhone }
      ForwardChannel.VIBER -> viberPhone.ifBlank { fallbackPhone }
      ForwardChannel.EMAIL -> targetEmail
      ForwardChannel.WEBHOOK -> targetWebhookUrl
    }

  fun phoneForChannel(channel: ForwardChannel): String =
    when (channel) {
      ForwardChannel.WHATSAPP,
      ForwardChannel.WHATSAPP_BUSINESS -> whatsAppPhone.ifBlank { fallbackPhone }
      ForwardChannel.SMS -> smsPhone.ifBlank { fallbackPhone }
      ForwardChannel.IMO -> imoPhone.ifBlank { fallbackPhone }
      ForwardChannel.TELEGRAM -> telegramPhone.ifBlank { fallbackPhone }
      ForwardChannel.MESSENGER -> messengerTarget.ifBlank { fallbackPhone }
      ForwardChannel.VIBER -> viberPhone.ifBlank { fallbackPhone }
      ForwardChannel.EMAIL,
      ForwardChannel.WEBHOOK -> ""
    }
}

object SmsForwarder {
  fun hasReceiveSmsPermission(context: Context): Boolean =
    ContextCompat.checkSelfPermission(context, Manifest.permission.RECEIVE_SMS) ==
      PackageManager.PERMISSION_GRANTED

  fun hasReadSmsPermission(context: Context): Boolean =
    ContextCompat.checkSelfPermission(context, Manifest.permission.READ_SMS) ==
      PackageManager.PERMISSION_GRANTED

  fun hasIncomingSmsPermissions(context: Context): Boolean =
    hasReceiveSmsPermission(context) && hasReadSmsPermission(context)

  fun hasSendSmsPermission(context: Context): Boolean =
    ContextCompat.checkSelfPermission(context, Manifest.permission.SEND_SMS) ==
      PackageManager.PERMISSION_GRANTED

  fun buildContentKey(sender: String, body: String, timestampMillis: Long): String {
    val bucket = timestampMillis / 10_000L
    return "${sender.trim()}_${bucket}_${body.hashCode()}"
  }

  fun countReadyMembers(
    members: List<RecipientEntity>,
    channelOverride: ForwardChannel?,
  ): Int =
    members.count { member ->
      val channel = channelOverride ?: member.preferredPlatform
      when (channel) {
        ForwardChannel.EMAIL ->
          member.email.trim().let { it.contains("@") && it.contains(".") }
        ForwardChannel.WEBHOOK -> WebUrlUtils.isValid(member.webhookUrl)
        ForwardChannel.TELEGRAM ->
          member.telegramHandle.isNotBlank() ||
            member.phoneDigits.filter { it.isDigit() }.length >= 6
        ForwardChannel.MESSENGER ->
          member.messengerTarget.trim().length >= 3 ||
            member.phoneDigits.filter { it.isDigit() }.length >= 6
        else -> member.phoneDigits.filter { it.isDigit() }.length >= 6
      }
    }

  private suspend fun waitForTicketCompletion(context: Context, maxWaitMs: Long = 5_500L) {
    val start = System.currentTimeMillis()
    while (AutoSendStateManager.getActiveTicket(context) != null &&
      System.currentTimeMillis() - start < maxWaitMs
    ) {
      delay(250L)
    }
    // Allow Accessibility autoReturn (900ms + 350ms) to complete before arming the next target
    delay(1_400L)
  }

  fun resolveTargetsForRule(
    rule: SmsForwardRuleEntity,
    groupMembers: List<RecipientEntity> = emptyList(),
  ): List<ResolvedForwardTarget> {
    if (rule.groupId != null) {
      return groupMembers.map { member ->
        ResolvedForwardTarget(
          recipientName = member.displayName,
          whatsAppPhone = member.phoneDigits,
          smsPhone = member.phoneDigits,
          imoPhone = member.phoneDigits,
          telegramPhone = member.phoneDigits,
          messengerTarget = member.messengerTarget.ifBlank { member.phoneDigits },
          viberPhone = member.phoneDigits,
          targetEmail = member.email,
          targetWebhookUrl = member.webhookUrl,
          telegramHandle = member.telegramHandle,
          fallbackPhone = member.phoneDigits,
        )
      }
    }
    return listOf(
      ResolvedForwardTarget(
        recipientName = rule.targetName,
        whatsAppPhone = rule.whatsAppPhone,
        smsPhone = rule.smsPhone,
        imoPhone = rule.imoPhone,
        telegramPhone = rule.telegramPhone,
        messengerTarget = rule.messengerTarget,
        viberPhone = rule.viberPhone,
        targetEmail = rule.targetEmail,
        targetWebhookUrl = rule.targetWebhookUrl,
        telegramHandle = rule.telegramHandle,
        fallbackPhone = rule.targetPhone,
      )
    )
  }

  suspend fun syncDeviceInboxSms(context: Context, repository: AutoMessageRepository, limit: Int = 50) =
    withContext(Dispatchers.IO) {
      if (!hasReadSmsPermission(context)) return@withContext
      val imported = mutableListOf<IncomingSmsEntity>()
      try {
        context.contentResolver
          .query(
            Telephony.Sms.Inbox.CONTENT_URI,
            arrayOf(
              Telephony.Sms.ADDRESS,
              Telephony.Sms.BODY,
              Telephony.Sms.DATE,
              Telephony.Sms.SUBSCRIPTION_ID,
            ),
            null,
            null,
            "${Telephony.Sms.DATE} DESC",
          )
          ?.use { cursor ->
            val addrIdx = cursor.getColumnIndex(Telephony.Sms.ADDRESS)
            val bodyIdx = cursor.getColumnIndex(Telephony.Sms.BODY)
            val dateIdx = cursor.getColumnIndex(Telephony.Sms.DATE)
            val subIdx = cursor.getColumnIndex(Telephony.Sms.SUBSCRIPTION_ID)
            var count = 0
            while (cursor.moveToNext() && count < limit) {
              val sender = if (addrIdx >= 0) cursor.getString(addrIdx) ?: "Unknown" else "Unknown"
              val body = if (bodyIdx >= 0) cursor.getString(bodyIdx) ?: "" else ""
              val date = if (dateIdx >= 0) cursor.getLong(dateIdx) else System.currentTimeMillis()
              val subId = if (subIdx >= 0) cursor.getInt(subIdx) else -1
              val simSlot = SimSlotResolver.resolveSimSlotFromSubscriptionId(context, subId)
              if (body.isNotBlank()) {
                imported.add(
                  IncomingSmsEntity(
                    smsContentKey = buildContentKey(sender, body, date),
                    sender = sender,
                    body = body,
                    receivedAt = date,
                    simSlotIndex = simSlot,
                    sendStatus = SmsSendStatus.NOT_SENT,
                    statusDetail = "Synced from device SMS inbox",
                    updatedAt = date,
                  )
                )
                count++
              }
            }
          }
      } catch (e: kotlinx.coroutines.CancellationException) {
        throw e
      } catch (_: Exception) {
        return@withContext
      }
      if (imported.isNotEmpty()) {
        try {
          repository.insertIncomingSmsAllIgnore(imported)
        } catch (e: kotlinx.coroutines.CancellationException) {
          throw e
        } catch (_: Exception) {}
      }
    }

  fun matchesRule(
    rule: SmsForwardRuleEntity,
    sender: String,
    body: String,
    simSlotIndex: Int = 0,
  ): Boolean {
    if (!rule.isEnabled) return false

    when (rule.simSlotFilter) {
      SimSlotFilter.ALL -> if (SimSlotResolver.isWhatsAppSource(simSlotIndex)) return false
      SimSlotFilter.SIM_1 -> if (simSlotIndex != 1) return false
      SimSlotFilter.SIM_2 -> if (simSlotIndex != 2) return false
      SimSlotFilter.WHATSAPP -> if (!SimSlotResolver.isWhatsAppSource(simSlotIndex)) return false
    }

    val senderFilter = rule.senderFilter.trim()
    if (senderFilter.isNotEmpty()) {
      val tokens = senderFilter.split(",").map { it.trim() }.filter { it.isNotEmpty() }
      val cleanSender = sender.filter { it.isLetterOrDigit() }.lowercase()
      val matchedSender =
        tokens.any { token ->
          val cleanToken = token.filter { it.isLetterOrDigit() }.lowercase()
          sender.contains(token, ignoreCase = true) ||
            (cleanToken.isNotEmpty() && cleanSender.contains(cleanToken))
        }
      if (!matchedSender) return false
    }

    val keywordFilter = rule.keywordFilter.trim()
    if (keywordFilter.isNotEmpty()) {
      val keywords = keywordFilter.split(",").map { it.trim() }.filter { it.isNotEmpty() }
      val matchedKeyword = keywords.any { kw -> body.contains(kw, ignoreCase = true) }
      if (!matchedKeyword) return false
    }

    return true
  }

  fun matchesExtensionProfile(
    profile: ExtensionProfileEntity,
    sender: String,
    body: String,
    simSlotIndex: Int = 0,
  ): Boolean {
    if (!profile.isEnabled) return false
    if (profile.pairingCode.isBlank()) return false

    when (profile.simSlotFilter) {
      SimSlotFilter.ALL -> if (SimSlotResolver.isWhatsAppSource(simSlotIndex)) return false
      SimSlotFilter.SIM_1 -> if (simSlotIndex != 1) return false
      SimSlotFilter.SIM_2 -> if (simSlotIndex != 2) return false
      SimSlotFilter.WHATSAPP -> if (!SimSlotResolver.isWhatsAppSource(simSlotIndex)) return false
    }

    if (profile.onlyOtpMessages && WebLinkSender.extractOtpCode(body).isBlank()) {
      return false
    }

    val senderFilter = profile.senderFilter.trim()
    if (senderFilter.isNotEmpty()) {
      val tokens = senderFilter.split(",").map { it.trim() }.filter { it.isNotEmpty() }
      val cleanSender = sender.filter { it.isLetterOrDigit() }.lowercase()
      val matchedSender =
        tokens.any { token ->
          val cleanToken = token.filter { it.isLetterOrDigit() }.lowercase()
          sender.contains(token, ignoreCase = true) ||
            (cleanToken.isNotEmpty() && cleanSender.contains(cleanToken))
        }
      if (!matchedSender) return false
    }

    val keywordFilter = profile.keywordFilter.trim()
    if (keywordFilter.isNotEmpty()) {
      val keywords = keywordFilter.split(",").map { it.trim() }.filter { it.isNotEmpty() }
      val matchedKeyword = keywords.any { kw -> body.contains(kw, ignoreCase = true) }
      if (!matchedKeyword) return false
    }

    return true
  }

  fun profileSpecificityScore(profile: ExtensionProfileEntity): Int {
    var score = 0
    if (profile.keywordFilter.isNotBlank()) score += 4
    if (profile.senderFilter.isNotBlank()) score += 2
    if (profile.simSlotFilter != SimSlotFilter.ALL) score += 1
    return score
  }

  fun selectMatchingExtensionProfiles(
    profiles: List<ExtensionProfileEntity>,
    sender: String,
    body: String,
    simSlotIndex: Int = 0,
  ): List<ExtensionProfileEntity> {
    val candidates =
      profiles.filter { profile -> matchesExtensionProfile(profile, sender, body, simSlotIndex) }
    if (candidates.size <= 1) return candidates
    val maxScore = candidates.maxOf { profileSpecificityScore(it) }
    return candidates.filter { profileSpecificityScore(it) == maxScore }
  }

  fun resolveProfileWebhookUrl(
    profile: ExtensionProfileEntity,
    defaultServerUrl: String,
  ): String {
    val rawUrl = profile.webhookUrl.trim().ifBlank { defaultServerUrl.trim() }
    return WebLinkSender.resolveTargetUrl(
      rawUrl = rawUrl,
      pairingCode = profile.pairingCode,
      profileName = profile.profileName,
    )
  }

  fun matchesWebhookEndpoint(
    endpoint: WebhookEndpointEntity,
    sender: String,
    body: String,
    simSlotIndex: Int = 0,
  ): Boolean {
    if (!endpoint.isEnabled) return false
    val resolvedForValidation =
      WebLinkSender.resolveTargetUrl(
        rawUrl = endpoint.url,
        pairingCode = if (endpoint.pairingEnabled) endpoint.pairingNumber else "",
        profileName = endpoint.name,
      )
    if (!WebUrlUtils.isValid(resolvedForValidation)) return false

    when (endpoint.simSlotFilter) {
      SimSlotFilter.ALL -> if (SimSlotResolver.isWhatsAppSource(simSlotIndex)) return false
      SimSlotFilter.SIM_1 -> if (simSlotIndex != 1) return false
      SimSlotFilter.SIM_2 -> if (simSlotIndex != 2) return false
      SimSlotFilter.WHATSAPP -> if (!SimSlotResolver.isWhatsAppSource(simSlotIndex)) return false
    }

    if (endpoint.onlyOtpMessages && WebLinkSender.extractOtpCode(body).isBlank()) {
      return false
    }

    val senderFilter = endpoint.senderFilter.trim()
    if (senderFilter.isNotEmpty()) {
      val tokens = senderFilter.split(",").map { it.trim() }.filter { it.isNotEmpty() }
      val cleanSender = sender.filter { it.isLetterOrDigit() }.lowercase()
      val matchedSender =
        tokens.any { token ->
          val cleanToken = token.filter { it.isLetterOrDigit() }.lowercase()
          sender.contains(token, ignoreCase = true) ||
            (cleanToken.isNotEmpty() && cleanSender.contains(cleanToken))
        }
      if (!matchedSender) return false
    }

    val keywordFilter = endpoint.keywordFilter.trim()
    if (keywordFilter.isNotEmpty()) {
      val keywords = keywordFilter.split(",").map { it.trim() }.filter { it.isNotEmpty() }
      val matchedKeyword = keywords.any { kw -> body.contains(kw, ignoreCase = true) }
      if (!matchedKeyword) return false
    }

    return true
  }

  suspend fun forwardToWebhookEndpoints(
    context: Context,
    repository: AutoMessageRepository,
    sender: String,
    body: String,
    matchingEndpoints: List<WebhookEndpointEntity>,
    incomingSmsId: Long = 0L,
    simSlotIndex: Int = 0,
    updateIncomingSmsStatus: Boolean = true,
  ): Pair<Int, Int> {
    if (matchingEndpoints.isEmpty()) return 0 to 0
    val globalConfig = repository.getWebhookRequestConfig()
    val sourceType =
      if (SimSlotResolver.isWhatsAppSource(simSlotIndex)) "whatsapp" else "sms"
    val now = System.currentTimeMillis()
    var sentCount = 0
    var failedCount = 0
    val errors = mutableListOf<String>()

    matchingEndpoints.forEachIndexed { idx, endpoint ->
      val explicitPairing =
        if (endpoint.pairingEnabled) PairingNumberUtils.sanitize(endpoint.pairingNumber) else ""
      val effectivePairing =
        WebLinkSender.resolveEffectivePairingCode(
          explicitPairingCode = explicitPairing,
          config = globalConfig,
        )
      val normalizedUrl =
        WebLinkSender.resolveTargetUrl(
          rawUrl = endpoint.url,
          pairingCode = effectivePairing,
          profileName = endpoint.name,
        )
      val effectiveConfig =
        WebLinkSender.mergeRequestConfig(
          globalConfig = globalConfig,
          extraHeadersRaw = endpoint.customHeadersRaw,
          customJsonTemplate = endpoint.customJsonTemplate,
          useGlobalHeaders = endpoint.useGlobalHeaders,
        )
      val baseName = endpoint.name.ifBlank { normalizedUrl }
      val targetLabel =
        if (effectivePairing.isNotBlank()) "$baseName [$effectivePairing]" else baseName
      val eventName =
        if (effectivePairing.isNotBlank()) "webhook_otp_pairing" else "webhook_sms_forward"
      val result =
        WebLinkSender.send(
          url = normalizedUrl,
          event = eventName,
          sender = sender,
          message = body,
          rawBody = body,
          simSlot = simSlotIndex,
          source = sourceType,
          recipientName = targetLabel,
          ruleName = endpoint.name,
          pairingCode = effectivePairing,
          profileName = endpoint.name,
          timestampMillis = now + idx,
          config = effectiveConfig,
        )

      val queued =
        if (!result.success) {
          WebhookRetryScheduler.enqueueIfEnabled(
            context = context,
            repository = repository,
            targetName = targetLabel,
            webhookUrl = normalizedUrl,
            event = eventName,
            sender = sender,
            message = body,
            rawBody = body,
            simSlot = simSlotIndex,
            source = sourceType,
            ruleName = endpoint.name,
            originalTimestampMillis = now + idx,
            errorDetail = result.detail,
            incomingSmsId = incomingSmsId,
            pairingCode = effectivePairing,
            profileName = endpoint.name,
            extraHeadersRaw = endpoint.customHeadersRaw,
            customJsonTemplate = endpoint.customJsonTemplate,
          )
        } else {
          false
        }

      val detailText =
        if (result.success) result.detail
        else if (queued) "${result.detail} (Auto-retry scheduled)"
        else result.detail

      repository.recordWebhookEndpointDelivery(
        id = endpoint.id,
        statusCode = result.statusCode,
        statusDetail = detailText,
        incrementCount = result.success,
        timestamp = now + idx,
      )

      repository.insertLog(
        MessageLogEntity(
          recipientName = "$targetLabel (Webhook)",
          recipientPhone = normalizedUrl,
          messageText = body,
          status = if (result.success) LogStatus.WEBHOOK_SENT else LogStatus.FAILED,
          detail = detailText,
          timestamp = now + idx,
        )
      )

      if (result.success) {
        sentCount++
      } else {
        failedCount++
        errors += "$targetLabel: $detailText"
      }
    }

    if (updateIncomingSmsStatus && incomingSmsId > 0L) {
      val firstEndpoint = matchingEndpoints.first()
      val status = if (sentCount > 0) SmsSendStatus.SENT_WEBHOOK else SmsSendStatus.FAILED
      val detail =
        if (sentCount > 0) {
          if (matchingEndpoints.size == 1) "POST sent to ${firstEndpoint.name}"
          else "POST sent to $sentCount/${matchingEndpoints.size} webhook endpoints"
        } else {
          errors.joinToString("; ")
        }
      repository.updateIncomingSmsStatus(
        id = incomingSmsId,
        status = status,
        detail = detail,
        targetName = firstEndpoint.name,
        targetPhone = WebUrlUtils.normalize(firstEndpoint.url),
        updatedAt = now,
      )
    }

    return sentCount to failedCount
  }

  suspend fun forwardToExtensionProfiles(
    context: Context,
    repository: AutoMessageRepository,
    sender: String,
    body: String,
    matchingProfiles: List<ExtensionProfileEntity>,
    incomingSmsId: Long = 0L,
    simSlotIndex: Int = 0,
    updateIncomingSmsStatus: Boolean = true,
  ): Pair<Int, Int> {
    if (matchingProfiles.isEmpty()) return 0 to 0
    val defaultServerUrl = repository.getDefaultExtensionWebhookUrl()
    val sourceType =
      if (SimSlotResolver.isWhatsAppSource(simSlotIndex)) "whatsapp" else "sms"
    val now = System.currentTimeMillis()
    var sentCount = 0
    var failedCount = 0
    val errors = mutableListOf<String>()

    matchingProfiles.forEachIndexed { idx, profile ->
      val rawUrl = profile.webhookUrl.trim().ifBlank { defaultServerUrl.trim() }
      val targetLabel = "${profile.profileName} [${profile.pairingCode.trim()}]"
      val res =
        forwardOverWebhook(
          context = context,
          repository = repository,
          targetName = targetLabel,
          webhookUrl = rawUrl,
          event = "extension_otp",
          sender = sender,
          formattedText = body,
          rawBody = body,
          simSlot = simSlotIndex,
          source = sourceType,
          ruleName = profile.profileName,
          timestamp = now + idx,
          incomingSmsId = if (updateIncomingSmsStatus) incomingSmsId else 0L,
          pairingCode = profile.pairingCode,
          profileName = profile.profileName,
        )
      if (res.first) {
        sentCount++
        repository.markExtensionProfileForwarded(profile.id, now + idx)
      } else {
        failedCount++
        if (res.second.isNotBlank()) errors += "$targetLabel: ${res.second}"
      }
    }

    if (updateIncomingSmsStatus && incomingSmsId > 0L) {
      val profileLabels =
        matchingProfiles.joinToString(", ") { "${it.profileName} [${it.pairingCode.trim()}]" }
      val firstResolvedUrl =
        resolveProfileWebhookUrl(matchingProfiles.first(), defaultServerUrl)
      val status = if (sentCount > 0) SmsSendStatus.SENT_WEBHOOK else SmsSendStatus.FAILED
      val detail =
        if (sentCount > 0) {
          "OTP routed to $profileLabels"
        } else {
          errors.joinToString("; ").ifBlank { "Extension profile send failed" }
        }
      repository.updateIncomingSmsStatus(
        id = incomingSmsId,
        status = status,
        detail = detail,
        targetName = profileLabels,
        targetPhone = firstResolvedUrl,
        updatedAt = System.currentTimeMillis(),
      )
    }

    return sentCount to failedCount
  }

  fun formatForwardedBody(
    rule: SmsForwardRuleEntity,
    sender: String,
    body: String,
    simSlotIndex: Int = 0,
  ): String {
    return if (rule.includeSenderHeader) {
      when (simSlotIndex) {
        SimSlotResolver.SOURCE_WHATSAPP -> "💬 WhatsApp from $sender\n\n$body"
        SimSlotResolver.SOURCE_WHATSAPP_BUSINESS -> "💬 WA Business from $sender\n\n$body"
        else -> {
          val simTag = if (simSlotIndex in 1..2) " (SIM $simSlotIndex)" else ""
          "📩 SMS from $sender$simTag\n\n$body"
        }
      }
    } else {
      body
    }
  }

  suspend fun forwardIncomingSms(
    context: Context,
    repository: AutoMessageRepository,
    sender: String,
    body: String,
    matchingRules: List<SmsForwardRuleEntity>,
    incomingSmsId: Long = 0L,
    simSlotIndex: Int = 0,
  ) {
    val autoReturn = repository.autoReturnAfterSend.first()
    matchingRules.forEachIndexed { ruleIndex, rule ->
      val now = System.currentTimeMillis()
      val formattedText = formatForwardedBody(rule, sender, body, simSlotIndex)
      val channels = rule.enabledChannels()
      val groupMembers =
        if (rule.groupId != null) repository.getRecipientsForGroup(rule.groupId) else emptyList()
      val targets = resolveTargetsForRule(rule, groupMembers)

      if (targets.isEmpty()) {
        val emptyMsg = "Group '${rule.groupName.ifBlank { rule.targetName }}' has no contacts"
        repository.insertLog(
          MessageLogEntity(
            recipientName = rule.groupName.ifBlank { rule.targetName },
            recipientPhone = "",
            messageText = formattedText,
            status = LogStatus.FAILED,
            detail = emptyMsg,
            timestamp = now,
          )
        )
        if (incomingSmsId > 0L) {
          repository.updateIncomingSmsStatus(
            id = incomingSmsId,
            status = SmsSendStatus.FAILED,
            detail = emptyMsg,
            targetName = rule.groupName.ifBlank { rule.targetName },
            targetPhone = "",
            updatedAt = now,
          )
        }
        return@forEachIndexed
      }

      val whatsAppBgConfig = repository.getWhatsAppBackgroundConfig()
      val useBackgroundWhatsApp = whatsAppBgConfig.enabled

      var smsSentCount = 0
      var webhookSentCount = 0
      var waBgSentCount = 0
      var lastWaBgDetail = ""
      var waOpened = false
      var autoArmed = false
      val openedApps = mutableListOf<String>()
      val errors = mutableListOf<String>()
      var uiLaunchCount = 0
      var lastLaunchHadAutoTap = false

      val backgroundWaChannels =
        if (useBackgroundWhatsApp) {
          channels.filter {
            it == ForwardChannel.WHATSAPP || it == ForwardChannel.WHATSAPP_BUSINESS
          }
        } else {
          emptyList()
        }
      val appChannels =
        channels.filter { ch ->
          ch != ForwardChannel.SMS &&
            ch != ForwardChannel.WEBHOOK &&
            ch !in backgroundWaChannels
        }

      if (ruleIndex > 0 && appChannels.isNotEmpty()) {
        waitForTicketCompletion(context)
      }

      val totalUiActions = targets.size * appChannels.size

      if (ForwardChannel.SMS in channels) {
        targets.forEach { target ->
          val smsRes =
            forwardOverSms(
              context = context,
              repository = repository,
              targetName = target.recipientName,
              smsTargetPhone = target.phoneForChannel(ForwardChannel.SMS),
              formattedText = formattedText,
              timestamp = now,
            )
          if (smsRes.first) {
            smsSentCount++
          } else if (smsRes.second.isNotBlank()) {
            errors += "${target.recipientName}: ${smsRes.second}"
          }
        }
      }

      if (ForwardChannel.WEBHOOK in channels) {
        val shouldForwardWebhook =
          !rule.webhookOnlyOtp || WebLinkSender.extractOtpCode(body).isNotBlank()
        if (shouldForwardWebhook) {
          val sourceType =
            if (SimSlotResolver.isWhatsAppSource(simSlotIndex)) "whatsapp" else "sms"
          val rulePairingCode =
            if (rule.webhookPairingEnabled) PairingNumberUtils.sanitize(rule.webhookPairingNumber)
            else ""
          targets.forEach { target ->
            val webRes =
              forwardOverWebhook(
                context = context,
                repository = repository,
                targetName = target.recipientName,
                webhookUrl = target.targetWebhookUrl,
                event = if (rulePairingCode.isNotBlank()) "webhook_otp_pairing" else "incoming_forward",
                sender = sender,
                formattedText = formattedText,
                rawBody = body,
                simSlot = simSlotIndex,
                source = sourceType,
                ruleName = rule.ruleName,
                timestamp = now,
                incomingSmsId = incomingSmsId,
                pairingCode = rulePairingCode,
                profileName = rule.ruleName,
              )
            if (webRes.first) {
              webhookSentCount++
            } else if (webRes.second.isNotBlank()) {
              errors += "${target.recipientName}: ${webRes.second}"
            }
          }
        }
      }

      if (backgroundWaChannels.isNotEmpty()) {
        val sourceType =
          if (SimSlotResolver.isWhatsAppSource(simSlotIndex)) "whatsapp" else "sms"
        targets.forEach { target ->
          backgroundWaChannels.forEach { waChannel ->
            val waRes =
              forwardOverWhatsAppBackground(
                repository = repository,
                config = whatsAppBgConfig,
                targetName = target.recipientName,
                recipientPhone = target.phoneForChannel(waChannel),
                channel = waChannel,
                formattedText = formattedText,
                sender = sender,
                source = sourceType,
                ruleName = rule.ruleName,
                timestamp = now,
              )
            if (waRes.first) {
              waBgSentCount++
              lastWaBgDetail = waRes.second
            } else if (waRes.second.isNotBlank()) {
              errors += "${target.recipientName} (${channelDisplayName(waChannel)}): ${waRes.second}"
            }
          }
        }
      }

      targets.forEachIndexed { memberIndex, target ->
        appChannels.forEachIndexed { appIndex, channel ->
          if (uiLaunchCount > 0) {
            if (lastLaunchHadAutoTap) {
              waitForTicketCompletion(context)
            } else {
              delay(1_500L)
            }
          }
          val emailSubjectPrefix =
            if (SimSlotResolver.isWhatsAppSource(simSlotIndex)) "WhatsApp from" else "SMS from"
          val result =
            forwardOverAppChannel(
              context = context,
              repository = repository,
              ruleId = rule.id,
              target = target,
              channel = channel,
              autoTapEnabled = rule.autoTapEnabled,
              emailSubject = "$emailSubjectPrefix $sender",
              formattedText = formattedText,
              autoReturn = autoReturn,
              timestamp = now,
              incomingSmsId = incomingSmsId,
              alsoSentSms = smsSentCount > 0 || waBgSentCount > 0,
              alwaysPostNotification = totalUiActions > 1,
              notificationOffset = memberIndex * 10 + appIndex,
            )
          if (result.opened) {
            uiLaunchCount++
            lastLaunchHadAutoTap = result.autoArmed
            if (channel == ForwardChannel.WHATSAPP || channel == ForwardChannel.WHATSAPP_BUSINESS) {
              waOpened = true
            }
            val label = channelDisplayName(channel)
            if (label !in openedApps) openedApps += label
            if (result.autoArmed) {
              autoArmed = true
            }
          }
          if (result.error.isNotBlank()) {
            errors += result.error
          }
        }
      }

      val smsSentOk = smsSentCount > 0
      val webhookSentOk = webhookSentCount > 0
      val waBgSentOk = waBgSentCount > 0
      val bgSuccessKinds =
        listOf(smsSentOk, webhookSentOk, waBgSentOk).count { it }
      if (incomingSmsId > 0L) {
        val hasWhatsAppOnly =
          appChannels.all {
            it == ForwardChannel.WHATSAPP || it == ForwardChannel.WHATSAPP_BUSINESS
          } && appChannels.isNotEmpty()
        val newStatus =
          when {
            autoArmed -> SmsSendStatus.PENDING
            bgSuccessKinds >= 2 && appChannels.isEmpty() -> SmsSendStatus.SENT_BOTH
            waBgSentOk && appChannels.isEmpty() -> SmsSendStatus.SENT_WHATSAPP
            smsSentOk && appChannels.isEmpty() -> SmsSendStatus.SENT_SMS
            webhookSentOk && appChannels.isEmpty() -> SmsSendStatus.SENT_WEBHOOK
            (smsSentOk || webhookSentOk || waBgSentOk) && openedApps.isNotEmpty() ->
              SmsSendStatus.OPENED_APP
            waOpened && hasWhatsAppOnly -> SmsSendStatus.OPENED_WHATSAPP
            openedApps.isNotEmpty() -> SmsSendStatus.OPENED_APP
            waBgSentOk && errors.isNotEmpty() -> SmsSendStatus.SENT_WHATSAPP
            smsSentOk && errors.isNotEmpty() -> SmsSendStatus.SENT_SMS
            webhookSentOk && errors.isNotEmpty() -> SmsSendStatus.SENT_WEBHOOK
            errors.isNotEmpty() -> SmsSendStatus.FAILED
            else -> SmsSendStatus.OPENED_APP
          }
        val groupSuffix =
          if (rule.groupId != null) " (${targets.size} contacts)" else ""
        val bgParts = buildList {
          if (waBgSentOk) add("WhatsApp BG")
          if (smsSentOk) add("SMS")
          if (webhookSentOk) add("Web Link")
        }
        val detail =
          when (newStatus) {
            SmsSendStatus.SENT_WHATSAPP ->
              if (lastWaBgDetail.isNotBlank()) {
                "Background WhatsApp$groupSuffix • $lastWaBgDetail"
              } else {
                "Sent via Background WhatsApp$groupSuffix"
              }
            SmsSendStatus.SENT_SMS -> "Sent via SMS$groupSuffix"
            SmsSendStatus.SENT_WEBHOOK -> "Sent to Web Link$groupSuffix"
            SmsSendStatus.SENT_BOTH -> {
              val suffix =
                if (waBgSentOk && lastWaBgDetail.isNotBlank()) " • $lastWaBgDetail" else ""
              "Sent via ${bgParts.joinToString(" + ")}$groupSuffix$suffix"
            }
            SmsSendStatus.OPENED_WHATSAPP -> "Opened WhatsApp$groupSuffix"
            SmsSendStatus.OPENED_APP -> {
              val prefix =
                if (bgParts.isNotEmpty()) "${bgParts.joinToString(" + ")} + " else ""
              "${prefix}Opened ${openedApps.joinToString(", ")}$groupSuffix"
            }
            SmsSendStatus.PENDING -> "Auto-send armed for ${openedApps.joinToString(", ")}$groupSuffix"
            SmsSendStatus.FAILED -> errors.joinToString("; ")
            else -> ""
          }
        val targetDisplay =
          if (rule.groupId != null) {
            "${targets.size} contacts"
          } else {
            channels
              .map { targets.first().destinationForChannel(it) }
              .firstOrNull { it.isNotBlank() }
              ?: rule.targetPhone.ifBlank { rule.targetEmail.ifBlank { rule.targetWebhookUrl } }
          }
        repository.updateIncomingSmsStatus(
          id = incomingSmsId,
          status = newStatus,
          detail = detail,
          targetName =
            if (rule.groupId != null) rule.groupName.ifBlank { rule.targetName }
            else rule.targetName,
          targetPhone = targetDisplay,
          updatedAt = now,
        )
      }

      repository.markSmsRuleForwarded(rule.id, now)
    }
  }

  suspend fun sendMessageToGroup(
    context: Context,
    repository: AutoMessageRepository,
    group: ContactGroupEntity,
    members: List<RecipientEntity>,
    channelOverride: ForwardChannel?,
    messageText: String,
    autoTapEnabled: Boolean,
  ): Pair<Int, Int> {
    val cleanMsg = messageText.trim()
    if (cleanMsg.isBlank() || members.isEmpty()) return 0 to 0
    val autoReturn = repository.autoReturnAfterSend.first()
    val whatsAppBgConfig = repository.getWhatsAppBackgroundConfig()
    val now = System.currentTimeMillis()
    var successCount = 0
    var failedCount = 0
    var uiLaunchCount = 0
    var lastLaunchHadAutoTap = false

    members.forEachIndexed { index, member ->
      val channel = channelOverride ?: member.preferredPlatform
      val target =
        ResolvedForwardTarget(
          recipientName = "${member.displayName} [${group.name}]",
          whatsAppPhone = member.phoneDigits,
          smsPhone = member.phoneDigits,
          imoPhone = member.phoneDigits,
          telegramPhone = member.phoneDigits,
          messengerTarget = member.messengerTarget.ifBlank { member.phoneDigits },
          viberPhone = member.phoneDigits,
          targetEmail = member.email,
          targetWebhookUrl = member.webhookUrl,
          telegramHandle = member.telegramHandle,
          fallbackPhone = member.phoneDigits,
        )

      if (channel == ForwardChannel.SMS) {
        val smsRes =
          forwardOverSms(
            context = context,
            repository = repository,
            targetName = target.recipientName,
            smsTargetPhone = target.phoneForChannel(ForwardChannel.SMS),
            formattedText = cleanMsg,
            timestamp = now + index,
          )
        if (smsRes.first) successCount++ else failedCount++
      } else if (channel == ForwardChannel.WEBHOOK) {
        val webRes =
          forwardOverWebhook(
            context = context,
            repository = repository,
            targetName = target.recipientName,
            webhookUrl = target.targetWebhookUrl,
            event = "group_send",
            sender = "SMS- Sender",
            formattedText = cleanMsg,
            rawBody = cleanMsg,
            simSlot = 0,
            source = "group",
            ruleName = group.name,
            timestamp = now + index,
          )
        if (webRes.first) successCount++ else failedCount++
      } else if (
        whatsAppBgConfig.enabled &&
          (channel == ForwardChannel.WHATSAPP || channel == ForwardChannel.WHATSAPP_BUSINESS)
      ) {
        val waRes =
          forwardOverWhatsAppBackground(
            repository = repository,
            config = whatsAppBgConfig,
            targetName = target.recipientName,
            recipientPhone = target.phoneForChannel(channel),
            channel = channel,
            formattedText = cleanMsg,
            sender = "SMS- Sender",
            source = "group",
            ruleName = group.name,
            timestamp = now + index,
          )
        if (waRes.first) successCount++ else failedCount++
      } else {
        if (uiLaunchCount > 0) {
          if (lastLaunchHadAutoTap) {
            waitForTicketCompletion(context)
          } else {
            delay(1_500L)
          }
        }
        val result =
          forwardOverAppChannel(
            context = context,
            repository = repository,
            ruleId = 500L + group.id,
            target = target,
            channel = channel,
            autoTapEnabled = autoTapEnabled,
            emailSubject = group.name,
            formattedText = cleanMsg,
            autoReturn = autoReturn,
            timestamp = now + index,
            incomingSmsId = 0L,
            alsoSentSms = false,
            alwaysPostNotification = members.size > 1,
            notificationOffset = index,
          )
        if (result.opened) {
          uiLaunchCount++
          lastLaunchHadAutoTap = result.autoArmed
          successCount++
        } else {
          failedCount++
        }
      }
    }
    return successCount to failedCount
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

  private suspend fun forwardOverWhatsAppBackground(
    repository: AutoMessageRepository,
    config: com.example.data.WhatsAppBackgroundConfig,
    targetName: String,
    recipientPhone: String,
    channel: ForwardChannel,
    formattedText: String,
    sender: String,
    source: String,
    ruleName: String,
    timestamp: Long,
    scheduledMessageId: Long? = null,
  ): Pair<Boolean, String> {
    val label = channelDisplayName(channel)
    val result =
      WhatsAppBackgroundSender.send(
        config = config,
        recipientPhone = recipientPhone,
        messageText = formattedText,
        recipientName = targetName,
        sender = sender,
        source = source,
        ruleName = ruleName,
        timestampMillis = timestamp,
      )
    repository.insertLog(
      MessageLogEntity(
        scheduledMessageId = scheduledMessageId,
        recipientName = "$targetName ($label BG)",
        recipientPhone = recipientPhone,
        messageText = formattedText,
        status = if (result.success) LogStatus.WHATSAPP_API_SENT else LogStatus.FAILED,
        detail = result.detail,
        timestamp = timestamp,
      )
    )
    return result.success to result.detail
  }

  private suspend fun forwardOverWebhook(
    context: Context,
    repository: AutoMessageRepository,
    targetName: String,
    webhookUrl: String,
    event: String,
    sender: String,
    formattedText: String,
    rawBody: String,
    simSlot: Int,
    source: String,
    ruleName: String,
    timestamp: Long,
    incomingSmsId: Long = 0L,
    scheduledMessageId: Long? = null,
    pairingCode: String = "",
    profileName: String = "",
  ): Pair<Boolean, String> {
    val webhookConfig = repository.getWebhookRequestConfig()
    val effectivePairing =
      WebLinkSender.resolveEffectivePairingCode(
        explicitPairingCode = pairingCode,
        config = webhookConfig,
      )
    val normalizedUrl =
      WebLinkSender.resolveTargetUrl(
        rawUrl = webhookUrl,
        pairingCode = effectivePairing,
        profileName = profileName,
      )
    if (!WebUrlUtils.isValid(normalizedUrl)) {
      val msg = "Invalid or missing Web Link URL"
      repository.insertLog(
        MessageLogEntity(
          recipientName = "$targetName (Web Link)",
          recipientPhone = webhookUrl,
          messageText = formattedText,
          status = LogStatus.FAILED,
          detail = msg,
          timestamp = timestamp,
        )
      )
      return false to msg
    }

    val result =
      WebLinkSender.send(
        url = normalizedUrl,
        event = event,
        sender = sender,
        message = formattedText,
        rawBody = rawBody,
        simSlot = simSlot,
        source = source,
        recipientName = targetName,
        ruleName = ruleName,
        pairingCode = effectivePairing,
        profileName = profileName,
        timestampMillis = timestamp,
        config = webhookConfig,
      )

    val queued =
      if (!result.success) {
        WebhookRetryScheduler.enqueueIfEnabled(
          context = context,
          repository = repository,
          targetName = targetName,
          webhookUrl = normalizedUrl,
          event = event,
          sender = sender,
          message = formattedText,
          rawBody = rawBody,
          simSlot = simSlot,
          source = source,
          ruleName = ruleName,
          originalTimestampMillis = timestamp,
          errorDetail = result.detail,
          incomingSmsId = incomingSmsId,
          scheduledMessageId = scheduledMessageId,
          pairingCode = effectivePairing,
          profileName = profileName,
        )
      } else {
        false
      }
    val logDetail =
      if (result.success) result.detail
      else if (queued) "${result.detail} (Auto-retry scheduled)"
      else result.detail

    repository.insertLog(
      MessageLogEntity(
        recipientName = "$targetName (Web Link)",
        recipientPhone = normalizedUrl,
        messageText = formattedText,
        status = if (result.success) LogStatus.WEBHOOK_SENT else LogStatus.FAILED,
        detail = logDetail,
        timestamp = timestamp,
      )
    )
    return result.success to (if (result.success) "" else logDetail)
  }

  private suspend fun forwardOverSms(
    context: Context,
    repository: AutoMessageRepository,
    targetName: String,
    smsTargetPhone: String,
    formattedText: String,
    timestamp: Long,
  ): Pair<Boolean, String> {
    if (smsTargetPhone.filter { it.isDigit() }.length < 6) {
      val msg = "Missing phone number for SMS"
      repository.insertLog(
        MessageLogEntity(
          recipientName = targetName,
          recipientPhone = smsTargetPhone,
          messageText = formattedText,
          status = LogStatus.FAILED,
          detail = msg,
          timestamp = timestamp,
        )
      )
      return false to msg
    }

    if (!hasSendSmsPermission(context)) {
      val msg = "SEND_SMS permission not granted"
      repository.insertLog(
        MessageLogEntity(
          recipientName = targetName,
          recipientPhone = smsTargetPhone,
          messageText = formattedText,
          status = LogStatus.FAILED,
          detail = msg,
          timestamp = timestamp,
        )
      )
      return false to msg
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
        val msg = "SMS service unavailable on this device"
        repository.insertLog(
          MessageLogEntity(
            recipientName = targetName,
            recipientPhone = smsTargetPhone,
            messageText = formattedText,
            status = LogStatus.FAILED,
            detail = msg,
            timestamp = timestamp,
          )
        )
        return false to msg
      }
      val destination = "+${smsTargetPhone.filter { it.isDigit() }}"
      val parts = smsManager.divideMessage(formattedText)
      smsManager.sendMultipartTextMessage(destination, null, parts, null, null)

      repository.insertLog(
        MessageLogEntity(
          recipientName = targetName,
          recipientPhone = smsTargetPhone,
          messageText = formattedText,
          status = LogStatus.SMS_SENT,
          detail = "SMS forwarded to $destination",
          timestamp = timestamp,
        )
      )
      true to ""
    } catch (e: Exception) {
      val err = "SMS forward failed: ${e.message ?: "Unknown error"}"
      repository.insertLog(
        MessageLogEntity(
          recipientName = targetName,
          recipientPhone = smsTargetPhone,
          messageText = formattedText,
          status = LogStatus.FAILED,
          detail = err,
          timestamp = timestamp,
        )
      )
      false to err
    }
  }

  private data class AppForwardResult(
    val opened: Boolean,
    val autoArmed: Boolean,
    val error: String,
  )

  private suspend fun forwardOverAppChannel(
    context: Context,
    repository: AutoMessageRepository,
    ruleId: Long,
    target: ResolvedForwardTarget,
    channel: ForwardChannel,
    autoTapEnabled: Boolean,
    emailSubject: String,
    formattedText: String,
    autoReturn: Boolean,
    timestamp: Long,
    incomingSmsId: Long,
    alsoSentSms: Boolean,
    alwaysPostNotification: Boolean,
    notificationOffset: Int,
  ): AppForwardResult {
    val label = channelDisplayName(channel)
    val channelPhone = target.phoneForChannel(channel)
    val logDestination = target.destinationForChannel(channel)
    val isAvailable = MessagingChannelLauncher.isChannelAvailable(context, channel)
    if (!isAvailable) {
      val err = "$label is not installed/configured on this device"
      repository.insertLog(
        MessageLogEntity(
          recipientName = "${target.recipientName} ($label)",
          recipientPhone = logDestination,
          messageText = formattedText,
          status = LogStatus.FAILED,
          detail = err,
          timestamp = timestamp,
        )
      )
      return AppForwardResult(opened = false, autoArmed = false, error = err)
    }

    val intent =
      MessagingChannelLauncher.buildChannelIntent(
        context = context,
        channel = channel,
        phoneDigits = channelPhone,
        messageText = formattedText,
        email = target.targetEmail,
        telegramHandle = target.telegramHandle,
        emailSubject = emailSubject,
      )
    if (intent == null) {
      val err = "Missing destination details for $label"
      repository.insertLog(
        MessageLogEntity(
          recipientName = "${target.recipientName} ($label)",
          recipientPhone = logDestination,
          messageText = formattedText,
          status = LogStatus.FAILED,
          detail = err,
          timestamp = timestamp,
        )
      )
      return AppForwardResult(opened = false, autoArmed = false, error = err)
    }

    val resolvedPkg = MessagingChannelLauncher.resolveChannelPackage(context, channel)
    val canAutoTap =
      autoTapEnabled &&
        MessagingChannelLauncher.supportsAccessibilityAutoTap(channel) &&
        WhatsAppLauncher.isAccessibilityServiceEnabled(context) &&
        resolvedPkg != null

    if (canAutoTap && resolvedPkg != null) {
      AutoSendStateManager.armAutoSendForPackage(
        context = context,
        scheduleId = 0L,
        incomingSmsId = incomingSmsId,
        alsoSentSms = alsoSentSms,
        recipientName = target.recipientName,
        recipientPhone = channelPhone,
        messageText = formattedText,
        targetPackage = resolvedPkg,
        channel = channel,
        autoReturnAfterSend = autoReturn,
      )
    }

    if (channel == ForwardChannel.WHATSAPP || channel == ForwardChannel.WHATSAPP_BUSINESS) {
      AutoSendStateManager.recordRecentForwardedBody(context, formattedText)
    }

    val launched = WhatsAppLauncher.launchChat(context, intent)
    if (!launched || !canAutoTap || alwaysPostNotification) {
      NotificationHelper.postSendActionNotification(
        context = context,
        notificationId = (20_000L + (ruleId % 10_000L) * 100L + notificationOffset).toInt(),
        recipientName =
          if (logDestination.isNotBlank()) "${target.recipientName} • $label ($logDestination)"
          else "${target.recipientName} • $label",
        messagePreview = formattedText,
        whatsAppIntent = intent,
      )
    }

    if (!canAutoTap) {
      val logStatus =
        if (!launched) {
          LogStatus.TRIGGERED
        } else if (channel == ForwardChannel.WHATSAPP || channel == ForwardChannel.WHATSAPP_BUSINESS) {
          LogStatus.SMS_FORWARDED
        } else {
          LogStatus.CHANNEL_SENT
        }
      repository.insertLog(
        MessageLogEntity(
          recipientName = "${target.recipientName} ($label)",
          recipientPhone = logDestination,
          messageText = formattedText,
          status = logStatus,
          detail =
            if (launched) "Opened $label ($logDestination)"
            else "Notification posted to open $label",
          timestamp = timestamp,
        )
      )
    }

    return AppForwardResult(
      opened = launched,
      autoArmed = canAutoTap && launched,
      error = if (launched) "" else "Notification posted to open $label",
    )
  }
}
