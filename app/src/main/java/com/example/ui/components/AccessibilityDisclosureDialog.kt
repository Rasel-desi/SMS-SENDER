package com.example.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.ui.strings.AppStrings
import com.example.ui.theme.AppIcons

@Composable
fun AccessibilityDisclosureDialog(
  strings: AppStrings,
  onAgree: () -> Unit,
  onOpenAppInfo: () -> Unit = {},
  onDismiss: () -> Unit,
) {
  AlertDialog(
    onDismissRequest = onDismiss,
    icon = {
      Icon(
        imageVector = AppIcons.VerifiedUser,
        contentDescription = strings.disclosureTitle,
        tint = MaterialTheme.colorScheme.primary,
        modifier = Modifier.size(36.dp),
      )
    },
    title = {
      Text(
        text = strings.disclosureTitle,
        style = MaterialTheme.typography.titleLarge,
      )
    },
    text = {
      Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Text(
          text = strings.disclosureBody,
          style = MaterialTheme.typography.bodyMedium,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Surface(
          shape = MaterialTheme.shapes.small,
          color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.65f),
          modifier = Modifier.fillMaxWidth(),
        ) {
          Column(
            modifier = Modifier.padding(10.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
          ) {
            Text(
              text = strings.restrictedSettingsGuide,
              style = MaterialTheme.typography.bodySmall,
              color = MaterialTheme.colorScheme.onSecondaryContainer,
            )
            OutlinedButton(
              onClick = onOpenAppInfo,
              modifier = Modifier.fillMaxWidth().testTag("disclosure_open_app_info_btn"),
            ) {
              Text(strings.openAppInfoBtn)
            }
          }
        }
      }
    },
    confirmButton = {
      Button(
        onClick = onAgree,
        modifier = Modifier.testTag("accessibility_disclosure_agree_btn"),
      ) {
        Text(strings.disclosureAgree)
      }
    },
    dismissButton = {
      TextButton(
        onClick = onDismiss,
        modifier = Modifier.testTag("accessibility_disclosure_dismiss_btn"),
      ) {
        Text(strings.disclosureLater)
      }
    },
  )
}
