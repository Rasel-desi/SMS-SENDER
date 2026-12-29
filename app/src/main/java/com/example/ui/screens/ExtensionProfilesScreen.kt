package com.example.ui.screens

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Clear
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.automation.SimSlotResolver
import com.example.automation.SmsForwarder
import com.example.data.ExtensionProfileEntity
import com.example.ui.MainUiState
import com.example.ui.theme.AppIcons
import com.example.ui.theme.AppSelectionStyles
import com.example.ui.theme.StatusError
import com.example.ui.theme.StatusSuccess

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ExtensionProfilesScreen(
  uiState: MainUiState,
  onSaveDefaultServerUrl: (String) -> Unit,
  onOpenWebhookConfig: () -> Unit,
  onToggleProfile: (ExtensionProfileEntity, Boolean) -> Unit,
  onTestProfileOtp: (ExtensionProfileEntity) -> Unit,
  onEditProfile: (ExtensionProfileEntity) -> Unit,
  onDeleteProfile: (ExtensionProfileEntity) -> Unit,
  onCreateNewProfile: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val strings = uiState.strings
  val context = LocalContext.current
  var serverUrlDraft by rememberSaveable { mutableStateOf(uiState.defaultExtensionWebhookUrl) }
  LaunchedEffect(uiState.defaultExtensionWebhookUrl) {
    if (serverUrlDraft != uiState.defaultExtensionWebhookUrl) {
      serverUrlDraft = uiState.defaultExtensionWebhookUrl
    }
  }

  var searchQuery by rememberSaveable { mutableStateOf("") }
  var showRouteTester by rememberSaveable { mutableStateOf(false) }
  var sampleSimSlot by rememberSaveable { mutableIntStateOf(1) }
  var sampleSender by rememberSaveable { mutableStateOf("IVAC-BD") }
  var sampleBody by rememberSaveable { mutableStateOf("Your OTP is 482910 for application BGDC101") }
  var pendingDeleteProfile by remember { mutableStateOf<ExtensionProfileEntity?>(null) }

  val filteredProfiles =
    remember(uiState.extensionProfiles, searchQuery) {
      val q = searchQuery.trim()
      if (q.isEmpty()) {
        uiState.extensionProfiles
      } else {
        uiState.extensionProfiles.filter {
          it.profileName.contains(q, ignoreCase = true) ||
            it.pairingCode.contains(q, ignoreCase = true) ||
            it.senderFilter.contains(q, ignoreCase = true) ||
            it.keywordFilter.contains(q, ignoreCase = true)
        }
      }
    }

  val testerMatches =
    remember(uiState.extensionProfiles, sampleSimSlot, sampleSender, sampleBody) {
      SmsForwarder.selectMatchingExtensionProfiles(
        profiles = uiState.extensionProfiles,
        sender = sampleSender,
        body = sampleBody,
        simSlotIndex = sampleSimSlot,
      )
    }

  Box(modifier = modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
    LazyColumn(
      modifier = Modifier.fillMaxSize().widthIn(max = 720.dp),
      contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 96.dp),
      verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
      item {
        ElevatedCard(shape = MaterialTheme.shapes.large, modifier = Modifier.fillMaxWidth()) {
          Column(
            modifier = Modifier.fillMaxWidth().padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
          ) {
            Row(
              modifier = Modifier.fillMaxWidth(),
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
              Icon(
                imageVector = AppIcons.Public,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
              )
              Column(modifier = Modifier.weight(1f)) {
                Text(
                  text = strings.dashExtensionBannerTitle,
                  style = MaterialTheme.typography.titleMedium,
                  fontWeight = FontWeight.Bold,
                )
                Text(
                  text = strings.dashExtensionBannerSubtitle,
                  style = MaterialTheme.typography.bodySmall,
                  color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
              }
            }

            Text(
              text = strings.extQuickSetupTip,
              style = MaterialTheme.typography.labelMedium,
              color = MaterialTheme.colorScheme.primary,
              fontWeight = FontWeight.Medium,
            )

            OutlinedTextField(
              value = serverUrlDraft,
              onValueChange = { serverUrlDraft = it },
              label = { Text(strings.extDefaultServerUrlLabel) },
              placeholder = { Text(strings.extDefaultServerUrlHint) },
              singleLine = true,
              modifier = Modifier.fillMaxWidth().testTag("ext_default_server_url_input"),
            )

            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
              Button(
                onClick = { onSaveDefaultServerUrl(serverUrlDraft) },
                modifier = Modifier.weight(1f).heightIn(min = 48.dp).testTag("ext_save_server_url_btn"),
              ) {
                Text(strings.extSaveServerUrlBtn)
              }
              OutlinedButton(
                onClick = onOpenWebhookConfig,
                modifier = Modifier.heightIn(min = 48.dp).testTag("ext_open_webhook_config_btn"),
              ) {
                Icon(
                  imageVector = Icons.Rounded.Settings,
                  contentDescription = null,
                  modifier = Modifier.size(16.dp),
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(strings.webhookApiConfigBtn, maxLines = 1)
              }
            }
          }
        }
      }

      if (uiState.extensionProfiles.isNotEmpty()) {
        item {
          ElevatedCard(shape = MaterialTheme.shapes.medium, modifier = Modifier.fillMaxWidth()) {
            Column(
              modifier = Modifier.fillMaxWidth().padding(14.dp),
              verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
              Row(
                modifier =
                  Modifier.fillMaxWidth()
                    .clickable { showRouteTester = !showRouteTester }
                    .testTag("ext_route_tester_toggle"),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
              ) {
                Column(modifier = Modifier.weight(1f)) {
                  Text(
                    text = strings.extRouteTesterTitle,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.SemiBold,
                  )
                  Text(
                    text = strings.extRouteTesterDesc,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                  )
                }
                TextButton(onClick = { showRouteTester = !showRouteTester }) {
                  Text(if (showRouteTester) "▲" else "▼")
                }
              }

              if (showRouteTester) {
                FlowRow(
                  horizontalArrangement = Arrangement.spacedBy(6.dp),
                  verticalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                  listOf(
                    1 to strings.simSlot1,
                    2 to strings.simSlot2,
                    SimSlotResolver.SOURCE_WHATSAPP to strings.incomingSourceWhatsApp,
                  ).forEach { (slot, label) ->
                    val isSelected = sampleSimSlot == slot
                    FilterChip(
                      selected = isSelected,
                      onClick = { sampleSimSlot = slot },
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
                    )
                  }
                }
                OutlinedTextField(
                  value = sampleSender,
                  onValueChange = { sampleSender = it },
                  label = { Text(strings.sampleSenderLabel) },
                  singleLine = true,
                  modifier = Modifier.fillMaxWidth().testTag("ext_tester_sender_input"),
                )
                OutlinedTextField(
                  value = sampleBody,
                  onValueChange = { sampleBody = it },
                  label = { Text(strings.sampleBodyLabel) },
                  minLines = 2,
                  modifier = Modifier.fillMaxWidth().testTag("ext_tester_body_input"),
                )
                val matchedText =
                  if (testerMatches.isEmpty()) {
                    strings.extRouteTesterNoMatch
                  } else {
                    String.format(
                      strings.extRouteTesterMatchedFormat,
                      testerMatches.joinToString(", ") { "${it.profileName} [${it.pairingCode}]" },
                    )
                  }
                Surface(
                  shape = MaterialTheme.shapes.small,
                  color =
                    if (testerMatches.isNotEmpty()) StatusSuccess.copy(alpha = 0.14f)
                    else MaterialTheme.colorScheme.surfaceVariant,
                  modifier = Modifier.fillMaxWidth(),
                ) {
                  Row(
                    modifier = Modifier.fillMaxWidth().padding(10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                  ) {
                    Icon(
                      imageVector = Icons.Rounded.CheckCircle,
                      contentDescription = null,
                      tint =
                        if (testerMatches.isNotEmpty()) StatusSuccess
                        else MaterialTheme.colorScheme.onSurfaceVariant,
                      modifier = Modifier.size(18.dp),
                    )
                    Text(
                      text = matchedText,
                      style = MaterialTheme.typography.labelLarge,
                      color =
                        if (testerMatches.isNotEmpty()) StatusSuccess
                        else MaterialTheme.colorScheme.onSurfaceVariant,
                      fontWeight = FontWeight.SemiBold,
                    )
                  }
                }
              }
            }
          }
        }

        item {
          OutlinedTextField(
            value = searchQuery,
            onValueChange = { searchQuery = it },
            placeholder = { Text(strings.extSearchHint) },
            leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null) },
            trailingIcon = {
              if (searchQuery.isNotEmpty()) {
                IconButton(onClick = { searchQuery = "" }) {
                  Icon(Icons.Rounded.Clear, contentDescription = strings.clearFiltersBtn)
                }
              }
            },
            singleLine = true,
            modifier = Modifier.fillMaxWidth().testTag("ext_profiles_search_input"),
          )
        }
      }

      if (uiState.extensionProfiles.isEmpty()) {
        item {
          ElevatedCard(shape = MaterialTheme.shapes.large, modifier = Modifier.fillMaxWidth()) {
            Column(
              modifier = Modifier.fillMaxWidth().padding(24.dp),
              horizontalAlignment = Alignment.CenterHorizontally,
              verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
              Box(
                modifier =
                  Modifier.size(56.dp)
                    .clip(RoundedCornerShape(18.dp))
                    .background(MaterialTheme.colorScheme.primaryContainer),
                contentAlignment = Alignment.Center,
              ) {
                Icon(
                  imageVector = AppIcons.Public,
                  contentDescription = null,
                  tint = MaterialTheme.colorScheme.primary,
                  modifier = Modifier.size(30.dp),
                )
              }
              Text(
                text = strings.extEmptyProfilesTitle,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
              )
              Text(
                text = strings.extEmptyProfilesBody,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
              )
              Button(
                onClick = onCreateNewProfile,
                modifier = Modifier.heightIn(min = 48.dp).testTag("ext_empty_add_profile_btn"),
              ) {
                Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text(strings.extNewProfileBtn)
              }
            }
          }
        }
      } else {
        items(filteredProfiles, key = { "ext_profile_${it.id}" }) { profile ->
          ExtensionProfileCard(
            profile = profile,
            uiState = uiState,
            onCopyPairingCode = {
              val cm = context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager
              cm?.setPrimaryClip(ClipData.newPlainText("Pairing Code", profile.pairingCode))
              Toast.makeText(context, strings.copiedToClipboardToast, Toast.LENGTH_SHORT).show()
            },
            onToggleEnabled = { enabled -> onToggleProfile(profile, enabled) },
            onTestOtp = { onTestProfileOtp(profile) },
            onEdit = { onEditProfile(profile) },
            onDelete = { pendingDeleteProfile = profile },
          )
        }
      }
    }
  }

  pendingDeleteProfile?.let { target ->
    AlertDialog(
      onDismissRequest = { pendingDeleteProfile = null },
      title = { Text(strings.deleteConfirmTitle) },
      text = {
        Text(
          String.format(
            strings.deleteItemConfirmBodyFormat,
            "${target.profileName} [${target.pairingCode}]",
          )
        )
      },
      confirmButton = {
        TextButton(
          onClick = {
            onDeleteProfile(target)
            pendingDeleteProfile = null
          },
          modifier = Modifier.testTag("ext_delete_confirm_btn"),
        ) {
          Text(strings.delete, color = StatusError)
        }
      },
      dismissButton = {
        TextButton(onClick = { pendingDeleteProfile = null }) {
          Text(strings.cancel)
        }
      },
    )
  }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun ExtensionProfileCard(
  profile: ExtensionProfileEntity,
  uiState: MainUiState,
  onCopyPairingCode: () -> Unit,
  onToggleEnabled: (Boolean) -> Unit,
  onTestOtp: () -> Unit,
  onEdit: () -> Unit,
  onDelete: () -> Unit,
) {
  val strings = uiState.strings
  val effectiveUrl =
    SmsForwarder.resolveProfileWebhookUrl(profile, uiState.defaultExtensionWebhookUrl)

  ElevatedCard(shape = MaterialTheme.shapes.large, modifier = Modifier.fillMaxWidth()) {
    Column(
      modifier = Modifier.fillMaxWidth().padding(14.dp),
      verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
      ) {
        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
          Text(
            text = profile.profileName,
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
          )
          Surface(
            shape = RoundedCornerShape(10.dp),
            color = MaterialTheme.colorScheme.primaryContainer,
            modifier =
              Modifier.minimumInteractiveComponentSize()
                .clip(RoundedCornerShape(10.dp))
                .clickable(onClick = onCopyPairingCode)
                .testTag("ext_copy_code_${profile.id}"),
          ) {
            Row(
              modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
              Text(
                text = profile.pairingCode,
                style = MaterialTheme.typography.labelLarge.copy(fontFamily = FontFamily.Monospace),
                color = MaterialTheme.colorScheme.onPrimaryContainer,
                fontWeight = FontWeight.Bold,
              )
              Icon(
                imageVector = AppIcons.ContentCopy,
                contentDescription = strings.copyBtn,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(14.dp),
              )
            }
          }
        }
        Switch(
          checked = profile.isEnabled,
          onCheckedChange = onToggleEnabled,
          modifier = Modifier.testTag("ext_toggle_${profile.id}"),
        )
      }

      FlowRow(
        horizontalArrangement = Arrangement.spacedBy(6.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp),
      ) {
        ProfileBadgeChip(
          text = strings.simSlotFilterLabel(profile.simSlotFilter),
          containerColor = MaterialTheme.colorScheme.secondaryContainer,
          contentColor = MaterialTheme.colorScheme.onSecondaryContainer,
        )
        if (profile.onlyOtpMessages) {
          ProfileBadgeChip(
            text = strings.extOnlyOtpBadge,
            containerColor = StatusSuccess.copy(alpha = 0.14f),
            contentColor = StatusSuccess,
          )
        }
        if (profile.senderFilter.isNotBlank()) {
          ProfileBadgeChip(
            text = "From: ${profile.senderFilter}",
            containerColor = MaterialTheme.colorScheme.tertiaryContainer,
            contentColor = MaterialTheme.colorScheme.onTertiaryContainer,
          )
        }
        if (profile.keywordFilter.isNotBlank()) {
          ProfileBadgeChip(
            text = "Key: ${profile.keywordFilter}",
            containerColor = MaterialTheme.colorScheme.tertiaryContainer,
            contentColor = MaterialTheme.colorScheme.onTertiaryContainer,
          )
        }
        if (profile.webhookUrl.isBlank()) {
          ProfileBadgeChip(
            text = strings.extUsingDefaultUrlBadge,
            containerColor = MaterialTheme.colorScheme.surfaceVariant,
            contentColor = MaterialTheme.colorScheme.onSurfaceVariant,
          )
        }
      }

      if (effectiveUrl.isNotBlank()) {
        Text(
          text = effectiveUrl,
          style = MaterialTheme.typography.labelSmall,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
          maxLines = 1,
          overflow = TextOverflow.Ellipsis,
        )
      }

      Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
      ) {
        Text(
          text = String.format(strings.forwardedCountFormat, profile.forwardedCount),
          style = MaterialTheme.typography.labelSmall,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Row(
          horizontalArrangement = Arrangement.spacedBy(4.dp),
          verticalAlignment = Alignment.CenterVertically,
        ) {
          FilledTonalButton(
            onClick = onTestOtp,
            modifier = Modifier.heightIn(min = 48.dp).testTag("ext_test_otp_${profile.id}"),
          ) {
            Icon(
              imageVector = Icons.Rounded.PlayArrow,
              contentDescription = null,
              modifier = Modifier.size(16.dp),
            )
            Spacer(modifier = Modifier.width(4.dp))
            Text(strings.extTestOtpBtn, style = MaterialTheme.typography.labelSmall)
          }
          IconButton(
            onClick = onEdit,
            modifier = Modifier.testTag("ext_edit_${profile.id}"),
          ) {
            Icon(Icons.Rounded.Edit, contentDescription = strings.edit)
          }
          IconButton(
            onClick = onDelete,
            modifier = Modifier.testTag("ext_delete_${profile.id}"),
          ) {
            Icon(Icons.Rounded.Delete, contentDescription = strings.delete, tint = StatusError)
          }
        }
      }
    }
  }
}

@Composable
private fun ProfileBadgeChip(
  text: String,
  containerColor: androidx.compose.ui.graphics.Color,
  contentColor: androidx.compose.ui.graphics.Color,
) {
  Surface(shape = RoundedCornerShape(8.dp), color = containerColor) {
    Text(
      text = text,
      style = MaterialTheme.typography.labelSmall,
      color = contentColor,
      fontWeight = FontWeight.Medium,
      maxLines = 1,
      overflow = TextOverflow.Ellipsis,
      modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
    )
  }
}
