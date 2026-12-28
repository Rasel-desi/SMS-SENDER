package com.example.ui.components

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
import androidx.compose.material.icons.automirrored.rounded.Send
import androidx.compose.material.icons.rounded.Check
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
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.automation.SmsForwarder
import com.example.data.ContactGroupEntity
import com.example.data.ForwardChannel
import com.example.data.RecipientEntity
import com.example.ui.SystemReadiness
import com.example.ui.strings.AppStrings
import com.example.ui.theme.AppIcons
import com.example.ui.theme.AppSelectionStyles
import com.example.ui.theme.StatusSuccess
import com.example.ui.theme.StatusWarning

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun GroupSendSheet(
  strings: AppStrings,
  readiness: SystemReadiness,
  group: ContactGroupEntity,
  members: List<RecipientEntity>,
  onDismiss: () -> Unit,
  onSend: (
    group: ContactGroupEntity,
    channelOverride: ForwardChannel?,
    messageText: String,
    autoTapEnabled: Boolean,
  ) -> Unit,
) {
  val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

  var channelOverride by remember(group.id) { mutableStateOf<ForwardChannel?>(null) }
  var messageText by remember(group.id) { mutableStateOf("") }
  var autoTapEnabled by remember { mutableStateOf(true) }
  var errorText by remember { mutableStateOf<String?>(null) }

  ModalBottomSheet(
    onDismissRequest = onDismiss,
    sheetState = sheetState,
  ) {
    Column(
      modifier =
        Modifier.fillMaxWidth()
          .verticalScroll(rememberScrollState())
          .padding(horizontal = 24.dp)
          .navigationBarsPadding()
          .padding(bottom = 24.dp),
      verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
      Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp),
      ) {
        Icon(
          imageVector = AppIcons.Group,
          contentDescription = null,
          tint = MaterialTheme.colorScheme.primary,
        )
        Column(modifier = Modifier.weight(1f)) {
          Text(
            text = strings.sendToGroupTitle,
            style = MaterialTheme.typography.titleLarge,
          )
          Text(
            text = String.format(strings.sendToGroupSubtitleFormat, group.name, members.size),
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )
        }
      }

      if (members.isNotEmpty()) {
        FlowRow(
          horizontalArrangement = Arrangement.spacedBy(6.dp),
          verticalArrangement = Arrangement.spacedBy(6.dp),
        ) {
          members.forEach { member ->
            Surface(
              shape = MaterialTheme.shapes.small,
              color = MaterialTheme.colorScheme.secondaryContainer,
            ) {
              Text(
                text = "${member.displayName} • ${strings.forwardChannelLabel(member.preferredPlatform)}",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSecondaryContainer,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
              )
            }
          }
        }
      } else {
        Surface(
          shape = MaterialTheme.shapes.medium,
          color = MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.55f),
          modifier = Modifier.fillMaxWidth(),
        ) {
          Text(
            text = strings.groupForwardEmptyMembersError,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onErrorContainer,
            modifier = Modifier.padding(14.dp),
          )
        }
      }

      Text(
        text = strings.deliveryMediumLabel,
        style = MaterialTheme.typography.labelLarge,
      )

      FlowRow(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp),
      ) {
        val isPreferredSelected = channelOverride == null
        FilterChip(
          selected = isPreferredSelected,
          onClick = { channelOverride = null },
          leadingIcon =
            if (isPreferredSelected) {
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
              text = strings.groupChannelModePreferred,
              fontWeight = if (isPreferredSelected) FontWeight.Bold else FontWeight.Medium,
            )
          },
          colors = AppSelectionStyles.filterChipColors(),
          border = AppSelectionStyles.filterChipBorder(isPreferredSelected),
          modifier = Modifier.testTag("group_send_channel_preferred"),
        )
        ForwardChannel.entries.forEach { ch ->
          val ready = readiness.isChannelReady(ch)
          val isSelected = channelOverride == ch
          FilterChip(
            selected = isSelected,
            onClick = { channelOverride = ch },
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
              val label = strings.forwardChannelLabel(ch)
              Text(
                text = if (ready) label else "$label •",
                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
              )
            },
            colors = AppSelectionStyles.filterChipColors(),
            border = AppSelectionStyles.filterChipBorder(isSelected),
            modifier = Modifier.testTag("group_send_channel_${ch.name.lowercase()}"),
          )
        }
      }

      if (members.isNotEmpty()) {
        val readyMembersCount =
          remember(members, channelOverride) {
            SmsForwarder.countReadyMembers(members, channelOverride)
          }
        val readinessColor =
          if (readyMembersCount == members.size) StatusSuccess else StatusWarning
        Surface(
          shape = MaterialTheme.shapes.small,
          color = readinessColor.copy(alpha = 0.14f),
          modifier = Modifier.fillMaxWidth().testTag("group_send_readiness_badge"),
        ) {
          Text(
            text = String.format(strings.groupChannelReadyFormat, readyMembersCount, members.size),
            style = MaterialTheme.typography.labelMedium,
            color = readinessColor,
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
          )
        }
      }

      OutlinedTextField(
        value = messageText,
        onValueChange = {
          messageText = it
          errorText = null
        },
        label = { Text(strings.messageContentLabel) },
        placeholder = { Text(strings.messagePlaceholder) },
        minLines = 3,
        maxLines = 6,
        modifier = Modifier.fillMaxWidth().testTag("group_send_message_input"),
      )

      Surface(
        shape = MaterialTheme.shapes.medium,
        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f),
        modifier = Modifier.fillMaxWidth(),
      ) {
        Row(
          modifier = Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 10.dp),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.SpaceBetween,
        ) {
          Column(modifier = Modifier.weight(1f).padding(end = 12.dp)) {
            Text(strings.autoTapTitle, style = MaterialTheme.typography.titleSmall)
            Text(
              strings.autoTapDesc,
              style = MaterialTheme.typography.bodySmall,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
          }
          Switch(
            checked = autoTapEnabled,
            onCheckedChange = { autoTapEnabled = it },
            modifier = Modifier.testTag("group_send_autotap_switch"),
          )
        }
      }

      if (errorText != null) {
        Text(
          text = errorText!!,
          color = MaterialTheme.colorScheme.error,
          style = MaterialTheme.typography.bodySmall,
        )
      }

      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
      ) {
        OutlinedButton(
          onClick = onDismiss,
          modifier = Modifier.weight(1f).heightIn(min = 48.dp).testTag("cancel_group_send_btn"),
        ) {
          Text(strings.cancel)
        }
        Button(
          onClick = {
            when {
              members.isEmpty() -> errorText = strings.groupForwardEmptyMembersError
              messageText.trim().isBlank() -> errorText = strings.validationMissingMessage
              else -> onSend(group, channelOverride, messageText.trim(), autoTapEnabled)
            }
          },
          modifier = Modifier.weight(1.5f).heightIn(min = 48.dp).testTag("confirm_group_send_btn"),
        ) {
          Icon(
            imageVector = Icons.AutoMirrored.Rounded.Send,
            contentDescription = null,
            modifier = Modifier.size(18.dp),
          )
          Spacer(modifier = Modifier.width(8.dp))
          Text(strings.sendToGroupBtn)
        }
      }
    }
  }
}
