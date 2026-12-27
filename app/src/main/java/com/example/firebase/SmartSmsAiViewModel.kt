package com.example.firebase

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.google.firebase.Firebase
import com.google.firebase.ai.GenerativeModel
import com.google.firebase.ai.ai
import com.google.firebase.ai.type.QuotaExceededException
import com.google.firebase.ai.type.RequestTimeoutException
import com.google.firebase.ai.type.Schema
import com.google.firebase.ai.type.ServerException
import com.google.firebase.ai.type.ThinkingLevel
import com.google.firebase.ai.type.content
import com.google.firebase.ai.type.generationConfig
import com.google.firebase.ai.type.thinkingConfig
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withTimeout
import org.json.JSONObject

private const val TAG = "SmartSmsAiViewModel"
private const val PRIMARY_MODEL = "gemini-4-hydrogen"
private const val FALLBACK_MODEL = "gemini-3.5-flash-lite"
private const val PRIMARY_TIMEOUT_MS = 25_000L
private const val FALLBACK_TIMEOUT_MS = 35_000L

private val TRANSIENT_HTTP_STATUS_REGEX = Regex("\\b(?:429|503|504)\\b")
private val NON_TRANSIENT_HTTP_STATUS_REGEX = Regex("\\b(?:400|401|403)\\b")
private val TRANSIENT_SERVER_ERROR_PHRASES =
  listOf(
    "unavailable",
    "overloaded",
    "high demand",
    "resource exhausted",
    "resource_exhausted",
    "quota",
    "rate limit",
    "too many requests",
    "deadline exceeded",
  )

data class SmsAiAnalysis(
  val category: String,
  val extractedOtp: String,
  val summary: String,
  val suggestedSenderFilter: String,
  val suggestedKeywordFilter: String,
  val securityNote: String,
)

sealed interface AiAnalysisState {
  data object Idle : AiAnalysisState
  data object Loading : AiAnalysisState
  data class Success(val analysis: SmsAiAnalysis) : AiAnalysisState
  data class Error(val message: String) : AiAnalysisState
}

sealed interface AiWriterState {
  data object Idle : AiWriterState
  data object Loading : AiWriterState
  data class Streaming(val text: String) : AiWriterState
  data class Success(val text: String) : AiWriterState
  data class Error(val message: String) : AiWriterState
}

class SmartSmsAiViewModel : ViewModel() {

  private val smsAnalysisSchema: Schema =
    Schema.obj(
      properties =
        mapOf(
          "category" to
            Schema.string(
              description =
                "Short SMS category such as OTP, Bank Transaction, Delivery, Appointment, Promo, or Alert"
            ),
          "extractedOtp" to
            Schema.string(
              description =
                "The exact numeric/alphanumeric OTP or verification code if present, otherwise an empty string"
            ),
          "summary" to
            Schema.string(
              description = "Clear 1-2 sentence summary in the requested language"
            ),
          "suggestedSenderFilter" to
            Schema.string(
              description =
                "Suggested short sender filter token for SMS forwarding rules (e.g. bKash, Nagad, IVAC, Bank)"
            ),
          "suggestedKeywordFilter" to
            Schema.string(
              description =
                "Suggested comma-separated keyword filter tokens for SMS forwarding rules (e.g. OTP, Cash In)"
            ),
          "securityNote" to
            Schema.string(
              description =
                "Brief 1 sentence safety or phishing note for this SMS in the requested language"
            ),
        )
    )

  private val writerSystemInstruction =
    content {
      text(
        "You are a concise, helpful SMS and WhatsApp message assistant inside an SMS automation app. " +
          "Write clean, ready-to-send message drafts without markdown code blocks or unnecessary preamble."
      )
    }

  private fun createTextModel(modelName: String, level: ThinkingLevel): GenerativeModel =
    Firebase.ai.generativeModel(
      modelName = modelName,
      generationConfig =
        generationConfig {
          thinkingConfig = thinkingConfig {
            thinkingLevel = level
          }
        },
      systemInstruction = writerSystemInstruction,
    )

  private fun createAnalyzerModel(modelName: String, level: ThinkingLevel): GenerativeModel =
    Firebase.ai.generativeModel(
      modelName = modelName,
      generationConfig =
        generationConfig {
          responseMimeType = "application/json"
          responseSchema = smsAnalysisSchema
          maxOutputTokens = 4096
          thinkingConfig = thinkingConfig {
            thinkingLevel = level
          }
        },
    )

  private val primaryTextModel by lazy {
    createTextModel(modelName = PRIMARY_MODEL, level = ThinkingLevel.LOW)
  }

  private val fallbackTextModel by lazy {
    createTextModel(modelName = FALLBACK_MODEL, level = ThinkingLevel.MINIMAL)
  }

  private val primaryAnalyzerModel by lazy {
    createAnalyzerModel(modelName = PRIMARY_MODEL, level = ThinkingLevel.LOW)
  }

  private val fallbackAnalyzerModel by lazy {
    createAnalyzerModel(modelName = FALLBACK_MODEL, level = ThinkingLevel.MINIMAL)
  }

  private val _analysisState = MutableStateFlow<AiAnalysisState>(AiAnalysisState.Idle)
  val analysisState: StateFlow<AiAnalysisState> = _analysisState.asStateFlow()

  private val _writerState = MutableStateFlow<AiWriterState>(AiWriterState.Idle)
  val writerState: StateFlow<AiWriterState> = _writerState.asStateFlow()

  private fun isTransientAiFailure(e: Exception): Boolean {
    if (e is RequestTimeoutException || e is QuotaExceededException) {
      return true
    }
    if (e is ServerException) {
      val message = e.message.orEmpty().lowercase()
      if ("app check" in message || NON_TRANSIENT_HTTP_STATUS_REGEX.containsMatchIn(message)) {
        return false
      }
      return TRANSIENT_HTTP_STATUS_REGEX.containsMatchIn(message) ||
        TRANSIENT_SERVER_ERROR_PHRASES.any { phrase -> phrase in message }
    }
    return false
  }

  private suspend fun <T> runWithFallback(
    primary: GenerativeModel,
    fallback: GenerativeModel,
    block: suspend (GenerativeModel) -> T,
  ): T {
    try {
      return withTimeout(PRIMARY_TIMEOUT_MS) { block(primary) }
    } catch (e: TimeoutCancellationException) {
      currentCoroutineContext().ensureActive()
      Log.w(TAG, "Primary model timed out after ${PRIMARY_TIMEOUT_MS}ms; falling back", e)
    } catch (e: CancellationException) {
      throw e
    } catch (e: Exception) {
      if (!isTransientAiFailure(e)) {
        throw e
      }
      Log.w(TAG, "Primary model hit transient error; falling back", e)
    }
    return withTimeout(FALLBACK_TIMEOUT_MS) { block(fallback) }
  }

  fun analyzeSms(smsText: String, isBengali: Boolean) {
    val cleanInput = smsText.trim()
    if (cleanInput.isEmpty()) return

    viewModelScope.launch {
      _analysisState.value = AiAnalysisState.Loading
      val languageInstruction =
        if (isBengali) {
          "Respond with the summary, category, and securityNote in clear Bengali (বাংলা). Keep suggestedSenderFilter and suggestedKeywordFilter concise tokens."
        } else {
          "Respond in clear English. Keep suggestedSenderFilter and suggestedKeywordFilter concise tokens."
        }
      val prompt =
        """
        Analyze the following SMS message for an SMS auto-forwarding and OTP routing app.
        $languageInstruction

        SMS:
        $cleanInput
        """.trimIndent()

      try {
        val jsonString =
          runWithFallback(
            primary = primaryAnalyzerModel,
            fallback = fallbackAnalyzerModel,
          ) { model ->
            val buffer = StringBuilder()
            model.generateContentStream(prompt).collect { chunk ->
              buffer.append(chunk.text.orEmpty())
            }
            buffer.toString()
          }

        if (jsonString.isBlank()) {
          _analysisState.value =
            AiAnalysisState.Error(
              if (isBengali) "AI থেকে কোনো উত্তর পাওয়া যায়নি। আবার চেষ্টা করুন।"
              else "Model returned an empty response. Please try again."
            )
          return@launch
        }

        val json = JSONObject(jsonString)
        val analysis =
          SmsAiAnalysis(
            category = json.optString("category", "").trim(),
            extractedOtp = json.optString("extractedOtp", "").trim(),
            summary = json.optString("summary", "").trim(),
            suggestedSenderFilter = json.optString("suggestedSenderFilter", "").trim(),
            suggestedKeywordFilter = json.optString("suggestedKeywordFilter", "").trim(),
            securityNote = json.optString("securityNote", "").trim(),
          )
        _analysisState.value = AiAnalysisState.Success(analysis)
      } catch (e: TimeoutCancellationException) {
        Log.e(TAG, "SMS analysis timed out after fallback attempt", e)
        _analysisState.value =
          AiAnalysisState.Error(
            if (isBengali) "সময় শেষ হয়ে গেছে (Timeout)। অনুগ্রহ করে আবার চেষ্টা করুন।"
            else "Analysis timed out. Please try again."
          )
      } catch (e: CancellationException) {
        throw e
      } catch (e: Exception) {
        Log.e(TAG, "Failed to analyze SMS with Gemini", e)
        _analysisState.value =
          AiAnalysisState.Error(
            e.localizedMessage
              ?: if (isBengali) "SMS বিশ্লেষণ ব্যর্থ হয়েছে।" else "SMS analysis failed."
          )
      }
    }
  }

  fun generateMessageDraft(userPrompt: String, isBengali: Boolean) {
    val cleanPrompt = userPrompt.trim()
    if (cleanPrompt.isEmpty()) return

    viewModelScope.launch {
      val languageNote =
        if (isBengali) {
          "Write the final response in natural, clear Bengali (বাংলা) unless the user specifically asks for English."
        } else {
          "Write the final response in clear English unless the user specifically asks for Bengali."
        }
      val fullPrompt = "$languageNote\n\nRequest: $cleanPrompt"

      try {
        val fullText =
          runWithFallback(
            primary = primaryTextModel,
            fallback = fallbackTextModel,
          ) { model ->
            _writerState.value = AiWriterState.Loading
            val accumulatedText = StringBuilder()
            model.generateContentStream(fullPrompt).collect { chunk ->
              val delta = chunk.text
              if (!delta.isNullOrEmpty()) {
                accumulatedText.append(delta)
                _writerState.value = AiWriterState.Streaming(accumulatedText.toString())
              }
            }
            accumulatedText.toString()
          }

        if (fullText.isNotBlank()) {
          _writerState.value = AiWriterState.Success(fullText.trim())
        } else {
          _writerState.value =
            AiWriterState.Error(
              if (isBengali) "AI থেকে কোনো উত্তর পাওয়া যায়নি। আবার চেষ্টা করুন।"
              else "Model returned an empty response. Please try again."
            )
        }
      } catch (e: TimeoutCancellationException) {
        Log.e(TAG, "Message generation timed out after fallback attempt", e)
        _writerState.value =
          AiWriterState.Error(
            if (isBengali) "সময় শেষ হয়ে গেছে (Timeout)। অনুগ্রহ করে আবার চেষ্টা করুন।"
            else "Generation timed out. Please try again."
          )
      } catch (e: CancellationException) {
        throw e
      } catch (e: Exception) {
        Log.e(TAG, "Streaming draft generation failed", e)
        _writerState.value =
          AiWriterState.Error(
            e.localizedMessage
              ?: if (isBengali) "মেসেজ তৈরি ব্যর্থ হয়েছে।" else "Message generation failed."
          )
      }
    }
  }

  fun clearAnalysis() {
    _analysisState.value = AiAnalysisState.Idle
  }

  fun clearWriter() {
    _writerState.value = AiWriterState.Idle
  }
}
