package com.example.data

import java.security.MessageDigest
import java.security.NoSuchAlgorithmException
import java.security.SecureRandom
import java.util.Locale
import javax.crypto.SecretKeyFactory
import javax.crypto.spec.PBEKeySpec

data class SaltedHash(
  val hashEncoded: String,
  val saltHex: String,
)

enum class PasswordValidationIssue {
  TOO_SHORT,
  TOO_LONG,
  BLANK_ONLY,
}

sealed interface AccountAuthResult {
  data class Success(val email: String, val displayName: String) : AccountAuthResult

  data class PasswordResetSuccess(val email: String) : AccountAuthResult

  data object InvalidEmail : AccountAuthResult

  data object EmptyName : AccountAuthResult

  data object WeakPassword : AccountAuthResult

  data object PasswordMismatch : AccountAuthResult

  data object EmptyRecoveryAnswer : AccountAuthResult

  data object AccountAlreadyExists : AccountAuthResult

  data object AccountNotFound : AccountAuthResult

  data class WrongPassword(val remainingAttempts: Int) : AccountAuthResult

  data class WrongRecoveryAnswer(val remainingAttempts: Int) : AccountAuthResult

  data class AccountLocked(val remainingSeconds: Int) : AccountAuthResult
}

/**
 * Cryptographic password and recovery-answer hashing utility using salted PBKDF2-HMAC-SHA256
 * (with automatic PBKDF2-HMAC-SHA1 fallback on pre-API 26 devices) and constant-time digest
 * verification to prevent timing attacks. Never stores or logs plaintext secrets.
 */
object PasswordSecurity {
  private const val ALG_SHA256 = "PBKDF2WithHmacSHA256"
  private const val ALG_SHA1 = "PBKDF2WithHmacSHA1"
  private const val PREFIX_SHA256 = "pbkdf2_sha256:"
  private const val PREFIX_SHA1 = "pbkdf2_sha1:"
  private const val ITERATIONS = 65_536
  private const val KEY_LENGTH_BITS = 256
  private const val SALT_BYTES = 16

  const val MIN_PASSWORD_LENGTH = 6
  const val MAX_PASSWORD_LENGTH = 128
  const val MAX_FAILED_ATTEMPTS = 5
  const val LOCKOUT_DURATION_MS = 2 * 60 * 1000L

  private val secureRandom = SecureRandom()
  private val emailRegex =
    Regex("^[A-Za-z0-9+_.-]+@[A-Za-z0-9-]+\\.[A-Za-z0-9.-]{2,}$")

  fun normalizeEmail(raw: String): String = raw.trim().lowercase(Locale.US)

  fun isValidEmail(raw: String): Boolean {
    val normalized = normalizeEmail(raw)
    return normalized.length in 5..120 && emailRegex.matches(normalized)
  }

  fun normalizeRecoveryAnswer(raw: String): String =
    raw.trim().lowercase(Locale.US).replace(Regex("\\s+"), " ")

  fun validatePassword(password: String): PasswordValidationIssue? =
    when {
      password.isBlank() -> PasswordValidationIssue.BLANK_ONLY
      password.length < MIN_PASSWORD_LENGTH -> PasswordValidationIssue.TOO_SHORT
      password.length > MAX_PASSWORD_LENGTH -> PasswordValidationIssue.TOO_LONG
      else -> null
    }

  /**
   * Returns password strength score: 0 (invalid/weak), 1 (fair), 2 (good), 3 (strong).
   */
  fun passwordStrengthScore(password: String): Int {
    if (password.length < MIN_PASSWORD_LENGTH || password.isBlank()) return 0
    var score = 1
    val hasLetter = password.any { it.isLetter() }
    val hasDigit = password.any { it.isDigit() }
    val hasUpper = password.any { it.isUpperCase() }
    val hasSymbol = password.any { !it.isLetterOrDigit() }
    if (password.length >= 8 && hasLetter && hasDigit) score++
    if (password.length >= 10 && (hasUpper || hasSymbol)) score++
    return score.coerceIn(0, 3)
  }

  fun hashSecret(secret: String): SaltedHash {
    val salt = ByteArray(SALT_BYTES)
    secureRandom.nextBytes(salt)
    val (prefix, derived) = deriveKey(secret.toCharArray(), salt, preferredAlg = null)
    return SaltedHash(
      hashEncoded = prefix + toHex(derived),
      saltHex = toHex(salt),
    )
  }

  fun verifySecret(secret: String, saltHex: String, expectedEncodedHash: String): Boolean {
    if (secret.isEmpty() || saltHex.isBlank() || expectedEncodedHash.isBlank()) return false
    val salt = fromHex(saltHex) ?: return false
    val (alg, expectedHex) =
      when {
        expectedEncodedHash.startsWith(PREFIX_SHA256) ->
          ALG_SHA256 to expectedEncodedHash.removePrefix(PREFIX_SHA256)
        expectedEncodedHash.startsWith(PREFIX_SHA1) ->
          ALG_SHA1 to expectedEncodedHash.removePrefix(PREFIX_SHA1)
        else -> return false
      }
    val expectedBytes = fromHex(expectedHex) ?: return false
    return try {
      val (_, actualBytes) = deriveKey(secret.toCharArray(), salt, preferredAlg = alg)
      MessageDigest.isEqual(actualBytes, expectedBytes)
    } catch (_: Exception) {
      false
    }
  }

  private fun deriveKey(
    chars: CharArray,
    salt: ByteArray,
    preferredAlg: String?,
  ): Pair<String, ByteArray> {
    val spec = PBEKeySpec(chars, salt, ITERATIONS, KEY_LENGTH_BITS)
    try {
      if (preferredAlg != null) {
        val factory = SecretKeyFactory.getInstance(preferredAlg)
        val prefix = if (preferredAlg == ALG_SHA256) PREFIX_SHA256 else PREFIX_SHA1
        return prefix to factory.generateSecret(spec).encoded
      }
      return try {
        val factory = SecretKeyFactory.getInstance(ALG_SHA256)
        PREFIX_SHA256 to factory.generateSecret(spec).encoded
      } catch (_: NoSuchAlgorithmException) {
        val fallbackFactory = SecretKeyFactory.getInstance(ALG_SHA1)
        PREFIX_SHA1 to fallbackFactory.generateSecret(spec).encoded
      }
    } finally {
      spec.clearPassword()
    }
  }

  private fun toHex(bytes: ByteArray): String {
    val hexChars = CharArray(bytes.size * 2)
    val digits = "0123456789abcdef"
    for (i in bytes.indices) {
      val v = bytes[i].toInt() and 0xFF
      hexChars[i * 2] = digits[v ushr 4]
      hexChars[i * 2 + 1] = digits[v and 0x0F]
    }
    return String(hexChars)
  }

  private fun fromHex(hex: String): ByteArray? {
    if (hex.length % 2 != 0 || hex.isEmpty()) return null
    val result = ByteArray(hex.length / 2)
    for (i in result.indices) {
      val high = Character.digit(hex[i * 2], 16)
      val low = Character.digit(hex[i * 2 + 1], 16)
      if (high < 0 || low < 0) return null
      result[i] = ((high shl 4) or low).toByte()
    }
    return result
  }
}
