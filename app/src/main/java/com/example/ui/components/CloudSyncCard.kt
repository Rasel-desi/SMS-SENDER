package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Email
import androidx.compose.material.icons.rounded.Warning
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.firebase.CloudStreamStatus
import com.example.firebase.CloudSyncUiState
import com.example.ui.strings.AppStrings
import com.example.ui.theme.AppIcons
import com.example.ui.theme.StatusError
import com.example.ui.theme.StatusSuccess
import com.example.ui.theme.StatusWarning

@Composable
fun CloudSyncCard(
  strings: AppStrings,
  cloudState: CloudSyncUiState,
  onBackupToCloud: () -> Unit,
  onRestoreFromCloud: () -> Unit,
  onSignOut: () -> Unit,
  modifier: Modifier = Modifier,
) {
  ElevatedCard(
    shape = MaterialTheme.shapes.medium,
    modifier = modifier.fillMaxWidth().testTag("settings_cloud_sync_card"),
  ) {
    Column(
      modifier = Modifier.fillMaxWidth().padding(16.dp),
      verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
      Row(
        modifier = Modifier.fillMaxWidth(),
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
            imageVector = AppIcons.CloudDone,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.primary,
            modifier = Modifier.size(22.dp),
          )
        }

        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
          Text(
            text = cloudState.displayName.ifBlank { strings.cloudSyncSectionTitle },
            style = MaterialTheme.typography.titleSmall,
            fontWeight = FontWeight.Bold,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
          )
          if (cloudState.email.isNotBlank()) {
            Text(
              text = cloudState.email,
              style = MaterialTheme.typography.bodySmall,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
              maxLines = 1,
              overflow = TextOverflow.Ellipsis,
            )
          }
        }

        val (badgeText, badgeColor) =
          when (cloudState.streamStatus) {
            is CloudStreamStatus.Connected -> strings.cloudConnectedBadge to StatusSuccess
            is CloudStreamStatus.Loading -> strings.cloudConnectingBadge to StatusWarning
            is CloudStreamStatus.Error -> "Offline" to StatusError
          }
        Surface(
          shape = MaterialTheme.shapes.small,
          color = badgeColor.copy(alpha = 0.14f),
        ) {
          Text(
            text = badgeText,
            style = MaterialTheme.typography.labelSmall,
            color = badgeColor,
            fontWeight = FontWeight.SemiBold,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
          )
        }
      }

      Text(
        text = strings.cloudSyncSubtitle,
        style = MaterialTheme.typography.bodySmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
      )

      // Live Cloud Counts Row
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
      ) {
        CloudStatChip(
          count = cloudState.cloudRulesCount,
          label = strings.cloudRulesCountLabel,
          modifier = Modifier.weight(1f),
        )
        CloudStatChip(
          count = cloudState.cloudProfilesCount,
          label = strings.cloudProfilesCountLabel,
          modifier = Modifier.weight(1f),
        )
        CloudStatChip(
          count = cloudState.cloudContactsCount,
          label = strings.cloudContactsCountLabel,
          modifier = Modifier.weight(1f),
        )
      }

      if (cloudState.streamStatus is CloudStreamStatus.Error) {
        Surface(
          shape = MaterialTheme.shapes.small,
          color = StatusError.copy(alpha = 0.12f),
          modifier = Modifier.fillMaxWidth(),
        ) {
          Row(
            modifier = Modifier.padding(10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
          ) {
            Icon(
              imageVector = Icons.Rounded.Warning,
              contentDescription = null,
              tint = StatusError,
              modifier = Modifier.size(16.dp),
            )
            Text(
              text = cloudState.streamStatus.message,
              style = MaterialTheme.typography.bodySmall,
              color = MaterialTheme.colorScheme.onSurface,
            )
          }
        }
      }

      if (cloudState.statusMessage.isNotBlank()) {
        val accent =
          if (cloudState.lastActionSuccess == true) StatusSuccess else StatusWarning
        Surface(
          shape = MaterialTheme.shapes.small,
          color = accent.copy(alpha = 0.13f),
          modifier = Modifier.fillMaxWidth().testTag("cloud_sync_status_banner"),
        ) {
          Row(
            modifier = Modifier.padding(10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
          ) {
            Icon(
              imageVector =
                if (cloudState.lastActionSuccess == true) Icons.Rounded.CheckCircle
                else Icons.Rounded.Warning,
              contentDescription = null,
              tint = accent,
              modifier = Modifier.size(16.dp),
            )
            Text(
              text = cloudState.statusMessage,
              style = MaterialTheme.typography.bodySmall,
              color = MaterialTheme.colorScheme.onSurface,
            )
          }
        }
      }

      if (cloudState.isBusy) {
        Row(
          modifier = Modifier.fillMaxWidth(),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
          CircularProgressIndicator(strokeWidth = 2.dp, modifier = Modifier.size(18.dp))
          Text(
            text = strings.cloudSyncingLabel,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.primary,
          )
        }
      }

      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
      ) {
        Button(
          onClick = onBackupToCloud,
          enabled = !cloudState.isBusy,
          modifier = Modifier.weight(1f).heightIn(min = 48.dp).testTag("cloud_backup_btn"),
        ) {
          Icon(
            imageVector = AppIcons.CloudUpload,
            contentDescription = null,
            modifier = Modifier.size(18.dp),
          )
          Spacer(modifier = Modifier.size(6.dp))
          Text(strings.cloudBackupBtn, maxLines = 1, overflow = TextOverflow.Ellipsis)
        }
        FilledTonalButton(
          onClick = onRestoreFromCloud,
          enabled = !cloudState.isBusy,
          modifier = Modifier.weight(1f).heightIn(min = 48.dp).testTag("cloud_restore_btn"),
        ) {
          Icon(
            imageVector = AppIcons.CloudDownload,
            contentDescription = null,
            modifier = Modifier.size(18.dp),
          )
          Spacer(modifier = Modifier.size(6.dp))
          Text(strings.cloudRestoreBtn, maxLines = 1, overflow = TextOverflow.Ellipsis)
        }
      }

      HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))

      OutlinedButton(
        onClick = onSignOut,
        enabled = !cloudState.isBusy,
        modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp).testTag("cloud_sign_out_btn"),
      ) {
        Icon(
          imageVector = AppIcons.Logout,
          contentDescription = null,
          modifier = Modifier.size(18.dp),
        )
        Spacer(modifier = Modifier.size(8.dp))
        Text(strings.cloudSignOutBtn)
      }
    }
  }
}

@Composable
private fun CloudStatChip(
  count: Int,
  label: String,
  modifier: Modifier = Modifier,
) {
  Surface(
    shape = MaterialTheme.shapes.small,
    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
    modifier = modifier,
  ) {
    Column(
      modifier = Modifier.padding(horizontal = 8.dp, vertical = 8.dp),
      horizontalAlignment = Alignment.CenterHorizontally,
      verticalArrangement = Arrangement.spacedBy(2.dp),
    ) {
      Text(
        text = count.toString(),
        style = MaterialTheme.typography.titleMedium,
        fontWeight = FontWeight.Bold,
        color = MaterialTheme.colorScheme.primary,
      )
      Text(
        text = label,
        style = MaterialTheme.typography.labelSmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
      )
    }
  }
}

@Composable
fun DemoAccountCard(
  strings: AppStrings,
  demoEmail: String,
  onConnectGoogle: () -> Unit,
  onSignOut: () -> Unit,
  modifier: Modifier = Modifier,
) {
  ElevatedCard(
    shape = MaterialTheme.shapes.medium,
    modifier = modifier.fillMaxWidth().testTag("settings_demo_account_card"),
  ) {
    Column(
      modifier = Modifier.fillMaxWidth().padding(16.dp),
      verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
      ) {
        Box(
          modifier =
            Modifier.size(44.dp)
              .clip(CircleShape)
              .background(MaterialTheme.colorScheme.secondaryContainer),
          contentAlignment = Alignment.Center,
        ) {
          Icon(
            imageVector = Icons.Rounded.Email,
            contentDescription = strings.demoModeTitle,
            tint = MaterialTheme.colorScheme.secondary,
            modifier = Modifier.size(22.dp),
          )
        }

        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
          Text(
            text = strings.demoModeTitle,
            style = MaterialTheme.typography.titleSmall,
            fontWeight = FontWeight.Bold,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
          )
          Text(
            text = demoEmail,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
          )
        }

        Surface(
          shape = MaterialTheme.shapes.small,
          color = StatusWarning.copy(alpha = 0.16f),
        ) {
          Text(
            text = strings.demoModeBadge,
            style = MaterialTheme.typography.labelSmall,
            color = StatusWarning,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
          )
        }
      }

      Text(
        text = strings.demoModeSubtitle,
        style = MaterialTheme.typography.bodySmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
      )

      Button(
        onClick = onConnectGoogle,
        modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp).testTag("demo_connect_google_btn"),
      ) {
        Icon(
          imageVector = AppIcons.CloudUpload,
          contentDescription = null,
          modifier = Modifier.size(18.dp),
        )
        Spacer(modifier = Modifier.size(8.dp))
        Text(strings.demoUpgradeGoogleBtn, fontWeight = FontWeight.SemiBold)
      }

      OutlinedButton(
        onClick = onSignOut,
        modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp).testTag("demo_sign_out_btn"),
      ) {
        Icon(
          imageVector = AppIcons.Logout,
          contentDescription = null,
          modifier = Modifier.size(18.dp),
        )
        Spacer(modifier = Modifier.size(8.dp))
        Text(strings.cloudSignOutBtn)
      }
    }
  }
}

@Composable
fun LocalEmailAccountCard(
  strings: AppStrings,
  displayName: String,
  email: String,
  onConnectGoogle: () -> Unit,
  onSignOut: () -> Unit,
  modifier: Modifier = Modifier,
) {
  ElevatedCard(
    shape = MaterialTheme.shapes.medium,
    modifier = modifier.fillMaxWidth().testTag("settings_email_account_card"),
  ) {
    Column(
      modifier = Modifier.fillMaxWidth().padding(16.dp),
      verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
      Row(
        modifier = Modifier.fillMaxWidth(),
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
            imageVector = AppIcons.VerifiedUser,
            contentDescription = strings.emailAccountTitle,
            tint = MaterialTheme.colorScheme.primary,
            modifier = Modifier.size(22.dp),
          )
        }

        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
          Text(
            text = displayName.ifBlank { strings.emailAccountTitle },
            style = MaterialTheme.typography.titleSmall,
            fontWeight = FontWeight.Bold,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
          )
          Text(
            text = email,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
          )
        }

        Surface(
          shape = MaterialTheme.shapes.small,
          color = StatusSuccess.copy(alpha = 0.14f),
        ) {
          Text(
            text = strings.emailAccountBadge,
            style = MaterialTheme.typography.labelSmall,
            color = StatusSuccess,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
          )
        }
      }

      Text(
        text = strings.emailAccountSubtitle,
        style = MaterialTheme.typography.bodySmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
      )

      Button(
        onClick = onConnectGoogle,
        modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp).testTag("email_connect_google_btn"),
      ) {
        Icon(
          imageVector = AppIcons.CloudUpload,
          contentDescription = null,
          modifier = Modifier.size(18.dp),
        )
        Spacer(modifier = Modifier.size(8.dp))
        Text(strings.demoUpgradeGoogleBtn, fontWeight = FontWeight.SemiBold)
      }

      OutlinedButton(
        onClick = onSignOut,
        modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp).testTag("email_sign_out_btn"),
      ) {
        Icon(
          imageVector = AppIcons.Logout,
          contentDescription = null,
          modifier = Modifier.size(18.dp),
        )
        Spacer(modifier = Modifier.size(8.dp))
        Text(strings.cloudSignOutBtn)
      }
    }
  }
}

