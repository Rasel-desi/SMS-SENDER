package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Send
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Clear
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.ExpandLess
import androidx.compose.material.icons.rounded.ExpandMore
import androidx.compose.material.icons.rounded.FilterAlt
import androidx.compose.material.icons.rounded.Group
import androidx.compose.material.icons.rounded.Key
import androidx.compose.material.icons.rounded.PersonSearch
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Science
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.SimCard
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
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.automation.SmsForwarder
import com.example.data.ForwardChannel
import com.example.data.PhoneUtils
import com.example.data.SimSlotFilter
import com.example.data.SmsForwardRuleEntity
import com.example.ui.MainUiState
import com.example.ui.theme.StatusSuccess

enum class RuleFilterMode {
  ALL,
  ACTIVE,
  STRICT_ONLY,
}

fun parseFilterTokens(raw: String): List<String> =
  raw.split(",")
    .map { it.trim() }
    .filter { it.isNotEmpty() }
    .distinctBy { it.lowercase() }

fun formatFilterTokens(tokens: List<String>): String =
  tokens.map { it.trim() }.filter { it.isNotEmpty() }.distinctBy { it.lowercase() }.joinToString(", ")

fun filterSmsRules(
  rules: List<SmsForwardRuleEntity>,
  query: String,
  filterMode: RuleFilterMode,
): List<SmsForwardRuleEntity> {
  val q = query.trim()
  return rules.filter { rule ->
    val matchesMode =
      when (filterMode) {
        RuleFilterMode.ALL -> true
        RuleFilterMode.ACTIVE -> rule.isEnabled
        RuleFilterMode.STRICT_ONLY ->
          rule.senderFilter.isNotBlank() ||
            rule.keywordFilter.isNotBlank() ||
            rule.simSlotFilter != SimSlotFilter.ALL
      }
    val matchesQuery =
      q.isEmpty() ||
        rule.ruleName.contains(q, ignoreCase = true) ||
        rule.targetName.contains(q, ignoreCase = true) ||
        rule.senderFilter.contains(q, ignoreCase = true) ||
        rule.keywordFilter.contains(q, ignoreCase = true) ||
        rule.simSlotFilter.name.contains(q, ignoreCase = true) ||
        rule.enabledChannels().any { it.name.contains(q, ignoreCase = true) }
    matchesMode && matchesQuery
  }
}

fun findMatchingRulesForSample(
  rules: List<SmsForwardRuleEntity>,
  sampleSender: String,
  sampleBody: String,
  sampleSimSlot: Int = 1,
): List<SmsForwardRuleEntity> {
  if (sampleSender.isBlank() && sampleBody.isBlank()) return emptyList()
  return rules.filter { rule ->
    SmsForwarder.matchesRule(rule, sampleSender.trim(), sampleBody, sampleSimSlot)
  }
}

@Composable
fun SmsFilterRulesScreen(
  uiState: MainUiState,
  onToggleRule: (SmsForwardRuleEntity, Boolean) -> Unit,
  onTestRule: (SmsForwardRuleEntity) -> Unit,
  onEditRule: (SmsForwardRuleEntity) -> Unit,
  onDeleteRule: (SmsForwardRuleEntity) -> Unit,
  onCreateNewRule: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val strings = uiState.strings
  var searchQuery by rememberSaveable { mutableStateOf("") }
  var filterMode by rememberSaveable { mutableStateOf(RuleFilterMode.ALL) }
  var showSimulator by rememberSaveable { mutableStateOf(false) }
  var sampleSender by rememberSaveable { mutableStateOf("") }
  var sampleBody by rememberSaveable { mutableStateOf("") }
  var sampleSimSlot by rememberSaveable { mutableIntStateOf(1) }
  var pendingDeleteRule by remember { mutableStateOf<SmsForwardRuleEntity?>(null) }

  val totalCount = uiState.smsRules.size
  val activeCount = remember(uiState.smsRules) { uiState.smsRules.count { it.isEnabled } }
  val strictCount =
    remember(uiState.smsRules) {
      uiState.smsRules.count {
        it.senderFilter.isNotBlank() ||
          it.keywordFilter.isNotBlank() ||
          it.simSlotFilter != SimSlotFilter.ALL
      }
    }

  val filteredRules =
    remember(uiState.smsRules, searchQuery, filterMode) {
      filterSmsRules(uiState.smsRules, searchQuery, filterMode)
    }

  val simulatorMatches =
    remember(uiState.smsRules, sampleSender, sampleBody, sampleSimSlot) {
      findMatchingRulesForSample(uiState.smsRules, sampleSender, sampleBody, sampleSimSlot)
    }

  Box(modifier = modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
    LazyColumn(
      modifier = Modifier.fillMaxSize().widthIn(max = 720.dp),
      contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 104.dp),
      verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
      item {
        FilterRulesHeroCard(
          title = strings.filterRulesScreenTitle,
          subtitle = strings.filterRulesSubtitle,
          totalCount = totalCount,
          activeCount = activeCount,
          strictCount = strictCount,
          totalLabel = strings.logsTotalLabel,
          activeLabel = strings.filterModeActive,
          strictLabel = strings.strictFilterCountLabel,
        )
      }

      if (uiState.smsRules.isNotEmpty()) {
        item {
          RuleSimulatorCard(
            expanded = showSimulator,
            onToggleExpand = { showSimulator = !showSimulator },
            sampleSender = sampleSender,
            onSampleSenderChange = { sampleSender = it },
            sampleBody = sampleBody,
            onSampleBodyChange = { sampleBody = it },
            sampleSimSlot = sampleSimSlot,
            onSampleSimSlotChange = { sampleSimSlot = it },
            matchedRules = simulatorMatches,
            uiState = uiState,
          )
        }

        item {
          OutlinedTextField(
            value = searchQuery,
            onValueChange = { searchQuery = it },
            placeholder = { Text(strings.filterRulesSearchHint) },
            leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null) },
            trailingIcon =
              if (searchQuery.isNotEmpty()) {
                {
                  IconButton(
                    onClick = { searchQuery = "" },
                    modifier = Modifier.testTag("filter_rules_search_clear"),
                  ) {
                    Icon(Icons.Rounded.Clear, contentDescription = strings.cancel)
                  }
                }
              } else null,
            singleLine = true,
            modifier = Modifier.fillMaxWidth().testTag("filter_rules_search_input"),
          )
        }

        item {
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
          ) {
            FilterChip(
              selected = filterMode == RuleFilterMode.ALL,
              onClick = { filterMode = RuleFilterMode.ALL },
              label = { Text("${strings.filterModeAll} ($totalCount)") },
              modifier = Modifier.testTag("rule_filter_all"),
            )
            FilterChip(
              selected = filterMode == RuleFilterMode.ACTIVE,
              onClick = { filterMode = RuleFilterMode.ACTIVE },
              label = { Text("${strings.filterModeActive} ($activeCount)") },
              modifier = Modifier.testTag("rule_filter_active"),
            )
            FilterChip(
              selected = filterMode == RuleFilterMode.STRICT_ONLY,
              onClick = { filterMode = RuleFilterMode.STRICT_ONLY },
              label = { Text("${strings.filterModeStrict} ($strictCount)") },
              modifier = Modifier.testTag("rule_filter_strict"),
            )
          }
        }
      }

      if (filteredRules.isEmpty()) {
        item {
          val isFilteredEmpty = uiState.smsRules.isNotEmpty()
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
                    if (isFilteredEmpty) Icons.Rounded.Search else Icons.Rounded.FilterAlt,
                  contentDescription = null,
                  tint = MaterialTheme.colorScheme.primary,
                  modifier = Modifier.size(32.dp),
                )
              }
              Text(
                text =
                  if (isFilteredEmpty) strings.noMatchingRulesTitle else strings.emptySmsRulesTitle,
                style = MaterialTheme.typography.titleMedium,
              )
              Text(
                text =
                  if (isFilteredEmpty) strings.noMatchingRulesBody else strings.filterRulesSubtitle,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
              )
              if (isFilteredEmpty) {
                FilledTonalButton(
                  onClick = {
                    searchQuery = ""
                    filterMode = RuleFilterMode.ALL
                  },
                  modifier =
                    Modifier.heightIn(min = 48.dp).testTag("clear_filter_rules_search_btn"),
                ) {
                  Icon(Icons.Rounded.Clear, contentDescription = null, modifier = Modifier.size(18.dp))
                  Spacer(modifier = Modifier.width(8.dp))
                  Text(strings.clearFiltersBtn)
                }
              } else {
                FilledTonalButton(
                  onClick = onCreateNewRule,
                  modifier =
                    Modifier.heightIn(min = 48.dp).testTag("empty_create_filter_rule_btn"),
                ) {
                  Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                  Spacer(modifier = Modifier.width(8.dp))
                  Text(strings.newSmsRule)
                }
              }
            }
          }
        }
      } else {
        items(filteredRules, key = { it.id }) { rule ->
          FilterRulePipelineCard(
            rule = rule,
            uiState = uiState,
            onToggle = { enabled -> onToggleRule(rule, enabled) },
            onTest = { onTestRule(rule) },
            onEdit = { onEditRule(rule) },
            onDelete = { pendingDeleteRule = rule },
          )
        }
      }
    }

    pendingDeleteRule?.let { rule ->
      AlertDialog(
        onDismissRequest = { pendingDeleteRule = null },
        title = { Text(strings.deleteConfirmTitle) },
        text = { Text(String.format(strings.deleteItemConfirmBodyFormat, rule.ruleName)) },
        confirmButton = {
          TextButton(
            onClick = {
              onDeleteRule(rule)
              pendingDeleteRule = null
            },
            colors = ButtonDefaults.textButtonColors(contentColor = MaterialTheme.colorScheme.error),
            modifier = Modifier.testTag("confirm_delete_dialog_btn"),
          ) {
            Text(strings.delete)
          }
        },
        dismissButton = {
          TextButton(
            onClick = { pendingDeleteRule = null },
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
private fun FilterRulesHeroCard(
  title: String,
  subtitle: String,
  totalCount: Int,
  activeCount: Int,
  strictCount: Int,
  totalLabel: String,
  activeLabel: String,
  strictLabel: String,
) {
  val gradient =
    Brush.linearGradient(
      colors =
        listOf(
          MaterialTheme.colorScheme.primary,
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
      verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
      Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
      ) {
        Box(
          modifier =
            Modifier.size(44.dp)
              .clip(CircleShape)
              .background(MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.18f)),
          contentAlignment = Alignment.Center,
        ) {
          Icon(
            imageVector = Icons.Rounded.FilterAlt,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.onPrimary,
          )
        }
        Column(modifier = Modifier.weight(1f)) {
          Text(
            text = title,
            style = MaterialTheme.typography.titleLarge,
            color = MaterialTheme.colorScheme.onPrimary,
            fontWeight = FontWeight.Bold,
          )
          Text(
            text = subtitle,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.88f),
          )
        }
      }

      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
      ) {
        HeroStatBadge(value = totalCount, label = totalLabel, modifier = Modifier.weight(1f))
        HeroStatBadge(value = activeCount, label = activeLabel, modifier = Modifier.weight(1f))
        HeroStatBadge(value = strictCount, label = strictLabel, modifier = Modifier.weight(1f))
      }
    }
  }
}

@Composable
private fun HeroStatBadge(value: Int, label: String, modifier: Modifier = Modifier) {
  Surface(
    shape = MaterialTheme.shapes.small,
    color = MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.16f),
    modifier = modifier,
  ) {
    Column(
      modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp),
      horizontalAlignment = Alignment.CenterHorizontally,
    ) {
      Text(
        text = value.toString(),
        style = MaterialTheme.typography.titleMedium,
        fontWeight = FontWeight.Bold,
        color = MaterialTheme.colorScheme.onPrimary,
      )
      Text(
        text = label,
        style = MaterialTheme.typography.labelSmall,
        color = MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.9f),
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
      )
    }
  }
}

@Composable
private fun RuleSimulatorCard(
  expanded: Boolean,
  onToggleExpand: () -> Unit,
  sampleSender: String,
  onSampleSenderChange: (String) -> Unit,
  sampleBody: String,
  onSampleBodyChange: (String) -> Unit,
  sampleSimSlot: Int,
  onSampleSimSlotChange: (Int) -> Unit,
  matchedRules: List<SmsForwardRuleEntity>,
  uiState: MainUiState,
) {
  val strings = uiState.strings
  ElevatedCard(
    shape = MaterialTheme.shapes.medium,
    modifier = Modifier.fillMaxWidth(),
  ) {
    Column(modifier = Modifier.fillMaxWidth().padding(14.dp)) {
      Row(
        modifier =
          Modifier.fillMaxWidth()
            .heightIn(min = 48.dp)
            .clip(MaterialTheme.shapes.small)
            .clickable(onClick = onToggleExpand)
            .padding(horizontal = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp),
      ) {
        Icon(
          imageVector = Icons.Rounded.Science,
          contentDescription = null,
          tint = MaterialTheme.colorScheme.primary,
        )
        Column(modifier = Modifier.weight(1f)) {
          Text(text = strings.ruleSimulatorTitle, style = MaterialTheme.typography.titleSmall)
          Text(
            text = strings.ruleSimulatorDesc,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )
        }
        Icon(
          imageVector = if (expanded) Icons.Rounded.ExpandLess else Icons.Rounded.ExpandMore,
          contentDescription = strings.ruleSimulatorTitle,
          modifier = Modifier.testTag("rule_simulator_toggle"),
        )
      }

      AnimatedVisibility(visible = expanded) {
        Column(
          modifier = Modifier.fillMaxWidth().padding(top = 12.dp),
          verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
          Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(
              text = strings.sampleSimLabel,
              style = MaterialTheme.typography.labelMedium,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
              val simOptions = listOf(1 to strings.simSlot1, 2 to strings.simSlot2)
              simOptions.forEachIndexed { index, (slotNum, slotTitle) ->
                SegmentedButton(
                  selected = sampleSimSlot == slotNum,
                  onClick = { onSampleSimSlotChange(slotNum) },
                  shape = SegmentedButtonDefaults.itemShape(index = index, count = simOptions.size),
                  modifier = Modifier.testTag("simulator_sim_$slotNum"),
                ) {
                  Text(slotTitle)
                }
              }
            }
          }
          OutlinedTextField(
            value = sampleSender,
            onValueChange = onSampleSenderChange,
            label = { Text(strings.sampleSenderLabel) },
            placeholder = { Text(strings.sampleSenderHint) },
            singleLine = true,
            modifier = Modifier.fillMaxWidth().testTag("simulator_sender_input"),
          )
          OutlinedTextField(
            value = sampleBody,
            onValueChange = onSampleBodyChange,
            label = { Text(strings.sampleBodyLabel) },
            placeholder = { Text(strings.sampleBodyHint) },
            minLines = 2,
            maxLines = 3,
            modifier = Modifier.fillMaxWidth().testTag("simulator_body_input"),
          )

          if (sampleSender.isNotBlank() || sampleBody.isNotBlank()) {
            val hasMatches = matchedRules.isNotEmpty()
            val containerColor =
              if (hasMatches) StatusSuccess.copy(alpha = 0.14f)
              else MaterialTheme.colorScheme.surfaceVariant
            val contentColor =
              if (hasMatches) StatusSuccess else MaterialTheme.colorScheme.onSurfaceVariant
            Surface(
              shape = MaterialTheme.shapes.small,
              color = containerColor,
              modifier = Modifier.fillMaxWidth().testTag("simulator_result_banner"),
            ) {
              Column(
                modifier = Modifier.padding(10.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp),
              ) {
                Row(
                  verticalAlignment = Alignment.CenterVertically,
                  horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                  if (hasMatches) {
                    Icon(
                      imageVector = Icons.Rounded.CheckCircle,
                      contentDescription = null,
                      tint = contentColor,
                      modifier = Modifier.size(16.dp),
                    )
                  }
                  Text(
                    text =
                      if (hasMatches) String.format(strings.simulatorMatchedFormat, matchedRules.size)
                      else strings.simulatorNoMatch,
                    style = MaterialTheme.typography.labelLarge,
                    color = contentColor,
                    fontWeight = FontWeight.SemiBold,
                  )
                }
                matchedRules.forEach { matched ->
                  val channelsText =
                    matched.enabledChannels().joinToString(", ") { strings.forwardChannelLabel(it) }
                  Text(
                    text = "• ${matched.ruleName} → $channelsText",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurface,
                  )
                }
              }
            }
          }
        }
      }
    }
  }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun FilterRulePipelineCard(
  rule: SmsForwardRuleEntity,
  uiState: MainUiState,
  onToggle: (Boolean) -> Unit,
  onTest: () -> Unit,
  onEdit: () -> Unit,
  onDelete: () -> Unit,
) {
  val strings = uiState.strings
  val senderTokens = remember(rule.senderFilter) { parseFilterTokens(rule.senderFilter) }
  val keywordTokens = remember(rule.keywordFilter) { parseFilterTokens(rule.keywordFilter) }

  ElevatedCard(
    shape = MaterialTheme.shapes.medium,
    elevation = CardDefaults.elevatedCardElevation(defaultElevation = 2.dp),
    modifier = Modifier.fillMaxWidth().testTag("filter_rule_card_${rule.id}"),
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
        Column(modifier = Modifier.weight(1f).padding(end = 8.dp)) {
          Text(
            text = rule.ruleName,
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.SemiBold,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
          )
          val targetSubtitle =
            if (rule.groupId != null) {
              val membersCount = uiState.groupMembersMap[rule.groupId]?.size ?: 0
              String.format(
                strings.groupTargetBadgeFormat,
                rule.groupName.ifBlank { rule.targetName },
                membersCount,
              )
            } else {
              rule.targetName
            }
          Text(
            text = targetSubtitle,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
          )
        }
        Switch(
          checked = rule.isEnabled,
          onCheckedChange = onToggle,
          modifier = Modifier.testTag("filter_rule_switch_${rule.id}"),
        )
      }

      // IF condition block: Sender + Keyword filters
      Surface(
        shape = MaterialTheme.shapes.small,
        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
        modifier = Modifier.fillMaxWidth(),
      ) {
        Column(
          modifier = Modifier.fillMaxWidth().padding(12.dp),
          verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
          ConditionTokenGroup(
            icon = Icons.Rounded.SimCard,
            label = strings.simSlotConditionLabel,
            tokens =
              if (rule.simSlotFilter == SimSlotFilter.ALL) emptyList()
              else listOf(strings.simSlotFilterLabel(rule.simSlotFilter)),
            fallbackLabel = strings.simSlotAll,
            chipContainerColor = MaterialTheme.colorScheme.primaryContainer,
            chipContentColor = MaterialTheme.colorScheme.onPrimaryContainer,
          )

          ConditionTokenGroup(
            icon = Icons.Rounded.PersonSearch,
            label = strings.ruleConditionSenderLabel,
            tokens = senderTokens,
            fallbackLabel = strings.ruleConditionAnySender,
            chipContainerColor = MaterialTheme.colorScheme.secondaryContainer,
            chipContentColor = MaterialTheme.colorScheme.onSecondaryContainer,
          )

          ConditionTokenGroup(
            icon = Icons.Rounded.Key,
            label = strings.ruleConditionKeywordLabel,
            tokens = keywordTokens,
            fallbackLabel = strings.ruleConditionAnyKeyword,
            chipContainerColor = MaterialTheme.colorScheme.tertiaryContainer,
            chipContentColor = MaterialTheme.colorScheme.onTertiaryContainer,
          )
        }
      }

      // THEN action block: Target platforms
      Surface(
        shape = MaterialTheme.shapes.small,
        color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.35f),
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
              imageVector = Icons.AutoMirrored.Rounded.Send,
              contentDescription = null,
              tint = MaterialTheme.colorScheme.primary,
              modifier = Modifier.size(16.dp),
            )
            Text(
              text = strings.ruleActionForwardLabel,
              style = MaterialTheme.typography.labelMedium,
              color = MaterialTheme.colorScheme.primary,
              fontWeight = FontWeight.SemiBold,
            )
          }

          FlowRow(
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp),
          ) {
            if (rule.groupId != null) {
              val membersCount = uiState.groupMembersMap[rule.groupId]?.size ?: 0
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
                    imageVector = Icons.Rounded.Group,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onTertiaryContainer,
                    modifier = Modifier.size(12.dp),
                  )
                  Text(
                    text =
                      String.format(
                        strings.groupTargetBadgeFormat,
                        rule.groupName.ifBlank { rule.targetName },
                        membersCount,
                      ),
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onTertiaryContainer,
                    fontWeight = FontWeight.SemiBold,
                  )
                }
              }
            }
            rule.enabledChannels().forEach { channel ->
              val dest = rule.destinationForChannel(channel)
              val destDisplay =
                if (dest.isNotBlank() && dest.all { it.isDigit() }) PhoneUtils.formatDisplay(dest)
                else dest
              val label =
                if (destDisplay.isNotBlank()) "${strings.forwardChannelLabel(channel)} • $destDisplay"
                else strings.forwardChannelLabel(channel)
              Surface(
                shape = MaterialTheme.shapes.small,
                color =
                  if (channel == ForwardChannel.SMS) MaterialTheme.colorScheme.tertiaryContainer
                  else MaterialTheme.colorScheme.primaryContainer,
              ) {
                Text(
                  text = label,
                  style = MaterialTheme.typography.labelSmall,
                  color =
                    if (channel == ForwardChannel.SMS) MaterialTheme.colorScheme.onTertiaryContainer
                    else MaterialTheme.colorScheme.onPrimaryContainer,
                  modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                )
              }
            }
          }
        }
      }

      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Text(
          text = String.format(strings.forwardedCountFormat, rule.forwardedCount),
          style = MaterialTheme.typography.labelMedium,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
        )

        Row(
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(4.dp),
        ) {
          FilledTonalButton(
            onClick = onTest,
            modifier = Modifier.heightIn(min = 48.dp).testTag("test_filter_rule_btn_${rule.id}"),
          ) {
            Icon(
              imageVector = Icons.Rounded.PlayArrow,
              contentDescription = strings.testForwardBtn,
              modifier = Modifier.size(16.dp),
            )
            Spacer(modifier = Modifier.width(4.dp))
            Text(strings.testForwardBtn)
          }
          IconButton(
            onClick = onEdit,
            modifier = Modifier.testTag("edit_filter_rule_btn_${rule.id}"),
          ) {
            Icon(
              imageVector = Icons.Rounded.Edit,
              contentDescription = strings.edit,
              tint = MaterialTheme.colorScheme.onSurfaceVariant,
            )
          }
          IconButton(
            onClick = onDelete,
            modifier = Modifier.testTag("delete_filter_rule_btn_${rule.id}"),
          ) {
            Icon(
              imageVector = Icons.Rounded.DeleteOutline,
              contentDescription = strings.delete,
              tint = MaterialTheme.colorScheme.error,
            )
          }
        }
      }
    }
  }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun ConditionTokenGroup(
  icon: androidx.compose.ui.graphics.vector.ImageVector,
  label: String,
  tokens: List<String>,
  fallbackLabel: String,
  chipContainerColor: Color,
  chipContentColor: Color,
) {
  Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
    Row(
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.spacedBy(6.dp),
    ) {
      Icon(
        imageVector = icon,
        contentDescription = null,
        tint = MaterialTheme.colorScheme.onSurfaceVariant,
        modifier = Modifier.size(16.dp),
      )
      Text(
        text = label,
        style = MaterialTheme.typography.labelMedium,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        fontWeight = FontWeight.Medium,
      )
    }

    FlowRow(
      horizontalArrangement = Arrangement.spacedBy(6.dp),
      verticalArrangement = Arrangement.spacedBy(6.dp),
    ) {
      if (tokens.isEmpty()) {
        Surface(
          shape = MaterialTheme.shapes.small,
          color = MaterialTheme.colorScheme.surface,
        ) {
          Text(
            text = fallbackLabel,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
          )
        }
      } else {
        tokens.forEach { token ->
          Surface(shape = MaterialTheme.shapes.small, color = chipContainerColor) {
            Text(
              text = token,
              style = MaterialTheme.typography.labelSmall,
              color = chipContentColor,
              fontWeight = FontWeight.Medium,
              modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
            )
          }
        }
      }
    }
  }
}
