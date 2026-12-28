package com.example.ui.screens

import android.widget.Toast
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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Send
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Clear
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Warning
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.automation.SimSlotResolver
import com.example.data.IncomingSmsEntity
import com.example.data.PhoneUtils
import com.example.data.SimSlotFilter
import com.example.data.SmsForwardRuleEntity
import com.example.data.SmsSendStatus
import com.example.ui.MainUiState
import com.example.ui.theme.AppIcons
import com.example.ui.theme.AppSelectionStyles
import com.example.ui.theme.StatusError
import com.example.ui.theme.StatusSuccess
import com.example.ui.theme.StatusWarning
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

fun filterIncomingSms(
  items: List<IncomingSmsEntity>,
  query: String,
  simFilter: SimSlotFilter,
): List<IncomingSmsEntity> {
  val q = query.trim()
  return items.filter { sms ->
    val matchesSim =
      when (simFilter) {
        SimSlotFilter.ALL -> true
        SimSlotFilter.SIM_1 -> sms.simSlotIndex == 1
        SimSlotFilter.SIM_2 -> sms.simSlotIndex == 2
        SimSlotFilter.WHATSAPP -> SimSlotResolver.isWhatsAppSource(sms.simSlotIndex)
      }
    val matchesQuery =
      q.isEmpty() ||
        sms.sender.contains(q, ignoreCase = true) ||
        sms.body.contains(q, ignoreCase = true) ||
        sms.targetName.contains(q, ignoreCase = true)
    matchesSim && matchesQuery
  }
}

fun parseFilterTokens(raw: String): List<String> =
  raw
    .split(',', '\n')
    .map { it.trim() }
    .filter { it.isNotEmpty() }
    .distinctBy { it.lowercase() }

fun formatFilterTokens(tokens: List<String>): String =
  tokens
    .map { it.trim() }
    .filter { it.isNotEmpty() }
    .distinctBy { it.lowercase() }
    .joinToString(", ")

@Composable
fun SmsForwardScreen(
  uiState: MainUiState,
  selectedSubTab: Int = 0,
  onSelectSubTab: (Int) -> Unit = {},
  onGrantSmsPermission: () -> Unit,
  onRefreshInbox: () -> Unit,
  onClearInbox: () -> Unit = {},
  onForwardIncomingSms: (IncomingSmsEntity) -> Unit,
  onToggleRule: (SmsForwardRuleEntity, Boolean) -> Unit,
  onTestRule: (SmsForwardRuleEntity) -> Unit,
  onEditRule: (SmsForwardRuleEntity) -> Unit,
  onDeleteRule: (SmsForwardRuleEntity) -> Unit,
  onCreateNewRule: () -> Unit,
  onToggleMonitorSim1: (Boolean) -> Unit = {},
  onToggleMonitorSim2: (Boolean) -> Unit = {},
  onToggleMonitorWhatsApp: (Boolean) -> Unit = {},
  onToggleWebhookAutoRetry: (Boolean) -> Unit = {},
  onRequestSimPermission: () -> Unit = {},
  onRequestNotificationAccess: () -> Unit = {},
  modifier: Modifier = Modifier,
) {
  val strings = uiState.strings
  val hasSmsPerm = uiState.readiness.hasIncomingSmsPermissions
  var selectedRuleSimFilter by rememberSaveable { mutableStateOf(SimSlotFilter.ALL) }
  var inboxSearchQuery by rememberSaveable { mutableStateOf("") }
  var inboxSimFilter by rememberSaveable { mutableStateOf(SimSlotFilter.ALL) }
  var pendingDeleteRule by remember { mutableStateOf<SmsForwardRuleEntity?>(null) }
  var showClearInboxConfirm by remember { mutableStateOf(false) }

  val filteredInbox =
    remember(uiState.incomingSmsList, inboxSearchQuery, inboxSimFilter) {
      filterIncomingSms(uiState.incomingSmsList, inboxSearchQuery, inboxSimFilter)
    }

  val displayedRules =
    remember(uiState.smsRules, selectedRuleSimFilter) {
      when (selectedRuleSimFilter) {
        SimSlotFilter.ALL -> uiState.smsRules
        SimSlotFilter.SIM_1 ->
          uiState.smsRules.filter {
            it.simSlotFilter == SimSlotFilter.SIM_1 || it.simSlotFilter == SimSlotFilter.ALL
          }
        SimSlotFilter.SIM_2 ->
          uiState.smsRules.filter {
            it.simSlotFilter == SimSlotFilter.SIM_2 || it.simSlotFilter == SimSlotFilter.ALL
          }
        SimSlotFilter.WHATSAPP ->
          uiState.smsRules.filter { it.simSlotFilter == SimSlotFilter.WHATSAPP }
      }
    }

  Box(modifier = modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
    LazyColumn(
      modifier = Modifier.fillMaxSize().widthIn(max = 720.dp),
      contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 104.dp),
      verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
      item {
        SmsReadinessBanner(
          hasSmsPermission = hasSmsPerm,
          activeText = strings.smsPermissionActive,
          missingText = strings.smsPermissionMissing,
          grantLabel = strings.grantSmsPermissionBtn,
          onGrant = onGrantSmsPermission,
        )
      }

      item {
        SimQuickMonitorCard(
          uiState = uiState,
          onToggleMonitorSim1 = onToggleMonitorSim1,
          onToggleMonitorSim2 = onToggleMonitorSim2,
          onToggleMonitorWhatsApp = onToggleMonitorWhatsApp,
          onToggleWebhookAutoRetry = onToggleWebhookAutoRetry,
          onRequestSimPermission = onRequestSimPermission,
          onRequestNotificationAccess = onRequestNotificationAccess,
        )
      }

      if (uiState.whatsAppBackgroundConfig.isActiveAndReady) {
        item {
          Surface(
            shape = MaterialTheme.shapes.medium,
            color = StatusSuccess.copy(alpha = 0.14f),
            modifier = Modifier.fillMaxWidth().testTag("sms_screen_wa_bg_active_banner"),
          ) {
            Row(
              modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 10.dp),
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
              Icon(
                imageVector = Icons.Rounded.CheckCircle,
                contentDescription = null,
                tint = StatusSuccess,
                modifier = Modifier.size(20.dp),
              )
              Column(modifier = Modifier.weight(1f)) {
                Text(
                  text = strings.waBgActiveBannerTitle,
                  style = MaterialTheme.typography.labelLarge,
                  fontWeight = FontWeight.Bold,
                  color = StatusSuccess,
                )
                Text(
                  text = strings.waBgActiveBannerDesc,
                  style = MaterialTheme.typography.bodySmall,
                  color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
              }
            }
          }
        }
      }

      item {
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.spacedBy(8.dp),
          verticalAlignment = Alignment.CenterVertically,
        ) {
          SingleChoiceSegmentedButtonRow(modifier = Modifier.weight(1f)) {
            SegmentedButton(
              selected = selectedSubTab == 0,
              onClick = { onSelectSubTab(0) },
              shape = SegmentedButtonDefaults.itemShape(index = 0, count = 2),
              colors = AppSelectionStyles.segmentedButtonColors(),
              modifier = Modifier.testTag("sms_subtab_inbox"),
            ) {
              Text(
                text = "${strings.smsTabInbox} (${uiState.incomingSmsList.size})",
                fontWeight = if (selectedSubTab == 0) FontWeight.Bold else FontWeight.Medium,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
              )
            }
            SegmentedButton(
              selected = selectedSubTab == 1,
              onClick = { onSelectSubTab(1) },
              shape = SegmentedButtonDefaults.itemShape(index = 1, count = 2),
              colors = AppSelectionStyles.segmentedButtonColors(),
              modifier = Modifier.testTag("sms_subtab_rules"),
            ) {
              Text(
                text = "${strings.smsTabRules} (${uiState.smsRules.size})",
                fontWeight = if (selectedSubTab == 1) FontWeight.Bold else FontWeight.Medium,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
              )
            }
          }

          if (selectedSubTab == 0 && hasSmsPerm) {
            IconButton(
              onClick = onRefreshInbox,
              modifier = Modifier.testTag("refresh_sms_inbox_btn"),
            ) {
              Icon(
                imageVector = Icons.Rounded.Refresh,
                contentDescription = strings.refreshInboxBtn,
                tint = MaterialTheme.colorScheme.primary,
              )
            }
          }
        }
      }

      if (selectedSubTab == 0) {
        if (uiState.incomingSmsList.isEmpty()) {
          item {
            ElevatedCard(
              shape = MaterialTheme.shapes.large,
              modifier = Modifier.fillMaxWidth(),
            ) {
              Column(
                modifier = Modifier.fillMaxWidth().padding(28.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(12.dp),
              ) {
                Box(
                  modifier =
                    Modifier.size(64.dp)
                      .clip(CircleShape)
                      .background(MaterialTheme.colorScheme.primaryContainer),
                  contentAlignment = Alignment.Center,
                ) {
                  Icon(
                    imageVector = AppIcons.Sms,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(32.dp),
                  )
                }
                Text(
                  text = strings.emptyIncomingSmsTitle,
                  style = MaterialTheme.typography.titleMedium,
                )
                Text(
                  text = strings.emptyIncomingSmsBody,
                  style = MaterialTheme.typography.bodyMedium,
                  color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                if (!hasSmsPerm) {
                  FilledTonalButton(
                    onClick = onGrantSmsPermission,
                    modifier = Modifier.heightIn(min = 48.dp).testTag("empty_grant_sms_btn"),
                  ) {
                    Text(strings.grantSmsPermissionBtn)
                  }
                } else {
                  FilledTonalButton(
                    onClick = onRefreshInbox,
                    modifier = Modifier.heightIn(min = 48.dp).testTag("empty_refresh_sms_btn"),
                  ) {
                    Icon(
                      Icons.Rounded.Refresh,
                      contentDescription = null,
                      modifier = Modifier.size(18.dp),
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(strings.refreshInboxBtn)
                  }
                }
              }
            }
          }
        } else {
          item {
            OutlinedTextField(
              value = inboxSearchQuery,
              onValueChange = { inboxSearchQuery = it },
              placeholder = { Text(strings.searchIncomingSmsHint) },
              leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null) },
              trailingIcon =
                if (inboxSearchQuery.isNotEmpty()) {
                  {
                    IconButton(
                      onClick = { inboxSearchQuery = "" },
                      modifier = Modifier.testTag("sms_inbox_search_clear"),
                    ) {
                      Icon(Icons.Rounded.Clear, contentDescription = strings.cancel)
                    }
                  }
                } else null,
              singleLine = true,
              modifier = Modifier.fillMaxWidth().testTag("sms_inbox_search_input"),
            )
          }

          item {
            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.SpaceBetween,
              verticalAlignment = Alignment.CenterVertically,
            ) {
              @OptIn(ExperimentalLayoutApi::class)
              FlowRow(
                modifier = Modifier.weight(1f),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp),
              ) {
                SimSlotFilter.entries.forEach { slotFilter ->
                  val count =
                    when (slotFilter) {
                      SimSlotFilter.ALL -> uiState.incomingSmsList.size
                      SimSlotFilter.SIM_1 -> uiState.incomingSmsList.count { it.simSlotIndex == 1 }
                      SimSlotFilter.SIM_2 -> uiState.incomingSmsList.count { it.simSlotIndex == 2 }
                      SimSlotFilter.WHATSAPP ->
                        uiState.incomingSmsList.count {
                          SimSlotResolver.isWhatsAppSource(it.simSlotIndex)
                        }
                    }
                  val isSelected = inboxSimFilter == slotFilter
                  FilterChip(
                    selected = isSelected,
                    onClick = { inboxSimFilter = slotFilter },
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
                        text = "${strings.simSlotFilterLabel(slotFilter)} ($count)",
                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                      )
                    },
                    colors = AppSelectionStyles.filterChipColors(),
                    border = AppSelectionStyles.filterChipBorder(isSelected),
                    modifier =
                      Modifier.testTag("sms_inbox_sim_filter_${slotFilter.name.lowercase()}"),
                  )
                }
              }

              TextButton(
                onClick = { showClearInboxConfirm = true },
                colors =
                  ButtonDefaults.textButtonColors(contentColor = MaterialTheme.colorScheme.error),
                modifier = Modifier.heightIn(min = 48.dp).testTag("clear_sms_inbox_btn"),
              ) {
                Icon(
                  imageVector = Icons.Rounded.Delete,
                  contentDescription = null,
                  modifier = Modifier.size(18.dp),
                )
                Spacer(modifier = Modifier.width(4.dp))
                Text(strings.clearInboxBtn)
              }
            }
          }

          if (filteredInbox.isEmpty()) {
            item {
              ElevatedCard(
                shape = MaterialTheme.shapes.large,
                modifier = Modifier.fillMaxWidth(),
              ) {
                Column(
                  modifier = Modifier.fillMaxWidth().padding(28.dp),
                  horizontalAlignment = Alignment.CenterHorizontally,
                  verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                  Icon(
                    imageVector = Icons.Rounded.Search,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(32.dp),
                  )
                  Text(
                    text = strings.noMatchingRulesTitle,
                    style = MaterialTheme.typography.titleMedium,
                  )
                  FilledTonalButton(
                    onClick = {
                      inboxSearchQuery = ""
                      inboxSimFilter = SimSlotFilter.ALL
                    },
                    modifier =
                      Modifier.heightIn(min = 48.dp).testTag("clear_inbox_filters_btn"),
                  ) {
                    Icon(
                      Icons.Rounded.Clear,
                      contentDescription = null,
                      modifier = Modifier.size(18.dp),
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(strings.clearFiltersBtn)
                  }
                }
              }
            }
          } else {
            items(filteredInbox, key = { it.id }) { sms ->
              IncomingSmsCard(
                sms = sms,
                uiState = uiState,
                onForwardNow = { onForwardIncomingSms(sms) },
              )
            }
          }
        }
      } else {
        if (uiState.smsRules.isEmpty()) {
          item {
            ElevatedCard(
              shape = MaterialTheme.shapes.large,
              modifier = Modifier.fillMaxWidth(),
            ) {
              Column(
                modifier = Modifier.fillMaxWidth().padding(28.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(12.dp),
              ) {
                Box(
                  modifier =
                    Modifier.size(64.dp)
                      .clip(CircleShape)
                      .background(MaterialTheme.colorScheme.primaryContainer),
                  contentAlignment = Alignment.Center,
                ) {
                  Icon(
                    imageVector = AppIcons.ForwardToInbox,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(32.dp),
                  )
                }
                Text(
                  text = strings.emptySmsRulesTitle,
                  style = MaterialTheme.typography.titleMedium,
                )
                Text(
                  text = strings.emptySmsRulesBody,
                  style = MaterialTheme.typography.bodyMedium,
                  color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                FilledTonalButton(
                  onClick = onCreateNewRule,
                  modifier = Modifier.heightIn(min = 48.dp).testTag("empty_add_sms_rule_btn"),
                ) {
                  Icon(
                    Icons.Rounded.Add,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp),
                  )
                  Spacer(modifier = Modifier.width(8.dp))
                  Text(strings.newSmsRule)
                }
              }
            }
          }
        } else {
          item {
            @OptIn(ExperimentalLayoutApi::class)
            FlowRow(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.spacedBy(6.dp),
              verticalArrangement = Arrangement.spacedBy(6.dp),
            ) {
              SimSlotFilter.entries.forEach { slotFilter ->
                val count =
                  when (slotFilter) {
                    SimSlotFilter.ALL -> uiState.smsRules.size
                    SimSlotFilter.SIM_1 ->
                      uiState.smsRules.count {
                        it.simSlotFilter == SimSlotFilter.SIM_1 ||
                          it.simSlotFilter == SimSlotFilter.ALL
                      }
                    SimSlotFilter.SIM_2 ->
                      uiState.smsRules.count {
                        it.simSlotFilter == SimSlotFilter.SIM_2 ||
                          it.simSlotFilter == SimSlotFilter.ALL
                      }
                    SimSlotFilter.WHATSAPP ->
                      uiState.smsRules.count { it.simSlotFilter == SimSlotFilter.WHATSAPP }
                  }
                val isSelected = selectedRuleSimFilter == slotFilter
                FilterChip(
                  selected = isSelected,
                  onClick = { selectedRuleSimFilter = slotFilter },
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
                      text = "${strings.simSlotFilterLabel(slotFilter)} ($count)",
                      fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                    )
                  },
                  colors = AppSelectionStyles.filterChipColors(),
                  border = AppSelectionStyles.filterChipBorder(isSelected),
                  modifier =
                    Modifier.testTag("sms_rules_sim_filter_${slotFilter.name.lowercase()}"),
                )
              }
            }
          }

          items(displayedRules, key = { it.id }) { rule ->
            SmsRuleCard(
              rule = rule,
              uiState = uiState,
              onToggle = { enabled -> onToggleRule(rule, enabled) },
              onTest = { onTestRule(rule) },
              onEdit = { onEditRule(rule) },
              onDelete = { pendingDeleteRule = rule },
            )
          }
        }
      }
    }

    pendingDeleteRule?.let { rule ->
      AlertDialog(
        onDismissRequest = { pendingDeleteRule = null },
        title = { Text(strings.deleteConfirmTitle) },
        text = { Text(String.format(strings.deleteItemConfirmBodyFormat, rule.ruleName)) },
        confirmButton = {
          TextButton(
            onClick = {
              onDeleteRule(rule)
              pendingDeleteRule = null
            },
            colors = ButtonDefaults.textButtonColors(contentColor = MaterialTheme.colorScheme.error),
            modifier = Modifier.testTag("confirm_delete_dialog_btn"),
          ) {
            Text(strings.delete)
          }
        },
        dismissButton = {
          TextButton(
            onClick = { pendingDeleteRule = null },
            modifier = Modifier.testTag("cancel_delete_dialog_btn"),
          ) {
            Text(strings.cancel)
          }
        },
      )
    }

    if (showClearInboxConfirm) {
      AlertDialog(
        onDismissRequest = { showClearInboxConfirm = false },
        title = { Text(strings.clearAllConfirmTitle) },
        text = { Text(strings.clearInboxConfirmBody) },
        confirmButton = {
          TextButton(
            onClick = {
              onClearInbox()
              showClearInboxConfirm = false
            },
            colors = ButtonDefaults.textButtonColors(contentColor = MaterialTheme.colorScheme.error),
            modifier = Modifier.testTag("confirm_delete_dialog_btn"),
          ) {
            Text(strings.clearInboxBtn)
          }
        },
        dismissButton = {
          TextButton(
            onClick = { showClearInboxConfirm = false },
            modifier = Modifier.testTag("cancel_delete_dialog_btn"),
          ) {
            Text(strings.cancel)
          }
        },
      )
    }
  }
}

@Composable
private fun IncomingSmsCard(
  sms: IncomingSmsEntity,
  uiState: MainUiState,
  onForwardNow: () -> Unit,
) {
  val strings = uiState.strings
  val context = LocalContext.current
  @Suppress("DEPRECATION")
  val clipboardManager = LocalClipboardManager.current
  val formatter = remember { SimpleDateFormat("dd MMM, hh:mm a", Locale.getDefault()) }

  val isSent =
    sms.sendStatus == SmsSendStatus.SENT_WHATSAPP ||
      sms.sendStatus == SmsSendStatus.SENT_SMS ||
      sms.sendStatus == SmsSendStatus.SENT_WEBHOOK ||
      sms.sendStatus == SmsSendStatus.SENT_BOTH ||
      sms.sendStatus == SmsSendStatus.SENT_AUTO

  val statusColor =
    when (sms.sendStatus) {
      SmsSendStatus.SENT_WHATSAPP,
      SmsSendStatus.SENT_SMS,
      SmsSendStatus.SENT_WEBHOOK,
      SmsSendStatus.SENT_BOTH,
      SmsSendStatus.SENT_AUTO -> StatusSuccess
      SmsSendStatus.OPENED_WHATSAPP,
      SmsSendStatus.OPENED_APP -> MaterialTheme.colorScheme.primary
      SmsSendStatus.PENDING -> StatusWarning
      SmsSendStatus.FAILED -> StatusError
      SmsSendStatus.NO_MATCHING_RULE,
      SmsSendStatus.NOT_SENT -> MaterialTheme.colorScheme.onSurfaceVariant
    }

  val statusIcon =
    when (sms.sendStatus) {
      SmsSendStatus.SENT_WHATSAPP,
      SmsSendStatus.SENT_SMS,
      SmsSendStatus.SENT_WEBHOOK,
      SmsSendStatus.SENT_BOTH,
      SmsSendStatus.SENT_AUTO -> Icons.Rounded.CheckCircle
      SmsSendStatus.OPENED_WHATSAPP,
      SmsSendStatus.OPENED_APP -> Icons.AutoMirrored.Rounded.Send
      SmsSendStatus.PENDING -> AppIcons.Schedule
      SmsSendStatus.FAILED -> Icons.Rounded.Warning
      SmsSendStatus.NO_MATCHING_RULE,
      SmsSendStatus.NOT_SENT -> AppIcons.Sms
    }

  ElevatedCard(
    shape = MaterialTheme.shapes.medium,
    elevation = CardDefaults.elevatedCardElevation(defaultElevation = 2.dp),
    modifier = Modifier.fillMaxWidth().testTag("incoming_sms_card_${sms.id}"),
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
        Column(modifier = Modifier.weight(1f)) {
          Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp),
          ) {
            Text(
              text = sms.sender,
              style = MaterialTheme.typography.titleMedium,
              maxLines = 1,
              overflow = TextOverflow.Ellipsis,
              modifier = Modifier.weight(1f, fill = false),
            )
            strings.incomingSimBadge(sms.simSlotIndex)?.let { simBadge ->
              Surface(
                shape = MaterialTheme.shapes.extraSmall,
                color = MaterialTheme.colorScheme.secondaryContainer,
              ) {
                Text(
                  text = simBadge,
                  style = MaterialTheme.typography.labelSmall,
                  color = MaterialTheme.colorScheme.onSecondaryContainer,
                  fontWeight = FontWeight.SemiBold,
                  modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                )
              }
            }
          }
          Text(
            text = formatter.format(Date(sms.receivedAt)),
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )
        }

        Surface(
          shape = MaterialTheme.shapes.small,
          color = statusColor.copy(alpha = 0.14f),
          modifier = Modifier.testTag("incoming_sms_status_${sms.id}"),
        ) {
          Row(
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp),
          ) {
            Icon(
              imageVector = statusIcon,
              contentDescription = null,
              tint = statusColor,
              modifier = Modifier.size(14.dp),
            )
            Text(
              text = strings.smsStatusLabel(sms.sendStatus),
              style = MaterialTheme.typography.labelSmall,
              color = statusColor,
              fontWeight = FontWeight.SemiBold,
            )
          }
        }
      }

      Surface(
        shape = MaterialTheme.shapes.small,
        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f),
        modifier = Modifier.fillMaxWidth(),
      ) {
        Text(
          text = sms.body,
          style = MaterialTheme.typography.bodyLarge,
          modifier = Modifier.padding(12.dp),
        )
      }

      if (sms.targetPhone.isNotBlank()) {
        val destDisplay =
          if (sms.targetPhone.all { it.isDigit() }) PhoneUtils.formatDisplay(sms.targetPhone)
          else sms.targetPhone
        Text(
          text = "→ ${sms.targetName} ($destDisplay)",
          style = MaterialTheme.typography.labelMedium,
          color = MaterialTheme.colorScheme.primary,
        )
      }

      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        if (sms.statusDetail.isNotBlank()) {
          Text(
            text = sms.statusDetail,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(1f).padding(end = 8.dp),
          )
        } else {
          Spacer(modifier = Modifier.weight(1f))
        }

        Row(
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(4.dp),
        ) {
          IconButton(
            onClick = {
              clipboardManager.setText(AnnotatedString("${sms.sender}\n${sms.body}"))
              Toast.makeText(context, strings.copiedToClipboardToast, Toast.LENGTH_SHORT).show()
            },
            modifier = Modifier.testTag("copy_sms_btn_${sms.id}"),
          ) {
            Icon(
              imageVector = AppIcons.ContentCopy,
              contentDescription = strings.copyBtn,
              tint = MaterialTheme.colorScheme.onSurfaceVariant,
            )
          }

          FilledTonalButton(
            onClick = onForwardNow,
            modifier =
              Modifier.heightIn(min = 48.dp).testTag("forward_incoming_sms_btn_${sms.id}"),
          ) {
            Icon(
              imageVector = Icons.AutoMirrored.Rounded.Send,
              contentDescription = null,
              modifier = Modifier.size(16.dp),
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(if (isSent) strings.resendSmsBtn else strings.forwardSmsNowBtn)
          }
        }
      }
    }
  }
}

@Composable
private fun SmsReadinessBanner(
  hasSmsPermission: Boolean,
  activeText: String,
  missingText: String,
  grantLabel: String,
  onGrant: () -> Unit,
) {
  val gradient =
    Brush.linearGradient(
      colors =
        if (hasSmsPermission) {
          listOf(MaterialTheme.colorScheme.primary, MaterialTheme.colorScheme.secondary)
        } else {
          listOf(MaterialTheme.colorScheme.tertiary, MaterialTheme.colorScheme.primary)
        }
    )

  Surface(
    shape = MaterialTheme.shapes.large,
    tonalElevation = 4.dp,
    modifier = Modifier.fillMaxWidth(),
  ) {
    Row(
      modifier = Modifier.background(gradient).padding(16.dp),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
      Box(
        modifier =
          Modifier.size(40.dp)
            .clip(CircleShape)
            .background(MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.18f)),
        contentAlignment = Alignment.Center,
      ) {
        Icon(
          imageVector =
            if (hasSmsPermission) Icons.Rounded.CheckCircle else Icons.Rounded.Warning,
          contentDescription = null,
          tint = MaterialTheme.colorScheme.onPrimary,
        )
      }
      Text(
        text = if (hasSmsPermission) activeText else missingText,
        style = MaterialTheme.typography.bodyMedium,
        color = MaterialTheme.colorScheme.onPrimary,
        modifier = Modifier.weight(1f),
      )
      if (!hasSmsPermission) {
        TextButton(
          onClick = onGrant,
          colors =
            ButtonDefaults.textButtonColors(
              containerColor = MaterialTheme.colorScheme.onPrimary,
              contentColor = MaterialTheme.colorScheme.primary,
            ),
          modifier = Modifier.heightIn(min = 48.dp).testTag("banner_grant_sms_btn"),
        ) {
          Text(grantLabel, fontWeight = FontWeight.Bold)
        }
      }
    }
  }
}

@Composable
private fun SimQuickMonitorCard(
  uiState: MainUiState,
  onToggleMonitorSim1: (Boolean) -> Unit,
  onToggleMonitorSim2: (Boolean) -> Unit,
  onToggleMonitorWhatsApp: (Boolean) -> Unit,
  onToggleWebhookAutoRetry: (Boolean) -> Unit,
  onRequestSimPermission: () -> Unit,
  onRequestNotificationAccess: () -> Unit,
) {
  val strings = uiState.strings
  val readiness = uiState.readiness

  ElevatedCard(
    shape = MaterialTheme.shapes.medium,
    modifier = Modifier.fillMaxWidth().testTag("sms_sim_quick_toggles_card"),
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
        Row(
          modifier = Modifier.weight(1f),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          Icon(
            imageVector = AppIcons.SimCard,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.primary,
            modifier = Modifier.size(20.dp),
          )
          Text(
            text = strings.forwardIncomingSimTitle,
            style = MaterialTheme.typography.titleSmall,
            fontWeight = FontWeight.SemiBold,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
          )
        }
        if (!readiness.hasPhoneStatePermission) {
          TextButton(
            onClick = onRequestSimPermission,
            modifier = Modifier.heightIn(min = 48.dp).testTag("sms_quick_grant_sim_btn"),
          ) {
            Text(strings.grantDualSimPermissionBtn, maxLines = 1, overflow = TextOverflow.Ellipsis)
          }
        }
      }

      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
      ) {
        Surface(
          onClick = { onToggleMonitorSim1(!uiState.monitorSim1) },
          shape = MaterialTheme.shapes.small,
          color =
            if (uiState.monitorSim1) MaterialTheme.colorScheme.primaryContainer
            else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
          modifier =
            Modifier.weight(1f).heightIn(min = 48.dp).testTag("sms_quick_monitor_sim1_btn"),
        ) {
          Column(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(2.dp),
          ) {
            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.SpaceBetween,
              verticalAlignment = Alignment.CenterVertically,
            ) {
              Column(modifier = Modifier.weight(1f).padding(end = 6.dp)) {
                Text(
                  text = strings.simSlot1,
                  style = MaterialTheme.typography.labelLarge,
                  fontWeight = FontWeight.SemiBold,
                  maxLines = 1,
                  overflow = TextOverflow.Ellipsis,
                )
                if (readiness.sim1CarrierName.isNotBlank()) {
                  Text(
                    text = readiness.sim1CarrierName,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                  )
                }
              }
              Switch(
                checked = uiState.monitorSim1,
                onCheckedChange = null,
              )
            }
            if (readiness.sim1PhoneNumber.isNotBlank()) {
              Text(
                text = readiness.sim1PhoneNumber,
                style = MaterialTheme.typography.labelSmall,
                fontFamily = FontFamily.Monospace,
                fontWeight = FontWeight.Medium,
                color = MaterialTheme.colorScheme.primary,
                modifier = Modifier.testTag("sms_quick_monitor_sim1_number"),
              )
            }
          }
        }

        Surface(
          onClick = { onToggleMonitorSim2(!uiState.monitorSim2) },
          shape = MaterialTheme.shapes.small,
          color =
            if (uiState.monitorSim2) MaterialTheme.colorScheme.primaryContainer
            else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
          modifier =
            Modifier.weight(1f).heightIn(min = 48.dp).testTag("sms_quick_monitor_sim2_btn"),
        ) {
          Column(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(2.dp),
          ) {
            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.SpaceBetween,
              verticalAlignment = Alignment.CenterVertically,
            ) {
              Column(modifier = Modifier.weight(1f).padding(end = 6.dp)) {
                Text(
                  text = strings.simSlot2,
                  style = MaterialTheme.typography.labelLarge,
                  fontWeight = FontWeight.SemiBold,
                  maxLines = 1,
                  overflow = TextOverflow.Ellipsis,
                )
                if (readiness.sim2CarrierName.isNotBlank()) {
                  Text(
                    text = readiness.sim2CarrierName,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                  )
                }
              }
              Switch(
                checked = uiState.monitorSim2,
                onCheckedChange = null,
              )
            }
            if (readiness.sim2PhoneNumber.isNotBlank()) {
              Text(
                text = readiness.sim2PhoneNumber,
                style = MaterialTheme.typography.labelSmall,
                fontFamily = FontFamily.Monospace,
                fontWeight = FontWeight.Medium,
                color = MaterialTheme.colorScheme.primary,
                modifier = Modifier.testTag("sms_quick_monitor_sim2_number"),
              )
            }
          }
        }
      }

      Surface(
        onClick = { onToggleMonitorWhatsApp(!uiState.monitorWhatsApp) },
        shape = MaterialTheme.shapes.small,
        color =
          if (uiState.monitorWhatsApp) MaterialTheme.colorScheme.secondaryContainer
          else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
        modifier =
          Modifier.fillMaxWidth().heightIn(min = 48.dp).testTag("sms_quick_monitor_whatsapp_btn"),
      ) {
        Row(
          modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 8.dp),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically,
        ) {
          Row(
            modifier = Modifier.weight(1f).padding(end = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
          ) {
            Icon(
              imageVector = AppIcons.Chat,
              contentDescription = null,
              tint = MaterialTheme.colorScheme.primary,
              modifier = Modifier.size(18.dp),
            )
            Column(modifier = Modifier.weight(1f)) {
              Text(
                text = strings.monitorWhatsAppTitle,
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.SemiBold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
              )
              if (!readiness.hasNotificationListenerAccess) {
                Text(
                  text = strings.whatsAppPermissionHint,
                  style = MaterialTheme.typography.labelSmall,
                  color = MaterialTheme.colorScheme.primary,
                  maxLines = 1,
                  overflow = TextOverflow.Ellipsis,
                )
              }
            }
          }
          Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp),
          ) {
            if (!readiness.hasNotificationListenerAccess) {
              TextButton(
                onClick = onRequestNotificationAccess,
                modifier = Modifier.heightIn(min = 48.dp).testTag("sms_quick_grant_notif_btn"),
              ) {
                Text(
                  text = strings.grantNotificationListenerBtn,
                  maxLines = 1,
                  overflow = TextOverflow.Ellipsis,
                )
              }
            }
            Switch(
              checked = uiState.monitorWhatsApp,
              onCheckedChange = null,
            )
          }
        }
      }

      Surface(
        onClick = { onToggleWebhookAutoRetry(!uiState.webhookAutoRetry) },
        shape = MaterialTheme.shapes.small,
        color =
          if (uiState.webhookAutoRetry) MaterialTheme.colorScheme.secondaryContainer
          else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
        modifier =
          Modifier.fillMaxWidth().heightIn(min = 48.dp).testTag("sms_quick_webhook_retry_btn"),
      ) {
        Row(
          modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 8.dp),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically,
        ) {
          Row(
            modifier = Modifier.weight(1f).padding(end = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
          ) {
            Icon(
              imageVector = AppIcons.Public,
              contentDescription = null,
              tint = MaterialTheme.colorScheme.primary,
              modifier = Modifier.size(18.dp),
            )
            Column(modifier = Modifier.weight(1f)) {
              Text(
                text = strings.webhookAutoRetryTitle,
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.SemiBold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
              )
              Text(
                text =
                  if (uiState.pendingWebhookRetries.isNotEmpty()) {
                    String.format(
                      strings.webhookPendingRetriesFormat,
                      uiState.pendingWebhookRetries.size,
                    )
                  } else if (uiState.webhookAutoRetry) {
                    strings.webhookAutoRetryEnabledDesc
                  } else {
                    strings.webhookAutoRetryDisabledDesc
                  },
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
              )
            }
          }
          Switch(
            checked = uiState.webhookAutoRetry,
            onCheckedChange = null,
          )
        }
      }

      if (!uiState.monitorSim1 && !uiState.monitorSim2 && !uiState.monitorWhatsApp) {
        Text(
          text = strings.simMonitoringAllPausedHint,
          style = MaterialTheme.typography.labelSmall,
          color = StatusWarning,
        )
      }
    }
  }
}

@Composable
private fun SmsRuleCard(
  rule: SmsForwardRuleEntity,
  uiState: MainUiState,
  onToggle: (Boolean) -> Unit,
  onTest: () -> Unit,
  onEdit: () -> Unit,
  onDelete: () -> Unit,
) {
  val strings = uiState.strings

  ElevatedCard(
    shape = MaterialTheme.shapes.medium,
    elevation = CardDefaults.elevatedCardElevation(defaultElevation = 2.dp),
    modifier = Modifier.fillMaxWidth().testTag("sms_rule_card_${rule.id}"),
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
        Row(
          modifier = Modifier.weight(1f),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
          Box(
            modifier =
              Modifier.size(44.dp)
                .clip(CircleShape)
                .background(MaterialTheme.colorScheme.primaryContainer),
            contentAlignment = Alignment.Center,
          ) {
            Icon(
              imageVector = if (rule.groupId != null) AppIcons.Group else AppIcons.Sms,
              contentDescription = null,
              tint = MaterialTheme.colorScheme.primary,
            )
          }
          Column(modifier = Modifier.weight(1f)) {
            Text(
              text = rule.ruleName,
              style = MaterialTheme.typography.titleMedium,
              maxLines = 1,
              overflow = TextOverflow.Ellipsis,
            )
            val groupMembersCount =
              rule.groupId?.let { gid -> uiState.groupMembersMap[gid]?.size ?: 0 } ?: 0
            val subtitleText =
              if (rule.groupId != null) {
                String.format(
                  strings.groupTargetBadgeFormat,
                  rule.groupName.ifBlank { rule.targetName },
                  groupMembersCount,
                )
              } else {
                val destinationSummary =
                  rule.enabledChannels()
                    .mapNotNull { ch ->
                      val dest = rule.destinationForChannel(ch)
                      if (dest.isBlank()) null
                      else {
                        val formatted =
                          if (dest.all { it.isDigit() }) PhoneUtils.formatDisplay(dest) else dest
                        "${strings.forwardChannelLabel(ch)}: $formatted"
                      }
                    }
                    .distinct()
                    .joinToString(" • ")
                    .ifBlank {
                      listOfNotNull(
                        rule.targetPhone.takeIf { it.isNotBlank() }?.let { PhoneUtils.formatDisplay(it) },
                        rule.targetEmail.takeIf { it.isNotBlank() },
                        rule.targetWebhookUrl.takeIf { it.isNotBlank() },
                      ).joinToString(" • ")
                    }
                "${rule.targetName} • $destinationSummary"
              }
            Text(
              text = subtitleText,
              style = MaterialTheme.typography.bodySmall,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
              maxLines = 2,
              overflow = TextOverflow.Ellipsis,
            )
          }
        }

        Switch(
          checked = rule.isEnabled,
          onCheckedChange = onToggle,
          modifier = Modifier.testTag("sms_rule_switch_${rule.id}"),
        )
      }

      @OptIn(ExperimentalLayoutApi::class)
      FlowRow(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(6.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp),
      ) {
        rule.enabledChannels().forEach { channel ->
          val isHighlighted =
            channel == com.example.data.ForwardChannel.SMS ||
              channel == com.example.data.ForwardChannel.WEBHOOK
          Surface(
            shape = MaterialTheme.shapes.small,
            color =
              if (isHighlighted) {
                MaterialTheme.colorScheme.tertiaryContainer
              } else {
                MaterialTheme.colorScheme.primaryContainer
              },
          ) {
            Text(
              text = strings.forwardChannelLabel(channel),
              style = MaterialTheme.typography.labelSmall,
              color =
                if (isHighlighted) {
                  MaterialTheme.colorScheme.onTertiaryContainer
                } else {
                  MaterialTheme.colorScheme.onPrimaryContainer
                },
              modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
            )
          }
        }

        Surface(
          shape = MaterialTheme.shapes.small,
          color =
            if (rule.simSlotFilter == SimSlotFilter.ALL)
              MaterialTheme.colorScheme.surfaceVariant
            else MaterialTheme.colorScheme.secondaryContainer,
        ) {
          Row(
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp),
          ) {
            Icon(
              imageVector = AppIcons.SimCard,
              contentDescription = null,
              tint =
                if (rule.simSlotFilter == SimSlotFilter.ALL)
                  MaterialTheme.colorScheme.onSurfaceVariant
                else MaterialTheme.colorScheme.onSecondaryContainer,
              modifier = Modifier.size(12.dp),
            )
            Text(
              text = strings.simSlotFilterLabel(rule.simSlotFilter),
              style = MaterialTheme.typography.labelSmall,
              color =
                if (rule.simSlotFilter == SimSlotFilter.ALL)
                  MaterialTheme.colorScheme.onSurfaceVariant
                else MaterialTheme.colorScheme.onSecondaryContainer,
              fontWeight = FontWeight.SemiBold,
            )
          }
        }

        val filterBadge =
          buildString {
            if (rule.senderFilter.isNotBlank()) append(rule.senderFilter)
            if (rule.keywordFilter.isNotBlank()) {
              if (isNotEmpty()) append(" • ")
              append(rule.keywordFilter)
            }
          }.ifBlank { strings.allIncomingSmsBadge }

        Surface(
          shape = MaterialTheme.shapes.small,
          color = MaterialTheme.colorScheme.secondaryContainer,
        ) {
          Text(
            text = filterBadge,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSecondaryContainer,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
          )
        }

        if (rule.autoTapEnabled && (rule.forwardToWhatsApp || rule.forwardViaTelegram)) {
          Icon(
            imageVector = AppIcons.Bolt,
            contentDescription = strings.autoTapTitle,
            tint = MaterialTheme.colorScheme.primary,
            modifier = Modifier.size(16.dp).align(Alignment.CenterVertically),
          )
        }
      }

      Text(
        text = String.format(strings.forwardedCountFormat, rule.forwardedCount),
        style = MaterialTheme.typography.labelMedium,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
      )

      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        FilledTonalButton(
          onClick = onTest,
          modifier = Modifier.heightIn(min = 48.dp).testTag("test_sms_rule_btn_${rule.id}"),
        ) {
          Icon(
            imageVector = Icons.Rounded.PlayArrow,
            contentDescription = strings.testForwardBtn,
            modifier = Modifier.size(16.dp),
          )
          Spacer(modifier = Modifier.width(6.dp))
          Text(strings.testForwardBtn)
        }

        Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
          IconButton(
            onClick = onEdit,
            modifier = Modifier.testTag("edit_sms_rule_btn_${rule.id}"),
          ) {
            Icon(
              imageVector = Icons.Rounded.Edit,
              contentDescription = strings.edit,
              tint = MaterialTheme.colorScheme.onSurfaceVariant,
            )
          }
          IconButton(
            onClick = onDelete,
            modifier = Modifier.testTag("delete_sms_rule_btn_${rule.id}"),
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
