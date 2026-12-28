package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.ui.draw.clip
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.automation.PlayInAppUpdateUiState
import com.example.data.AppThemeMode
import com.example.data.AppUpdateState
import com.example.data.IncomingSmsEntity
import com.example.data.ScheduledMessageEntity
import com.example.ui.MainUiState
import com.example.ui.components.DashboardPlayUpdateBanner
import com.example.ui.components.DashboardReadinessInspect
import com.example.ui.components.DashboardUpdateAvailableBanner
import com.example.ui.components.DualBentoFeatureRow
import com.example.ui.components.ModernBentoMetricCard
import com.example.ui.components.ModernCommandHeroCard
import com.example.ui.components.ModernExtensionRouterBentoCard
import com.example.ui.components.ModernQuickActionTile
import com.example.ui.components.ModernScheduleTimelineCard
import com.example.ui.components.ModernSmsTimelineCard
import com.example.ui.theme.AppIcons
import com.example.ui.theme.StatusSuccess

@Composable
fun DashboardScreen(
  uiState: MainUiState,
  onNavigateSchedules: () -> Unit,
  onNavigateSms: () -> Unit,
  onNavigateSmsRules: () -> Unit,
  onNavigateExtensionProfiles: () -> Unit,
  onNavigateLogs: () -> Unit,
  onNavigateContacts: () -> Unit,
  onNavigateSettings: () -> Unit,
  onNavigateWebhookSettings: () -> Unit = {},
  onNewSchedule: () -> Unit,
  onNewSmsRule: () -> Unit,
  onNewExtensionProfile: () -> Unit,
  onAddAccount: () -> Unit,
  onSendScheduleNow: (ScheduledMessageEntity) -> Unit,
  onForwardSmsNow: (IncomingSmsEntity) -> Unit,
  playUpdateState: PlayInAppUpdateUiState = PlayInAppUpdateUiState.Idle,
  onStartPlayUpdate: () -> Unit = {},
  onCompletePlayUpdate: () -> Unit = {},
  onOpenUpdateCenter: () -> Unit = {},
  onOpenQuickTestSend: () -> Unit = {},
  onOpenDemoTest: () -> Unit = {},
  accountDisplayName: String = "",
  modifier: Modifier = Modifier,
) {
  val strings = uiState.strings
  val readiness = uiState.readiness
  val isDark = uiState.themeMode == AppThemeMode.DARK
  val recentSms = remember(uiState.incomingSmsList) { uiState.incomingSmsList.take(3) }
  val activeSchedules =
    remember(uiState.schedules) { uiState.schedules.filter { it.isEnabled }.take(3) }
  val activeProfiles =
    remember(uiState.extensionProfiles) { uiState.extensionProfiles.filter { it.isEnabled } }

  var inspectedStatus by remember { mutableStateOf<DashboardReadinessInspect?>(null) }

  Box(modifier = modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
    LazyColumn(
      modifier = Modifier.fillMaxSize().widthIn(max = 720.dp),
      contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 10.dp, bottom = 96.dp),
      verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
      item {
        ModernCommandHeroCard(
          uiState = uiState,
          onOpenSetup = onNavigateSettings,
          onInspectStatus = { inspectedStatus = it },
          accountDisplayName = accountDisplayName,
        )
      }

      val hasPlayBanner =
        playUpdateState is PlayInAppUpdateUiState.Available ||
          playUpdateState is PlayInAppUpdateUiState.Downloading ||
          playUpdateState is PlayInAppUpdateUiState.Downloaded ||
          playUpdateState is PlayInAppUpdateUiState.Installing
      if (hasPlayBanner) {
        item {
          DashboardPlayUpdateBanner(
            strings = strings,
            playUpdateState = playUpdateState,
            onStartPlayUpdate = onStartPlayUpdate,
            onCompletePlayUpdate = onCompletePlayUpdate,
          )
        }
      }

      val availableUpdate = (uiState.appUpdateState as? AppUpdateState.UpdateAvailable)?.info
      if (availableUpdate != null && !hasPlayBanner) {
        item {
          DashboardUpdateAvailableBanner(
            strings = strings,
            updateInfo = availableUpdate,
            onUpdateNow = onOpenUpdateCenter,
          )
        }
      }

      // Bento Row: Quick Live Test Send + Automation Demo Test side-by-side
      item {
        DualBentoFeatureRow(
          uiState = uiState,
          onOpenQuickTestSend = onOpenQuickTestSend,
          onOpenDemoTest = onOpenDemoTest,
        )
      }

      // Multi-Profile OTP Router Bento Card
      item {
        ModernExtensionRouterBentoCard(
          uiState = uiState,
          activeProfilesCount = activeProfiles.size,
          previewProfiles = activeProfiles.take(3),
          onOpenProfiles = onNavigateExtensionProfiles,
          onAddProfile = onNewExtensionProfile,
        )
      }

      // Dedicated HTTP POST Webhook Settings Entry Card
      item {
        Surface(
          shape = RoundedCornerShape(22.dp),
          color = MaterialTheme.colorScheme.surface,
          shadowElevation = if (isDark) 2.dp else 4.dp,
          border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
          modifier =
            Modifier.fillMaxWidth()
              .clip(RoundedCornerShape(22.dp))
              .clickable(onClick = onNavigateWebhookSettings)
              .testTag("dash_open_webhook_settings_card"),
        ) {
          Row(
            modifier = Modifier.fillMaxWidth().padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
          ) {
            Box(
              modifier =
                Modifier.size(44.dp)
                  .clip(RoundedCornerShape(13.dp))
                  .background(MaterialTheme.colorScheme.secondaryContainer),
              contentAlignment = Alignment.Center,
            ) {
              Icon(
                imageVector = AppIcons.Public,
                contentDescription = strings.webhookScreenTitle,
                tint = MaterialTheme.colorScheme.secondary,
                modifier = Modifier.size(22.dp),
              )
            }
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
              Text(
                text = strings.webhookScreenTitle,
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface,
              )
              Text(
                text =
                  String.format(
                    strings.webhookEndpointsCountFormat,
                    uiState.activeWebhookEndpointCount,
                    uiState.webhookEndpoints.size,
                  ),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
              )
            }
            FilledTonalButton(
              onClick = onNavigateWebhookSettings,
              modifier = Modifier.heightIn(min = 48.dp).testTag("dash_open_webhook_settings_btn"),
            ) {
              Text(strings.webhookMethodPostBadge, fontWeight = FontWeight.Bold)
            }
          }
        }
      }

      // 2x2 Bento KPI Telemetry Grid
      item {
        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
          ) {
            ModernBentoMetricCard(
              icon = AppIcons.Sms,
              value = uiState.incomingSmsList.size.toString(),
              label = strings.incomingSmsCountLabel,
              accent = MaterialTheme.colorScheme.primary,
              isDark = isDark,
              onClick = onNavigateSms,
              testTag = "dash_metric_sms",
              modifier = Modifier.weight(1f),
            )
            ModernBentoMetricCard(
              icon = AppIcons.ScheduleSend,
              value = uiState.activeRuleCount.toString(),
              label = strings.activeRulesLabel,
              accent = MaterialTheme.colorScheme.secondary,
              isDark = isDark,
              onClick = onNavigateSmsRules,
              testTag = "dash_metric_rules",
              modifier = Modifier.weight(1f),
            )
          }

          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
          ) {
            ModernBentoMetricCard(
              icon = AppIcons.History,
              value = uiState.logs.size.toString(),
              label = strings.totalLogsLabel,
              accent = StatusSuccess,
              isDark = isDark,
              onClick = onNavigateLogs,
              testTag = "dash_metric_logs",
              modifier = Modifier.weight(1f),
            )
            ModernBentoMetricCard(
              icon = AppIcons.Group,
              value = uiState.recipients.size.toString(),
              label = strings.tabContacts,
              accent = MaterialTheme.colorScheme.tertiary,
              isDark = isDark,
              onClick = onNavigateContacts,
              testTag = "dash_metric_contacts",
              modifier = Modifier.weight(1f),
            )
          }
        }
      }

      // Quick Actions Bento Dock
      item {
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
          Text(
            text = strings.quickActionsTitle,
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onBackground,
          )
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
          ) {
            ModernQuickActionTile(
              icon = Icons.Rounded.Add,
              label = strings.newScheduleShort,
              tint = MaterialTheme.colorScheme.primary,
              containerColor = MaterialTheme.colorScheme.primaryContainer,
              isDark = isDark,
              onClick = onNewSchedule,
              testTag = "dash_action_new_schedule",
              modifier = Modifier.weight(1f),
            )
            ModernQuickActionTile(
              icon = AppIcons.ForwardToInbox,
              label = strings.newSmsRuleShort,
              tint = MaterialTheme.colorScheme.secondary,
              containerColor = MaterialTheme.colorScheme.secondaryContainer,
              isDark = isDark,
              onClick = onNewSmsRule,
              testTag = "dash_action_new_sms_rule",
              modifier = Modifier.weight(1f),
            )
          }
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
          ) {
            ModernQuickActionTile(
              icon = AppIcons.Public,
              label = strings.newProfileShort,
              tint = StatusSuccess,
              containerColor = StatusSuccess.copy(alpha = 0.16f),
              isDark = isDark,
              onClick = onNewExtensionProfile,
              testTag = "dash_action_new_profile",
              modifier = Modifier.weight(1f),
            )
            ModernQuickActionTile(
              icon = AppIcons.PersonAdd,
              label = strings.addAccountShort,
              tint = MaterialTheme.colorScheme.tertiary,
              containerColor = MaterialTheme.colorScheme.tertiaryContainer,
              isDark = isDark,
              onClick = onAddAccount,
              testTag = "dash_action_add_account",
              modifier = Modifier.weight(1f),
            )
          }
        }
      }

      // Recent Incoming SMS Section
      item {
        DashboardSectionHeader(
          title = strings.recentIncomingSmsTitle,
          actionLabel = strings.viewAll,
          onAction = onNavigateSms,
          testTag = "dash_view_all_sms",
        )
      }

      if (recentSms.isEmpty()) {
        item {
          Surface(
            shape = RoundedCornerShape(20.dp),
            color = MaterialTheme.colorScheme.surface,
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
            modifier = Modifier.fillMaxWidth(),
          ) {
            Row(
              modifier = Modifier.fillMaxWidth().padding(16.dp),
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
              Icon(
                imageVector = AppIcons.Sms,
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
                  Text(strings.setupNow, fontWeight = FontWeight.Bold)
                }
              }
            }
          }
        }
      } else {
        items(recentSms.size, key = { "dash_sms_${recentSms[it].id}" }) { index ->
          val sms = recentSms[index]
          ModernSmsTimelineCard(
            sms = sms,
            uiState = uiState,
            onForwardNow = { onForwardSmsNow(sms) },
          )
        }
      }

      // Upcoming Schedules Section
      item {
        DashboardSectionHeader(
          title = strings.upcomingSchedulesTitle,
          actionLabel = strings.viewAll,
          onAction = onNavigateSchedules,
          testTag = "dash_view_all_schedules",
        )
      }

      if (activeSchedules.isEmpty()) {
        item {
          Surface(
            shape = RoundedCornerShape(20.dp),
            color = MaterialTheme.colorScheme.surface,
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
            modifier = Modifier.fillMaxWidth(),
          ) {
            Row(
              modifier = Modifier.fillMaxWidth().padding(16.dp),
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
              Icon(
                imageVector = AppIcons.ScheduleSend,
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
                Text(strings.newScheduleShort, fontWeight = FontWeight.Bold)
              }
            }
          }
        }
      } else {
        items(activeSchedules.size, key = { "dash_sched_${activeSchedules[it].id}" }) { index ->
          val sched = activeSchedules[index]
          ModernScheduleTimelineCard(
            schedule = sched,
            uiState = uiState,
            onSendNow = { onSendScheduleNow(sched) },
          )
        }
      }
    }
  }

  inspectedStatus?.let { info ->
    val (title, desc, isOk) =
      when (info) {
        DashboardReadinessInspect.AUTO_SEND ->
          Triple(
            strings.dashStatusAutoSendLabel,
            strings.dashStatusAutoSendDesc,
            readiness.isAccessibilityEnabled,
          )
        DashboardReadinessInspect.SMS ->
          Triple(
            strings.dashStatusSmsLabel,
            strings.dashStatusSmsDesc,
            readiness.hasIncomingSmsPermissions,
          )
        DashboardReadinessInspect.WHATSAPP ->
          Triple(
            strings.dashStatusWhatsAppLabel,
            strings.dashStatusWhatsAppDesc,
            readiness.hasAnyWhatsApp,
          )
      }
    val statusBadge = if (isOk) strings.statusOnShort else strings.statusOffShort
    AlertDialog(
      onDismissRequest = { inspectedStatus = null },
      icon = {
        Icon(
          imageVector = if (isOk) Icons.Rounded.CheckCircle else Icons.Rounded.Info,
          contentDescription = null,
          tint = if (isOk) StatusSuccess else MaterialTheme.colorScheme.primary,
        )
      },
      title = { Text("$title • $statusBadge") },
      text = { Text(desc, style = MaterialTheme.typography.bodyMedium) },
      confirmButton = {
        TextButton(
          onClick = {
            inspectedStatus = null
            onNavigateSettings()
          },
          modifier = Modifier.testTag("dash_status_dialog_settings_btn"),
        ) {
          Text(strings.extOpenSettingsBtn)
        }
      },
      dismissButton = {
        TextButton(
          onClick = { inspectedStatus = null },
          modifier = Modifier.testTag("dash_status_dialog_ok_btn"),
        ) {
          Text(strings.confirmOk)
        }
      },
    )
  }
}

@Composable
private fun DashboardSectionHeader(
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
    Text(
      text = title,
      style = MaterialTheme.typography.titleMedium,
      fontWeight = FontWeight.Bold,
      color = MaterialTheme.colorScheme.onBackground,
    )
    TextButton(onClick = onAction, modifier = Modifier.testTag(testTag)) {
      Text(actionLabel, fontWeight = FontWeight.Bold)
    }
  }
}
