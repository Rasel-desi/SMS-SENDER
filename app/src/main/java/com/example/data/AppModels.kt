package com.example.data

enum class WhatsAppType(val packageName: String) {
  WHATSAPP("com.whatsapp"),
  WHATSAPP_BUSINESS("com.whatsapp.w4b"),
}

enum class ForwardChannel {
  WHATSAPP,
  WHATSAPP_BUSINESS,
  SMS,
  IMO,
  TELEGRAM,
  MESSENGER,
  VIBER,
  EMAIL,
  WEBHOOK,
}

enum class SimSlotFilter {
  ALL,
  SIM_1,
  SIM_2,
  WHATSAPP,
}

enum class RepeatMode {
  ONCE,
  HOURLY,
  DAILY,
  WEEKLY,
}

enum class ScheduleStatus {
  PENDING,
  SENT,
  FAILED,
  PAUSED,
}

enum class LogStatus {
  TRIGGERED,
  AUTO_SENT,
  OPENED_CHAT,
  SMS_FORWARDED,
  SMS_SENT,
  CHANNEL_SENT,
  WEBHOOK_SENT,
  FAILED,
}

enum class SmsSendStatus {
  PENDING,
  SENT_WHATSAPP,
  OPENED_WHATSAPP,
  SENT_SMS,
  SENT_WEBHOOK,
  SENT_BOTH,
  OPENED_APP,
  SENT_AUTO,
  NO_MATCHING_RULE,
  NOT_SENT,
  FAILED,
}

enum class AppLanguage {
  BENGALI,
  ENGLISH,
}

object WebUrlUtils {
  fun normalize(rawUrl: String): String {
    val trimmed = rawUrl.trim()
    if (trimmed.isEmpty()) return ""
    return if (trimmed.contains("://")) {
      trimmed
    } else if (
      !trimmed.any { it.isWhitespace() } &&
        (trimmed.contains(".") ||
          trimmed.equals("localhost", ignoreCase = true) ||
          trimmed.startsWith("localhost:", ignoreCase = true) ||
          trimmed.startsWith("localhost/", ignoreCase = true))
    ) {
      "https://$trimmed"
    } else {
      trimmed
    }
  }

  fun isValid(rawUrl: String): Boolean {
    val normalized = normalize(rawUrl)
    if (normalized.isEmpty() || normalized.any { it.isWhitespace() }) return false
    return try {
      val uri = java.net.URI(normalized)
      val scheme = uri.scheme?.lowercase()
      val host = uri.host?.lowercase() ?: ""
      (scheme == "https" || scheme == "http") &&
        host.isNotBlank() &&
        (host.contains(".") || host == "localhost")
    } catch (_: Exception) {
      false
    }
  }
}

object PhoneUtils {
  fun normalizeDigits(rawPhone: String, defaultCountryCode: String = "880"): String {
    val trimmed = rawPhone.trim()
    val hasPlus = trimmed.startsWith("+")
    val digits = trimmed.filter { it.isDigit() }
    if (digits.isEmpty()) return ""
    return when {
      hasPlus -> digits
      digits.startsWith("00") -> digits.drop(2)
      digits.startsWith("0") && defaultCountryCode == "880" && digits.length == 11 ->
        "88$digits"
      digits.startsWith("0") -> defaultCountryCode + digits.drop(1)
      digits.length <= 10 -> defaultCountryCode + digits
      else -> digits
    }
  }

  fun formatDisplay(digits: String): String {
    val trimmed = digits.trim()
    if (trimmed.isBlank()) return ""
    return if (trimmed.all { it.isDigit() }) "+$trimmed" else trimmed
  }
}
