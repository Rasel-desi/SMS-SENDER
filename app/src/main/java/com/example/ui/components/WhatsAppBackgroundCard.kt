package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Phone
import androidx.compose.material.icons.rounded.Send
import androidx.compose.material.icons.rounded.Warning
import androidx.compose.material3.Button
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.HorizontalDivider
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
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.WhatsAppBackgroundConfig
import com.example.data.WhatsAppBackgroundProvider
import com.example.data.WhatsAppBgTestState
import com.example.ui.strings.AppStrings
import com.example.ui.theme.AppIcons
import com.example.ui.theme.AppSelectionStyles
import com.example.ui.theme.StatusError
import com.example.ui.theme.StatusSuccess
import com.example.ui.theme.StatusWarning

@Composable
fun WhatsAppBackgroundCard(
  strings: AppStrings,
  config: WhatsAppBackgroundConfig,
  testState: WhatsAppBgTestState,
  onSaveConfig: (WhatsAppBackgroundConfig) -> Unit,
  onTestSend: (WhatsAppBackgroundConfig, String, String) -> Unit,
  onDismissTestState: () -> Unit,
  modifier: Modifier = Modifier,
) {
  var enabled by remember(config.enabled) { mutableStateOf(config.enabled) }
  var provider by remember(config.provider) { mutableStateOf(config.provider) }
  var phoneNumberId by remember(config.phoneNumberId) { mutableStateOf(config.phoneNumberId) }
  var accessToken by remember(config.accessToken) { mutableStateOf(config.accessToken) }
  var apiVersion by remember(config.apiVersion) { mutableStateOf(config.apiVersion) }
  var customGatewayUrl by remember(config.customGatewayUrl) { mutableStateOf(config.customGatewayUrl) }
  var customAuthHeader by remember(config.customAuthHeader) { mutableStateOf(config.customAuthHeader) }
  var showToken by rememberSaveable { mutableStateOf(false) }

  var testPhone by rememberSaveable { mutableStateOf("") }
  var testMessage by rememberSaveable { mutableStateOf("") }

  val draftConfig =
    WhatsAppBackgroundConfig(
      enabled = enabled,
      provider = provider,
      phoneNumberId = phoneNumberId,
      accessToken = accessToken,
      apiVersion = apiVersion,
      customGatewayUrl = customGatewayUrl,
      customAuthHeader = customAuthHeader,
    )

  val statusLabel =
    when {
      !enabled -> strings.waBgStatusOff
      draftConfig.isConfigured -> strings.waBgStatusReady
      else -> strings.waBgStatusNeedsSetup
    }
  val statusColor =
    when {
      !enabled -> MaterialTheme.colorScheme.onSurfaceVariant
      draftConfig.isConfigured -> StatusSuccess
      else -> StatusWarning
    }

  ElevatedCard(
    shape = MaterialTheme.shapes.large,
    elevation = CardDefaults.elevatedCardElevation(defaultElevation = 2.dp),
    modifier = modifier.fillMaxWidth().testTag("settings_whatsapp_bg_card"),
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
        Row(
          modifier = Modifier.weight(1f).padding(end = 8.dp),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
          Box(
            modifier =
              Modifier.size(40.dp)
                .clip(CircleShape)
                .background(
                  if (draftConfig.isActiveAndReady) StatusSuccess.copy(alpha = 0.16f)
                  else MaterialTheme.colorScheme.primaryContainer
                ),
            contentAlignment = Alignment.Center,
          ) {
            Icon(
              imageVector = AppIcons.Chat,
              contentDescription = null,
              tint =
                if (draftConfig.isActiveAndReady) StatusSuccess
                else MaterialTheme.colorScheme.primary,
              modifier = Modifier.size(22.dp),
            )
          }
          Column(modifier = Modifier.weight(1f)) {
            Text(
              text = strings.waBgCardTitle,
              style = MaterialTheme.typography.titleMedium,
              fontWeight = FontWeight.Bold,
            )
          }
        }

        Surface(
          shape = MaterialTheme.shapes.small,
          color = statusColor.copy(alpha = 0.16f),
          modifier = Modifier.testTag("wa_bg_status_badge"),
        ) {
          Text(
            text = statusLabel,
            style = MaterialTheme.typography.labelSmall,
            fontWeight = FontWeight.Bold,
            color = statusColor,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
          )
        }
      }

      Text(
        text = strings.waBgCardSubtitle,
        style = MaterialTheme.typography.bodySmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
      )

      Surface(
        shape = MaterialTheme.shapes.medium,
        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f),
      ) {
        Row(
          modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 10.dp),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically,
        ) {
          Column(modifier = Modifier.weight(1f).padding(end = 10.dp)) {
            Text(
              text = strings.waBgEnableSwitchTitle,
              style = MaterialTheme.typography.titleSmall,
              fontWeight = FontWeight.SemiBold,
            )
            Text(
              text = strings.waBgEnableSwitchDesc,
              style = MaterialTheme.typography.bodySmall,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
          }
          Switch(
            checked = enabled,
            onCheckedChange = { newVal ->
              enabled = newVal
              onSaveConfig(draftConfig.copy(enabled = newVal))
            },
            modifier = Modifier.testTag("wa_bg_enable_switch"),
          )
        }
      }

      Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Text(
          text = strings.waBgProviderLabel,
          style = MaterialTheme.typography.labelLarge,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
          SegmentedButton(
            selected = provider == WhatsAppBackgroundProvider.META_CLOUD_API,
            onClick = { provider = WhatsAppBackgroundProvider.META_CLOUD_API },
            shape = SegmentedButtonDefaults.itemShape(index = 0, count = 2),
            colors = AppSelectionStyles.segmentedButtonColors(),
            modifier = Modifier.testTag("wa_bg_provider_meta"),
          ) {
            Text(
              text = strings.waBgProviderMetaCloud,
              fontWeight =
                if (provider == WhatsAppBackgroundProvider.META_CLOUD_API) FontWeight.Bold
                else FontWeight.Medium,
              maxLines = 1,
              overflow = TextOverflow.Ellipsis,
            )
          }
          SegmentedButton(
            selected = provider == WhatsAppBackgroundProvider.CUSTOM_GATEWAY,
            onClick = { provider = WhatsAppBackgroundProvider.CUSTOM_GATEWAY },
            shape = SegmentedButtonDefaults.itemShape(index = 1, count = 2),
            colors = AppSelectionStyles.segmentedButtonColors(),
            modifier = Modifier.testTag("wa_bg_provider_custom"),
          ) {
            Text(
              text = strings.waBgProviderCustomGateway,
              fontWeight =
                if (provider == WhatsAppBackgroundProvider.CUSTOM_GATEWAY) FontWeight.Bold
                else FontWeight.Medium,
              maxLines = 1,
              overflow = TextOverflow.Ellipsis,
            )
          }
        }
      }

      if (provider == WhatsAppBackgroundProvider.META_CLOUD_API) {
        OutlinedTextField(
          value = phoneNumberId,
          onValueChange = { phoneNumberId = it },
          label = { Text(strings.waBgPhoneNumberIdLabel) },
          placeholder = { Text(strings.waBgPhoneNumberIdHint) },
          singleLine = true,
          keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
          modifier = Modifier.fillMaxWidth().testTag("wa_bg_phone_number_id_input"),
        )
        OutlinedTextField(
          value = apiVersion,
          onValueChange = { apiVersion = it },
          label = { Text(strings.waBgApiVersionLabel) },
          placeholder = { Text("v21.0") },
          singleLine = true,
          modifier = Modifier.fillMaxWidth().testTag("wa_bg_api_version_input"),
        )
      } else {
        OutlinedTextField(
          value = customGatewayUrl,
          onValueChange = { customGatewayUrl = it },
          label = { Text(strings.waBgGatewayUrlLabel) },
          placeholder = { Text(strings.waBgGatewayUrlHint) },
          leadingIcon = { Icon(AppIcons.Public, contentDescription = null) },
          singleLine = true,
          keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Uri),
          modifier = Modifier.fillMaxWidth().testTag("wa_bg_gateway_url_input"),
        )
        OutlinedTextField(
          value = customAuthHeader,
          onValueChange = { customAuthHeader = it },
          label = { Text(strings.waBgAuthHeaderLabel) },
          placeholder = { Text("Authorization") },
          singleLine = true,
          modifier = Modifier.fillMaxWidth().testTag("wa_bg_auth_header_input"),
        )
      }

      OutlinedTextField(
        value = accessToken,
        onValueChange = { accessToken = it },
        label = { Text(strings.waBgAccessTokenLabel) },
        placeholder = { Text(strings.waBgAccessTokenHint) },
        leadingIcon = { Icon(Icons.Rounded.Lock, contentDescription = null) },
        trailingIcon = {
          IconButton(
            onClick = { showToken = !showToken },
            modifier = Modifier.testTag("wa_bg_toggle_token_btn"),
          ) {
            Icon(
              imageVector = if (showToken) AppIcons.VisibilityOff else AppIcons.Visibility,
              contentDescription =
                if (showToken) strings.authHidePasswordDesc else strings.authShowPasswordDesc,
            )
          }
        },
        visualTransformation =
          if (showToken) VisualTransformation.None else PasswordVisualTransformation(),
        singleLine = true,
        modifier = Modifier.fillMaxWidth().testTag("wa_bg_access_token_input"),
      )

      Button(
        onClick = { onSaveConfig(draftConfig) },
        modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp).testTag("wa_bg_save_btn"),
      ) {
        Text(strings.waBgSaveConfigBtn)
      }

      HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))

      Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(
          text = strings.waBgTestSectionTitle,
          style = MaterialTheme.typography.titleSmall,
          fontWeight = FontWeight.Bold,
        )
        OutlinedTextField(
          value = testPhone,
          onValueChange = { testPhone = it },
          label = { Text(strings.waBgTestPhoneLabel) },
          placeholder = { Text(strings.phoneHint) },
          leadingIcon = { Icon(Icons.Rounded.Phone, contentDescription = null) },
          singleLine = true,
          keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
          modifier = Modifier.fillMaxWidth().testTag("wa_bg_test_phone_input"),
        )
        OutlinedTextField(
          value = testMessage,
          onValueChange = { testMessage = it },
          label = { Text(strings.waBgTestMessageLabel) },
          placeholder = { Text("Hello from SMS- Sender background WhatsApp!") },
          singleLine = true,
          modifier = Modifier.fillMaxWidth().testTag("wa_bg_test_message_input"),
        )
        FilledTonalButton(
          onClick = { onTestSend(draftConfig, testPhone, testMessage) },
          enabled = testState !is WhatsAppBgTestState.Sending,
          modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp).testTag("wa_bg_test_send_btn"),
        ) {
          if (testState is WhatsAppBgTestState.Sending) {
            CircularProgressIndicator(
              modifier = Modifier.size(18.dp),
              strokeWidth = 2.dp,
            )
            Spacer(modifier = Modifier.size(8.dp))
            Text(strings.waBgTestSending)
          } else {
            Icon(
              imageVector = Icons.Rounded.Send,
              contentDescription = null,
              modifier = Modifier.size(18.dp),
            )
            Spacer(modifier = Modifier.size(8.dp))
            Text(strings.waBgTestSendBtn)
          }
        }

        AnimatedVisibility(visible = testState is WhatsAppBgTestState.Result) {
          val result = testState as? WhatsAppBgTestState.Result
          if (result != null) {
            val resultColor = if (result.success) StatusSuccess else StatusError
            Surface(
              shape = MaterialTheme.shapes.medium,
              color = resultColor.copy(alpha = 0.14f),
              modifier = Modifier.fillMaxWidth().testTag("wa_bg_test_result_card"),
            ) {
              Row(
                modifier = Modifier.fillMaxWidth().padding(12.dp),
                verticalAlignment = Alignment.Top,
                horizontalArrangement = Arrangement.spacedBy(10.dp),
              ) {
                Icon(
                  imageVector =
                    if (result.success) Icons.Rounded.CheckCircle else Icons.Rounded.Warning,
                  contentDescription = null,
                  tint = resultColor,
                  modifier = Modifier.size(20.dp),
                )
                Column(
                  modifier = Modifier.weight(1f),
                  verticalArrangement = Arrangement.spacedBy(3.dp),
                ) {
                  Text(
                    text =
                      "${if (result.success) strings.waBgStatusAccepted else strings.waBgStatusFailed} • ${result.recipientPhone}",
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.Bold,
                    color = resultColor,
                  )
                  Text(
                    text = result.detail,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurface,
                  )
                  if (result.messageId.isNotBlank()) {
                    Text(
                      text = "Message ID: ${result.messageId}",
                      style = MaterialTheme.typography.labelSmall,
                      color = MaterialTheme.colorScheme.onSurfaceVariant,
                      maxLines = 1,
                      overflow = TextOverflow.Ellipsis,
                    )
                  }
                }
                IconButton(
                  onClick = onDismissTestState,
                  modifier = Modifier.testTag("wa_bg_dismiss_result_btn"),
                ) {
                  Icon(
                    imageVector = Icons.Rounded.Close,
                    contentDescription = strings.cancel,
                    modifier = Modifier.size(18.dp),
                  )
                }
              }
            }
          }
        }
      }

      Surface(
        shape = MaterialTheme.shapes.small,
        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.35f),
      ) {
        Text(
          text = strings.waBgSetupGuideNote,
          style = MaterialTheme.typography.bodySmall,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
          modifier = Modifier.padding(10.dp),
        )
      }
    }
  }
}
