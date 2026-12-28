package com.example.ui.screens

import android.widget.Toast
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Send
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Warning
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SuggestionChip
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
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
import com.example.data.AppThemeMode
import com.example.data.PairingNumberUtils
import com.example.data.WebhookEndpointEntity
import com.example.data.WebhookHeaderCodec
import com.example.data.WebhookRequestConfig
import com.example.data.WebhookTestState
import com.example.ui.MainUiState
import com.example.ui.components.WebhookHeadersEditor
import com.example.ui.strings.AppStrings
import com.example.ui.theme.AppIcons
import com.example.ui.theme.AppSelectionStyles
import com.example.ui.theme.StatusError
import com.example.ui.theme.StatusSuccess
import com.example.ui.theme.StatusWarning

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun WebhookSettingsScreen(
  uiState: MainUiState,
  onAddEndpoint: () -> Unit,
  onEditEndpoint: (WebhookEndpointEntity) -> Unit,
  onToggleEndpoint: (WebhookEndpointEntity, Boolean) -> Unit,
  onDeleteEndpoint: (WebhookEndpointEntity) -> Unit,
  onTestEndpoint: (WebhookEndpointEntity) -> Unit,
  onDismissTestResult: () -> Unit,
  onSavePairingConfig: (Boolean, String) -> Unit,
  onSaveGlobalConfig: (WebhookRequestConfig) -> Unit,
  onToggleWebhookAutoRetry: (Boolean) -> Unit,
  onRetryPendingWebhooksNow: () -> Unit,
  onClearPendingWebhooks: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val strings = uiState.strings
  val isDark = uiState.themeMode == AppThemeMode.DARK
  val context = LocalContext.current
  val clipboardManager = LocalClipboardManager.current

  val initialConfig = uiState.webhookRequestConfig
  var pairingEnabled by remember(initialConfig) { mutableStateOf(initialConfig.pairingEnabled) }
  var pairingNumber by remember(initialConfig) { mutableStateOf(initialConfig.defaultPairingNumber) }
  var showPairingError by remember { mutableStateOf(false) }

  var authHeaderName by remember(initialConfig) {
    mutableStateOf(initialConfig.authHeaderName.ifBlank { "Authorization" })
  }
  var secretToken by remember(initialConfig) { mutableStateOf(initialConfig.secretToken) }
  var showSecretToken by remember { mutableStateOf(false) }
  var globalHeaders by remember(initialConfig) {
    mutableStateOf(WebhookHeaderCodec.parseLines(initialConfig.customHeadersRaw))
  }
  var customJsonTemplate by remember(initialConfig) {
    mutableStateOf(initialConfig.customJsonTemplate)
  }
  var deletingEndpoint by remember { mutableStateOf<WebhookEndpointEntity?>(null) }

  val cleanDraftPairing = remember(pairingNumber) { PairingNumberUtils.sanitize(pairingNumber) }
  val isDraftPairingValid = remember(cleanDraftPairing) { PairingNumberUtils.isValid(cleanDraftPairing) }
  val samplePreview = remember(customJsonTemplate, cleanDraftPairing) {
    WebLinkSender.previewSamplePayload(
      template = customJsonTemplate,
      samplePairingNumber = cleanDraftPairing.ifBlank { "PAIR-101" },
    )
  }
  val isTemplateValid = remember(customJsonTemplate) {
    WebLinkSender.validateTemplate(customJsonTemplate)
  }
  val activeGlobalHeadersCount =
    remember(secretToken, globalHeaders) {
      globalHeaders.size + if (secretToken.isNotBlank()) 1 else 0
    }

  Box(modifier = modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
    LazyColumn(
      modifier = Modifier.fillMaxSize().widthIn(max = 720.dp),
      contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 104.dp),
      verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
      // Hero Summary Card
      item {
        Surface(
          shape = RoundedCornerShape(22.dp),
          color = MaterialTheme.colorScheme.surface,
          shadowElevation = if (isDark) 2.dp else 4.dp,
          border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
          modifier = Modifier.fillMaxWidth().testTag("webhook_settings_hero_card"),
        ) {
          Column(
            modifier = Modifier.fillMaxWidth().padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
          ) {
            Row(
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
              Box(
                modifier =
                  Modifier.size(46.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(MaterialTheme.colorScheme.primaryContainer),
                contentAlignment = Alignment.Center,
              ) {
                Icon(
                  imageVector = AppIcons.Public,
                  contentDescription = null,
                  tint = MaterialTheme.colorScheme.primary,
                  modifier = Modifier.size(24.dp),
                )
              }
              Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                  text = strings.webhookScreenTitle,
                  style = MaterialTheme.typography.titleLarge,
                  fontWeight = FontWeight.ExtraBold,
                  color = MaterialTheme.colorScheme.onSurface,
                )
                Text(
                  text = strings.webhookScreenSubtitle,
                  style = MaterialTheme.typography.bodySmall,
                  color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
              }
            }

            FlowRow(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.spacedBy(8.dp),
              verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
              WebhookStatusChip(
                text =
                  String.format(
                    strings.webhookEndpointsCountFormat,
                    uiState.activeWebhookEndpointCount,
                    uiState.webhookEndpoints.size,
                  ),
                color = MaterialTheme.colorScheme.primary,
              )
              WebhookStatusChip(
                text = String.format(strings.webhookHeadersCountFormat, activeGlobalHeadersCount),
                color = MaterialTheme.colorScheme.secondary,
              )
              WebhookStatusChip(
                text =
                  if (initialConfig.effectivePairingNumber.isNotBlank()) {
                    String.format(
                      strings.webhookPairingActiveBadgeFormat,
                      initialConfig.effectivePairingNumber,
                    )
                  } else {
                    strings.webhookPairingOffBadge
                  },
                color =
                  if (initialConfig.effectivePairingNumber.isNotBlank()) StatusSuccess
                  else MaterialTheme.colorScheme.tertiary,
              )
              WebhookStatusChip(
                text =
                  if (uiState.readiness.isNetworkAvailable) strings.statusOnShort
                  else strings.statusOffShort,
                color = if (uiState.readiness.isNetworkAvailable) StatusSuccess else StatusWarning,
              )
            }
          }
        }
      }

      // Dedicated Web Link OTP Pairing System Card
      item {
        Surface(
          shape = RoundedCornerShape(22.dp),
          color = MaterialTheme.colorScheme.surface,
          shadowElevation = if (isDark) 2.dp else 4.dp,
          border =
            BorderStroke(
              1.2.dp,
              if (pairingEnabled) MaterialTheme.colorScheme.primary.copy(alpha = 0.5f)
              else MaterialTheme.colorScheme.outlineVariant,
            ),
          modifier = Modifier.fillMaxWidth().testTag("webhook_otp_pairing_card"),
        ) {
          Column(
            modifier = Modifier.fillMaxWidth().padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
          ) {
            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.SpaceBetween,
              verticalAlignment = Alignment.CenterVertically,
            ) {
              Column(modifier = Modifier.weight(1f).padding(end = 12.dp), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                  text = strings.webhookPairingSectionTitle,
                  style = MaterialTheme.typography.titleMedium,
                  fontWeight = FontWeight.ExtraBold,
                  color = MaterialTheme.colorScheme.onSurface,
                )
                Text(
                  text = strings.webhookPairingSectionSubtitle,
                  style = MaterialTheme.typography.bodySmall,
                  color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
              }
              Switch(
                checked = pairingEnabled,
                onCheckedChange = { enabled ->
                  pairingEnabled = enabled
                  showPairingError = false
                  if (enabled && pairingNumber.isBlank()) {
                    pairingNumber = PairingNumberUtils.generateSixDigitCode()
                  }
                },
                modifier = Modifier.testTag("webhook_global_pairing_switch"),
              )
            }

            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

            OutlinedTextField(
              value = pairingNumber,
              onValueChange = {
                pairingNumber = it
                showPairingError = false
              },
              label = { Text(strings.webhookPairingNumberLabel) },
              placeholder = { Text(strings.webhookPairingNumberHint) },
              leadingIcon = { Icon(Icons.Rounded.Lock, contentDescription = null) },
              trailingIcon = {
                if (cleanDraftPairing.isNotBlank()) {
                  IconButton(
                    onClick = {
                      clipboardManager.setText(AnnotatedString(cleanDraftPairing))
                      Toast.makeText(context, strings.copiedToClipboardToast, Toast.LENGTH_SHORT)
                        .show()
                    },
                    modifier = Modifier.testTag("webhook_copy_pairing_number_btn"),
                  ) {
                    Icon(
                      imageVector = AppIcons.ContentCopy,
                      contentDescription = strings.copyBtn,
                      modifier = Modifier.size(18.dp),
                    )
                  }
                }
              },
              isError = showPairingError || (pairingEnabled && pairingNumber.isNotBlank() && !isDraftPairingValid),
              supportingText = {
                if (showPairingError || (pairingEnabled && pairingNumber.isNotBlank() && !isDraftPairingValid)) {
                  Text(strings.webhookPairingInvalidError, color = StatusError)
                } else {
                  Text(strings.webhookPairingHelperNote)
                }
              },
              singleLine = true,
              textStyle = MaterialTheme.typography.titleSmall.copy(
                fontFamily = FontFamily.Monospace,
                fontWeight = FontWeight.Bold,
              ),
              modifier = Modifier.fillMaxWidth().testTag("webhook_global_pairing_number_input"),
            )

            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
              OutlinedButton(
                onClick = {
                  pairingNumber = PairingNumberUtils.generateSixDigitCode()
                  pairingEnabled = true
                  showPairingError = false
                },
                modifier = Modifier.heightIn(min = 48.dp).testTag("webhook_generate_pairing_btn"),
              ) {
                Icon(Icons.Rounded.Refresh, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text(strings.webhookPairingGenerateBtn, maxLines = 1)
              }
              Button(
                onClick = {
                  if (pairingEnabled && !isDraftPairingValid) {
                    showPairingError = true
                    return@Button
                  }
                  onSavePairingConfig(pairingEnabled, cleanDraftPairing)
                },
                modifier =
                  Modifier.weight(1f).heightIn(min = 48.dp).testTag("webhook_save_pairing_btn"),
              ) {
                Text(
                  strings.webhookPairingSaveBtn,
                  fontWeight = FontWeight.Bold,
                  maxLines = 1,
                  overflow = TextOverflow.Ellipsis,
                )
              }
            }
          }
        }
      }

      // Live Test POST Feedback Banner
      item {
        val testState = uiState.webhookTestState
        AnimatedVisibility(visible = testState !is WebhookTestState.Idle) {
          when (testState) {
            is WebhookTestState.Sending -> {
              Surface(
                shape = RoundedCornerShape(16.dp),
                color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.7f),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.4f)),
                modifier = Modifier.fillMaxWidth().testTag("webhook_test_sending_banner"),
              ) {
                Row(
                  modifier = Modifier.fillMaxWidth().padding(14.dp),
                  verticalAlignment = Alignment.CenterVertically,
                  horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                  CircularProgressIndicator(
                    modifier = Modifier.size(20.dp),
                    strokeWidth = 2.5.dp,
                  )
                  Text(
                    text = strings.webhookTestingLabel,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onPrimaryContainer,
                  )
                }
              }
            }
            is WebhookTestState.Result -> {
              val accent = if (testState.success) StatusSuccess else StatusError
              Surface(
                shape = RoundedCornerShape(16.dp),
                color = accent.copy(alpha = 0.12f),
                border = BorderStroke(1.dp, accent.copy(alpha = 0.45f)),
                modifier = Modifier.fillMaxWidth().testTag("webhook_test_result_banner"),
              ) {
                Row(
                  modifier = Modifier.fillMaxWidth().padding(start = 14.dp, end = 6.dp, top = 10.dp, bottom = 10.dp),
                  verticalAlignment = Alignment.CenterVertically,
                  horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                  Icon(
                    imageVector =
                      if (testState.success) Icons.Rounded.CheckCircle else Icons.Rounded.Warning,
                    contentDescription = null,
                    tint = accent,
                    modifier = Modifier.size(22.dp),
                  )
                  Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text(
                      text =
                        if (testState.success) {
                          String.format(
                            strings.webhookTestSuccessFormat,
                            testState.statusCode,
                            testState.latencyMs,
                          )
                        } else {
                          String.format(
                            strings.webhookTestFailedFormat,
                            testState.detail,
                            testState.latencyMs,
                          )
                        },
                      style = MaterialTheme.typography.titleSmall,
                      fontWeight = FontWeight.Bold,
                      color = accent,
                    )
                    Text(
                      text = "${testState.endpointName} • ${testState.url}",
                      style = MaterialTheme.typography.labelSmall.copy(fontFamily = FontFamily.Monospace),
                      color = MaterialTheme.colorScheme.onSurfaceVariant,
                      maxLines = 2,
                      overflow = TextOverflow.Ellipsis,
                    )
                  }
                  IconButton(
                    onClick = onDismissTestResult,
                    modifier = Modifier.size(48.dp).testTag("webhook_dismiss_test_result_btn"),
                  ) {
                    Icon(
                      imageVector = Icons.Rounded.Close,
                      contentDescription = strings.cancel,
                      tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                  }
                }
              }
            }
            WebhookTestState.Idle -> Unit
          }
        }
      }

      // Section 1: HTTP POST Endpoints Header
      item {
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically,
        ) {
          Text(
            text = strings.webhookEndpointsSectionTitle,
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onBackground,
          )
          FilledTonalButton(
            onClick = onAddEndpoint,
            modifier = Modifier.heightIn(min = 48.dp).testTag("webhook_add_endpoint_btn"),
          ) {
            Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(18.dp))
            Spacer(modifier = Modifier.width(4.dp))
            Text(strings.webhookAddEndpointBtn, fontWeight = FontWeight.Bold)
          }
        }
      }

      if (uiState.webhookEndpoints.isEmpty()) {
        item {
          Surface(
            shape = RoundedCornerShape(20.dp),
            color = MaterialTheme.colorScheme.surface,
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
            modifier = Modifier.fillMaxWidth().testTag("webhook_endpoints_empty_card"),
          ) {
            Column(
              modifier = Modifier.fillMaxWidth().padding(20.dp),
              horizontalAlignment = Alignment.CenterHorizontally,
              verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
              Box(
                modifier =
                  Modifier.size(52.dp)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.primaryContainer),
                contentAlignment = Alignment.Center,
              ) {
                Icon(
                  imageVector = AppIcons.Public,
                  contentDescription = null,
                  tint = MaterialTheme.colorScheme.primary,
                  modifier = Modifier.size(28.dp),
                )
              }
              Text(
                text = strings.webhookEmptyTitle,
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface,
              )
              Text(
                text = strings.webhookEmptySubtitle,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
              )
              Button(
                onClick = onAddEndpoint,
                modifier = Modifier.heightIn(min = 48.dp).testTag("webhook_empty_add_endpoint_btn"),
              ) {
                Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text(strings.webhookAddEndpointBtn, fontWeight = FontWeight.Bold)
              }
            }
          }
        }
      } else {
        items(uiState.webhookEndpoints, key = { "webhook_endpoint_${it.id}" }) { endpoint ->
          val isTestingThis =
            (uiState.webhookTestState as? WebhookTestState.Sending)?.endpointId == endpoint.id
          WebhookEndpointCard(
            endpoint = endpoint,
            strings = strings,
            isDark = isDark,
            isTesting = isTestingThis,
            onToggleEnabled = { enabled -> onToggleEndpoint(endpoint, enabled) },
            onTest = { onTestEndpoint(endpoint) },
            onEdit = { onEditEndpoint(endpoint) },
            onDelete = { deletingEndpoint = endpoint },
          )
        }
      }

      // Section 2: Global Authentication & Custom HTTP Headers
      item {
        Surface(
          shape = RoundedCornerShape(22.dp),
          color = MaterialTheme.colorScheme.surface,
          shadowElevation = if (isDark) 2.dp else 3.dp,
          border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
          modifier = Modifier.fillMaxWidth().testTag("webhook_global_headers_card"),
        ) {
          Column(
            modifier = Modifier.fillMaxWidth().padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
          ) {
            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
              Text(
                text = strings.webhookGlobalHeadersTitle,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface,
              )
              Text(
                text = strings.webhookGlobalHeadersSubtitle,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
              )
            }

            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

            val authHeaderPresets = listOf("Authorization", "X-API-Key", "X-Webhook-Secret")
            FlowRow(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.spacedBy(8.dp),
              verticalArrangement = Arrangement.spacedBy(4.dp),
            ) {
              authHeaderPresets.forEach { preset ->
                val isSelected = authHeaderName.equals(preset, ignoreCase = true)
                FilterChip(
                  selected = isSelected,
                  onClick = { authHeaderName = preset },
                  leadingIcon =
                    if (isSelected) {
                      {
                        Icon(
                          imageVector = Icons.Rounded.Check,
                          contentDescription = null,
                          modifier = Modifier.size(16.dp),
                        )
                      }
                    } else null,
                  label = {
                    Text(
                      text = preset,
                      fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                      maxLines = 1,
                      overflow = TextOverflow.Ellipsis,
                    )
                  },
                  colors = AppSelectionStyles.filterChipColors(),
                  border = AppSelectionStyles.filterChipBorder(isSelected),
                  modifier = Modifier.testTag("webhook_global_auth_preset_$preset"),
                )
              }
            }

            OutlinedTextField(
              value = authHeaderName,
              onValueChange = { authHeaderName = it },
              label = { Text(strings.webhookAuthHeaderLabel) },
              singleLine = true,
              textStyle = MaterialTheme.typography.bodySmall.copy(fontFamily = FontFamily.Monospace),
              modifier = Modifier.fillMaxWidth().testTag("webhook_global_auth_header_input"),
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
                  modifier = Modifier.heightIn(min = 48.dp).testTag("webhook_global_toggle_secret_btn"),
                ) {
                  Text(if (showSecretToken) "Hide" else "Show")
                }
              },
              visualTransformation =
                if (showSecretToken) VisualTransformation.None else PasswordVisualTransformation(),
              singleLine = true,
              modifier = Modifier.fillMaxWidth().testTag("webhook_global_secret_token_input"),
            )

            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

            Text(
              text = strings.webhookCustomHeadersLabel,
              style = MaterialTheme.typography.titleSmall,
              fontWeight = FontWeight.Bold,
            )

            WebhookHeadersEditor(
              strings = strings,
              headers = globalHeaders,
              onHeadersChange = { globalHeaders = it },
              tagPrefix = "webhook_global",
            )
          }
        }
      }

      // Section 3: JSON Payload Template & Live Preview
      item {
        Surface(
          shape = RoundedCornerShape(22.dp),
          color = MaterialTheme.colorScheme.surface,
          shadowElevation = if (isDark) 2.dp else 3.dp,
          border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
          modifier = Modifier.fillMaxWidth().testTag("webhook_json_payload_card"),
        ) {
          Column(
            modifier = Modifier.fillMaxWidth().padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
          ) {
            Text(
              text = strings.webhookJsonTemplateLabel,
              style = MaterialTheme.typography.titleMedium,
              fontWeight = FontWeight.Bold,
              color = MaterialTheme.colorScheme.onSurface,
            )

            FlowRow(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.spacedBy(8.dp),
              verticalArrangement = Arrangement.spacedBy(4.dp),
            ) {
              val isDefaultSelected = customJsonTemplate.isBlank()
              FilterChip(
                selected = isDefaultSelected,
                onClick = { customJsonTemplate = "" },
                leadingIcon =
                  if (isDefaultSelected) {
                    {
                      Icon(
                        imageVector = Icons.Rounded.Check,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp),
                      )
                    }
                  } else null,
                label = {
                  Text(
                    text = strings.webhookPresetDefault,
                    fontWeight = if (isDefaultSelected) FontWeight.Bold else FontWeight.Medium,
                  )
                },
                colors = AppSelectionStyles.filterChipColors(),
                border = AppSelectionStyles.filterChipBorder(isDefaultSelected),
                modifier = Modifier.testTag("webhook_screen_preset_default"),
              )
              val isOtpSelected = customJsonTemplate.trim() == WebLinkSender.EXTENSION_OTP_TEMPLATE
              FilterChip(
                selected = isOtpSelected,
                onClick = { customJsonTemplate = WebLinkSender.EXTENSION_OTP_TEMPLATE },
                leadingIcon =
                  if (isOtpSelected) {
                    {
                      Icon(
                        imageVector = Icons.Rounded.Check,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp),
                      )
                    }
                  } else null,
                label = {
                  Text(
                    text = strings.webhookPresetExtensionOtp,
                    fontWeight = if (isOtpSelected) FontWeight.Bold else FontWeight.Medium,
                  )
                },
                colors = AppSelectionStyles.filterChipColors(),
                border = AppSelectionStyles.filterChipBorder(isOtpSelected),
                modifier = Modifier.testTag("webhook_screen_preset_extension_otp"),
              )
              val isSimpleSelected = customJsonTemplate.trim() == WebLinkSender.SIMPLE_TEXT_TEMPLATE
              FilterChip(
                selected = isSimpleSelected,
                onClick = { customJsonTemplate = WebLinkSender.SIMPLE_TEXT_TEMPLATE },
                leadingIcon =
                  if (isSimpleSelected) {
                    {
                      Icon(
                        imageVector = Icons.Rounded.Check,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp),
                      )
                    }
                  } else null,
                label = {
                  Text(
                    text = strings.webhookPresetSimpleText,
                    fontWeight = if (isSimpleSelected) FontWeight.Bold else FontWeight.Medium,
                  )
                },
                colors = AppSelectionStyles.filterChipColors(),
                border = AppSelectionStyles.filterChipBorder(isSimpleSelected),
                modifier = Modifier.testTag("webhook_screen_preset_simple_text"),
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
              modifier = Modifier.fillMaxWidth().testTag("webhook_screen_json_input"),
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
                      if (customJsonTemplate.isBlank()) "{\"value\":\"$token\"}"
                      else "$customJsonTemplate$token"
                  },
                  label = { Text(token, style = MaterialTheme.typography.labelSmall) },
                  modifier = Modifier.testTag("webhook_screen_token_$token"),
                )
              }
            }

            Surface(
              shape = RoundedCornerShape(14.dp),
              color =
                if (isTemplateValid) MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f)
                else StatusError.copy(alpha = 0.1f),
              border =
                BorderStroke(
                  1.dp,
                  if (isTemplateValid) MaterialTheme.colorScheme.outlineVariant
                  else StatusError.copy(alpha = 0.4f),
                ),
              modifier = Modifier.fillMaxWidth().testTag("webhook_screen_json_preview"),
            ) {
              Column(
                modifier = Modifier.fillMaxWidth().padding(12.dp),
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
                      fontWeight = FontWeight.Bold,
                      color = if (isTemplateValid) StatusSuccess else StatusError,
                    )
                  }
                  IconButton(
                    onClick = {
                      clipboardManager.setText(AnnotatedString(samplePreview))
                      Toast.makeText(context, strings.copiedToClipboardToast, Toast.LENGTH_SHORT)
                        .show()
                    },
                    modifier = Modifier.size(48.dp).testTag("webhook_screen_copy_preview_btn"),
                  ) {
                    Icon(
                      imageVector = AppIcons.ContentCopy,
                      contentDescription = strings.copyBtn,
                      modifier = Modifier.size(18.dp),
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

            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
              OutlinedButton(
                onClick = {
                  authHeaderName = "Authorization"
                  secretToken = ""
                  globalHeaders = emptyList()
                  customJsonTemplate = ""
                },
                modifier = Modifier.heightIn(min = 48.dp).testTag("webhook_screen_reset_global_btn"),
              ) {
                Icon(Icons.Rounded.Refresh, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text(strings.webhookResetConfigBtn, maxLines = 1)
              }
              Button(
                onClick = {
                  onSaveGlobalConfig(
                    WebhookRequestConfig(
                      authHeaderName = authHeaderName.trim().ifBlank { "Authorization" },
                      secretToken = secretToken.trim(),
                      customHeadersRaw = WebhookHeaderCodec.serializeLines(globalHeaders),
                      customJsonTemplate = customJsonTemplate.trim(),
                      pairingEnabled = pairingEnabled,
                      defaultPairingNumber = cleanDraftPairing,
                    )
                  )
                },
                enabled = isTemplateValid,
                modifier =
                  Modifier.weight(1f).heightIn(min = 48.dp).testTag("webhook_screen_save_global_btn"),
              ) {
                Text(
                  strings.webhookSaveConfigBtn,
                  fontWeight = FontWeight.Bold,
                  maxLines = 1,
                  overflow = TextOverflow.Ellipsis,
                )
              }
            }
          }
        }
      }

      // Section 4: Delivery & Auto-Retry Queue
      item {
        Surface(
          shape = RoundedCornerShape(22.dp),
          color = MaterialTheme.colorScheme.surface,
          shadowElevation = if (isDark) 2.dp else 3.dp,
          border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
          modifier = Modifier.fillMaxWidth().testTag("webhook_retry_queue_card"),
        ) {
          Column(
            modifier = Modifier.fillMaxWidth().padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
          ) {
            Text(
              text = strings.webhookRetrySectionTitle,
              style = MaterialTheme.typography.titleMedium,
              fontWeight = FontWeight.Bold,
              color = MaterialTheme.colorScheme.onSurface,
            )

            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.SpaceBetween,
              verticalAlignment = Alignment.CenterVertically,
            ) {
              Column(modifier = Modifier.weight(1f).padding(end = 12.dp)) {
                Text(
                  text = strings.webhookAutoRetryTitle,
                  style = MaterialTheme.typography.titleSmall,
                  fontWeight = FontWeight.Bold,
                )
                Text(
                  text =
                    if (uiState.webhookAutoRetry) strings.webhookAutoRetryEnabledDesc
                    else strings.webhookAutoRetryDisabledDesc,
                  style = MaterialTheme.typography.bodySmall,
                  color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
              }
              Switch(
                checked = uiState.webhookAutoRetry,
                onCheckedChange = onToggleWebhookAutoRetry,
                modifier = Modifier.testTag("webhook_screen_auto_retry_switch"),
              )
            }

            if (uiState.pendingWebhookRetries.isNotEmpty()) {
              HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
              Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
              ) {
                WebhookStatusChip(
                  text =
                    String.format(
                      strings.webhookPendingRetriesFormat,
                      uiState.pendingWebhookRetries.size,
                    ),
                  color = StatusWarning,
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                  TextButton(
                    onClick = onClearPendingWebhooks,
                    modifier = Modifier.heightIn(min = 48.dp).testTag("webhook_screen_clear_queue_btn"),
                  ) {
                    Text(strings.webhookClearQueueBtn, color = MaterialTheme.colorScheme.error)
                  }
                  FilledTonalButton(
                    onClick = onRetryPendingWebhooksNow,
                    modifier = Modifier.heightIn(min = 48.dp).testTag("webhook_screen_retry_now_btn"),
                  ) {
                    Text(strings.webhookRetryNowBtn, fontWeight = FontWeight.Bold)
                  }
                }
              }
            }
          }
        }
      }
    }
  }

  deletingEndpoint?.let { target ->
    AlertDialog(
      onDismissRequest = { deletingEndpoint = null },
      title = { Text(strings.webhookDeleteEndpointTitle) },
      text = {
        Text(String.format(strings.webhookDeleteEndpointMessageFormat, target.name))
      },
      confirmButton = {
        TextButton(
          onClick = {
            deletingEndpoint = null
            onDeleteEndpoint(target)
          },
          modifier = Modifier.testTag("webhook_confirm_delete_btn"),
        ) {
          Text(strings.delete, color = MaterialTheme.colorScheme.error, fontWeight = FontWeight.Bold)
        }
      },
      dismissButton = {
        TextButton(
          onClick = { deletingEndpoint = null },
          modifier = Modifier.testTag("webhook_cancel_delete_btn"),
        ) {
          Text(strings.cancel)
        }
      },
    )
  }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun WebhookEndpointCard(
  endpoint: WebhookEndpointEntity,
  strings: AppStrings,
  isDark: Boolean,
  isTesting: Boolean,
  onToggleEnabled: (Boolean) -> Unit,
  onTest: () -> Unit,
  onEdit: () -> Unit,
  onDelete: () -> Unit,
) {
  val customHeaderCount = remember(endpoint.customHeadersRaw) {
    WebhookHeaderCodec.parseLines(endpoint.customHeadersRaw).size
  }
  val isHttps = remember(endpoint.url) { endpoint.url.startsWith("https://", ignoreCase = true) }

  Surface(
    shape = RoundedCornerShape(20.dp),
    color = MaterialTheme.colorScheme.surface,
    shadowElevation = if (isDark) 2.dp else 3.dp,
    border =
      BorderStroke(
        1.dp,
        if (endpoint.isEnabled) MaterialTheme.colorScheme.primary.copy(alpha = 0.35f)
        else MaterialTheme.colorScheme.outlineVariant,
      ),
    modifier = Modifier.fillMaxWidth().testTag("webhook_endpoint_card_${endpoint.id}"),
  ) {
    Column(
      modifier = Modifier.fillMaxWidth().padding(16.dp),
      verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp),
      ) {
        Surface(
          shape = RoundedCornerShape(8.dp),
          color = MaterialTheme.colorScheme.primary,
        ) {
          Text(
            text = strings.webhookMethodPostBadge,
            style = MaterialTheme.typography.labelSmall,
            fontWeight = FontWeight.ExtraBold,
            color = MaterialTheme.colorScheme.onPrimary,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
          )
        }
        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
          Text(
            text = endpoint.name,
            style = MaterialTheme.typography.titleSmall,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onSurface,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
          )
          Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp),
          ) {
            Icon(
              imageVector = if (isHttps) Icons.Rounded.Lock else Icons.Rounded.Warning,
              contentDescription = null,
              tint = if (isHttps) StatusSuccess else StatusWarning,
              modifier = Modifier.size(13.dp),
            )
            Text(
              text = endpoint.url,
              style = MaterialTheme.typography.bodySmall.copy(fontFamily = FontFamily.Monospace),
              color = MaterialTheme.colorScheme.onSurfaceVariant,
              maxLines = 2,
              overflow = TextOverflow.Ellipsis,
            )
          }
        }
        Switch(
          checked = endpoint.isEnabled,
          onCheckedChange = onToggleEnabled,
          modifier = Modifier.testTag("webhook_endpoint_switch_${endpoint.id}"),
        )
      }

      FlowRow(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(6.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp),
      ) {
        if (endpoint.pairingEnabled && endpoint.pairingNumber.isNotBlank()) {
          WebhookStatusChip(
            text = String.format(strings.webhookPairingActiveBadgeFormat, endpoint.pairingNumber),
            color = StatusSuccess,
          )
        }
        if (endpoint.onlyOtpMessages) {
          WebhookStatusChip(
            text = strings.webhookOnlyOtpBadge,
            color = StatusWarning,
          )
        }
        WebhookStatusChip(
          text = strings.simSlotFilterLabel(endpoint.simSlotFilter),
          color = MaterialTheme.colorScheme.primary,
        )
        WebhookStatusChip(
          text = String.format(strings.webhookHeadersCountFormat, customHeaderCount),
          color = MaterialTheme.colorScheme.secondary,
        )
        WebhookStatusChip(
          text =
            if (endpoint.useGlobalHeaders) strings.webhookGlobalHeadersIncludedBadge
            else strings.webhookEndpointOnlyHeadersBadge,
          color = MaterialTheme.colorScheme.tertiary,
        )
        if (endpoint.forwardedCount > 0) {
          WebhookStatusChip(
            text = String.format(strings.webhookDeliveredCountFormat, endpoint.forwardedCount),
            color = StatusSuccess,
          )
        }
        if (endpoint.lastStatusCode > 0) {
          val ok = endpoint.lastStatusCode in 200..299
          WebhookStatusChip(
            text = String.format(strings.webhookLastHttpBadgeFormat, endpoint.lastStatusCode),
            color = if (ok) StatusSuccess else StatusError,
          )
        }
      }

      HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.7f))

      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        FilledTonalButton(
          onClick = onTest,
          enabled = !isTesting,
          modifier = Modifier.heightIn(min = 48.dp).testTag("webhook_endpoint_test_${endpoint.id}"),
        ) {
          if (isTesting) {
            CircularProgressIndicator(modifier = Modifier.size(16.dp), strokeWidth = 2.dp)
            Spacer(modifier = Modifier.width(6.dp))
            Text(strings.webhookTestingLabel)
          } else {
            Icon(
              imageVector = Icons.AutoMirrored.Rounded.Send,
              contentDescription = null,
              modifier = Modifier.size(16.dp),
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(strings.webhookTestPostBtn, fontWeight = FontWeight.Bold)
          }
        }
        Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
          IconButton(
            onClick = onEdit,
            modifier = Modifier.size(48.dp).testTag("webhook_endpoint_edit_${endpoint.id}"),
          ) {
            Icon(
              imageVector = Icons.Rounded.Edit,
              contentDescription = strings.edit,
              tint = MaterialTheme.colorScheme.primary,
            )
          }
          IconButton(
            onClick = onDelete,
            modifier = Modifier.size(48.dp).testTag("webhook_endpoint_delete_${endpoint.id}"),
          ) {
            Icon(
              imageVector = Icons.Rounded.Delete,
              contentDescription = strings.delete,
              tint = MaterialTheme.colorScheme.error,
            )
          }
        }
      }
    }
  }
}

@Composable
private fun WebhookStatusChip(
  text: String,
  color: Color,
) {
  Surface(
    shape = RoundedCornerShape(10.dp),
    color = color.copy(alpha = 0.13f),
    border = BorderStroke(1.dp, color.copy(alpha = 0.3f)),
  ) {
    Text(
      text = text,
      style = MaterialTheme.typography.labelSmall,
      fontWeight = FontWeight.Bold,
      color = color,
      maxLines = 1,
      overflow = TextOverflow.Ellipsis,
      modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp),
    )
  }
}
