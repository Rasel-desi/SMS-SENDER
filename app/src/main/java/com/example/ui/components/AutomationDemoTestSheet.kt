package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Send
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.Notifications
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.Warning
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.automation.SimSlotResolver
import com.example.data.DemoCheckStatus
import com.example.data.DemoTestCheckItem
import com.example.data.DemoTestReport
import com.example.ui.strings.AppStrings
import com.example.ui.theme.AppIcons
import com.example.ui.theme.AppSelectionStyles
import com.example.ui.theme.StatusError
import com.example.ui.theme.StatusSuccess
import com.example.ui.theme.StatusWarning

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun AutomationDemoTestSheet(
  strings: AppStrings,
  report: DemoTestReport?,
  onRunDemoTest: (sender: String, message: String, simSlot: Int) -> Unit,
  onTriggerDemoNotification: () -> Unit,
  onOpenQuickLiveSend: () -> Unit,
  onOpenSettings: () -> Unit,
  onDismiss: () -> Unit,
) {
  val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
  var sampleSender by remember { mutableStateOf("bKash") }
  var sampleMessage by remember {
    mutableStateOf("Your bKash verification OTP code is 482910. Cash In Tk 500.")
  }
  var sampleSimSlot by remember { mutableIntStateOf(1) }

  ModalBottomSheet(
    onDismissRequest = onDismiss,
    sheetState = sheetState,
  ) {
    Column(
      modifier =
        Modifier.fillMaxWidth()
          .verticalScroll(rememberScrollState())
          .padding(horizontal = 20.dp)
          .padding(bottom = 28.dp),
      verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
      ) {
        Box(
          modifier =
            Modifier.size(44.dp)
              .clip(RoundedCornerShape(14.dp))
              .background(MaterialTheme.colorScheme.primaryContainer),
          contentAlignment = Alignment.Center,
        ) {
          Icon(
            imageVector = AppIcons.PlayCircle,
            contentDescription = strings.demoTestTitle,
            tint = MaterialTheme.colorScheme.primary,
            modifier = Modifier.size(24.dp),
          )
        }
        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
          Text(
            text = strings.demoTestTitle,
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.Bold,
          )
          Text(
            text = strings.demoTestSubtitle,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )
        }
        IconButton(
          onClick = onDismiss,
          modifier = Modifier.size(48.dp).testTag("demo_test_close_btn"),
        ) {
          Icon(Icons.Rounded.Close, contentDescription = strings.cancel)
        }
      }

      // 1-tap Demo Presets
      FlowRow(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp),
      ) {
        val isBkash = sampleSender == "bKash"
        FilterChip(
          selected = isBkash,
          onClick = {
            sampleSender = "bKash"
            sampleMessage = "Your bKash verification OTP code is 482910. Cash In Tk 500."
            sampleSimSlot = 1
          },
          label = {
            Text(
              strings.demoTestPresetBkash,
              fontWeight = if (isBkash) FontWeight.Bold else FontWeight.Medium,
            )
          },
          colors = AppSelectionStyles.filterChipColors(),
          border = AppSelectionStyles.filterChipBorder(isBkash),
          modifier = Modifier.testTag("demo_preset_bkash"),
        )
        val isIvac = sampleSender == "IVAC-BD"
        FilterChip(
          selected = isIvac,
          onClick = {
            sampleSender = "IVAC-BD"
            sampleMessage = "IVAC OTP for BGDC101 is 739204. Valid for 5 minutes."
            sampleSimSlot = 1
          },
          label = {
            Text(
              strings.demoTestPresetExtension,
              fontWeight = if (isIvac) FontWeight.Bold else FontWeight.Medium,
            )
          },
          colors = AppSelectionStyles.filterChipColors(),
          border = AppSelectionStyles.filterChipBorder(isIvac),
          modifier = Modifier.testTag("demo_preset_extension"),
        )
        val isGeneral = sampleSender == "+8801712345678"
        FilterChip(
          selected = isGeneral,
          onClick = {
            sampleSender = "+8801712345678"
            sampleMessage = "Demo test message from SMS Sender automation check."
            sampleSimSlot = 2
          },
          label = {
            Text(
              strings.demoTestPresetGeneral,
              fontWeight = if (isGeneral) FontWeight.Bold else FontWeight.Medium,
            )
          },
          colors = AppSelectionStyles.filterChipColors(),
          border = AppSelectionStyles.filterChipBorder(isGeneral),
          modifier = Modifier.testTag("demo_preset_general"),
        )
      }

      // Sample SIM / Source selector
      FlowRow(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
      ) {
        val isSim1 = sampleSimSlot == 1
        FilterChip(
          selected = isSim1,
          onClick = { sampleSimSlot = 1 },
          label = {
            Text(strings.simSlot1, fontWeight = if (isSim1) FontWeight.Bold else FontWeight.Medium)
          },
          colors = AppSelectionStyles.filterChipColors(),
          border = AppSelectionStyles.filterChipBorder(isSim1),
          modifier = Modifier.testTag("demo_sim_1"),
        )
        val isSim2 = sampleSimSlot == 2
        FilterChip(
          selected = isSim2,
          onClick = { sampleSimSlot = 2 },
          label = {
            Text(strings.simSlot2, fontWeight = if (isSim2) FontWeight.Bold else FontWeight.Medium)
          },
          colors = AppSelectionStyles.filterChipColors(),
          border = AppSelectionStyles.filterChipBorder(isSim2),
          modifier = Modifier.testTag("demo_sim_2"),
        )
        val isWa = sampleSimSlot == SimSlotResolver.SOURCE_WHATSAPP
        FilterChip(
          selected = isWa,
          onClick = { sampleSimSlot = SimSlotResolver.SOURCE_WHATSAPP },
          label = {
            Text(
              strings.incomingSourceWhatsApp,
              fontWeight = if (isWa) FontWeight.Bold else FontWeight.Medium,
            )
          },
          colors = AppSelectionStyles.filterChipColors(),
          border = AppSelectionStyles.filterChipBorder(isWa),
          modifier = Modifier.testTag("demo_sim_whatsapp"),
        )
      }

      OutlinedTextField(
        value = sampleSender,
        onValueChange = { sampleSender = it },
        label = { Text(strings.sampleSenderLabel) },
        singleLine = true,
        modifier = Modifier.fillMaxWidth().testTag("demo_sender_input"),
      )

      OutlinedTextField(
        value = sampleMessage,
        onValueChange = { sampleMessage = it },
        label = { Text(strings.sampleBodyLabel) },
        minLines = 2,
        maxLines = 4,
        modifier = Modifier.fillMaxWidth().testTag("demo_message_input"),
      )

      Button(
        onClick = { onRunDemoTest(sampleSender, sampleMessage, sampleSimSlot) },
        modifier = Modifier.fillMaxWidth().heightIn(min = 50.dp).testTag("btn_run_automation_demo"),
      ) {
        Icon(AppIcons.PlayCircle, contentDescription = null, modifier = Modifier.size(20.dp))
        Spacer(Modifier.width(8.dp))
        Text(strings.demoTestRunBtn, fontWeight = FontWeight.SemiBold)
      }

      if (report != null) {
        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))

        Surface(
          shape = RoundedCornerShape(16.dp),
          color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f),
          border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f)),
          modifier = Modifier.fillMaxWidth().testTag("demo_test_report_card"),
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
              Text(
                text =
                  String.format(
                    strings.demoTestResultSummaryFormat,
                    report.passedCount,
                    report.items.size,
                  ),
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold,
              )
              Surface(
                shape = CircleShape,
                color =
                  if (report.extractedOtp.isNotBlank()) StatusSuccess.copy(alpha = 0.16f)
                  else MaterialTheme.colorScheme.surfaceVariant,
              ) {
                Text(
                  text =
                    "${strings.demoTestExtractedOtpLabel}: " +
                      report.extractedOtp.ifBlank { strings.demoTestNoOtpLabel },
                  style = MaterialTheme.typography.labelSmall,
                  fontWeight = FontWeight.SemiBold,
                  color =
                    if (report.extractedOtp.isNotBlank()) StatusSuccess
                    else MaterialTheme.colorScheme.onSurfaceVariant,
                  modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                )
              }
            }

            report.items.forEach { item ->
              DemoCheckResultRow(item = item)
            }

            Text(
              text = strings.demoTestLogNotice,
              style = MaterialTheme.typography.labelSmall,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
          }
        }
      }

      FlowRow(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
      ) {
        FilledTonalButton(
          onClick = onTriggerDemoNotification,
          modifier = Modifier.heightIn(min = 48.dp).testTag("btn_demo_trigger_notif"),
        ) {
          Icon(Icons.Rounded.Notifications, contentDescription = null, modifier = Modifier.size(18.dp))
          Spacer(Modifier.width(6.dp))
          Text(strings.demoTestTriggerNotifBtn)
        }
        OutlinedButton(
          onClick = {
            onDismiss()
            onOpenQuickLiveSend()
          },
          modifier = Modifier.heightIn(min = 48.dp).testTag("btn_demo_open_live_test"),
        ) {
          Icon(
            Icons.AutoMirrored.Rounded.Send,
            contentDescription = null,
            modifier = Modifier.size(18.dp),
          )
          Spacer(Modifier.width(6.dp))
          Text(strings.demoTestOpenQuickSendBtn)
        }
        OutlinedButton(
          onClick = {
            onDismiss()
            onOpenSettings()
          },
          modifier = Modifier.heightIn(min = 48.dp).testTag("btn_demo_open_settings"),
        ) {
          Icon(Icons.Rounded.Settings, contentDescription = null, modifier = Modifier.size(18.dp))
          Spacer(Modifier.width(6.dp))
          Text(strings.openSettingsBtn)
        }
      }
    }
  }
}

@Composable
private fun DemoCheckResultRow(item: DemoTestCheckItem) {
  val (tint, icon) =
    when (item.status) {
      DemoCheckStatus.PASS -> StatusSuccess to Icons.Rounded.CheckCircle
      DemoCheckStatus.WARNING -> StatusWarning to Icons.Rounded.Info
      DemoCheckStatus.FAIL -> StatusError to Icons.Rounded.Warning
    }

  Surface(
    shape = RoundedCornerShape(12.dp),
    color = tint.copy(alpha = 0.09f),
    border = BorderStroke(1.dp, tint.copy(alpha = 0.25f)),
    modifier = Modifier.fillMaxWidth().testTag("demo_check_${item.id}"),
  ) {
    Row(
      modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 10.dp),
      verticalAlignment = Alignment.Top,
      horizontalArrangement = Arrangement.spacedBy(10.dp),
    ) {
      Icon(
        imageVector = icon,
        contentDescription = null,
        tint = tint,
        modifier = Modifier.padding(top = 2.dp).size(18.dp),
      )
      Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
        Text(
          text = item.title,
          style = MaterialTheme.typography.labelLarge,
          fontWeight = FontWeight.SemiBold,
          color = MaterialTheme.colorScheme.onSurface,
        )
        Text(
          text = item.detail,
          style = MaterialTheme.typography.bodySmall,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
      }
    }
  }
}
