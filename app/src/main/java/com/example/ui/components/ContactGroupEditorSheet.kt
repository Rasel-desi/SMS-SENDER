package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Clear
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.Button
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.ContactGroupEntity
import com.example.data.PhoneUtils
import com.example.data.RecipientEntity
import com.example.ui.strings.AppStrings
import com.example.ui.theme.AppIcons

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ContactGroupEditorSheet(
  strings: AppStrings,
  recipients: List<RecipientEntity>,
  editingGroup: ContactGroupEntity?,
  initialMemberIds: Set<Long>,
  onDismiss: () -> Unit,
  onSave: (id: Long, name: String, description: String, memberIds: Set<Long>) -> Unit,
) {
  val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

  var name by remember(editingGroup) { mutableStateOf(editingGroup?.name.orEmpty()) }
  var description by remember(editingGroup) {
    mutableStateOf(editingGroup?.description.orEmpty())
  }
  var selectedMemberIds by remember(editingGroup, initialMemberIds) {
    mutableStateOf(initialMemberIds)
  }
  var memberSearchQuery by remember(editingGroup) { mutableStateOf("") }
  var errorText by remember { mutableStateOf<String?>(null) }

  val displayedRecipients =
    remember(recipients, memberSearchQuery) {
      val q = memberSearchQuery.trim()
      if (q.isEmpty()) recipients
      else {
        recipients.filter { r ->
          r.displayName.contains(q, ignoreCase = true) ||
            r.phoneDigits.contains(q, ignoreCase = true) ||
            r.email.contains(q, ignoreCase = true) ||
            r.telegramHandle.contains(q, ignoreCase = true) ||
            r.messengerTarget.contains(q, ignoreCase = true)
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
        text = if (editingGroup == null) strings.createGroupTitle else strings.editGroupTitle,
        style = MaterialTheme.typography.titleLarge,
      )

      OutlinedTextField(
        value = name,
        onValueChange = {
          name = it
          errorText = null
        },
        label = { Text(strings.groupNameLabel) },
        placeholder = { Text(strings.groupNameHint) },
        leadingIcon = { Icon(AppIcons.Group, contentDescription = null) },
        singleLine = true,
        modifier = Modifier.fillMaxWidth().testTag("group_name_input"),
      )

      OutlinedTextField(
        value = description,
        onValueChange = { description = it },
        label = { Text(strings.groupDescriptionLabel) },
        leadingIcon = { Icon(Icons.Rounded.Edit, contentDescription = null) },
        singleLine = true,
        modifier = Modifier.fillMaxWidth().testTag("group_description_input"),
      )

      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Column(modifier = Modifier.weight(1f)) {
          Text(
            text = strings.groupMembersLabel,
            style = MaterialTheme.typography.labelLarge,
          )
          Text(
            text = String.format(strings.groupMembersCountFormat, selectedMemberIds.size),
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.primary,
            fontWeight = FontWeight.SemiBold,
          )
        }
        if (recipients.isNotEmpty()) {
          val allSelected = selectedMemberIds.size == recipients.size
          TextButton(
            onClick = {
              selectedMemberIds =
                if (allSelected) emptySet() else recipients.map { it.id }.toSet()
            },
            modifier = Modifier.heightIn(min = 48.dp).testTag("group_members_toggle_all_btn"),
          ) {
            Text(if (allSelected) strings.clearSelectionBtn else strings.selectAllBtn)
          }
        }
      }

      if (recipients.size > 3) {
        OutlinedTextField(
          value = memberSearchQuery,
          onValueChange = { memberSearchQuery = it },
          placeholder = { Text(strings.searchContactsHint) },
          leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null) },
          trailingIcon =
            if (memberSearchQuery.isNotEmpty()) {
              {
                IconButton(onClick = { memberSearchQuery = "" }) {
                  Icon(Icons.Rounded.Clear, contentDescription = strings.cancel)
                }
              }
            } else null,
          singleLine = true,
          modifier = Modifier.fillMaxWidth().testTag("group_member_search_input"),
        )
      }

      if (recipients.isEmpty()) {
        Surface(
          shape = MaterialTheme.shapes.medium,
          color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f),
          modifier = Modifier.fillMaxWidth(),
        ) {
          Text(
            text = strings.noContactsForGroupHint,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(16.dp),
          )
        }
      } else {
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
          displayedRecipients.forEach { recipient ->
            val isMember = recipient.id in selectedMemberIds
            val subline =
              listOfNotNull(
                recipient.phoneDigits.takeIf { it.isNotBlank() }?.let { PhoneUtils.formatDisplay(it) },
                recipient.email.takeIf { it.isNotBlank() },
                recipient.telegramHandle.takeIf { it.isNotBlank() },
                recipient.messengerTarget.takeIf { it.isNotBlank() },
              ).firstOrNull().orEmpty()

            val rowContentColor =
              if (isMember) MaterialTheme.colorScheme.onPrimary
              else MaterialTheme.colorScheme.onSurface
            val rowSecondaryColor =
              if (isMember) MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.85f)
              else MaterialTheme.colorScheme.onSurfaceVariant

            Surface(
              shape = MaterialTheme.shapes.medium,
              color =
                if (isMember) MaterialTheme.colorScheme.primary
                else MaterialTheme.colorScheme.surface,
              border =
                BorderStroke(
                  width = if (isMember) 1.5.dp else 1.dp,
                  color =
                    if (isMember) MaterialTheme.colorScheme.primary
                    else MaterialTheme.colorScheme.outlineVariant,
                ),
              modifier =
                Modifier.fillMaxWidth()
                  .clip(MaterialTheme.shapes.medium)
                  .clickable {
                    selectedMemberIds =
                      if (isMember) selectedMemberIds - recipient.id
                      else selectedMemberIds + recipient.id
                  }
                  .testTag("group_member_row_${recipient.id}"),
            ) {
              Row(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp),
              ) {
                Checkbox(
                  checked = isMember,
                  onCheckedChange = null,
                  colors =
                    CheckboxDefaults.colors(
                      checkedColor = MaterialTheme.colorScheme.onPrimary,
                      checkmarkColor = MaterialTheme.colorScheme.primary,
                      uncheckedColor = MaterialTheme.colorScheme.onSurfaceVariant,
                    ),
                  modifier = Modifier.testTag("group_member_checkbox_${recipient.id}"),
                )
                Icon(
                  imageVector = Icons.Rounded.Person,
                  contentDescription = null,
                  tint = rowSecondaryColor,
                  modifier = Modifier.size(18.dp),
                )
                Column(modifier = Modifier.weight(1f)) {
                  Text(
                    text = recipient.displayName,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = if (isMember) FontWeight.Bold else FontWeight.Medium,
                    color = rowContentColor,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                  )
                  if (subline.isNotBlank()) {
                    Text(
                      text = subline,
                      style = MaterialTheme.typography.bodySmall,
                      color = rowSecondaryColor,
                      maxLines = 1,
                      overflow = TextOverflow.Ellipsis,
                    )
                  }
                }
                Text(
                  text = strings.forwardChannelLabel(recipient.preferredPlatform),
                  style = MaterialTheme.typography.labelSmall,
                  fontWeight = FontWeight.SemiBold,
                  color = if (isMember) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.primary,
                )
              }
            }
          }
        }
      }

      if (errorText != null) {
        Text(
          text = errorText!!,
          color = MaterialTheme.colorScheme.error,
          style = MaterialTheme.typography.bodySmall,
        )
      }

      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
      ) {
        OutlinedButton(
          onClick = onDismiss,
          modifier = Modifier.weight(1f).heightIn(min = 48.dp).testTag("cancel_group_btn"),
        ) {
          Text(strings.cancel)
        }
        Button(
          onClick = {
            if (name.trim().isBlank()) {
              errorText = strings.validationMissingGroupName
            } else {
              onSave(editingGroup?.id ?: 0L, name.trim(), description.trim(), selectedMemberIds)
            }
          },
          modifier = Modifier.weight(1.5f).heightIn(min = 48.dp).testTag("save_group_btn"),
        ) {
          Icon(AppIcons.Group, contentDescription = null, modifier = Modifier.size(18.dp))
          Spacer(modifier = Modifier.width(8.dp))
          Text(strings.saveGroupBtn)
        }
      }
    }
  }
}
