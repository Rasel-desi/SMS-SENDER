package com.example.ui.screens

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.ExtensionProfileEntity
import com.example.data.IncomingSmsEntity
import com.example.data.ScheduledMessageEntity
import com.example.data.SmsForwardRuleEntity
import com.example.ui.MainUiState
import com.example.ui.ScheduleFilter
import com.example.ui.theme.AppSelectionStyles

@Composable
fun AutomationHubScreen(
  uiState: MainUiState,
  selectedMode: Int, // 0 = SMS (Inbox & Rules), 1 = Schedules, 2 = Extension Profiles
  onSelectMode: (Int) -> Unit,
  smsSubTab: Int,
  onSelectSmsSubTab: (Int) -> Unit,
  onGrantSmsPermission: () -> Unit,
  onRefreshInbox: () -> Unit,
  onClearInbox: () -> Unit = {},
  onForwardIncomingSms: (IncomingSmsEntity) -> Unit,
  onToggleRule: (SmsForwardRuleEntity, Boolean) -> Unit,
  onTestRule: (SmsForwardRuleEntity) -> Unit,
  onEditRule: (SmsForwardRuleEntity) -> Unit,
  onDeleteRule: (SmsForwardRuleEntity) -> Unit,
  onCreateNewRule: () -> Unit,
  onSelectScheduleFilter: (ScheduleFilter) -> Unit,
  onOpenSettings: () -> Unit,
  onToggleSchedule: (ScheduledMessageEntity, Boolean) -> Unit,
  onSendNow: (ScheduledMessageEntity) -> Unit,
  onEditSchedule: (ScheduledMessageEntity) -> Unit,
  onDeleteSchedule: (ScheduledMessageEntity) -> Unit,
  onCreateNewSchedule: () -> Unit,
  onSaveDefaultExtensionUrl: (String) -> Unit = {},
  onOpenWebhookConfig: () -> Unit = {},
  onToggleExtensionProfile: (ExtensionProfileEntity, Boolean) -> Unit = { _, _ -> },
  onTestExtensionProfileOtp: (ExtensionProfileEntity) -> Unit = {},
  onEditExtensionProfile: (ExtensionProfileEntity) -> Unit = {},
  onDeleteExtensionProfile: (ExtensionProfileEntity) -> Unit = {},
  onCreateNewExtensionProfile: () -> Unit = {},
  onToggleMonitorSim1: (Boolean) -> Unit = {},
  onToggleMonitorSim2: (Boolean) -> Unit = {},
  onToggleMonitorWhatsApp: (Boolean) -> Unit = {},
  onToggleWebhookAutoRetry: (Boolean) -> Unit = {},
  onRequestSimPermission: () -> Unit = {},
  onRequestNotificationAccess: () -> Unit = {},
  modifier: Modifier = Modifier,
) {
  val strings = uiState.strings

  Column(
    modifier = modifier.fillMaxSize(),
    horizontalAlignment = Alignment.CenterHorizontally,
  ) {
    SingleChoiceSegmentedButtonRow(
      modifier =
        Modifier.widthIn(max = 720.dp)
          .fillMaxWidth()
          .padding(horizontal = 16.dp, vertical = 8.dp),
    ) {
      SegmentedButton(
        selected = selectedMode == 0,
        onClick = { onSelectMode(0) },
        shape = SegmentedButtonDefaults.itemShape(index = 0, count = 3),
        colors = AppSelectionStyles.segmentedButtonColors(),
        modifier = Modifier.testTag("automate_tab_sms"),
      ) {
        Text(
          text = strings.tabSmsForward,
          fontWeight = if (selectedMode == 0) FontWeight.Bold else FontWeight.Medium,
          maxLines = 1,
          overflow = TextOverflow.Ellipsis,
        )
      }
      SegmentedButton(
        selected = selectedMode == 2,
        onClick = { onSelectMode(2) },
        shape = SegmentedButtonDefaults.itemShape(index = 1, count = 3),
        colors = AppSelectionStyles.segmentedButtonColors(),
        modifier = Modifier.testTag("automate_tab_profiles"),
      ) {
        Text(
          text = "${strings.tabExtensionProfiles} (${uiState.extensionProfiles.size})",
          fontWeight = if (selectedMode == 2) FontWeight.Bold else FontWeight.Medium,
          maxLines = 1,
          overflow = TextOverflow.Ellipsis,
        )
      }
      SegmentedButton(
        selected = selectedMode == 1,
        onClick = { onSelectMode(1) },
        shape = SegmentedButtonDefaults.itemShape(index = 2, count = 3),
        colors = AppSelectionStyles.segmentedButtonColors(),
        modifier = Modifier.testTag("automate_tab_schedules"),
      ) {
        Text(
          text = "${strings.tabSchedules} (${uiState.schedules.size})",
          fontWeight = if (selectedMode == 1) FontWeight.Bold else FontWeight.Medium,
          maxLines = 1,
          overflow = TextOverflow.Ellipsis,
        )
      }
    }

    when (selectedMode) {
      0 -> {
        SmsForwardScreen(
          uiState = uiState,
          selectedSubTab = smsSubTab,
          onSelectSubTab = onSelectSmsSubTab,
          onGrantSmsPermission = onGrantSmsPermission,
          onRefreshInbox = onRefreshInbox,
          onClearInbox = onClearInbox,
          onForwardIncomingSms = onForwardIncomingSms,
          onToggleRule = onToggleRule,
          onTestRule = onTestRule,
          onEditRule = onEditRule,
          onDeleteRule = onDeleteRule,
          onCreateNewRule = onCreateNewRule,
          onToggleMonitorSim1 = onToggleMonitorSim1,
          onToggleMonitorSim2 = onToggleMonitorSim2,
          onToggleMonitorWhatsApp = onToggleMonitorWhatsApp,
          onToggleWebhookAutoRetry = onToggleWebhookAutoRetry,
          onRequestSimPermission = onRequestSimPermission,
          onRequestNotificationAccess = onRequestNotificationAccess,
          modifier = Modifier.weight(1f),
        )
      }
      2 -> {
        ExtensionProfilesScreen(
          uiState = uiState,
          onSaveDefaultServerUrl = onSaveDefaultExtensionUrl,
          onOpenWebhookConfig = onOpenWebhookConfig,
          onToggleProfile = onToggleExtensionProfile,
          onTestProfileOtp = onTestExtensionProfileOtp,
          onEditProfile = onEditExtensionProfile,
          onDeleteProfile = onDeleteExtensionProfile,
          onCreateNewProfile = onCreateNewExtensionProfile,
          modifier = Modifier.weight(1f),
        )
      }
      else -> {
        SchedulesScreen(
          uiState = uiState,
          onSelectFilter = onSelectScheduleFilter,
          onOpenSetup = onOpenSettings,
          onToggleSchedule = onToggleSchedule,
          onSendNow = onSendNow,
          onEditSchedule = onEditSchedule,
          onDeleteSchedule = onDeleteSchedule,
          onCreateNew = onCreateNewSchedule,
          modifier = Modifier.weight(1f),
        )
      }
    }
  }
}
