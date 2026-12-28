package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.spring
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Send
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Warning
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.PhoneUtils
import com.example.data.RepeatMode
import com.example.data.ScheduleStatus
import com.example.data.ScheduledMessageEntity
import com.example.ui.MainUiState
import com.example.ui.ScheduleFilter
import com.example.ui.theme.AppIcons
import com.example.ui.theme.AppSelectionStyles
import com.example.ui.theme.StatusError
import com.example.ui.theme.StatusSuccess
import com.example.ui.theme.StatusWarning
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun SchedulesScreen(
  uiState: MainUiState,
  onSelectFilter: (ScheduleFilter) -> Unit,
  onOpenSetup: () -> Unit,
  onToggleSchedule: (ScheduledMessageEntity, Boolean) -> Unit,
  onSendNow: (ScheduledMessageEntity) -> Unit,
  onEditSchedule: (ScheduledMessageEntity) -> Unit,
  onDeleteSchedule: (ScheduledMessageEntity) -> Unit,
  onCreateNew: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val strings = uiState.strings
  var pendingDeleteSchedule by remember { mutableStateOf<ScheduledMessageEntity?>(null) }
  val activeScheduleCount =
    remember(uiState.schedules) { uiState.schedules.count { it.isEnabled } }
  val sentScheduleCount =
    remember(uiState.schedules) { uiState.schedules.count { it.status == ScheduleStatus.SENT } }
  val filteredSchedules =
    remember(uiState.schedules, uiState.scheduleFilter) {
      when (uiState.scheduleFilter) {
        ScheduleFilter.ALL -> uiState.schedules
        ScheduleFilter.ACTIVE -> uiState.schedules.filter { it.isEnabled }
        ScheduleFilter.SENT -> uiState.schedules.filter { it.status == ScheduleStatus.SENT }
      }
    }

  Box(modifier = modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
    LazyColumn(
      modifier = Modifier.fillMaxSize().widthIn(max = 720.dp),
      contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 104.dp),
      verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
      item {
        HeroStatusCard(
          uiState = uiState,
          onOpenSetup = onOpenSetup,
        )
      }

      item {
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.spacedBy(8.dp),
          verticalAlignment = Alignment.CenterVertically,
        ) {
          val isAll = uiState.scheduleFilter == ScheduleFilter.ALL
          FilterChip(
            selected = isAll,
            onClick = { onSelectFilter(ScheduleFilter.ALL) },
            leadingIcon =
              if (isAll) {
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
                text = "${strings.filterAll} (${uiState.schedules.size})",
                fontWeight = if (isAll) FontWeight.Bold else FontWeight.Medium,
              )
            },
            colors = AppSelectionStyles.filterChipColors(),
            border = AppSelectionStyles.filterChipBorder(isAll),
            modifier = Modifier.testTag("filter_all_chip"),
          )
          val isActive = uiState.scheduleFilter == ScheduleFilter.ACTIVE
          FilterChip(
            selected = isActive,
            onClick = { onSelectFilter(ScheduleFilter.ACTIVE) },
            leadingIcon =
              if (isActive) {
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
                text = "${strings.filterActive} ($activeScheduleCount)",
                fontWeight = if (isActive) FontWeight.Bold else FontWeight.Medium,
              )
            },
            colors = AppSelectionStyles.filterChipColors(),
            border = AppSelectionStyles.filterChipBorder(isActive),
            modifier = Modifier.testTag("filter_active_chip"),
          )
          val isSent = uiState.scheduleFilter == ScheduleFilter.SENT
          FilterChip(
            selected = isSent,
            onClick = { onSelectFilter(ScheduleFilter.SENT) },
            leadingIcon =
              if (isSent) {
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
                text = "${strings.filterSent} ($sentScheduleCount)",
                fontWeight = if (isSent) FontWeight.Bold else FontWeight.Medium,
              )
            },
            colors = AppSelectionStyles.filterChipColors(),
            border = AppSelectionStyles.filterChipBorder(isSent),
            modifier = Modifier.testTag("filter_sent_chip"),
          )
        }
      }

      if (filteredSchedules.isEmpty()) {
        item {
          EmptySchedulesCard(
            title = strings.emptySchedulesTitle,
            body = strings.emptySchedulesBody,
            ctaLabel = strings.newAutoMessage,
            onCreateNew = onCreateNew,
          )
        }
      } else {
        items(filteredSchedules, key = { it.id }) { schedule ->
          ScheduleItemCard(
            schedule = schedule,
            uiState = uiState,
            onToggle = { enabled -> onToggleSchedule(schedule, enabled) },
            onSendNow = { onSendNow(schedule) },
            onEdit = { onEditSchedule(schedule) },
            onDelete = { pendingDeleteSchedule = schedule },
          )
        }
      }
    }

    pendingDeleteSchedule?.let { target ->
      AlertDialog(
        onDismissRequest = { pendingDeleteSchedule = null },
        title = { Text(strings.deleteConfirmTitle) },
        text = { Text(String.format(strings.deleteItemConfirmBodyFormat, target.recipientName)) },
        confirmButton = {
          TextButton(
            onClick = {
              onDeleteSchedule(target)
              pendingDeleteSchedule = null
            },
            colors = ButtonDefaults.textButtonColors(contentColor = MaterialTheme.colorScheme.error),
            modifier = Modifier.testTag("confirm_delete_dialog_btn"),
          ) {
            Text(strings.delete)
          }
        },
        dismissButton = {
          TextButton(
            onClick = { pendingDeleteSchedule = null },
            modifier = Modifier.testTag("cancel_delete_dialog_btn"),
          ) {
            Text(strings.cancel)
          }
        },
      )
    }
  }
}

@Composable
private fun HeroStatusCard(
  uiState: MainUiState,
  onOpenSetup: () -> Unit,
) {
  val strings = uiState.strings
  val isReady = uiState.readiness.isAccessibilityEnabled && uiState.readiness.hasAnyWhatsApp
  val gradient =
    Brush.linearGradient(
      colors =
        listOf(
          MaterialTheme.colorScheme.primary,
          MaterialTheme.colorScheme.primary.copy(alpha = 0.84f),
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
      verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Row(
          modifier = Modifier.weight(1f),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
          Box(
            modifier =
              Modifier.size(40.dp)
                .clip(CircleShape)
                .background(MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.16f)),
            contentAlignment = Alignment.Center,
          ) {
            Icon(
              imageVector =
                if (isReady) Icons.Rounded.CheckCircle else Icons.Rounded.Warning,
              contentDescription = null,
              tint = MaterialTheme.colorScheme.onPrimary,
            )
          }
          Text(
            text = if (isReady) strings.autoSendReady else strings.autoSendNeedsSetup,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onPrimary,
          )
        }
        AnimatedVisibility(
          visible = !isReady,
          enter = fadeIn(spring()),
          exit = fadeOut(spring()),
        ) {
          TextButton(
            onClick = onOpenSetup,
            colors =
              ButtonDefaults.textButtonColors(
                containerColor = MaterialTheme.colorScheme.onPrimary,
                contentColor = MaterialTheme.colorScheme.primary,
              ),
            modifier = Modifier.heightIn(min = 48.dp).testTag("banner_setup_button"),
          ) {
            Text(strings.setupNow, fontWeight = FontWeight.Bold)
          }
        }
      }

      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
      ) {
        StatPill(
          label = strings.activeRulesLabel,
          value = uiState.activeRuleCount.toString(),
          modifier = Modifier.weight(1f),
        )
        StatPill(
          label = strings.sentCountLabel,
          value = uiState.autoSentCount.toString(),
          modifier = Modifier.weight(1f),
        )
        StatPill(
          label = strings.savedAccountsLabel,
          value = uiState.recipients.size.toString(),
          modifier = Modifier.weight(1f),
        )
      }
    }
  }
}

@Composable
private fun StatPill(
  label: String,
  value: String,
  modifier: Modifier = Modifier,
) {
  Surface(
    shape = MaterialTheme.shapes.medium,
    color = MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.14f),
    modifier = modifier,
  ) {
    Column(
      modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
      horizontalAlignment = Alignment.Start,
    ) {
      Text(
        text = value,
        style = MaterialTheme.typography.titleLarge,
        color = MaterialTheme.colorScheme.onPrimary,
      )
      Text(
        text = label,
        style = MaterialTheme.typography.labelSmall,
        color = MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.85f),
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
      )
    }
  }
}

@OptIn(androidx.compose.foundation.layout.ExperimentalLayoutApi::class)
@Composable
private fun ScheduleItemCard(
  schedule: ScheduledMessageEntity,
  uiState: MainUiState,
  onToggle: (Boolean) -> Unit,
  onSendNow: () -> Unit,
  onEdit: () -> Unit,
  onDelete: () -> Unit,
) {
  val strings = uiState.strings
  val dateFormatter = remember { SimpleDateFormat("dd MMM, hh:mm a", Locale.getDefault()) }

  val statusColor =
    when (schedule.status) {
      ScheduleStatus.SENT -> StatusSuccess
      ScheduleStatus.FAILED -> StatusError
      ScheduleStatus.PENDING -> MaterialTheme.colorScheme.primary
      ScheduleStatus.PAUSED -> StatusWarning
    }

  ElevatedCard(
    shape = MaterialTheme.shapes.medium,
    elevation = CardDefaults.elevatedCardElevation(defaultElevation = 2.dp),
    modifier = Modifier.fillMaxWidth().testTag("schedule_card_${schedule.id}"),
  ) {
    Column(
      modifier = Modifier.fillMaxWidth().padding(16.dp),
      verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Row(
          modifier = Modifier.weight(1f),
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
            Text(
              text = schedule.recipientName.take(1).uppercase(),
              style = MaterialTheme.typography.titleMedium,
              color = MaterialTheme.colorScheme.onPrimaryContainer,
            )
          }
          Column(modifier = Modifier.weight(1f)) {
            Text(
              text = schedule.recipientName,
              style = MaterialTheme.typography.titleMedium,
              maxLines = 1,
              overflow = TextOverflow.Ellipsis,
            )
            val resolvedChannels = schedule.resolvedChannels()
            val targetDisplay =
              when {
                schedule.recipientPhone.isNotBlank() ->
                  PhoneUtils.formatDisplay(schedule.recipientPhone)
                schedule.targetEmail.isNotBlank() -> schedule.targetEmail
                schedule.targetWebhookUrl.isNotBlank() -> schedule.targetWebhookUrl
                else -> ""
              }
            Text(
              text =
                listOf(
                  targetDisplay,
                  resolvedChannels.joinToString(" + ") { strings.forwardChannelLabel(it) },
                )
                  .filter { it.isNotBlank() }
                  .joinToString(" • "),
              style = MaterialTheme.typography.bodySmall,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
              maxLines = 2,
              overflow = TextOverflow.Ellipsis,
            )
          }
        }

        Switch(
          checked = schedule.isEnabled,
          onCheckedChange = onToggle,
          modifier = Modifier.testTag("schedule_switch_${schedule.id}"),
        )
      }

      val resolvedChannelsForChips = schedule.resolvedChannels()
      if (resolvedChannelsForChips.size > 1 || uiState.whatsAppBackgroundConfig.isActiveAndReady) {
        androidx.compose.foundation.layout.FlowRow(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.spacedBy(6.dp),
          verticalArrangement = Arrangement.spacedBy(6.dp),
        ) {
          resolvedChannelsForChips.forEach { ch ->
            val isBgWa =
              uiState.whatsAppBackgroundConfig.isActiveAndReady &&
                (ch == com.example.data.ForwardChannel.WHATSAPP ||
                  ch == com.example.data.ForwardChannel.WHATSAPP_BUSINESS)
            Surface(
              shape = MaterialTheme.shapes.small,
              color =
                if (isBgWa) StatusSuccess.copy(alpha = 0.16f)
                else MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.72f),
            ) {
              Text(
                text =
                  if (isBgWa) "${strings.forwardChannelLabel(ch)} • BG"
                  else strings.forwardChannelLabel(ch),
                style = MaterialTheme.typography.labelSmall,
                fontWeight = FontWeight.SemiBold,
                color =
                  if (isBgWa) StatusSuccess
                  else MaterialTheme.colorScheme.onPrimaryContainer,
                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
              )
            }
          }
        }
      }

      Surface(
        shape = MaterialTheme.shapes.small,
        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f),
        modifier = Modifier.fillMaxWidth(),
      ) {
        Text(
          text = schedule.messageText,
          style = MaterialTheme.typography.bodyLarge,
          modifier = Modifier.padding(12.dp),
          maxLines = 4,
          overflow = TextOverflow.Ellipsis,
        )
      }

      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Surface(
          shape = MaterialTheme.shapes.small,
          color = statusColor.copy(alpha = 0.14f),
        ) {
          Text(
            text = strings.statusLabel(schedule.status),
            style = MaterialTheme.typography.labelMedium,
            color = statusColor,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
          )
        }

        Surface(
          shape = MaterialTheme.shapes.small,
          color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.7f),
        ) {
          Row(
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp),
          ) {
            Icon(
              imageVector = AppIcons.Schedule,
              contentDescription = null,
              modifier = Modifier.size(14.dp),
              tint = MaterialTheme.colorScheme.onSecondaryContainer,
            )
            Text(
              text = dateFormatter.format(Date(schedule.scheduledTimeMillis)),
              style = MaterialTheme.typography.labelMedium,
              color = MaterialTheme.colorScheme.onSecondaryContainer,
            )
          }
        }

        if (schedule.repeatMode != RepeatMode.ONCE) {
          Surface(
            shape = MaterialTheme.shapes.small,
            color = MaterialTheme.colorScheme.tertiaryContainer.copy(alpha = 0.7f),
          ) {
            Row(
              modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(4.dp),
            ) {
              Icon(
                imageVector = AppIcons.Repeat,
                contentDescription = null,
                modifier = Modifier.size(14.dp),
                tint = MaterialTheme.colorScheme.onTertiaryContainer,
              )
              Text(
                text = strings.repeatLabel(schedule.repeatMode),
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onTertiaryContainer,
              )
            }
          }
        }

        if (schedule.autoTapEnabled) {
          Icon(
            imageVector = AppIcons.Bolt,
            contentDescription = strings.autoTapTitle,
            tint = MaterialTheme.colorScheme.primary,
            modifier = Modifier.size(18.dp),
          )
        }
      }

      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        FilledTonalButton(
          onClick = onSendNow,
          modifier = Modifier.heightIn(min = 48.dp).testTag("send_now_button_${schedule.id}"),
        ) {
          Icon(
            imageVector = Icons.AutoMirrored.Rounded.Send,
            contentDescription = strings.sendNow,
            modifier = Modifier.size(16.dp),
          )
          Spacer(modifier = Modifier.width(6.dp))
          Text(strings.sendNow)
        }

        Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
          IconButton(
            onClick = onEdit,
            modifier = Modifier.testTag("edit_schedule_button_${schedule.id}"),
          ) {
            Icon(
              imageVector = Icons.Rounded.Edit,
              contentDescription = strings.edit,
              tint = MaterialTheme.colorScheme.onSurfaceVariant,
            )
          }
          IconButton(
            onClick = onDelete,
            modifier = Modifier.testTag("delete_schedule_button_${schedule.id}"),
          ) {
            Icon(
              imageVector = Icons.Rounded.Delete,
              contentDescription = strings.delete,
              tint = MaterialTheme.colorScheme.error,
            )
          }
        }
      }
    }
  }
}

@Composable
private fun EmptySchedulesCard(
  title: String,
  body: String,
  ctaLabel: String,
  onCreateNew: () -> Unit,
) {
  ElevatedCard(
    shape = MaterialTheme.shapes.large,
    modifier = Modifier.fillMaxWidth(),
  ) {
    Column(
      modifier = Modifier.fillMaxWidth().padding(28.dp),
      horizontalAlignment = Alignment.CenterHorizontally,
      verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
      Box(
        modifier =
          Modifier.size(64.dp)
            .clip(CircleShape)
            .background(MaterialTheme.colorScheme.primaryContainer),
        contentAlignment = Alignment.Center,
      ) {
        Icon(
          imageVector = AppIcons.ScheduleSend,
          contentDescription = null,
          tint = MaterialTheme.colorScheme.primary,
          modifier = Modifier.size(32.dp),
        )
      }
      Text(text = title, style = MaterialTheme.typography.titleMedium)
      Text(
        text = body,
        style = MaterialTheme.typography.bodyMedium,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
      )
      Spacer(modifier = Modifier.height(4.dp))
      FilledTonalButton(
        onClick = onCreateNew,
        modifier = Modifier.heightIn(min = 48.dp).testTag("empty_create_schedule_btn"),
      ) {
        Icon(AppIcons.Bolt, contentDescription = null, modifier = Modifier.size(18.dp))
        Spacer(modifier = Modifier.width(8.dp))
        Text(ctaLabel)
      }
    }
  }
}
