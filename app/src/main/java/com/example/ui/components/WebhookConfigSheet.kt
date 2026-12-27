package com.example.ui.components

import android.widget.Toast
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Warning
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SuggestionChip
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.automation.WebLinkSender
import com.example.data.WebhookRequestConfig
import com.example.ui.strings.AppStrings
import com.example.ui.theme.AppIcons
import com.example.ui.theme.StatusError
import com.example.ui.theme.StatusSuccess

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun WebhookConfigSheet(
  strings: AppStrings,
  initialConfig: WebhookRequestConfig,
  onDismiss: () -> Unit,
  onSave: (WebhookRequestConfig) -> Unit,
) {
  val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
  val context = LocalContext.current
  val clipboardManager = LocalClipboardManager.current

  var authHeaderName by remember(initialConfig) {
    mutableStateOf(initialConfig.authHeaderName.ifBlank { "Authorization" })
  }
  var secretToken by remember(initialConfig) { mutableStateOf(initialConfig.secretToken) }
  var showSecretToken by remember { mutableStateOf(false) }
  var customHeadersRaw by remember(initialConfig) { mutableStateOf(initialConfig.customHeadersRaw) }
  var customJsonTemplate by remember(initialConfig) {
    mutableStateOf(initialConfig.customJsonTemplate)
  }

  val samplePreview = remember(customJsonTemplate) {
    WebLinkSender.previewSamplePayload(customJsonTemplate)
  }
  val isTemplateValid = remember(customJsonTemplate) {
    WebLinkSender.validateTemplate(customJsonTemplate)
  }

  ModalBottomSheet(
    onDismissRequest = onDismiss,
    sheetState = sheetState,
  ) {
    Column(
      modifier =
        Modifier.fillMaxWidth()
          .navigationBarsPadding()
          .verticalScroll(rememberScrollState())
          .padding(horizontal = 20.dp, vertical = 8.dp),
      verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
      Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp),
      ) {
        Icon(
          imageVector = AppIcons.Public,
          contentDescription = null,
          tint = MaterialTheme.colorScheme.primary,
          modifier = Modifier.size(26.dp),
        )
        Column(modifier = Modifier.weight(1f)) {
          Text(
            text = strings.webhookApiConfigTitle,
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.SemiBold,
          )
          Text(
            text = strings.webhookApiConfigSubtitle,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )
        }
      }

      HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))

      Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(
          text = strings.webhookAuthHeaderLabel,
          style = MaterialTheme.typography.labelLarge,
          fontWeight = FontWeight.SemiBold,
        )
        val authHeaderPresets = listOf("Authorization", "X-API-Key", "X-Webhook-Secret")
        FlowRow(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.spacedBy(8.dp),
          verticalArrangement = Arrangement.spacedBy(4.dp),
        ) {
          authHeaderPresets.forEach { preset ->
            FilterChip(
              selected = authHeaderName.equals(preset, ignoreCase = true),
              onClick = { authHeaderName = preset },
              label = { Text(preset, maxLines = 1, overflow = TextOverflow.Ellipsis) },
              modifier = Modifier.testTag("webhook_auth_header_preset_$preset"),
            )
          }
        }
        OutlinedTextField(
          value = authHeaderName,
          onValueChange = { authHeaderName = it },
          label = { Text(strings.webhookAuthHeaderLabel) },
          singleLine = true,
          modifier = Modifier.fillMaxWidth().testTag("webhook_auth_header_input"),
        )
        OutlinedTextField(
          value = secretToken,
          onValueChange = { secretToken = it },
          label = { Text(strings.webhookSecretTokenLabel) },
          placeholder = { Text(strings.webhookSecretTokenHint) },
          leadingIcon = { Icon(Icons.Rounded.Lock, contentDescription = null) },
          trailingIcon = {
            TextButton(
              onClick = { showSecretToken = !showSecretToken },
              modifier = Modifier.testTag("webhook_toggle_secret_visibility_btn"),
            ) {
              Text(if (showSecretToken) "Hide" else "Show")
            }
          },
          visualTransformation =
            if (showSecretToken) VisualTransformation.None else PasswordVisualTransformation(),
          singleLine = true,
          modifier = Modifier.fillMaxWidth().testTag("webhook_secret_token_input"),
        )
      }

      OutlinedTextField(
        value = customHeadersRaw,
        onValueChange = { customHeadersRaw = it },
        label = { Text(strings.webhookCustomHeadersLabel) },
        placeholder = { Text(strings.webhookCustomHeadersHint) },
        minLines = 2,
        maxLines = 5,
        textStyle = MaterialTheme.typography.bodySmall.copy(fontFamily = FontFamily.Monospace),
        modifier = Modifier.fillMaxWidth().testTag("webhook_custom_headers_input"),
      )

      HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))

      Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(
          text = strings.webhookJsonTemplateLabel,
          style = MaterialTheme.typography.labelLarge,
          fontWeight = FontWeight.SemiBold,
        )
        FlowRow(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.spacedBy(8.dp),
          verticalArrangement = Arrangement.spacedBy(4.dp),
        ) {
          FilterChip(
            selected = customJsonTemplate.isBlank(),
            onClick = { customJsonTemplate = "" },
            label = { Text(strings.webhookPresetDefault) },
            modifier = Modifier.testTag("webhook_preset_default"),
          )
          FilterChip(
            selected = customJsonTemplate.trim() == WebLinkSender.EXTENSION_OTP_TEMPLATE,
            onClick = { customJsonTemplate = WebLinkSender.EXTENSION_OTP_TEMPLATE },
            label = { Text(strings.webhookPresetExtensionOtp) },
            modifier = Modifier.testTag("webhook_preset_extension_otp"),
          )
          FilterChip(
            selected = customJsonTemplate.trim() == WebLinkSender.SIMPLE_TEXT_TEMPLATE,
            onClick = { customJsonTemplate = WebLinkSender.SIMPLE_TEXT_TEMPLATE },
            label = { Text(strings.webhookPresetSimpleText) },
            modifier = Modifier.testTag("webhook_preset_simple_text"),
          )
        }

        OutlinedTextField(
          value = customJsonTemplate,
          onValueChange = { customJsonTemplate = it },
          placeholder = { Text(strings.webhookJsonTemplateHint) },
          minLines = 3,
          maxLines = 6,
          isError = !isTemplateValid,
          supportingText = {
            if (!isTemplateValid) {
              Text(strings.webhookJsonInvalidError, color = StatusError)
            }
          },
          textStyle = MaterialTheme.typography.bodySmall.copy(fontFamily = FontFamily.Monospace),
          modifier = Modifier.fillMaxWidth().testTag("webhook_json_template_input"),
        )

        Text(
          text = strings.webhookInsertPlaceholderLabel,
          style = MaterialTheme.typography.labelSmall,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        FlowRow(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.spacedBy(6.dp),
          verticalArrangement = Arrangement.spacedBy(4.dp),
        ) {
          WebLinkSender.PLACEHOLDER_TOKENS.forEach { token ->
            SuggestionChip(
              onClick = {
                customJsonTemplate =
                  if (customJsonTemplate.isBlank()) {
                    "{\"value\":\"$token\"}"
                  } else {
                    "$customJsonTemplate$token"
                  }
              },
              label = { Text(token, style = MaterialTheme.typography.labelSmall) },
              modifier = Modifier.testTag("webhook_placeholder_$token"),
            )
          }
        }

        Surface(
          shape = MaterialTheme.shapes.small,
          color =
            if (isTemplateValid) MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f)
            else StatusError.copy(alpha = 0.1f),
          modifier = Modifier.fillMaxWidth().testTag("webhook_json_preview_box"),
        ) {
          Column(
            modifier = Modifier.fillMaxWidth().padding(10.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp),
          ) {
            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.SpaceBetween,
              verticalAlignment = Alignment.CenterVertically,
            ) {
              Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp),
              ) {
                Icon(
                  imageVector =
                    if (isTemplateValid) Icons.Rounded.CheckCircle else Icons.Rounded.Warning,
                  contentDescription = null,
                  tint = if (isTemplateValid) StatusSuccess else StatusError,
                  modifier = Modifier.size(16.dp),
                )
                Text(
                  text =
                    "${strings.webhookJsonPreviewLabel} • " +
                      if (isTemplateValid) strings.webhookJsonValidLabel else "Invalid",
                  style = MaterialTheme.typography.labelSmall,
                  fontWeight = FontWeight.SemiBold,
                  color = if (isTemplateValid) StatusSuccess else StatusError,
                )
              }
              IconButton(
                onClick = {
                  clipboardManager.setText(AnnotatedString(samplePreview))
                  Toast.makeText(context, strings.copiedToClipboardToast, Toast.LENGTH_SHORT).show()
                },
                modifier = Modifier.size(36.dp).testTag("webhook_copy_preview_btn"),
              ) {
                Icon(
                  imageVector = AppIcons.ContentCopy,
                  contentDescription = strings.copyBtn,
                  modifier = Modifier.size(16.dp),
                )
              }
            }
            Text(
              text = samplePreview,
              style = MaterialTheme.typography.bodySmall.copy(fontFamily = FontFamily.Monospace),
              color = MaterialTheme.colorScheme.onSurface,
            )
          }
        }
      }

      Row(
        modifier = Modifier.fillMaxWidth().padding(top = 4.dp, bottom = 12.dp),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
      ) {
        OutlinedButton(
          onClick = {
            authHeaderName = "Authorization"
            secretToken = ""
            customHeadersRaw = ""
            customJsonTemplate = ""
          },
          modifier = Modifier.heightIn(min = 48.dp).testTag("webhook_reset_config_btn"),
        ) {
          Icon(Icons.Rounded.Refresh, contentDescription = null, modifier = Modifier.size(18.dp))
          Spacer(modifier = Modifier.width(6.dp))
          Text(strings.webhookResetConfigBtn, maxLines = 1, overflow = TextOverflow.Ellipsis)
        }
        Button(
          onClick = {
            onSave(
              WebhookRequestConfig(
                authHeaderName = authHeaderName.trim().ifBlank { "Authorization" },
                secretToken = secretToken.trim(),
                customHeadersRaw = customHeadersRaw.trim(),
                customJsonTemplate = customJsonTemplate.trim(),
              )
            )
          },
          enabled = isTemplateValid,
          modifier =
            Modifier.weight(1f).heightIn(min = 48.dp).testTag("webhook_save_config_btn"),
        ) {
          Text(strings.webhookSaveConfigBtn, maxLines = 1, overflow = TextOverflow.Ellipsis)
        }
      }
    }
  }
}
