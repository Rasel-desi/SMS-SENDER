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
  WHATSAPP_API_SENT,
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

data class WebhookRequestConfig(
  val authHeaderName: String = "Authorization",
  val secretToken: String = "",
  val customHeadersRaw: String = "",
  val customJsonTemplate: String = "",
  val pairingEnabled: Boolean = false,
  val defaultPairingNumber: String = "",
) {
  val effectivePairingNumber: String
    get() = if (pairingEnabled) PairingNumberUtils.sanitize(defaultPairingNumber) else ""

  val hasCustomConfig: Boolean
    get() =
      secretToken.isNotBlank() ||
        customHeadersRaw.isNotBlank() ||
        customJsonTemplate.isNotBlank() ||
        (pairingEnabled && defaultPairingNumber.isNotBlank())
}

object PairingNumberUtils {
  private val VALID_PAIRING_REGEX = Regex("""^[A-Za-z0-9_\-.]{2,40}$""")
  private val secureRandom = java.security.SecureRandom()

  fun sanitize(raw: String): String =
    raw.replace("\r", "").replace("\n", "").trim().take(40)

  fun isValid(raw: String): Boolean {
    val clean = sanitize(raw)
    return clean.isNotEmpty() && VALID_PAIRING_REGEX.matches(clean)
  }

  fun generateSixDigitCode(): String = (100_000 + secureRandom.nextInt(900_000)).toString()
}

data class WebhookHeaderEntry(
  val name: String,
  val value: String,
)

object WebhookHeaderCodec {
  private val VALID_NAME_REGEX = Regex("""^[!#$%&'*+\-.^_`|~0-9A-Za-z]+$""")
  private val FORBIDDEN_NAMES = setOf("host", "content-length", "transfer-encoding")
  private val SENSITIVE_KEYWORDS = listOf("auth", "token", "secret", "key", "password", "cookie")

  fun isValidHeaderName(name: String): Boolean {
    val clean = name.trim()
    return clean.isNotEmpty() &&
      VALID_NAME_REGEX.matches(clean) &&
      clean.lowercase() !in FORBIDDEN_NAMES
  }

  fun sanitizeValue(value: String): String =
    value.replace("\r", "").replace("\n", "").trim()

  fun isSensitiveHeader(name: String): Boolean {
    val lower = name.trim().lowercase()
    return SENSITIVE_KEYWORDS.any { lower.contains(it) }
  }

  fun maskValue(value: String): String {
    val clean = value.trim()
    if (clean.isEmpty()) return ""
    if (clean.length <= 6) return "••••••"
    return "${clean.take(4)}••••${clean.takeLast(2)}"
  }

  fun parseLines(raw: String): List<WebhookHeaderEntry> {
    if (raw.isBlank()) return emptyList()
    val result = mutableListOf<WebhookHeaderEntry>()
    raw.lineSequence()
      .map { it.trim() }
      .filter { it.isNotEmpty() && !it.startsWith("#") }
      .forEach { line ->
        val sep = line.indexOf(':')
        if (sep > 0) {
          val name = line.substring(0, sep).trim()
          val value = sanitizeValue(line.substring(sep + 1))
          if (isValidHeaderName(name)) {
            result.removeAll { it.name.equals(name, ignoreCase = true) }
            result.add(WebhookHeaderEntry(name = name, value = value))
          }
        }
      }
    return result
  }

  fun serializeLines(entries: List<WebhookHeaderEntry>): String =
    entries
      .mapNotNull { entry ->
        val cleanName = entry.name.trim()
        val cleanVal = sanitizeValue(entry.value)
        if (isValidHeaderName(cleanName)) "$cleanName: $cleanVal" else null
      }
      .joinToString("\n")
}

sealed interface WebhookTestState {
  data object Idle : WebhookTestState

  data class Sending(val endpointId: Long?) : WebhookTestState

  data class Result(
    val endpointId: Long?,
    val endpointName: String,
    val url: String,
    val success: Boolean,
    val statusCode: Int,
    val latencyMs: Long,
    val detail: String,
    val testedAtMillis: Long = System.currentTimeMillis(),
  ) : WebhookTestState
}

enum class WhatsAppBackgroundProvider {
  META_CLOUD_API,
  CUSTOM_GATEWAY,
}

data class WhatsAppBackgroundConfig(
  val enabled: Boolean = false,
  val provider: WhatsAppBackgroundProvider = WhatsAppBackgroundProvider.META_CLOUD_API,
  val phoneNumberId: String = "",
  val accessToken: String = "",
  val apiVersion: String = "v21.0",
  val customGatewayUrl: String = "",
  val customAuthHeader: String = "Authorization",
) {
  val isConfigured: Boolean
    get() =
      when (provider) {
        WhatsAppBackgroundProvider.META_CLOUD_API ->
          phoneNumberId.trim().isNotEmpty() && accessToken.trim().isNotEmpty()
        WhatsAppBackgroundProvider.CUSTOM_GATEWAY ->
          WebUrlUtils.isValid(customGatewayUrl)
      }

  val isActiveAndReady: Boolean
    get() = enabled && isConfigured
}

sealed interface WhatsAppBgTestState {
  data object Idle : WhatsAppBgTestState

  data object Sending : WhatsAppBgTestState

  data class Result(
    val recipientPhone: String,
    val success: Boolean,
    val statusCode: Int,
    val messageId: String,
    val deliveryStatus: String,
    val latencyMs: Long,
    val detail: String,
    val testedAtMillis: Long = System.currentTimeMillis(),
  ) : WhatsAppBgTestState
}

enum class AppThemeMode {
  LIGHT,
  DARK,
}

data class DeveloperInfo(
  val name: String = "মোঃ মনিরুজ্জামান রাসেল",
  val role: String = "Android & Automation Developer",
  val email: String = "017rasel@gmail.com",
  val phone: String = "",
  val website: String = "",
)

enum class DemoCheckStatus {
  PASS,
  WARNING,
  FAIL,
}

data class DemoTestCheckItem(
  val id: String,
  val title: String,
  val detail: String,
  val status: DemoCheckStatus,
)

data class DemoTestReport(
  val sampleSender: String,
  val sampleMessage: String,
  val extractedOtp: String,
  val items: List<DemoTestCheckItem>,
  val runAtMillis: Long = System.currentTimeMillis(),
) {
  val passedCount: Int
    get() = items.count { it.status == DemoCheckStatus.PASS }
}

data class AppUpdateInfo(
  val versionCode: Int = 0,
  val versionName: String = "",
  val updateUrl: String = "",
  val changelog: String = "",
  val isMandatory: Boolean = false,
) {
  val displayVersion: String
    get() {
      val cleanName = versionName.trim().removePrefix("v").removePrefix("V")
      return when {
        cleanName.isNotBlank() && versionCode > 0 -> "v$cleanName (Build $versionCode)"
        cleanName.isNotBlank() -> "v$cleanName"
        versionCode > 0 -> "Build $versionCode"
        else -> ""
      }
    }
}

sealed interface AppUpdateState {
  data object Idle : AppUpdateState

  data object Checking : AppUpdateState

  data object NotConfigured : AppUpdateState

  data class UpToDate(val checkedAtMillis: Long = System.currentTimeMillis()) : AppUpdateState

  data class UpdateAvailable(
    val info: AppUpdateInfo,
    val checkedAtMillis: Long = System.currentTimeMillis(),
  ) : AppUpdateState

  data class Error(
    val message: String,
    val checkedAtMillis: Long = System.currentTimeMillis(),
  ) : AppUpdateState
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
