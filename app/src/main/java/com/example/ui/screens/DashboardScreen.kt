package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ForwardToInbox
import androidx.compose.material.icons.automirrored.rounded.Send
import androidx.compose.material.icons.rounded.AccessibilityNew
import androidx.compose.material.icons.rounded.AddCircleOutline
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.FilterAlt
import androidx.compose.material.icons.rounded.Group
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.MarkEmailRead
import androidx.compose.material.icons.rounded.PersonAdd
import androidx.compose.material.icons.rounded.ScheduleSend
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.Sms
import androidx.compose.material.icons.rounded.WarningAmber
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.IncomingSmsEntity
import com.example.data.PhoneUtils
import com.example.data.ScheduledMessageEntity
import com.example.data.SmsSendStatus
import com.example.ui.MainUiState
import com.example.ui.theme.StatusError
import com.example.ui.theme.StatusSuccess
import com.example.ui.theme.StatusWarning
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun DashboardScreen(
  uiState: MainUiState,
  onNavigateSchedules: () -> Unit,
  onNavigateSms: () -> Unit,
  onNavigateFilterRules: () -> Unit,
  onNavigateLogs: () -> Unit,
  onNavigateContacts: () -> Unit,
  onNavigateSettings: () -> Unit,
  onNewSchedule: () -> Unit,
  onNewSmsRule: () -> Unit,
  onAddAccount: () -> Unit,
  onSendScheduleNow: (ScheduledMessageEntity) -> Unit,
  onForwardSmsNow: (IncomingSmsEntity) -> Unit,
  modifier: Modifier = Modifier,
) {
  val strings = uiState.strings
  val readiness = uiState.readiness
  val recentSms = remember(uiState.incomingSmsList) { uiState.incomingSmsList.take(3) }
  val activeSchedules =
    remember(uiState.schedules) { uiState.schedules.filter { it.isEnabled }.take(3) }

  Box(modifier = modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
    LazyColumn(
      modifier = Modifier.fillMaxSize().widthIn(max = 720.dp),
      contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 96.dp),
      verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
      item {
        DashboardHeroBanner(
          uiState = uiState,
          onOpenSetup = onNavigateSettings,
        )
      }

      item {
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
          ) {
            DashboardMetricCard(
              icon = Icons.Rounded.Sms,
              value = uiState.incomingSmsList.size.toString(),
              label = strings.incomingSmsCountLabel,
              accent = MaterialTheme.colorScheme.primary,
              onClick = onNavigateSms,
              testTag = "dash_metric_sms",
              modifier = Modifier.weight(1f),
            )
            DashboardMetricCard(
              icon = Icons.Rounded.FilterAlt,
              value = uiState.activeRuleCount.toString(),
              label = strings.activeRulesLabel,
              accent = MaterialTheme.colorScheme.secondary,
              onClick = onNavigateFilterRules,
              testTag = "dash_metric_rules",
              modifier = Modifier.weight(1f),
            )
          }

          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
          ) {
            DashboardMetricCard(
              icon = Icons.Rounded.History,
              value = uiState.logs.size.toString(),
              label = strings.totalLogsLabel,
              accent = StatusSuccess,
              onClick = onNavigateLogs,
              testTag = "dash_metric_logs",
              modifier = Modifier.weight(1f),
            )
            DashboardMetricCard(
              icon = Icons.Rounded.Group,
              value = uiState.recipients.size.toString(),
              label = strings.tabContacts,
              accent = MaterialTheme.colorScheme.tertiary,
              onClick = onNavigateContacts,
              testTag = "dash_metric_contacts",
              modifier = Modifier.weight(1f),
            )
          }
        }
      }

      item {
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
          Text(
            text = strings.quickActionsTitle,
            style = MaterialTheme.typography.titleMedium,
          )
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
          ) {
            QuickActionTile(
              icon = Icons.Rounded.AddCircleOutline,
              label = strings.newScheduleShort,
              onClick = onNewSchedule,
              testTag = "dash_action_new_schedule",
              modifier = Modifier.weight(1f),
            )
            QuickActionTile(
              icon = Icons.AutoMirrored.Rounded.ForwardToInbox,
              label = strings.newSmsRuleShort,
              onClick = onNewSmsRule,
              testTag = "dash_action_new_sms_rule",
              modifier = Modifier.weight(1f),
            )
            QuickActionTile(
              icon = Icons.Rounded.PersonAdd,
              label = strings.addAccountShort,
              onClick = onAddAccount,
              testTag = "dash_action_add_account",
              modifier = Modifier.weight(1f),
            )
          }
        }
      }

      item {
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
          Text(
            text = strings.quickNavigationTitle,
            style = MaterialTheme.typography.titleMedium,
          )
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
          ) {
            QuickActionTile(
              icon = Icons.Rounded.FilterAlt,
              label = strings.filterRulesShort,
              onClick = onNavigateFilterRules,
              testTag = "dash_nav_filter_rules",
              modifier = Modifier.weight(1f),
            )
            QuickActionTile(
              icon = Icons.Rounded.MarkEmailRead,
              label = strings.tabLogs,
              onClick = onNavigateLogs,
              testTag = "dash_nav_logs",
              modifier = Modifier.weight(1f),
            )
          }
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
          ) {
            QuickActionTile(
              icon = Icons.Rounded.Group,
              label = strings.tabContacts,
              onClick = onNavigateContacts,
              testTag = "dash_nav_contacts",
              modifier = Modifier.weight(1f),
            )
            QuickActionTile(
              icon = Icons.Rounded.Settings,
              label = strings.tabSettings,
              onClick = onNavigateSettings,
              testTag = "dash_nav_settings",
              modifier = Modifier.weight(1f),
            )
          }
        }
      }

      item {
        SectionHeaderRow(
          title = strings.recentIncomingSmsTitle,
          actionLabel = strings.viewAll,
          onAction = onNavigateSms,
          testTag = "dash_view_all_sms",
        )
      }

      if (recentSms.isEmpty()) {
        item {
          ElevatedCard(shape = MaterialTheme.shapes.medium, modifier = Modifier.fillMaxWidth()) {
            Row(
              modifier = Modifier.fillMaxWidth().padding(16.dp),
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
              Icon(
                imageVector = Icons.Rounded.Sms,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
              )
              Text(
                text =
                  if (readiness.hasIncomingSmsPermissions) strings.emptyIncomingSmsTitle
                  else strings.smsPermissionMissing,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.weight(1f),
              )
              if (!readiness.hasIncomingSmsPermissions) {
                TextButton(onClick = onNavigateSms) {
                  Text(strings.setupNow)
                }
              }
            }
          }
        }
      } else {
        items(recentSms.size, key = { "dash_sms_${recentSms[it].id}" }) { index ->
          val sms = recentSms[index]
          DashboardSmsPreviewCard(
            sms = sms,
            uiState = uiState,
            onForwardNow = { onForwardSmsNow(sms) },
          )
        }
      }

      item {
        SectionHeaderRow(
          title = strings.upcomingSchedulesTitle,
          actionLabel = strings.viewAll,
          onAction = onNavigateSchedules,
          testTag = "dash_view_all_schedules",
        )
      }

      if (activeSchedules.isEmpty()) {
        item {
          ElevatedCard(shape = MaterialTheme.shapes.medium, modifier = Modifier.fillMaxWidth()) {
            Row(
              modifier = Modifier.fillMaxWidth().padding(16.dp),
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
              Icon(
                imageVector = Icons.Rounded.ScheduleSend,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
              )
              Text(
                text = strings.emptySchedulesTitle,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.weight(1f),
              )
              TextButton(onClick = onNewSchedule) {
                Text(strings.newScheduleShort)
              }
            }
          }
        }
      } else {
        items(activeSchedules.size, key = { "dash_sched_${activeSchedules[it].id}" }) { index ->
          val sched = activeSchedules[index]
          DashboardSchedulePreviewCard(
            schedule = sched,
            uiState = uiState,
            onSendNow = { onSendScheduleNow(sched) },
          )
        }
      }
    }
  }
}

@Composable
private fun DashboardHeroBanner(
  uiState: MainUiState,
  onOpenSetup: () -> Unit,
) {
  val strings = uiState.strings
  val readiness = uiState.readiness
  val allReady =
    readiness.hasAnyWhatsApp && readiness.isAccessibilityEnabled && readiness.hasIncomingSmsPermissions

  val gradient =
    Brush.linearGradient(
      colors =
        listOf(
          MaterialTheme.colorScheme.primary,
          MaterialTheme.colorScheme.primary.copy(alpha = 0.86f),
          MaterialTheme.colorScheme.secondary,
        )
    )

  Surface(
    shape = MaterialTheme.shapes.large,
    tonalElevation = 4.dp,
    modifier = Modifier.fillMaxWidth(),
  ) {
    Column(
      modifier = Modifier.background(gradient).padding(18.dp),
      verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Column(modifier = Modifier.weight(1f)) {
          Text(
            text = strings.dashboardGreeting,
            style = MaterialTheme.typography.titleLarge,
            color = MaterialTheme.colorScheme.onPrimary,
          )
          Text(
            text = strings.subtitleTagline,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.86f),
          )
        }
        if (!allReady) {
          TextButton(
            onClick = onOpenSetup,
            colors =
              ButtonDefaults.textButtonColors(
                containerColor = MaterialTheme.colorScheme.onPrimary,
                contentColor = MaterialTheme.colorScheme.primary,
              ),
            modifier = Modifier.heightIn(min = 48.dp).testTag("dash_hero_setup_btn"),
          ) {
            Text(strings.setupNow, fontWeight = FontWeight.Bold)
          }
        }
      }

      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
      ) {
        ReadinessMiniPill(
          icon = Icons.Rounded.AccessibilityNew,
          label = "Auto-Send",
          isOk = readiness.isAccessibilityEnabled,
          modifier = Modifier.weight(1f),
        )
        ReadinessMiniPill(
          icon = Icons.Rounded.Sms,
          label = "SMS",
          isOk = readiness.hasIncomingSmsPermissions,
          modifier = Modifier.weight(1f),
        )
        ReadinessMiniPill(
          icon = Icons.AutoMirrored.Rounded.Send,
          label = "WhatsApp",
          isOk = readiness.hasAnyWhatsApp,
          modifier = Modifier.weight(1f),
        )
      }
    }
  }
}

@Composable
private fun ReadinessMiniPill(
  icon: ImageVector,
  label: String,
  isOk: Boolean,
  modifier: Modifier = Modifier,
) {
  Surface(
    shape = MaterialTheme.shapes.small,
    color = MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.16f),
    modifier = modifier,
  ) {
    Row(
      modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.spacedBy(5.dp),
    ) {
      Icon(
        imageVector = if (isOk) Icons.Rounded.CheckCircle else Icons.Rounded.WarningAmber,
        contentDescription = null,
        tint = MaterialTheme.colorScheme.onPrimary,
        modifier = Modifier.size(14.dp),
      )
      Text(
        text = label,
        style = MaterialTheme.typography.labelSmall,
        color = MaterialTheme.colorScheme.onPrimary,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
      )
    }
  }
}

@Composable
private fun DashboardMetricCard(
  icon: ImageVector,
  value: String,
  label: String,
  accent: Color,
  onClick: () -> Unit,
  testTag: String,
  modifier: Modifier = Modifier,
) {
  ElevatedCard(
    shape = MaterialTheme.shapes.medium,
    elevation = CardDefaults.elevatedCardElevation(defaultElevation = 2.dp),
    modifier = modifier.clip(MaterialTheme.shapes.medium).clickable(onClick = onClick).testTag(testTag),
  ) {
    Row(
      modifier = Modifier.fillMaxWidth().padding(14.dp),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
      Box(
        modifier =
          Modifier.size(42.dp).clip(CircleShape).background(accent.copy(alpha = 0.14f)),
        contentAlignment = Alignment.Center,
      ) {
        Icon(imageVector = icon, contentDescription = null, tint = accent)
      }
      Column(modifier = Modifier.weight(1f)) {
        Text(
          text = value,
          style = MaterialTheme.typography.headlineSmall,
          fontWeight = FontWeight.Bold,
        )
        Text(
          text = label,
          style = MaterialTheme.typography.labelMedium,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
          maxLines = 1,
          overflow = TextOverflow.Ellipsis,
        )
      }
    }
  }
}

@Composable
private fun QuickActionTile(
  icon: ImageVector,
  label: String,
  onClick: () -> Unit,
  testTag: String,
  modifier: Modifier = Modifier,
) {
  ElevatedCard(
    shape = MaterialTheme.shapes.medium,
    modifier = modifier.clip(MaterialTheme.shapes.medium).clickable(onClick = onClick).testTag(testTag),
  ) {
    Column(
      modifier = Modifier.fillMaxWidth().padding(vertical = 14.dp, horizontal = 8.dp),
      horizontalAlignment = Alignment.CenterHorizontally,
      verticalArrangement = Arrangement.spacedBy(6.dp),
    ) {
      Box(
        modifier =
          Modifier.size(38.dp)
            .clip(CircleShape)
            .background(MaterialTheme.colorScheme.primaryContainer),
        contentAlignment = Alignment.Center,
      ) {
        Icon(
          imageVector = icon,
          contentDescription = label,
          tint = MaterialTheme.colorScheme.primary,
          modifier = Modifier.size(20.dp),
        )
      }
      Text(
        text = label,
        style = MaterialTheme.typography.labelMedium,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
      )
    }
  }
}

@Composable
private fun SectionHeaderRow(
  title: String,
  actionLabel: String,
  onAction: () -> Unit,
  testTag: String,
) {
  Row(
    modifier = Modifier.fillMaxWidth(),
    horizontalArrangement = Arrangement.SpaceBetween,
    verticalAlignment = Alignment.CenterVertically,
  ) {
    Text(text = title, style = MaterialTheme.typography.titleMedium)
    TextButton(onClick = onAction, modifier = Modifier.testTag(testTag)) {
      Text(actionLabel)
    }
  }
}

@Composable
private fun DashboardSmsPreviewCard(
  sms: IncomingSmsEntity,
  uiState: MainUiState,
  onForwardNow: () -> Unit,
) {
  val strings = uiState.strings
  val formatter = remember { SimpleDateFormat("dd MMM, hh:mm a", Locale.getDefault()) }
  val statusColor =
    when (sms.sendStatus) {
      SmsSendStatus.SENT_WHATSAPP,
      SmsSendStatus.SENT_SMS,
      SmsSendStatus.SENT_BOTH,
      SmsSendStatus.SENT_AUTO -> StatusSuccess
      SmsSendStatus.OPENED_WHATSAPP,
      SmsSendStatus.OPENED_APP -> MaterialTheme.colorScheme.primary
      SmsSendStatus.PENDING -> StatusWarning
      SmsSendStatus.FAILED -> StatusError
      SmsSendStatus.NO_MATCHING_RULE,
      SmsSendStatus.NOT_SENT -> MaterialTheme.colorScheme.onSurfaceVariant
    }

  ElevatedCard(shape = MaterialTheme.shapes.medium, modifier = Modifier.fillMaxWidth()) {
    Column(
      modifier = Modifier.fillMaxWidth().padding(14.dp),
      verticalArrangement = Arrangement.spacedBy(8.dp),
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
              style = MaterialTheme.typography.titleSmall,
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
        ) {
          Text(
            text = strings.smsStatusLabel(sms.sendStatus),
            style = MaterialTheme.typography.labelSmall,
            color = statusColor,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
          )
        }
      }

      Text(
        text = sms.body,
        style = MaterialTheme.typography.bodyMedium,
        maxLines = 2,
        overflow = TextOverflow.Ellipsis,
      )

      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        if (sms.targetPhone.isNotBlank()) {
          val dest =
            if (sms.targetPhone.all { it.isDigit() }) PhoneUtils.formatDisplay(sms.targetPhone)
            else sms.targetPhone
          Text(
            text = "→ ${sms.targetName} ($dest)",
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.primary,
            modifier = Modifier.weight(1f),
          )
        } else {
          Spacer(modifier = Modifier.weight(1f))
        }
        FilledTonalButton(
          onClick = onForwardNow,
          modifier = Modifier.heightIn(min = 48.dp),
        ) {
          Icon(
            imageVector = Icons.AutoMirrored.Rounded.Send,
            contentDescription = null,
            modifier = Modifier.size(14.dp),
          )
          Spacer(modifier = Modifier.width(4.dp))
          Text(strings.forwardSmsNowBtn, style = MaterialTheme.typography.labelSmall)
        }
      }
    }
  }
}

@Composable
private fun DashboardSchedulePreviewCard(
  schedule: ScheduledMessageEntity,
  uiState: MainUiState,
  onSendNow: () -> Unit,
) {
  val strings = uiState.strings
  val formatter = remember { SimpleDateFormat("dd MMM, hh:mm a", Locale.getDefault()) }

  ElevatedCard(shape = MaterialTheme.shapes.medium, modifier = Modifier.fillMaxWidth()) {
    Row(
      modifier = Modifier.fillMaxWidth().padding(14.dp),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
      Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
        Text(
          text = schedule.recipientName,
          style = MaterialTheme.typography.titleSmall,
          maxLines = 1,
          overflow = TextOverflow.Ellipsis,
        )
        Text(
          text = schedule.messageText,
          style = MaterialTheme.typography.bodySmall,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
          maxLines = 1,
          overflow = TextOverflow.Ellipsis,
        )
        Text(
          text = formatter.format(Date(schedule.scheduledTimeMillis)),
          style = MaterialTheme.typography.labelSmall,
          color = MaterialTheme.colorScheme.primary,
        )
      }

      FilledTonalButton(
        onClick = onSendNow,
        modifier = Modifier.heightIn(min = 48.dp),
      ) {
        Text(strings.sendNow, style = MaterialTheme.typography.labelSmall)
      }
    }
  }
}
