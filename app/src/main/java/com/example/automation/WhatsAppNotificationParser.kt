package com.example.automation

data class ParsedIncomingMessage(
  val sender: String,
  val body: String,
  val sourceSlot: Int,
)

object WhatsAppNotificationParser {
  private val ignoredTitles =
    setOf(
      "whatsapp",
      "whatsapp business",
      "finished backup",
      "backup in progress",
      "checking for new messages",
      "linked devices",
    )

  private val ignoredBodyPrefixes =
    listOf(
      "📩 sms from ",
      "💬 whatsapp from ",
      "💬 wa business from ",
      "checking for new messages",
      "whatsapp web is currently active",
      "backup in progress",
      "restoring media",
      "waiting for this message",
      "incoming voice call",
      "incoming video call",
      "ongoing voice call",
      "ongoing video call",
      "ringing",
      "calling",
      "missed voice call",
      "missed video call",
      "deleting messages",
    )

  private val summaryBodyRegex =
    Regex("""^\d+\s+(new\s+)?messages?(\s+from\s+\d+\s+chats?)?$""", RegexOption.IGNORE_CASE)

  fun sourceSlotForPackage(packageName: String?): Int? =
    when (packageName) {
      "com.whatsapp" -> SimSlotResolver.SOURCE_WHATSAPP
      "com.whatsapp.w4b" -> SimSlotResolver.SOURCE_WHATSAPP_BUSINESS
      else -> null
    }

  fun parseRawMessage(
    packageName: String?,
    title: String?,
    text: String?,
    bigText: String? = null,
    conversationTitle: String? = null,
    lastMessageSender: String? = null,
    lastMessageText: String? = null,
  ): ParsedIncomingMessage? {
    val sourceSlot = sourceSlotForPackage(packageName) ?: return null

    val rawBody =
      listOfNotNull(
        lastMessageText?.trim()?.takeIf { it.isNotEmpty() },
        bigText?.trim()?.takeIf { it.isNotEmpty() },
        text?.trim()?.takeIf { it.isNotEmpty() },
      ).firstOrNull() ?: return null

    val cleanTitle = title?.trim().orEmpty()
    val cleanConv = conversationTitle?.trim().orEmpty()
    val cleanMsgSender = lastMessageSender?.trim().orEmpty()

    val resolvedSender =
      when {
        cleanConv.isNotEmpty() &&
          cleanMsgSender.isNotEmpty() &&
          !cleanConv.equals(cleanMsgSender, ignoreCase = true) -> "$cleanConv: $cleanMsgSender"
        cleanMsgSender.isNotEmpty() -> cleanMsgSender
        cleanConv.isNotEmpty() -> cleanConv
        else -> cleanTitle
      }.trim()

    if (resolvedSender.isEmpty()) return null
    if (isIgnorableNotification(resolvedSender, rawBody)) return null

    return ParsedIncomingMessage(
      sender = resolvedSender,
      body = rawBody,
      sourceSlot = sourceSlot,
    )
  }

  fun isIgnorableNotification(sender: String, body: String): Boolean {
    val cleanSender = sender.trim().lowercase()
    val cleanBody = body.trim().lowercase()
    if (cleanSender.isEmpty() || cleanBody.isEmpty()) return true
    if (cleanSender in ignoredTitles) return true
    if (ignoredBodyPrefixes.any { cleanBody.startsWith(it) }) return true
    if (summaryBodyRegex.matches(cleanBody)) return true
    return false
  }
}
