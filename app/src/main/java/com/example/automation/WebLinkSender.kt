package com.example.automation

import android.content.Context
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import com.example.data.WebUrlUtils
import java.io.OutputStreamWriter
import java.net.HttpURLConnection
import java.net.URL
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONObject

data class WebLinkSendResult(
  val success: Boolean,
  val statusCode: Int,
  val detail: String,
)

object WebLinkSender {
  private const val CONNECT_TIMEOUT_MS = 15_000
  private const val READ_TIMEOUT_MS = 15_000

  fun isNetworkAvailable(context: Context): Boolean {
    return runCatching {
        val cm = context.getSystemService(Context.CONNECTIVITY_SERVICE) as? ConnectivityManager
        val network = cm?.activeNetwork ?: return@runCatching false
        val capabilities = cm.getNetworkCapabilities(network) ?: return@runCatching false
        capabilities.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET)
      }
      .getOrDefault(true)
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
    timestampMillis: Long = System.currentTimeMillis(),
  ): WebLinkSendResult =
    withContext(Dispatchers.IO) {
      val normalizedUrl = WebUrlUtils.normalize(url)
      if (!WebUrlUtils.isValid(normalizedUrl)) {
        return@withContext WebLinkSendResult(
          success = false,
          statusCode = 0,
          detail = "Invalid web link URL",
        )
      }

      var connection: HttpURLConnection? = null
      try {
        val payload =
          JSONObject().apply {
            put("event", event)
            put("sender", sender)
            put("message", message)
            put("rawBody", rawBody)
            put("simSlot", simSlot)
            put("source", source)
            put("recipientName", recipientName)
            put("ruleName", ruleName)
            put("timestamp", timestampMillis)
            put("app", "SMS- Sender")
          }

        connection =
          (URL(normalizedUrl).openConnection() as HttpURLConnection).apply {
            requestMethod = "POST"
            connectTimeout = CONNECT_TIMEOUT_MS
            readTimeout = READ_TIMEOUT_MS
            doOutput = true
            setRequestProperty("Content-Type", "application/json; charset=UTF-8")
            setRequestProperty("Accept", "application/json, text/plain, */*")
            setRequestProperty("User-Agent", "SMS-Sender-Android")
          }

        OutputStreamWriter(connection.outputStream, Charsets.UTF_8).use { writer ->
          writer.write(payload.toString())
          writer.flush()
        }

        val code = connection.responseCode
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
          )
        } else {
          val reason =
            if (responseSnippet.isNotBlank()) "HTTP $code: $responseSnippet"
            else "HTTP $code"
          WebLinkSendResult(
            success = false,
            statusCode = code,
            detail = reason,
          )
        }
      } catch (e: kotlinx.coroutines.CancellationException) {
        throw e
      } catch (e: Exception) {
        WebLinkSendResult(
          success = false,
          statusCode = 0,
          detail = e.message?.takeIf { it.isNotBlank() } ?: "Web link request failed",
        )
      } finally {
        connection?.disconnect()
      }
    }
}
