package com.example.ui.screens

import android.widget.Toast
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Clear
import androidx.compose.material.icons.rounded.DateRange
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material.icons.rounded.KeyboardArrowUp
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Search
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
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.LogStatus
import com.example.data.MessageLogEntity
import com.example.data.PhoneUtils
import com.example.ui.MainUiState
import com.example.ui.theme.AppIcons
import com.example.ui.theme.AppSelectionStyles
import com.example.ui.theme.StatusError
import com.example.ui.theme.StatusSuccess
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

enum class LogFilter {
  ALL,
  SUCCESS,
  FAILED,
}

fun formatDeliveryDate(timestamp: Long, locale: Locale = Locale.getDefault()): String =
  SimpleDateFormat("dd MMM yyyy", locale).format(Date(timestamp))

fun formatDeliveryTime(timestamp: Long, locale: Locale = Locale.getDefault()): String =
  SimpleDateFormat("hh:mm:ss a", locale).format(Date(timestamp))

fun filterMessageLogs(
  logs: List<MessageLogEntity>,
  filter: LogFilter,
  query: String = "",
): List<MessageLogEntity> {
  val q = query.trim()
  val qDigits = q.filter { it.isDigit() }
  return logs.filter { log ->
    val matchesStatus =
      when (filter) {
        LogFilter.ALL -> true
        LogFilter.SUCCESS -> log.status != LogStatus.FAILED
        LogFilter.FAILED -> log.status == LogStatus.FAILED
      }
    val matchesQuery =
      q.isEmpty() ||
        log.recipientName.contains(q, ignoreCase = true) ||
        log.recipientPhone.contains(q, ignoreCase = true) ||
        (qDigits.isNotEmpty() && log.recipientPhone.filter { it.isDigit() }.contains(qDigits)) ||
        log.messageText.contains(q, ignoreCase = true) ||
        log.detail.contains(q, ignoreCase = true)
    matchesStatus && matchesQuery
  }
}

@Composable
fun LogsScreen(
  uiState: MainUiState,
  onClearLogs: () -> Unit,
  onRetryLog: (MessageLogEntity) -> Unit,
  onToggleWebhookAutoRetry: (Boolean) -> Unit = {},
  onRetryPendingWebhooksNow: () -> Unit = {},
  onClearPendingWebhooks: () -> Unit = {},
  onOpenWebhookConfig: () -> Unit = {},
  modifier: Modifier = Modifier,
) {
  val strings = uiState.strings
  var selectedFilter by rememberSaveable { mutableStateOf(LogFilter.ALL) }
  var searchQuery by rememberSaveable { mutableStateOf("") }
  var showClearConfirm by remember { mutableStateOf(false) }

  val totalCount = uiState.logs.size
  val successCount = remember(uiState.logs) { uiState.logs.count { it.status != LogStatus.FAILED } }
  val failedCount = remember(uiState.logs) { uiState.logs.count { it.status == LogStatus.FAILED } }

  val filteredLogs =
    remember(uiState.logs, selectedFilter, searchQuery) {
      filterMessageLogs(logs = uiState.logs, filter = selectedFilter, query = searchQuery)
    }

  Box(modifier = modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
    LazyColumn(
      modifier = Modifier.fillMaxSize().widthIn(max = 720.dp),
      contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 96.dp),
      verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
      item {
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically,
        ) {
          Text(
            text = strings.logsSectionTitle,
            style = MaterialTheme.typography.titleLarge,
          )
          if (uiState.logs.isNotEmpty()) {
            TextButton(
              onClick = { showClearConfirm = true },
              colors = ButtonDefaults.textButtonColors(contentColor = MaterialTheme.colorScheme.error),
              modifier = Modifier.heightIn(min = 48.dp).testTag("clear_logs_button"),
            ) {
              Icon(
                imageVector = Icons.Rounded.Delete,
                contentDescription = null,
                modifier = Modifier.size(18.dp),
              )
              Text(
                text = strings.clearLogsBtn,
                modifier = Modifier.padding(start = 4.dp),
              )
            }
          }
        }
      }

      item {
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          DeliveryStatPill(
            label = strings.logsTotalLabel,
            count = totalCount,
            accent = MaterialTheme.colorScheme.primary,
            modifier = Modifier.weight(1f),
          )
          DeliveryStatPill(
            label = strings.logsDeliveredLabel,
            count = successCount,
            accent = StatusSuccess,
            modifier = Modifier.weight(1f),
          )
          DeliveryStatPill(
            label = strings.logsFilterFailed,
            count = failedCount,
            accent = StatusError,
            modifier = Modifier.weight(1f),
          )
        }
      }

      item {
        ElevatedCard(
          shape = MaterialTheme.shapes.medium,
          modifier = Modifier.fillMaxWidth().testTag("logs_webhook_retry_card"),
        ) {
          Column(
            modifier = Modifier.fillMaxWidth().padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
          ) {
            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.SpaceBetween,
              verticalAlignment = Alignment.CenterVertically,
            ) {
              Row(
                modifier = Modifier.weight(1f).padding(end = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp),
              ) {
                Box(
                  modifier =
                    Modifier.size(36.dp)
                      .clip(CircleShape)
                      .background(
                        if (uiState.webhookAutoRetry) MaterialTheme.colorScheme.primaryContainer
                        else MaterialTheme.colorScheme.surfaceVariant
                      ),
                  contentAlignment = Alignment.Center,
                ) {
                  Icon(
                    imageVector = AppIcons.Public,
                    contentDescription = null,
                    tint =
                      if (uiState.webhookAutoRetry) MaterialTheme.colorScheme.primary
                      else MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(18.dp),
                  )
                }
                Column(modifier = Modifier.weight(1f)) {
                  Text(
                    text = strings.webhookAutoRetryTitle,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.SemiBold,
                  )
                  Text(
                    text =
                      if (uiState.webhookAutoRetry) strings.webhookAutoRetryEnabledDesc
                      else strings.webhookAutoRetryDisabledDesc,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                  )
                }
              }
              Switch(
                checked = uiState.webhookAutoRetry,
                onCheckedChange = onToggleWebhookAutoRetry,
                modifier = Modifier.testTag("logs_webhook_retry_switch"),
              )
            }

            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.SpaceBetween,
              verticalAlignment = Alignment.CenterVertically,
            ) {
              if (uiState.webhookRequestConfig.hasCustomConfig) {
                Surface(
                  shape = MaterialTheme.shapes.small,
                  color = StatusSuccess.copy(alpha = 0.14f),
                  modifier = Modifier.testTag("logs_webhook_api_active_badge"),
                ) {
                  Text(
                    text = strings.webhookApiConfiguredBadge,
                    style = MaterialTheme.typography.labelSmall,
                    color = StatusSuccess,
                    fontWeight = FontWeight.SemiBold,
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                  )
                }
              } else {
                Spacer(modifier = Modifier.width(1.dp))
              }
              OutlinedButton(
                onClick = onOpenWebhookConfig,
                modifier = Modifier.heightIn(min = 48.dp).testTag("logs_open_webhook_config_btn"),
              ) {
                Icon(
                  imageVector = AppIcons.Public,
                  contentDescription = null,
                  modifier = Modifier.size(16.dp),
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(strings.webhookApiConfigBtn)
              }
            }

            if (uiState.pendingWebhookRetries.isNotEmpty()) {
              Surface(
                shape = MaterialTheme.shapes.small,
                color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.55f),
                modifier = Modifier.fillMaxWidth().testTag("logs_pending_webhooks_banner"),
              ) {
                Column(
                  modifier = Modifier.fillMaxWidth().padding(10.dp),
                  verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                  Text(
                    text =
                      String.format(
                        strings.webhookPendingRetriesFormat,
                        uiState.pendingWebhookRetries.size,
                      ),
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onSecondaryContainer,
                  )
                  Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                  ) {
                    FilledTonalButton(
                      onClick = onRetryPendingWebhooksNow,
                      modifier =
                        Modifier.weight(1f)
                          .heightIn(min = 48.dp)
                          .testTag("retry_pending_webhooks_btn"),
                    ) {
                      Icon(
                        imageVector = Icons.Rounded.Refresh,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp),
                      )
                      Spacer(modifier = Modifier.width(6.dp))
                      Text(
                        text = strings.retryNowBtn,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                      )
                    }
                    OutlinedButton(
                      onClick = onClearPendingWebhooks,
                      modifier =
                        Modifier.weight(1f)
                          .heightIn(min = 48.dp)
                          .testTag("clear_pending_webhooks_btn"),
                    ) {
                      Icon(
                        imageVector = Icons.Rounded.Delete,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp),
                      )
                      Spacer(modifier = Modifier.width(6.dp))
                      Text(
                        text = strings.clearQueueBtn,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                      )
                    }
                  }
                }
              }
            }
          }
        }
      }

      if (uiState.logs.isNotEmpty()) {
        item {
          OutlinedTextField(
            value = searchQuery,
            onValueChange = { searchQuery = it },
            placeholder = { Text(strings.logsSearchHint) },
            leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null) },
            trailingIcon =
              if (searchQuery.isNotEmpty()) {
                {
                  IconButton(
                    onClick = { searchQuery = "" },
                    modifier = Modifier.testTag("logs_search_clear_btn"),
                  ) {
                    Icon(Icons.Rounded.Clear, contentDescription = strings.cancel)
                  }
                }
              } else null,
            singleLine = true,
            modifier = Modifier.fillMaxWidth().testTag("logs_search_input"),
          )
        }
      }

      item {
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          val isAll = selectedFilter == LogFilter.ALL
          FilterChip(
            selected = isAll,
            onClick = { selectedFilter = LogFilter.ALL },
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
                text = "${strings.filterAll} ($totalCount)",
                fontWeight = if (isAll) FontWeight.Bold else FontWeight.Medium,
              )
            },
            colors = AppSelectionStyles.filterChipColors(),
            border = AppSelectionStyles.filterChipBorder(isAll),
            modifier = Modifier.testTag("log_filter_all"),
          )
          val isSuccess = selectedFilter == LogFilter.SUCCESS
          FilterChip(
            selected = isSuccess,
            onClick = { selectedFilter = LogFilter.SUCCESS },
            leadingIcon =
              if (isSuccess) {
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
                text = "${strings.logsFilterSuccess} ($successCount)",
                fontWeight = if (isSuccess) FontWeight.Bold else FontWeight.Medium,
              )
            },
            colors = AppSelectionStyles.filterChipColors(),
            border = AppSelectionStyles.filterChipBorder(isSuccess),
            modifier = Modifier.testTag("log_filter_success"),
          )
          val isFailed = selectedFilter == LogFilter.FAILED
          FilterChip(
            selected = isFailed,
            onClick = { selectedFilter = LogFilter.FAILED },
            leadingIcon =
              if (isFailed) {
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
                text = "${strings.logsFilterFailed} ($failedCount)",
                fontWeight = if (isFailed) FontWeight.Bold else FontWeight.Medium,
              )
            },
            colors = AppSelectionStyles.filterChipColors(),
            border = AppSelectionStyles.filterChipBorder(isFailed),
            modifier = Modifier.testTag("log_filter_failed"),
          )
        }
      }

      if (filteredLogs.isEmpty()) {
        item {
          val isFilteredEmpty = uiState.logs.isNotEmpty()
          ElevatedCard(shape = MaterialTheme.shapes.medium, modifier = Modifier.fillMaxWidth()) {
            Column(
              modifier = Modifier.fillMaxWidth().padding(28.dp),
              horizontalAlignment = Alignment.CenterHorizontally,
              verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
              Icon(
                imageVector = if (isFilteredEmpty) Icons.Rounded.Search else AppIcons.History,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(36.dp),
              )
              Text(
                text = if (isFilteredEmpty) strings.noMatchingRulesTitle else strings.emptyLogsTitle,
                style = MaterialTheme.typography.titleMedium,
              )
              Text(
                text = if (isFilteredEmpty) strings.noMatchingRulesBody else strings.emptyLogsBody,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
              )
              if (isFilteredEmpty) {
                FilledTonalButton(
                  onClick = {
                    searchQuery = ""
                    selectedFilter = LogFilter.ALL
                  },
                  modifier = Modifier.heightIn(min = 48.dp).testTag("clear_logs_filter_btn"),
                ) {
                  Icon(Icons.Rounded.Clear, contentDescription = null, modifier = Modifier.size(18.dp))
                  Spacer(modifier = Modifier.width(8.dp))
                  Text(strings.clearFiltersBtn)
                }
              }
            }
          }
        }
      } else {
        items(filteredLogs, key = { it.id }) { log ->
          MessageLogCard(
            log = log,
            uiState = uiState,
            onRetry = { onRetryLog(log) },
          )
        }
      }
    }

    if (showClearConfirm) {
      AlertDialog(
        onDismissRequest = { showClearConfirm = false },
        title = { Text(strings.clearAllConfirmTitle) },
        text = { Text(strings.clearLogsConfirmBody) },
        confirmButton = {
          TextButton(
            onClick = {
              onClearLogs()
              showClearConfirm = false
            },
            colors = ButtonDefaults.textButtonColors(contentColor = MaterialTheme.colorScheme.error),
            modifier = Modifier.testTag("confirm_delete_dialog_btn"),
          ) {
            Text(strings.clearLogsBtn)
          }
        },
        dismissButton = {
          TextButton(
            onClick = { showClearConfirm = false },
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
private fun DeliveryStatPill(
  label: String,
  count: Int,
  accent: Color,
  modifier: Modifier = Modifier,
) {
  ElevatedCard(
    shape = MaterialTheme.shapes.medium,
    elevation = CardDefaults.elevatedCardElevation(defaultElevation = 1.dp),
    modifier = modifier,
  ) {
    Column(
      modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 10.dp),
      horizontalAlignment = Alignment.CenterHorizontally,
      verticalArrangement = Arrangement.spacedBy(2.dp),
    ) {
      Text(
        text = count.toString(),
        style = MaterialTheme.typography.titleLarge,
        fontWeight = FontWeight.Bold,
        color = accent,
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
private fun MessageLogCard(
  log: MessageLogEntity,
  uiState: MainUiState,
  onRetry: () -> Unit,
) {
  val strings = uiState.strings
  val context = LocalContext.current
  val clipboardManager = LocalClipboardManager.current
  var expanded by rememberSaveable(log.id) { mutableStateOf(false) }

  val dateText = remember(log.timestamp) { formatDeliveryDate(log.timestamp) }
  val timeText = remember(log.timestamp) { formatDeliveryTime(log.timestamp) }

  val statusColor =
    when (log.status) {
      LogStatus.AUTO_SENT,
      LogStatus.WHATSAPP_API_SENT,
      LogStatus.SMS_FORWARDED,
      LogStatus.SMS_SENT,
      LogStatus.WEBHOOK_SENT -> StatusSuccess
      LogStatus.OPENED_CHAT,
      LogStatus.CHANNEL_SENT,
      LogStatus.TRIGGERED -> MaterialTheme.colorScheme.primary
      LogStatus.FAILED -> StatusError
    }

  val statusIcon =
    when (log.status) {
      LogStatus.AUTO_SENT,
      LogStatus.WHATSAPP_API_SENT,
      LogStatus.SMS_FORWARDED,
      LogStatus.SMS_SENT,
      LogStatus.WEBHOOK_SENT -> Icons.Rounded.CheckCircle
      LogStatus.OPENED_CHAT,
      LogStatus.CHANNEL_SENT,
      LogStatus.TRIGGERED -> AppIcons.ScheduleSend
      LogStatus.FAILED -> Icons.Rounded.Warning
    }

  val targetDisplay =
    when {
      log.recipientPhone.contains("@") -> log.recipientPhone
      log.recipientPhone.all { it.isDigit() } && log.recipientPhone.isNotBlank() ->
        PhoneUtils.formatDisplay(log.recipientPhone)
      else -> log.recipientPhone
    }

  ElevatedCard(
    shape = MaterialTheme.shapes.medium,
    elevation = CardDefaults.elevatedCardElevation(defaultElevation = 2.dp),
    modifier =
      Modifier.fillMaxWidth()
        .clip(MaterialTheme.shapes.medium)
        .clickable { expanded = !expanded }
        .testTag("log_card_${log.id}"),
  ) {
    Column(
      modifier = Modifier.fillMaxWidth().padding(14.dp),
      verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp),
      ) {
        Box(
          modifier =
            Modifier.size(38.dp)
              .clip(CircleShape)
              .background(statusColor.copy(alpha = 0.14f)),
          contentAlignment = Alignment.Center,
        ) {
          Icon(
            imageVector = statusIcon,
            contentDescription = strings.logStatusLabel(log.status),
            tint = statusColor,
            modifier = Modifier.size(20.dp),
          )
        }

        Column(modifier = Modifier.weight(1f)) {
          Text(
            text = log.recipientName,
            style = MaterialTheme.typography.titleSmall,
            fontWeight = FontWeight.SemiBold,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
          )
          if (targetDisplay.isNotBlank()) {
            Text(
              text = targetDisplay,
              style = MaterialTheme.typography.bodySmall,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
              maxLines = 1,
              overflow = TextOverflow.Ellipsis,
            )
          }
        }

        Surface(
          shape = MaterialTheme.shapes.small,
          color = statusColor.copy(alpha = 0.14f),
        ) {
          Text(
            text = strings.logStatusLabel(log.status),
            style = MaterialTheme.typography.labelSmall,
            color = statusColor,
            fontWeight = FontWeight.Medium,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
          )
        }
      }

      // Separate Date and Time blocks
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
      ) {
        Surface(
          shape = MaterialTheme.shapes.small,
          color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
          modifier = Modifier.weight(1f).testTag("log_date_${log.id}"),
        ) {
          Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp),
          ) {
            Icon(
              imageVector = Icons.Rounded.DateRange,
              contentDescription = strings.deliveryDateLabel,
              tint = MaterialTheme.colorScheme.primary,
              modifier = Modifier.size(14.dp),
            )
            Column {
              Text(
                text = strings.deliveryDateLabel,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
              )
              Text(
                text = dateText,
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.SemiBold,
                maxLines = 1,
              )
            }
          }
        }

        Surface(
          shape = MaterialTheme.shapes.small,
          color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
          modifier = Modifier.weight(1f).testTag("log_time_${log.id}"),
        ) {
          Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp),
          ) {
            Icon(
              imageVector = AppIcons.Schedule,
              contentDescription = strings.deliveryTimeLabel,
              tint = MaterialTheme.colorScheme.secondary,
              modifier = Modifier.size(14.dp),
            )
            Column {
              Text(
                text = strings.deliveryTimeLabel,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
              )
              Text(
                text = timeText,
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.SemiBold,
                maxLines = 1,
              )
            }
          }
        }
      }

      Surface(
        shape = MaterialTheme.shapes.small,
        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.35f),
        modifier = Modifier.fillMaxWidth(),
      ) {
        Text(
          text = log.messageText,
          style = MaterialTheme.typography.bodyMedium,
          maxLines = if (expanded) Int.MAX_VALUE else 2,
          overflow = TextOverflow.Ellipsis,
          modifier = Modifier.padding(10.dp),
        )
      }

      AnimatedVisibility(visible = expanded && log.detail.isNotBlank()) {
        Surface(
          shape = MaterialTheme.shapes.small,
          color = statusColor.copy(alpha = 0.08f),
          modifier = Modifier.fillMaxWidth(),
        ) {
          Column(
            modifier = Modifier.padding(10.dp),
            verticalArrangement = Arrangement.spacedBy(2.dp),
          ) {
            Text(
              text = strings.deliveryStatusDetailLabel,
              style = MaterialTheme.typography.labelSmall,
              color = statusColor,
              fontWeight = FontWeight.SemiBold,
            )
            Text(
              text = log.detail,
              style = MaterialTheme.typography.bodySmall,
              color = MaterialTheme.colorScheme.onSurface,
            )
          }
        }
      }

      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Row(
          modifier = Modifier.weight(1f).padding(end = 8.dp),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(5.dp),
        ) {
          Icon(
            imageVector = Icons.Rounded.Info,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.size(14.dp),
          )
          Text(
            text = log.detail.ifBlank { strings.logStatusLabel(log.status) },
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
          )
        }
        Icon(
          imageVector = if (expanded) Icons.Rounded.KeyboardArrowUp else Icons.Rounded.KeyboardArrowDown,
          contentDescription = null,
          tint = MaterialTheme.colorScheme.onSurfaceVariant,
          modifier = Modifier.size(18.dp),
        )
      }

      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.End,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        IconButton(
          onClick = {
            clipboardManager.setText(AnnotatedString(log.messageText))
            Toast.makeText(context, strings.copiedToClipboardToast, Toast.LENGTH_SHORT).show()
          },
          modifier = Modifier.testTag("copy_log_btn_${log.id}"),
        ) {
          Icon(
            imageVector = AppIcons.ContentCopy,
            contentDescription = strings.copyBtn,
            tint = MaterialTheme.colorScheme.onSurfaceVariant,
          )
        }
        if (log.status == LogStatus.FAILED) {
          Spacer(modifier = Modifier.width(4.dp))
          FilledTonalButton(
            onClick = onRetry,
            colors =
              ButtonDefaults.filledTonalButtonColors(
                containerColor = MaterialTheme.colorScheme.errorContainer,
                contentColor = MaterialTheme.colorScheme.onErrorContainer,
              ),
            modifier =
              Modifier.heightIn(min = 48.dp).testTag("retry_log_button_${log.id}"),
          ) {
            Icon(
              imageVector = Icons.Rounded.Refresh,
              contentDescription = strings.retryBtn,
              modifier = Modifier.size(18.dp),
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(text = strings.retryBtn)
          }
        }
      }
    }
  }
}
