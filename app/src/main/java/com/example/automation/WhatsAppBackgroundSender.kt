package com.example.automation

import com.example.data.WebUrlUtils
import com.example.data.WebhookHeaderCodec
import com.example.data.WhatsAppBackgroundConfig
import com.example.data.WhatsAppBackgroundProvider
import java.io.OutputStreamWriter
import java.net.HttpURLConnection
import java.net.URL
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONObject

data class WhatsAppBackgroundSendResult(
  val success: Boolean,
  val statusCode: Int,
  val messageId: String = "",
  val deliveryStatus: String = "",
  val detail: String = "",
  val latencyMs: Long = 0L,
)

/**
 * Direct background WhatsApp sender that delivers messages from the app background without
 * opening the WhatsApp app on the device.
 *
 * Supports two real HTTPS backends:
 * 1. Official Meta WhatsApp Business Cloud API (`https://graph.facebook.com/{version}/{phoneNumberId}/messages`)
 * 2. Custom WhatsApp Gateway / Bridge HTTPS endpoint (e.g. Evolution API, Green-API, UltraMsg, or self-hosted bridge)
 */
object WhatsAppBackgroundSender {
  private const val CONNECT_TIMEOUT_MS = 15_000
  private const val READ_TIMEOUT_MS = 15_000
  private const val DEFAULT_GRAPH_API_VERSION = "v21.0"
  private val SAFE_API_VERSION_REGEX = Regex("""^v[0-9]{1,2}\.[0-9]{1,2}$""")
  private val SAFE_PHONE_ID_REGEX = Regex("""^[0-9]{6,30}$""")

  fun sanitizeApiVersion(rawVersion: String): String {
    val clean = rawVersion.trim()
    return if (SAFE_API_VERSION_REGEX.matches(clean)) clean else DEFAULT_GRAPH_API_VERSION
  }

  fun sanitizePhoneNumberId(rawId: String): String =
    rawId.trim().filter { it.isDigit() }.take(30)

  fun buildMetaCloudEndpointUrl(
    phoneNumberId: String,
    apiVersion: String = DEFAULT_GRAPH_API_VERSION,
  ): String {
    val cleanId = sanitizePhoneNumberId(phoneNumberId)
    if (!SAFE_PHONE_ID_REGEX.matches(cleanId)) return ""
    val safeVersion = sanitizeApiVersion(apiVersion)
    return "https://graph.facebook.com/$safeVersion/$cleanId/messages"
  }

  fun buildMetaCloudPayloadJson(phoneDigits: String, messageText: String): String {
    val cleanDigits = phoneDigits.filter { it.isDigit() }
    val escapedBody = WebLinkSender.escapeJsonString(messageText)
    return buildString {
      append('{')
      append("\"messaging_product\":\"whatsapp\",")
      append("\"recipient_type\":\"individual\",")
      append("\"to\":\"").append(cleanDigits).append("\",")
      append("\"type\":\"text\",")
      append("\"text\":{\"preview_url\":false,\"body\":\"").append(escapedBody).append("\"}")
      append('}')
    }
  }

  fun buildCustomGatewayPayloadJson(
    phoneDigits: String,
    messageText: String,
    recipientName: String = "",
    source: String = "sms_sender",
    timestampMillis: Long = System.currentTimeMillis(),
  ): String {
    val cleanDigits = phoneDigits.filter { it.isDigit() }
    return buildString {
      append('{')
      append("\"to\":\"").append(cleanDigits).append("\",")
      append("\"phone\":\"").append(cleanDigits).append("\",")
      append("\"recipientName\":\"").append(WebLinkSender.escapeJsonString(recipientName)).append("\",")
      append("\"message\":\"").append(WebLinkSender.escapeJsonString(messageText)).append("\",")
      append("\"text\":\"").append(WebLinkSender.escapeJsonString(messageText)).append("\",")
      append("\"source\":\"").append(WebLinkSender.escapeJsonString(source)).append("\",")
      append("\"timestamp\":").append(timestampMillis).append(',')
      append("\"app\":\"SMS- Sender\"")
      append('}')
    }
  }

  fun formatBearerOrTokenHeader(headerName: String, rawToken: String): String {
    val cleanToken = WebhookHeaderCodec.sanitizeValue(rawToken)
    if (cleanToken.isEmpty()) return ""
    val isAuthHeader = headerName.equals("Authorization", ignoreCase = true)
    return if (isAuthHeader && !cleanToken.startsWith("Bearer ", ignoreCase = true) && !cleanToken.contains(" ")) {
      "Bearer $cleanToken"
    } else {
      cleanToken
    }
  }

  fun parseApiResponse(
    statusCode: Int,
    responseBody: String,
    provider: WhatsAppBackgroundProvider,
    latencyMs: Long,
  ): WhatsAppBackgroundSendResult {
    val success = statusCode in 200..299
    var messageId = ""
    var deliveryStatus = if (success) "ACCEPTED" else "FAILED"
    var errorDetail = ""

    if (responseBody.isNotBlank()) {
      runCatching {
        val root = JSONObject(responseBody)
        // Meta Cloud API success: {"messages":[{"id":"wamid...","message_status":"accepted"}]}
        val messages = root.optJSONArray("messages")
        if (messages != null && messages.length() > 0) {
          val first = messages.optJSONObject(0)
          messageId = first?.optString("id").orEmpty().trim()
          val metaStatus = first?.optString("message_status").orEmpty().trim()
          if (metaStatus.isNotEmpty()) {
            deliveryStatus = metaStatus.uppercase()
          }
        }
        // Generic custom gateway fields: id / messageId / status
        if (messageId.isEmpty()) {
          messageId =
            root.optString("messageId").ifBlank {
              root.optString("id").ifBlank { root.optString("message_id") }
            }.trim()
        }
        if (success) {
          val customStatus = root.optString("status").trim()
          if (customStatus.isNotEmpty() && deliveryStatus == "ACCEPTED") {
            deliveryStatus = customStatus.uppercase().take(24)
          }
        }
        // Meta Cloud API / Gateway error object
        val errObj = root.optJSONObject("error")
        if (errObj != null) {
          val errMsg = errObj.optString("message").trim()
          val errCode = errObj.optInt("code", 0)
          if (errMsg.isNotEmpty()) {
            errorDetail = if (errCode > 0) "Code $errCode: $errMsg" else errMsg
          }
        } else if (!success) {
          val topMsg = root.optString("message").ifBlank { root.optString("error") }.trim()
          if (topMsg.isNotEmpty()) {
            errorDetail = topMsg
          }
        }
      }
    }

    val providerLabel =
      when (provider) {
        WhatsAppBackgroundProvider.META_CLOUD_API -> "WhatsApp Cloud API"
        WhatsAppBackgroundProvider.CUSTOM_GATEWAY -> "WhatsApp Gateway"
      }

    val detail =
      if (success) {
        val idPart = if (messageId.isNotEmpty()) " • ID: ${messageId.take(22)}" else ""
        "$providerLabel $deliveryStatus (HTTP $statusCode$idPart • ${latencyMs}ms)"
      } else {
        val reason = errorDetail.ifBlank { responseBody.trim().take(120).ifBlank { "HTTP $statusCode" } }
        "$providerLabel failed (HTTP $statusCode): $reason"
      }

    return WhatsAppBackgroundSendResult(
      success = success,
      statusCode = statusCode,
      messageId = messageId,
      deliveryStatus = deliveryStatus,
      detail = detail,
      latencyMs = latencyMs,
    )
  }

  suspend fun send(
    config: WhatsAppBackgroundConfig,
    phoneDigits: String,
    messageText: String,
    recipientName: String = "",
    source: String = "sms_sender",
    timestampMillis: Long = System.currentTimeMillis(),
  ): WhatsAppBackgroundSendResult =
    withContext(Dispatchers.IO) {
      val startNanos = System.nanoTime()
      val cleanDigits = phoneDigits.filter { it.isDigit() }
      if (cleanDigits.length < 6) {
        return@withContext WhatsAppBackgroundSendResult(
          success = false,
          statusCode = 0,
          deliveryStatus = "FAILED",
          detail = "Invalid WhatsApp recipient phone number",
        )
      }
      if (messageText.isBlank()) {
        return@withContext WhatsAppBackgroundSendResult(
          success = false,
          statusCode = 0,
          deliveryStatus = "FAILED",
          detail = "Message text is empty",
        )
      }
      if (!config.isConfigured) {
        return@withContext WhatsAppBackgroundSendResult(
          success = false,
          statusCode = 0,
          deliveryStatus = "NOT_CONFIGURED",
          detail = "Background WhatsApp API credentials not configured in Settings",
        )
      }

      val targetUrl: String
      val payloadJson: String
      val authHeaderName: String
      val authHeaderValue: String

      when (config.provider) {
        WhatsAppBackgroundProvider.META_CLOUD_API -> {
          targetUrl = buildMetaCloudEndpointUrl(config.phoneNumberId, config.apiVersion)
          if (targetUrl.isEmpty()) {
            return@withContext WhatsAppBackgroundSendResult(
              success = false,
              statusCode = 0,
              deliveryStatus = "FAILED",
              detail = "Invalid Meta WhatsApp Phone Number ID (digits only)",
            )
          }
          payloadJson = buildMetaCloudPayloadJson(cleanDigits, messageText)
          authHeaderName = "Authorization"
          authHeaderValue = formatBearerOrTokenHeader("Authorization", config.accessToken)
        }
        WhatsAppBackgroundProvider.CUSTOM_GATEWAY -> {
          targetUrl = WebUrlUtils.normalize(config.customGatewayUrl)
          if (!WebUrlUtils.isValid(targetUrl)) {
            return@withContext WhatsAppBackgroundSendResult(
              success = false,
              statusCode = 0,
              deliveryStatus = "FAILED",
              detail = "Invalid Custom WhatsApp Gateway URL",
            )
          }
          payloadJson =
            buildCustomGatewayPayloadJson(
              phoneDigits = cleanDigits,
              messageText = messageText,
              recipientName = recipientName,
              source = source,
              timestampMillis = timestampMillis,
            )
          val rawHeaderName = config.customAuthHeader.trim().ifBlank { "Authorization" }
          authHeaderName =
            if (WebhookHeaderCodec.isValidHeaderName(rawHeaderName)) rawHeaderName else "Authorization"
          authHeaderValue = formatBearerOrTokenHeader(authHeaderName, config.accessToken)
        }
      }

      var connection: HttpURLConnection? = null
      try {
        val url = URL(targetUrl)
        connection =
          (url.openConnection() as HttpURLConnection).apply {
            requestMethod = "POST"
            connectTimeout = CONNECT_TIMEOUT_MS
            readTimeout = READ_TIMEOUT_MS
            doOutput = true
            setRequestProperty("Content-Type", "application/json; charset=UTF-8")
            setRequestProperty("Accept", "application/json")
            setRequestProperty("User-Agent", "SMS-Sender-Android/2.2")
            if (authHeaderValue.isNotEmpty()) {
              setRequestProperty(authHeaderName, authHeaderValue)
            }
          }

        OutputStreamWriter(connection.outputStream, Charsets.UTF_8).use { writer ->
          writer.write(payloadJson)
          writer.flush()
        }

        val statusCode = connection.responseCode
        val stream = if (statusCode in 200..299) connection.inputStream else connection.errorStream
        val responseBody =
          stream?.bufferedReader(Charsets.UTF_8)?.use { it.readText().take(2048) }.orEmpty()
        val latencyMs = ((System.nanoTime() - startNanos) / 1_000_000L).coerceAtLeast(1L)

        parseApiResponse(
          statusCode = statusCode,
          responseBody = responseBody,
          provider = config.provider,
          latencyMs = latencyMs,
        )
      } catch (e: Exception) {
        val latencyMs = ((System.nanoTime() - startNanos) / 1_000_000L).coerceAtLeast(1L)
        WhatsAppBackgroundSendResult(
          success = false,
          statusCode = 0,
          deliveryStatus = "FAILED",
          detail = e.message?.take(140) ?: "Background WhatsApp network error",
          latencyMs = latencyMs,
        )
      } finally {
        connection?.disconnect()
      }
    }
}
