package com.example.ui.components

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.widget.Toast
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Email
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.Phone
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.Warning
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.BuildConfig
import com.example.automation.AppUpdateManager
import com.example.automation.PlayInAppUpdateUiState
import com.example.data.AppUpdateInfo
import com.example.data.AppUpdateState
import com.example.data.DeveloperInfo
import com.example.data.WebUrlUtils
import com.example.ui.strings.AppStrings
import com.example.ui.theme.AppIcons
import com.example.ui.theme.StatusError
import com.example.ui.theme.StatusSuccess
import com.example.ui.theme.StatusWarning

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun AppUpdateCard(
  strings: AppStrings,
  updateCheckUrl: String,
  autoCheckUpdates: Boolean,
  updateState: AppUpdateState,
  playUpdateState: PlayInAppUpdateUiState = PlayInAppUpdateUiState.Idle,
  onCheckForUpdate: () -> Unit,
  onStartPlayUpdate: () -> Unit = {},
  onCompletePlayUpdate: () -> Unit = {},
  onSaveUpdateUrl: (String) -> Unit,
  onToggleAutoCheck: (Boolean) -> Unit,
  onOpenUpdateLink: (AppUpdateInfo) -> Unit,
  modifier: Modifier = Modifier,
) {
  var showConfigDialog by remember { mutableStateOf(false) }
  var hiddenConfigTapCount by remember { mutableStateOf(0) }

  ElevatedCard(
    shape = MaterialTheme.shapes.large,
    modifier = modifier.fillMaxWidth().testTag("settings_app_update_card"),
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
        val accentColor =
          when (updateState) {
            is AppUpdateState.UpdateAvailable -> StatusWarning
            is AppUpdateState.UpToDate -> StatusSuccess
            is AppUpdateState.Error -> StatusError
            else -> MaterialTheme.colorScheme.primary
          }
        Box(
          modifier =
            Modifier.size(44.dp)
              .clip(RoundedCornerShape(14.dp))
              .background(accentColor.copy(alpha = 0.14f)),
          contentAlignment = Alignment.Center,
        ) {
          Icon(
            imageVector =
              when (updateState) {
                is AppUpdateState.UpToDate -> Icons.Rounded.CheckCircle
                is AppUpdateState.Error -> Icons.Rounded.Warning
                else -> Icons.Rounded.Refresh
              },
            contentDescription = strings.appUpdateSectionTitle,
            tint = accentColor,
            modifier = Modifier.size(22.dp),
          )
        }
        Column(
          modifier = Modifier.weight(1f),
          verticalArrangement = Arrangement.spacedBy(2.dp),
        ) {
          Text(
            text = strings.appUpdateSectionTitle,
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
          )
          Text(
            text =
              "${strings.currentVersionLabel}: v${BuildConfig.VERSION_NAME} (Build ${BuildConfig.VERSION_CODE})",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier =
              Modifier.clickable {
                hiddenConfigTapCount++
                if (hiddenConfigTapCount >= 5) {
                  hiddenConfigTapCount = 0
                  showConfigDialog = true
                }
              },
          )
        }
        if (
          updateState is AppUpdateState.UpdateAvailable ||
            playUpdateState is PlayInAppUpdateUiState.Available ||
            playUpdateState is PlayInAppUpdateUiState.Downloaded
        ) {
          Surface(
            color = StatusWarning.copy(alpha = 0.16f),
            shape = RoundedCornerShape(999.dp),
          ) {
            Text(
              text = strings.updateAvailableBadge,
              style = MaterialTheme.typography.labelSmall,
              fontWeight = FontWeight.SemiBold,
              color = StatusWarning,
              modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
            )
          }
        }
      }

      // Direct Play In-App Update Section (when available/downloading/ready to restart)
      PlayInAppUpdateSection(
        strings = strings,
        playUpdateState = playUpdateState,
        onStartPlayUpdate = onStartPlayUpdate,
        onCompletePlayUpdate = onCompletePlayUpdate,
      )

      when (updateState) {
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
          val info = updateState.info
          Surface(
            shape = RoundedCornerShape(14.dp),
            color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.25f)),
            modifier = Modifier.fillMaxWidth(),
          ) {
            Column(
              modifier = Modifier.fillMaxWidth().padding(14.dp),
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
                    color = StatusError.copy(alpha = 0.15f),
                    shape = RoundedCornerShape(999.dp),
                  ) {
                    Text(
                      text = strings.updateMandatoryBadge,
                      style = MaterialTheme.typography.labelSmall,
                      color = StatusError,
                      fontWeight = FontWeight.SemiBold,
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
                onClick = { onOpenUpdateLink(info) },
                modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp).testTag("btn_update_now"),
              ) {
                Icon(
                  imageVector = AppIcons.Public,
                  contentDescription = null,
                  modifier = Modifier.size(18.dp),
                )
                Spacer(Modifier.width(8.dp))
                Text(text = strings.updateNowBtn, fontWeight = FontWeight.SemiBold)
              }
            }
          }
        }
        is AppUpdateState.UpToDate -> {
          Surface(
            shape = RoundedCornerShape(12.dp),
            color = StatusSuccess.copy(alpha = 0.12f),
            modifier = Modifier.fillMaxWidth(),
          ) {
            Row(
              modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 10.dp),
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
              Icon(
                imageVector = Icons.Rounded.CheckCircle,
                contentDescription = null,
                tint = StatusSuccess,
                modifier = Modifier.size(18.dp),
              )
              Text(
                text = strings.updateUpToDateLabel,
                style = MaterialTheme.typography.bodySmall,
                fontWeight = FontWeight.Medium,
                color = StatusSuccess,
              )
            }
          }
        }
        AppUpdateState.NotConfigured -> {
          Surface(
            shape = RoundedCornerShape(12.dp),
            color = StatusWarning.copy(alpha = 0.10f),
            modifier = Modifier.fillMaxWidth(),
          ) {
            Column(
              modifier = Modifier.fillMaxWidth().padding(12.dp),
              verticalArrangement = Arrangement.spacedBy(4.dp),
            ) {
              Text(
                text = strings.updateNotConfiguredTitle,
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.SemiBold,
                color = StatusWarning,
              )
              Text(
                text = strings.updateNotConfiguredDesc,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
              )
            }
          }
        }
        is AppUpdateState.Error -> {
          Surface(
            shape = RoundedCornerShape(12.dp),
            color = StatusError.copy(alpha = 0.10f),
            modifier = Modifier.fillMaxWidth(),
          ) {
            Column(
              modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 10.dp),
              verticalArrangement = Arrangement.spacedBy(6.dp),
            ) {
              Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
              ) {
                Icon(
                  imageVector = Icons.Rounded.Warning,
                  contentDescription = null,
                  tint = StatusError,
                  modifier = Modifier.size(18.dp),
                )
                Text(
                  text = String.format(strings.updateCheckFailedToastFormat, updateState.message),
                  style = MaterialTheme.typography.bodySmall,
                  color = StatusError,
                )
              }
              TextButton(
                onClick = { showConfigDialog = true },
                modifier = Modifier.heightIn(min = 48.dp).testTag("btn_configure_update_url_on_error"),
              ) {
                Text(strings.updateConfigureUrlBtn)
              }
            }
          }
        }
        AppUpdateState.Idle -> {
          Text(
            text = strings.appUpdateSubtitle,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )
        }
      }

      Surface(
        shape = RoundedCornerShape(12.dp),
        color = StatusSuccess.copy(alpha = 0.12f),
        modifier = Modifier.fillMaxWidth().testTag("update_hidden_source_active_badge"),
      ) {
        Column(
          modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 10.dp),
          verticalArrangement = Arrangement.spacedBy(4.dp),
        ) {
          Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
          ) {
            Icon(
              imageVector = AppIcons.VerifiedUser,
              contentDescription = null,
              tint = StatusSuccess,
              modifier = Modifier.size(16.dp),
            )
            Text(
              text = strings.inAppUpdateNoUninstallBadge,
              style = MaterialTheme.typography.labelMedium,
              fontWeight = FontWeight.Bold,
              color = StatusSuccess,
            )
          }
          Text(
            text = strings.inAppUpdateNoUninstallNote,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )
        }
      }

      Button(
        onClick = onCheckForUpdate,
        enabled = updateState !is AppUpdateState.Checking,
        modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp).testTag("btn_check_app_update"),
      ) {
        Icon(
          imageVector = Icons.Rounded.Refresh,
          contentDescription = null,
          modifier = Modifier.size(18.dp),
        )
        Spacer(Modifier.width(8.dp))
        Text(text = strings.checkUpdateBtn, fontWeight = FontWeight.SemiBold)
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
          modifier = Modifier.testTag("switch_auto_check_updates"),
        )
      }
    }
  }

  if (showConfigDialog) {
    UpdateSourceConfigDialog(
      strings = strings,
      initialUrl = updateCheckUrl,
      onDismiss = { showConfigDialog = false },
      onSave = { url ->
        onSaveUpdateUrl(url)
        showConfigDialog = false
      },
    )
  }
}

@Composable
private fun UpdateSourceConfigDialog(
  strings: AppStrings,
  initialUrl: String,
  onDismiss: () -> Unit,
  onSave: (String) -> Unit,
) {
  val context = LocalContext.current
  var urlInput by remember(initialUrl) { mutableStateOf(initialUrl) }

  AlertDialog(
    onDismissRequest = onDismiss,
    title = { Text(strings.updateUrlDialogTitle) },
    text = {
      Column(
        modifier = Modifier.fillMaxWidth().verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(12.dp),
      ) {
        Text(
          text = strings.updateUrlDialogDesc,
          style = MaterialTheme.typography.bodySmall,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        OutlinedTextField(
          value = urlInput,
          onValueChange = { urlInput = it },
          label = { Text(strings.updateUrlInputLabel) },
          placeholder = { Text(strings.updateUrlInputHint) },
          singleLine = true,
          modifier = Modifier.fillMaxWidth().testTag("input_update_source_url"),
        )
        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
          Text(
            text = strings.updateSampleJsonLabel,
            style = MaterialTheme.typography.labelMedium,
            fontWeight = FontWeight.SemiBold,
            color = MaterialTheme.colorScheme.primary,
          )
          Surface(
            shape = RoundedCornerShape(10.dp),
            color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f),
            modifier = Modifier.fillMaxWidth(),
          ) {
            Text(
              text = AppUpdateManager.SAMPLE_UPDATE_JSON,
              style = MaterialTheme.typography.labelSmall,
              fontFamily = FontFamily.Monospace,
              color = MaterialTheme.colorScheme.onSurface,
              modifier = Modifier.padding(10.dp),
            )
          }
          OutlinedButton(
            onClick = {
              copyToClipboard(context, "update_json", AppUpdateManager.SAMPLE_UPDATE_JSON)
              Toast.makeText(context, strings.copiedToClipboardToast, Toast.LENGTH_SHORT).show()
            },
            modifier = Modifier.heightIn(min = 48.dp).testTag("btn_copy_sample_update_json"),
          ) {
            Icon(
              imageVector = AppIcons.ContentCopy,
              contentDescription = null,
              modifier = Modifier.size(16.dp),
            )
            Spacer(Modifier.width(6.dp))
            Text(strings.updateCopySampleJsonBtn)
          }
        }
      }
    },
    confirmButton = {
      Button(
        onClick = { onSave(urlInput) },
        modifier = Modifier.heightIn(min = 48.dp).testTag("btn_save_update_url"),
      ) {
        Text(strings.updateSaveUrlBtn)
      }
    },
    dismissButton = {
      TextButton(
        onClick = onDismiss,
        modifier = Modifier.heightIn(min = 48.dp).testTag("btn_cancel_update_url"),
      ) {
        Text(strings.cancel)
      }
    },
  )
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun DeveloperDetailsCard(
  strings: AppStrings,
  developerInfo: DeveloperInfo,
  onSaveDeveloperInfo: (DeveloperInfo) -> Unit,
  modifier: Modifier = Modifier,
) {
  val context = LocalContext.current
  var showEditDialog by remember { mutableStateOf(false) }

  val initials =
    remember(developerInfo.name) {
      val chars =
        developerInfo.name
          .trim()
          .split(Regex("""\s+"""))
          .filter { it.isNotBlank() }
          .mapNotNull { token -> token.firstOrNull { ch -> ch.isLetterOrDigit() } }
      when {
        chars.size >= 2 -> "${chars.first()}${chars.last()}"
        chars.size == 1 -> chars.first().toString()
        else -> "MR"
      }
    }

  ElevatedCard(
    shape = MaterialTheme.shapes.large,
    modifier = modifier.fillMaxWidth().testTag("settings_developer_details_card"),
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
            Modifier.size(48.dp)
              .clip(CircleShape)
              .background(
                Brush.linearGradient(
                  listOf(
                    MaterialTheme.colorScheme.primary,
                    MaterialTheme.colorScheme.secondary,
                  )
                )
              ),
          contentAlignment = Alignment.Center,
        ) {
          Text(
            text = initials,
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onPrimary,
          )
        }
        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
          Text(
            text = developerInfo.name,
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
          )
          Text(
            text = developerInfo.role,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
          )
        }
        OutlinedButton(
          onClick = { showEditDialog = true },
          modifier = Modifier.heightIn(min = 48.dp).testTag("btn_edit_developer_info"),
        ) {
          Icon(
            imageVector = Icons.Rounded.Edit,
            contentDescription = strings.developerEditBtn,
            modifier = Modifier.size(16.dp),
          )
          Spacer(Modifier.width(4.dp))
          Text(strings.developerEditBtn)
        }
      }

      HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))

      Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        if (developerInfo.email.isNotBlank()) {
          DeveloperInfoRow(
            icon = Icons.Rounded.Email,
            label = strings.developerEmailLabel,
            value = developerInfo.email,
            onCopy = {
              copyToClipboard(context, "dev_email", developerInfo.email)
              Toast.makeText(context, strings.copiedToClipboardToast, Toast.LENGTH_SHORT).show()
            },
            copyTag = "btn_copy_dev_email",
            copyContentDesc = strings.copyBtn,
          )
        }
        if (developerInfo.phone.isNotBlank()) {
          DeveloperInfoRow(
            icon = Icons.Rounded.Phone,
            label = strings.developerPhoneLabel,
            value = developerInfo.phone,
            onCopy = {
              copyToClipboard(context, "dev_phone", developerInfo.phone)
              Toast.makeText(context, strings.copiedToClipboardToast, Toast.LENGTH_SHORT).show()
            },
            copyTag = "btn_copy_dev_phone",
            copyContentDesc = strings.copyBtn,
          )
        }
        if (developerInfo.website.isNotBlank()) {
          DeveloperInfoRow(
            icon = AppIcons.Public,
            label = strings.developerWebsiteLabel,
            value = developerInfo.website,
            onCopy = {
              copyToClipboard(context, "dev_website", developerInfo.website)
              Toast.makeText(context, strings.copiedToClipboardToast, Toast.LENGTH_SHORT).show()
            },
            copyTag = "btn_copy_dev_website",
            copyContentDesc = strings.copyBtn,
          )
        }
        DeveloperInfoRow(
          icon = Icons.Rounded.Info,
          label = strings.developerPackageLabel,
          value = "${BuildConfig.APPLICATION_ID} • v${BuildConfig.VERSION_NAME} (${BuildConfig.VERSION_CODE})",
          onCopy = {
            copyToClipboard(context, "app_package", BuildConfig.APPLICATION_ID)
            Toast.makeText(context, strings.copiedToClipboardToast, Toast.LENGTH_SHORT).show()
          },
          copyTag = "btn_copy_app_package",
          copyContentDesc = strings.copyBtn,
        )
      }

      val hasAnyAction =
        developerInfo.email.isNotBlank() ||
          developerInfo.phone.isNotBlank() ||
          WebUrlUtils.isValid(developerInfo.website)

      if (hasAnyAction) {
        FlowRow(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.spacedBy(8.dp),
          verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          if (developerInfo.email.isNotBlank()) {
            FilledTonalButton(
              onClick = {
                val intent =
                  Intent(Intent.ACTION_SENDTO, Uri.parse("mailto:${developerInfo.email}")).apply {
                    putExtra(Intent.EXTRA_SUBJECT, "${strings.appTitle} v${BuildConfig.VERSION_NAME}")
                    addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                  }
                if (!launchSafeIntent(context, intent)) {
                  Toast.makeText(context, strings.developerActionUnavailableToast, Toast.LENGTH_SHORT)
                    .show()
                }
              },
              modifier = Modifier.heightIn(min = 48.dp).testTag("btn_dev_email"),
            ) {
              Icon(Icons.Rounded.Email, contentDescription = null, modifier = Modifier.size(16.dp))
              Spacer(Modifier.width(6.dp))
              Text(strings.developerEmailActionBtn)
            }
          }
          if (developerInfo.phone.isNotBlank()) {
            FilledTonalButton(
              onClick = {
                val intent =
                  Intent(Intent.ACTION_DIAL, Uri.parse("tel:${developerInfo.phone}")).apply {
                    addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                  }
                if (!launchSafeIntent(context, intent)) {
                  Toast.makeText(context, strings.developerActionUnavailableToast, Toast.LENGTH_SHORT)
                    .show()
                }
              },
              modifier = Modifier.heightIn(min = 48.dp).testTag("btn_dev_call"),
            ) {
              Icon(Icons.Rounded.Phone, contentDescription = null, modifier = Modifier.size(16.dp))
              Spacer(Modifier.width(6.dp))
              Text(strings.developerCallActionBtn)
            }
          }
          if (WebUrlUtils.isValid(developerInfo.website)) {
            FilledTonalButton(
              onClick = {
                val opened = AppUpdateManager.openUpdateUrl(context, developerInfo.website)
                if (!opened) {
                  Toast.makeText(context, strings.developerActionUnavailableToast, Toast.LENGTH_SHORT)
                    .show()
                }
              },
              modifier = Modifier.heightIn(min = 48.dp).testTag("btn_dev_website"),
            ) {
              Icon(AppIcons.Public, contentDescription = null, modifier = Modifier.size(16.dp))
              Spacer(Modifier.width(6.dp))
              Text(strings.developerWebsiteActionBtn)
            }
          }
        }
      }
    }
  }

  if (showEditDialog) {
    EditDeveloperInfoDialog(
      strings = strings,
      initialInfo = developerInfo,
      onDismiss = { showEditDialog = false },
      onSave = { updated ->
        onSaveDeveloperInfo(updated)
        showEditDialog = false
      },
    )
  }
}

@Composable
private fun DeveloperInfoRow(
  icon: ImageVector,
  label: String,
  value: String,
  onCopy: () -> Unit,
  copyTag: String,
  copyContentDesc: String,
) {
  Row(
    modifier = Modifier.fillMaxWidth(),
    verticalAlignment = Alignment.CenterVertically,
    horizontalArrangement = Arrangement.spacedBy(10.dp),
  ) {
    Icon(
      imageVector = icon,
      contentDescription = label,
      tint = MaterialTheme.colorScheme.primary,
      modifier = Modifier.size(18.dp),
    )
    Column(modifier = Modifier.weight(1f)) {
      Text(
        text = label,
        style = MaterialTheme.typography.labelSmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
      )
      Text(
        text = value,
        style = MaterialTheme.typography.bodySmall,
        fontWeight = FontWeight.Medium,
        maxLines = 2,
        overflow = TextOverflow.Ellipsis,
      )
    }
    IconButton(
      onClick = onCopy,
      modifier = Modifier.size(48.dp).testTag(copyTag),
    ) {
      Icon(
        imageVector = AppIcons.ContentCopy,
        contentDescription = copyContentDesc,
        tint = MaterialTheme.colorScheme.onSurfaceVariant,
        modifier = Modifier.size(18.dp),
      )
    }
  }
}

@Composable
private fun EditDeveloperInfoDialog(
  strings: AppStrings,
  initialInfo: DeveloperInfo,
  onDismiss: () -> Unit,
  onSave: (DeveloperInfo) -> Unit,
) {
  var name by remember(initialInfo) { mutableStateOf(initialInfo.name) }
  var role by remember(initialInfo) { mutableStateOf(initialInfo.role) }
  var email by remember(initialInfo) { mutableStateOf(initialInfo.email) }
  var phone by remember(initialInfo) { mutableStateOf(initialInfo.phone) }
  var website by remember(initialInfo) { mutableStateOf(initialInfo.website) }

  AlertDialog(
    onDismissRequest = onDismiss,
    title = { Text(strings.developerEditDialogTitle) },
    text = {
      Column(
        modifier = Modifier.fillMaxWidth().verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(10.dp),
      ) {
        OutlinedTextField(
          value = name,
          onValueChange = { name = it },
          label = { Text(strings.developerNameLabel) },
          singleLine = true,
          modifier = Modifier.fillMaxWidth().testTag("input_dev_name"),
        )
        OutlinedTextField(
          value = role,
          onValueChange = { role = it },
          label = { Text(strings.developerRoleLabel) },
          singleLine = true,
          modifier = Modifier.fillMaxWidth().testTag("input_dev_role"),
        )
        OutlinedTextField(
          value = email,
          onValueChange = { email = it },
          label = { Text(strings.developerEmailLabel) },
          singleLine = true,
          modifier = Modifier.fillMaxWidth().testTag("input_dev_email"),
        )
        OutlinedTextField(
          value = phone,
          onValueChange = { phone = it },
          label = { Text(strings.developerPhoneLabel) },
          singleLine = true,
          modifier = Modifier.fillMaxWidth().testTag("input_dev_phone"),
        )
        OutlinedTextField(
          value = website,
          onValueChange = { website = it },
          label = { Text(strings.developerWebsiteLabel) },
          placeholder = { Text("https://example.com") },
          singleLine = true,
          modifier = Modifier.fillMaxWidth().testTag("input_dev_website"),
        )
      }
    },
    confirmButton = {
      Button(
        onClick = {
          onSave(
            DeveloperInfo(
              name = name,
              role = role,
              email = email,
              phone = phone,
              website = website,
            )
          )
        },
        modifier = Modifier.heightIn(min = 48.dp).testTag("btn_save_developer_info"),
      ) {
        Text(strings.developerSaveBtn)
      }
    },
    dismissButton = {
      TextButton(
        onClick = onDismiss,
        modifier = Modifier.heightIn(min = 48.dp).testTag("btn_cancel_developer_info"),
      ) {
        Text(strings.cancel)
      }
    },
  )
}

@Composable
fun DashboardUpdateAvailableBanner(
  strings: AppStrings,
  updateInfo: AppUpdateInfo,
  onUpdateNow: () -> Unit,
  modifier: Modifier = Modifier,
) {
  Surface(
    shape = RoundedCornerShape(18.dp),
    color = StatusWarning.copy(alpha = 0.14f),
    border = BorderStroke(1.dp, StatusWarning.copy(alpha = 0.45f)),
    modifier = modifier.fillMaxWidth().testTag("dash_update_available_banner"),
  ) {
    Row(
      modifier = Modifier.fillMaxWidth().padding(14.dp),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
      Box(
        modifier =
          Modifier.size(40.dp)
            .clip(RoundedCornerShape(12.dp))
            .background(StatusWarning.copy(alpha = 0.22f)),
        contentAlignment = Alignment.Center,
      ) {
        Icon(
          imageVector = Icons.Rounded.Refresh,
          contentDescription = strings.updateAvailableBadge,
          tint = StatusWarning,
          modifier = Modifier.size(22.dp),
        )
      }
      Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
        Text(
          text = String.format(strings.dashUpdateBannerTitleFormat, updateInfo.displayVersion),
          style = MaterialTheme.typography.titleSmall,
          fontWeight = FontWeight.Bold,
          maxLines = 1,
          overflow = TextOverflow.Ellipsis,
        )
        Text(
          text =
            updateInfo.changelog.ifBlank { strings.dashUpdateBannerSubtitle },
          style = MaterialTheme.typography.bodySmall,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
          maxLines = 2,
          overflow = TextOverflow.Ellipsis,
        )
      }
      Button(
        onClick = onUpdateNow,
        colors =
          ButtonDefaults.buttonColors(
            containerColor = MaterialTheme.colorScheme.primary,
            contentColor = MaterialTheme.colorScheme.onPrimary,
          ),
        modifier = Modifier.heightIn(min = 48.dp).testTag("dash_btn_update_now"),
      ) {
        Text(text = strings.updateNowBtn, fontWeight = FontWeight.SemiBold)
      }
    }
  }
}

private fun copyToClipboard(context: Context, label: String, text: String) {
  val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager
  clipboard?.setPrimaryClip(ClipData.newPlainText(label, text))
}

private fun launchSafeIntent(context: Context, intent: Intent): Boolean =
  try {
    context.startActivity(intent)
    true
  } catch (_: Exception) {
    false
  }

@Composable
fun DeveloperSignatureBar(
  strings: AppStrings,
  developerInfo: DeveloperInfo,
  onClick: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val initials =
    remember(developerInfo.name) {
      val chars =
        developerInfo.name
          .trim()
          .split(Regex("""\s+"""))
          .filter { it.isNotBlank() }
          .mapNotNull { token -> token.firstOrNull { ch -> ch.isLetterOrDigit() } }
      when {
        chars.size >= 2 -> "${chars.first()}${chars.last()}"
        chars.size == 1 -> chars.first().toString()
        else -> "MR"
      }
    }

  Surface(
    onClick = onClick,
    color = MaterialTheme.colorScheme.surface,
    tonalElevation = 1.dp,
    modifier = modifier.fillMaxWidth().heightIn(min = 48.dp).testTag("global_developer_signature_bar"),
  ) {
    Column(modifier = Modifier.fillMaxWidth()) {
      HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.45f))
      Row(
        modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp),
      ) {
        Box(
          modifier =
            Modifier.size(30.dp)
              .clip(CircleShape)
              .background(MaterialTheme.colorScheme.primary),
          contentAlignment = Alignment.Center,
        ) {
          Text(
            text = initials,
            style = MaterialTheme.typography.labelSmall,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onPrimary,
          )
        }
        Column(modifier = Modifier.weight(1f)) {
          Text(
            text = "${strings.developedByLabel}: ${developerInfo.name}",
            style = MaterialTheme.typography.labelMedium,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onSurface,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
          )
          if (developerInfo.email.isNotBlank()) {
            Text(
              text = developerInfo.email,
              style = MaterialTheme.typography.labelSmall,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
              maxLines = 1,
              overflow = TextOverflow.Ellipsis,
            )
          }
        }
        Surface(
          shape = CircleShape,
          color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.75f),
        ) {
          Text(
            text = "v${BuildConfig.VERSION_NAME}",
            style = MaterialTheme.typography.labelSmall,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onPrimaryContainer,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
          )
        }
      }
    }
  }
}

@Composable
fun DeveloperQuickInfoDialog(
  strings: AppStrings,
  developerInfo: DeveloperInfo,
  onSaveDeveloperInfo: (DeveloperInfo) -> Unit,
  onDismiss: () -> Unit,
) {
  AlertDialog(
    onDismissRequest = onDismiss,
    title = { Text(strings.developerSectionTitle) },
    text = {
      Column(modifier = Modifier.fillMaxWidth().verticalScroll(rememberScrollState())) {
        DeveloperDetailsCard(
          strings = strings,
          developerInfo = developerInfo,
          onSaveDeveloperInfo = onSaveDeveloperInfo,
        )
      }
    },
    confirmButton = {
      TextButton(
        onClick = onDismiss,
        modifier = Modifier.heightIn(min = 48.dp).testTag("btn_close_dev_quick_dialog"),
      ) {
        Text(strings.confirmOk)
      }
    },
  )
}
