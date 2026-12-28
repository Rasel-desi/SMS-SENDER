package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Delete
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
import androidx.compose.material3.Switch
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.automation.WebLinkSender
import com.example.data.PairingNumberUtils
import com.example.data.SimSlotFilter
import com.example.data.WebUrlUtils
import com.example.data.WebhookEndpointEntity
import com.example.data.WebhookHeaderCodec
import com.example.data.WebhookHeaderEntry
import com.example.ui.strings.AppStrings
import com.example.ui.theme.AppIcons
import com.example.ui.theme.AppSelectionStyles
import com.example.ui.theme.StatusError
import com.example.ui.theme.StatusWarning

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun WebhookHeadersEditor(
  strings: AppStrings,
  headers: List<WebhookHeaderEntry>,
  onHeadersChange: (List<WebhookHeaderEntry>) -> Unit,
  tagPrefix: String,
  modifier: Modifier = Modifier,
) {
  var draftName by remember { mutableStateOf("") }
  var draftValue by remember { mutableStateOf("") }
  var showNameError by remember { mutableStateOf(false) }
  var revealedNames by remember { mutableStateOf(setOf<String>()) }

  val quickPresets =
    listOf(
      "X-API-Key" to "",
      "X-Webhook-Secret" to "",
      "Authorization" to "Bearer ",
      "X-Source" to "android-sms",
    )

  Column(modifier = modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(10.dp)) {
    if (headers.isEmpty()) {
      Surface(
        shape = RoundedCornerShape(12.dp),
        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = Modifier.fillMaxWidth(),
      ) {
        Text(
          text = strings.webhookEmptyHeadersHint,
          style = MaterialTheme.typography.bodySmall,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
          modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
        )
      }
    } else {
      Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        headers.forEachIndexed { index, entry ->
          val isSensitive = WebhookHeaderCodec.isSensitiveHeader(entry.name)
          val isRevealed = entry.name.lowercase() in revealedNames
          val displayValue =
            if (isSensitive && !isRevealed) WebhookHeaderCodec.maskValue(entry.value)
            else entry.value

          Surface(
            shape = RoundedCornerShape(12.dp),
            color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
            modifier = Modifier.fillMaxWidth().testTag("${tagPrefix}_header_row_$index"),
          ) {
            Row(
              modifier = Modifier.fillMaxWidth().padding(start = 12.dp, end = 4.dp, top = 6.dp, bottom = 6.dp),
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
              Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Row(
                  verticalAlignment = Alignment.CenterVertically,
                  horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                  Text(
                    text = entry.name,
                    style = MaterialTheme.typography.labelMedium.copy(fontFamily = FontFamily.Monospace),
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                  )
                  if (isSensitive) {
                    Icon(
                      imageVector = Icons.Rounded.Lock,
                      contentDescription = null,
                      tint = MaterialTheme.colorScheme.onSurfaceVariant,
                      modifier = Modifier.size(13.dp),
                    )
                  }
                }
                Text(
                  text = displayValue.ifBlank { "(empty)" },
                  style = MaterialTheme.typography.bodySmall.copy(fontFamily = FontFamily.Monospace),
                  color = MaterialTheme.colorScheme.onSurface,
                  maxLines = 2,
                  overflow = TextOverflow.Ellipsis,
                )
              }
              if (isSensitive) {
                TextButton(
                  onClick = {
                    val key = entry.name.lowercase()
                    revealedNames = if (isRevealed) revealedNames - key else revealedNames + key
                  },
                  modifier = Modifier.heightIn(min = 48.dp).testTag("${tagPrefix}_reveal_header_$index"),
                ) {
                  Text(if (isRevealed) "Hide" else "Show")
                }
              }
              IconButton(
                onClick = {
                  onHeadersChange(headers.filterIndexed { i, _ -> i != index })
                },
                modifier = Modifier.size(48.dp).testTag("${tagPrefix}_remove_header_$index"),
              ) {
                Icon(
                  imageVector = Icons.Rounded.Delete,
                  contentDescription = strings.delete,
                  tint = MaterialTheme.colorScheme.error,
                  modifier = Modifier.size(20.dp),
                )
              }
            }
          }
        }
      }
    }

    FlowRow(
      modifier = Modifier.fillMaxWidth(),
      horizontalArrangement = Arrangement.spacedBy(6.dp),
      verticalArrangement = Arrangement.spacedBy(4.dp),
    ) {
      quickPresets.forEach { (presetName, presetVal) ->
        SuggestionChip(
          onClick = {
            draftName = presetName
            if (presetVal.isNotEmpty() && draftValue.isBlank()) {
              draftValue = presetVal
            }
            showNameError = false
          },
          label = { Text(presetName, style = MaterialTheme.typography.labelSmall) },
          modifier = Modifier.testTag("${tagPrefix}_preset_$presetName"),
        )
      }
    }

    Row(
      modifier = Modifier.fillMaxWidth(),
      horizontalArrangement = Arrangement.spacedBy(8.dp),
      verticalAlignment = Alignment.Top,
    ) {
      OutlinedTextField(
        value = draftName,
        onValueChange = {
          draftName = it
          showNameError = false
        },
        label = { Text(strings.webhookHeaderNameLabel) },
        placeholder = { Text("X-API-Key") },
        isError = showNameError,
        singleLine = true,
        textStyle = MaterialTheme.typography.bodySmall.copy(fontFamily = FontFamily.Monospace),
        modifier = Modifier.weight(0.95f).testTag("${tagPrefix}_header_name_input"),
      )
      OutlinedTextField(
        value = draftValue,
        onValueChange = { draftValue = it },
        label = { Text(strings.webhookHeaderValueLabel) },
        placeholder = { Text("secret_value") },
        singleLine = true,
        textStyle = MaterialTheme.typography.bodySmall.copy(fontFamily = FontFamily.Monospace),
        modifier = Modifier.weight(1.05f).testTag("${tagPrefix}_header_value_input"),
      )
    }

    if (showNameError) {
      Text(
        text = strings.webhookInvalidHeaderNameError,
        style = MaterialTheme.typography.labelSmall,
        color = StatusError,
      )
    }

    OutlinedButton(
      onClick = {
        val cleanName = draftName.trim()
        val cleanVal = WebhookHeaderCodec.sanitizeValue(draftValue)
        if (!WebhookHeaderCodec.isValidHeaderName(cleanName)) {
          showNameError = true
          return@OutlinedButton
        }
        val updated =
          headers.filterNot { it.name.equals(cleanName, ignoreCase = true) } +
            WebhookHeaderEntry(name = cleanName, value = cleanVal)
        onHeadersChange(updated)
        draftName = ""
        draftValue = ""
        showNameError = false
      },
      modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp).testTag("${tagPrefix}_add_header_btn"),
    ) {
      Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(18.dp))
      Spacer(modifier = Modifier.width(6.dp))
      Text(strings.webhookAddHeaderBtn, fontWeight = FontWeight.SemiBold)
    }
  }
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun WebhookEndpointEditorSheet(
  strings: AppStrings,
  editingEndpoint: WebhookEndpointEntity?,
  globalPairingNumber: String = "",
  onDismiss: () -> Unit,
  onSave: (
    existingId: Long,
    name: String,
    url: String,
    simSlotFilter: SimSlotFilter,
    senderFilter: String,
    keywordFilter: String,
    customHeadersRaw: String,
    customJsonTemplate: String,
    useGlobalHeaders: Boolean,
    pairingEnabled: Boolean,
    pairingNumber: String,
    onlyOtpMessages: Boolean,
    isEnabled: Boolean,
    existingForwardedCount: Int,
    existingLastStatusCode: Int,
    existingLastStatusDetail: String,
    existingLastForwardedAt: Long?,
  ) -> Unit,
  onTestDraft: (WebhookEndpointEntity) -> Unit,
) {
  val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

  var name by remember(editingEndpoint) { mutableStateOf(editingEndpoint?.name.orEmpty()) }
  var url by remember(editingEndpoint) { mutableStateOf(editingEndpoint?.url.orEmpty()) }
  var pairingEnabled by remember(editingEndpoint) {
    mutableStateOf(editingEndpoint?.pairingEnabled ?: false)
  }
  var pairingNumber by remember(editingEndpoint) {
    mutableStateOf(editingEndpoint?.pairingNumber.orEmpty())
  }
  var onlyOtpMessages by remember(editingEndpoint) {
    mutableStateOf(editingEndpoint?.onlyOtpMessages ?: false)
  }
  var simSlotFilter by remember(editingEndpoint) {
    mutableStateOf(editingEndpoint?.simSlotFilter ?: SimSlotFilter.ALL)
  }
  var senderFilter by remember(editingEndpoint) {
    mutableStateOf(editingEndpoint?.senderFilter.orEmpty())
  }
  var keywordFilter by remember(editingEndpoint) {
    mutableStateOf(editingEndpoint?.keywordFilter.orEmpty())
  }
  var useGlobalHeaders by remember(editingEndpoint) {
    mutableStateOf(editingEndpoint?.useGlobalHeaders ?: true)
  }
  var headersList by remember(editingEndpoint) {
    mutableStateOf(WebhookHeaderCodec.parseLines(editingEndpoint?.customHeadersRaw.orEmpty()))
  }
  var customJsonTemplate by remember(editingEndpoint) {
    mutableStateOf(editingEndpoint?.customJsonTemplate.orEmpty())
  }
  var showAdvancedJson by remember(editingEndpoint) {
    mutableStateOf(!editingEndpoint?.customJsonTemplate.isNullOrBlank())
  }
  var showUrlError by remember { mutableStateOf(false) }
  var showPairingError by remember { mutableStateOf(false) }

  val cleanPairingNumber = remember(pairingNumber) { PairingNumberUtils.sanitize(pairingNumber) }
  val isPairingValid =
    remember(pairingEnabled, cleanPairingNumber, globalPairingNumber) {
      !pairingEnabled ||
        PairingNumberUtils.isValid(cleanPairingNumber) ||
        (cleanPairingNumber.isBlank() && globalPairingNumber.isNotBlank())
    }
  val normalizedUrl = remember(url) { WebUrlUtils.normalize(url) }
  val resolvedUrlForValidation =
    remember(url, pairingEnabled, cleanPairingNumber, globalPairingNumber) {
      val sampleCode =
        if (pairingEnabled) cleanPairingNumber.ifBlank { globalPairingNumber.ifBlank { "123456" } }
        else globalPairingNumber
      WebLinkSender.resolveTargetUrl(rawUrl = url, pairingCode = sampleCode, profileName = name)
    }
  val isUrlValid = remember(resolvedUrlForValidation) { WebUrlUtils.isValid(resolvedUrlForValidation) }
  val isPlainHttp = remember(resolvedUrlForValidation) {
    resolvedUrlForValidation.startsWith("http://", ignoreCase = true)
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
        Text(
          text =
            if (editingEndpoint == null) strings.webhookNewEndpointTitle
            else strings.webhookEditEndpointTitle,
          style = MaterialTheme.typography.titleLarge,
          fontWeight = FontWeight.Bold,
        )
      }

      OutlinedTextField(
        value = name,
        onValueChange = { name = it },
        label = { Text(strings.webhookEndpointNameLabel) },
        placeholder = { Text(strings.webhookEndpointNameHint) },
        singleLine = true,
        modifier = Modifier.fillMaxWidth().testTag("endpoint_editor_name_input"),
      )

      Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        OutlinedTextField(
          value = url,
          onValueChange = {
            url = it
            showUrlError = false
          },
          label = { Text(strings.webhookEndpointUrlLabel) },
          placeholder = { Text(strings.webhookEndpointUrlHint) },
          isError = showUrlError || (url.isNotBlank() && !isUrlValid),
          supportingText = {
            if (showUrlError || (url.isNotBlank() && !isUrlValid)) {
              Text(strings.webhookInvalidUrlError, color = StatusError)
            }
          },
          singleLine = true,
          textStyle = MaterialTheme.typography.bodySmall.copy(fontFamily = FontFamily.Monospace),
          modifier = Modifier.fillMaxWidth().testTag("endpoint_editor_url_input"),
        )

        AnimatedVisibility(visible = isUrlValid && isPlainHttp) {
          Surface(
            shape = RoundedCornerShape(12.dp),
            color = StatusWarning.copy(alpha = 0.14f),
            border = BorderStroke(1.dp, StatusWarning.copy(alpha = 0.4f)),
            modifier = Modifier.fillMaxWidth(),
          ) {
            Row(
              modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
              Icon(
                imageVector = Icons.Rounded.Warning,
                contentDescription = null,
                tint = StatusWarning,
                modifier = Modifier.size(18.dp),
              )
              Text(
                text = strings.webhookHttpsWarningText,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurface,
              )
            }
          }
        }
      }

      HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

      // OTP Pairing System & Pairing Number Field
      Surface(
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f),
        border =
          BorderStroke(
            1.dp,
            if (pairingEnabled) MaterialTheme.colorScheme.primary.copy(alpha = 0.45f)
            else MaterialTheme.colorScheme.outlineVariant,
          ),
        modifier = Modifier.fillMaxWidth().testTag("endpoint_editor_pairing_section"),
      ) {
        Column(
          modifier = Modifier.fillMaxWidth().padding(14.dp),
          verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
          ) {
            Column(modifier = Modifier.weight(1f).padding(end = 12.dp)) {
              Text(
                text = strings.webhookEndpointPairingTitle,
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold,
              )
              Text(
                text = strings.webhookEndpointPairingDesc,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
              )
            }
            Switch(
              checked = pairingEnabled,
              onCheckedChange = { enabled ->
                pairingEnabled = enabled
                showPairingError = false
                if (enabled && pairingNumber.isBlank() && globalPairingNumber.isBlank()) {
                  pairingNumber = PairingNumberUtils.generateSixDigitCode()
                }
              },
              modifier = Modifier.testTag("endpoint_editor_pairing_switch"),
            )
          }

          AnimatedVisibility(visible = pairingEnabled) {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
              OutlinedTextField(
                value = pairingNumber,
                onValueChange = {
                  pairingNumber = it
                  showPairingError = false
                },
                label = { Text(strings.webhookPairingNumberLabel) },
                placeholder = {
                  Text(
                    if (globalPairingNumber.isNotBlank()) {
                      String.format(
                        strings.webhookEndpointPairingFallbackHintFormat,
                        globalPairingNumber,
                      )
                    } else {
                      strings.webhookPairingNumberHint
                    }
                  )
                },
                leadingIcon = { Icon(Icons.Rounded.Lock, contentDescription = null) },
                trailingIcon = {
                  IconButton(
                    onClick = {
                      pairingNumber = PairingNumberUtils.generateSixDigitCode()
                      showPairingError = false
                    },
                    modifier = Modifier.testTag("endpoint_editor_generate_pairing_btn"),
                  ) {
                    Icon(
                      imageVector = Icons.Rounded.Refresh,
                      contentDescription = strings.webhookPairingGenerateBtn,
                      modifier = Modifier.size(18.dp),
                    )
                  }
                },
                isError = showPairingError || (pairingNumber.isNotBlank() && !PairingNumberUtils.isValid(cleanPairingNumber)),
                supportingText = {
                  if (showPairingError || (pairingNumber.isNotBlank() && !PairingNumberUtils.isValid(cleanPairingNumber))) {
                    Text(strings.webhookPairingInvalidError, color = StatusError)
                  } else {
                    Text(strings.webhookPairingHelperNote)
                  }
                },
                singleLine = true,
                textStyle = MaterialTheme.typography.bodyMedium.copy(
                  fontFamily = FontFamily.Monospace,
                  fontWeight = FontWeight.Bold,
                ),
                modifier = Modifier.fillMaxWidth().testTag("endpoint_editor_pairing_number_input"),
              )
            }
          }

          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
          ) {
            Column(modifier = Modifier.weight(1f).padding(end = 12.dp)) {
              Text(
                text = strings.webhookOnlyOtpTitle,
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.SemiBold,
              )
              Text(
                text = strings.webhookOnlyOtpDesc,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
              )
            }
            Switch(
              checked = onlyOtpMessages,
              onCheckedChange = { onlyOtpMessages = it },
              modifier = Modifier.testTag("endpoint_editor_only_otp_switch"),
            )
          }
        }
      }

      HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

      Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(
          text = strings.webhookFiltersOptionalTitle,
          style = MaterialTheme.typography.titleSmall,
          fontWeight = FontWeight.Bold,
        )
        FlowRow(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.spacedBy(8.dp),
          verticalArrangement = Arrangement.spacedBy(4.dp),
        ) {
          SimSlotFilter.entries.forEach { slot ->
            val isSelected = simSlotFilter == slot
            FilterChip(
              selected = isSelected,
              onClick = { simSlotFilter = slot },
              label = {
                Text(
                  text = strings.simSlotFilterLabel(slot),
                  fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                )
              },
              colors = AppSelectionStyles.filterChipColors(),
              border = AppSelectionStyles.filterChipBorder(isSelected),
              modifier = Modifier.testTag("endpoint_editor_sim_${slot.name.lowercase()}"),
            )
          }
        }
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          OutlinedTextField(
            value = senderFilter,
            onValueChange = { senderFilter = it },
            label = { Text(strings.senderFilterLabel) },
            placeholder = { Text(strings.senderFilterHint) },
            singleLine = true,
            modifier = Modifier.weight(1f).testTag("endpoint_editor_sender_filter"),
          )
          OutlinedTextField(
            value = keywordFilter,
            onValueChange = { keywordFilter = it },
            label = { Text(strings.keywordFilterLabel) },
            placeholder = { Text(strings.keywordFilterHint) },
            singleLine = true,
            modifier = Modifier.weight(1f).testTag("endpoint_editor_keyword_filter"),
          )
        }
      }

      HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Column(modifier = Modifier.weight(1f).padding(end = 12.dp)) {
          Text(
            text = strings.webhookUseGlobalHeadersTitle,
            style = MaterialTheme.typography.titleSmall,
            fontWeight = FontWeight.Bold,
          )
          Text(
            text = strings.webhookUseGlobalHeadersDesc,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )
        }
        Switch(
          checked = useGlobalHeaders,
          onCheckedChange = { useGlobalHeaders = it },
          modifier = Modifier.testTag("endpoint_editor_use_global_headers_switch"),
        )
      }

      Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(
          text = strings.webhookEndpointHeadersTitle,
          style = MaterialTheme.typography.titleSmall,
          fontWeight = FontWeight.Bold,
        )
        WebhookHeadersEditor(
          strings = strings,
          headers = headersList,
          onHeadersChange = { headersList = it },
          tagPrefix = "endpoint_editor",
        )
      }

      HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Text(
          text = strings.webhookOverrideJsonTitle,
          style = MaterialTheme.typography.titleSmall,
          fontWeight = FontWeight.Bold,
          modifier = Modifier.weight(1f),
        )
        TextButton(
          onClick = { showAdvancedJson = !showAdvancedJson },
          modifier = Modifier.heightIn(min = 48.dp).testTag("endpoint_editor_toggle_json_btn"),
        ) {
          Text(if (showAdvancedJson) "Hide" else "Edit")
        }
      }

      AnimatedVisibility(visible = showAdvancedJson) {
        OutlinedTextField(
          value = customJsonTemplate,
          onValueChange = { customJsonTemplate = it },
          placeholder = { Text(strings.webhookOverrideJsonHint) },
          minLines = 3,
          maxLines = 6,
          isError = !isTemplateValid,
          supportingText = {
            if (!isTemplateValid) {
              Text(strings.webhookJsonInvalidError, color = StatusError)
            }
          },
          textStyle = MaterialTheme.typography.bodySmall.copy(fontFamily = FontFamily.Monospace),
          modifier = Modifier.fillMaxWidth().testTag("endpoint_editor_json_input"),
        )
      }

      Row(
        modifier = Modifier.fillMaxWidth().padding(top = 4.dp, bottom = 14.dp),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
      ) {
        OutlinedButton(
          onClick = {
            if (!isUrlValid) {
              showUrlError = true
              return@OutlinedButton
            }
            if (!isPairingValid) {
              showPairingError = true
              return@OutlinedButton
            }
            val serializedHeaders = WebhookHeaderCodec.serializeLines(headersList)
            onTestDraft(
              WebhookEndpointEntity(
                id = editingEndpoint?.id ?: 0L,
                name = name.trim().ifBlank { normalizedUrl.removePrefix("https://").removePrefix("http://").take(32) },
                url = normalizedUrl,
                isEnabled = editingEndpoint?.isEnabled ?: true,
                simSlotFilter = simSlotFilter,
                senderFilter = senderFilter.trim(),
                keywordFilter = keywordFilter.trim(),
                customHeadersRaw = serializedHeaders,
                customJsonTemplate = customJsonTemplate.trim(),
                useGlobalHeaders = useGlobalHeaders,
                pairingEnabled = pairingEnabled,
                pairingNumber = cleanPairingNumber,
                onlyOtpMessages = onlyOtpMessages,
              )
            )
          },
          enabled = isUrlValid && isTemplateValid,
          modifier = Modifier.heightIn(min = 48.dp).testTag("endpoint_editor_test_btn"),
        ) {
          Text(strings.webhookTestPostBtn, maxLines = 1, overflow = TextOverflow.Ellipsis)
        }
        Button(
          onClick = {
            if (!isUrlValid) {
              showUrlError = true
              return@Button
            }
            if (!isPairingValid) {
              showPairingError = true
              return@Button
            }
            val serializedHeaders = WebhookHeaderCodec.serializeLines(headersList)
            onSave(
              editingEndpoint?.id ?: 0L,
              name,
              normalizedUrl,
              simSlotFilter,
              senderFilter,
              keywordFilter,
              serializedHeaders,
              customJsonTemplate,
              useGlobalHeaders,
              pairingEnabled,
              cleanPairingNumber,
              onlyOtpMessages,
              editingEndpoint?.isEnabled ?: true,
              editingEndpoint?.forwardedCount ?: 0,
              editingEndpoint?.lastStatusCode ?: 0,
              editingEndpoint?.lastStatusDetail.orEmpty(),
              editingEndpoint?.lastForwardedAt,
            )
          },
          enabled = isTemplateValid,
          modifier = Modifier.weight(1f).heightIn(min = 48.dp).testTag("endpoint_editor_save_btn"),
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
