package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Send
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.Warning
import androidx.compose.material3.ButtonDefaults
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
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.AppThemeMode
import com.example.data.ExtensionProfileEntity
import com.example.data.IncomingSmsEntity
import com.example.data.PhoneUtils
import com.example.data.ScheduledMessageEntity
import com.example.data.SmsSendStatus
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
import com.example.ui.theme.StatusError
import com.example.ui.theme.StatusSuccess
import com.example.ui.theme.StatusWarning
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

enum class DashboardReadinessInspect {
  AUTO_SEND,
  SMS,
  WHATSAPP,
}

@Composable
fun ModernCommandHeroCard(
  uiState: MainUiState,
  onOpenSetup: () -> Unit,
  onInspectStatus: (DashboardReadinessInspect) -> Unit,
  accountDisplayName: String = "",
) {
  val strings = uiState.strings
  val readiness = uiState.readiness
  val readyCount =
    listOf(
      readiness.isAccessibilityEnabled,
      readiness.hasIncomingSmsPermissions,
      readiness.hasAnyWhatsApp,
    ).count { it }
  val allReady = readyCount == 3
  val progressFraction = readyCount / 3f

  val isDark = uiState.themeMode == AppThemeMode.DARK
  val heroStart = if (isDark) HeroGradientStartDark else HeroGradientStartLight
  val heroMid = if (isDark) HeroGradientMidDark else HeroGradientMidLight
  val heroEnd = if (isDark) HeroGradientEndDark else HeroGradientEndLight
  val onBanner = HeroOnBanner
  val gradient = Brush.linearGradient(colors = listOf(heroStart, heroMid, heroEnd))

  Surface(
    shape = RoundedCornerShape(28.dp),
    shadowElevation = if (isDark) 4.dp else 10.dp,
    border = BorderStroke(1.dp, onBanner.copy(alpha = if (isDark) 0.16f else 0.24f)),
    modifier = Modifier.fillMaxWidth(),
  ) {
    Box(modifier = Modifier.fillMaxWidth().background(gradient)) {
      Canvas(modifier = Modifier.matchParentSize()) {
        drawCircle(
          color = Color.White.copy(alpha = 0.08f),
          radius = size.minDimension * 0.72f,
          center = Offset(size.width * 0.96f, size.height * 0.08f),
        )
        drawCircle(
          color = HeroStatusReadyDot.copy(alpha = 0.10f),
          radius = size.minDimension * 0.50f,
          center = Offset(size.width * 0.06f, size.height * 1.02f),
        )
        drawArc(
          color = Color.White.copy(alpha = 0.09f),
          startAngle = 190f,
          sweepAngle = 120f,
          useCenter = false,
          topLeft = Offset(size.width * 0.42f, -size.height * 0.35f),
          size = Size(size.width * 0.85f, size.width * 0.85f),
          style = Stroke(width = 2.dp.toPx()),
        )
      }

      Column(
        modifier = Modifier.fillMaxWidth().padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
      ) {
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically,
        ) {
          Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(6.dp),
          ) {
            Surface(
              shape = CircleShape,
              color = onBanner.copy(alpha = 0.18f),
              border = BorderStroke(1.dp, onBanner.copy(alpha = 0.26f)),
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
                  text = String.format(strings.dashReadinessSummaryFormat, readyCount, 3),
                  style = MaterialTheme.typography.labelSmall,
                  color = onBanner,
                  fontWeight = FontWeight.Bold,
                )
              }
            }
            if (accountDisplayName.isNotBlank()) {
              Surface(
                shape = CircleShape,
                color = onBanner.copy(alpha = 0.22f),
                border = BorderStroke(1.dp, onBanner.copy(alpha = 0.34f)),
                modifier = Modifier.testTag("dash_account_name_badge"),
              ) {
                Row(
                  modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                  verticalAlignment = Alignment.CenterVertically,
                  horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                  Icon(
                    imageVector = Icons.Rounded.Person,
                    contentDescription = null,
                    tint = onBanner,
                    modifier = Modifier.size(14.dp),
                  )
                  Text(
                    text = String.format(strings.dashWelcomeAccountFormat, accountDisplayName),
                    style = MaterialTheme.typography.labelMedium,
                    color = onBanner,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                  )
                }
              }
            }
            Text(
              text = strings.dashboardGreeting,
              style = MaterialTheme.typography.headlineSmall,
              fontWeight = FontWeight.ExtraBold,
              color = onBanner,
            )
            Text(
              text = strings.subtitleTagline,
              style = MaterialTheme.typography.bodySmall,
              color = onBanner.copy(alpha = 0.96f),
            )
          }

          Spacer(modifier = Modifier.width(12.dp))

          // Modern Circular Readiness Ring Gauge
          Box(
            modifier = Modifier.size(62.dp),
            contentAlignment = Alignment.Center,
          ) {
            Canvas(modifier = Modifier.size(62.dp)) {
              val strokeWidth = 5.5.dp.toPx()
              drawArc(
                color = onBanner.copy(alpha = 0.22f),
                startAngle = -90f,
                sweepAngle = 360f,
                useCenter = false,
                style = Stroke(width = strokeWidth, cap = StrokeCap.Round),
              )
              drawArc(
                color = if (allReady) HeroStatusReadyDot else HeroStatusWarnDot,
                startAngle = -90f,
                sweepAngle = 360f * progressFraction.coerceAtLeast(0.08f),
                useCenter = false,
                style = Stroke(width = strokeWidth, cap = StrokeCap.Round),
              )
            }
            if (allReady) {
              Icon(
                imageVector = AppIcons.VerifiedUser,
                contentDescription = strings.setupAllReadyBadge,
                tint = onBanner,
                modifier = Modifier.size(26.dp),
              )
            } else {
              Text(
                text = "$readyCount/3",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.ExtraBold,
                color = onBanner,
              )
            }
          }
        }

        if (!allReady) {
          Surface(
            shape = RoundedCornerShape(16.dp),
            color = onBanner.copy(alpha = 0.14f),
            border = BorderStroke(1.dp, onBanner.copy(alpha = 0.24f)),
            modifier = Modifier.fillMaxWidth(),
          ) {
            Row(
              modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 6.dp),
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.SpaceBetween,
            ) {
              Text(
                text = strings.autoSendNeedsSetup,
                style = MaterialTheme.typography.labelMedium,
                color = onBanner,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f).padding(end = 8.dp),
              )
              TextButton(
                onClick = onOpenSetup,
                shape = RoundedCornerShape(12.dp),
                colors =
                  ButtonDefaults.textButtonColors(
                    containerColor = onBanner,
                    contentColor = heroStart,
                  ),
                modifier = Modifier.heightIn(min = 48.dp).testTag("dash_hero_setup_btn"),
              ) {
                Text(strings.setupNow, fontWeight = FontWeight.ExtraBold)
              }
            }
          }
        }

        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          GlassStatusPill(
            icon = AppIcons.AccessibilityNew,
            label = strings.dashStatusAutoSendLabel,
            statusText =
              if (readiness.isAccessibilityEnabled) strings.statusOnShort else strings.statusOffShort,
            isOk = readiness.isAccessibilityEnabled,
            onClick = { onInspectStatus(DashboardReadinessInspect.AUTO_SEND) },
            testTag = "dash_pill_autosend",
            modifier = Modifier.weight(1f),
          )
          GlassStatusPill(
            icon = AppIcons.Sms,
            label = strings.dashStatusSmsLabel,
            statusText =
              if (readiness.hasIncomingSmsPermissions) strings.statusOnShort else strings.statusOffShort,
            isOk = readiness.hasIncomingSmsPermissions,
            onClick = { onInspectStatus(DashboardReadinessInspect.SMS) },
            testTag = "dash_pill_sms",
            modifier = Modifier.weight(1f),
          )
          GlassStatusPill(
            icon = Icons.AutoMirrored.Rounded.Send,
            label = strings.dashStatusWhatsAppLabel,
            statusText =
              if (readiness.hasAnyWhatsApp) strings.statusOnShort else strings.statusOffShort,
            isOk = readiness.hasAnyWhatsApp,
            onClick = { onInspectStatus(DashboardReadinessInspect.WHATSAPP) },
            testTag = "dash_pill_whatsapp",
            modifier = Modifier.weight(1f),
          )
        }
      }
    }
  }
}

@Composable
private fun GlassStatusPill(
  icon: ImageVector,
  label: String,
  statusText: String,
  isOk: Boolean,
  onClick: () -> Unit,
  testTag: String,
  modifier: Modifier = Modifier,
) {
  val onBanner = HeroOnBanner
  Surface(
    shape = RoundedCornerShape(16.dp),
    color = onBanner.copy(alpha = if (isOk) 0.20f else 0.12f),
    border = BorderStroke(1.dp, onBanner.copy(alpha = if (isOk) 0.34f else 0.20f)),
    modifier =
      modifier
        .heightIn(min = 60.dp)
        .clip(RoundedCornerShape(16.dp))
        .clickable(onClick = onClick)
        .testTag(testTag),
  ) {
    Column(
      modifier = Modifier.fillMaxWidth().padding(horizontal = 10.dp, vertical = 9.dp),
      verticalArrangement = Arrangement.spacedBy(4.dp),
    ) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Icon(
          imageVector = icon,
          contentDescription = null,
          tint = onBanner,
          modifier = Modifier.size(16.dp),
        )
        Icon(
          imageVector = if (isOk) Icons.Rounded.CheckCircle else Icons.Rounded.Warning,
          contentDescription = null,
          tint = if (isOk) HeroStatusReadyDot else HeroStatusWarnDot,
          modifier = Modifier.size(15.dp),
        )
      }
      Text(
        text = label,
        style = MaterialTheme.typography.labelMedium,
        fontWeight = FontWeight.Bold,
        color = onBanner,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
      )
      Text(
        text = statusText,
        style = MaterialTheme.typography.labelSmall,
        color = onBanner.copy(alpha = 0.96f),
        maxLines = 1,
      )
    }
  }
}

@Composable
fun DualBentoFeatureRow(
  uiState: MainUiState,
  onOpenQuickTestSend: () -> Unit,
  onOpenDemoTest: () -> Unit,
) {
  val strings = uiState.strings
  val isDark = uiState.themeMode == AppThemeMode.DARK
  val lastReport = uiState.lastDemoTestReport

  Row(
    modifier = Modifier.fillMaxWidth().height(IntrinsicSize.Max),
    horizontalArrangement = Arrangement.spacedBy(12.dp),
  ) {
    // Bento Tile 1: Quick Live Test Send
    Surface(
      shape = RoundedCornerShape(24.dp),
      color = MaterialTheme.colorScheme.surface,
      shadowElevation = if (isDark) 2.dp else 4.dp,
      border =
        BorderStroke(
          1.2.dp,
          MaterialTheme.colorScheme.secondary.copy(alpha = if (isDark) 0.48f else 0.30f),
        ),
      modifier =
        Modifier.weight(1f)
          .fillMaxHeight()
          .clip(RoundedCornerShape(24.dp))
          .clickable(onClick = onOpenQuickTestSend)
          .testTag("dash_quick_send_card"),
    ) {
      Column(
        modifier = Modifier.fillMaxWidth().fillMaxHeight().padding(15.dp),
        verticalArrangement = Arrangement.SpaceBetween,
      ) {
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
          ) {
            Box(
              modifier =
                Modifier.size(40.dp)
                  .clip(RoundedCornerShape(13.dp))
                  .background(MaterialTheme.colorScheme.secondary.copy(alpha = 0.18f)),
              contentAlignment = Alignment.Center,
            ) {
              Icon(
                imageVector = Icons.AutoMirrored.Rounded.Send,
                contentDescription = strings.dashQuickSendCardTitle,
                tint = MaterialTheme.colorScheme.secondary,
                modifier = Modifier.size(21.dp),
              )
            }
            Surface(
              shape = CircleShape,
              color = MaterialTheme.colorScheme.secondary.copy(alpha = 0.16f),
            ) {
              Text(
                text = "LIVE",
                style = MaterialTheme.typography.labelSmall,
                fontWeight = FontWeight.ExtraBold,
                color = MaterialTheme.colorScheme.secondary,
                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
              )
            }
          }
          Text(
            text = strings.dashQuickSendCardTitle,
            style = MaterialTheme.typography.titleSmall,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onSurface,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
          )
          Text(
            text = strings.dashQuickSendCardSubtitle,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
          )
        }

        Spacer(modifier = Modifier.height(10.dp))

        Surface(
          shape = RoundedCornerShape(14.dp),
          color = MaterialTheme.colorScheme.secondary,
          modifier =
            Modifier.fillMaxWidth()
              .heightIn(min = 48.dp)
              .testTag("dash_open_quick_send_btn"),
        ) {
          Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(horizontal = 10.dp)) {
            Text(
              text = strings.dashQuickSendOpenBtn,
              style = MaterialTheme.typography.labelLarge,
              fontWeight = FontWeight.Bold,
              color = MaterialTheme.colorScheme.onSecondary,
              maxLines = 1,
            )
          }
        }
      }
    }

    // Bento Tile 2: Automation Demo Test
    Surface(
      shape = RoundedCornerShape(24.dp),
      color = MaterialTheme.colorScheme.surface,
      shadowElevation = if (isDark) 2.dp else 4.dp,
      border =
        BorderStroke(
          1.2.dp,
          MaterialTheme.colorScheme.primary.copy(alpha = if (isDark) 0.48f else 0.30f),
        ),
      modifier =
        Modifier.weight(1f)
          .fillMaxHeight()
          .clip(RoundedCornerShape(24.dp))
          .clickable(onClick = onOpenDemoTest)
          .testTag("dash_demo_test_card"),
    ) {
      Column(
        modifier = Modifier.fillMaxWidth().fillMaxHeight().padding(15.dp),
        verticalArrangement = Arrangement.SpaceBetween,
      ) {
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
          ) {
            Box(
              modifier =
                Modifier.size(40.dp)
                  .clip(RoundedCornerShape(13.dp))
                  .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.18f)),
              contentAlignment = Alignment.Center,
            ) {
              Icon(
                imageVector = AppIcons.PlayCircle,
                contentDescription = strings.demoTestTitle,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(22.dp),
              )
            }
            if (lastReport != null) {
              Surface(
                shape = CircleShape,
                color = StatusSuccess.copy(alpha = 0.18f),
              ) {
                Text(
                  text = "${lastReport.passedCount}/${lastReport.items.size}",
                  style = MaterialTheme.typography.labelSmall,
                  fontWeight = FontWeight.ExtraBold,
                  color = StatusSuccess,
                  modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                )
              }
            }
          }
          Text(
            text = strings.demoTestTitle,
            style = MaterialTheme.typography.titleSmall,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onSurface,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
          )
          Text(
            text =
              if (lastReport != null) {
                String.format(
                  strings.demoTestResultSummaryFormat,
                  lastReport.passedCount,
                  lastReport.items.size,
                )
              } else {
                strings.demoTestSubtitle
              },
            style = MaterialTheme.typography.bodySmall,
            color =
              if (lastReport != null) StatusSuccess
              else MaterialTheme.colorScheme.onSurfaceVariant,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
          )
        }

        Spacer(modifier = Modifier.height(10.dp))

        Surface(
          shape = RoundedCornerShape(14.dp),
          color = MaterialTheme.colorScheme.primary,
          modifier =
            Modifier.fillMaxWidth()
              .heightIn(min = 48.dp)
              .testTag("dash_open_demo_test_btn"),
        ) {
          Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(horizontal = 10.dp)) {
            Text(
              text = strings.demoTestShortBtn,
              style = MaterialTheme.typography.labelLarge,
              fontWeight = FontWeight.Bold,
              color = MaterialTheme.colorScheme.onPrimary,
              maxLines = 1,
            )
          }
        }
      }
    }
  }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ModernExtensionRouterBentoCard(
  uiState: MainUiState,
  activeProfilesCount: Int,
  previewProfiles: List<ExtensionProfileEntity>,
  onOpenProfiles: () -> Unit,
  onAddProfile: () -> Unit,
) {
  val strings = uiState.strings
  val isDark = uiState.themeMode == AppThemeMode.DARK

  Surface(
    shape = RoundedCornerShape(24.dp),
    color = MaterialTheme.colorScheme.surface,
    shadowElevation = if (isDark) 2.dp else 5.dp,
    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
    modifier =
      Modifier.fillMaxWidth()
        .clip(RoundedCornerShape(24.dp))
        .clickable(onClick = onOpenProfiles)
        .testTag("dash_extension_router_card"),
  ) {
    Column(
      modifier = Modifier.fillMaxWidth().padding(18.dp),
      verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
      ) {
        Box(
          modifier =
            Modifier.size(46.dp)
              .clip(RoundedCornerShape(15.dp))
              .background(MaterialTheme.colorScheme.primaryContainer),
          contentAlignment = Alignment.Center,
        ) {
          Icon(
            imageVector = AppIcons.Public,
            contentDescription = strings.dashExtensionBannerTitle,
            tint = MaterialTheme.colorScheme.primary,
            modifier = Modifier.size(24.dp),
          )
        }
        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
          Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
          ) {
            Text(
              text = strings.dashExtensionBannerTitle,
              style = MaterialTheme.typography.titleMedium,
              fontWeight = FontWeight.Bold,
              color = MaterialTheme.colorScheme.onSurface,
              maxLines = 1,
              overflow = TextOverflow.Ellipsis,
              modifier = Modifier.weight(1f, fill = false),
            )
            Surface(
              shape = CircleShape,
              color =
                if (activeProfilesCount > 0) StatusSuccess.copy(alpha = 0.16f)
                else MaterialTheme.colorScheme.surfaceVariant,
            ) {
              Text(
                text = String.format(strings.dashExtensionCountFormat, activeProfilesCount),
                style = MaterialTheme.typography.labelSmall,
                color =
                  if (activeProfilesCount > 0) StatusSuccess
                  else MaterialTheme.colorScheme.onSurfaceVariant,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(horizontal = 9.dp, vertical = 3.dp),
              )
            }
          }
          Text(
            text = strings.dashExtensionBannerSubtitle,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
          )
        }
      }

      if (previewProfiles.isNotEmpty()) {
        FlowRow(
          horizontalArrangement = Arrangement.spacedBy(8.dp),
          verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          previewProfiles.forEach { profile ->
            Surface(
              shape = RoundedCornerShape(12.dp),
              color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.7f),
              border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.25f)),
            ) {
              Text(
                text = "${profile.profileName} • ${profile.pairingCode}",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onPrimaryContainer,
                fontWeight = FontWeight.SemiBold,
                modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
              )
            }
          }
        }
      }

      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.End,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        TextButton(
          onClick = onOpenProfiles,
          modifier = Modifier.heightIn(min = 48.dp).testTag("dash_open_profiles_btn"),
        ) {
          Text(strings.tabExtensionProfiles, fontWeight = FontWeight.SemiBold)
        }
        Spacer(modifier = Modifier.width(6.dp))
        FilledTonalButton(
          onClick = onAddProfile,
          shape = RoundedCornerShape(14.dp),
          modifier = Modifier.heightIn(min = 48.dp).testTag("dash_add_profile_inline_btn"),
        ) {
          Icon(
            imageVector = Icons.Rounded.Add,
            contentDescription = null,
            modifier = Modifier.size(16.dp),
          )
          Spacer(modifier = Modifier.width(4.dp))
          Text(strings.extNewProfileBtn, fontWeight = FontWeight.SemiBold)
        }
      }
    }
  }
}

@Composable
fun ModernBentoMetricCard(
  icon: ImageVector,
  value: String,
  label: String,
  accent: Color,
  isDark: Boolean,
  onClick: () -> Unit,
  testTag: String,
  modifier: Modifier = Modifier,
) {
  Surface(
    shape = RoundedCornerShape(22.dp),
    color = MaterialTheme.colorScheme.surface,
    shadowElevation = if (isDark) 2.dp else 4.dp,
    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
    modifier =
      modifier
        .clip(RoundedCornerShape(22.dp))
        .clickable(onClick = onClick)
        .testTag(testTag),
  ) {
    Column(
      modifier = Modifier.fillMaxWidth().padding(15.dp),
      verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Box(
          modifier =
            Modifier.size(40.dp)
              .clip(RoundedCornerShape(13.dp))
              .background(accent.copy(alpha = if (isDark) 0.22f else 0.14f)),
          contentAlignment = Alignment.Center,
        ) {
          Icon(
            imageVector = icon,
            contentDescription = label,
            tint = accent,
            modifier = Modifier.size(21.dp),
          )
        }
        Box(
          modifier =
            Modifier.size(width = 24.dp, height = 5.dp)
              .clip(CircleShape)
              .background(accent.copy(alpha = 0.75f))
        )
      }
      Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
        Text(
          text = value,
          style = MaterialTheme.typography.headlineMedium,
          fontWeight = FontWeight.ExtraBold,
          color = MaterialTheme.colorScheme.onSurface,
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
fun ModernQuickActionTile(
  icon: ImageVector,
  label: String,
  tint: Color,
  containerColor: Color,
  isDark: Boolean,
  onClick: () -> Unit,
  testTag: String,
  modifier: Modifier = Modifier,
) {
  Surface(
    shape = RoundedCornerShape(18.dp),
    color = MaterialTheme.colorScheme.surface,
    shadowElevation = if (isDark) 1.dp else 3.dp,
    border = BorderStroke(1.dp, tint.copy(alpha = if (isDark) 0.35f else 0.22f)),
    modifier =
      modifier
        .clip(RoundedCornerShape(18.dp))
        .clickable(onClick = onClick)
        .testTag(testTag),
  ) {
    Row(
      modifier =
        Modifier.fillMaxWidth().heightIn(min = 58.dp).padding(horizontal = 12.dp, vertical = 10.dp),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.spacedBy(10.dp),
    ) {
      Box(
        modifier = Modifier.size(38.dp).clip(RoundedCornerShape(12.dp)).background(containerColor),
        contentAlignment = Alignment.Center,
      ) {
        Icon(
          imageVector = icon,
          contentDescription = label,
          tint = tint,
          modifier = Modifier.size(20.dp),
        )
      }
      Text(
        text = label,
        style = MaterialTheme.typography.labelLarge,
        fontWeight = FontWeight.Bold,
        color = MaterialTheme.colorScheme.onSurface,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
        modifier = Modifier.weight(1f),
      )
    }
  }
}

@Composable
fun ModernSmsTimelineCard(
  sms: IncomingSmsEntity,
  uiState: MainUiState,
  onForwardNow: () -> Unit,
) {
  val strings = uiState.strings
  val isDark = uiState.themeMode == AppThemeMode.DARK
  val formatter = remember { SimpleDateFormat("dd MMM, hh:mm a", Locale.getDefault()) }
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

  Surface(
    shape = RoundedCornerShape(20.dp),
    color = MaterialTheme.colorScheme.surface,
    shadowElevation = if (isDark) 1.dp else 3.dp,
    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
    modifier = Modifier.fillMaxWidth(),
  ) {
    Row(modifier = Modifier.fillMaxWidth().height(IntrinsicSize.Min)) {
      Box(
        modifier =
          Modifier.width(5.dp)
            .fillMaxHeight()
            .background(statusColor)
      )
      Column(
        modifier = Modifier.weight(1f).padding(14.dp),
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
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f, fill = false),
              )
              strings.incomingSimBadge(sms.simSlotIndex)?.let { simBadge ->
                Surface(
                  shape = RoundedCornerShape(8.dp),
                  color = MaterialTheme.colorScheme.secondaryContainer,
                ) {
                  Text(
                    text = simBadge,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSecondaryContainer,
                    fontWeight = FontWeight.Bold,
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
            shape = CircleShape,
            color = statusColor.copy(alpha = 0.16f),
          ) {
            Text(
              text = strings.smsStatusLabel(sms.sendStatus),
              style = MaterialTheme.typography.labelSmall,
              fontWeight = FontWeight.Bold,
              color = statusColor,
              modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp),
            )
          }
        }

        Text(
          text = sms.body,
          style = MaterialTheme.typography.bodyMedium,
          color = MaterialTheme.colorScheme.onSurface,
          maxLines = 2,
          overflow = TextOverflow.Ellipsis,
        )

        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically,
        ) {
          if (sms.targetPhone.isNotBlank() || sms.targetName.isNotBlank()) {
            val dest =
              if (sms.targetPhone.isNotBlank() && sms.targetPhone.all { it.isDigit() }) {
                PhoneUtils.formatDisplay(sms.targetPhone)
              } else {
                sms.targetPhone
              }
            val label =
              if (dest.isNotBlank()) "→ ${sms.targetName} ($dest)" else "→ ${sms.targetName}"
            Text(
              text = label,
              style = MaterialTheme.typography.labelSmall,
              color = MaterialTheme.colorScheme.primary,
              fontWeight = FontWeight.SemiBold,
              maxLines = 1,
              overflow = TextOverflow.Ellipsis,
              modifier = Modifier.weight(1f),
            )
          } else {
            Spacer(modifier = Modifier.weight(1f))
          }
          FilledTonalButton(
            onClick = onForwardNow,
            shape = RoundedCornerShape(12.dp),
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
}

@Composable
fun ModernScheduleTimelineCard(
  schedule: ScheduledMessageEntity,
  uiState: MainUiState,
  onSendNow: () -> Unit,
) {
  val strings = uiState.strings
  val isDark = uiState.themeMode == AppThemeMode.DARK
  val formatter = remember { SimpleDateFormat("dd MMM, hh:mm a", Locale.getDefault()) }

  Surface(
    shape = RoundedCornerShape(20.dp),
    color = MaterialTheme.colorScheme.surface,
    shadowElevation = if (isDark) 1.dp else 3.dp,
    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
    modifier = Modifier.fillMaxWidth(),
  ) {
    Row(modifier = Modifier.fillMaxWidth().height(IntrinsicSize.Min)) {
      Box(
        modifier =
          Modifier.width(5.dp)
            .fillMaxHeight()
            .background(MaterialTheme.colorScheme.primary)
      )
      Row(
        modifier = Modifier.weight(1f).padding(14.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
      ) {
        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
          Text(
            text = schedule.recipientName,
            style = MaterialTheme.typography.titleSmall,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onSurface,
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
            fontWeight = FontWeight.SemiBold,
          )
        }

        FilledTonalButton(
          onClick = onSendNow,
          shape = RoundedCornerShape(12.dp),
          modifier = Modifier.heightIn(min = 48.dp),
        ) {
          Text(strings.sendNow, style = MaterialTheme.typography.labelSmall)
        }
      }
    }
  }
}
