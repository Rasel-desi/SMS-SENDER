package com.example.ui.components

import android.app.Activity
import android.content.Intent
import android.provider.ContactsContract
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Email
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.Phone
import androidx.compose.material3.Button
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.MenuAnchorType
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RadioButton
import androidx.compose.material3.RadioButtonDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.data.ContactGroupEntity
import com.example.data.ForwardChannel
import com.example.data.RecipientEntity
import com.example.data.WebUrlUtils
import com.example.data.WhatsAppType
import com.example.ui.strings.AppStrings
import com.example.ui.theme.AppIcons
import com.example.ui.theme.AppSelectionStyles

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun RecipientEditorSheet(
  strings: AppStrings,
  defaultCountryCode: String,
  editingRecipient: RecipientEntity?,
  availableGroups: List<ContactGroupEntity> = emptyList(),
  initialGroupIds: Set<Long> = emptySet(),
  onDismiss: () -> Unit,
  onSave: (
    id: Long,
    displayName: String,
    rawPhone: String,
    countryCode: String,
    preferredPlatform: ForwardChannel,
    appType: WhatsAppType,
    email: String,
    telegramHandle: String,
    messengerTarget: String,
    webhookUrl: String,
    note: String,
    groupIds: Set<Long>,
  ) -> Unit,
) {
  val context = LocalContext.current
  val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

  var displayName by remember(editingRecipient) {
    mutableStateOf(editingRecipient?.displayName.orEmpty())
  }
  var countryCode by remember(editingRecipient) {
    mutableStateOf(defaultCountryCode)
  }
  var phoneInput by remember(editingRecipient) {
    mutableStateOf(
      editingRecipient?.phoneDigits?.takeIf { it.isNotBlank() }?.let { "+$it" }.orEmpty()
    )
  }
  var preferredPlatform by remember(editingRecipient) {
    mutableStateOf(
      editingRecipient?.preferredPlatform
        ?: if (editingRecipient?.appType == WhatsAppType.WHATSAPP_BUSINESS) {
          ForwardChannel.WHATSAPP_BUSINESS
        } else {
          ForwardChannel.WHATSAPP
        }
    )
  }
  var platformMenuExpanded by remember { mutableStateOf(false) }
  var appType by remember(editingRecipient) {
    mutableStateOf(editingRecipient?.appType ?: WhatsAppType.WHATSAPP)
  }
  var email by remember(editingRecipient) {
    mutableStateOf(editingRecipient?.email.orEmpty())
  }
  var telegramHandle by remember(editingRecipient) {
    mutableStateOf(editingRecipient?.telegramHandle.orEmpty())
  }
  var messengerTarget by remember(editingRecipient) {
    mutableStateOf(editingRecipient?.messengerTarget.orEmpty())
  }
  var webhookUrl by remember(editingRecipient) {
    mutableStateOf(editingRecipient?.webhookUrl.orEmpty())
  }
  var note by remember(editingRecipient) {
    mutableStateOf(editingRecipient?.note.orEmpty())
  }
  var selectedGroupIds by remember(editingRecipient, initialGroupIds) {
    mutableStateOf(initialGroupIds)
  }
  var errorText by remember { mutableStateOf<String?>(null) }

  // Zero-permission system contact picker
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
                if (!pickedName.isNullOrBlank()) displayName = pickedName
              }
              if (numIdx >= 0) {
                val pickedNum = cursor.getString(numIdx)
                if (!pickedNum.isNullOrBlank()) phoneInput = pickedNum
              }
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
        text = if (editingRecipient == null) strings.addAccount else strings.editAccountTitle,
        style = MaterialTheme.typography.titleLarge,
      )

      OutlinedButton(
        onClick = {
          try {
            val intent =
              Intent(Intent.ACTION_PICK, ContactsContract.CommonDataKinds.Phone.CONTENT_URI)
            contactPickerLauncher.launch(intent)
          } catch (_: Exception) {}
        },
        modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp).testTag("pick_contact_button"),
      ) {
        Icon(
          imageVector = AppIcons.Contacts,
          contentDescription = strings.pickFromContacts,
          modifier = Modifier.size(18.dp),
        )
        Spacer(modifier = Modifier.size(8.dp))
        Text(strings.pickFromContacts)
      }

      OutlinedTextField(
        value = displayName,
        onValueChange = {
          displayName = it
          errorText = null
        },
        label = { Text(strings.recipientNameLabel) },
        leadingIcon = { Icon(Icons.Rounded.Person, contentDescription = null) },
        singleLine = true,
        modifier = Modifier.fillMaxWidth().testTag("recipient_name_input"),
      )

      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
      ) {
        OutlinedTextField(
          value = countryCode,
          onValueChange = { value -> countryCode = value.filter { it.isDigit() }.take(4) },
          label = { Text(strings.countryCodeLabel) },
          prefix = { Text("+") },
          singleLine = true,
          keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
          modifier = Modifier.weight(0.32f).testTag("recipient_country_code_input"),
        )
        OutlinedTextField(
          value = phoneInput,
          onValueChange = {
            phoneInput = it
            errorText = null
          },
          label = { Text(strings.mobileNumberLabel) },
          placeholder = { Text(strings.phoneHint) },
          leadingIcon = { Icon(Icons.Rounded.Phone, contentDescription = null) },
          singleLine = true,
          keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
          modifier = Modifier.weight(0.68f).testTag("recipient_phone_input"),
        )
      }

      FlowRow(
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalArrangement = Arrangement.spacedBy(4.dp),
      ) {
        listOf("880" to "BD +880", "91" to "IN +91", "1" to "US +1", "966" to "SA +966")
          .forEach { (code, label) ->
            val isSelected = countryCode == code
            FilterChip(
              selected = isSelected,
              onClick = { countryCode = code },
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
                  style = MaterialTheme.typography.labelMedium,
                  fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                )
              },
              colors = AppSelectionStyles.filterChipColors(),
              border = AppSelectionStyles.filterChipBorder(isSelected),
            )
          }
      }

      Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        ExposedDropdownMenuBox(
          expanded = platformMenuExpanded,
          onExpandedChange = { platformMenuExpanded = !platformMenuExpanded },
          modifier = Modifier.fillMaxWidth(),
        ) {
          OutlinedTextField(
            value = strings.forwardChannelLabel(preferredPlatform),
            onValueChange = {},
            readOnly = true,
            label = { Text(strings.contactPlatformLabel) },
            trailingIcon = {
              ExposedDropdownMenuDefaults.TrailingIcon(expanded = platformMenuExpanded)
            },
            colors = ExposedDropdownMenuDefaults.outlinedTextFieldColors(),
            modifier =
              Modifier.fillMaxWidth()
                .menuAnchor(MenuAnchorType.PrimaryNotEditable, enabled = true)
                .testTag("recipient_platform_dropdown"),
          )
          ExposedDropdownMenu(
            expanded = platformMenuExpanded,
            onDismissRequest = { platformMenuExpanded = false },
          ) {
            ForwardChannel.entries.forEach { platform ->
              DropdownMenuItem(
                leadingIcon = {
                  RadioButton(
                    selected = preferredPlatform == platform,
                    onClick = null,
                  )
                },
                text = { Text(strings.forwardChannelLabel(platform)) },
                onClick = {
                  preferredPlatform = platform
                  appType =
                    if (platform == ForwardChannel.WHATSAPP_BUSINESS) {
                      WhatsAppType.WHATSAPP_BUSINESS
                    } else {
                      WhatsAppType.WHATSAPP
                    }
                  platformMenuExpanded = false
                  errorText = null
                },
                modifier = Modifier.testTag("recipient_platform_${platform.name.lowercase()}"),
              )
            }
          }
        }

        // Quick-tap platform chips for WhatsApp, Viber, imo, Messenger, Telegram
        FlowRow(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.spacedBy(8.dp),
          verticalArrangement = Arrangement.spacedBy(6.dp),
        ) {
          listOf(
              ForwardChannel.WHATSAPP,
              ForwardChannel.VIBER,
              ForwardChannel.IMO,
              ForwardChannel.MESSENGER,
              ForwardChannel.TELEGRAM,
              ForwardChannel.WEBHOOK,
            )
            .forEach { quickPlatform ->
              val selected = preferredPlatform == quickPlatform
              FilterChip(
                selected = selected,
                onClick = {
                  preferredPlatform = quickPlatform
                  appType =
                    if (quickPlatform == ForwardChannel.WHATSAPP_BUSINESS) {
                      WhatsAppType.WHATSAPP_BUSINESS
                    } else {
                      WhatsAppType.WHATSAPP
                    }
                  errorText = null
                },
                leadingIcon = {
                  RadioButton(
                    selected = selected,
                    onClick = null,
                    colors =
                      RadioButtonDefaults.colors(
                        selectedColor = MaterialTheme.colorScheme.onPrimary,
                        unselectedColor = MaterialTheme.colorScheme.onSurfaceVariant,
                      ),
                    modifier = Modifier.size(18.dp),
                  )
                },
                label = {
                  Text(
                    text = strings.forwardChannelLabel(quickPlatform),
                    fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                  )
                },
                colors = AppSelectionStyles.filterChipColors(),
                border = AppSelectionStyles.filterChipBorder(selected),
                modifier =
                  Modifier.testTag("recipient_quick_platform_${quickPlatform.name.lowercase()}"),
              )
            }
        }
      }

      if (preferredPlatform == ForwardChannel.MESSENGER || messengerTarget.isNotBlank()) {
        OutlinedTextField(
          value = messengerTarget,
          onValueChange = {
            messengerTarget = it
            errorText = null
          },
          label = { Text(strings.messengerTargetLabel) },
          placeholder = { Text(strings.messengerTargetHint) },
          leadingIcon = { Icon(AppIcons.Chat, contentDescription = null) },
          singleLine = true,
          modifier = Modifier.fillMaxWidth().testTag("recipient_messenger_input"),
        )
      }

      OutlinedTextField(
        value = email,
        onValueChange = {
          email = it
          errorText = null
        },
        label = { Text(strings.targetEmailLabel) },
        placeholder = { Text(strings.targetEmailHint) },
        leadingIcon = { Icon(Icons.Rounded.Email, contentDescription = null) },
        singleLine = true,
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
        modifier = Modifier.fillMaxWidth().testTag("recipient_email_input"),
      )

      OutlinedTextField(
        value = telegramHandle,
        onValueChange = {
          telegramHandle = it
          errorText = null
        },
        label = { Text(strings.telegramHandleLabel) },
        placeholder = { Text(strings.telegramHandleHint) },
        leadingIcon = { Icon(Icons.Rounded.Email, contentDescription = null) },
        singleLine = true,
        modifier = Modifier.fillMaxWidth().testTag("recipient_telegram_input"),
      )

      OutlinedTextField(
        value = webhookUrl,
        onValueChange = {
          webhookUrl = it
          errorText = null
        },
        label = { Text(strings.targetWebhookLabel) },
        placeholder = { Text(strings.targetWebhookHint) },
        leadingIcon = { Icon(AppIcons.Public, contentDescription = null) },
        singleLine = true,
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Uri),
        modifier = Modifier.fillMaxWidth().testTag("recipient_webhook_input"),
      )

      OutlinedTextField(
        value = note,
        onValueChange = { note = it },
        label = { Text(strings.noteLabel) },
        singleLine = true,
        modifier = Modifier.fillMaxWidth().testTag("recipient_note_input"),
      )

      if (availableGroups.isNotEmpty()) {
        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
          Text(
            text = strings.assignGroupsLabel,
            style = MaterialTheme.typography.labelLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )
          FlowRow(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp),
          ) {
            availableGroups.forEach { group ->
              val isMember = group.id in selectedGroupIds
              FilterChip(
                selected = isMember,
                onClick = {
                  selectedGroupIds =
                    if (isMember) selectedGroupIds - group.id
                    else selectedGroupIds + group.id
                },
                leadingIcon = {
                  Icon(
                    imageVector = if (isMember) Icons.Rounded.Check else AppIcons.Group,
                    contentDescription = null,
                    modifier = Modifier.size(16.dp),
                  )
                },
                label = {
                  Text(
                    text = group.name,
                    fontWeight = if (isMember) FontWeight.Bold else FontWeight.Medium,
                  )
                },
                colors = AppSelectionStyles.filterChipColors(),
                border = AppSelectionStyles.filterChipBorder(isMember),
                modifier = Modifier.testTag("recipient_group_chip_${group.id}"),
              )
            }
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

      Spacer(modifier = Modifier.height(4.dp))

      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
      ) {
        TextButton(
          onClick = onDismiss,
          modifier = Modifier.weight(1f).heightIn(min = 48.dp).testTag("cancel_recipient_button"),
        ) {
          Text(strings.cancel)
        }
        Button(
          onClick = {
            val hasPhone = phoneInput.filter { it.isDigit() }.length >= 6
            val hasEmail = email.trim().let { it.contains("@") && it.contains(".") }
            val hasTelegramHandle = telegramHandle.trim().length >= 3
            val hasMessenger = messengerTarget.trim().length >= 3
            val hasWebhook = WebUrlUtils.isValid(webhookUrl)
            when {
              displayName.isBlank() -> {
                errorText = strings.validationMissingNameOrPhone
              }
              preferredPlatform == ForwardChannel.EMAIL && !hasEmail -> {
                errorText = strings.validationMissingEmail
              }
              preferredPlatform == ForwardChannel.WEBHOOK && !hasWebhook -> {
                errorText = strings.validationMissingWebhook
              }
              preferredPlatform == ForwardChannel.TELEGRAM && !hasPhone && !hasTelegramHandle -> {
                errorText = strings.validationMissingNameOrPhone
              }
              preferredPlatform == ForwardChannel.MESSENGER && !hasPhone && !hasMessenger -> {
                errorText =
                  String.format(
                    strings.validationMissingChannelTargetFormat,
                    strings.channelMessenger,
                  )
              }
              !hasPhone && !hasEmail && !hasTelegramHandle && !hasMessenger && !hasWebhook -> {
                errorText = strings.validationMissingNameOrPhone
              }
              else -> {
                onSave(
                  editingRecipient?.id ?: 0L,
                  displayName,
                  phoneInput,
                  countryCode.ifBlank { "880" },
                  preferredPlatform,
                  appType,
                  email,
                  telegramHandle,
                  messengerTarget,
                  if (webhookUrl.isNotBlank()) WebUrlUtils.normalize(webhookUrl) else "",
                  note,
                  selectedGroupIds,
                )
              }
            }
          },
          modifier = Modifier.weight(1.5f).heightIn(min = 48.dp).testTag("save_recipient_button"),
        ) {
          Text(strings.saveAccount)
        }
      }
    }
  }
}
