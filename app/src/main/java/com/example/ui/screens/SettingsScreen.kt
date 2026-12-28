package com.example.ui.screens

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
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Notifications
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.Warning
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.BuildConfig
import com.example.automation.PlayInAppUpdateUiState
import com.example.data.AppLanguage
import com.example.data.AppUpdateInfo
import com.example.data.DeveloperInfo
import com.example.data.ForwardChannel
import com.example.data.LocalAccountSession
import com.example.data.WhatsAppBackgroundConfig
import com.example.firebase.CloudSyncUiState
import com.example.ui.MainUiState
import com.example.ui.components.AppUpdateCard
import com.example.ui.components.CloudSyncCard
import com.example.ui.components.DemoAccountCard
import com.example.ui.components.DeveloperDetailsCard
import com.example.ui.components.LocalEmailAccountCard
import com.example.ui.components.WhatsAppBackgroundCard
import com.example.ui.theme.AppIcons
import com.example.ui.theme.AppSelectionStyles
import com.example.ui.theme.StatusError
import com.example.ui.theme.StatusSuccess
import com.example.ui.theme.StatusWarning

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun SettingsScreen(
  uiState: MainUiState,
  onRequestAccessibilitySetup: () -> Unit,
  onRequestExactAlarmSetup: () -> Unit,
  onRequestNotificationPermission: () -> Unit,
  onRequestNotificationAccess: () -> Unit = {},
  onRequestSmsPermission: () -> Unit,
  onRequestSimPermission: () -> Unit = onRequestSmsPermission,
  onOpenAppInfo: () -> Unit = {},
  onToggleAutoReturn: (Boolean) -> Unit,
  onToggleMonitorSim1: (Boolean) -> Unit = {},
  onToggleMonitorSim2: (Boolean) -> Unit = {},
  onToggleMonitorWhatsApp: (Boolean) -> Unit = {},
  onToggleWebhookAutoRetry: (Boolean) -> Unit = {},
  onOpenWebhookConfig: () -> Unit = {},
  onSaveWhatsAppBackgroundConfig: (WhatsAppBackgroundConfig) -> Unit = {},
  onTestWhatsAppBackground: (WhatsAppBackgroundConfig, String, String) -> Unit = { _, _, _ -> },
  onDismissWhatsAppBgTest: () -> Unit = {},
  onSelectCountryCode: (String) -> Unit = {},
  onSelectLanguage: (AppLanguage) -> Unit,
  playUpdateState: PlayInAppUpdateUiState = PlayInAppUpdateUiState.Idle,
  onCheckForAppUpdate: () -> Unit = {},
  onStartPlayUpdate: () -> Unit = {},
  onCompletePlayUpdate: () -> Unit = {},
  onSaveUpdateCheckUrl: (String) -> Unit = {},
  onToggleAutoCheckUpdates: (Boolean) -> Unit = {},
  onOpenAppUpdateLink: (AppUpdateInfo) -> Unit = {},
  onSaveDeveloperInfo: (DeveloperInfo) -> Unit = {},
  cloudSyncState: CloudSyncUiState? = null,
  localAccountSession: LocalAccountSession = LocalAccountSession(),
  demoSessionEmail: String = "",
  onConnectGoogleAccount: () -> Unit = {},
  onBackupToCloud: () -> Unit = {},
  onRestoreFromCloud: () -> Unit = {},
  onSignOut: () -> Unit = {},
  modifier: Modifier = Modifier,
) {
  val strings = uiState.strings
  val readiness = uiState.readiness
  val setupChecks =
    listOf(
      readiness.hasIncomingSmsPermissions,
      readiness.hasPhoneStatePermission,
      readiness.hasNotificationListenerAccess,
      readiness.isAccessibilityEnabled,
      readiness.canScheduleExactAlarms,
      readiness.hasNotificationPermission,
    )
  val readyCount = setupChecks.count { it }

  Box(modifier = modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
    LazyColumn(
      modifier = Modifier.fillMaxSize().widthIn(max = 720.dp),
      contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 96.dp),
      verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
      item {
        Text(
          text = strings.settingsTitle,
          style = MaterialTheme.typography.titleLarge,
        )
      }

      item {
        WhatsAppBackgroundCard(
          strings = strings,
          config = uiState.whatsAppBackgroundConfig,
          testState = uiState.whatsAppBgTestState,
          onSaveConfig = onSaveWhatsAppBackgroundConfig,
          onTestSend = onTestWhatsAppBackground,
          onDismissTestState = onDismissWhatsAppBgTest,
        )
      }

      if (cloudSyncState != null) {
        item {
          CloudSyncCard(
            strings = strings,
            cloudState = cloudSyncState,
            onBackupToCloud = onBackupToCloud,
            onRestoreFromCloud = onRestoreFromCloud,
            onSignOut = onSignOut,
          )
        }
      } else if (localAccountSession.isSignedIn) {
        item {
          LocalEmailAccountCard(
            strings = strings,
            displayName = localAccountSession.displayName,
            email = localAccountSession.email,
            onConnectGoogle = onConnectGoogleAccount,
            onSignOut = onSignOut,
          )
        }
      } else if (demoSessionEmail.isNotBlank()) {
        item {
          DemoAccountCard(
            strings = strings,
            demoEmail = demoSessionEmail,
            onConnectGoogle = onConnectGoogleAccount,
            onSignOut = onSignOut,
          )
        }
      }

      item {
        ElevatedCard(
          shape = MaterialTheme.shapes.medium,
          modifier = Modifier.fillMaxWidth().testTag("settings_readiness_progress_card"),
        ) {
          Column(
            modifier = Modifier.fillMaxWidth().padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
          ) {
            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.SpaceBetween,
              verticalAlignment = Alignment.CenterVertically,
            ) {
              Text(
                text = String.format(strings.setupProgressFormat, readyCount, setupChecks.size),
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.SemiBold,
              )
              if (readyCount == setupChecks.size) {
                Surface(
                  shape = MaterialTheme.shapes.small,
                  color = StatusSuccess.copy(alpha = 0.14f),
                ) {
                  Text(
                    text = strings.setupAllReadyBadge,
                    style = MaterialTheme.typography.labelSmall,
                    color = StatusSuccess,
                    fontWeight = FontWeight.SemiBold,
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                  )
                }
              }
            }
            LinearProgressIndicator(
              progress = { readyCount.toFloat() / setupChecks.size.toFloat() },
              strokeCap = StrokeCap.Round,
              modifier = Modifier.fillMaxWidth().height(8.dp),
            )
          }
        }
      }

      if (
        !readiness.hasIncomingSmsPermissions ||
          !readiness.isAccessibilityEnabled ||
          !readiness.hasNotificationListenerAccess
      ) {
        item {
          ElevatedCard(
            shape = MaterialTheme.shapes.medium,
            modifier = Modifier.fillMaxWidth().testTag("settings_restricted_help_card"),
          ) {
            Column(
              modifier = Modifier.fillMaxWidth().padding(14.dp),
              verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
              Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
              ) {
                Icon(
                  imageVector = Icons.Rounded.Settings,
                  contentDescription = null,
                  tint = MaterialTheme.colorScheme.primary,
                )
                Text(
                  text = strings.restrictedSettingsTitle,
                  style = MaterialTheme.typography.titleSmall,
                  fontWeight = FontWeight.SemiBold,
                )
              }
              Text(
                text = strings.restrictedSettingsGuide,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
              )
              OutlinedButton(
                onClick = onOpenAppInfo,
                modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp).testTag("settings_open_app_info_btn"),
              ) {
                Text(strings.openAppInfoBtn)
              }
            }
          }
        }
      }

      item {
        PermissionCheckCard(
          icon = AppIcons.Sms,
          title = strings.smsReceiveTitle,
          description =
            if (readiness.hasIncomingSmsPermissions) strings.smsReceiveGrantedDesc
            else strings.smsReceiveDeniedDesc,
          isOk = readiness.hasIncomingSmsPermissions,
          actionLabel =
            if (readiness.hasIncomingSmsPermissions) null else strings.grantSmsPermissionBtn,
          onAction = onRequestSmsPermission,
          testTag = "setup_sms_permission_btn",
        )
      }

      item {
        val detectedCarriers =
          listOfNotNull(
            listOfNotNull(
              readiness.sim1CarrierName.takeIf { it.isNotBlank() },
              readiness.sim1PhoneNumber.takeIf { it.isNotBlank() },
            ).takeIf { it.isNotEmpty() }?.joinToString(" • ")?.let { "${strings.simSlot1}: $it" },
            listOfNotNull(
              readiness.sim2CarrierName.takeIf { it.isNotBlank() },
              readiness.sim2PhoneNumber.takeIf { it.isNotBlank() },
            ).takeIf { it.isNotEmpty() }?.joinToString(" • ")?.let { "${strings.simSlot2}: $it" },
          ).joinToString(" | ")
        PermissionCheckCard(
          icon = AppIcons.SimCard,
          title = strings.simPermissionTitle,
          description =
            if (readiness.hasPhoneStatePermission) {
              if (detectedCarriers.isNotBlank()) "${strings.simPermissionGrantedDesc} ($detectedCarriers)"
              else strings.simPermissionGrantedDesc
            } else {
              strings.simPermissionDeniedDesc
            },
          isOk = readiness.hasPhoneStatePermission,
          actionLabel =
            if (readiness.hasPhoneStatePermission) null else strings.grantDualSimPermissionBtn,
          onAction = onRequestSimPermission,
          testTag = "setup_sim_permission_btn",
        )
      }

      item {
        PermissionCheckCard(
          icon = Icons.Rounded.Notifications,
          title = strings.notificationListenerTitle,
          description =
            if (readiness.hasNotificationListenerAccess) strings.notificationListenerGrantedDesc
            else strings.notificationListenerDeniedDesc,
          isOk = readiness.hasNotificationListenerAccess,
          actionLabel =
            if (readiness.hasNotificationListenerAccess) strings.openSettingsBtn
            else strings.grantNotificationListenerBtn,
          onAction = onRequestNotificationAccess,
          testTag = "setup_notification_listener_btn",
        )
      }

      item {
        PermissionCheckCard(
          icon = AppIcons.AccessibilityNew,
          title = strings.accessibilityTitle,
          description =
            if (readiness.isAccessibilityEnabled) strings.accessibilityEnabledDesc
            else strings.accessibilityDisabledDesc,
          isOk = readiness.isAccessibilityEnabled,
          actionLabel =
            if (readiness.isAccessibilityEnabled) strings.openSettingsBtn
            else strings.enableAccessibilityBtn,
          onAction = onRequestAccessibilitySetup,
          testTag = "setup_accessibility_btn",
        )
      }

      item {
        PermissionCheckCard(
          icon = AppIcons.Schedule,
          title = strings.exactAlarmTitle,
          description =
            if (readiness.canScheduleExactAlarms) strings.exactAlarmGrantedDesc
            else strings.exactAlarmDeniedDesc,
          isOk = readiness.canScheduleExactAlarms,
          actionLabel = if (readiness.canScheduleExactAlarms) null else strings.allowExactAlarmBtn,
          onAction = onRequestExactAlarmSetup,
          testTag = "setup_exact_alarm_btn",
        )
      }

      item {
        PermissionCheckCard(
          icon = Icons.Rounded.Notifications,
          title = strings.notificationsTitle,
          description =
            if (readiness.hasNotificationPermission) strings.notificationsGrantedDesc
            else strings.notificationsDeniedDesc,
          isOk = readiness.hasNotificationPermission,
          actionLabel =
            if (readiness.hasNotificationPermission) null else strings.allowNotificationsBtn,
          onAction = onRequestNotificationPermission,
          testTag = "setup_notification_btn",
        )
      }

      item {
        ElevatedCard(shape = MaterialTheme.shapes.medium, modifier = Modifier.fillMaxWidth()) {
          Column(
            modifier = Modifier.fillMaxWidth().padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
          ) {
            Row(
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
              Icon(
                imageVector = AppIcons.PhoneAndroid,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
              )
              Text(
                text = strings.installedAppsSectionTitle,
                style = MaterialTheme.typography.titleSmall,
              )
            }
            FlowRow(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.spacedBy(8.dp),
              verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
              ForwardChannel.entries.forEach { channel ->
                val isReady = readiness.isChannelReady(channel)
                val badgeColor = if (isReady) StatusSuccess else MaterialTheme.colorScheme.onSurfaceVariant
                Surface(
                  shape = MaterialTheme.shapes.small,
                  color =
                    if (isReady) StatusSuccess.copy(alpha = 0.14f)
                    else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                ) {
                  Row(
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(5.dp),
                  ) {
                    Icon(
                      imageVector =
                        if (isReady) Icons.Rounded.CheckCircle else Icons.Rounded.Warning,
                      contentDescription = null,
                      tint = badgeColor,
                      modifier = Modifier.size(14.dp),
                    )
                    Text(
                      text = strings.forwardChannelLabel(channel),
                      style = MaterialTheme.typography.labelMedium,
                      color = badgeColor,
                    )
                  }
                }
              }
            }
          }
        }
      }

      item {
        Text(
          text = strings.simMonitoringSectionTitle,
          style = MaterialTheme.typography.titleMedium,
          modifier = Modifier.padding(top = 4.dp),
        )
      }

      item {
        SimMonitoringSettingsCard(
          uiState = uiState,
          onToggleMonitorSim1 = onToggleMonitorSim1,
          onToggleMonitorSim2 = onToggleMonitorSim2,
          onToggleMonitorWhatsApp = onToggleMonitorWhatsApp,
          onRequestSimPermission = onRequestSimPermission,
        )
      }

      item {
        Text(
          text = strings.preferencesSectionTitle,
          style = MaterialTheme.typography.titleMedium,
          modifier = Modifier.padding(top = 4.dp),
        )
      }

      item {
        ElevatedCard(shape = MaterialTheme.shapes.medium, modifier = Modifier.fillMaxWidth()) {
          Column(
            modifier = Modifier.fillMaxWidth().padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
          ) {
            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.SpaceBetween,
              verticalAlignment = Alignment.CenterVertically,
            ) {
              Column(modifier = Modifier.weight(1f).padding(end = 12.dp)) {
                Text(text = strings.autoReturnTitle, style = MaterialTheme.typography.titleSmall)
                Text(
                  text = strings.autoReturnDesc,
                  style = MaterialTheme.typography.bodySmall,
                  color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
              }
              Switch(
                checked = uiState.autoReturnAfterSend,
                onCheckedChange = onToggleAutoReturn,
                modifier = Modifier.testTag("auto_return_switch"),
              )
            }

            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))

            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
              SimMonitorToggleRow(
                title = strings.webhookAutoRetryTitle,
                description =
                  if (uiState.webhookAutoRetry) strings.webhookAutoRetryEnabledDesc
                  else strings.webhookAutoRetryDisabledDesc,
                checked = uiState.webhookAutoRetry,
                onCheckedChange = onToggleWebhookAutoRetry,
                switchTestTag = "webhook_auto_retry_switch",
              )
              if (uiState.pendingWebhookRetries.isNotEmpty()) {
                Surface(
                  shape = MaterialTheme.shapes.small,
                  color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.7f),
                  modifier = Modifier.testTag("settings_pending_webhook_badge"),
                ) {
                  Text(
                    text =
                      String.format(
                        strings.webhookPendingRetriesFormat,
                        uiState.pendingWebhookRetries.size,
                      ),
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSecondaryContainer,
                    fontWeight = FontWeight.SemiBold,
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                  )
                }
              }
              Row(
                modifier = Modifier.fillMaxWidth().padding(top = 4.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
              ) {
                Column(modifier = Modifier.weight(1f).padding(end = 10.dp)) {
                  Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                  ) {
                    Text(
                      text = strings.webhookScreenTitle,
                      style = MaterialTheme.typography.titleSmall,
                      fontWeight = FontWeight.Bold,
                    )
                    if (
                      uiState.webhookEndpoints.isNotEmpty() ||
                        uiState.webhookRequestConfig.hasCustomConfig
                    ) {
                      Surface(
                        shape = MaterialTheme.shapes.small,
                        color = StatusSuccess.copy(alpha = 0.14f),
                        modifier = Modifier.testTag("settings_webhook_api_active_badge"),
                      ) {
                        Text(
                          text =
                            if (uiState.webhookEndpoints.isNotEmpty()) {
                              String.format(
                                strings.webhookEndpointsCountFormat,
                                uiState.activeWebhookEndpointCount,
                                uiState.webhookEndpoints.size,
                              )
                            } else {
                              strings.webhookApiConfiguredBadge
                            },
                          style = MaterialTheme.typography.labelSmall,
                          color = StatusSuccess,
                          fontWeight = FontWeight.SemiBold,
                          modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                        )
                      }
                    }
                  }
                  Text(
                    text = strings.webhookScreenSubtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                  )
                }
                FilledTonalButton(
                  onClick = onOpenWebhookConfig,
                  modifier =
                    Modifier.heightIn(min = 48.dp).testTag("settings_open_webhook_config_btn"),
                ) {
                  Text(strings.webhookOpenSettingsBtn)
                }
              }
            }

            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))

            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
              Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp),
              ) {
                Icon(
                  imageVector = AppIcons.Public,
                  contentDescription = null,
                  tint = MaterialTheme.colorScheme.primary,
                  modifier = Modifier.size(18.dp),
                )
                Column {
                  Text(
                    text = strings.defaultCountryCodeTitle,
                    style = MaterialTheme.typography.titleSmall,
                  )
                  Text(
                    text = strings.defaultCountryCodeDesc,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                  )
                }
              }
              val countryOptions =
                listOf(
                  "880" to "+880 (BD)",
                  "91" to "+91 (IN)",
                  "1" to "+1 (US)",
                  "966" to "+966 (SA)",
                  "971" to "+971 (AE)",
                  "44" to "+44 (UK)",
                )
              FlowRow(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp),
              ) {
                countryOptions.forEach { (code, label) ->
                  val isSelected = uiState.defaultCountryCode == code
                  FilterChip(
                    selected = isSelected,
                    onClick = { onSelectCountryCode(code) },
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
                        text = label,
                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                      )
                    },
                    colors = AppSelectionStyles.filterChipColors(),
                    border = AppSelectionStyles.filterChipBorder(isSelected),
                    modifier = Modifier.testTag("country_code_chip_$code"),
                  )
                }
              }
            }

            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))

            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
              Text(text = strings.languageTitle, style = MaterialTheme.typography.titleSmall)
              SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                val options = listOf(AppLanguage.BENGALI to "বাংলা", AppLanguage.ENGLISH to "English")
                options.forEachIndexed { index, (lang, label) ->
                  val isSelected = uiState.language == lang
                  SegmentedButton(
                    selected = isSelected,
                    onClick = { onSelectLanguage(lang) },
                    shape = SegmentedButtonDefaults.itemShape(index = index, count = options.size),
                    colors = AppSelectionStyles.segmentedButtonColors(),
                    modifier = Modifier.testTag("lang_btn_${lang.name.lowercase()}"),
                  ) {
                    Text(
                      text = label,
                      fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                    )
                  }
                }
              }
            }
          }
        }
      }

      item {
        Text(
          text = strings.appUpdateSectionTitle,
          style = MaterialTheme.typography.titleMedium,
          modifier = Modifier.padding(top = 4.dp),
        )
      }

      item {
        AppUpdateCard(
          strings = strings,
          updateCheckUrl = uiState.updateCheckUrl,
          autoCheckUpdates = uiState.autoCheckUpdates,
          updateState = uiState.appUpdateState,
          playUpdateState = playUpdateState,
          onCheckForUpdate = onCheckForAppUpdate,
          onStartPlayUpdate = onStartPlayUpdate,
          onCompletePlayUpdate = onCompletePlayUpdate,
          onSaveUpdateUrl = onSaveUpdateCheckUrl,
          onToggleAutoCheck = onToggleAutoCheckUpdates,
          onOpenUpdateLink = onOpenAppUpdateLink,
        )
      }

      item {
        Text(
          text = strings.developerSectionTitle,
          style = MaterialTheme.typography.titleMedium,
          modifier = Modifier.padding(top = 4.dp),
        )
      }

      item {
        DeveloperDetailsCard(
          strings = strings,
          developerInfo = uiState.developerInfo,
          onSaveDeveloperInfo = onSaveDeveloperInfo,
        )
      }

      item {
        Text(
          text = "${strings.appTitle} • v${BuildConfig.VERSION_NAME} (${BuildConfig.VERSION_CODE})",
          style = MaterialTheme.typography.labelMedium,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
          textAlign = TextAlign.Center,
          modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp).testTag("settings_version_label"),
        )
      }
    }
  }
}

@Composable
private fun PermissionCheckCard(
  icon: ImageVector,
  title: String,
  description: String,
  isOk: Boolean,
  actionLabel: String?,
  onAction: () -> Unit,
  testTag: String,
) {
  ElevatedCard(shape = MaterialTheme.shapes.medium, modifier = Modifier.fillMaxWidth()) {
    Row(
      modifier = Modifier.fillMaxWidth().padding(14.dp),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
      Box(
        modifier =
          Modifier.size(42.dp)
            .clip(CircleShape)
            .background(
              if (isOk) StatusSuccess.copy(alpha = 0.14f) else StatusWarning.copy(alpha = 0.16f)
            ),
        contentAlignment = Alignment.Center,
      ) {
        Icon(
          imageVector = icon,
          contentDescription = null,
          tint = if (isOk) StatusSuccess else StatusWarning,
        )
      }

      Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
        Text(text = title, style = MaterialTheme.typography.titleSmall)
        Text(
          text = description,
          style = MaterialTheme.typography.bodySmall,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
      }

      if (actionLabel != null) {
        FilledTonalButton(
          onClick = onAction,
          modifier = Modifier.heightIn(min = 48.dp).testTag(testTag),
        ) {
          Text(actionLabel)
        }
      } else {
        Icon(
          imageVector = if (isOk) Icons.Rounded.CheckCircle else Icons.Rounded.Warning,
          contentDescription = null,
          tint = if (isOk) StatusSuccess else StatusError,
        )
      }
    }
  }
}

@Composable
private fun SimMonitoringSettingsCard(
  uiState: MainUiState,
  onToggleMonitorSim1: (Boolean) -> Unit,
  onToggleMonitorSim2: (Boolean) -> Unit,
  onToggleMonitorWhatsApp: (Boolean) -> Unit,
  onRequestSimPermission: () -> Unit,
) {
  val strings = uiState.strings
  val readiness = uiState.readiness

  ElevatedCard(
    shape = MaterialTheme.shapes.medium,
    modifier = Modifier.fillMaxWidth().testTag("sim_monitoring_settings_card"),
  ) {
    Column(
      modifier = Modifier.fillMaxWidth().padding(16.dp),
      verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
      Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp),
      ) {
        Box(
          modifier =
            Modifier.size(38.dp)
              .clip(CircleShape)
              .background(MaterialTheme.colorScheme.primaryContainer),
          contentAlignment = Alignment.Center,
        ) {
          Icon(
            imageVector = AppIcons.SimCard,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.primary,
            modifier = Modifier.size(20.dp),
          )
        }
        Column(modifier = Modifier.weight(1f)) {
          Text(
            text = strings.simMonitoringSectionTitle,
            style = MaterialTheme.typography.titleSmall,
            fontWeight = FontWeight.SemiBold,
          )
          Text(
            text = strings.simMonitoringSubtitle,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )
        }
      }

      HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))

      val sim1Label =
        if (readiness.sim1CarrierName.isNotBlank())
          "${strings.monitorSim1Title} (${readiness.sim1CarrierName})"
        else strings.monitorSim1Title
      SimMonitorToggleRow(
        title = sim1Label,
        phoneNumber = readiness.sim1PhoneNumber,
        description =
          if (uiState.monitorSim1) strings.monitorSim1EnabledDesc
          else strings.monitorSim1DisabledDesc,
        checked = uiState.monitorSim1,
        onCheckedChange = onToggleMonitorSim1,
        switchTestTag = "monitor_sim_1_switch",
        numberTestTag = "settings_sim1_number_text",
      )

      HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))

      val sim2Label =
        if (readiness.sim2CarrierName.isNotBlank())
          "${strings.monitorSim2Title} (${readiness.sim2CarrierName})"
        else strings.monitorSim2Title
      SimMonitorToggleRow(
        title = sim2Label,
        phoneNumber = readiness.sim2PhoneNumber,
        description =
          if (uiState.monitorSim2) strings.monitorSim2EnabledDesc
          else strings.monitorSim2DisabledDesc,
        checked = uiState.monitorSim2,
        onCheckedChange = onToggleMonitorSim2,
        switchTestTag = "monitor_sim_2_switch",
        numberTestTag = "settings_sim2_number_text",
      )

      HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))

      SimMonitorToggleRow(
        title = strings.monitorWhatsAppTitle,
        description =
          if (uiState.monitorWhatsApp) strings.monitorWhatsAppEnabledDesc
          else strings.monitorWhatsAppDisabledDesc,
        checked = uiState.monitorWhatsApp,
        onCheckedChange = onToggleMonitorWhatsApp,
        switchTestTag = "monitor_whatsapp_switch",
      )

      if (!uiState.monitorSim1 && !uiState.monitorSim2) {
        Surface(
          shape = MaterialTheme.shapes.small,
          color = StatusWarning.copy(alpha = 0.14f),
          modifier = Modifier.fillMaxWidth().testTag("sim_monitoring_paused_banner"),
        ) {
          Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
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
              text = strings.simMonitoringAllPausedHint,
              style = MaterialTheme.typography.bodySmall,
              color = MaterialTheme.colorScheme.onSurface,
              modifier = Modifier.weight(1f),
            )
          }
        }
      }

      if (!readiness.hasPhoneStatePermission) {
        Surface(
          shape = MaterialTheme.shapes.small,
          color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f),
          modifier = Modifier.fillMaxWidth(),
        ) {
          Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
          ) {
            Text(
              text = strings.dualSimPermissionHint,
              style = MaterialTheme.typography.labelSmall,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
              modifier = Modifier.weight(1f).padding(end = 8.dp),
            )
            TextButton(
              onClick = onRequestSimPermission,
              modifier = Modifier.heightIn(min = 48.dp).testTag("settings_sim_card_grant_btn"),
            ) {
              Text(strings.grantDualSimPermissionBtn)
            }
          }
        }
      }
    }
  }
}

@Composable
private fun SimMonitorToggleRow(
  title: String,
  description: String,
  checked: Boolean,
  onCheckedChange: (Boolean) -> Unit,
  switchTestTag: String,
  phoneNumber: String = "",
  numberTestTag: String? = null,
) {
  Row(
    modifier = Modifier.fillMaxWidth(),
    horizontalArrangement = Arrangement.SpaceBetween,
    verticalAlignment = Alignment.CenterVertically,
  ) {
    Column(
      modifier = Modifier.weight(1f).padding(end = 12.dp),
      verticalArrangement = Arrangement.spacedBy(2.dp),
    ) {
      Text(
        text = title,
        style = MaterialTheme.typography.titleSmall,
      )
      if (phoneNumber.isNotBlank()) {
        Text(
          text = phoneNumber,
          style = MaterialTheme.typography.bodySmall,
          fontFamily = FontFamily.Monospace,
          fontWeight = FontWeight.Medium,
          color = MaterialTheme.colorScheme.primary,
          modifier = if (numberTestTag != null) Modifier.testTag(numberTestTag) else Modifier,
        )
      }
      Text(
        text = description,
        style = MaterialTheme.typography.bodySmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
      )
    }
    Switch(
      checked = checked,
      onCheckedChange = onCheckedChange,
      modifier = Modifier.testTag(switchTestTag),
    )
  }
}
