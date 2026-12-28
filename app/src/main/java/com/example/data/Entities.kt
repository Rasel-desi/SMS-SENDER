package com.example.data

import androidx.room.Embedded
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.Junction
import androidx.room.PrimaryKey
import androidx.room.Relation

@Entity(
  tableName = "recipients",
  indices =
    [
      Index(value = ["preferredPlatform"]),
      Index(value = ["displayName"]),
    ],
)
data class RecipientEntity(
  @PrimaryKey(autoGenerate = true) val id: Long = 0,
  val displayName: String,
  val phoneDigits: String,
  val preferredPlatform: ForwardChannel = ForwardChannel.WHATSAPP,
  val appType: WhatsAppType = WhatsAppType.WHATSAPP,
  val email: String = "",
  val telegramHandle: String = "",
  val messengerTarget: String = "",
  val webhookUrl: String = "",
  val note: String = "",
  val createdAt: Long = System.currentTimeMillis(),
) {
  fun destinationForPlatform(platform: ForwardChannel = preferredPlatform): String =
    when (platform) {
      ForwardChannel.EMAIL -> email
      ForwardChannel.WEBHOOK -> webhookUrl
      ForwardChannel.TELEGRAM -> telegramHandle.ifBlank { phoneDigits }
      ForwardChannel.MESSENGER -> messengerTarget.ifBlank { phoneDigits }
      ForwardChannel.WHATSAPP,
      ForwardChannel.WHATSAPP_BUSINESS,
      ForwardChannel.SMS,
      ForwardChannel.IMO,
      ForwardChannel.VIBER -> phoneDigits
    }
}

@Entity(
  tableName = "contact_groups",
  indices = [Index(value = ["name"], unique = true)],
)
data class ContactGroupEntity(
  @PrimaryKey(autoGenerate = true) val id: Long = 0,
  val name: String,
  val description: String = "",
  val createdAt: Long = System.currentTimeMillis(),
)

@Entity(
  tableName = "contact_group_members",
  primaryKeys = ["groupId", "recipientId"],
  foreignKeys =
    [
      ForeignKey(
        entity = ContactGroupEntity::class,
        parentColumns = ["id"],
        childColumns = ["groupId"],
        onDelete = ForeignKey.CASCADE,
      ),
      ForeignKey(
        entity = RecipientEntity::class,
        parentColumns = ["id"],
        childColumns = ["recipientId"],
        onDelete = ForeignKey.CASCADE,
      ),
    ],
  indices =
    [
      Index(value = ["groupId"]),
      Index(value = ["recipientId"]),
    ],
)
data class ContactGroupMemberCrossRef(
  val groupId: Long,
  val recipientId: Long,
  val addedAt: Long = System.currentTimeMillis(),
)

data class ContactGroupWithRecipients(
  @Embedded val group: ContactGroupEntity,
  @Relation(
    parentColumn = "id",
    entityColumn = "id",
    associateBy =
      Junction(
        value = ContactGroupMemberCrossRef::class,
        parentColumn = "groupId",
        entityColumn = "recipientId",
      ),
  )
  val recipients: List<RecipientEntity>,
)

@Entity(tableName = "scheduled_messages")
data class ScheduledMessageEntity(
  @PrimaryKey(autoGenerate = true) val id: Long = 0,
  val recipientId: Long? = null,
  val recipientName: String,
  val recipientPhone: String,
  val appType: WhatsAppType = WhatsAppType.WHATSAPP,
  val channel: ForwardChannel = ForwardChannel.WHATSAPP,
  val channelsCsv: String = "",
  val targetEmail: String = "",
  val targetWebhookUrl: String = "",
  val messageText: String,
  val scheduledTimeMillis: Long,
  val repeatMode: RepeatMode = RepeatMode.ONCE,
  val autoTapEnabled: Boolean = true,
  val isEnabled: Boolean = true,
  val status: ScheduleStatus = ScheduleStatus.PENDING,
  val lastRunAt: Long? = null,
  val createdAt: Long = System.currentTimeMillis(),
) {
  fun resolvedChannels(): List<ForwardChannel> = parseChannels(channelsCsv, channel)

  companion object {
    fun encodeChannels(channels: Collection<ForwardChannel>): String =
      channels.distinct().joinToString(",") { it.name }

    fun parseChannels(csv: String, fallback: ForwardChannel): List<ForwardChannel> {
      val parsed =
        csv
          .split(',')
          .mapNotNull { token ->
            val clean = token.trim()
            if (clean.isEmpty()) null
            else runCatching { ForwardChannel.valueOf(clean) }.getOrNull()
          }
          .distinct()
      return parsed.ifEmpty { listOf(fallback) }
    }
  }
}

@Entity(tableName = "message_logs")
data class MessageLogEntity(
  @PrimaryKey(autoGenerate = true) val id: Long = 0,
  val scheduledMessageId: Long? = null,
  val recipientName: String,
  val recipientPhone: String,
  val messageText: String,
  val status: LogStatus,
  val detail: String = "",
  val timestamp: Long = System.currentTimeMillis(),
)

@Entity(tableName = "sms_forward_rules")
data class SmsForwardRuleEntity(
  @PrimaryKey(autoGenerate = true) val id: Long = 0,
  val ruleName: String,
  val recipientId: Long? = null,
  val groupId: Long? = null,
  val groupName: String = "",
  val targetName: String,
  val targetPhone: String,
  val appType: WhatsAppType = WhatsAppType.WHATSAPP,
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
  val simSlotFilter: SimSlotFilter = SimSlotFilter.ALL,
  val includeSenderHeader: Boolean = true,
  val autoTapEnabled: Boolean = true,
  val isEnabled: Boolean = true,
  val forwardedCount: Int = 0,
  val lastForwardedAt: Long? = null,
  val createdAt: Long = System.currentTimeMillis(),
) {
  fun enabledChannels(): List<ForwardChannel> = buildList {
    if (forwardToWhatsApp) {
      add(
        if (appType == WhatsAppType.WHATSAPP_BUSINESS) ForwardChannel.WHATSAPP_BUSINESS
        else ForwardChannel.WHATSAPP
      )
    }
    if (forwardViaSms) add(ForwardChannel.SMS)
    if (forwardViaImo) add(ForwardChannel.IMO)
    if (forwardViaTelegram) add(ForwardChannel.TELEGRAM)
    if (forwardViaMessenger) add(ForwardChannel.MESSENGER)
    if (forwardViaViber) add(ForwardChannel.VIBER)
    if (forwardViaEmail) add(ForwardChannel.EMAIL)
    if (forwardViaWebhook) add(ForwardChannel.WEBHOOK)
  }

  fun destinationForChannel(channel: ForwardChannel): String =
    when (channel) {
      ForwardChannel.WHATSAPP,
      ForwardChannel.WHATSAPP_BUSINESS -> whatsAppPhone.ifBlank { targetPhone }
      ForwardChannel.SMS -> smsPhone.ifBlank { targetPhone }
      ForwardChannel.IMO -> imoPhone.ifBlank { targetPhone }
      ForwardChannel.TELEGRAM ->
        telegramHandle.ifBlank { telegramPhone.ifBlank { targetPhone } }
      ForwardChannel.MESSENGER -> messengerTarget.ifBlank { targetPhone }
      ForwardChannel.VIBER -> viberPhone.ifBlank { targetPhone }
      ForwardChannel.EMAIL -> targetEmail
      ForwardChannel.WEBHOOK -> targetWebhookUrl
    }

  fun phoneForChannel(channel: ForwardChannel): String =
    when (channel) {
      ForwardChannel.WHATSAPP,
      ForwardChannel.WHATSAPP_BUSINESS -> whatsAppPhone.ifBlank { targetPhone }
      ForwardChannel.SMS -> smsPhone.ifBlank { targetPhone }
      ForwardChannel.IMO -> imoPhone.ifBlank { targetPhone }
      ForwardChannel.TELEGRAM -> telegramPhone.ifBlank { targetPhone }
      ForwardChannel.MESSENGER -> messengerTarget.ifBlank { targetPhone }
      ForwardChannel.VIBER -> viberPhone.ifBlank { targetPhone }
      ForwardChannel.EMAIL,
      ForwardChannel.WEBHOOK -> ""
    }
}

@Entity(
  tableName = "incoming_sms",
  indices = [Index(value = ["smsContentKey"], unique = true)],
)
data class IncomingSmsEntity(
  @PrimaryKey(autoGenerate = true) val id: Long = 0,
  val smsContentKey: String,
  val sender: String,
  val body: String,
  val receivedAt: Long,
  val simSlotIndex: Int = 0,
  val targetName: String = "",
  val targetPhone: String = "",
  val sendStatus: SmsSendStatus = SmsSendStatus.PENDING,
  val statusDetail: String = "",
  val updatedAt: Long = System.currentTimeMillis(),
)

@Entity(
  tableName = "pending_webhook_retries",
  indices = [Index(value = ["nextRetryAtMillis"])],
)
data class PendingWebhookRetryEntity(
  @PrimaryKey(autoGenerate = true) val id: Long = 0,
  val targetName: String,
  val webhookUrl: String,
  val event: String,
  val sender: String,
  val message: String,
  val rawBody: String,
  val simSlot: Int = 0,
  val source: String = "",
  val ruleName: String = "",
  val pairingCode: String = "",
  val profileName: String = "",
  val extraHeadersRaw: String = "",
  val customJsonTemplate: String = "",
  val originalTimestampMillis: Long = System.currentTimeMillis(),
  val incomingSmsId: Long = 0L,
  val scheduledMessageId: Long? = null,
  val attemptCount: Int = 0,
  val maxAttempts: Int = 5,
  val nextRetryAtMillis: Long = System.currentTimeMillis(),
  val lastError: String = "",
  val createdAt: Long = System.currentTimeMillis(),
)

@Entity(
  tableName = "extension_profiles",
  indices = [Index(value = ["pairingCode"])],
)
data class ExtensionProfileEntity(
  @PrimaryKey(autoGenerate = true) val id: Long = 0,
  val profileName: String,
  val pairingCode: String,
  val webhookUrl: String = "",
  val simSlotFilter: SimSlotFilter = SimSlotFilter.ALL,
  val senderFilter: String = "",
  val keywordFilter: String = "",
  val onlyOtpMessages: Boolean = true,
  val isEnabled: Boolean = true,
  val forwardedCount: Int = 0,
  val lastForwardedAt: Long? = null,
  val createdAt: Long = System.currentTimeMillis(),
)

@Entity(
  tableName = "webhook_endpoints",
  indices = [Index(value = ["isEnabled"])],
)
data class WebhookEndpointEntity(
  @PrimaryKey(autoGenerate = true) val id: Long = 0,
  val name: String,
  val url: String,
  val isEnabled: Boolean = true,
  val simSlotFilter: SimSlotFilter = SimSlotFilter.ALL,
  val senderFilter: String = "",
  val keywordFilter: String = "",
  val customHeadersRaw: String = "",
  val customJsonTemplate: String = "",
  val useGlobalHeaders: Boolean = true,
  val pairingEnabled: Boolean = false,
  val pairingNumber: String = "",
  val onlyOtpMessages: Boolean = false,
  val forwardedCount: Int = 0,
  val lastStatusCode: Int = 0,
  val lastStatusDetail: String = "",
  val lastForwardedAt: Long? = null,
  val createdAt: Long = System.currentTimeMillis(),
)

@Entity(
  tableName = "local_accounts",
  indices = [Index(value = ["emailNormalized"], unique = true)],
)
data class LocalAccountEntity(
  @PrimaryKey(autoGenerate = true) val id: Long = 0,
  val emailNormalized: String,
  val displayName: String = "",
  val passwordHash: String,
  val passwordSalt: String,
  val recoveryQuestionIndex: Int = 0,
  val recoveryAnswerHash: String = "",
  val recoveryAnswerSalt: String = "",
  val failedAttempts: Int = 0,
  val lockedUntilMillis: Long = 0L,
  val createdAt: Long = System.currentTimeMillis(),
  val updatedAt: Long = System.currentTimeMillis(),
)

