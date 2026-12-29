package com.example.firebase

import androidx.annotation.Keep
import com.example.data.ExtensionProfileEntity
import com.example.data.ForwardChannel
import com.example.data.RecipientEntity
import com.example.data.SimSlotFilter
import com.example.data.SmsForwardRuleEntity
import com.example.data.WebhookEndpointEntity
import com.example.data.WhatsAppType
import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.IgnoreExtraProperties

@Keep
@IgnoreExtraProperties
data class UserCloudProfile(
  @DocumentId val id: String = "",
  val userId: String = "",
  val displayName: String = "",
  val email: String = "",
  val defaultExtensionWebhookUrl: String = "",
  val updateCheckUrl: String = "",
  val defaultCountryCode: String = "880",
  @com.google.firebase.firestore.ServerTimestamp val createdAt: Timestamp? = null,
  @com.google.firebase.firestore.ServerTimestamp val updatedAt: Timestamp? = null,
) {
  fun toCreateMap(ownerUid: String): Map<String, Any> =
    mapOf(
      "userId" to ownerUid.take(128),
      "displayName" to displayName.trim().take(120),
      "email" to email.trim().take(180),
      "defaultExtensionWebhookUrl" to defaultExtensionWebhookUrl.trim().take(500),
      "updateCheckUrl" to updateCheckUrl.trim().take(500),
      "defaultCountryCode" to defaultCountryCode.filter { it.isDigit() }.ifBlank { "880" }.take(6),
      "createdAt" to FieldValue.serverTimestamp(),
      "updatedAt" to FieldValue.serverTimestamp(),
    )

  fun toUpdateMap(): Map<String, Any> =
    mapOf(
      "displayName" to displayName.trim().take(120),
      "email" to email.trim().take(180),
      "defaultExtensionWebhookUrl" to defaultExtensionWebhookUrl.trim().take(500),
      "updateCheckUrl" to updateCheckUrl.trim().take(500),
      "defaultCountryCode" to defaultCountryCode.filter { it.isDigit() }.ifBlank { "880" }.take(6),
      "updatedAt" to FieldValue.serverTimestamp(),
    )
}

@Keep
@IgnoreExtraProperties
data class CloudSmsRule(
  @DocumentId val id: String = "",
  val userId: String = "",
  val ruleName: String = "",
  val targetName: String = "",
  val targetPhone: String = "",
  val appType: String = WhatsAppType.WHATSAPP.name,
  val forwardToWhatsApp: Boolean = true,
  val forwardViaSms: Boolean = false,
  val forwardViaImo: Boolean = false,
  val forwardViaTelegram: Boolean = false,
  val forwardViaMessenger: Boolean = false,
  val forwardViaViber: Boolean = false,
  val forwardViaEmail: Boolean = false,
  val forwardViaWebhook: Boolean = false,
  val whatsAppPhone: String = "",
  val smsPhone: String = "",
  val imoPhone: String = "",
  val telegramPhone: String = "",
  val messengerTarget: String = "",
  val viberPhone: String = "",
  val targetEmail: String = "",
  val targetWebhookUrl: String = "",
  val webhookPairingEnabled: Boolean = false,
  val webhookPairingNumber: String = "",
  val webhookOnlyOtp: Boolean = false,
  val telegramHandle: String = "",
  val senderFilter: String = "",
  val keywordFilter: String = "",
  val simSlotFilter: String = SimSlotFilter.ALL.name,
  val includeSenderHeader: Boolean = true,
  val autoTapEnabled: Boolean = true,
  val enabled: Boolean = true,
  @com.google.firebase.firestore.ServerTimestamp val createdAt: Timestamp? = null,
  @com.google.firebase.firestore.ServerTimestamp val updatedAt: Timestamp? = null,
) {
  fun toCreateMap(ownerUid: String): Map<String, Any> =
    toMutableFields() +
      mapOf(
        "userId" to ownerUid.take(128),
        "createdAt" to FieldValue.serverTimestamp(),
        "updatedAt" to FieldValue.serverTimestamp(),
      )

  fun toUpdateMap(): Map<String, Any> =
    toMutableFields() + mapOf("updatedAt" to FieldValue.serverTimestamp())

  private fun toMutableFields(): Map<String, Any> {
    val safeAppType =
      WhatsAppType.entries.firstOrNull { it.name == appType }?.name ?: WhatsAppType.WHATSAPP.name
    val safeSimSlot =
      SimSlotFilter.entries.firstOrNull { it.name == simSlotFilter }?.name
        ?: SimSlotFilter.ALL.name
    return mapOf(
      "ruleName" to ruleName.trim().ifBlank { "SMS Rule" }.take(120),
      "targetName" to targetName.trim().take(120),
      "targetPhone" to targetPhone.trim().take(40),
      "appType" to safeAppType,
      "forwardToWhatsApp" to forwardToWhatsApp,
      "forwardViaSms" to forwardViaSms,
      "forwardViaImo" to forwardViaImo,
      "forwardViaTelegram" to forwardViaTelegram,
      "forwardViaMessenger" to forwardViaMessenger,
      "forwardViaViber" to forwardViaViber,
      "forwardViaEmail" to forwardViaEmail,
      "forwardViaWebhook" to forwardViaWebhook,
      "whatsAppPhone" to whatsAppPhone.trim().take(40),
      "smsPhone" to smsPhone.trim().take(40),
      "imoPhone" to imoPhone.trim().take(40),
      "telegramPhone" to telegramPhone.trim().take(40),
      "messengerTarget" to messengerTarget.trim().take(120),
      "viberPhone" to viberPhone.trim().take(40),
      "targetEmail" to targetEmail.trim().take(180),
      "targetWebhookUrl" to targetWebhookUrl.trim().take(500),
      "webhookPairingEnabled" to webhookPairingEnabled,
      "webhookPairingNumber" to webhookPairingNumber.trim().take(80),
      "webhookOnlyOtp" to webhookOnlyOtp,
      "telegramHandle" to telegramHandle.trim().take(100),
      "senderFilter" to senderFilter.trim().take(250),
      "keywordFilter" to keywordFilter.trim().take(250),
      "simSlotFilter" to safeSimSlot,
      "includeSenderHeader" to includeSenderHeader,
      "autoTapEnabled" to autoTapEnabled,
      "enabled" to enabled,
    )
  }

  fun toLocalEntity(): SmsForwardRuleEntity =
    SmsForwardRuleEntity(
      id = 0L,
      ruleName = ruleName.ifBlank { "SMS Rule" },
      targetName = targetName,
      targetPhone = targetPhone,
      appType = WhatsAppType.entries.firstOrNull { it.name == appType } ?: WhatsAppType.WHATSAPP,
      forwardToWhatsApp = forwardToWhatsApp,
      forwardViaSms = forwardViaSms,
      forwardViaImo = forwardViaImo,
      forwardViaTelegram = forwardViaTelegram,
      forwardViaMessenger = forwardViaMessenger,
      forwardViaViber = forwardViaViber,
      forwardViaEmail = forwardViaEmail,
      forwardViaWebhook = forwardViaWebhook,
      whatsAppPhone = whatsAppPhone,
      smsPhone = smsPhone,
      imoPhone = imoPhone,
      telegramPhone = telegramPhone,
      messengerTarget = messengerTarget,
      viberPhone = viberPhone,
      targetEmail = targetEmail,
      targetWebhookUrl = targetWebhookUrl,
      webhookPairingEnabled = webhookPairingEnabled,
      webhookPairingNumber = webhookPairingNumber,
      webhookOnlyOtp = webhookOnlyOtp,
      telegramHandle = telegramHandle,
      senderFilter = senderFilter,
      keywordFilter = keywordFilter,
      simSlotFilter =
        SimSlotFilter.entries.firstOrNull { it.name == simSlotFilter } ?: SimSlotFilter.ALL,
      includeSenderHeader = includeSenderHeader,
      autoTapEnabled = autoTapEnabled,
      isEnabled = enabled,
    )
}

@Keep
@IgnoreExtraProperties
data class CloudExtensionProfile(
  @DocumentId val id: String = "",
  val userId: String = "",
  val profileName: String = "",
  val pairingCode: String = "",
  val webhookUrl: String = "",
  val simSlotFilter: String = SimSlotFilter.ALL.name,
  val senderFilter: String = "",
  val keywordFilter: String = "",
  val onlyOtpMessages: Boolean = true,
  val enabled: Boolean = true,
  @com.google.firebase.firestore.ServerTimestamp val createdAt: Timestamp? = null,
  @com.google.firebase.firestore.ServerTimestamp val updatedAt: Timestamp? = null,
) {
  fun toCreateMap(ownerUid: String): Map<String, Any> =
    toMutableFields() +
      mapOf(
        "userId" to ownerUid.take(128),
        "createdAt" to FieldValue.serverTimestamp(),
        "updatedAt" to FieldValue.serverTimestamp(),
      )

  fun toUpdateMap(): Map<String, Any> =
    toMutableFields() + mapOf("updatedAt" to FieldValue.serverTimestamp())

  private fun toMutableFields(): Map<String, Any> {
    val safeSimSlot =
      SimSlotFilter.entries.firstOrNull { it.name == simSlotFilter }?.name
        ?: SimSlotFilter.ALL.name
    return mapOf(
      "profileName" to profileName.trim().ifBlank { "Profile" }.take(120),
      "pairingCode" to pairingCode.trim().ifBlank { "PAIR-01" }.take(80),
      "webhookUrl" to webhookUrl.trim().take(500),
      "simSlotFilter" to safeSimSlot,
      "senderFilter" to senderFilter.trim().take(250),
      "keywordFilter" to keywordFilter.trim().take(250),
      "onlyOtpMessages" to onlyOtpMessages,
      "enabled" to enabled,
    )
  }

  fun toLocalEntity(): ExtensionProfileEntity =
    ExtensionProfileEntity(
      id = 0L,
      profileName = profileName.ifBlank { "Profile" },
      pairingCode = pairingCode.ifBlank { "PAIR-01" },
      webhookUrl = webhookUrl,
      simSlotFilter =
        SimSlotFilter.entries.firstOrNull { it.name == simSlotFilter } ?: SimSlotFilter.ALL,
      senderFilter = senderFilter,
      keywordFilter = keywordFilter,
      onlyOtpMessages = onlyOtpMessages,
      isEnabled = enabled,
    )
}

@Keep
@IgnoreExtraProperties
data class CloudWebhookEndpoint(
  @DocumentId val id: String = "",
  val userId: String = "",
  val name: String = "",
  val url: String = "",
  val simSlotFilter: String = SimSlotFilter.ALL.name,
  val senderFilter: String = "",
  val keywordFilter: String = "",
  val pairingEnabled: Boolean = false,
  val pairingNumber: String = "",
  val onlyOtpMessages: Boolean = false,
  val enabled: Boolean = true,
  @com.google.firebase.firestore.ServerTimestamp val createdAt: Timestamp? = null,
  @com.google.firebase.firestore.ServerTimestamp val updatedAt: Timestamp? = null,
) {
  fun toCreateMap(ownerUid: String): Map<String, Any> =
    toMutableFields() +
      mapOf(
        "userId" to ownerUid.take(128),
        "createdAt" to FieldValue.serverTimestamp(),
        "updatedAt" to FieldValue.serverTimestamp(),
      )

  fun toUpdateMap(): Map<String, Any> =
    toMutableFields() + mapOf("updatedAt" to FieldValue.serverTimestamp())

  private fun toMutableFields(): Map<String, Any> {
    val safeSimSlot =
      SimSlotFilter.entries.firstOrNull { it.name == simSlotFilter }?.name
        ?: SimSlotFilter.ALL.name
    return mapOf(
      "name" to name.trim().ifBlank { "Webhook" }.take(120),
      "url" to url.trim().take(500),
      "simSlotFilter" to safeSimSlot,
      "senderFilter" to senderFilter.trim().take(250),
      "keywordFilter" to keywordFilter.trim().take(250),
      "pairingEnabled" to pairingEnabled,
      "pairingNumber" to pairingNumber.trim().take(80),
      "onlyOtpMessages" to onlyOtpMessages,
      "enabled" to enabled,
    )
  }

  fun toLocalEntity(): WebhookEndpointEntity =
    WebhookEndpointEntity(
      id = 0L,
      name = name.ifBlank { "Webhook" },
      url = url,
      simSlotFilter =
        SimSlotFilter.entries.firstOrNull { it.name == simSlotFilter } ?: SimSlotFilter.ALL,
      senderFilter = senderFilter,
      keywordFilter = keywordFilter,
      pairingEnabled = pairingEnabled,
      pairingNumber = pairingNumber,
      onlyOtpMessages = onlyOtpMessages,
      isEnabled = enabled,
    )
}

@Keep
@IgnoreExtraProperties
data class CloudContact(
  @DocumentId val id: String = "",
  val userId: String = "",
  val displayName: String = "",
  val phoneDigits: String = "",
  val preferredPlatform: String = ForwardChannel.WHATSAPP.name,
  val appType: String = WhatsAppType.WHATSAPP.name,
  val email: String = "",
  val telegramHandle: String = "",
  val messengerTarget: String = "",
  val webhookUrl: String = "",
  val note: String = "",
  @com.google.firebase.firestore.ServerTimestamp val createdAt: Timestamp? = null,
  @com.google.firebase.firestore.ServerTimestamp val updatedAt: Timestamp? = null,
) {
  fun toCreateMap(ownerUid: String): Map<String, Any> =
    toMutableFields() +
      mapOf(
        "userId" to ownerUid.take(128),
        "createdAt" to FieldValue.serverTimestamp(),
        "updatedAt" to FieldValue.serverTimestamp(),
      )

  fun toUpdateMap(): Map<String, Any> =
    toMutableFields() + mapOf("updatedAt" to FieldValue.serverTimestamp())

  private fun toMutableFields(): Map<String, Any> {
    val safePlatform =
      ForwardChannel.entries.firstOrNull { it.name == preferredPlatform }?.name
        ?: ForwardChannel.WHATSAPP.name
    val safeAppType =
      WhatsAppType.entries.firstOrNull { it.name == appType }?.name ?: WhatsAppType.WHATSAPP.name
    return mapOf(
      "displayName" to displayName.trim().ifBlank { "Contact" }.take(120),
      "phoneDigits" to phoneDigits.trim().take(40),
      "preferredPlatform" to safePlatform,
      "appType" to safeAppType,
      "email" to email.trim().take(180),
      "telegramHandle" to telegramHandle.trim().take(100),
      "messengerTarget" to messengerTarget.trim().take(120),
      "webhookUrl" to webhookUrl.trim().take(500),
      "note" to note.trim().take(300),
    )
  }

  fun toLocalEntity(): RecipientEntity =
    RecipientEntity(
      id = 0L,
      displayName = displayName.ifBlank { "Contact" },
      phoneDigits = phoneDigits,
      preferredPlatform =
        ForwardChannel.entries.firstOrNull { it.name == preferredPlatform }
          ?: ForwardChannel.WHATSAPP,
      appType = WhatsAppType.entries.firstOrNull { it.name == appType } ?: WhatsAppType.WHATSAPP,
      email = email,
      telegramHandle = telegramHandle,
      messengerTarget = messengerTarget,
      webhookUrl = webhookUrl,
      note = note,
    )
}

fun SmsForwardRuleEntity.toCloudRule(userId: String): CloudSmsRule =
  CloudSmsRule(
    id = "rule_$id",
    userId = userId,
    ruleName = ruleName,
    targetName = targetName,
    targetPhone = targetPhone,
    appType = appType.name,
    forwardToWhatsApp = forwardToWhatsApp,
    forwardViaSms = forwardViaSms,
    forwardViaImo = forwardViaImo,
    forwardViaTelegram = forwardViaTelegram,
    forwardViaMessenger = forwardViaMessenger,
    forwardViaViber = forwardViaViber,
    forwardViaEmail = forwardViaEmail,
    forwardViaWebhook = forwardViaWebhook,
    whatsAppPhone = whatsAppPhone,
    smsPhone = smsPhone,
    imoPhone = imoPhone,
    telegramPhone = telegramPhone,
    messengerTarget = messengerTarget,
    viberPhone = viberPhone,
    targetEmail = targetEmail,
    targetWebhookUrl = targetWebhookUrl,
    webhookPairingEnabled = webhookPairingEnabled,
    webhookPairingNumber = webhookPairingNumber,
    webhookOnlyOtp = webhookOnlyOtp,
    telegramHandle = telegramHandle,
    senderFilter = senderFilter,
    keywordFilter = keywordFilter,
    simSlotFilter = simSlotFilter.name,
    includeSenderHeader = includeSenderHeader,
    autoTapEnabled = autoTapEnabled,
    enabled = isEnabled,
  )

fun ExtensionProfileEntity.toCloudProfile(userId: String): CloudExtensionProfile =
  CloudExtensionProfile(
    id = "profile_$id",
    userId = userId,
    profileName = profileName,
    pairingCode = pairingCode,
    webhookUrl = webhookUrl,
    simSlotFilter = simSlotFilter.name,
    senderFilter = senderFilter,
    keywordFilter = keywordFilter,
    onlyOtpMessages = onlyOtpMessages,
    enabled = isEnabled,
  )

fun WebhookEndpointEntity.toCloudEndpoint(userId: String): CloudWebhookEndpoint =
  CloudWebhookEndpoint(
    id = "webhook_$id",
    userId = userId,
    name = name,
    url = url,
    simSlotFilter = simSlotFilter.name,
    senderFilter = senderFilter,
    keywordFilter = keywordFilter,
    pairingEnabled = pairingEnabled,
    pairingNumber = pairingNumber,
    onlyOtpMessages = onlyOtpMessages,
    enabled = isEnabled,
  )

fun RecipientEntity.toCloudContact(userId: String): CloudContact =
  CloudContact(
    id = "contact_$id",
    userId = userId,
    displayName = displayName,
    phoneDigits = phoneDigits,
    preferredPlatform = preferredPlatform.name,
    appType = appType.name,
    email = email,
    telegramHandle = telegramHandle,
    messengerTarget = messengerTarget,
    webhookUrl = webhookUrl,
    note = note,
  )
