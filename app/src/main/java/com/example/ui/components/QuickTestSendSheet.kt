package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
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
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Clear
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.ForwardChannel
import com.example.data.PhoneUtils
import com.example.data.RecipientEntity
import com.example.data.WebUrlUtils
import com.example.ui.SystemReadiness
import com.example.ui.strings.AppStrings
import com.example.ui.theme.AppIcons
import com.example.ui.theme.AppSelectionStyles

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun QuickTestSendSheet(
  strings: AppStrings,
  readiness: SystemReadiness,
  recipients: List<RecipientEntity>,
  onDismiss: () -> Unit,
  onAddAccount: () -> Unit,
  onSendTest: (
    recipient: RecipientEntity,
    channel: ForwardChannel,
    messageText: String,
    autoTapEnabled: Boolean,
  ) -> Unit,
) {
  val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

  var selectedRecipientId by remember(recipients) {
    mutableStateOf(recipients.firstOrNull()?.id)
  }
  val selectedRecipient =
    remember(recipients, selectedRecipientId) {
      recipients.firstOrNull { it.id == selectedRecipientId } ?: recipients.firstOrNull()
    }
  var selectedChannel by remember(selectedRecipient?.id) {
    mutableStateOf(selectedRecipient?.preferredPlatform ?: ForwardChannel.WHATSAPP)
  }
  var messageText by remember { mutableStateOf(strings.quickTestDefaultMessage) }
  var autoTapEnabled by remember { mutableStateOf(true) }
  var contactSearchQuery by remember { mutableStateOf("") }
  var errorText by remember { mutableStateOf<String?>(null) }

  val filteredRecipients =
    remember(recipients, contactSearchQuery) {
      val q = contactSearchQuery.trim()
      if (q.isEmpty()) recipients
      else {
        recipients.filter { r ->
          r.displayName.contains(q, ignoreCase = true) ||
            r.phoneDigits.contains(q, ignoreCase = true) ||
            r.email.contains(q, ignoreCase = true) ||
            r.telegramHandle.contains(q, ignoreCase = true) ||
            r.messengerTarget.contains(q, ignoreCase = true) ||
            r.webhookUrl.contains(q, ignoreCase = true)
        }
      }
    }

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
      Text(
        text = strings.quickTestSendTitle,
        style = MaterialTheme.typography.titleLarge,
      )
      Text(
        text = strings.quickTestSendSubtitle,
        style = MaterialTheme.typography.bodySmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
      )

      if (recipients.isEmpty()) {
        Surface(
          shape = MaterialTheme.shapes.medium,
          color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f),
          modifier = Modifier.fillMaxWidth(),
        ) {
          Column(
            modifier = Modifier.fillMaxWidth().padding(20.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(10.dp),
          ) {
            Icon(
              imageVector = AppIcons.PersonAdd,
              contentDescription = null,
              tint = MaterialTheme.colorScheme.primary,
              modifier = Modifier.size(32.dp),
            )
            Text(
              text = strings.noContactsForTestTitle,
              style = MaterialTheme.typography.titleMedium,
            )
            Text(
              text = strings.noContactsForTestBody,
              style = MaterialTheme.typography.bodyMedium,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Button(
              onClick = {
                onDismiss()
                onAddAccount()
              },
              modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp).testTag("quick_test_add_contact_btn"),
            ) {
              Icon(AppIcons.PersonAdd, contentDescription = null, modifier = Modifier.size(18.dp))
              Spacer(modifier = Modifier.width(8.dp))
              Text(strings.addAccount)
            }
          }
        }
      } else {
        Text(
          text = strings.selectAccountLabel,
          style = MaterialTheme.typography.labelLarge,
        )

        if (recipients.size > 3) {
          OutlinedTextField(
            value = contactSearchQuery,
            onValueChange = { contactSearchQuery = it },
            placeholder = { Text(strings.searchContactsHint) },
            leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null) },
            trailingIcon =
              if (contactSearchQuery.isNotEmpty()) {
                {
                  IconButton(onClick = { contactSearchQuery = "" }) {
                    Icon(Icons.Rounded.Clear, contentDescription = strings.cancel)
                  }
                }
              } else null,
            singleLine = true,
            modifier = Modifier.fillMaxWidth().testTag("quick_test_search_input"),
          )
        }

        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
          filteredRecipients.forEach { recipient ->
            val isSelected = selectedRecipient?.id == recipient.id
            val rawDest = recipient.destinationForPlatform(recipient.preferredPlatform)
            val secondaryDest =
              when {
                rawDest.isNotBlank() && recipient.preferredPlatform == ForwardChannel.WEBHOOK -> rawDest
                recipient.phoneDigits.isNotBlank() -> PhoneUtils.formatDisplay(recipient.phoneDigits)
                rawDest.isNotBlank() -> rawDest
                recipient.email.isNotBlank() -> recipient.email
                recipient.webhookUrl.isNotBlank() -> recipient.webhookUrl
                else -> ""
              }

            Surface(
              shape = MaterialTheme.shapes.medium,
              color =
                if (isSelected) MaterialTheme.colorScheme.primary
                else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f),
              border =
                BorderStroke(
                  width = if (isSelected) 1.5.dp else 1.dp,
                  color =
                    if (isSelected) MaterialTheme.colorScheme.primary
                    else MaterialTheme.colorScheme.outlineVariant,
                ),
              modifier =
                Modifier.fillMaxWidth()
                  .clip(MaterialTheme.shapes.medium)
                  .clickable {
                    selectedRecipientId = recipient.id
                    selectedChannel = recipient.preferredPlatform
                    errorText = null
                  }
                  .testTag("quick_test_contact_item_${recipient.id}"),
            ) {
              Row(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp),
              ) {
                Icon(
                  imageVector = if (isSelected) Icons.Rounded.CheckCircle else Icons.Rounded.Person,
                  contentDescription = null,
                  tint =
                    if (isSelected) MaterialTheme.colorScheme.onPrimary
                    else MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Column(modifier = Modifier.weight(1f)) {
                  Text(
                    text = recipient.displayName,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                    color =
                      if (isSelected) MaterialTheme.colorScheme.onPrimary
                      else MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                  )
                  if (secondaryDest.isNotBlank()) {
                    Text(
                      text = secondaryDest,
                      style = MaterialTheme.typography.bodySmall,
                      color =
                        if (isSelected) MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.9f)
                        else MaterialTheme.colorScheme.onSurfaceVariant,
                      maxLines = 1,
                      overflow = TextOverflow.Ellipsis,
                    )
                  }
                }
                Surface(
                  shape = MaterialTheme.shapes.small,
                  color =
                    if (isSelected) MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.2f)
                    else MaterialTheme.colorScheme.surface,
                ) {
                  Text(
                    text = strings.forwardChannelLabel(recipient.preferredPlatform),
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.SemiBold,
                    color =
                      if (isSelected) MaterialTheme.colorScheme.onPrimary
                      else MaterialTheme.colorScheme.primary,
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                  )
                }
              }
            }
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
          ForwardChannel.entries.forEach { ch ->
            val available = readiness.isChannelReady(ch)
            val isSelected = selectedChannel == ch
            FilterChip(
              selected = isSelected,
              onClick = {
                selectedChannel = ch
                errorText = null
              },
              label = {
                val badge =
                  if (available) strings.forwardChannelLabel(ch)
                  else "${strings.forwardChannelLabel(ch)} (!)"
                Text(
                  text = badge,
                  fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                  maxLines = 1,
                  overflow = TextOverflow.Ellipsis,
                )
              },
              colors = AppSelectionStyles.filterChipColors(),
              border = AppSelectionStyles.filterChipBorder(isSelected),
              modifier = Modifier.testTag("quick_test_channel_${ch.name}"),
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
          maxLines = 5,
          modifier = Modifier.fillMaxWidth().testTag("quick_test_message_input"),
        )

        if (
          selectedChannel == ForwardChannel.WHATSAPP ||
            selectedChannel == ForwardChannel.WHATSAPP_BUSINESS ||
            selectedChannel == ForwardChannel.TELEGRAM
        ) {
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
                modifier = Modifier.testTag("quick_test_autotap_switch"),
              )
            }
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
            modifier = Modifier.weight(1f).heightIn(min = 48.dp).testTag("cancel_quick_test_btn"),
          ) {
            Text(strings.cancel)
          }
          Button(
            onClick = {
              val recipient = selectedRecipient
              val cleanMsg = messageText.trim()
              when {
                recipient == null -> errorText = strings.noContactsForTestTitle
                cleanMsg.isBlank() -> errorText = strings.validationMissingMessage
                selectedChannel == ForwardChannel.EMAIL && recipient.email.isBlank() ->
                  errorText = strings.validationMissingEmail
                selectedChannel == ForwardChannel.WEBHOOK &&
                  !WebUrlUtils.isValid(recipient.webhookUrl) ->
                  errorText = strings.validationMissingWebhook
                selectedChannel == ForwardChannel.TELEGRAM &&
                  recipient.phoneDigits.isBlank() &&
                  recipient.telegramHandle.isBlank() ->
                  errorText = strings.validationMissingNameOrPhone
                selectedChannel != ForwardChannel.EMAIL &&
                  selectedChannel != ForwardChannel.WEBHOOK &&
                  selectedChannel != ForwardChannel.TELEGRAM &&
                  selectedChannel != ForwardChannel.MESSENGER &&
                  recipient.phoneDigits.isBlank() ->
                  errorText = strings.validationMissingNameOrPhone
                else -> onSendTest(recipient, selectedChannel, cleanMsg, autoTapEnabled)
              }
            },
            modifier = Modifier.weight(1.5f).heightIn(min = 48.dp).testTag("confirm_quick_test_btn"),
          ) {
            Icon(
              imageVector = Icons.AutoMirrored.Rounded.Send,
              contentDescription = null,
              modifier = Modifier.size(18.dp),
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(strings.sendTestMessageBtn)
          }
        }
      }
    }
  }
}
