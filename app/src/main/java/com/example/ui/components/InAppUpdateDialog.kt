package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Warning
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.BuildConfig
import com.example.automation.PlayInAppUpdateUiState
import com.example.data.AppUpdateInfo
import com.example.data.AppUpdateState
import com.example.ui.strings.AppStrings
import com.example.ui.theme.AppIcons
import com.example.ui.theme.StatusError
import com.example.ui.theme.StatusSuccess
import com.example.ui.theme.StatusWarning

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun InAppUpdateCenterSheet(
  strings: AppStrings,
  playUpdateState: PlayInAppUpdateUiState,
  manifestUpdateState: AppUpdateState,
  autoCheckUpdates: Boolean,
  onCheckAllUpdates: () -> Unit,
  onStartPlayUpdate: () -> Unit,
  onCompletePlayUpdate: () -> Unit,
  onOpenManifestUpdateLink: (AppUpdateInfo) -> Unit,
  onToggleAutoCheck: (Boolean) -> Unit,
  onDismiss: () -> Unit,
) {
  val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
  val isChecking =
    playUpdateState is PlayInAppUpdateUiState.Checking ||
      manifestUpdateState is AppUpdateState.Checking

  ModalBottomSheet(
    onDismissRequest = onDismiss,
    sheetState = sheetState,
    containerColor = MaterialTheme.colorScheme.surface,
  ) {
    Column(
      modifier =
        Modifier.fillMaxWidth()
          .navigationBarsPadding()
          .verticalScroll(rememberScrollState())
          .padding(horizontal = 20.dp, vertical = 6.dp)
          .padding(bottom = 24.dp),
      verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
      // Sheet Header
      Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
      ) {
        Box(
          modifier =
            Modifier.size(46.dp)
              .clip(RoundedCornerShape(14.dp))
              .background(MaterialTheme.colorScheme.primaryContainer),
          contentAlignment = Alignment.Center,
        ) {
          Icon(
            imageVector = AppIcons.SystemUpdate,
            contentDescription = strings.inAppUpdateTitle,
            tint = MaterialTheme.colorScheme.primary,
            modifier = Modifier.size(24.dp),
          )
        }
        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
          Text(
            text = strings.inAppUpdateTitle,
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onSurface,
          )
          Text(
            text =
              "${strings.currentVersionLabel}: v${BuildConfig.VERSION_NAME} (Build ${BuildConfig.VERSION_CODE})",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )
        }
        IconButton(
          onClick = onDismiss,
          modifier = Modifier.testTag("in_app_update_close_btn"),
        ) {
          Icon(
            imageVector = Icons.Rounded.Close,
            contentDescription = strings.cancel,
          )
        }
      }

      // No-Uninstall Guarantee Banner
      Surface(
        shape = RoundedCornerShape(14.dp),
        color = StatusSuccess.copy(alpha = 0.12f),
        border = BorderStroke(1.dp, StatusSuccess.copy(alpha = 0.28f)),
        modifier = Modifier.fillMaxWidth().testTag("in_app_update_no_uninstall_card"),
      ) {
        Column(
          modifier = Modifier.fillMaxWidth().padding(14.dp),
          verticalArrangement = Arrangement.spacedBy(6.dp),
        ) {
          Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
          ) {
            Icon(
              imageVector = AppIcons.VerifiedUser,
              contentDescription = null,
              tint = StatusSuccess,
              modifier = Modifier.size(18.dp),
            )
            Text(
              text = strings.inAppUpdateNoUninstallBadge,
              style = MaterialTheme.typography.labelLarge,
              fontWeight = FontWeight.Bold,
              color = StatusSuccess,
            )
          }
          Text(
            text = strings.inAppUpdateNoUninstallNote,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurface,
          )
        }
      }

      // Google Play Native In-App Update Section (when Play Update is active)
      PlayInAppUpdateSection(
        strings = strings,
        playUpdateState = playUpdateState,
        onStartPlayUpdate = onStartPlayUpdate,
        onCompletePlayUpdate = onCompletePlayUpdate,
      )

      // Built-In Signed Release Update Status
      when (manifestUpdateState) {
        AppUpdateState.Checking -> {
          Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            LinearProgressIndicator(
              modifier = Modifier.fillMaxWidth(),
              strokeCap = StrokeCap.Round,
            )
            Text(
              text = strings.checkingUpdateLabel,
              style = MaterialTheme.typography.bodySmall,
              color = MaterialTheme.colorScheme.primary,
            )
          }
        }
        is AppUpdateState.UpdateAvailable -> {
          val info = manifestUpdateState.info
          Surface(
            shape = RoundedCornerShape(16.dp),
            color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.5f),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.3f)),
            modifier = Modifier.fillMaxWidth().testTag("in_app_update_manifest_available"),
          ) {
            Column(
              modifier = Modifier.fillMaxWidth().padding(16.dp),
              verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
              Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
              ) {
                Text(
                  text = String.format(strings.updateAvailableTitleFormat, info.displayVersion),
                  style = MaterialTheme.typography.titleSmall,
                  fontWeight = FontWeight.Bold,
                  color = MaterialTheme.colorScheme.onSurface,
                  modifier = Modifier.weight(1f),
                )
                if (info.isMandatory) {
                  Surface(
                    color = StatusError.copy(alpha = 0.16f),
                    shape = CircleShape,
                  ) {
                    Text(
                      text = strings.updateMandatoryBadge,
                      style = MaterialTheme.typography.labelSmall,
                      color = StatusError,
                      fontWeight = FontWeight.Bold,
                      modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                    )
                  }
                }
              }
              if (info.changelog.isNotBlank()) {
                Text(
                  text = "${strings.updateReleaseNotesLabel}:",
                  style = MaterialTheme.typography.labelMedium,
                  fontWeight = FontWeight.SemiBold,
                  color = MaterialTheme.colorScheme.primary,
                )
                Text(
                  text = info.changelog,
                  style = MaterialTheme.typography.bodySmall,
                  color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
              }
              Button(
                onClick = { onOpenManifestUpdateLink(info) },
                modifier =
                  Modifier.fillMaxWidth()
                    .heightIn(min = 48.dp)
                    .testTag("in_app_update_open_release_btn"),
              ) {
                Icon(
                  imageVector = AppIcons.SystemUpdate,
                  contentDescription = null,
                  modifier = Modifier.size(18.dp),
                )
                Spacer(Modifier.width(8.dp))
                Text(text = strings.updateNowBtn, fontWeight = FontWeight.Bold)
              }
            }
          }
        }
        is AppUpdateState.UpToDate -> {
          if (
            playUpdateState !is PlayInAppUpdateUiState.Available &&
              playUpdateState !is PlayInAppUpdateUiState.Downloading &&
              playUpdateState !is PlayInAppUpdateUiState.Downloaded
          ) {
            Surface(
              shape = RoundedCornerShape(14.dp),
              color = StatusSuccess.copy(alpha = 0.12f),
              modifier = Modifier.fillMaxWidth(),
            ) {
              Row(
                modifier = Modifier.fillMaxWidth().padding(14.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp),
              ) {
                Icon(
                  imageVector = Icons.Rounded.CheckCircle,
                  contentDescription = null,
                  tint = StatusSuccess,
                  modifier = Modifier.size(20.dp),
                )
                Text(
                  text = strings.updateUpToDateLabel,
                  style = MaterialTheme.typography.bodyMedium,
                  fontWeight = FontWeight.SemiBold,
                  color = StatusSuccess,
                )
              }
            }
          }
        }
        is AppUpdateState.Error -> {
          Surface(
            shape = RoundedCornerShape(14.dp),
            color = StatusError.copy(alpha = 0.10f),
            modifier = Modifier.fillMaxWidth(),
          ) {
            Row(
              modifier = Modifier.fillMaxWidth().padding(14.dp),
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
              Icon(
                imageVector = Icons.Rounded.Warning,
                contentDescription = null,
                tint = StatusError,
                modifier = Modifier.size(20.dp),
              )
              Text(
                text = String.format(strings.updateCheckFailedToastFormat, manifestUpdateState.message),
                style = MaterialTheme.typography.bodySmall,
                color = StatusError,
              )
            }
          }
        }
        else -> Unit
      }

      Button(
        onClick = onCheckAllUpdates,
        enabled = !isChecking,
        modifier =
          Modifier.fillMaxWidth()
            .heightIn(min = 50.dp)
            .testTag("in_app_update_check_now_btn"),
      ) {
        Icon(
          imageVector = Icons.Rounded.Refresh,
          contentDescription = null,
          modifier = Modifier.size(18.dp),
        )
        Spacer(Modifier.width(8.dp))
        Text(
          text = if (isChecking) strings.checkingUpdateLabel else strings.checkUpdateBtn,
          fontWeight = FontWeight.Bold,
        )
      }

      HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))

      Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
      ) {
        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
          Text(
            text = strings.updateAutoCheckTitle,
            style = MaterialTheme.typography.titleSmall,
            fontWeight = FontWeight.SemiBold,
          )
          Text(
            text = strings.updateAutoCheckDesc,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )
        }
        Switch(
          checked = autoCheckUpdates,
          onCheckedChange = onToggleAutoCheck,
          modifier = Modifier.testTag("in_app_update_auto_check_switch"),
        )
      }
    }
  }
}

@Composable
fun PlayInAppUpdateSection(
  strings: AppStrings,
  playUpdateState: PlayInAppUpdateUiState,
  onStartPlayUpdate: () -> Unit,
  onCompletePlayUpdate: () -> Unit,
  modifier: Modifier = Modifier,
) {
  when (playUpdateState) {
    is PlayInAppUpdateUiState.Available -> {
      Surface(
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.65f),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.35f)),
        modifier = modifier.fillMaxWidth().testTag("play_in_app_update_available_card"),
      ) {
        Column(
          modifier = Modifier.fillMaxWidth().padding(14.dp),
          verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
          Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
          ) {
            Icon(
              imageVector = AppIcons.SystemUpdate,
              contentDescription = null,
              tint = MaterialTheme.colorScheme.primary,
              modifier = Modifier.size(20.dp),
            )
            Text(
              text = strings.inAppUpdatePlayAvailableTitle,
              style = MaterialTheme.typography.titleSmall,
              fontWeight = FontWeight.Bold,
              color = MaterialTheme.colorScheme.onSurface,
            )
          }
          Text(
            text =
              String.format(
                strings.inAppUpdatePlayAvailableDescFormat,
                playUpdateState.availableVersionCode,
              ),
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )
          Button(
            onClick = onStartPlayUpdate,
            modifier =
              Modifier.fillMaxWidth()
                .heightIn(min = 48.dp)
                .testTag("btn_start_play_in_app_update"),
          ) {
            Icon(
              imageVector = AppIcons.SystemUpdate,
              contentDescription = null,
              modifier = Modifier.size(18.dp),
            )
            Spacer(Modifier.width(8.dp))
            Text(text = strings.inAppUpdateStartPlayBtn, fontWeight = FontWeight.Bold)
          }
        }
      }
    }
    is PlayInAppUpdateUiState.Downloading -> {
      Surface(
        shape = RoundedCornerShape(14.dp),
        color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f),
        modifier = modifier.fillMaxWidth().testTag("play_in_app_update_downloading_card"),
      ) {
        Column(
          modifier = Modifier.fillMaxWidth().padding(14.dp),
          verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          Text(
            text =
              String.format(
                strings.inAppUpdatePlayDownloadingFormat,
                playUpdateState.progressPercent,
              ),
            style = MaterialTheme.typography.labelLarge,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.primary,
          )
          LinearProgressIndicator(
            progress = { playUpdateState.progressFraction },
            strokeCap = StrokeCap.Round,
            modifier = Modifier.fillMaxWidth().height(8.dp),
          )
        }
      }
    }
    PlayInAppUpdateUiState.Downloaded -> {
      Surface(
        shape = RoundedCornerShape(16.dp),
        color = StatusSuccess.copy(alpha = 0.14f),
        border = BorderStroke(1.dp, StatusSuccess.copy(alpha = 0.4f)),
        modifier = modifier.fillMaxWidth().testTag("play_in_app_update_ready_card"),
      ) {
        Column(
          modifier = Modifier.fillMaxWidth().padding(14.dp),
          verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
          Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
          ) {
            Icon(
              imageVector = Icons.Rounded.CheckCircle,
              contentDescription = null,
              tint = StatusSuccess,
              modifier = Modifier.size(20.dp),
            )
            Text(
              text = strings.inAppUpdatePlayReadyTitle,
              style = MaterialTheme.typography.titleSmall,
              fontWeight = FontWeight.Bold,
              color = StatusSuccess,
            )
          }
          Text(
            text = strings.inAppUpdatePlayReadyDesc,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurface,
          )
          Button(
            onClick = onCompletePlayUpdate,
            colors =
              ButtonDefaults.buttonColors(
                containerColor = StatusSuccess,
                contentColor = MaterialTheme.colorScheme.onPrimary,
              ),
            modifier =
              Modifier.fillMaxWidth()
                .heightIn(min = 48.dp)
                .testTag("btn_complete_play_in_app_update"),
          ) {
            Text(text = strings.inAppUpdateRestartInstallBtn, fontWeight = FontWeight.Bold)
          }
        }
      }
    }
    PlayInAppUpdateUiState.Installing -> {
      Surface(
        shape = RoundedCornerShape(14.dp),
        color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.55f),
        modifier = modifier.fillMaxWidth(),
      ) {
        Column(
          modifier = Modifier.fillMaxWidth().padding(14.dp),
          verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          Text(
            text = strings.inAppUpdateInstallingLabel,
            style = MaterialTheme.typography.labelLarge,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.primary,
          )
          LinearProgressIndicator(
            strokeCap = StrokeCap.Round,
            modifier = Modifier.fillMaxWidth().height(8.dp),
          )
        }
      }
    }
    else -> Unit
  }
}

@Composable
fun DashboardPlayUpdateBanner(
  strings: AppStrings,
  playUpdateState: PlayInAppUpdateUiState,
  onStartPlayUpdate: () -> Unit,
  onCompletePlayUpdate: () -> Unit,
  modifier: Modifier = Modifier,
) {
  when (playUpdateState) {
    is PlayInAppUpdateUiState.Available,
    is PlayInAppUpdateUiState.Downloading,
    PlayInAppUpdateUiState.Downloaded,
    PlayInAppUpdateUiState.Installing -> {
      PlayInAppUpdateSection(
        strings = strings,
        playUpdateState = playUpdateState,
        onStartPlayUpdate = onStartPlayUpdate,
        onCompletePlayUpdate = onCompletePlayUpdate,
        modifier = modifier,
      )
    }
    else -> Unit
  }
}
