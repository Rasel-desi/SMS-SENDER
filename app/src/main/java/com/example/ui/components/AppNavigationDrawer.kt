package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Send
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalDrawerSheet
import androidx.compose.material3.NavigationDrawerItem
import androidx.compose.material3.NavigationDrawerItemDefaults
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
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
import com.example.BuildConfig
import com.example.ROUTE_AUTOMATE
import com.example.ROUTE_CONTACTS
import com.example.ROUTE_HOME
import com.example.ROUTE_LOGS
import com.example.ROUTE_SETTINGS
import com.example.ROUTE_WEBHOOK_SETTINGS
import com.example.automation.PlayInAppUpdateUiState
import com.example.data.AppLanguage
import com.example.data.AppThemeMode
import com.example.data.AppUpdateState
import com.example.ui.MainUiState
import com.example.ui.theme.AppIcons
import com.example.ui.theme.HeroGradientEndDark
import com.example.ui.theme.HeroGradientEndLight
import com.example.ui.theme.HeroGradientMidDark
import com.example.ui.theme.HeroGradientMidLight
import com.example.ui.theme.HeroGradientStartDark
import com.example.ui.theme.HeroGradientStartLight
import com.example.ui.theme.HeroOnBanner
import com.example.ui.theme.HeroStatusReadyDot
import com.example.ui.theme.HeroStatusWarnDot
import com.example.ui.theme.StatusSuccess
import com.example.ui.theme.StatusWarning

@Composable
fun AppNavigationDrawerContent(
  uiState: MainUiState,
  currentRoute: String,
  automationMode: Int,
  smsSubTab: Int,
  contactsSubTab: Int,
  accountEmail: String,
  isEmailAccount: Boolean = false,
  isDemoAccount: Boolean,
  playUpdateState: PlayInAppUpdateUiState,
  onSelectDashboard: () -> Unit,
  onSelectIncomingSms: () -> Unit,
  onSelectForwardRules: () -> Unit,
  onSelectSchedules: () -> Unit,
  onSelectOtpRouter: () -> Unit,
  onSelectContacts: () -> Unit,
  onSelectGroups: () -> Unit,
  onSelectLogs: () -> Unit,
  onSelectWebhookSettings: () -> Unit,
  onOpenQuickTestSend: () -> Unit,
  onOpenDemoTest: () -> Unit,
  onOpenAppUpdateCenter: () -> Unit,
  onSelectSettings: () -> Unit,
  onOpenDeveloperInfo: () -> Unit,
  onToggleTheme: () -> Unit,
  onToggleLanguage: () -> Unit,
) {
  val strings = uiState.strings
  val isDark = uiState.themeMode == AppThemeMode.DARK
  val readiness = uiState.readiness
  val readyCount =
    listOf(
      readiness.isAccessibilityEnabled,
      readiness.hasIncomingSmsPermissions,
      readiness.hasAnyWhatsApp,
    ).count { it }
  val allReady = readyCount == 3
  val hasUpdateAvailable =
    uiState.appUpdateState is AppUpdateState.UpdateAvailable ||
      playUpdateState is PlayInAppUpdateUiState.Available ||
      playUpdateState is PlayInAppUpdateUiState.Downloaded

  val headerGradient =
    Brush.linearGradient(
      colors =
        if (isDark) {
          listOf(HeroGradientStartDark, HeroGradientMidDark, HeroGradientEndDark)
        } else {
          listOf(HeroGradientStartLight, HeroGradientMidLight, HeroGradientEndLight)
        }
    )

  ModalDrawerSheet(
    drawerContainerColor = MaterialTheme.colorScheme.surface,
    modifier = Modifier.widthIn(min = 280.dp, max = 324.dp).fillMaxHeight(),
  ) {
    Column(
      modifier =
        Modifier.fillMaxHeight()
          .verticalScroll(rememberScrollState())
          .navigationBarsPadding(),
    ) {
      // Branded Drawer Header
      Box(
        modifier =
          Modifier.fillMaxWidth()
            .background(headerGradient)
            .statusBarsPadding()
            .padding(horizontal = 18.dp, vertical = 18.dp),
      ) {
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
          Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
          ) {
            Box(
              modifier =
                Modifier.size(44.dp)
                  .clip(RoundedCornerShape(14.dp))
                  .background(HeroOnBanner.copy(alpha = 0.20f)),
              contentAlignment = Alignment.Center,
            ) {
              Icon(
                imageVector = Icons.AutoMirrored.Rounded.Send,
                contentDescription = strings.appTitle,
                tint = HeroOnBanner,
                modifier = Modifier.size(22.dp),
              )
            }
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
              Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
              ) {
                Text(
                  text = strings.appTitle,
                  style = MaterialTheme.typography.titleLarge,
                  fontWeight = FontWeight.ExtraBold,
                  color = HeroOnBanner,
                  maxLines = 1,
                  overflow = TextOverflow.Ellipsis,
                )
                Surface(
                  shape = CircleShape,
                  color = HeroOnBanner.copy(alpha = 0.22f),
                ) {
                  Text(
                    text = "v${BuildConfig.VERSION_NAME}",
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.Bold,
                    color = HeroOnBanner,
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp),
                  )
                }
              }
              if (accountEmail.isNotBlank()) {
                Text(
                  text = accountEmail,
                  style = MaterialTheme.typography.bodySmall,
                  color = HeroOnBanner.copy(alpha = 0.92f),
                  maxLines = 1,
                  overflow = TextOverflow.Ellipsis,
                )
              }
            }
          }

          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically,
          ) {
            Surface(
              shape = CircleShape,
              color = HeroOnBanner.copy(alpha = 0.18f),
              border = BorderStroke(1.dp, HeroOnBanner.copy(alpha = 0.28f)),
            ) {
              Row(
                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp),
              ) {
                Box(
                  modifier =
                    Modifier.size(8.dp)
                      .clip(CircleShape)
                      .background(if (allReady) HeroStatusReadyDot else HeroStatusWarnDot)
                )
                Text(
                  text = String.format(strings.drawerSystemReadyFormat, readyCount, 3),
                  style = MaterialTheme.typography.labelSmall,
                  fontWeight = FontWeight.Bold,
                  color = HeroOnBanner,
                )
              }
            }

            Surface(
              shape = CircleShape,
              color = HeroOnBanner.copy(alpha = 0.18f),
            ) {
              Text(
                text =
                  when {
                    isDemoAccount -> strings.demoModeBadge
                    isEmailAccount -> strings.emailAccountBadge
                    else -> strings.drawerAccountSignedInBadge
                  },
                style = MaterialTheme.typography.labelSmall,
                fontWeight = FontWeight.SemiBold,
                color = HeroOnBanner,
                modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp),
              )
            }
          }
        }
      }

      Spacer(modifier = Modifier.height(10.dp))

      // Section 1: Core Features (Sequential Standard Format)
      DrawerSectionLabel(text = strings.drawerSectionMain)

      DrawerMenuItem(
        label = strings.drawerItemDashboard,
        icon = Icons.Rounded.Home,
        selected = currentRoute == ROUTE_HOME,
        onClick = onSelectDashboard,
        testTag = "drawer_item_dashboard",
      )
      DrawerMenuItem(
        label = strings.drawerItemIncomingSms,
        icon = AppIcons.Sms,
        selected = currentRoute == ROUTE_AUTOMATE && automationMode == 0 && smsSubTab == 0,
        badgeText = uiState.incomingSmsList.size.takeIf { it > 0 }?.toString(),
        onClick = onSelectIncomingSms,
        testTag = "drawer_item_incoming_sms",
      )
      DrawerMenuItem(
        label = strings.drawerItemForwardRules,
        icon = AppIcons.ForwardToInbox,
        selected = currentRoute == ROUTE_AUTOMATE && automationMode == 0 && smsSubTab == 1,
        badgeText = uiState.smsRules.count { it.isEnabled }.takeIf { it > 0 }?.toString(),
        onClick = onSelectForwardRules,
        testTag = "drawer_item_forward_rules",
      )
      DrawerMenuItem(
        label = strings.drawerItemSchedules,
        icon = AppIcons.ScheduleSend,
        selected = currentRoute == ROUTE_AUTOMATE && automationMode == 1,
        badgeText = uiState.schedules.count { it.isEnabled }.takeIf { it > 0 }?.toString(),
        onClick = onSelectSchedules,
        testTag = "drawer_item_schedules",
      )
      DrawerMenuItem(
        label = strings.drawerItemOtpRouter,
        icon = AppIcons.Bolt,
        selected = currentRoute == ROUTE_AUTOMATE && automationMode == 2,
        badgeText = uiState.activeExtensionProfileCount.takeIf { it > 0 }?.toString(),
        onClick = onSelectOtpRouter,
        testTag = "drawer_item_otp_router",
      )
      DrawerMenuItem(
        label = strings.drawerItemContacts,
        icon = AppIcons.Contacts,
        selected = currentRoute == ROUTE_CONTACTS && contactsSubTab == 0,
        badgeText = uiState.recipients.size.takeIf { it > 0 }?.toString(),
        onClick = onSelectContacts,
        testTag = "drawer_item_contacts",
      )
      DrawerMenuItem(
        label = strings.drawerItemGroups,
        icon = AppIcons.Group,
        selected = currentRoute == ROUTE_CONTACTS && contactsSubTab == 1,
        badgeText = uiState.contactGroups.size.takeIf { it > 0 }?.toString(),
        onClick = onSelectGroups,
        testTag = "drawer_item_groups",
      )
      DrawerMenuItem(
        label = strings.drawerItemLogs,
        icon = AppIcons.History,
        selected = currentRoute == ROUTE_LOGS,
        badgeText = uiState.logs.size.takeIf { it > 0 }?.toString(),
        onClick = onSelectLogs,
        testTag = "drawer_item_logs",
      )

      HorizontalDivider(
        modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp),
        color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.65f),
      )

      // Section 2: Web Link & Tools
      DrawerSectionLabel(text = strings.drawerSectionTools)

      DrawerMenuItem(
        label = strings.drawerItemWebhooks,
        icon = AppIcons.Public,
        selected = currentRoute == ROUTE_WEBHOOK_SETTINGS,
        badgeText = uiState.activeWebhookEndpointCount.takeIf { it > 0 }?.toString(),
        onClick = onSelectWebhookSettings,
        testTag = "drawer_item_webhooks",
      )
      DrawerMenuItem(
        label = strings.drawerItemQuickSend,
        icon = Icons.AutoMirrored.Rounded.Send,
        selected = false,
        onClick = onOpenQuickTestSend,
        testTag = "drawer_item_quick_send",
      )
      DrawerMenuItem(
        label = strings.drawerItemDemoTest,
        icon = AppIcons.PlayCircle,
        selected = false,
        badgeText =
          uiState.lastDemoTestReport?.let { "${it.passedCount}/${it.items.size}" },
        badgeAccent = StatusSuccess,
        onClick = onOpenDemoTest,
        testTag = "drawer_item_demo_test",
      )

      HorizontalDivider(
        modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp),
        color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.65f),
      )

      // Section 3: App & System
      DrawerSectionLabel(text = strings.drawerSectionApp)

      DrawerMenuItem(
        label = strings.drawerItemAppUpdate,
        icon = AppIcons.SystemUpdate,
        selected = false,
        badgeText = if (hasUpdateAvailable) strings.updateAvailableBadge else "v${BuildConfig.VERSION_NAME}",
        badgeAccent = if (hasUpdateAvailable) StatusWarning else MaterialTheme.colorScheme.primary,
        onClick = onOpenAppUpdateCenter,
        testTag = "drawer_item_app_update",
      )
      DrawerMenuItem(
        label = strings.drawerItemSettings,
        icon = Icons.Rounded.Settings,
        selected = currentRoute == ROUTE_SETTINGS,
        onClick = onSelectSettings,
        testTag = "drawer_item_settings",
      )
      DrawerMenuItem(
        label = strings.drawerItemDeveloper,
        icon = Icons.Rounded.Info,
        selected = false,
        onClick = onOpenDeveloperInfo,
        testTag = "drawer_item_developer",
      )

      HorizontalDivider(
        modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp),
        color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.65f),
      )

      // Quick Preferences Footer (Theme + Language)
      Row(
        modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 6.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
      ) {
        FilledTonalButton(
          onClick = onToggleTheme,
          modifier = Modifier.weight(1f).heightIn(min = 48.dp).testTag("drawer_toggle_theme_btn"),
        ) {
          Icon(
            imageVector = if (isDark) AppIcons.LightMode else AppIcons.DarkMode,
            contentDescription = null,
            modifier = Modifier.size(18.dp),
          )
          Spacer(Modifier.width(6.dp))
          Text(
            text = if (isDark) strings.drawerQuickThemeLight else strings.drawerQuickThemeDark,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            style = MaterialTheme.typography.labelMedium,
            fontWeight = FontWeight.Bold,
          )
        }
        OutlinedButton(
          onClick = onToggleLanguage,
          modifier = Modifier.weight(1f).heightIn(min = 48.dp).testTag("drawer_toggle_lang_btn"),
        ) {
          Text(
            text = if (uiState.language == AppLanguage.BENGALI) "English" else "বাংলা",
            maxLines = 1,
            style = MaterialTheme.typography.labelMedium,
            fontWeight = FontWeight.Bold,
          )
        }
      }

      // Developer Credit Footer inside Drawer
      Text(
        text = "${strings.developedByLabel}: ${uiState.developerInfo.name}",
        style = MaterialTheme.typography.labelSmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
        modifier = Modifier.padding(horizontal = 20.dp, vertical = 10.dp),
      )
    }
  }
}

@Composable
private fun DrawerSectionLabel(text: String) {
  Text(
    text = text,
    style = MaterialTheme.typography.labelMedium,
    fontWeight = FontWeight.ExtraBold,
    color = MaterialTheme.colorScheme.primary,
    modifier = Modifier.padding(horizontal = 20.dp, vertical = 6.dp),
  )
}

@Composable
private fun DrawerMenuItem(
  label: String,
  icon: ImageVector,
  selected: Boolean,
  onClick: () -> Unit,
  testTag: String,
  badgeText: String? = null,
  badgeAccent: Color? = null,
) {
  NavigationDrawerItem(
    label = {
      Text(
        text = label,
        style = MaterialTheme.typography.labelLarge,
        fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
      )
    },
    icon = {
      Icon(
        imageVector = icon,
        contentDescription = label,
        modifier = Modifier.size(21.dp),
      )
    },
    badge =
      badgeText?.let { text ->
        {
          val tint = badgeAccent ?: MaterialTheme.colorScheme.primary
          Surface(
            shape = CircleShape,
            color =
              if (selected) MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.22f)
              else tint.copy(alpha = 0.16f),
          ) {
            Text(
              text = text,
              style = MaterialTheme.typography.labelSmall,
              fontWeight = FontWeight.Bold,
              color = if (selected) MaterialTheme.colorScheme.onPrimary else tint,
              maxLines = 1,
              modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp),
            )
          }
        }
      },
    selected = selected,
    onClick = onClick,
    colors =
      NavigationDrawerItemDefaults.colors(
        selectedContainerColor = MaterialTheme.colorScheme.primary,
        selectedIconColor = MaterialTheme.colorScheme.onPrimary,
        selectedTextColor = MaterialTheme.colorScheme.onPrimary,
        unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
        unselectedTextColor = MaterialTheme.colorScheme.onSurface,
      ),
    modifier =
      Modifier.padding(horizontal = 12.dp, vertical = 2.dp)
        .heightIn(min = 48.dp)
        .testTag(testTag),
  )
}
