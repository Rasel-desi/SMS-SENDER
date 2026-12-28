package com.example.ui.components

import android.app.Activity
import android.content.Intent
import android.provider.ContactsContract
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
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
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.DateRange
import androidx.compose.material.icons.rounded.Email
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.Phone
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.automation.MessagingChannelLauncher
import com.example.data.ForwardChannel
import com.example.data.PairingNumberUtils
import com.example.data.PhoneUtils
import com.example.data.RecipientEntity
import com.example.data.RepeatMode
import com.example.data.ScheduledMessageEntity
import com.example.data.SimSlotFilter
import com.example.data.WebUrlUtils
import com.example.data.WhatsAppBackgroundConfig
import com.example.data.WhatsAppType
import com.example.ui.SystemReadiness
import com.example.ui.strings.AppStrings
import com.example.ui.theme.AppIcons
import com.example.ui.theme.AppSelectionStyles
import com.example.ui.theme.StatusSuccess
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
  readiness: SystemReadiness = SystemReadiness(),
  whatsAppBgConfig: WhatsAppBackgroundConfig = WhatsAppBackgroundConfig(),
  onOpenWhatsAppBgSettings: () -> Unit = {},
  onRequestSimPermission: () -> Unit = {},
  onRequestNotificationAccess: () -> Unit = {},
  onDismiss: () -> Unit,
  onSaveIncomingSmsForward: (
    recipientId: Long?,
    recipientName: String,
    rawPhone: String,
    countryCode: String,
    appType: WhatsAppType,
    channels: List<ForwardChannel>,
    targetEmail: String,
    targetWebhookUrl: String,
    webhookPairingNumber: String,
    simSlotFilter: SimSlotFilter,
    senderFilter: String,
    keywordFilter: String,
    includeSenderHeader: Boolean,
    autoTapEnabled: Boolean,
  ) -> Unit = { _, _, _, _, _, _, _, _, _, _, _, _, _, _ -> },
  onSave: (
    existingId: Long,
    recipientId: Long?,
    recipientName: String,
    rawPhone: String,
    countryCode: String,
    appType: WhatsAppType,
    channels: List<ForwardChannel>,
    targetEmail: String,
    targetWebhookUrl: String,
    messageText: String,
    scheduledTimeMillis: Long,
    repeatMode: RepeatMode,
    autoTapEnabled: Boolean,
  ) -> Unit,
) {
  val context = LocalContext.current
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
  var selectedChannels by remember(editingSchedule, preselectedRecipient) {
    val initial =
      editingSchedule?.resolvedChannels()?.toSet()
        ?: preselectedRecipient?.preferredPlatform?.let { setOf(it) }
        ?: setOf(ForwardChannel.WHATSAPP)
    mutableStateOf(initial)
  }
  val orderedChannels =
    remember(selectedChannels) { ForwardChannel.entries.filter { it in selectedChannels } }
  val primaryChannel = orderedChannels.firstOrNull() ?: ForwardChannel.WHATSAPP
  var targetEmail by remember(editingSchedule, preselectedRecipient) {
    mutableStateOf(editingSchedule?.targetEmail ?: preselectedRecipient?.email.orEmpty())
  }
  var targetWebhookUrl by remember(editingSchedule, preselectedRecipient) {
    mutableStateOf(
      editingSchedule?.targetWebhookUrl ?: preselectedRecipient?.webhookUrl.orEmpty()
    )
  }
  var webhookPairingNumber by remember(editingSchedule, preselectedRecipient) {
    mutableStateOf("")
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
  var isIncomingForwardMode by remember(editingSchedule) { mutableStateOf(false) }
  var forwardWhatsAppSource by remember(editingSchedule) { mutableStateOf(false) }
  var forwardSim1 by remember(editingSchedule) { mutableStateOf(true) }
  var forwardSim2 by remember(editingSchedule) { mutableStateOf(true) }
  var senderFilter by remember(editingSchedule) { mutableStateOf("") }
  var keywordFilter by remember(editingSchedule) { mutableStateOf("") }
  var includeSenderHeader by remember(editingSchedule) { mutableStateOf(true) }
  var errorText by remember { mutableStateOf<String?>(null) }

  var showDatePicker by remember { mutableStateOf(false) }
  var showTimePicker by remember { mutableStateOf(false) }

  val dateFormat = remember { SimpleDateFormat("dd MMM yyyy", Locale.getDefault()) }
  val timeFormat = remember { SimpleDateFormat("hh:mm a", Locale.getDefault()) }

  // Zero-permission system contact picker for recipient name & phone
  val contactPickerLauncher =
    rememberLauncherForActivityResult(ActivityResultContracts.StartActivityForResult()) { result ->
      if (result.resultCode == Activity.RESULT_OK) {
        val uri = result.data?.data ?: return@rememberLauncherForActivityResult
        context.contentResolver
          .query(
            uri,
            arrayOf(
              ContactsContract.CommonDataKinds.Phone.DISPLAY_NAME,
              ContactsContract.CommonDataKinds.Phone.NUMBER,
            ),
            null,
            null,
            null,
          )
          ?.use { cursor ->
            if (cursor.moveToFirst()) {
              val nameIdx = cursor.getColumnIndex(ContactsContract.CommonDataKinds.Phone.DISPLAY_NAME)
              val numIdx = cursor.getColumnIndex(ContactsContract.CommonDataKinds.Phone.NUMBER)
              if (nameIdx >= 0) {
                val pickedName = cursor.getString(nameIdx)
                if (!pickedName.isNullOrBlank()) recipientName = pickedName
              }
              if (numIdx >= 0) {
                val pickedNum = cursor.getString(numIdx)
                if (!pickedNum.isNullOrBlank()) phoneInput = pickedNum
              }
              selectedRecipientId = null
              errorText = null
            }
          }
      }
    }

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
                  selectedChannels = setOf(account.preferredPlatform)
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
                  if (account.webhookUrl.isNotBlank()) targetWebhookUrl = account.webhookUrl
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
                label = {
                  Text(
                    text = account.displayName,
                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                  )
                },
                colors = AppSelectionStyles.filterChipColors(),
                border = AppSelectionStyles.filterChipBorder(isSelected),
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
        trailingIcon = {
          IconButton(
            onClick = {
              try {
                val intent =
                  Intent(Intent.ACTION_PICK, ContactsContract.CommonDataKinds.Phone.CONTENT_URI)
                contactPickerLauncher.launch(intent)
              } catch (_: Exception) {
                Toast.makeText(context, strings.pickFromContacts, Toast.LENGTH_SHORT).show()
              }
            },
            modifier = Modifier.testTag("schedule_pick_contact_btn"),
          ) {
            Icon(
              imageVector = AppIcons.Contacts,
              contentDescription = strings.pickFromContacts,
              tint = MaterialTheme.colorScheme.primary,
            )
          }
        },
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
              if (selectedChannels.size == 1 && ForwardChannel.MESSENGER in selectedChannels) {
                strings.messengerTargetLabel
              } else {
                strings.mobileNumberLabel
              }
            )
          },
          placeholder = {
            Text(
              when {
                selectedChannels.size == 1 && ForwardChannel.MESSENGER in selectedChannels ->
                  strings.messengerTargetHint
                ForwardChannel.TELEGRAM in selectedChannels -> "${strings.phoneHint} / @username"
                else -> strings.phoneHint
              }
            )
          },
          leadingIcon = { Icon(Icons.Rounded.Phone, contentDescription = null) },
          singleLine = true,
          keyboardOptions =
            KeyboardOptions(
              keyboardType =
                if (
                  ForwardChannel.MESSENGER in selectedChannels ||
                    ForwardChannel.TELEGRAM in selectedChannels
                ) {
                  KeyboardType.Text
                } else {
                  KeyboardType.Phone
                }
            ),
          modifier = Modifier.weight(0.70f).testTag("schedule_phone_input"),
        )
      }

      Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically,
        ) {
          Text(text = strings.deliveryMediumLabel, style = MaterialTheme.typography.labelLarge)
          Surface(
            shape = MaterialTheme.shapes.small,
            color = MaterialTheme.colorScheme.primary,
          ) {
            Text(
              text = String.format(strings.selectedChannelsCountFormat, selectedChannels.size),
              style = MaterialTheme.typography.labelSmall,
              fontWeight = FontWeight.Bold,
              color = MaterialTheme.colorScheme.onPrimary,
              modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
            )
          }
        }
        Text(
          text = strings.selectOneOrMoreChannelsHint,
          style = MaterialTheme.typography.bodySmall,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        FlowRow(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.spacedBy(8.dp),
          verticalArrangement = Arrangement.spacedBy(6.dp),
        ) {
          ForwardChannel.entries.forEach { option ->
            val selected = option in selectedChannels
            FilterChip(
              selected = selected,
              onClick = {
                selectedChannels =
                  if (selected) {
                    if (selectedChannels.size > 1) selectedChannels - option else selectedChannels
                  } else {
                    selectedChannels + option
                  }
                if (ForwardChannel.WHATSAPP_BUSINESS in selectedChannels) {
                  appType = WhatsAppType.WHATSAPP_BUSINESS
                } else if (ForwardChannel.WHATSAPP in selectedChannels) {
                  appType = WhatsAppType.WHATSAPP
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
              label = {
                Text(
                  text = strings.forwardChannelLabel(option),
                  fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                )
              },
              colors = AppSelectionStyles.filterChipColors(),
              border = AppSelectionStyles.filterChipBorder(selected),
              modifier = Modifier.testTag("schedule_channel_${option.name.lowercase()}"),
            )
          }
        }

        val hasWhatsAppSelected =
          ForwardChannel.WHATSAPP in selectedChannels ||
            ForwardChannel.WHATSAPP_BUSINESS in selectedChannels
        if (hasWhatsAppSelected) {
          val bgReady = whatsAppBgConfig.isActiveAndReady
          Surface(
            shape = MaterialTheme.shapes.medium,
            color =
              if (bgReady) StatusSuccess.copy(alpha = 0.14f)
              else MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f),
            modifier = Modifier.fillMaxWidth(),
          ) {
            Row(
              modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 10.dp),
              horizontalArrangement = Arrangement.SpaceBetween,
              verticalAlignment = Alignment.CenterVertically,
            ) {
              Column(
                modifier = Modifier.weight(1f).padding(end = 8.dp),
                verticalArrangement = Arrangement.spacedBy(2.dp),
              ) {
                Text(
                  text =
                    if (bgReady) strings.waBgActiveBannerTitle
                    else strings.waBgInactiveBannerTitle,
                  style = MaterialTheme.typography.labelLarge,
                  fontWeight = FontWeight.SemiBold,
                  color =
                    if (bgReady) StatusSuccess
                    else MaterialTheme.colorScheme.onPrimaryContainer,
                )
                Text(
                  text =
                    if (bgReady) strings.waBgActiveBannerDesc
                    else strings.waBgInactiveBannerDesc,
                  style = MaterialTheme.typography.bodySmall,
                  color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
              }
              if (!bgReady) {
                TextButton(
                  onClick = {
                    onDismiss()
                    onOpenWhatsAppBgSettings()
                  },
                  modifier = Modifier.heightIn(min = 48.dp).testTag("schedule_setup_wa_bg_btn"),
                ) {
                  Text(strings.waBgConfigureBtn)
                }
              }
            }
          }
        }
      }

      if (ForwardChannel.EMAIL in selectedChannels) {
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

      if (ForwardChannel.WEBHOOK in selectedChannels) {
        OutlinedTextField(
          value = targetWebhookUrl,
          onValueChange = {
            targetWebhookUrl = it
            errorText = null
          },
          label = { Text(strings.targetWebhookLabel) },
          placeholder = { Text(strings.targetWebhookHint) },
          leadingIcon = { Icon(AppIcons.Public, contentDescription = null) },
          singleLine = true,
          keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Uri),
          modifier = Modifier.fillMaxWidth().testTag("schedule_webhook_input"),
        )
        OutlinedTextField(
          value = webhookPairingNumber,
          onValueChange = {
            webhookPairingNumber = it
            errorText = null
          },
          label = { Text(strings.webhookReceiverPairingLabel) },
          placeholder = { Text(strings.webhookReceiverPairingHint) },
          supportingText = { Text(strings.webhookReceiverPairingHelper) },
          leadingIcon = { Icon(Icons.Rounded.Lock, contentDescription = null) },
          trailingIcon = {
            IconButton(
              onClick = { webhookPairingNumber = PairingNumberUtils.generateSixDigitCode() },
              modifier = Modifier.testTag("schedule_webhook_pairing_generate_btn"),
            ) {
              Icon(
                imageVector = Icons.Rounded.Refresh,
                contentDescription = strings.webhookPairingGenerateBtn,
              )
            }
          },
          singleLine = true,
          keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Ascii),
          modifier = Modifier.fillMaxWidth().testTag("schedule_webhook_pairing_input"),
        )
      }

      if (editingSchedule == null) {
        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
          Text(
            text = strings.scheduleActionModeLabel,
            style = MaterialTheme.typography.labelLarge,
          )
          SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
            SegmentedButton(
              selected = !isIncomingForwardMode,
              onClick = {
                isIncomingForwardMode = false
                errorText = null
              },
              shape = SegmentedButtonDefaults.itemShape(index = 0, count = 2),
              colors = AppSelectionStyles.segmentedButtonColors(),
              modifier = Modifier.testTag("schedule_mode_write_message"),
            ) {
              Text(
                text = strings.scheduleModeWriteMessage,
                fontWeight = if (!isIncomingForwardMode) FontWeight.Bold else FontWeight.Medium,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
              )
            }
            SegmentedButton(
              selected = isIncomingForwardMode,
              onClick = {
                isIncomingForwardMode = true
                errorText = null
              },
              shape = SegmentedButtonDefaults.itemShape(index = 1, count = 2),
              colors = AppSelectionStyles.segmentedButtonColors(),
              modifier = Modifier.testTag("schedule_mode_forward_sms"),
            ) {
              Text(
                text = strings.scheduleModeForwardSms,
                fontWeight = if (isIncomingForwardMode) FontWeight.Bold else FontWeight.Medium,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
              )
            }
          }
        }
      }

      if (!isIncomingForwardMode) {
        OutlinedTextField(
          value = messageText,
          onValueChange = {
            messageText = it
            errorText = null
          },
          label = { Text(strings.messageContentLabel) },
          placeholder = { Text(strings.messagePlaceholder) },
          leadingIcon = { Icon(AppIcons.Chat, contentDescription = null) },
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
              colors = AppSelectionStyles.filterChipColors(),
              border = AppSelectionStyles.filterChipBorder(false),
              modifier = Modifier.testTag("preset_1_min"),
            )
            FilterChip(
              selected = false,
              onClick = { scheduledMillis = System.currentTimeMillis() + 15 * 60_000L },
              label = { Text(strings.presetIn15Min) },
              colors = AppSelectionStyles.filterChipColors(),
              border = AppSelectionStyles.filterChipBorder(false),
            )
            FilterChip(
              selected = false,
              onClick = { scheduledMillis = System.currentTimeMillis() + 60 * 60_000L },
              label = { Text(strings.presetIn1Hour) },
              colors = AppSelectionStyles.filterChipColors(),
              border = AppSelectionStyles.filterChipBorder(false),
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
              colors = AppSelectionStyles.filterChipColors(),
              border = AppSelectionStyles.filterChipBorder(false),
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
                Icons.Rounded.DateRange,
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
                AppIcons.Schedule,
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
              val isSelected = repeatMode == mode
              SegmentedButton(
                selected = isSelected,
                onClick = { repeatMode = mode },
                shape =
                  SegmentedButtonDefaults.itemShape(
                    index = index,
                    count = RepeatMode.entries.size,
                  ),
                colors = AppSelectionStyles.segmentedButtonColors(),
              ) {
                Text(
                  text = strings.repeatLabel(mode),
                  style = MaterialTheme.typography.labelMedium,
                  fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                  maxLines = 1,
                )
              }
            }
          }
        }
      } else {
        Surface(
          shape = MaterialTheme.shapes.medium,
          color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f),
          modifier = Modifier.fillMaxWidth(),
        ) {
          Column(
            modifier = Modifier.fillMaxWidth().padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
          ) {
            SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
              SegmentedButton(
                selected = !forwardWhatsAppSource,
                onClick = {
                  forwardWhatsAppSource = false
                  errorText = null
                },
                shape = SegmentedButtonDefaults.itemShape(index = 0, count = 2),
                colors = AppSelectionStyles.segmentedButtonColors(),
                modifier = Modifier.testTag("schedule_forward_source_sim"),
              ) {
                Text(
                  text = strings.forwardSourceSimSms,
                  fontWeight = if (!forwardWhatsAppSource) FontWeight.Bold else FontWeight.Medium,
                  maxLines = 1,
                  overflow = TextOverflow.Ellipsis,
                )
              }
              SegmentedButton(
                selected = forwardWhatsAppSource,
                onClick = {
                  forwardWhatsAppSource = true
                  errorText = null
                },
                shape = SegmentedButtonDefaults.itemShape(index = 1, count = 2),
                colors = AppSelectionStyles.segmentedButtonColors(),
                modifier = Modifier.testTag("schedule_forward_source_whatsapp"),
              ) {
                Text(
                  text = strings.forwardSourceWhatsApp,
                  fontWeight = if (forwardWhatsAppSource) FontWeight.Bold else FontWeight.Medium,
                  maxLines = 1,
                  overflow = TextOverflow.Ellipsis,
                )
              }
            }

            if (!forwardWhatsAppSource) {
              Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp),
              ) {
                Icon(
                  imageVector = AppIcons.SimCard,
                  contentDescription = null,
                  tint = MaterialTheme.colorScheme.primary,
                  modifier = Modifier.size(18.dp),
                )
                Text(
                  text = strings.forwardIncomingSimTitle,
                  style = MaterialTheme.typography.labelLarge,
                )
              }

              Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
              ) {
                Column(modifier = Modifier.weight(1f).padding(end = 12.dp)) {
                  Text(
                    text =
                      if (readiness.sim1CarrierName.isNotBlank())
                        "${strings.simSlot1} (${readiness.sim1CarrierName})"
                      else strings.simSlot1,
                    style = MaterialTheme.typography.titleSmall,
                  )
                  if (readiness.sim1PhoneNumber.isNotBlank()) {
                    Text(
                      text = readiness.sim1PhoneNumber,
                      style = MaterialTheme.typography.bodySmall,
                      fontFamily = FontFamily.Monospace,
                      fontWeight = FontWeight.Medium,
                      color = MaterialTheme.colorScheme.primary,
                      modifier = Modifier.testTag("schedule_sim1_number_text"),
                    )
                  }
                  Text(
                    text = strings.forwardIncomingSim1Desc,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                  )
                }
                Switch(
                  checked = forwardSim1,
                  onCheckedChange = {
                    forwardSim1 = it
                    errorText = null
                  },
                  modifier = Modifier.testTag("schedule_forward_sim1_switch"),
                )
              }

              Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
              ) {
                Column(modifier = Modifier.weight(1f).padding(end = 12.dp)) {
                  Text(
                    text =
                      if (readiness.sim2CarrierName.isNotBlank())
                        "${strings.simSlot2} (${readiness.sim2CarrierName})"
                      else strings.simSlot2,
                    style = MaterialTheme.typography.titleSmall,
                  )
                  if (readiness.sim2PhoneNumber.isNotBlank()) {
                    Text(
                      text = readiness.sim2PhoneNumber,
                      style = MaterialTheme.typography.bodySmall,
                      fontFamily = FontFamily.Monospace,
                      fontWeight = FontWeight.Medium,
                      color = MaterialTheme.colorScheme.primary,
                      modifier = Modifier.testTag("schedule_sim2_number_text"),
                    )
                  }
                  Text(
                    text = strings.forwardIncomingSim2Desc,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                  )
                }
                Switch(
                  checked = forwardSim2,
                  onCheckedChange = {
                    forwardSim2 = it
                    errorText = null
                  },
                  modifier = Modifier.testTag("schedule_forward_sim2_switch"),
                )
              }

              if ((forwardSim1 != forwardSim2) && !readiness.hasPhoneStatePermission) {
                Row(
                  modifier = Modifier.fillMaxWidth(),
                  horizontalArrangement = Arrangement.SpaceBetween,
                  verticalAlignment = Alignment.CenterVertically,
                ) {
                  Text(
                    text = strings.dualSimPermissionHint,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.weight(1f).padding(end = 8.dp),
                  )
                  TextButton(
                    onClick = onRequestSimPermission,
                    modifier = Modifier.heightIn(min = 48.dp).testTag("schedule_grant_sim_btn"),
                  ) {
                    Text(strings.grantDualSimPermissionBtn)
                  }
                }
              }
            } else {
              Text(
                text = strings.whatsAppForwardRouteSummary,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
              )

              if (!readiness.hasNotificationListenerAccess) {
                Row(
                  modifier = Modifier.fillMaxWidth(),
                  horizontalArrangement = Arrangement.SpaceBetween,
                  verticalAlignment = Alignment.CenterVertically,
                ) {
                  Text(
                    text = strings.whatsAppPermissionHint,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.weight(1f).padding(end = 8.dp),
                  )
                  TextButton(
                    onClick = onRequestNotificationAccess,
                    modifier =
                      Modifier.heightIn(min = 48.dp).testTag("schedule_grant_notif_access_btn"),
                  ) {
                    Text(strings.grantNotificationListenerBtn)
                  }
                }
              }
            }
          }
        }

        OutlinedTextField(
          value = senderFilter,
          onValueChange = { senderFilter = it },
          label = { Text(strings.senderFilterLabel) },
          placeholder = { Text(strings.senderFilterHint) },
          leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null) },
          singleLine = true,
          modifier = Modifier.fillMaxWidth().testTag("schedule_forward_sender_filter_input"),
        )

        OutlinedTextField(
          value = keywordFilter,
          onValueChange = { keywordFilter = it },
          label = { Text(strings.keywordFilterLabel) },
          placeholder = { Text(strings.keywordFilterHint) },
          leadingIcon = { Icon(AppIcons.Sms, contentDescription = null) },
          singleLine = true,
          modifier = Modifier.fillMaxWidth().testTag("schedule_forward_keyword_filter_input"),
        )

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
              Text(text = strings.includeSenderHeaderTitle, style = MaterialTheme.typography.titleSmall)
              Text(
                text = strings.includeSenderHeaderDesc,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
              )
            }
            Switch(
              checked = includeSenderHeader,
              onCheckedChange = { includeSenderHeader = it },
              modifier = Modifier.testTag("schedule_forward_header_switch"),
            )
          }
        }
      }

      val needsAutoTapOption =
        orderedChannels.any { ch ->
          val handledInBg =
            whatsAppBgConfig.enabled &&
              (ch == ForwardChannel.WHATSAPP || ch == ForwardChannel.WHATSAPP_BUSINESS)
          !handledInBg && MessagingChannelLauncher.supportsAccessibilityAutoTap(ch)
        }
      if (needsAutoTapOption) {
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
            val hasTelegram = ForwardChannel.TELEGRAM in selectedChannels
            val hasMessenger = ForwardChannel.MESSENGER in selectedChannels
            val hasEmailChannel = ForwardChannel.EMAIL in selectedChannels
            val hasWebhookChannel = ForwardChannel.WEBHOOK in selectedChannels
            val needsPhoneChannel =
              selectedChannels.any {
                it != ForwardChannel.EMAIL &&
                  it != ForwardChannel.WEBHOOK &&
                  it != ForwardChannel.MESSENGER &&
                  it != ForwardChannel.TELEGRAM
              }
            val hasTelegramHandle =
              hasTelegram &&
                ((phoneInput.trim().startsWith("@") && phoneInput.trim().length >= 3) ||
                  selectedRecipient?.telegramHandle?.isNotBlank() == true)
            val hasMessengerTarget =
              hasMessenger &&
                (phoneInput.trim().length >= 3 ||
                  selectedRecipient?.messengerTarget?.isNotBlank() == true)
            val hasValidEmail = targetEmail.trim().let { it.contains("@") && it.contains(".") }
            val hasValidWebhook = WebUrlUtils.isValid(targetWebhookUrl)
            val effectiveChannels = orderedChannels.ifEmpty { listOf(primaryChannel) }
            when {
              selectedChannels.isEmpty() -> {
                errorText = strings.validationSelectAtLeastOneChannel
              }
              hasEmailChannel && !hasValidEmail -> {
                errorText = strings.validationMissingEmail
              }
              hasWebhookChannel && !hasValidWebhook -> {
                errorText = strings.validationMissingWebhook
              }
              hasMessenger && !hasPhone && !hasMessengerTarget -> {
                errorText =
                  String.format(
                    strings.validationMissingChannelTargetFormat,
                    strings.channelMessenger,
                  )
              }
              needsPhoneChannel && !hasPhone -> {
                errorText = strings.validationMissingNameOrPhone
              }
              hasTelegram && !hasPhone && !hasTelegramHandle -> {
                errorText = strings.validationMissingNameOrPhone
              }
              !isIncomingForwardMode && messageText.isBlank() -> {
                errorText = strings.validationMissingMessage
              }
              isIncomingForwardMode && !forwardWhatsAppSource && !forwardSim1 && !forwardSim2 -> {
                errorText = strings.validationSelectAtLeastOneSim
              }
              isIncomingForwardMode -> {
                val resolvedSimFilter =
                  when {
                    forwardWhatsAppSource -> SimSlotFilter.WHATSAPP
                    forwardSim1 && forwardSim2 -> SimSlotFilter.ALL
                    forwardSim1 -> SimSlotFilter.SIM_1
                    else -> SimSlotFilter.SIM_2
                  }
                onSaveIncomingSmsForward(
                  selectedRecipientId,
                  recipientName,
                  phoneInput,
                  countryCode.ifBlank { "880" },
                  appType,
                  effectiveChannels,
                  if (hasEmailChannel) targetEmail else "",
                  if (hasWebhookChannel) WebUrlUtils.normalize(targetWebhookUrl) else "",
                  if (hasWebhookChannel) PairingNumberUtils.sanitize(webhookPairingNumber) else "",
                  resolvedSimFilter,
                  senderFilter,
                  keywordFilter,
                  includeSenderHeader,
                  autoTapEnabled,
                )
              }
              else -> {
                onSave(
                  editingSchedule?.id ?: 0L,
                  selectedRecipientId,
                  recipientName,
                  phoneInput,
                  countryCode.ifBlank { "880" },
                  appType,
                  effectiveChannels,
                  if (hasEmailChannel) targetEmail else "",
                  if (hasWebhookChannel) WebUrlUtils.normalize(targetWebhookUrl) else "",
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
          Text(
            if (isIncomingForwardMode) strings.saveIncomingForwardBtn
            else strings.saveSchedule
          )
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
