package com.example.automation

import android.content.Context
import android.content.Intent
import android.net.Uri
import com.example.data.AppUpdateInfo
import com.example.data.AppUpdateState
import com.example.data.WebUrlUtils
import java.io.BufferedReader
import java.io.InputStreamReader
import java.net.HttpURLConnection
import java.net.URL
import java.nio.charset.StandardCharsets

/**
 * Play-Policy compliant in-app update checker.
 *
 * Fetches an HTTPS update manifest (either a simple JSON file or the GitHub Releases API)
 * to compare versions against the installed build, then opens the verified HTTPS release/download
 * link via [Intent.ACTION_VIEW] without requiring restricted package-install permissions.
 */
object AppUpdateManager {

  private const val CONNECT_TIMEOUT_MS = 12_000
  private const val READ_TIMEOUT_MS = 15_000
  private const val MAX_RESPONSE_CHARS = 256_000

  val DEFAULT_HIDDEN_UPDATE_URL: String = com.example.BuildConfig.DEFAULT_UPDATE_URL

  private const val LEGACY_BROKEN_UPDATE_HOST_PATH =
    "mdmoniruzzamanrasel/sms-sender-updates"
  private const val LEGACY_STATIC_MANIFEST_PATH =
    "raw.githubusercontent.com/rasel-desi/sms-sender/main/update.json"

  private fun isLegacyDefaultUrl(url: String): Boolean =
    url.contains(LEGACY_BROKEN_UPDATE_HOST_PATH, ignoreCase = true) ||
      url.contains(LEGACY_STATIC_MANIFEST_PATH, ignoreCase = true)

  fun resolveEffectiveUpdateUrl(customOverrideUrl: String?): String {
    val trimmed = customOverrideUrl?.trim().orEmpty()
    if (trimmed.isBlank() || isLegacyDefaultUrl(trimmed)) {
      return DEFAULT_HIDDEN_UPDATE_URL
    }
    return normalizeUpdateCheckUrl(trimmed)
  }

  val SAMPLE_UPDATE_JSON: String =
    """
    {
      "versionCode": 13,
      "versionName": "2.2",
      "updateUrl": "https://example.com/releases/sms-sender-v2.2.apk",
      "changelog": "High-contrast selection styling for SIM, SMS filters, tabs, and navigation.",
      "mandatory": false
    }
    """
      .trimIndent()

  /**
   * Normalizes user-entered URLs. Also automatically converts standard GitHub repository
   * URLs (e.g. `https://github.com/user/repo` or `.../releases`) into the GitHub Latest
   * Release JSON API endpoint, and `github.com/.../blob/...` URLs into raw file URLs.
   */
  fun normalizeUpdateCheckUrl(rawUrl: String): String {
    val normalized = WebUrlUtils.normalize(rawUrl)
    if (normalized.isBlank()) return ""
    val ghRegex =
      Regex(
        """^https?://(?:www\.)?github\.com/([A-Za-z0-9_.-]+)/([A-Za-z0-9_.-]+)(?:/releases(?:/latest)?)?/?$""",
        RegexOption.IGNORE_CASE,
      )
    val match = ghRegex.matchEntire(normalized)
    if (match != null) {
      val owner = match.groupValues[1]
      val repo = match.groupValues[2].removeSuffix(".git")
      return "https://api.github.com/repos/$owner/$repo/releases/latest"
    }
    val ghBlobRegex =
      Regex(
        """^https?://(?:www\.)?github\.com/([A-Za-z0-9_.-]+)/([A-Za-z0-9_.-]+)/blob/([^/]+)/(.+)$""",
        RegexOption.IGNORE_CASE,
      )
    val blobMatch = ghBlobRegex.matchEntire(normalized)
    if (blobMatch != null) {
      val owner = blobMatch.groupValues[1]
      val repo = blobMatch.groupValues[2].removeSuffix(".git")
      val branch = blobMatch.groupValues[3]
      val path = blobMatch.groupValues[4]
      return "https://raw.githubusercontent.com/$owner/$repo/$branch/$path"
    }
    return normalized
  }

  private fun deriveGithubReleasesFallback(rawUrl: String): String? {
    val rawGhRegex =
      Regex(
        """^https?://raw\.githubusercontent\.com/([A-Za-z0-9_.-]+)/([A-Za-z0-9_.-]+)/.+$""",
        RegexOption.IGNORE_CASE,
      )
    val match = rawGhRegex.matchEntire(rawUrl) ?: return null
    val owner = match.groupValues[1]
    val repo = match.groupValues[2].removeSuffix(".git")
    return "https://api.github.com/repos/$owner/$repo/releases/latest"
  }

  private sealed interface FetchResult {
    data class Ok(val body: String) : FetchResult
    data class HttpError(val code: Int) : FetchResult
    data class NetworkError(val message: String) : FetchResult
  }

  private fun fetchJson(checkUrl: String, currentVersionName: String): FetchResult {
    var connection: HttpURLConnection? = null
    return try {
      val url = URL(checkUrl)
      connection =
        (url.openConnection() as HttpURLConnection).apply {
          requestMethod = "GET"
          connectTimeout = CONNECT_TIMEOUT_MS
          readTimeout = READ_TIMEOUT_MS
          instanceFollowRedirects = true
          setRequestProperty("Accept", "application/json, application/vnd.github+json")
          setRequestProperty("User-Agent", "Sms-Sender-Android/$currentVersionName")
        }

      val statusCode = connection.responseCode
      if (statusCode !in 200..299) {
        return FetchResult.HttpError(statusCode)
      }

      val body =
        BufferedReader(InputStreamReader(connection.inputStream, StandardCharsets.UTF_8)).use {
          reader ->
          val sb = StringBuilder()
          val buffer = CharArray(4096)
          var total = 0
          while (total < MAX_RESPONSE_CHARS) {
            val read = reader.read(buffer)
            if (read <= 0) break
            val take = minOf(read, MAX_RESPONSE_CHARS - total)
            sb.append(buffer, 0, take)
            total += take
          }
          sb.toString()
        }
      FetchResult.Ok(body)
    } catch (e: Exception) {
      FetchResult.NetworkError(e.message?.take(120)?.ifBlank { "Network error" } ?: "Network error")
    } finally {
      try {
        connection?.disconnect()
      } catch (_: Exception) {}
    }
  }

  fun checkForUpdate(
    rawUpdateCheckUrl: String,
    currentVersionCode: Int,
    currentVersionName: String,
  ): AppUpdateState {
    val normalized = normalizeUpdateCheckUrl(rawUpdateCheckUrl)
    val checkUrl =
      if (isLegacyDefaultUrl(normalized)) {
        DEFAULT_HIDDEN_UPDATE_URL
      } else {
        normalized
      }
    if (checkUrl.isBlank()) {
      return AppUpdateState.NotConfigured
    }
    if (!WebUrlUtils.isValid(checkUrl)) {
      return AppUpdateState.Error("Invalid update URL")
    }

    val isGithubReleasesApi =
      checkUrl.contains("api.github.com/repos/", ignoreCase = true) &&
        checkUrl.contains("/releases/latest", ignoreCase = true)

    val finalFetch =
      when (val primary = fetchJson(checkUrl, currentVersionName)) {
        is FetchResult.HttpError -> {
          if (primary.code == 404) {
            val fallbackUrl = deriveGithubReleasesFallback(checkUrl)
            if (fallbackUrl != null) {
              when (val fallback = fetchJson(fallbackUrl, currentVersionName)) {
                is FetchResult.HttpError -> {
                  if (fallback.code == 404) {
                    return AppUpdateState.UpToDate(checkedAtMillis = System.currentTimeMillis())
                  }
                  fallback
                }
                else -> fallback
              }
            } else if (isGithubReleasesApi) {
              return AppUpdateState.UpToDate(checkedAtMillis = System.currentTimeMillis())
            } else {
              primary
            }
          } else {
            primary
          }
        }
        else -> primary
      }

    val body =
      when (finalFetch) {
        is FetchResult.Ok -> finalFetch.body
        is FetchResult.HttpError -> return AppUpdateState.Error("HTTP ${finalFetch.code}")
        is FetchResult.NetworkError -> return AppUpdateState.Error(finalFetch.message)
      }

    val parsed =
      parseUpdateManifest(body)
        ?: return AppUpdateState.Error("Invalid update manifest JSON")

    val now = System.currentTimeMillis()
    return if (
      isNewerVersion(
        currentVersionCode = currentVersionCode,
        currentVersionName = currentVersionName,
        remoteVersionCode = parsed.versionCode,
        remoteVersionName = parsed.versionName,
      )
    ) {
      AppUpdateState.UpdateAvailable(info = parsed, checkedAtMillis = now)
    } else {
      AppUpdateState.UpToDate(checkedAtMillis = now)
    }
  }

  /**
   * Pure-Kotlin JSON parser supporting both custom update JSON manifests and GitHub Releases API
   * responses so unit tests run cleanly on the JVM without Android org.json stubs.
   */
  fun parseUpdateManifest(rawJson: String): AppUpdateInfo? {
    val trimmed = rawJson.trim()
    if (!trimmed.startsWith("{") || !trimmed.endsWith("}")) return null

    val versionCode =
      extractJsonInt(trimmed, "versionCode")
        ?: extractJsonInt(trimmed, "latestVersionCode")
        ?: extractJsonInt(trimmed, "version_code")
        ?: extractJsonInt(trimmed, "buildNumber")
        ?: extractJsonInt(trimmed, "build")
        ?: 0

    val versionName =
      extractJsonString(trimmed, "versionName")
        ?: extractJsonString(trimmed, "latestVersion")
        ?: extractJsonString(trimmed, "version_name")
        ?: extractJsonString(trimmed, "version")
        ?: extractJsonString(trimmed, "tag_name")
        ?: extractJsonString(trimmed, "name")
        ?: ""

    val apkAssetUrl = extractGithubApkDownloadUrl(trimmed)
    val directUrl =
      extractJsonString(trimmed, "updateUrl")
        ?: extractJsonString(trimmed, "apkUrl")
        ?: extractJsonString(trimmed, "downloadUrl")
        ?: extractJsonString(trimmed, "download_url")
        ?: extractJsonString(trimmed, "apk_url")
        ?: extractJsonString(trimmed, "url").takeIf {
          it != null && !it.contains("api.github.com/repos/")
        }
        ?: apkAssetUrl
        ?: extractJsonString(trimmed, "html_url")
        ?: ""

    val normalizedTargetUrl = WebUrlUtils.normalize(directUrl)
    val changelog =
      extractJsonString(trimmed, "changelog")
        ?: extractJsonString(trimmed, "releaseNotes")
        ?: extractJsonString(trimmed, "release_notes")
        ?: extractJsonString(trimmed, "notes")
        ?: extractJsonString(trimmed, "body")
        ?: ""

    val mandatory =
      extractJsonBoolean(trimmed, "mandatory")
        ?: extractJsonBoolean(trimmed, "forceUpdate")
        ?: extractJsonBoolean(trimmed, "force_update")
        ?: false

    if (versionCode <= 0 && versionName.isBlank()) return null
    if (!WebUrlUtils.isValid(normalizedTargetUrl)) return null

    return AppUpdateInfo(
      versionCode = versionCode,
      versionName = versionName.trim(),
      updateUrl = normalizedTargetUrl,
      changelog = changelog.trim(),
      isMandatory = mandatory,
    )
  }

  fun isNewerVersion(
    currentVersionCode: Int,
    currentVersionName: String,
    remoteVersionCode: Int,
    remoteVersionName: String,
  ): Boolean {
    if (remoteVersionCode > 0) {
      if (remoteVersionCode > currentVersionCode) return true
      if (remoteVersionCode < currentVersionCode) return false
      return compareVersionNames(remoteVersionName, currentVersionName) > 0
    }
    return compareVersionNames(remoteVersionName, currentVersionName) > 0
  }

  fun compareVersionNames(remote: String, current: String): Int {
    val remoteParts = parseVersionParts(remote)
    val currentParts = parseVersionParts(current)
    if (remoteParts.isEmpty() || currentParts.isEmpty()) return 0
    val maxLen = maxOf(remoteParts.size, currentParts.size)
    for (i in 0 until maxLen) {
      val r = remoteParts.getOrElse(i) { 0 }
      val c = currentParts.getOrElse(i) { 0 }
      if (r != c) return r.compareTo(c)
    }
    return 0
  }

  fun openUpdateUrl(context: Context, rawUrl: String): Boolean {
    val normalized = WebUrlUtils.normalize(rawUrl)
    if (!WebUrlUtils.isValid(normalized)) return false
    return try {
      val intent =
        Intent(Intent.ACTION_VIEW, Uri.parse(normalized)).apply {
          addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
      context.startActivity(intent)
      true
    } catch (_: Exception) {
      false
    }
  }

  private fun parseVersionParts(raw: String): List<Int> {
    val cleaned =
      raw
        .trim()
        .removePrefix("v")
        .removePrefix("V")
        .substringBefore("-")
        .substringBefore("+")
        .trim()
    if (cleaned.isBlank()) return emptyList()
    return cleaned.split(".").mapNotNull { part -> part.filter { it.isDigit() }.toIntOrNull() }
  }

  private fun extractGithubApkDownloadUrl(json: String): String? {
    val pattern = Regex(""""browser_download_url"\s*:\s*"((?:\\.|[^"\\])*)"""")
    val matches = pattern.findAll(json).map { unescapeJsonString(it.groupValues[1]) }.toList()
    return matches.firstOrNull { it.lowercase().contains(".apk") } ?: matches.firstOrNull()
  }

  private fun extractJsonString(json: String, key: String): String? {
    val escapedKey = Regex.escape(key)
    val pattern = Regex(""""$escapedKey"\s*:\s*"((?:\\.|[^"\\])*)"""")
    val match = pattern.find(json) ?: return null
    return unescapeJsonString(match.groupValues[1])
  }

  private fun extractJsonInt(json: String, key: String): Int? {
    val escapedKey = Regex.escape(key)
    val pattern = Regex(""""$escapedKey"\s*:\s*"?(\d+)"?""")
    val match = pattern.find(json) ?: return null
    return match.groupValues[1].toIntOrNull()
  }

  private fun extractJsonBoolean(json: String, key: String): Boolean? {
    val escapedKey = Regex.escape(key)
    val pattern = Regex(""""$escapedKey"\s*:\s*(true|false)""", RegexOption.IGNORE_CASE)
    val match = pattern.find(json) ?: return null
    return match.groupValues[1].equals("true", ignoreCase = true)
  }

  private fun unescapeJsonString(raw: String): String {
    if (!raw.contains('\\')) return raw
    val sb = StringBuilder(raw.length)
    var i = 0
    while (i < raw.length) {
      val ch = raw[i]
      if (ch == '\\' && i + 1 < raw.length) {
        when (val next = raw[i + 1]) {
          '"' -> {
            sb.append('"')
            i += 2
          }
          '\\' -> {
            sb.append('\\')
            i += 2
          }
          '/' -> {
            sb.append('/')
            i += 2
          }
          'n' -> {
            sb.append('\n')
            i += 2
          }
          'r' -> {
            sb.append('\r')
            i += 2
          }
          't' -> {
            sb.append('\t')
            i += 2
          }
          'u' -> {
            if (i + 5 < raw.length) {
              val hex = raw.substring(i + 2, i + 6)
              val codePoint = hex.toIntOrNull(16)
              if (codePoint != null) {
                sb.append(codePoint.toChar())
                i += 6
              } else {
                sb.append(next)
                i += 2
              }
            } else {
              sb.append(next)
              i += 2
            }
          }
          else -> {
            sb.append(next)
            i += 2
          }
        }
      } else {
        sb.append(ch)
        i++
      }
    }
    return sb.toString()
  }
}
