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
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Email
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.Phone
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.InputChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.SuggestionChip
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.automation.WebLinkSender
import com.example.data.ContactGroupEntity
import com.example.data.PairingNumberUtils
import com.example.data.PhoneUtils
import com.example.data.RecipientEntity
import com.example.data.SimSlotFilter
import com.example.data.SmsForwardRuleEntity
import com.example.data.WebUrlUtils
import com.example.data.WhatsAppType
import com.example.ui.SystemReadiness
import com.example.ui.screens.formatFilterTokens
import com.example.ui.screens.parseFilterTokens
import com.example.ui.strings.AppStrings
import com.example.ui.theme.AppIcons
import com.example.ui.theme.AppSelectionStyles

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun SmsForwardRuleSheet(
  strings: AppStrings,
  readiness: SystemReadiness,
  recipients: List<RecipientEntity>,
  contactGroups: List<ContactGroupEntity> = emptyList(),
  groupMembersMap: Map<Long, List<RecipientEntity>> = emptyMap(),
  defaultCountryCode: String,
  editingRule: SmsForwardRuleEntity?,
  onDismiss: () -> Unit,
  onRequestSendSmsPermission: () -> Unit,
  onRequestDualSimPermission: () -> Unit = {},
  onRequestNotificationAccess: () -> Unit = {},
  onSave: (
    existingId: Long,
    ruleName: String,
    recipientId: Long?,
    groupId: Long?,
    groupName: String,
    targetName: String,
    rawPhone: String,
    countryCode: String,
    appType: WhatsAppType,
    forwardToWhatsApp: Boolean,
    forwardViaSms: Boolean,
    forwardViaImo: Boolean,
    forwardViaTelegram: Boolean,
    forwardViaMessenger: Boolean,
    forwardViaViber: Boolean,
    forwardViaEmail: Boolean,
    forwardViaWebhook: Boolean,
    whatsAppPhone: String,
    smsPhone: String,
    imoPhone: String,
    telegramPhone: String,
    messengerTarget: String,
    viberPhone: String,
    targetEmail: String,
    telegramHandle: String,
    targetWebhookUrl: String,
    webhookPairingEnabled: Boolean,
    webhookPairingNumber: String,
    webhookOnlyOtp: Boolean,
    senderFilter: String,
    keywordFilter: String,
    simSlotFilter: SimSlotFilter,
    includeSenderHeader: Boolean,
    autoTapEnabled: Boolean,
    existingForwardedCount: Int,
    existingLastForwardedAt: Long?,
  ) -> Unit,
) {
  val context = LocalContext.current
  val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

  val initialFallbackPhone =
    editingRule?.targetPhone?.takeIf { it.isNotBlank() }?.let { "+$it" }.orEmpty()

  var ruleName by remember(editingRule) { mutableStateOf(editingRule?.ruleName.orEmpty()) }
  var lastAutoFilledRuleName by remember(editingRule) {
    mutableStateOf(editingRule?.ruleName.orEmpty())
  }
  var useGroupTarget by remember(editingRule) { mutableStateOf(editingRule?.groupId != null) }
  var selectedGroupId by remember(editingRule) { mutableStateOf(editingRule?.groupId) }
  var selectedRecipientId by remember(editingRule) { mutableStateOf(editingRule?.recipientId) }
  var targetName by remember(editingRule) { mutableStateOf(editingRule?.targetName.orEmpty()) }
  var countryCode by remember { mutableStateOf(defaultCountryCode) }
  var appType by remember(editingRule) {
    mutableStateOf(editingRule?.appType ?: WhatsAppType.WHATSAPP)
  }

  var forwardToWhatsApp by remember(editingRule) {
    mutableStateOf(editingRule?.forwardToWhatsApp ?: true)
  }
  var forwardViaSms by remember(editingRule) {
    mutableStateOf(editingRule?.forwardViaSms ?: false)
  }
  var forwardViaImo by remember(editingRule) {
    mutableStateOf(editingRule?.forwardViaImo ?: false)
  }
  var forwardViaTelegram by remember(editingRule) {
    mutableStateOf(editingRule?.forwardViaTelegram ?: false)
  }
  var forwardViaMessenger by remember(editingRule) {
    mutableStateOf(editingRule?.forwardViaMessenger ?: false)
  }
  var forwardViaViber by remember(editingRule) {
    mutableStateOf(editingRule?.forwardViaViber ?: false)
  }
  var forwardViaEmail by remember(editingRule) {
    mutableStateOf(editingRule?.forwardViaEmail ?: false)
  }
  var forwardViaWebhook by remember(editingRule) {
    mutableStateOf(editingRule?.forwardViaWebhook ?: false)
  }

  var whatsAppPhoneInput by remember(editingRule) {
    mutableStateOf(
      editingRule?.whatsAppPhone?.takeIf { it.isNotBlank() }?.let { "+$it" }
        ?: initialFallbackPhone
    )
  }
  var smsPhoneInput by remember(editingRule) {
    mutableStateOf(
      editingRule?.smsPhone?.takeIf { it.isNotBlank() }?.let { "+$it" }
        ?: if (editingRule?.forwardViaSms == true) initialFallbackPhone else ""
    )
  }
  var imoPhoneInput by remember(editingRule) {
    mutableStateOf(
      editingRule?.imoPhone?.takeIf { it.isNotBlank() }?.let { "+$it" }
        ?: if (editingRule?.forwardViaImo == true) initialFallbackPhone else ""
    )
  }
  var telegramPhoneInput by remember(editingRule) {
    mutableStateOf(
      editingRule?.telegramPhone?.takeIf { it.isNotBlank() }?.let { "+$it" }
        ?: if (editingRule?.forwardViaTelegram == true) initialFallbackPhone else ""
    )
  }
  var messengerTargetInput by remember(editingRule) {
    mutableStateOf(
      editingRule?.messengerTarget?.takeIf { it.isNotBlank() }?.let { raw ->
        if (raw.all { it.isDigit() }) "+$raw" else raw
      } ?: if (editingRule?.forwardViaMessenger == true) initialFallbackPhone else ""
    )
  }
  var viberPhoneInput by remember(editingRule) {
    mutableStateOf(
      editingRule?.viberPhone?.takeIf { it.isNotBlank() }?.let { "+$it" }
        ?: if (editingRule?.forwardViaViber == true) initialFallbackPhone else ""
    )
  }
  var targetEmail by remember(editingRule) {
    mutableStateOf(editingRule?.targetEmail.orEmpty())
  }
  var telegramHandle by remember(editingRule) {
    mutableStateOf(editingRule?.telegramHandle.orEmpty())
  }
  var targetWebhookUrl by remember(editingRule) {
    mutableStateOf(editingRule?.targetWebhookUrl.orEmpty())
  }
  var webhookPairingEnabled by remember(editingRule) {
    mutableStateOf(editingRule?.webhookPairingEnabled ?: false)
  }
  var webhookPairingNumber by remember(editingRule) {
    mutableStateOf(editingRule?.webhookPairingNumber.orEmpty())
  }
  var webhookOnlyOtp by remember(editingRule) {
    mutableStateOf(editingRule?.webhookOnlyOtp ?: false)
  }

  var primaryPhoneInput by remember(editingRule) {
    val seed =
      listOfNotNull(
        editingRule?.targetPhone?.takeIf { it.isNotBlank() },
        editingRule?.whatsAppPhone?.takeIf { it.isNotBlank() },
        editingRule?.smsPhone?.takeIf { it.isNotBlank() },
        editingRule?.imoPhone?.takeIf { it.isNotBlank() },
        editingRule?.viberPhone?.takeIf { it.isNotBlank() },
        editingRule?.telegramPhone?.takeIf { it.isNotBlank() },
      ).firstOrNull()
    mutableStateOf(seed?.let { "+$it" }.orEmpty())
  }
  var senderTokens by remember(editingRule) {
    mutableStateOf(parseFilterTokens(editingRule?.senderFilter.orEmpty()))
  }
  var pendingSenderInput by remember(editingRule) { mutableStateOf("") }
  var keywordTokens by remember(editingRule) {
    mutableStateOf(parseFilterTokens(editingRule?.keywordFilter.orEmpty()))
  }
  var pendingKeywordInput by remember(editingRule) { mutableStateOf("") }
  var simSlotFilter by remember(editingRule) {
    mutableStateOf(editingRule?.simSlotFilter ?: SimSlotFilter.ALL)
  }
  var includeSenderHeader by remember(editingRule) {
    mutableStateOf(editingRule?.includeSenderHeader ?: true)
  }
  var autoTapEnabled by remember(editingRule) {
    mutableStateOf(editingRule?.autoTapEnabled ?: true)
  }
  var errorText by remember { mutableStateOf<String?>(null) }

  fun currentSeedPhone(): String =
    listOf(
      primaryPhoneInput,
      whatsAppPhoneInput,
      smsPhoneInput,
      imoPhoneInput,
      viberPhoneInput,
      telegramPhoneInput,
      initialFallbackPhone,
    ).firstOrNull { it.filter { c -> c.isDigit() }.length >= 6 }.orEmpty()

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
                if (!pickedName.isNullOrBlank()) {
                  targetName = pickedName
                  if (ruleName.isBlank() || ruleName == lastAutoFilledRuleName) {
                    ruleName = pickedName
                    lastAutoFilledRuleName = pickedName
                  }
                }
              }
              if (numIdx >= 0) {
                val pickedNum = cursor.getString(numIdx)
                if (!pickedNum.isNullOrBlank()) {
                  val previous = primaryPhoneInput
                  primaryPhoneInput = pickedNum
                  if (whatsAppPhoneInput.isBlank() || whatsAppPhoneInput == previous) {
                    whatsAppPhoneInput = pickedNum
                  }
                  if (smsPhoneInput.isBlank() || smsPhoneInput == previous) {
                    smsPhoneInput = pickedNum
                  }
                  if (imoPhoneInput.isBlank() || imoPhoneInput == previous) {
                    imoPhoneInput = pickedNum
                  }
                  if (telegramPhoneInput.isBlank() || telegramPhoneInput == previous) {
                    telegramPhoneInput = pickedNum
                  }
                  if (viberPhoneInput.isBlank() || viberPhoneInput == previous) {
                    viberPhoneInput = pickedNum
                  }
                  if (messengerTargetInput.isBlank() || messengerTargetInput == previous) {
                    messengerTargetInput = pickedNum
                  }
                }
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
        text = if (editingRule == null) strings.createSmsRuleTitle else strings.editSmsRuleTitle,
        style = MaterialTheme.typography.titleLarge,
      )

      if (contactGroups.isNotEmpty() || editingRule?.groupId != null) {
        SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
          SegmentedButton(
            selected = !useGroupTarget,
            onClick = {
              useGroupTarget = false
              errorText = null
            },
            shape = SegmentedButtonDefaults.itemShape(index = 0, count = 2),
            colors = AppSelectionStyles.segmentedButtonColors(),
            modifier = Modifier.testTag("sms_rule_target_mode_single"),
          ) {
            Text(
              text = strings.targetModeSingleLabel,
              fontWeight = if (!useGroupTarget) FontWeight.Bold else FontWeight.Medium,
              maxLines = 1,
              overflow = TextOverflow.Ellipsis,
            )
          }
          SegmentedButton(
            selected = useGroupTarget,
            onClick = {
              useGroupTarget = true
              if (selectedGroupId == null) {
                val firstGroup = contactGroups.firstOrNull()
                if (firstGroup != null) {
                  selectedGroupId = firstGroup.id
                  if (ruleName.isBlank() || ruleName == lastAutoFilledRuleName) {
                    ruleName = firstGroup.name
                    lastAutoFilledRuleName = firstGroup.name
                  }
                }
              }
              errorText = null
            },
            shape = SegmentedButtonDefaults.itemShape(index = 1, count = 2),
            colors = AppSelectionStyles.segmentedButtonColors(),
            modifier = Modifier.testTag("sms_rule_target_mode_group"),
          ) {
            Text(
              text = strings.targetModeGroupLabel,
              fontWeight = if (useGroupTarget) FontWeight.Bold else FontWeight.Medium,
              maxLines = 1,
              overflow = TextOverflow.Ellipsis,
            )
          }
        }
      }

      if (useGroupTarget) {
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
          Text(
            text = strings.selectGroupLabel,
            style = MaterialTheme.typography.labelLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )
          FlowRow(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp),
          ) {
            contactGroups.forEach { group ->
              val isSelected = selectedGroupId == group.id
              val membersCount = groupMembersMap[group.id]?.size ?: 0
              FilterChip(
                selected = isSelected,
                onClick = {
                  selectedGroupId = group.id
                  if (ruleName.isBlank() || ruleName == lastAutoFilledRuleName) {
                    ruleName = group.name
                    lastAutoFilledRuleName = group.name
                  }
                  errorText = null
                },
                leadingIcon = {
                  Icon(
                    imageVector = if (isSelected) Icons.Rounded.Check else AppIcons.Group,
                    contentDescription = null,
                    modifier = Modifier.size(16.dp),
                  )
                },
                label = {
                  Text(
                    text = "${group.name} ($membersCount)",
                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                  )
                },
                colors = AppSelectionStyles.filterChipColors(),
                border = AppSelectionStyles.filterChipBorder(isSelected),
                modifier = Modifier.testTag("sms_rule_group_chip_${group.id}"),
              )
            }
          }
          val chosenMembersCount = selectedGroupId?.let { groupMembersMap[it]?.size ?: 0 } ?: 0
          if (selectedGroupId != null && chosenMembersCount == 0) {
            Surface(
              shape = MaterialTheme.shapes.small,
              color = MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.55f),
              modifier = Modifier.fillMaxWidth(),
            ) {
              Text(
                text = strings.groupRuleEmptyMembersWarning,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onErrorContainer,
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
              )
            }
          }
        }
      } else if (recipients.isNotEmpty()) {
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
                  targetName = account.displayName
                  if (account.phoneDigits.isNotBlank()) {
                    val formatted = PhoneUtils.formatDisplay(account.phoneDigits)
                    primaryPhoneInput = formatted
                    if (whatsAppPhoneInput.isBlank()) whatsAppPhoneInput = formatted
                    if (smsPhoneInput.isBlank()) smsPhoneInput = formatted
                    if (imoPhoneInput.isBlank()) imoPhoneInput = formatted
                    if (telegramPhoneInput.isBlank()) telegramPhoneInput = formatted
                    if (viberPhoneInput.isBlank()) viberPhoneInput = formatted
                    if (messengerTargetInput.isBlank()) {
                      messengerTargetInput = account.messengerTarget.ifBlank { formatted }
                    }
                  } else if (account.messengerTarget.isNotBlank() && messengerTargetInput.isBlank()) {
                    messengerTargetInput = account.messengerTarget
                  }
                  if (account.email.isNotBlank()) targetEmail = account.email
                  if (account.telegramHandle.isNotBlank()) telegramHandle = account.telegramHandle
                  if (account.webhookUrl.isNotBlank()) targetWebhookUrl = account.webhookUrl
                  appType = account.appType
                  when (account.preferredPlatform) {
                    com.example.data.ForwardChannel.WHATSAPP,
                    com.example.data.ForwardChannel.WHATSAPP_BUSINESS -> forwardToWhatsApp = true
                    com.example.data.ForwardChannel.SMS -> forwardViaSms = true
                    com.example.data.ForwardChannel.IMO -> forwardViaImo = true
                    com.example.data.ForwardChannel.TELEGRAM -> forwardViaTelegram = true
                    com.example.data.ForwardChannel.MESSENGER -> forwardViaMessenger = true
                    com.example.data.ForwardChannel.VIBER -> forwardViaViber = true
                    com.example.data.ForwardChannel.EMAIL -> forwardViaEmail = true
                    com.example.data.ForwardChannel.WEBHOOK -> forwardViaWebhook = true
                  }
                  if (ruleName.isBlank() || ruleName == lastAutoFilledRuleName) {
                    ruleName = account.displayName
                    lastAutoFilledRuleName = account.displayName
                  }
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
                modifier = Modifier.testTag("sms_rule_recipient_chip_${account.id}"),
              )
            }
          }
        }
      }

      OutlinedTextField(
        value = ruleName,
        onValueChange = { ruleName = it },
        label = { Text(strings.ruleNameLabel) },
        placeholder = { Text(strings.ruleNameHint) },
        leadingIcon = { Icon(Icons.Rounded.Edit, contentDescription = null) },
        singleLine = true,
        modifier = Modifier.fillMaxWidth().testTag("sms_rule_name_input"),
      )

      if (!useGroupTarget) {
        OutlinedTextField(
          value = targetName,
          onValueChange = {
            targetName = it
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
              modifier = Modifier.testTag("sms_rule_pick_contact_btn"),
            ) {
              Icon(
                imageVector = AppIcons.Contacts,
                contentDescription = strings.pickFromContacts,
                tint = MaterialTheme.colorScheme.primary,
              )
            }
          },
          singleLine = true,
          modifier = Modifier.fillMaxWidth().testTag("sms_rule_target_name_input"),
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
            modifier = Modifier.weight(0.32f).testTag("sms_rule_country_code_input"),
          )
          OutlinedTextField(
            value = primaryPhoneInput,
            onValueChange = { next ->
              val previous = primaryPhoneInput
              primaryPhoneInput = next
              if (whatsAppPhoneInput.isBlank() || whatsAppPhoneInput == previous) {
                whatsAppPhoneInput = next
              }
              if (smsPhoneInput.isBlank() || smsPhoneInput == previous) {
                smsPhoneInput = next
              }
              if (imoPhoneInput.isBlank() || imoPhoneInput == previous) {
                imoPhoneInput = next
              }
              if (telegramPhoneInput.isBlank() || telegramPhoneInput == previous) {
                telegramPhoneInput = next
              }
              if (viberPhoneInput.isBlank() || viberPhoneInput == previous) {
                viberPhoneInput = next
              }
              if (messengerTargetInput.isBlank() || messengerTargetInput == previous) {
                messengerTargetInput = next
              }
              errorText = null
            },
            label = { Text(strings.mobileNumberLabel) },
            placeholder = { Text(strings.phoneHint) },
            leadingIcon = { Icon(Icons.Rounded.Phone, contentDescription = null) },
            singleLine = true,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
            modifier = Modifier.weight(0.68f).testTag("sms_rule_mobile_input"),
          )
        }
      }

      Surface(
        shape = MaterialTheme.shapes.medium,
        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f),
        modifier = Modifier.fillMaxWidth(),
      ) {
        Column(
          modifier = Modifier.fillMaxWidth().padding(12.dp),
          verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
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
              text = strings.simSlotLabel,
              style = MaterialTheme.typography.labelLarge,
            )
          }

          FlowRow(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp),
          ) {
            SimSlotFilter.entries.forEach { slotOption ->
              val labelText =
                when (slotOption) {
                  SimSlotFilter.ALL -> strings.simSlotAll
                  SimSlotFilter.SIM_1 ->
                    if (readiness.sim1CarrierName.isNotBlank())
                      "${strings.simSlot1} (${readiness.sim1CarrierName})"
                    else strings.simSlot1
                  SimSlotFilter.SIM_2 ->
                    if (readiness.sim2CarrierName.isNotBlank())
                      "${strings.simSlot2} (${readiness.sim2CarrierName})"
                    else strings.simSlot2
                  SimSlotFilter.WHATSAPP -> strings.incomingSourceWhatsApp
                }
              val isSelected = simSlotFilter == slotOption
              FilterChip(
                selected = isSelected,
                onClick = { simSlotFilter = slotOption },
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
                    text = labelText,
                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                  )
                },
                colors = AppSelectionStyles.filterChipColors(),
                border = AppSelectionStyles.filterChipBorder(isSelected),
                modifier = Modifier.testTag("sms_rule_sim_chip_${slotOption.name.lowercase()}"),
              )
            }
          }

          if (readiness.sim1PhoneNumber.isNotBlank() || readiness.sim2PhoneNumber.isNotBlank()) {
            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
              if (readiness.sim1PhoneNumber.isNotBlank()) {
                Column(modifier = Modifier.weight(1f)) {
                  Text(
                    text = strings.simSlot1,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.primary,
                    fontWeight = FontWeight.Bold,
                  )
                  Text(
                    text = readiness.sim1PhoneNumber,
                    style = MaterialTheme.typography.labelSmall.copy(fontFamily = FontFamily.Monospace),
                    color = MaterialTheme.colorScheme.onSurface,
                  )
                }
              }
              if (readiness.sim2PhoneNumber.isNotBlank()) {
                Column(modifier = Modifier.weight(1f)) {
                  Text(
                    text = strings.simSlot2,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.primary,
                    fontWeight = FontWeight.Bold,
                  )
                  Text(
                    text = readiness.sim2PhoneNumber,
                    style = MaterialTheme.typography.labelSmall.copy(fontFamily = FontFamily.Monospace),
                    color = MaterialTheme.colorScheme.onSurface,
                  )
                }
              }
            }
          }

          val summaryText =
            when (simSlotFilter) {
              SimSlotFilter.ALL -> strings.simSlotRouteSummaryAll
              SimSlotFilter.SIM_1 -> strings.simSlotRouteSummary1
              SimSlotFilter.SIM_2 -> strings.simSlotRouteSummary2
              SimSlotFilter.WHATSAPP -> strings.whatsAppForwardRouteSummary
            }
          Text(
            text = summaryText,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )

          if ((simSlotFilter == SimSlotFilter.SIM_1 || simSlotFilter == SimSlotFilter.SIM_2) &&
            !readiness.hasPhoneStatePermission
          ) {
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
                onClick = onRequestDualSimPermission,
                modifier = Modifier.heightIn(min = 48.dp).testTag("sms_rule_grant_sim_btn"),
              ) {
                Text(strings.grantDualSimPermissionBtn)
              }
            }
          }

          if (simSlotFilter == SimSlotFilter.WHATSAPP &&
            !readiness.hasNotificationListenerAccess
          ) {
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
                modifier = Modifier.heightIn(min = 48.dp).testTag("sms_rule_grant_notif_btn"),
              ) {
                Text(strings.grantNotificationListenerBtn)
              }
            }
          }
        }
      }

      Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(text = strings.forwardChannelsLabel, style = MaterialTheme.typography.labelLarge)
        FlowRow(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.spacedBy(8.dp),
          verticalArrangement = Arrangement.spacedBy(6.dp),
        ) {
          ChannelToggleChip(
            label = strings.channelWhatsApp,
            selected = forwardToWhatsApp,
            ready = readiness.hasAnyWhatsApp,
            testTag = "sms_rule_whatsapp_chip",
            onClick = {
              val next = !forwardToWhatsApp
              forwardToWhatsApp = next
              if (next && whatsAppPhoneInput.isBlank()) whatsAppPhoneInput = currentSeedPhone()
              errorText = null
            },
          )
          ChannelToggleChip(
            label = strings.channelSms,
            selected = forwardViaSms,
            ready = readiness.hasSendSmsPermission,
            testTag = "sms_rule_sms_chip",
            onClick = {
              val next = !forwardViaSms
              forwardViaSms = next
              if (next && smsPhoneInput.isBlank()) smsPhoneInput = currentSeedPhone()
              errorText = null
              if (next) onRequestSendSmsPermission()
            },
          )
          ChannelToggleChip(
            label = strings.channelImo,
            selected = forwardViaImo,
            ready = readiness.isImoInstalled,
            testTag = "sms_rule_imo_chip",
            onClick = {
              val next = !forwardViaImo
              forwardViaImo = next
              if (next && imoPhoneInput.isBlank()) imoPhoneInput = currentSeedPhone()
              errorText = null
            },
          )
          ChannelToggleChip(
            label = strings.channelTelegram,
            selected = forwardViaTelegram,
            ready = readiness.isTelegramInstalled,
            testTag = "sms_rule_telegram_chip",
            onClick = {
              val next = !forwardViaTelegram
              forwardViaTelegram = next
              if (next && telegramPhoneInput.isBlank()) telegramPhoneInput = currentSeedPhone()
              errorText = null
            },
          )
          ChannelToggleChip(
            label = strings.channelMessenger,
            selected = forwardViaMessenger,
            ready = readiness.isMessengerInstalled,
            testTag = "sms_rule_messenger_chip",
            onClick = {
              val next = !forwardViaMessenger
              forwardViaMessenger = next
              if (next && messengerTargetInput.isBlank()) messengerTargetInput = currentSeedPhone()
              errorText = null
            },
          )
          ChannelToggleChip(
            label = strings.channelViber,
            selected = forwardViaViber,
            ready = readiness.isViberInstalled,
            testTag = "sms_rule_viber_chip",
            onClick = {
              val next = !forwardViaViber
              forwardViaViber = next
              if (next && viberPhoneInput.isBlank()) viberPhoneInput = currentSeedPhone()
              errorText = null
            },
          )
          ChannelToggleChip(
            label = strings.channelEmail,
            selected = forwardViaEmail,
            ready = readiness.isEmailAvailable,
            testTag = "sms_rule_email_chip",
            onClick = {
              forwardViaEmail = !forwardViaEmail
              errorText = null
            },
          )
          ChannelToggleChip(
            label = strings.channelWebhook,
            selected = forwardViaWebhook,
            ready = readiness.isNetworkAvailable,
            testTag = "sms_rule_webhook_chip",
            onClick = {
              forwardViaWebhook = !forwardViaWebhook
              errorText = null
            },
          )
        }
      }

      if (!useGroupTarget && forwardToWhatsApp) {
        Surface(
          shape = MaterialTheme.shapes.medium,
          color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.35f),
          modifier = Modifier.fillMaxWidth(),
        ) {
          Column(
            modifier = Modifier.fillMaxWidth().padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
          ) {
            SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
              WhatsAppType.entries.forEachIndexed { index, type ->
                val isSelected = appType == type
                SegmentedButton(
                  selected = isSelected,
                  onClick = { appType = type },
                  shape =
                    SegmentedButtonDefaults.itemShape(
                      index = index,
                      count = WhatsAppType.entries.size,
                    ),
                  colors = AppSelectionStyles.segmentedButtonColors(),
                ) {
                  Text(
                    text = strings.whatsAppLabel(type),
                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                  )
                }
              }
            }
            OutlinedTextField(
              value = whatsAppPhoneInput,
              onValueChange = {
                whatsAppPhoneInput = it
                errorText = null
              },
              label = { Text(strings.whatsAppPhoneLabel) },
              placeholder = { Text(strings.phoneHint) },
              leadingIcon = { Icon(Icons.Rounded.Phone, contentDescription = null) },
              singleLine = true,
              keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
              modifier = Modifier.fillMaxWidth().testTag("sms_rule_whatsapp_phone_input"),
            )
          }
        }
      } else if (useGroupTarget && forwardToWhatsApp) {
        SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
          WhatsAppType.entries.forEachIndexed { index, type ->
            val isSelected = appType == type
            SegmentedButton(
              selected = isSelected,
              onClick = { appType = type },
              shape =
                SegmentedButtonDefaults.itemShape(
                  index = index,
                  count = WhatsAppType.entries.size,
                ),
              colors = AppSelectionStyles.segmentedButtonColors(),
            ) {
              Text(
                text = strings.whatsAppLabel(type),
                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
              )
            }
          }
        }
      }

      if (!useGroupTarget && forwardViaSms) {
        OutlinedTextField(
          value = smsPhoneInput,
          onValueChange = {
            smsPhoneInput = it
            errorText = null
          },
          label = { Text(strings.smsPhoneLabel) },
          placeholder = { Text(strings.phoneHint) },
          leadingIcon = { Icon(AppIcons.Sms, contentDescription = null) },
          singleLine = true,
          keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
          modifier = Modifier.fillMaxWidth().testTag("sms_rule_sms_phone_input"),
        )
      }

      if (!useGroupTarget && forwardViaImo) {
        OutlinedTextField(
          value = imoPhoneInput,
          onValueChange = {
            imoPhoneInput = it
            errorText = null
          },
          label = { Text(strings.imoPhoneLabel) },
          placeholder = { Text(strings.phoneHint) },
          leadingIcon = { Icon(AppIcons.Chat, contentDescription = null) },
          singleLine = true,
          keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
          modifier = Modifier.fillMaxWidth().testTag("sms_rule_imo_phone_input"),
        )
      }

      if (!useGroupTarget && forwardViaTelegram) {
        Surface(
          shape = MaterialTheme.shapes.medium,
          color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.35f),
          modifier = Modifier.fillMaxWidth(),
        ) {
          Column(
            modifier = Modifier.fillMaxWidth().padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
          ) {
            OutlinedTextField(
              value = telegramPhoneInput,
              onValueChange = {
                telegramPhoneInput = it
                errorText = null
              },
              label = { Text(strings.telegramPhoneLabel) },
              placeholder = { Text(strings.phoneHint) },
              leadingIcon = { Icon(Icons.Rounded.Phone, contentDescription = null) },
              singleLine = true,
              keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
              modifier = Modifier.fillMaxWidth().testTag("sms_rule_telegram_phone_input"),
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
              modifier = Modifier.fillMaxWidth().testTag("sms_rule_telegram_handle_input"),
            )
          }
        }
      }

      if (!useGroupTarget && forwardViaMessenger) {
        OutlinedTextField(
          value = messengerTargetInput,
          onValueChange = {
            messengerTargetInput = it
            errorText = null
          },
          label = { Text(strings.messengerTargetLabel) },
          placeholder = { Text(strings.messengerTargetHint) },
          leadingIcon = { Icon(AppIcons.Chat, contentDescription = null) },
          singleLine = true,
          modifier = Modifier.fillMaxWidth().testTag("sms_rule_messenger_phone_input"),
        )
      }

      if (!useGroupTarget && forwardViaViber) {
        OutlinedTextField(
          value = viberPhoneInput,
          onValueChange = {
            viberPhoneInput = it
            errorText = null
          },
          label = { Text(strings.viberPhoneLabel) },
          placeholder = { Text(strings.phoneHint) },
          leadingIcon = { Icon(Icons.Rounded.Phone, contentDescription = null) },
          singleLine = true,
          keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
          modifier = Modifier.fillMaxWidth().testTag("sms_rule_viber_phone_input"),
        )
      }

      if (!useGroupTarget && forwardViaEmail) {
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
          modifier = Modifier.fillMaxWidth().testTag("sms_rule_email_input"),
        )
      }

      if (!useGroupTarget && forwardViaWebhook) {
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
          modifier = Modifier.fillMaxWidth().testTag("sms_rule_webhook_input"),
        )

        // Web Receiver Pairing Number / Code directly below the web link field (always visible)
        OutlinedTextField(
          value = webhookPairingNumber,
          onValueChange = { next ->
            webhookPairingNumber = next
            webhookPairingEnabled = PairingNumberUtils.sanitize(next).isNotBlank()
            errorText = null
          },
          label = { Text(strings.webhookReceiverPairingLabel) },
          placeholder = { Text(strings.webhookReceiverPairingHint) },
          leadingIcon = { Icon(Icons.Rounded.Lock, contentDescription = null) },
          trailingIcon = {
            IconButton(
              onClick = {
                webhookPairingNumber = PairingNumberUtils.generateSixDigitCode()
                webhookPairingEnabled = true
                errorText = null
              },
              modifier = Modifier.testTag("sms_rule_generate_pairing_btn"),
            ) {
              Icon(
                imageVector = Icons.Rounded.Refresh,
                contentDescription = strings.webhookPairingGenerateBtn,
                modifier = Modifier.size(18.dp),
              )
            }
          },
          supportingText = { Text(strings.webhookReceiverPairingHelper) },
          singleLine = true,
          textStyle = MaterialTheme.typography.bodyMedium.copy(
            fontFamily = FontFamily.Monospace,
            fontWeight = FontWeight.Bold,
          ),
          modifier = Modifier.fillMaxWidth().testTag("sms_rule_webhook_pairing_number_input"),
        )

        Surface(
          shape = MaterialTheme.shapes.medium,
          color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
          modifier = Modifier.fillMaxWidth().testTag("sms_rule_webhook_pairing_card"),
        ) {
          Row(
            modifier = Modifier.fillMaxWidth().padding(12.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
          ) {
            Column(modifier = Modifier.weight(1f).padding(end = 10.dp)) {
              Text(
                text = strings.webhookOnlyOtpTitle,
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.SemiBold,
              )
              Text(
                text = strings.webhookOnlyOtpDesc,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
              )
            }
            Switch(
              checked = webhookOnlyOtp,
              onCheckedChange = { webhookOnlyOtp = it },
              modifier = Modifier.testTag("sms_rule_webhook_only_otp_switch"),
            )
          }
        }
      }

      FilterTokenBuilderSection(
        title = strings.senderFilterLabel,
        placeholder = strings.addSenderTokenHint,
        leadingIcon = Icons.Rounded.Search,
        tokens = senderTokens,
        pendingInput = pendingSenderInput,
        suggestions = listOf("bKash", "Nagad", "Rocket", "Bank"),
        inputTestTag = "sms_rule_sender_filter_input",
        addBtnTestTag = "sms_rule_add_sender_token_btn",
        addButtonContentDescription = strings.addTokenBtn,
        onPendingInputChange = { pendingSenderInput = it },
        onAddToken = { raw ->
          val newTokens = parseFilterTokens(raw)
          if (newTokens.isNotEmpty()) {
            senderTokens = (senderTokens + newTokens).distinctBy { it.lowercase() }
            pendingSenderInput = ""
          }
        },
        onRemoveToken = { token -> senderTokens = senderTokens - token },
      )

      FilterTokenBuilderSection(
        title = strings.keywordFilterLabel,
        placeholder = strings.addKeywordTokenHint,
        leadingIcon = Icons.Rounded.Edit,
        tokens = keywordTokens,
        pendingInput = pendingKeywordInput,
        suggestions = listOf("OTP", "Cash In", "Received", "Alert"),
        inputTestTag = "sms_rule_keyword_filter_input",
        addBtnTestTag = "sms_rule_add_keyword_token_btn",
        addButtonContentDescription = strings.addTokenBtn,
        onPendingInputChange = { pendingKeywordInput = it },
        onAddToken = { raw ->
          val newTokens = parseFilterTokens(raw)
          if (newTokens.isNotEmpty()) {
            keywordTokens = (keywordTokens + newTokens).distinctBy { it.lowercase() }
            pendingKeywordInput = ""
          }
        },
        onRemoveToken = { token -> keywordTokens = keywordTokens - token },
      )

      Surface(
        shape = MaterialTheme.shapes.medium,
        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f),
      ) {
        Column(
          modifier = Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 10.dp),
          verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
          ) {
            Column(modifier = Modifier.weight(1f).padding(end = 12.dp)) {
              Text(
                text = strings.includeSenderHeaderTitle,
                style = MaterialTheme.typography.titleSmall,
              )
              Text(
                text = strings.includeSenderHeaderDesc,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
              )
            }
            Switch(
              checked = includeSenderHeader,
              onCheckedChange = { includeSenderHeader = it },
              modifier = Modifier.testTag("sms_rule_header_switch"),
            )
          }

          if (forwardToWhatsApp || forwardViaTelegram) {
            Row(
              modifier = Modifier.fillMaxWidth(),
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
                modifier = Modifier.testTag("sms_rule_autotap_switch"),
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

      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
      ) {
        TextButton(
          onClick = onDismiss,
          modifier = Modifier.weight(1f).heightIn(min = 48.dp).testTag("cancel_sms_rule_button"),
        ) {
          Text(strings.cancel)
        }
        Button(
          onClick = {
            fun hasDigits(s: String) = s.filter { it.isDigit() }.length >= 6

            val resolvedWa = whatsAppPhoneInput.ifBlank { primaryPhoneInput }
            val resolvedSms = smsPhoneInput.ifBlank { primaryPhoneInput }
            val resolvedImo = imoPhoneInput.ifBlank { primaryPhoneInput }
            val resolvedTg = telegramPhoneInput.ifBlank { primaryPhoneInput }
            val resolvedMsg = messengerTargetInput.ifBlank { primaryPhoneInput }
            val resolvedViber = viberPhoneInput.ifBlank { primaryPhoneInput }

            val anyChannelSelected =
              forwardToWhatsApp ||
                forwardViaSms ||
                forwardViaImo ||
                forwardViaTelegram ||
                forwardViaMessenger ||
                forwardViaViber ||
                forwardViaEmail ||
                forwardViaWebhook

            val hasValidEmail =
              targetEmail.trim().let { it.contains("@") && it.contains(".") }
            val cleanRulePairing = PairingNumberUtils.sanitize(webhookPairingNumber)
            val resolvedWebhookForCheck =
              WebLinkSender.resolveTargetUrl(
                rawUrl = targetWebhookUrl,
                pairingCode = if (webhookPairingEnabled) cleanRulePairing.ifBlank { "123456" } else "",
                profileName = ruleName,
              )
            val hasValidWebhook = WebUrlUtils.isValid(resolvedWebhookForCheck)
            val hasValidRulePairing =
              !webhookPairingEnabled || PairingNumberUtils.isValid(cleanRulePairing)

            val missingChannelName: String? =
              when {
                forwardToWhatsApp && !hasDigits(resolvedWa) -> strings.channelWhatsApp
                forwardViaSms && !hasDigits(resolvedSms) -> strings.channelSms
                forwardViaImo && !hasDigits(resolvedImo) -> strings.channelImo
                forwardViaTelegram &&
                  !hasDigits(resolvedTg) &&
                  telegramHandle.isBlank() -> strings.channelTelegram
                forwardViaMessenger && resolvedMsg.trim().length < 3 ->
                  strings.channelMessenger
                forwardViaViber && !hasDigits(resolvedViber) -> strings.channelViber
                else -> null
              }

            val chosenGroup =
              if (useGroupTarget) contactGroups.firstOrNull { it.id == selectedGroupId } else null

            when {
              !anyChannelSelected -> {
                errorText = strings.validationMissingChannel
              }
              useGroupTarget && chosenGroup == null -> {
                errorText = strings.validationMissingGroupTarget
              }
              !useGroupTarget && missingChannelName != null -> {
                errorText =
                  String.format(strings.validationMissingChannelTargetFormat, missingChannelName)
              }
              !useGroupTarget && forwardViaEmail && !hasValidEmail -> {
                errorText = strings.validationMissingEmail
              }
              !useGroupTarget && forwardViaWebhook && !hasValidWebhook -> {
                errorText = strings.validationMissingWebhook
              }
              !useGroupTarget && forwardViaWebhook && !hasValidRulePairing -> {
                errorText = strings.webhookPairingInvalidError
              }
              else -> {
                val primaryPhone =
                  listOf(
                    primaryPhoneInput,
                    resolvedWa,
                    resolvedSms,
                    resolvedImo,
                    resolvedViber,
                    resolvedTg,
                  ).firstOrNull { hasDigits(it) }.orEmpty()

                val finalSenderFilter =
                  formatFilterTokens(senderTokens + parseFilterTokens(pendingSenderInput))
                val finalKeywordFilter =
                  formatFilterTokens(keywordTokens + parseFilterTokens(pendingKeywordInput))

                onSave(
                  editingRule?.id ?: 0L,
                  ruleName,
                  if (useGroupTarget) null else selectedRecipientId,
                  chosenGroup?.id,
                  chosenGroup?.name.orEmpty(),
                  if (useGroupTarget) chosenGroup?.name.orEmpty() else targetName,
                  if (useGroupTarget) "" else primaryPhone,
                  countryCode.ifBlank { "880" },
                  appType,
                  forwardToWhatsApp,
                  forwardViaSms,
                  forwardViaImo,
                  forwardViaTelegram,
                  forwardViaMessenger,
                  forwardViaViber,
                  forwardViaEmail,
                  forwardViaWebhook,
                  if (!useGroupTarget && forwardToWhatsApp) resolvedWa else "",
                  if (!useGroupTarget && forwardViaSms) resolvedSms else "",
                  if (!useGroupTarget && forwardViaImo) resolvedImo else "",
                  if (!useGroupTarget && forwardViaTelegram) resolvedTg else "",
                  if (!useGroupTarget && forwardViaMessenger) resolvedMsg else "",
                  if (!useGroupTarget && forwardViaViber) resolvedViber else "",
                  if (!useGroupTarget && forwardViaEmail) targetEmail else "",
                  if (!useGroupTarget && forwardViaTelegram) telegramHandle else "",
                  if (!useGroupTarget && forwardViaWebhook) WebUrlUtils.normalize(targetWebhookUrl) else "",
                  if (!useGroupTarget && forwardViaWebhook) webhookPairingEnabled else false,
                  if (!useGroupTarget && forwardViaWebhook && webhookPairingEnabled) cleanRulePairing else "",
                  if (forwardViaWebhook) webhookOnlyOtp else false,
                  finalSenderFilter,
                  finalKeywordFilter,
                  simSlotFilter,
                  includeSenderHeader,
                  autoTapEnabled,
                  editingRule?.forwardedCount ?: 0,
                  editingRule?.lastForwardedAt,
                )
              }
            }
          },
          modifier = Modifier.weight(1.5f).heightIn(min = 48.dp).testTag("save_sms_rule_button"),
        ) {
          Text(strings.saveRule)
        }
      }
    }
  }
}

@Composable
private fun ChannelToggleChip(
  label: String,
  selected: Boolean,
  ready: Boolean,
  testTag: String,
  onClick: () -> Unit,
) {
  FilterChip(
    selected = selected,
    onClick = onClick,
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
        text = if (ready) label else "$label •",
        style = MaterialTheme.typography.labelMedium,
        fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
      )
    },
    colors = AppSelectionStyles.filterChipColors(),
    border = AppSelectionStyles.filterChipBorder(selected),
    modifier = Modifier.testTag(testTag),
  )
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun FilterTokenBuilderSection(
  title: String,
  placeholder: String,
  leadingIcon: androidx.compose.ui.graphics.vector.ImageVector,
  tokens: List<String>,
  pendingInput: String,
  suggestions: List<String>,
  inputTestTag: String,
  addBtnTestTag: String,
  addButtonContentDescription: String,
  onPendingInputChange: (String) -> Unit,
  onAddToken: (String) -> Unit,
  onRemoveToken: (String) -> Unit,
) {
  Surface(
    shape = MaterialTheme.shapes.medium,
    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.35f),
    modifier = Modifier.fillMaxWidth(),
  ) {
    Column(
      modifier = Modifier.fillMaxWidth().padding(12.dp),
      verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
      ) {
        OutlinedTextField(
          value = pendingInput,
          onValueChange = { value ->
            if (value.contains(",")) {
              onAddToken(value)
            } else {
              onPendingInputChange(value)
            }
          },
          label = { Text(title) },
          placeholder = { Text(placeholder) },
          leadingIcon = { Icon(leadingIcon, contentDescription = null) },
          singleLine = true,
          keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
          keyboardActions = KeyboardActions(onDone = { onAddToken(pendingInput) }),
          modifier = Modifier.weight(1f).testTag(inputTestTag),
        )
        FilledTonalIconButton(
          onClick = { onAddToken(pendingInput) },
          enabled = pendingInput.isNotBlank(),
          modifier = Modifier.size(48.dp).testTag(addBtnTestTag),
        ) {
          Icon(
            imageVector = Icons.Rounded.Add,
            contentDescription = addButtonContentDescription,
          )
        }
      }

      if (tokens.isNotEmpty()) {
        FlowRow(
          horizontalArrangement = Arrangement.spacedBy(6.dp),
          verticalArrangement = Arrangement.spacedBy(4.dp),
        ) {
          tokens.forEach { token ->
            InputChip(
              selected = true,
              onClick = { onRemoveToken(token) },
              label = { Text(token, fontWeight = FontWeight.SemiBold) },
              trailingIcon = {
                Icon(
                  imageVector = Icons.Rounded.Close,
                  contentDescription = null,
                  modifier = Modifier.size(16.dp),
                )
              },
              colors = AppSelectionStyles.inputChipColors(),
              border = AppSelectionStyles.inputChipBorder(true),
            )
          }
        }
      }

      val remainingSuggestions =
        suggestions.filter { s -> tokens.none { it.equals(s, ignoreCase = true) } }
      if (remainingSuggestions.isNotEmpty()) {
        Row(
          modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
          horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
          remainingSuggestions.forEach { suggestion ->
            SuggestionChip(
              onClick = { onAddToken(suggestion) },
              label = { Text("+ $suggestion", style = MaterialTheme.typography.labelSmall) },
            )
          }
        }
      }
    }
  }
}
