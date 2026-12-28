package com.example.automation

import android.content.Context
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import com.example.data.PairingNumberUtils
import com.example.data.WebUrlUtils
import com.example.data.WebhookRequestConfig
import java.io.OutputStreamWriter
import java.net.HttpURLConnection
import java.net.URL
import java.net.URLEncoder
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

data class WebLinkSendResult(
  val success: Boolean,
  val statusCode: Int,
  val detail: String,
  val latencyMs: Long = 0L,
)

object WebLinkSender {
  private const val CONNECT_TIMEOUT_MS = 15_000
  private const val READ_TIMEOUT_MS = 15_000

  const val EXTENSION_OTP_TEMPLATE =
    """{"pairingNumber":"{{pairingNumber}}","pairingCode":"{{pairingCode}}","profileName":"{{profileName}}","sender":"{{sender}}","message":"{{rawBody}}","otp":"{{otp}}","sim":{{simSlot}},"source":"{{source}}","timestamp":{{timestamp}}}"""

  const val SIMPLE_TEXT_TEMPLATE =
    """{"text":"{{message}}","from":"{{sender}}"}"""

  val PLACEHOLDER_TOKENS =
    listOf(
      "{{pairingNumber}}",
      "{{pairingCode}}",
      "{{profileName}}",
      "{{otp}}",
      "{{sender}}",
      "{{rawBody}}",
      "{{message}}",
      "{{simSlot}}",
      "{{source}}",
      "{{ruleName}}",
      "{{recipientName}}",
      "{{timestamp}}",
      "{{event}}",
    )

  private val OTP_KEYWORD_REGEX =
    Regex(
      """(?i)(?:otp|code|pin|verification|verify|passcode|কোড|ওটিপি)\s*(?:is|:|-|হলো|হল)?\s*([0-9]{4,8})\b"""
    )
  private val OTP_STANDALONE_REGEX = Regex("""(?<!\d)([0-9]{4,8})(?!\d)""")
  private val VALID_HEADER_NAME_REGEX = Regex("""^[!#$%&'*+\-.^_`|~0-9A-Za-z]+$""")

  fun isNetworkAvailable(context: Context): Boolean {
    return runCatching {
        val cm = context.getSystemService(Context.CONNECTIVITY_SERVICE) as? ConnectivityManager
        val network = cm?.activeNetwork ?: return@runCatching false
        val capabilities = cm.getNetworkCapabilities(network) ?: return@runCatching false
        capabilities.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET)
      }
      .getOrDefault(true)
  }

  fun extractOtpCode(text: String): String {
    if (text.isBlank()) return ""
    OTP_KEYWORD_REGEX.find(text)?.groupValues?.getOrNull(1)?.let { return it }
    return OTP_STANDALONE_REGEX.find(text)?.groupValues?.getOrNull(1).orEmpty()
  }

  fun escapeJsonString(value: String): String {
    val sb = StringBuilder(value.length + 16)
    for (ch in value) {
      when (ch) {
        '\\' -> sb.append("\\\\")
        '"' -> sb.append("\\\"")
        '\b' -> sb.append("\\b")
        '\u000C' -> sb.append("\\f")
        '\n' -> sb.append("\\n")
        '\r' -> sb.append("\\r")
        '\t' -> sb.append("\\t")
        else -> {
          if (ch.code < 0x20) {
            sb.append(String.format("\\u%04x", ch.code))
          } else {
            sb.append(ch)
          }
        }
      }
    }
    return sb.toString()
  }

  fun parseCustomHeaders(config: WebhookRequestConfig): Map<String, String> {
    val headers = LinkedHashMap<String, String>()
    config.customHeadersRaw
      .lineSequence()
      .map { it.trim() }
      .filter { it.isNotEmpty() && !it.startsWith("#") }
      .forEach { line ->
        val sepIndex = line.indexOf(':')
        if (sepIndex > 0) {
          val name = line.substring(0, sepIndex).trim()
          val value = line.substring(sepIndex + 1).trim().replace("\r", "").replace("\n", "")
          if (
            VALID_HEADER_NAME_REGEX.matches(name) &&
              !name.equals("Content-Length", ignoreCase = true) &&
              !name.equals("Host", ignoreCase = true) &&
              !name.equals("Transfer-Encoding", ignoreCase = true)
          ) {
            headers[name] = value
          }
        }
      }

    val token = config.secretToken.trim().replace("\r", "").replace("\n", "")
    if (token.isNotEmpty()) {
      val headerName = config.authHeaderName.trim().ifBlank { "Authorization" }
      if (
        VALID_HEADER_NAME_REGEX.matches(headerName) &&
          !headerName.equals("Content-Length", ignoreCase = true) &&
          !headerName.equals("Host", ignoreCase = true) &&
          !headerName.equals("Transfer-Encoding", ignoreCase = true)
      ) {
        headers[headerName] = token
      }
    }
    return headers
  }

  fun mergeRequestConfig(
    globalConfig: WebhookRequestConfig,
    extraHeadersRaw: String = "",
    customJsonTemplate: String = "",
    useGlobalHeaders: Boolean = true,
  ): WebhookRequestConfig {
    val combinedHeaders = LinkedHashMap<String, String>()
    if (useGlobalHeaders) {
      combinedHeaders.putAll(parseCustomHeaders(globalConfig))
    }
    if (extraHeadersRaw.isNotBlank()) {
      combinedHeaders.putAll(
        parseCustomHeaders(WebhookRequestConfig(customHeadersRaw = extraHeadersRaw))
      )
    }
    val serializedHeaders =
      combinedHeaders.entries.joinToString("\n") { (k, v) -> "$k: $v" }
    val resolvedTemplate =
      customJsonTemplate.trim().ifBlank { globalConfig.customJsonTemplate.trim() }
    return WebhookRequestConfig(
      authHeaderName = "Authorization",
      secretToken = "",
      customHeadersRaw = serializedHeaders,
      customJsonTemplate = resolvedTemplate,
      pairingEnabled = globalConfig.pairingEnabled,
      defaultPairingNumber = globalConfig.defaultPairingNumber,
    )
  }

  fun resolveEffectivePairingCode(
    explicitPairingCode: String = "",
    config: WebhookRequestConfig = WebhookRequestConfig(),
  ): String {
    val explicit = PairingNumberUtils.sanitize(explicitPairingCode)
    if (explicit.isNotEmpty()) return explicit
    return config.effectivePairingNumber
  }

  fun buildRequestHeaders(
    config: WebhookRequestConfig = WebhookRequestConfig(),
    pairingCode: String = "",
    profileName: String = "",
  ): Map<String, String> {
    val headers = LinkedHashMap<String, String>()
    headers.putAll(parseCustomHeaders(config))
    val cleanPairingCode = resolveEffectivePairingCode(pairingCode, config)
    if (cleanPairingCode.isNotEmpty()) {
      headers["X-Pairing-Code"] = cleanPairingCode
      headers["X-Pairing-Number"] = cleanPairingCode
    }
    val cleanProfileName = profileName.trim().replace("\r", "").replace("\n", "")
    if (cleanProfileName.isNotEmpty()) {
      headers["X-Profile-Name"] = cleanProfileName
    }
    return headers
  }

  fun resolveTargetUrl(
    rawUrl: String,
    pairingCode: String = "",
    profileName: String = "",
  ): String {
    val cleanPairing = PairingNumberUtils.sanitize(pairingCode)
    val encodedPairing =
      URLEncoder.encode(cleanPairing, "UTF-8").replace("+", "%20")
    val encodedProfile =
      URLEncoder.encode(profileName.trim(), "UTF-8").replace("+", "%20")
    val substituted =
      rawUrl
        .trim()
        .replace("{{pairingCode}}", encodedPairing)
        .replace("{{pairingNumber}}", encodedPairing)
        .replace("{{profileName}}", encodedProfile)
    return WebUrlUtils.normalize(substituted)
  }

  fun buildPayloadJson(
    config: WebhookRequestConfig = WebhookRequestConfig(),
    event: String,
    sender: String,
    message: String,
    rawBody: String = message,
    simSlot: Int = 0,
    source: String = "",
    recipientName: String = "",
    ruleName: String = "",
    pairingCode: String = "",
    profileName: String = "",
    timestampMillis: Long = System.currentTimeMillis(),
  ): String {
    val otp = extractOtpCode(rawBody.ifBlank { message })
    val effectivePairing = resolveEffectivePairingCode(pairingCode, config)
    val template = config.customJsonTemplate.trim()
    if (template.isEmpty()) {
      return buildString {
        append('{')
        append("\"event\":\"").append(escapeJsonString(event)).append("\",")
        append("\"pairingNumber\":\"").append(escapeJsonString(effectivePairing)).append("\",")
        append("\"pairingCode\":\"").append(escapeJsonString(effectivePairing)).append("\",")
        append("\"profileName\":\"").append(escapeJsonString(profileName.trim())).append("\",")
        append("\"sender\":\"").append(escapeJsonString(sender)).append("\",")
        append("\"message\":\"").append(escapeJsonString(message)).append("\",")
        append("\"rawBody\":\"").append(escapeJsonString(rawBody)).append("\",")
        append("\"otp\":\"").append(escapeJsonString(otp)).append("\",")
        append("\"simSlot\":").append(simSlot).append(',')
        append("\"source\":\"").append(escapeJsonString(source)).append("\",")
        append("\"recipientName\":\"").append(escapeJsonString(recipientName)).append("\",")
        append("\"ruleName\":\"").append(escapeJsonString(ruleName)).append("\",")
        append("\"timestamp\":").append(timestampMillis).append(',')
        append("\"app\":\"SMS- Sender\"")
        append('}')
      }
    }

    return template
      .replace("{{event}}", escapeJsonString(event))
      .replace("{{pairingNumber}}", escapeJsonString(effectivePairing))
      .replace("{{pairingCode}}", escapeJsonString(effectivePairing))
      .replace("{{profileName}}", escapeJsonString(profileName.trim()))
      .replace("{{sender}}", escapeJsonString(sender))
      .replace("{{message}}", escapeJsonString(message))
      .replace("{{rawBody}}", escapeJsonString(rawBody))
      .replace("{{otp}}", escapeJsonString(otp))
      .replace("{{simSlot}}", simSlot.toString())
      .replace("{{source}}", escapeJsonString(source))
      .replace("{{recipientName}}", escapeJsonString(recipientName))
      .replace("{{ruleName}}", escapeJsonString(ruleName))
      .replace("{{timestamp}}", timestampMillis.toString())
      .replace("{{app}}", "SMS- Sender")
  }

  fun previewSamplePayload(
    template: String,
    samplePairingNumber: String = "PAIR-101",
  ): String {
    val cleanPairing = PairingNumberUtils.sanitize(samplePairingNumber).ifBlank { "PAIR-101" }
    val sampleConfig = WebhookRequestConfig(customJsonTemplate = template)
    return buildPayloadJson(
      config = sampleConfig,
      event = "webhook_otp_pairing",
      sender = "IVAC-BD",
      message = "SMS from IVAC-BD (SIM 1)\n\nYour OTP is 482910",
      rawBody = "Your OTP is 482910",
      simSlot = 1,
      source = "sms",
      recipientName = "Profile 1 [$cleanPairing]",
      ruleName = "Profile 1",
      pairingCode = cleanPairing,
      profileName = "Profile 1",
      timestampMillis = 1_700_000_000_000L,
    )
  }

  fun validateTemplate(template: String): Boolean {
    if (template.isBlank()) return true
    return isValidJson(previewSamplePayload(template))
  }

  fun isValidJson(input: String): Boolean {
    val trimmed = input.trim()
    if (trimmed.isEmpty()) return false
    val first = trimmed[0]
    if (first != '{' && first != '[') return false
    val parser = JsonSyntaxValidator(trimmed)
    return parser.parseRoot()
  }

  suspend fun send(
    url: String,
    event: String,
    sender: String,
    message: String,
    rawBody: String = message,
    simSlot: Int = 0,
    source: String = "",
    recipientName: String = "",
    ruleName: String = "",
    pairingCode: String = "",
    profileName: String = "",
    timestampMillis: Long = System.currentTimeMillis(),
    config: WebhookRequestConfig = WebhookRequestConfig(),
  ): WebLinkSendResult =
    withContext(Dispatchers.IO) {
      val effectivePairing = resolveEffectivePairingCode(pairingCode, config)
      val normalizedUrl =
        resolveTargetUrl(url, pairingCode = effectivePairing, profileName = profileName)
      if (!WebUrlUtils.isValid(normalizedUrl)) {
        return@withContext WebLinkSendResult(
          success = false,
          statusCode = 0,
          detail = "Invalid web link URL",
        )
      }

      val payloadBody =
        buildPayloadJson(
          config = config,
          event = event,
          sender = sender,
          message = message,
          rawBody = rawBody,
          simSlot = simSlot,
          source = source,
          recipientName = recipientName,
          ruleName = ruleName,
          pairingCode = effectivePairing,
          profileName = profileName,
          timestampMillis = timestampMillis,
        )
      if (config.customJsonTemplate.isNotBlank() && !isValidJson(payloadBody)) {
        return@withContext WebLinkSendResult(
          success = false,
          statusCode = 0,
          detail = "Invalid custom JSON format in Web Link settings",
        )
      }

      val requestHeaders =
        buildRequestHeaders(
          config = config,
          pairingCode = effectivePairing,
          profileName = profileName,
        )
      val startedAt = System.currentTimeMillis()
      var connection: HttpURLConnection? = null
      try {
        connection =
          (URL(normalizedUrl).openConnection() as HttpURLConnection).apply {
            requestMethod = "POST"
            instanceFollowRedirects = false
            connectTimeout = CONNECT_TIMEOUT_MS
            readTimeout = READ_TIMEOUT_MS
            doOutput = true
            setRequestProperty("Content-Type", "application/json; charset=UTF-8")
            setRequestProperty("Accept", "application/json, text/plain, */*")
            setRequestProperty("User-Agent", "SMS-Sender-Android")
            requestHeaders.forEach { (key, value) -> setRequestProperty(key, value) }
          }

        OutputStreamWriter(connection.outputStream, Charsets.UTF_8).use { writer ->
          writer.write(payloadBody)
          writer.flush()
        }

        val code = connection.responseCode
        val elapsedMs = (System.currentTimeMillis() - startedAt).coerceAtLeast(0L)
        val responseSnippet =
          runCatching {
              val stream =
                if (code in 200..299) connection.inputStream else connection.errorStream
              stream?.bufferedReader()?.use { it.readText() }?.trim()?.take(160).orEmpty()
            }
            .getOrDefault("")

        if (code in 200..299) {
          WebLinkSendResult(
            success = true,
            statusCode = code,
            detail = "HTTP $code sent to $normalizedUrl",
            latencyMs = elapsedMs,
          )
        } else {
          val reason =
            if (responseSnippet.isNotBlank()) "HTTP $code: $responseSnippet"
            else "HTTP $code"
          WebLinkSendResult(
            success = false,
            statusCode = code,
            detail = reason,
            latencyMs = elapsedMs,
          )
        }
      } catch (e: kotlinx.coroutines.CancellationException) {
        throw e
      } catch (e: Exception) {
        val elapsedMs = (System.currentTimeMillis() - startedAt).coerceAtLeast(0L)
        WebLinkSendResult(
          success = false,
          statusCode = 0,
          detail = e.message?.takeIf { it.isNotBlank() } ?: "Web link request failed",
          latencyMs = elapsedMs,
        )
      } finally {
        connection?.disconnect()
      }
    }

  private class JsonSyntaxValidator(private val s: String) {
    private var idx = 0

    fun parseRoot(): Boolean {
      skipWhitespace()
      if (!parseValue()) return false
      skipWhitespace()
      return idx == s.length
    }

    private fun skipWhitespace() {
      while (idx < s.length && s[idx] in charArrayOf(' ', '\t', '\r', '\n')) {
        idx++
      }
    }

    private fun parseValue(): Boolean {
      skipWhitespace()
      if (idx >= s.length) return false
      return when (s[idx]) {
        '{' -> parseObject()
        '[' -> parseArray()
        '"' -> parseString()
        't' -> matchLiteral("true")
        'f' -> matchLiteral("false")
        'n' -> matchLiteral("null")
        '-', in '0'..'9' -> parseNumber()
        else -> false
      }
    }

    private fun parseObject(): Boolean {
      idx++ // '{'
      skipWhitespace()
      if (idx < s.length && s[idx] == '}') {
        idx++
        return true
      }
      while (idx < s.length) {
        skipWhitespace()
        if (idx >= s.length || s[idx] != '"') return false
        if (!parseString()) return false
        skipWhitespace()
        if (idx >= s.length || s[idx] != ':') return false
        idx++
        if (!parseValue()) return false
        skipWhitespace()
        if (idx >= s.length) return false
        when (s[idx]) {
          ',' -> idx++
          '}' -> {
            idx++
            return true
          }
          else -> return false
        }
      }
      return false
    }

    private fun parseArray(): Boolean {
      idx++ // '['
      skipWhitespace()
      if (idx < s.length && s[idx] == ']') {
        idx++
        return true
      }
      while (idx < s.length) {
        if (!parseValue()) return false
        skipWhitespace()
        if (idx >= s.length) return false
        when (s[idx]) {
          ',' -> idx++
          ']' -> {
            idx++
            return true
          }
          else -> return false
        }
      }
      return false
    }

    private fun parseString(): Boolean {
      idx++ // opening '"'
      while (idx < s.length) {
        val c = s[idx++]
        when {
          c == '"' -> return true
          c == '\\' -> {
            if (idx >= s.length) return false
            val esc = s[idx++]
            when (esc) {
              '"', '\\', '/', 'b', 'f', 'n', 'r', 't' -> Unit
              'u' -> {
                if (idx + 4 > s.length) return false
                for (i in 0 until 4) {
                  val h = s[idx++]
                  val isHex = h in '0'..'9' || h in 'a'..'f' || h in 'A'..'F'
                  if (!isHex) return false
                }
              }
              else -> return false
            }
          }
          c.code < 0x20 -> return false
        }
      }
      return false
    }

    private fun parseNumber(): Boolean {
      if (idx < s.length && s[idx] == '-') idx++
      if (idx >= s.length) return false
      if (s[idx] == '0') {
        idx++
      } else if (s[idx] in '1'..'9') {
        while (idx < s.length && s[idx] in '0'..'9') idx++
      } else {
        return false
      }
      if (idx < s.length && s[idx] == '.') {
        idx++
        if (idx >= s.length || s[idx] !in '0'..'9') return false
        while (idx < s.length && s[idx] in '0'..'9') idx++
      }
      if (idx < s.length && (s[idx] == 'e' || s[idx] == 'E')) {
        idx++
        if (idx < s.length && (s[idx] == '+' || s[idx] == '-')) idx++
        if (idx >= s.length || s[idx] !in '0'..'9') return false
        while (idx < s.length && s[idx] in '0'..'9') idx++
      }
      return true
    }

    private fun matchLiteral(literal: String): Boolean {
      if (!s.startsWith(literal, idx)) return false
      idx += literal.length
      return true
    }
  }
}
