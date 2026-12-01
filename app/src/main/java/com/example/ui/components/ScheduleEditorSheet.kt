package com.example.ui.components

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AccessTime
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Email
import androidx.compose.material.icons.rounded.Message
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.Phone
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TimePicker
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.material3.rememberTimePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.automation.MessagingChannelLauncher
import com.example.data.ForwardChannel
import com.example.data.PhoneUtils
import com.example.data.RecipientEntity
import com.example.data.RepeatMode
import com.example.data.ScheduledMessageEntity
import com.example.data.WhatsAppType
import com.example.ui.strings.AppStrings
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun ScheduleEditorSheet(
  strings: AppStrings,
  recipients: List<RecipientEntity>,
  defaultCountryCode: String,
  preselectedRecipient: RecipientEntity?,
  editingSchedule: ScheduledMessageEntity?,
  onDismiss: () -> Unit,
  onSave: (
    existingId: Long,
    recipientId: Long?,
    recipientName: String,
    rawPhone: String,
    countryCode: String,
    appType: WhatsAppType,
    channel: ForwardChannel,
    targetEmail: String,
    messageText: String,
    scheduledTimeMillis: Long,
    repeatMode: RepeatMode,
    autoTapEnabled: Boolean,
  ) -> Unit,
) {
  val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

  var selectedRecipientId by remember(editingSchedule, preselectedRecipient) {
    mutableStateOf(editingSchedule?.recipientId ?: preselectedRecipient?.id)
  }
  var recipientName by remember(editingSchedule, preselectedRecipient) {
    mutableStateOf(
      editingSchedule?.recipientName ?: preselectedRecipient?.displayName.orEmpty()
    )
  }
  var phoneInput by remember(editingSchedule, preselectedRecipient) {
    val digits = editingSchedule?.recipientPhone ?: preselectedRecipient?.phoneDigits
    val messengerFallback =
      if (digits.isNullOrBlank() && preselectedRecipient?.preferredPlatform == ForwardChannel.MESSENGER) {
        preselectedRecipient.messengerTarget
      } else ""
    val handleFallback =
      if (digits.isNullOrBlank() && messengerFallback.isBlank()) {
        preselectedRecipient?.telegramHandle.orEmpty()
      } else ""
    mutableStateOf(
      digits?.takeIf { it.isNotBlank() }?.let { PhoneUtils.formatDisplay(it) }
        ?: messengerFallback.ifBlank { handleFallback }
    )
  }
  var countryCode by remember { mutableStateOf(defaultCountryCode) }
  var appType by remember(editingSchedule, preselectedRecipient) {
    mutableStateOf(
      editingSchedule?.appType ?: preselectedRecipient?.appType ?: WhatsAppType.WHATSAPP
    )
  }
  var channel by remember(editingSchedule, preselectedRecipient) {
    mutableStateOf(
      editingSchedule?.channel
        ?: preselectedRecipient?.preferredPlatform
        ?: ForwardChannel.WHATSAPP
    )
  }
  var targetEmail by remember(editingSchedule, preselectedRecipient) {
    mutableStateOf(editingSchedule?.targetEmail ?: preselectedRecipient?.email.orEmpty())
  }
  var messageText by remember(editingSchedule) {
    mutableStateOf(editingSchedule?.messageText.orEmpty())
  }
  var scheduledMillis by remember(editingSchedule) {
    mutableLongStateOf(
      editingSchedule?.scheduledTimeMillis ?: (System.currentTimeMillis() + 5 * 60_000L)
    )
  }
  var repeatMode by remember(editingSchedule) {
    mutableStateOf(editingSchedule?.repeatMode ?: RepeatMode.ONCE)
  }
  var autoTapEnabled by remember(editingSchedule) {
    mutableStateOf(editingSchedule?.autoTapEnabled ?: true)
  }
  var errorText by remember { mutableStateOf<String?>(null) }

  var showDatePicker by remember { mutableStateOf(false) }
  var showTimePicker by remember { mutableStateOf(false) }

  val dateFormat = remember { SimpleDateFormat("dd MMM yyyy", Locale.getDefault()) }
  val timeFormat = remember { SimpleDateFormat("hh:mm a", Locale.getDefault()) }

  ModalBottomSheet(
    onDismissRequest = onDismiss,
    sheetState = sheetState,
  ) {
    Column(
      modifier =
        Modifier.fillMaxWidth()
          .verticalScroll(rememberScrollState())
          .padding(horizontal = 24.dp)
          .navigationBarsPadding()
          .padding(bottom = 24.dp),
      verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
      Text(
        text =
          if (editingSchedule == null) strings.createScheduleTitle else strings.editScheduleTitle,
        style = MaterialTheme.typography.titleLarge,
      )

      if (recipients.isNotEmpty()) {
        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
          Text(
            text = strings.selectAccountLabel,
            style = MaterialTheme.typography.labelLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )
          Row(
            modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
          ) {
            recipients.forEach { account ->
              val isSelected = selectedRecipientId == account.id
              FilterChip(
                selected = isSelected,
                onClick = {
                  selectedRecipientId = account.id
                  recipientName = account.displayName
                  channel = account.preferredPlatform
                  appType = account.appType
                  if (account.preferredPlatform == ForwardChannel.MESSENGER &&
                    account.messengerTarget.isNotBlank()
                  ) {
                    phoneInput = account.messengerTarget
                  } else if (account.phoneDigits.isNotBlank()) {
                    phoneInput = PhoneUtils.formatDisplay(account.phoneDigits)
                  } else if (account.preferredPlatform == ForwardChannel.TELEGRAM &&
                    account.telegramHandle.isNotBlank()
                  ) {
                    phoneInput = account.telegramHandle
                  } else {
                    phoneInput = ""
                  }
                  if (account.email.isNotBlank()) targetEmail = account.email
                  errorText = null
                },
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
                label = { Text(account.displayName) },
                modifier = Modifier.testTag("select_recipient_chip_${account.id}"),
              )
            }
          }
        }
      }

      Text(
        text = strings.orEnterNumber,
        style = MaterialTheme.typography.labelMedium,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
      )

      OutlinedTextField(
        value = recipientName,
        onValueChange = {
          recipientName = it
          errorText = null
        },
        label = { Text(strings.recipientNameLabel) },
        leadingIcon = { Icon(Icons.Rounded.Person, contentDescription = null) },
        singleLine = true,
        modifier = Modifier.fillMaxWidth().testTag("schedule_recipient_name_input"),
      )

      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
      ) {
        OutlinedTextField(
          value = countryCode,
          onValueChange = { countryCode = it.filter { c -> c.isDigit() }.take(4) },
          label = { Text(strings.countryCodeLabel) },
          prefix = { Text("+") },
          singleLine = true,
          keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
          modifier = Modifier.weight(0.30f).testTag("schedule_country_code_input"),
        )
        OutlinedTextField(
          value = phoneInput,
          onValueChange = {
            phoneInput = it
            selectedRecipientId = null
            errorText = null
          },
          label = {
            Text(
              if (channel == ForwardChannel.MESSENGER) strings.messengerTargetLabel
              else strings.mobileNumberLabel
            )
          },
          placeholder = {
            Text(
              when (channel) {
                ForwardChannel.MESSENGER -> strings.messengerTargetHint
                ForwardChannel.TELEGRAM -> "${strings.phoneHint} / @username"
                else -> strings.phoneHint
              }
            )
          },
          leadingIcon = { Icon(Icons.Rounded.Phone, contentDescription = null) },
          singleLine = true,
          keyboardOptions =
            KeyboardOptions(
              keyboardType =
                if (channel == ForwardChannel.MESSENGER || channel == ForwardChannel.TELEGRAM) {
                  KeyboardType.Text
                } else {
                  KeyboardType.Phone
                }
            ),
          modifier = Modifier.weight(0.70f).testTag("schedule_phone_input"),
        )
      }

      Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Text(text = strings.deliveryMediumLabel, style = MaterialTheme.typography.labelLarge)
        FlowRow(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.spacedBy(8.dp),
          verticalArrangement = Arrangement.spacedBy(6.dp),
        ) {
          ForwardChannel.entries.forEach { option ->
            val selected = channel == option
            FilterChip(
              selected = selected,
              onClick = {
                channel = option
                if (option == ForwardChannel.WHATSAPP) appType = WhatsAppType.WHATSAPP
                if (option == ForwardChannel.WHATSAPP_BUSINESS) {
                  appType = WhatsAppType.WHATSAPP_BUSINESS
                }
                errorText = null
              },
              leadingIcon =
                if (selected) {
                  {
                    Icon(
                      imageVector = Icons.Rounded.Check,
                      contentDescription = null,
                      modifier = Modifier.size(16.dp),
                    )
                  }
                } else null,
              label = { Text(strings.forwardChannelLabel(option)) },
              modifier = Modifier.testTag("schedule_channel_${option.name.lowercase()}"),
            )
          }
        }
      }

      if (channel == ForwardChannel.EMAIL) {
        OutlinedTextField(
          value = targetEmail,
          onValueChange = {
            targetEmail = it
            errorText = null
          },
          label = { Text(strings.targetEmailLabel) },
          placeholder = { Text(strings.targetEmailHint) },
          leadingIcon = { Icon(Icons.Rounded.Email, contentDescription = null) },
          singleLine = true,
          keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
          modifier = Modifier.fillMaxWidth().testTag("schedule_email_input"),
        )
      }

      OutlinedTextField(
        value = messageText,
        onValueChange = {
          messageText = it
          errorText = null
        },
        label = { Text(strings.messageContentLabel) },
        placeholder = { Text(strings.messagePlaceholder) },
        leadingIcon = { Icon(Icons.Rounded.Message, contentDescription = null) },
        minLines = 3,
        maxLines = 5,
        modifier = Modifier.fillMaxWidth().testTag("schedule_message_input"),
      )

      Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Text(text = strings.quickPresetsLabel, style = MaterialTheme.typography.labelLarge)
        Row(
          modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
          horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          FilterChip(
            selected = false,
            onClick = { scheduledMillis = System.currentTimeMillis() + 60_000L },
            label = { Text(strings.presetIn1Min) },
            modifier = Modifier.testTag("preset_1_min"),
          )
          FilterChip(
            selected = false,
            onClick = { scheduledMillis = System.currentTimeMillis() + 15 * 60_000L },
            label = { Text(strings.presetIn15Min) },
          )
          FilterChip(
            selected = false,
            onClick = { scheduledMillis = System.currentTimeMillis() + 60 * 60_000L },
            label = { Text(strings.presetIn1Hour) },
          )
          FilterChip(
            selected = false,
            onClick = {
              val cal =
                Calendar.getInstance().apply {
                  add(Calendar.DAY_OF_YEAR, 1)
                  set(Calendar.HOUR_OF_DAY, 9)
                  set(Calendar.MINUTE, 0)
                  set(Calendar.SECOND, 0)
                  set(Calendar.MILLISECOND, 0)
                }
              scheduledMillis = cal.timeInMillis
            },
            label = { Text(strings.presetTomorrow9Am) },
          )
        }
      }

      Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Text(text = strings.scheduleDateTimeLabel, style = MaterialTheme.typography.labelLarge)
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
          OutlinedButton(
            onClick = { showDatePicker = true },
            modifier = Modifier.weight(1f).heightIn(min = 48.dp).testTag("pick_date_button"),
          ) {
            Icon(
              Icons.Rounded.CalendarMonth,
              contentDescription = strings.pickDate,
              modifier = Modifier.size(18.dp),
            )
            Spacer(modifier = Modifier.size(6.dp))
            Text(dateFormat.format(Date(scheduledMillis)))
          }
          OutlinedButton(
            onClick = { showTimePicker = true },
            modifier = Modifier.weight(1f).heightIn(min = 48.dp).testTag("pick_time_button"),
          ) {
            Icon(
              Icons.Rounded.AccessTime,
              contentDescription = strings.pickTime,
              modifier = Modifier.size(18.dp),
            )
            Spacer(modifier = Modifier.size(6.dp))
            Text(timeFormat.format(Date(scheduledMillis)))
          }
        }
      }

      Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Text(text = strings.repeatLabel, style = MaterialTheme.typography.labelLarge)
        SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
          RepeatMode.entries.forEachIndexed { index, mode ->
            SegmentedButton(
              selected = repeatMode == mode,
              onClick = { repeatMode = mode },
              shape =
                SegmentedButtonDefaults.itemShape(
                  index = index,
                  count = RepeatMode.entries.size,
                ),
            ) {
              Text(
                text = strings.repeatLabel(mode),
                style = MaterialTheme.typography.labelMedium,
                maxLines = 1,
              )
            }
          }
        }
      }

      if (MessagingChannelLauncher.supportsAccessibilityAutoTap(channel)) {
        Surface(
          shape = MaterialTheme.shapes.medium,
          color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f),
        ) {
          Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 10.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
          ) {
            Column(modifier = Modifier.weight(1f).padding(end = 12.dp)) {
              Text(text = strings.autoTapTitle, style = MaterialTheme.typography.titleSmall)
              Text(
                text = strings.autoTapDesc,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
              )
            }
            Switch(
              checked = autoTapEnabled,
              onCheckedChange = { autoTapEnabled = it },
              modifier = Modifier.testTag("auto_tap_switch"),
            )
          }
        }
      }

      if (errorText != null) {
        Text(
          text = errorText!!,
          style = MaterialTheme.typography.bodyMedium,
          color = MaterialTheme.colorScheme.error,
        )
      }

      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
      ) {
        TextButton(
          onClick = onDismiss,
          modifier = Modifier.weight(1f).heightIn(min = 48.dp).testTag("cancel_schedule_button"),
        ) {
          Text(strings.cancel)
        }
        Button(
          onClick = {
            val selectedRecipient =
              selectedRecipientId?.let { id -> recipients.firstOrNull { it.id == id } }
            val hasPhone = phoneInput.filter { it.isDigit() }.length >= 6
            val hasTelegramHandle =
              channel == ForwardChannel.TELEGRAM &&
                ((phoneInput.trim().startsWith("@") && phoneInput.trim().length >= 3) ||
                  selectedRecipient?.telegramHandle?.isNotBlank() == true)
            val hasMessenger =
              channel == ForwardChannel.MESSENGER && phoneInput.trim().length >= 3
            val hasEmail = targetEmail.trim().let { it.contains("@") && it.contains(".") }
            when {
              channel == ForwardChannel.EMAIL && !hasEmail -> {
                errorText = strings.validationMissingEmail
              }
              channel == ForwardChannel.MESSENGER && !hasPhone && !hasMessenger -> {
                errorText =
                  String.format(
                    strings.validationMissingChannelTargetFormat,
                    strings.channelMessenger,
                  )
              }
              channel != ForwardChannel.EMAIL &&
                channel != ForwardChannel.MESSENGER &&
                !hasPhone &&
                !hasTelegramHandle -> {
                errorText = strings.validationMissingNameOrPhone
              }
              messageText.isBlank() -> {
                errorText = strings.validationMissingMessage
              }
              else -> {
                onSave(
                  editingSchedule?.id ?: 0L,
                  selectedRecipientId,
                  recipientName,
                  phoneInput,
                  countryCode.ifBlank { "880" },
                  appType,
                  channel,
                  targetEmail,
                  messageText,
                  scheduledMillis,
                  repeatMode,
                  autoTapEnabled,
                )
              }
            }
          },
          modifier = Modifier.weight(1.5f).heightIn(min = 48.dp).testTag("save_schedule_button"),
        ) {
          Text(strings.saveSchedule)
        }
      }
    }
  }

  if (showDatePicker) {
    val datePickerState = rememberDatePickerState(initialSelectedDateMillis = scheduledMillis)
    DatePickerDialog(
      onDismissRequest = { showDatePicker = false },
      confirmButton = {
        TextButton(
          onClick = {
            datePickerState.selectedDateMillis?.let { pickedUtcMillis ->
              val currentCal = Calendar.getInstance().apply { timeInMillis = scheduledMillis }
              val pickedCal = Calendar.getInstance().apply { timeInMillis = pickedUtcMillis }
              currentCal.set(
                pickedCal.get(Calendar.YEAR),
                pickedCal.get(Calendar.MONTH),
                pickedCal.get(Calendar.DAY_OF_MONTH),
              )
              scheduledMillis = currentCal.timeInMillis
            }
            showDatePicker = false
          }
        ) {
          Text(strings.confirmOk)
        }
      },
      dismissButton = {
        TextButton(onClick = { showDatePicker = false }) { Text(strings.cancel) }
      },
    ) {
      DatePicker(state = datePickerState)
    }
  }

  if (showTimePicker) {
    val currentCal = remember(scheduledMillis) {
      Calendar.getInstance().apply { timeInMillis = scheduledMillis }
    }
    val timePickerState =
      rememberTimePickerState(
        initialHour = currentCal.get(Calendar.HOUR_OF_DAY),
        initialMinute = currentCal.get(Calendar.MINUTE),
        is24Hour = false,
      )
    AlertDialog(
      onDismissRequest = { showTimePicker = false },
      title = { Text(strings.pickTime) },
      confirmButton = {
        TextButton(
          onClick = {
            val updatedCal =
              Calendar.getInstance().apply {
                timeInMillis = scheduledMillis
                set(Calendar.HOUR_OF_DAY, timePickerState.hour)
                set(Calendar.MINUTE, timePickerState.minute)
                set(Calendar.SECOND, 0)
                set(Calendar.MILLISECOND, 0)
              }
            scheduledMillis = updatedCal.timeInMillis
            showTimePicker = false
          }
        ) {
          Text(strings.confirmOk)
        }
      },
      dismissButton = {
        TextButton(onClick = { showTimePicker = false }) { Text(strings.cancel) }
      },
      text = { TimePicker(state = timePickerState) },
    )
  }
}
