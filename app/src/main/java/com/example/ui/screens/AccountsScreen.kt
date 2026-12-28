package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Send
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Clear
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Surface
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.ContactGroupEntity
import com.example.data.ForwardChannel
import com.example.data.PhoneUtils
import com.example.data.RecipientEntity
import com.example.ui.MainUiState
import com.example.ui.theme.AppIcons
import com.example.ui.theme.AppSelectionStyles

fun filterContacts(
  contacts: List<RecipientEntity>,
  query: String,
  selectedPlatform: ForwardChannel? = null,
  platformLabelProvider: (ForwardChannel) -> String = { it.name },
  selectedGroupId: Long? = null,
  recipientGroupsMap: Map<Long, List<ContactGroupEntity>> = emptyMap(),
): List<RecipientEntity> {
  val q = query.trim()
  val qDigits = q.filter { it.isDigit() }
  return contacts.filter { r ->
    val matchesPlatform = selectedPlatform == null || r.preferredPlatform == selectedPlatform
    val assignedGroups = recipientGroupsMap[r.id].orEmpty()
    val matchesGroup =
      selectedGroupId == null || assignedGroups.any { it.id == selectedGroupId }
    val matchesPhone =
      r.phoneDigits.contains(q, ignoreCase = true) ||
        PhoneUtils.formatDisplay(r.phoneDigits).contains(q, ignoreCase = true) ||
        (qDigits.isNotEmpty() && r.phoneDigits.contains(qDigits))
    val matchesGroupName = assignedGroups.any { it.name.contains(q, ignoreCase = true) }
    val matchesQuery =
      q.isEmpty() ||
        r.displayName.contains(q, ignoreCase = true) ||
        matchesPhone ||
        r.email.contains(q, ignoreCase = true) ||
        r.telegramHandle.contains(q, ignoreCase = true) ||
        r.messengerTarget.contains(q, ignoreCase = true) ||
        r.webhookUrl.contains(q, ignoreCase = true) ||
        platformLabelProvider(r.preferredPlatform).contains(q, ignoreCase = true) ||
        matchesGroupName
    matchesPlatform && matchesGroup && matchesQuery
  }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun AccountsScreen(
  uiState: MainUiState,
  selectedSubTab: Int = 0,
  onSelectSubTab: (Int) -> Unit = {},
  onAddAccount: () -> Unit,
  onEditAccount: (RecipientEntity) -> Unit,
  onDeleteAccount: (RecipientEntity) -> Unit,
  onScheduleForAccount: (RecipientEntity) -> Unit,
  onCreateGroup: () -> Unit = {},
  onEditGroup: (ContactGroupEntity) -> Unit = {},
  onDeleteGroup: (ContactGroupEntity) -> Unit = {},
  onSendToGroup: (ContactGroupEntity) -> Unit = {},
  modifier: Modifier = Modifier,
) {
  val strings = uiState.strings
  var searchQuery by rememberSaveable { mutableStateOf("") }
  var selectedPlatform by rememberSaveable { mutableStateOf<ForwardChannel?>(null) }
  var selectedGroupId by rememberSaveable { mutableStateOf<Long?>(null) }
  var pendingDeleteRecipient by remember { mutableStateOf<RecipientEntity?>(null) }
  var pendingDeleteGroup by remember { mutableStateOf<ContactGroupEntity?>(null) }

  val filteredContacts =
    remember(
      uiState.recipients,
      searchQuery,
      selectedPlatform,
      selectedGroupId,
      uiState.recipientGroupsMap,
      strings,
    ) {
      filterContacts(
        contacts = uiState.recipients,
        query = searchQuery,
        selectedPlatform = selectedPlatform,
        platformLabelProvider = strings::forwardChannelLabel,
        selectedGroupId = selectedGroupId,
        recipientGroupsMap = uiState.recipientGroupsMap,
      )
    }

  val filteredGroups =
    remember(uiState.contactGroups, searchQuery) {
      val q = searchQuery.trim()
      if (q.isEmpty()) uiState.contactGroups
      else
        uiState.contactGroups.filter {
          it.name.contains(q, ignoreCase = true) || it.description.contains(q, ignoreCase = true)
        }
    }

  Box(modifier = modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
    LazyColumn(
      modifier = Modifier.fillMaxSize().widthIn(max = 720.dp),
      contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 104.dp),
      verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
      item {
        SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
          SegmentedButton(
            selected = selectedSubTab == 0,
            onClick = { onSelectSubTab(0) },
            shape = SegmentedButtonDefaults.itemShape(index = 0, count = 2),
            colors = AppSelectionStyles.segmentedButtonColors(),
            modifier = Modifier.testTag("contacts_subtab_contacts"),
          ) {
            Text(
              text = "${strings.contactsSubTabContacts} (${uiState.recipients.size})",
              fontWeight = if (selectedSubTab == 0) FontWeight.Bold else FontWeight.Medium,
              maxLines = 1,
              overflow = TextOverflow.Ellipsis,
            )
          }
          SegmentedButton(
            selected = selectedSubTab == 1,
            onClick = { onSelectSubTab(1) },
            shape = SegmentedButtonDefaults.itemShape(index = 1, count = 2),
            colors = AppSelectionStyles.segmentedButtonColors(),
            modifier = Modifier.testTag("contacts_subtab_groups"),
          ) {
            Text(
              text = "${strings.contactsSubTabGroups} (${uiState.contactGroups.size})",
              fontWeight = if (selectedSubTab == 1) FontWeight.Bold else FontWeight.Medium,
              maxLines = 1,
              overflow = TextOverflow.Ellipsis,
            )
          }
        }
      }

      item {
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
          ) {
            Text(
              text =
                if (selectedSubTab == 0) {
                  String.format(strings.contactsCountFormat, uiState.recipients.size)
                } else {
                  "${strings.contactsSubTabGroups}: ${uiState.contactGroups.size}"
                },
              style = MaterialTheme.typography.titleMedium,
            )
            if (selectedSubTab == 0) {
              Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                FilledTonalButton(
                  onClick = onCreateGroup,
                  modifier = Modifier.heightIn(min = 48.dp).testTag("header_add_group_btn"),
                ) {
                  Icon(
                    imageVector = AppIcons.GroupAdd,
                    contentDescription = null,
                    modifier = Modifier.size(16.dp),
                  )
                  Spacer(modifier = Modifier.width(6.dp))
                  Text(strings.createGroupBtn)
                }
                FilledTonalButton(
                  onClick = onAddAccount,
                  modifier = Modifier.heightIn(min = 48.dp).testTag("header_add_contact_btn"),
                ) {
                  Icon(
                    imageVector = AppIcons.PersonAdd,
                    contentDescription = null,
                    modifier = Modifier.size(16.dp),
                  )
                  Spacer(modifier = Modifier.width(6.dp))
                  Text(strings.addAccountShort)
                }
              }
            } else {
              FilledTonalButton(
                onClick = onCreateGroup,
                modifier = Modifier.heightIn(min = 48.dp).testTag("header_create_group_btn"),
              ) {
                Icon(
                  imageVector = AppIcons.GroupAdd,
                  contentDescription = null,
                  modifier = Modifier.size(16.dp),
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(strings.createGroupBtn)
              }
            }
          }

          OutlinedTextField(
            value = searchQuery,
            onValueChange = { searchQuery = it },
            placeholder = { Text(strings.searchContactsHint) },
            leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null) },
            trailingIcon =
              if (searchQuery.isNotEmpty()) {
                {
                  IconButton(
                    onClick = { searchQuery = "" },
                    modifier = Modifier.testTag("contacts_search_clear_btn"),
                  ) {
                    Icon(Icons.Rounded.Clear, contentDescription = strings.cancel)
                  }
                }
              } else null,
            singleLine = true,
            modifier = Modifier.fillMaxWidth().testTag("contacts_search_input"),
          )

          if (selectedSubTab == 0 && uiState.recipients.isNotEmpty()) {
            Row(
              modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
              horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
              val isAllPlatforms = selectedPlatform == null
              FilterChip(
                selected = isAllPlatforms,
                onClick = { selectedPlatform = null },
                leadingIcon =
                  if (isAllPlatforms) {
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
                    text = strings.allPlatformsFilter,
                    fontWeight = if (isAllPlatforms) FontWeight.Bold else FontWeight.Medium,
                  )
                },
                colors = AppSelectionStyles.filterChipColors(),
                border = AppSelectionStyles.filterChipBorder(isAllPlatforms),
                modifier = Modifier.testTag("contacts_filter_all"),
              )
              ForwardChannel.entries.forEach { platform ->
                val count = uiState.recipients.count { it.preferredPlatform == platform }
                val isSelected = selectedPlatform == platform
                if (count > 0 || isSelected) {
                  FilterChip(
                    selected = isSelected,
                    onClick = {
                      selectedPlatform = if (isSelected) null else platform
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
                        text = "${strings.forwardChannelLabel(platform)} ($count)",
                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                      )
                    },
                    colors = AppSelectionStyles.filterChipColors(),
                    border = AppSelectionStyles.filterChipBorder(isSelected),
                    modifier =
                      Modifier.testTag("contacts_filter_${platform.name.lowercase()}"),
                  )
                }
              }
            }

            if (uiState.contactGroups.isNotEmpty()) {
              Row(
                modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
              ) {
                val isAllGroups = selectedGroupId == null
                FilterChip(
                  selected = isAllGroups,
                  onClick = { selectedGroupId = null },
                  leadingIcon =
                    if (isAllGroups) {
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
                      text = strings.allGroupsFilter,
                      fontWeight = if (isAllGroups) FontWeight.Bold else FontWeight.Medium,
                    )
                  },
                  colors = AppSelectionStyles.filterChipColors(),
                  border = AppSelectionStyles.filterChipBorder(isAllGroups),
                  modifier = Modifier.testTag("contacts_group_filter_all"),
                )
                uiState.contactGroups.forEach { group ->
                  val membersCount = uiState.groupMembersMap[group.id]?.size ?: 0
                  val isSelected = selectedGroupId == group.id
                  FilterChip(
                    selected = isSelected,
                    onClick = {
                      selectedGroupId = if (isSelected) null else group.id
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
                    modifier = Modifier.testTag("contacts_group_filter_${group.id}"),
                  )
                }
              }
            }
          }
        }
      }

      if (selectedSubTab == 0) {
        if (filteredContacts.isEmpty()) {
          item {
            val isFilteredEmpty = uiState.recipients.isNotEmpty()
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
                      .background(MaterialTheme.colorScheme.secondaryContainer),
                  contentAlignment = Alignment.Center,
                ) {
                  Icon(
                    imageVector =
                      if (isFilteredEmpty) Icons.Rounded.Search else AppIcons.GroupAdd,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.secondary,
                    modifier = Modifier.size(32.dp),
                  )
                }
                Text(
                  text =
                    if (isFilteredEmpty) strings.noMatchingContactsTitle
                    else strings.emptyAccountsTitle,
                  style = MaterialTheme.typography.titleMedium,
                )
                Text(
                  text =
                    if (isFilteredEmpty) strings.noMatchingContactsBody
                    else strings.emptyAccountsBody,
                  style = MaterialTheme.typography.bodyMedium,
                  color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                if (isFilteredEmpty) {
                  FilledTonalButton(
                    onClick = {
                      searchQuery = ""
                      selectedPlatform = null
                      selectedGroupId = null
                    },
                    modifier =
                      Modifier.heightIn(min = 48.dp).testTag("clear_contacts_filter_btn"),
                  ) {
                    Icon(
                      Icons.Rounded.Clear,
                      contentDescription = null,
                      modifier = Modifier.size(18.dp),
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(strings.clearFiltersBtn)
                  }
                } else {
                  FilledTonalButton(
                    onClick = onAddAccount,
                    modifier = Modifier.heightIn(min = 48.dp).testTag("empty_add_account_btn"),
                  ) {
                    Icon(
                      AppIcons.PersonAdd,
                      contentDescription = null,
                      modifier = Modifier.size(18.dp),
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(strings.addAccount)
                  }
                }
              }
            }
          }
        } else {
          items(filteredContacts, key = { it.id }) { recipient ->
            val assignedGroups = uiState.recipientGroupsMap[recipient.id].orEmpty()
            ElevatedCard(
              shape = MaterialTheme.shapes.medium,
              elevation = CardDefaults.elevatedCardElevation(defaultElevation = 2.dp),
              modifier = Modifier.fillMaxWidth().testTag("account_card_${recipient.id}"),
            ) {
              Column(
                modifier = Modifier.fillMaxWidth().padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
              ) {
                Row(
                  modifier = Modifier.fillMaxWidth(),
                  verticalAlignment = Alignment.CenterVertically,
                  horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                  Box(
                    modifier =
                      Modifier.size(46.dp)
                        .clip(CircleShape)
                        .background(MaterialTheme.colorScheme.primaryContainer),
                    contentAlignment = Alignment.Center,
                  ) {
                    Text(
                      text = recipient.displayName.take(1).uppercase(),
                      style = MaterialTheme.typography.titleMedium,
                      color = MaterialTheme.colorScheme.onPrimaryContainer,
                    )
                  }
                  Column(modifier = Modifier.weight(1f)) {
                    Text(
                      text = recipient.displayName,
                      style = MaterialTheme.typography.titleMedium,
                      maxLines = 1,
                      overflow = TextOverflow.Ellipsis,
                    )
                    val contactSubline =
                      listOfNotNull(
                        recipient.phoneDigits.takeIf { it.isNotBlank() }?.let { PhoneUtils.formatDisplay(it) },
                        recipient.messengerTarget.takeIf { it.isNotBlank() },
                        recipient.email.takeIf { it.isNotBlank() },
                        recipient.telegramHandle.takeIf { it.isNotBlank() },
                        recipient.webhookUrl.takeIf { it.isNotBlank() },
                      ).joinToString(" • ")
                    Text(
                      text = contactSubline,
                      style = MaterialTheme.typography.bodyMedium,
                      color = MaterialTheme.colorScheme.onSurfaceVariant,
                      maxLines = 2,
                      overflow = TextOverflow.Ellipsis,
                    )
                  }
                  Surface(
                    shape = MaterialTheme.shapes.small,
                    color = MaterialTheme.colorScheme.secondaryContainer,
                  ) {
                    Text(
                      text = strings.forwardChannelLabel(recipient.preferredPlatform),
                      style = MaterialTheme.typography.labelSmall,
                      color = MaterialTheme.colorScheme.onSecondaryContainer,
                      modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                    )
                  }
                }

                if (assignedGroups.isNotEmpty()) {
                  FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                  ) {
                    assignedGroups.forEach { grp ->
                      Surface(
                        shape = MaterialTheme.shapes.small,
                        color = MaterialTheme.colorScheme.tertiaryContainer,
                      ) {
                        Row(
                          modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                          verticalAlignment = Alignment.CenterVertically,
                          horizontalArrangement = Arrangement.spacedBy(4.dp),
                        ) {
                          Icon(
                            imageVector = AppIcons.Group,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onTertiaryContainer,
                            modifier = Modifier.size(12.dp),
                          )
                          Text(
                            text = grp.name,
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onTertiaryContainer,
                          )
                        }
                      }
                    }
                  }
                }

                if (recipient.note.isNotBlank()) {
                  Text(
                    text = recipient.note,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                  )
                }

                Row(
                  modifier = Modifier.fillMaxWidth(),
                  horizontalArrangement = Arrangement.SpaceBetween,
                  verticalAlignment = Alignment.CenterVertically,
                ) {
                  FilledTonalButton(
                    onClick = { onScheduleForAccount(recipient) },
                    modifier =
                      Modifier.heightIn(min = 48.dp).testTag("schedule_for_account_${recipient.id}"),
                  ) {
                    Icon(
                      imageVector = AppIcons.ScheduleSend,
                      contentDescription = strings.scheduleForAccount,
                      modifier = Modifier.size(16.dp),
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(strings.scheduleForAccount)
                  }

                  Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    IconButton(
                      onClick = { onEditAccount(recipient) },
                      modifier = Modifier.testTag("edit_account_${recipient.id}"),
                    ) {
                      Icon(
                        imageVector = Icons.Rounded.Edit,
                        contentDescription = strings.edit,
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                      )
                    }
                    IconButton(
                      onClick = { pendingDeleteRecipient = recipient },
                      modifier = Modifier.testTag("delete_account_${recipient.id}"),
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
        }
      } else {
        if (filteredGroups.isEmpty()) {
          item {
            val isFilteredEmpty = uiState.contactGroups.isNotEmpty()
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
                    imageVector =
                      if (isFilteredEmpty) Icons.Rounded.Search else AppIcons.GroupAdd,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(32.dp),
                  )
                }
                Text(
                  text =
                    if (isFilteredEmpty) strings.noMatchingContactsTitle
                    else strings.emptyGroupsTitle,
                  style = MaterialTheme.typography.titleMedium,
                )
                Text(
                  text =
                    if (isFilteredEmpty) strings.noMatchingContactsBody
                    else strings.emptyGroupsBody,
                  style = MaterialTheme.typography.bodyMedium,
                  color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                if (isFilteredEmpty) {
                  FilledTonalButton(
                    onClick = { searchQuery = "" },
                    modifier = Modifier.heightIn(min = 48.dp).testTag("clear_groups_search_btn"),
                  ) {
                    Icon(
                      Icons.Rounded.Clear,
                      contentDescription = null,
                      modifier = Modifier.size(18.dp),
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(strings.clearFiltersBtn)
                  }
                } else {
                  FilledTonalButton(
                    onClick = onCreateGroup,
                    modifier = Modifier.heightIn(min = 48.dp).testTag("empty_create_group_btn"),
                  ) {
                    Icon(
                      AppIcons.GroupAdd,
                      contentDescription = null,
                      modifier = Modifier.size(18.dp),
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(strings.createGroupBtn)
                  }
                }
              }
            }
          }
        } else {
          items(filteredGroups, key = { it.id }) { group ->
            val members = uiState.groupMembersMap[group.id].orEmpty()
            ContactGroupCard(
              group = group,
              members = members,
              uiState = uiState,
              onSendToGroup = { onSendToGroup(group) },
              onEdit = { onEditGroup(group) },
              onDelete = { pendingDeleteGroup = group },
            )
          }
        }
      }
    }

    pendingDeleteRecipient?.let { target ->
      AlertDialog(
        onDismissRequest = { pendingDeleteRecipient = null },
        title = { Text(strings.deleteConfirmTitle) },
        text = { Text(String.format(strings.deleteItemConfirmBodyFormat, target.displayName)) },
        confirmButton = {
          TextButton(
            onClick = {
              onDeleteAccount(target)
              pendingDeleteRecipient = null
            },
            colors = ButtonDefaults.textButtonColors(contentColor = MaterialTheme.colorScheme.error),
            modifier = Modifier.testTag("confirm_delete_dialog_btn"),
          ) {
            Text(strings.delete)
          }
        },
        dismissButton = {
          TextButton(
            onClick = { pendingDeleteRecipient = null },
            modifier = Modifier.testTag("cancel_delete_dialog_btn"),
          ) {
            Text(strings.cancel)
          }
        },
      )
    }

    pendingDeleteGroup?.let { targetGroup ->
      AlertDialog(
        onDismissRequest = { pendingDeleteGroup = null },
        title = { Text(strings.deleteConfirmTitle) },
        text = { Text(String.format(strings.deleteItemConfirmBodyFormat, targetGroup.name)) },
        confirmButton = {
          TextButton(
            onClick = {
              onDeleteGroup(targetGroup)
              pendingDeleteGroup = null
            },
            colors = ButtonDefaults.textButtonColors(contentColor = MaterialTheme.colorScheme.error),
            modifier = Modifier.testTag("confirm_delete_dialog_btn"),
          ) {
            Text(strings.delete)
          }
        },
        dismissButton = {
          TextButton(
            onClick = { pendingDeleteGroup = null },
            modifier = Modifier.testTag("cancel_delete_dialog_btn"),
          ) {
            Text(strings.cancel)
          }
        },
      )
    }
  }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun ContactGroupCard(
  group: ContactGroupEntity,
  members: List<RecipientEntity>,
  uiState: MainUiState,
  onSendToGroup: () -> Unit,
  onEdit: () -> Unit,
  onDelete: () -> Unit,
) {
  val strings = uiState.strings
  ElevatedCard(
    shape = MaterialTheme.shapes.medium,
    elevation = CardDefaults.elevatedCardElevation(defaultElevation = 2.dp),
    modifier = Modifier.fillMaxWidth().testTag("contact_group_card_${group.id}"),
  ) {
    Column(
      modifier = Modifier.fillMaxWidth().padding(16.dp),
      verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
      ) {
        Box(
          modifier =
            Modifier.size(46.dp)
              .clip(CircleShape)
              .background(MaterialTheme.colorScheme.tertiaryContainer),
          contentAlignment = Alignment.Center,
        ) {
          Icon(
            imageVector = AppIcons.Group,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.onTertiaryContainer,
          )
        }
        Column(modifier = Modifier.weight(1f)) {
          Text(
            text = group.name,
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.SemiBold,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
          )
          if (group.description.isNotBlank()) {
            Text(
              text = group.description,
              style = MaterialTheme.typography.bodySmall,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
              maxLines = 2,
              overflow = TextOverflow.Ellipsis,
            )
          }
        }
        Surface(
          shape = MaterialTheme.shapes.small,
          color = MaterialTheme.colorScheme.primaryContainer,
        ) {
          Text(
            text = String.format(strings.groupMembersCountFormat, members.size),
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onPrimaryContainer,
            fontWeight = FontWeight.SemiBold,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
          )
        }
      }

      if (members.isNotEmpty()) {
        FlowRow(
          horizontalArrangement = Arrangement.spacedBy(6.dp),
          verticalArrangement = Arrangement.spacedBy(6.dp),
        ) {
          members.forEach { member ->
            Surface(
              shape = MaterialTheme.shapes.small,
              color = MaterialTheme.colorScheme.surfaceVariant,
            ) {
              Text(
                text = member.displayName,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
              )
            }
          }
        }
      } else {
        Text(
          text = strings.groupForwardEmptyMembersError,
          style = MaterialTheme.typography.bodySmall,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
      }

      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        FilledTonalButton(
          onClick = onSendToGroup,
          enabled = members.isNotEmpty(),
          modifier = Modifier.heightIn(min = 48.dp).testTag("send_to_group_btn_${group.id}"),
        ) {
          Icon(
            imageVector = Icons.AutoMirrored.Rounded.Send,
            contentDescription = strings.sendToGroupBtn,
            modifier = Modifier.size(16.dp),
          )
          Spacer(modifier = Modifier.width(6.dp))
          Text(strings.sendToGroupBtn)
        }

        Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
          IconButton(
            onClick = onEdit,
            modifier = Modifier.testTag("edit_group_btn_${group.id}"),
          ) {
            Icon(
              imageVector = Icons.Rounded.Edit,
              contentDescription = strings.edit,
              tint = MaterialTheme.colorScheme.onSurfaceVariant,
            )
          }
          IconButton(
            onClick = onDelete,
            modifier = Modifier.testTag("delete_group_btn_${group.id}"),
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
