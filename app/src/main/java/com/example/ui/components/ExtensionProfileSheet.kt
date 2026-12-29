package com.example.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.automation.WebLinkSender
import com.example.data.ExtensionProfileEntity
import com.example.data.PairingNumberUtils
import com.example.data.SimSlotFilter
import com.example.data.WebUrlUtils
import com.example.ui.strings.AppStrings
import com.example.ui.theme.AppIcons
import com.example.ui.theme.AppSelectionStyles
import java.net.URI

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun ExtensionProfileSheet(
  strings: AppStrings,
  editingProfile: ExtensionProfileEntity?,
  defaultServerUrl: String,
  onDismiss: () -> Unit,
  onSave: (
    existingId: Long,
    profileName: String,
    pairingCode: String,
    webhookUrl: String,
    simSlotFilter: SimSlotFilter,
    senderFilter: String,
    keywordFilter: String,
    onlyOtpMessages: Boolean,
    existingForwardedCount: Int,
    existingLastForwardedAt: Long?,
  ) -> Unit,
) {
  val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
  var webhookUrl by remember(editingProfile) { mutableStateOf(editingProfile?.webhookUrl.orEmpty()) }
  var pairingCode by remember(editingProfile) { mutableStateOf(editingProfile?.pairingCode.orEmpty()) }
  var profileName by remember(editingProfile) { mutableStateOf(editingProfile?.profileName.orEmpty()) }
  var simSlotFilter by remember(editingProfile) {
    mutableStateOf(editingProfile?.simSlotFilter ?: SimSlotFilter.ALL)
  }
  var senderFilter by remember(editingProfile) { mutableStateOf(editingProfile?.senderFilter.orEmpty()) }
  var keywordFilter by remember(editingProfile) { mutableStateOf(editingProfile?.keywordFilter.orEmpty()) }
  var onlyOtpMessages by remember(editingProfile) {
    mutableStateOf(editingProfile?.onlyOtpMessages ?: true)
  }
  var errorText by remember { mutableStateOf<String?>(null) }

  ModalBottomSheet(
    onDismissRequest = onDismiss,
    sheetState = sheetState,
  ) {
    Column(
      modifier =
        Modifier.fillMaxWidth()
          .verticalScroll(rememberScrollState())
          .navigationBarsPadding()
          .imePadding()
          .padding(horizontal = 20.dp, vertical = 8.dp),
      verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
      Text(
        text =
          if (editingProfile == null) strings.extCreateProfileTitle
          else strings.extEditProfileTitle,
        style = MaterialTheme.typography.titleLarge,
        fontWeight = FontWeight.Bold,
      )

      Text(
        text = strings.extQuickSetupTip,
        style = MaterialTheme.typography.bodySmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
      )

      OutlinedTextField(
        value = webhookUrl,
        onValueChange = {
          webhookUrl = it
          errorText = null
        },
        label = { Text(strings.extReceiveLinkLabel) },
        placeholder = {
          Text(defaultServerUrl.ifBlank { strings.extReceiveLinkHint })
        },
        leadingIcon = {
          Icon(
            imageVector = AppIcons.Public,
            contentDescription = null,
            modifier = Modifier.size(20.dp),
          )
        },
        supportingText = {
          Text(
            if (defaultServerUrl.isNotBlank() && webhookUrl.isBlank()) {
              strings.extReceiveLinkSupporting
            } else {
              strings.extReceiveLinkHint
            }
          )
        },
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Uri),
        singleLine = true,
        modifier = Modifier.fillMaxWidth().testTag("ext_profile_webhook_input"),
      )

      OutlinedTextField(
        value = pairingCode,
        onValueChange = {
          pairingCode = PairingNumberUtils.sanitize(it)
          errorText = null
        },
        label = { Text(strings.extPairingCodeLabel) },
        placeholder = { Text(strings.extPairingCodeHint) },
        leadingIcon = {
          Icon(
            imageVector = AppIcons.Key,
            contentDescription = null,
            modifier = Modifier.size(20.dp),
          )
        },
        singleLine = true,
        modifier = Modifier.fillMaxWidth().testTag("ext_pairing_code_input"),
      )

      OutlinedTextField(
        value = profileName,
        onValueChange = {
          profileName = it
          errorText = null
        },
        label = { Text(strings.extProfileNameOptionalLabel) },
        placeholder = { Text(strings.extProfileNameHint) },
        singleLine = true,
        modifier = Modifier.fillMaxWidth().testTag("ext_profile_name_input"),
      )

      Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Text(
          text = strings.simSlotLabel,
          style = MaterialTheme.typography.labelLarge,
          fontWeight = FontWeight.SemiBold,
        )
        FlowRow(
          horizontalArrangement = Arrangement.spacedBy(8.dp),
          verticalArrangement = Arrangement.spacedBy(6.dp),
        ) {
          listOf(
            SimSlotFilter.ALL,
            SimSlotFilter.SIM_1,
            SimSlotFilter.SIM_2,
            SimSlotFilter.WHATSAPP,
          ).forEach { slot ->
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
              modifier = Modifier.testTag("ext_profile_sim_${slot.name.lowercase()}"),
            )
          }
        }
      }

      Surface(
        shape = MaterialTheme.shapes.medium,
        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
        modifier = Modifier.fillMaxWidth(),
      ) {
        Row(
          modifier = Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 10.dp),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
          Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Text(
              text = strings.extOnlyOtpTitle,
              style = MaterialTheme.typography.titleSmall,
              fontWeight = FontWeight.SemiBold,
            )
            Text(
              text = strings.extOnlyOtpDesc,
              style = MaterialTheme.typography.bodySmall,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
          }
          Switch(
            checked = onlyOtpMessages,
            onCheckedChange = { onlyOtpMessages = it },
            modifier = Modifier.testTag("ext_profile_only_otp_switch"),
          )
        }
      }

      OutlinedTextField(
        value = senderFilter,
        onValueChange = { senderFilter = it },
        label = { Text(strings.senderFilterLabel) },
        placeholder = { Text(strings.senderFilterHint) },
        singleLine = true,
        modifier = Modifier.fillMaxWidth().testTag("ext_profile_sender_input"),
      )

      OutlinedTextField(
        value = keywordFilter,
        onValueChange = { keywordFilter = it },
        label = { Text(strings.extKeywordFilterLabel) },
        placeholder = { Text(strings.extKeywordFilterHint) },
        minLines = 1,
        maxLines = 2,
        modifier = Modifier.fillMaxWidth().testTag("ext_profile_keyword_input"),
      )

      if (errorText != null) {
        Text(
          text = errorText.orEmpty(),
          style = MaterialTheme.typography.bodySmall,
          color = MaterialTheme.colorScheme.error,
        )
      }

      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
      ) {
        OutlinedButton(
          onClick = onDismiss,
          modifier = Modifier.weight(1f).heightIn(min = 48.dp).testTag("ext_profile_cancel_btn"),
        ) {
          Text(strings.cancel)
        }
        Button(
          onClick = {
            val cleanCode = PairingNumberUtils.sanitize(pairingCode)
            if (cleanCode.isBlank()) {
              errorText = strings.extValidationMissingCode
              return@Button
            }
            val normalizedCustomUrl =
              if (webhookUrl.isNotBlank()) WebUrlUtils.normalize(webhookUrl) else ""
            val effectiveRawUrl = normalizedCustomUrl.ifBlank { defaultServerUrl.trim() }
            val resolvedForCheck =
              WebLinkSender.resolveTargetUrl(
                rawUrl = effectiveRawUrl,
                pairingCode = cleanCode,
                profileName = profileName.trim().ifBlank { "OTP Extension" },
              )
            if (!WebUrlUtils.isValid(resolvedForCheck)) {
              errorText = strings.extValidationMissingUrl
              return@Button
            }
            val derivedName =
              profileName.trim().ifBlank {
                runCatching { URI(WebUrlUtils.normalize(effectiveRawUrl)).host }
                  .getOrNull()
                  ?.takeIf { it.isNotBlank() }
                  ?.let { "OTP • $it" }
                  ?: "OTP • $cleanCode"
              }
            onSave(
              editingProfile?.id ?: 0L,
              derivedName,
              cleanCode,
              normalizedCustomUrl,
              simSlotFilter,
              senderFilter.trim(),
              keywordFilter.trim(),
              onlyOtpMessages,
              editingProfile?.forwardedCount ?: 0,
              editingProfile?.lastForwardedAt,
            )
          },
          modifier = Modifier.weight(1f).heightIn(min = 48.dp).testTag("ext_profile_save_btn"),
        ) {
          Text(strings.extSaveProfileBtn)
        }
      }

      Spacer(modifier = Modifier.height(12.dp))
    }
  }
}
