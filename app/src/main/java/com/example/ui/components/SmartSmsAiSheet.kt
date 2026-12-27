package com.example.ui.components

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.widget.Toast
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Warning
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.AppLanguage
import com.example.data.IncomingSmsEntity
import com.example.firebase.AiAnalysisState
import com.example.firebase.AiWriterState
import com.example.firebase.SmsAiAnalysis
import com.example.ui.strings.AppStrings
import com.example.ui.theme.AppIcons
import com.example.ui.theme.StatusError
import com.example.ui.theme.StatusSuccess

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SmartSmsAiSheet(
  strings: AppStrings,
  language: AppLanguage,
  recentSms: List<IncomingSmsEntity>,
  analysisState: AiAnalysisState,
  writerState: AiWriterState,
  onAnalyzeSms: (String) -> Unit,
  onGenerateDraft: (String) -> Unit,
  onDismiss: () -> Unit,
) {
  val context = LocalContext.current
  val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
  var selectedTab by rememberSaveable { mutableIntStateOf(0) }
  var smsInput by rememberSaveable {
    mutableStateOf(
      recentSms.firstOrNull()?.let { "${it.sender}: ${it.body}" }.orEmpty()
    )
  }
  var writerPrompt by rememberSaveable { mutableStateOf("") }

  val isBengali = language == AppLanguage.BENGALI

  fun copyText(label: String, text: String) {
    if (text.isBlank()) return
    val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager
    clipboard?.setPrimaryClip(ClipData.newPlainText(label, text))
    Toast.makeText(context, strings.copiedToClipboardToast, Toast.LENGTH_SHORT).show()
  }

  ModalBottomSheet(
    onDismissRequest = onDismiss,
    sheetState = sheetState,
    containerColor = MaterialTheme.colorScheme.surface,
  ) {
    Column(
      modifier =
        Modifier.fillMaxWidth()
          .verticalScroll(rememberScrollState())
          .navigationBarsPadding()
          .imePadding()
          .padding(horizontal = 20.dp, vertical = 8.dp),
      verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
      Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
      ) {
        Box(
          modifier =
            Modifier.size(44.dp)
              .clip(RoundedCornerShape(14.dp))
              .background(MaterialTheme.colorScheme.primaryContainer),
          contentAlignment = Alignment.Center,
        ) {
          Icon(
            imageVector = AppIcons.AutoAwesome,
            contentDescription = strings.aiAssistantTitle,
            tint = MaterialTheme.colorScheme.primary,
            modifier = Modifier.size(24.dp),
          )
        }
        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
          Text(
            text = strings.aiAssistantTitle,
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onSurface,
          )
          Text(
            text = strings.aiAssistantSubtitle,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )
        }
      }

      SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
        SegmentedButton(
          selected = selectedTab == 0,
          onClick = { selectedTab = 0 },
          shape = SegmentedButtonDefaults.itemShape(index = 0, count = 2),
          modifier = Modifier.heightIn(min = 48.dp).testTag("ai_tab_analyze"),
        ) {
          Text(strings.aiTabAnalyzeSms, fontWeight = FontWeight.SemiBold, maxLines = 1)
        }
        SegmentedButton(
          selected = selectedTab == 1,
          onClick = { selectedTab = 1 },
          shape = SegmentedButtonDefaults.itemShape(index = 1, count = 2),
          modifier = Modifier.heightIn(min = 48.dp).testTag("ai_tab_writer"),
        ) {
          Text(strings.aiTabWriteMessage, fontWeight = FontWeight.SemiBold, maxLines = 1)
        }
      }

      if (selectedTab == 0) {
        if (recentSms.isNotEmpty()) {
          Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Text(
              text = strings.aiRecentSmsPickLabel,
              style = MaterialTheme.typography.labelMedium,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Row(
              modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
              horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
              recentSms.take(4).forEachIndexed { idx, item ->
                FilterChip(
                  selected = smsInput == "${item.sender}: ${item.body}",
                  onClick = { smsInput = "${item.sender}: ${item.body}" },
                  label = {
                    Text(
                      text = item.sender,
                      maxLines = 1,
                      overflow = TextOverflow.Ellipsis,
                    )
                  },
                  modifier = Modifier.testTag("ai_pick_sms_$idx"),
                )
              }
            }
          }
        }

        OutlinedTextField(
          value = smsInput,
          onValueChange = { smsInput = it },
          label = { Text(strings.aiAnalyzeInputLabel) },
          placeholder = { Text(strings.aiAnalyzeInputHint) },
          minLines = 3,
          maxLines = 5,
          modifier = Modifier.fillMaxWidth().testTag("ai_analyze_input"),
        )

        val isAnalyzing = analysisState is AiAnalysisState.Loading
        Button(
          onClick = { onAnalyzeSms(smsInput) },
          enabled = !isAnalyzing && smsInput.isNotBlank(),
          modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp).testTag("ai_analyze_submit_btn"),
        ) {
          if (isAnalyzing) {
            CircularProgressIndicator(
              modifier = Modifier.size(18.dp),
              strokeWidth = 2.dp,
              color = MaterialTheme.colorScheme.onPrimary,
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(strings.aiThinkingLabel, fontWeight = FontWeight.SemiBold)
          } else {
            Icon(
              imageVector = AppIcons.AutoAwesome,
              contentDescription = null,
              modifier = Modifier.size(18.dp),
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(strings.aiAnalyzeBtn, fontWeight = FontWeight.SemiBold)
          }
        }

        when (analysisState) {
          is AiAnalysisState.Success -> {
            AiAnalysisResultCard(
              strings = strings,
              analysis = analysisState.analysis,
              onCopy = { label, value -> copyText(label, value) },
            )
          }
          is AiAnalysisState.Error -> {
            AiErrorBanner(message = analysisState.message)
          }
          AiAnalysisState.Idle,
          AiAnalysisState.Loading -> Unit
        }
      } else {
        Row(
          modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
          horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          val quickPrompts =
            remember(isBengali) {
              if (isBengali) {
                listOf(
                  strings.aiQuickPromptReminder to
                    "আগামীকাল সকাল ১০টায় অফিস মিটিংয়ের জন্য ভদ্র ও সংক্ষিপ্ত একটি রিমাইন্ডার SMS লিখে দাও।",
                  strings.aiQuickPromptGreeting to
                    "সম্মানিত গ্রাহককে আমাদের সেবা ব্যবহারের জন্য ধন্যবাদ জানিয়ে একটি সুন্দর শুভেচ্ছা মেসেজ লিখে দাও।",
                  strings.aiQuickPromptOtpFilter to
                    "ব্যাংক ও বিকাশ OTP আলাদা প্রোফাইলে অটো ফরওয়ার্ড করার জন্য সেরা কিওয়ার্ড ও সেটিংস পরামর্শ দাও।",
                )
              } else {
                listOf(
                  strings.aiQuickPromptReminder to
                    "Write a short, polite SMS reminder for tomorrow's 10 AM team meeting.",
                  strings.aiQuickPromptGreeting to
                    "Write a warm, professional thank-you greeting message for a valued client.",
                  strings.aiQuickPromptOtpFilter to
                    "Suggest the best sender and keyword filters for routing bank and bKash OTPs to separate profiles.",
                )
              }
            }
          quickPrompts.forEachIndexed { idx, (label, promptText) ->
            FilterChip(
              selected = writerPrompt == promptText,
              onClick = { writerPrompt = promptText },
              label = { Text(label, maxLines = 1) },
              modifier = Modifier.testTag("ai_quick_prompt_$idx"),
            )
          }
        }

        OutlinedTextField(
          value = writerPrompt,
          onValueChange = { writerPrompt = it },
          label = { Text(strings.aiWriterInputLabel) },
          placeholder = { Text(strings.aiWriterInputHint) },
          minLines = 3,
          maxLines = 5,
          modifier = Modifier.fillMaxWidth().testTag("ai_writer_input"),
        )

        val isGenerating =
          writerState is AiWriterState.Loading || writerState is AiWriterState.Streaming
        Button(
          onClick = { onGenerateDraft(writerPrompt) },
          enabled = !isGenerating && writerPrompt.isNotBlank(),
          modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp).testTag("ai_writer_submit_btn"),
        ) {
          if (writerState is AiWriterState.Loading) {
            CircularProgressIndicator(
              modifier = Modifier.size(18.dp),
              strokeWidth = 2.dp,
              color = MaterialTheme.colorScheme.onPrimary,
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(strings.aiThinkingLabel, fontWeight = FontWeight.SemiBold)
          } else {
            Icon(
              imageVector = AppIcons.AutoAwesome,
              contentDescription = null,
              modifier = Modifier.size(18.dp),
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(strings.aiGenerateBtn, fontWeight = FontWeight.SemiBold)
          }
        }

        when (writerState) {
          is AiWriterState.Streaming -> {
            AiDraftResultCard(
              text = writerState.text,
              isStreaming = true,
              copyLabel = strings.copyBtn,
              onCopy = { copyText("AI Draft", writerState.text) },
            )
          }
          is AiWriterState.Success -> {
            AiDraftResultCard(
              text = writerState.text,
              isStreaming = false,
              copyLabel = strings.copyBtn,
              onCopy = { copyText("AI Draft", writerState.text) },
            )
          }
          is AiWriterState.Error -> {
            AiErrorBanner(message = writerState.message)
          }
          AiWriterState.Idle,
          AiWriterState.Loading -> Unit
        }
      }

      Spacer(modifier = Modifier.height(8.dp))
    }
  }
}

@Composable
private fun AiAnalysisResultCard(
  strings: AppStrings,
  analysis: SmsAiAnalysis,
  onCopy: (String, String) -> Unit,
) {
  Surface(
    shape = MaterialTheme.shapes.large,
    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f),
    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
    modifier = Modifier.fillMaxWidth().testTag("ai_analysis_result_card"),
  ) {
    Column(
      modifier = Modifier.fillMaxWidth().padding(16.dp),
      verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Surface(
          shape = CircleShape,
          color = MaterialTheme.colorScheme.primaryContainer,
        ) {
          Text(
            text = "${strings.aiCategoryLabel}: ${analysis.category.ifBlank { "SMS" }}",
            style = MaterialTheme.typography.labelMedium,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onPrimaryContainer,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
          )
        }
        if (analysis.extractedOtp.isNotBlank()) {
          Surface(
            shape = CircleShape,
            color = StatusSuccess.copy(alpha = 0.18f),
          ) {
            Text(
              text = "OTP: ${analysis.extractedOtp}",
              style = MaterialTheme.typography.labelMedium,
              fontWeight = FontWeight.ExtraBold,
              color = StatusSuccess,
              modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
            )
          }
        }
      }

      if (analysis.summary.isNotBlank()) {
        Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
          Text(
            text = strings.aiSummaryLabel,
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.primary,
            fontWeight = FontWeight.Bold,
          )
          Text(
            text = analysis.summary,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurface,
          )
        }
      }

      if (
        analysis.suggestedSenderFilter.isNotBlank() || analysis.suggestedKeywordFilter.isNotBlank()
      ) {
        val filterCombo =
          listOfNotNull(
            analysis.suggestedSenderFilter.takeIf { it.isNotBlank() },
            analysis.suggestedKeywordFilter.takeIf { it.isNotBlank() },
          ).joinToString(" | ")
        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
          Text(
            text = strings.aiSuggestedFilterLabel,
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.secondary,
            fontWeight = FontWeight.Bold,
          )
          Text(
            text = filterCombo,
            style = MaterialTheme.typography.bodyMedium,
            fontWeight = FontWeight.SemiBold,
            color = MaterialTheme.colorScheme.onSurface,
          )
        }
      }

      if (analysis.securityNote.isNotBlank()) {
        Surface(
          shape = MaterialTheme.shapes.medium,
          color = MaterialTheme.colorScheme.surface,
          border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
          modifier = Modifier.fillMaxWidth(),
        ) {
          Row(
            modifier = Modifier.fillMaxWidth().padding(10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
          ) {
            Icon(
              imageVector = Icons.Rounded.CheckCircle,
              contentDescription = strings.aiSecurityNoteLabel,
              tint = MaterialTheme.colorScheme.primary,
              modifier = Modifier.size(18.dp),
            )
            Text(
              text = analysis.securityNote,
              style = MaterialTheme.typography.bodySmall,
              color = MaterialTheme.colorScheme.onSurface,
              modifier = Modifier.weight(1f),
            )
          }
        }
      }

      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
      ) {
        if (analysis.extractedOtp.isNotBlank()) {
          FilledTonalButton(
            onClick = { onCopy("OTP", analysis.extractedOtp) },
            modifier = Modifier.weight(1f).heightIn(min = 48.dp).testTag("ai_copy_otp_btn"),
          ) {
            Text("${strings.copyBtn} OTP", fontWeight = FontWeight.SemiBold)
          }
        }
        val copyableFilter =
          analysis.suggestedKeywordFilter.ifBlank { analysis.suggestedSenderFilter }
        if (copyableFilter.isNotBlank()) {
          FilledTonalButton(
            onClick = { onCopy("SMS Filter", copyableFilter) },
            modifier = Modifier.weight(1f).heightIn(min = 48.dp).testTag("ai_copy_filter_btn"),
          ) {
            Text(strings.copyBtn, fontWeight = FontWeight.SemiBold)
          }
        }
      }
    }
  }
}

@Composable
private fun AiDraftResultCard(
  text: String,
  isStreaming: Boolean,
  copyLabel: String,
  onCopy: () -> Unit,
) {
  Surface(
    shape = MaterialTheme.shapes.large,
    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f),
    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
    modifier = Modifier.fillMaxWidth().testTag("ai_writer_result_card"),
  ) {
    Column(
      modifier = Modifier.fillMaxWidth().padding(16.dp),
      verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
      Text(
        text = text,
        style = MaterialTheme.typography.bodyLarge,
        color = MaterialTheme.colorScheme.onSurface,
      )
      if (!isStreaming) {
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.End,
        ) {
          FilledTonalButton(
            onClick = onCopy,
            modifier = Modifier.heightIn(min = 48.dp).testTag("ai_copy_draft_btn"),
          ) {
            Icon(
              imageVector = AppIcons.ContentCopy,
              contentDescription = null,
              modifier = Modifier.size(16.dp),
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(copyLabel, fontWeight = FontWeight.SemiBold)
          }
        }
      }
    }
  }
}

@Composable
private fun AiErrorBanner(message: String) {
  Surface(
    shape = MaterialTheme.shapes.medium,
    color = StatusError.copy(alpha = 0.14f),
    border = BorderStroke(1.dp, StatusError.copy(alpha = 0.45f)),
    modifier = Modifier.fillMaxWidth().testTag("ai_error_banner"),
  ) {
    Row(
      modifier = Modifier.fillMaxWidth().padding(12.dp),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.spacedBy(10.dp),
    ) {
      Icon(
        imageVector = Icons.Rounded.Warning,
        contentDescription = null,
        tint = StatusError,
        modifier = Modifier.size(20.dp),
      )
      Text(
        text = message,
        style = MaterialTheme.typography.bodySmall,
        color = MaterialTheme.colorScheme.onSurface,
        modifier = Modifier.weight(1f),
      )
    }
  }
}
