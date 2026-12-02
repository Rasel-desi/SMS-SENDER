package com.example.automation

import android.content.Context
import android.content.SharedPreferences
import com.example.data.ForwardChannel
import com.example.data.WhatsAppType

data class AutoSendTicket(
  val ticketId: String,
  val scheduleId: Long,
  val incomingSmsId: Long,
  val alsoSentSms: Boolean,
  val recipientName: String,
  val recipientPhone: String,
  val messageText: String,
  val targetPackage: String,
  val channel: ForwardChannel,
  val autoReturnAfterSend: Boolean,
  val expiresAtMillis: Long,
)

object AutoSendStateManager {
  private const val PREFS_NAME = "barta_auto_send_ticket"
  private const val KEY_TICKET_ID = "ticket_id"
  private const val KEY_SCHEDULE_ID = "schedule_id"
  private const val KEY_INCOMING_SMS_ID = "incoming_sms_id"
  private const val KEY_ALSO_SENT_SMS = "also_sent_sms"
  private const val KEY_RECIPIENT_NAME = "recipient_name"
  private const val KEY_RECIPIENT_PHONE = "recipient_phone"
  private const val KEY_MESSAGE_TEXT = "message_text"
  private const val KEY_TARGET_PACKAGE = "target_package"
  private const val KEY_CHANNEL = "channel"
  private const val KEY_AUTO_RETURN = "auto_return"
  private const val KEY_EXPIRES_AT = "expires_at"
  private const val ECHO_PREFS_NAME = "barta_recent_echo_guard"
  private const val KEY_LAST_ECHO_HASH = "last_echo_hash"
  private const val KEY_LAST_ECHO_AT = "last_echo_at"

  private fun prefs(context: Context): SharedPreferences =
    context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

  private fun echoPrefs(context: Context): SharedPreferences =
    context.applicationContext.getSharedPreferences(ECHO_PREFS_NAME, Context.MODE_PRIVATE)

  @Synchronized
  fun recordRecentForwardedBody(context: Context, text: String, nowMillis: Long = System.currentTimeMillis()) {
    val clean = text.trim()
    if (clean.isEmpty()) return
    echoPrefs(context)
      .edit()
      .putInt(KEY_LAST_ECHO_HASH, clean.hashCode())
      .putLong(KEY_LAST_ECHO_AT, nowMillis)
      .apply()
  }

  @Synchronized
  fun isRecentForwardedEcho(
    context: Context,
    text: String,
    nowMillis: Long = System.currentTimeMillis(),
    windowMs: Long = 15_000L,
  ): Boolean {
    val clean = text.trim()
    if (clean.isEmpty()) return false
    val sp = echoPrefs(context)
    val savedAt = sp.getLong(KEY_LAST_ECHO_AT, 0L)
    if (nowMillis - savedAt !in 0L..windowMs) return false
    return sp.getInt(KEY_LAST_ECHO_HASH, 0) == clean.hashCode()
  }

  @Synchronized
  fun armAutoSend(
    context: Context,
    scheduleId: Long,
    incomingSmsId: Long = 0L,
    alsoSentSms: Boolean = false,
    recipientName: String,
    recipientPhone: String,
    messageText: String,
    appType: WhatsAppType,
    autoReturnAfterSend: Boolean,
    ttlMillis: Long = 25_000L,
  ): AutoSendTicket {
    val channel =
      if (appType == WhatsAppType.WHATSAPP_BUSINESS) ForwardChannel.WHATSAPP_BUSINESS
      else ForwardChannel.WHATSAPP
    return armAutoSendForPackage(
      context = context,
      scheduleId = scheduleId,
      incomingSmsId = incomingSmsId,
      alsoSentSms = alsoSentSms,
      recipientName = recipientName,
      recipientPhone = recipientPhone,
      messageText = messageText,
      targetPackage = appType.packageName,
      channel = channel,
      autoReturnAfterSend = autoReturnAfterSend,
      ttlMillis = ttlMillis,
    )
  }

  @Synchronized
  fun armAutoSendForPackage(
    context: Context,
    scheduleId: Long,
    incomingSmsId: Long = 0L,
    alsoSentSms: Boolean = false,
    recipientName: String,
    recipientPhone: String,
    messageText: String,
    targetPackage: String,
    channel: ForwardChannel,
    autoReturnAfterSend: Boolean,
    ttlMillis: Long = 25_000L,
  ): AutoSendTicket {
    val ticket =
      AutoSendTicket(
        ticketId = "${System.currentTimeMillis()}_${scheduleId}_${incomingSmsId}",
        scheduleId = scheduleId,
        incomingSmsId = incomingSmsId,
        alsoSentSms = alsoSentSms,
        recipientName = recipientName,
        recipientPhone = recipientPhone,
        messageText = messageText,
        targetPackage = targetPackage,
        channel = channel,
        autoReturnAfterSend = autoReturnAfterSend,
        expiresAtMillis = System.currentTimeMillis() + ttlMillis,
      )
    prefs(context)
      .edit()
      .putString(KEY_TICKET_ID, ticket.ticketId)
      .putLong(KEY_SCHEDULE_ID, ticket.scheduleId)
      .putLong(KEY_INCOMING_SMS_ID, ticket.incomingSmsId)
      .putBoolean(KEY_ALSO_SENT_SMS, ticket.alsoSentSms)
      .putString(KEY_RECIPIENT_NAME, ticket.recipientName)
      .putString(KEY_RECIPIENT_PHONE, ticket.recipientPhone)
      .putString(KEY_MESSAGE_TEXT, ticket.messageText)
      .putString(KEY_TARGET_PACKAGE, ticket.targetPackage)
      .putString(KEY_CHANNEL, ticket.channel.name)
      .putBoolean(KEY_AUTO_RETURN, ticket.autoReturnAfterSend)
      .putLong(KEY_EXPIRES_AT, ticket.expiresAtMillis)
      .apply()
    return ticket
  }

  @Synchronized
  fun getActiveTicket(context: Context, currentPackage: String? = null): AutoSendTicket? {
    val sp = prefs(context)
    val ticketId = sp.getString(KEY_TICKET_ID, null) ?: return null
    val expiresAt = sp.getLong(KEY_EXPIRES_AT, 0L)
    if (System.currentTimeMillis() > expiresAt) {
      clear(context)
      return null
    }
    val targetPkg = sp.getString(KEY_TARGET_PACKAGE, null) ?: return null
    if (currentPackage != null && currentPackage != targetPkg) {
      return null
    }
    val channelName = sp.getString(KEY_CHANNEL, ForwardChannel.WHATSAPP.name)
    val channel =
      runCatching { ForwardChannel.valueOf(channelName ?: ForwardChannel.WHATSAPP.name) }
        .getOrDefault(ForwardChannel.WHATSAPP)
    return AutoSendTicket(
      ticketId = ticketId,
      scheduleId = sp.getLong(KEY_SCHEDULE_ID, -1L),
      incomingSmsId = sp.getLong(KEY_INCOMING_SMS_ID, 0L),
      alsoSentSms = sp.getBoolean(KEY_ALSO_SENT_SMS, false),
      recipientName = sp.getString(KEY_RECIPIENT_NAME, "").orEmpty(),
      recipientPhone = sp.getString(KEY_RECIPIENT_PHONE, "").orEmpty(),
      messageText = sp.getString(KEY_MESSAGE_TEXT, "").orEmpty(),
      targetPackage = targetPkg,
      channel = channel,
      autoReturnAfterSend = sp.getBoolean(KEY_AUTO_RETURN, true),
      expiresAtMillis = expiresAt,
    )
  }

  @Synchronized
  fun consumeTicket(context: Context, ticketId: String): Boolean {
    val current = prefs(context).getString(KEY_TICKET_ID, null)
    if (current == ticketId) {
      clear(context)
      return true
    }
    return false
  }

  @Synchronized
  fun clear(context: Context) {
    prefs(context).edit().clear().apply()
  }
}
