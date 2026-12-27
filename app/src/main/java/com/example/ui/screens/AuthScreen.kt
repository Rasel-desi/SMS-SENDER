package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Send
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Email
import androidx.compose.material.icons.rounded.Warning
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.ui.DEFAULT_DEMO_EMAIL
import com.example.ui.isValidDemoEmail
import com.example.data.AppLanguage
import com.example.data.AppThemeMode
import com.example.data.DeveloperInfo
import com.example.ui.components.DeveloperSignatureBar
import com.example.ui.strings.AppStrings
import com.example.ui.theme.AppIcons
import com.example.ui.theme.HeroGradientEndDark
import com.example.ui.theme.HeroGradientEndLight
import com.example.ui.theme.HeroGradientMidDark
import com.example.ui.theme.HeroGradientMidLight
import com.example.ui.theme.HeroGradientStartDark
import com.example.ui.theme.HeroGradientStartLight
import com.example.ui.theme.StatusError
import com.example.ui.theme.StatusSuccess

@Composable
fun AuthScreen(
  strings: AppStrings,
  language: AppLanguage,
  themeMode: AppThemeMode,
  developerInfo: DeveloperInfo,
  isLoading: Boolean,
  errorMessage: String?,
  onSelectLanguage: (AppLanguage) -> Unit,
  onToggleThemeMode: () -> Unit,
  onGoogleSignInClick: () -> Unit,
  onDemoEmailSignIn: (String) -> Unit,
  onDeveloperClick: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val isDark = themeMode == AppThemeMode.DARK
  var demoEmailInput by rememberSaveable { mutableStateOf(DEFAULT_DEMO_EMAIL) }
  var demoEmailError by rememberSaveable { mutableStateOf<String?>(null) }

  Scaffold(
    modifier = modifier.fillMaxSize(),
    contentWindowInsets = WindowInsets.safeDrawing,
    bottomBar = {
      DeveloperSignatureBar(
        strings = strings,
        developerInfo = developerInfo,
        onClick = onDeveloperClick,
      )
    },
  ) { innerPadding ->
    Box(
      modifier =
        Modifier.fillMaxSize()
          .padding(innerPadding)
          .padding(horizontal = 20.dp, vertical = 12.dp),
      contentAlignment = Alignment.TopCenter,
    ) {
      Column(
        modifier =
          Modifier.fillMaxSize()
            .widthIn(max = 520.dp)
            .verticalScroll(rememberScrollState()),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(18.dp),
      ) {
        // Top utility row: Theme toggle + Bengali/English pill
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically,
        ) {
          Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
          ) {
            Box(
              modifier =
                Modifier.size(34.dp)
                  .clip(RoundedCornerShape(10.dp))
                  .background(MaterialTheme.colorScheme.primaryContainer),
              contentAlignment = Alignment.Center,
            ) {
              Icon(
                imageVector = Icons.AutoMirrored.Rounded.Send,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(18.dp),
              )
            }
            Text(
              text = strings.appTitle,
              style = MaterialTheme.typography.titleMedium,
              fontWeight = FontWeight.Bold,
            )
          }

          Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp),
          ) {
            IconButton(
              onClick = onToggleThemeMode,
              modifier = Modifier.testTag("auth_theme_toggle"),
            ) {
              Surface(
                shape = CircleShape,
                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.8f),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                modifier = Modifier.size(36.dp),
              ) {
                Box(contentAlignment = Alignment.Center) {
                  Icon(
                    imageVector = if (isDark) AppIcons.LightMode else AppIcons.DarkMode,
                    contentDescription =
                      if (isDark) strings.themeSwitchToLightDesc
                      else strings.themeSwitchToDarkDesc,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(19.dp),
                  )
                }
              }
            }

            Surface(
              shape = CircleShape,
              color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.7f),
              border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
            ) {
              Row(
                modifier = Modifier.padding(3.dp),
                horizontalArrangement = Arrangement.spacedBy(2.dp),
              ) {
                AuthLangButton(
                  label = "বাংলা",
                  selected = language == AppLanguage.BENGALI,
                  onClick = { onSelectLanguage(AppLanguage.BENGALI) },
                  testTag = "auth_lang_bn",
                )
                AuthLangButton(
                  label = "EN",
                  selected = language == AppLanguage.ENGLISH,
                  onClick = { onSelectLanguage(AppLanguage.ENGLISH) },
                  testTag = "auth_lang_en",
                )
              }
            }
          }
        }

        Spacer(modifier = Modifier.height(6.dp))

        // Executive Hero Header
        Surface(
          shape = MaterialTheme.shapes.large,
          shadowElevation = 3.dp,
          modifier = Modifier.fillMaxWidth(),
        ) {
          Box(
            modifier =
              Modifier.fillMaxWidth()
                .background(
                  Brush.linearGradient(
                    colors =
                      if (isDark) {
                        listOf(HeroGradientStartDark, HeroGradientMidDark, HeroGradientEndDark)
                      } else {
                        listOf(HeroGradientStartLight, HeroGradientMidLight, HeroGradientEndLight)
                      }
                  )
                )
                .padding(horizontal = 22.dp, vertical = 26.dp),
          ) {
            Column(
              horizontalAlignment = Alignment.CenterHorizontally,
              verticalArrangement = Arrangement.spacedBy(10.dp),
              modifier = Modifier.fillMaxWidth(),
            ) {
              Box(
                modifier =
                  Modifier.size(60.dp)
                    .clip(CircleShape)
                    .background(Color.White.copy(alpha = 0.16f)),
                contentAlignment = Alignment.Center,
              ) {
                Icon(
                  imageVector = AppIcons.CloudDone,
                  contentDescription = null,
                  tint = Color.White,
                  modifier = Modifier.size(32.dp),
                )
              }
              Text(
                text = strings.authWelcomeTitle,
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                color = Color.White,
                textAlign = TextAlign.Center,
              )
              Text(
                text = strings.authWelcomeSubtitle,
                style = MaterialTheme.typography.bodyMedium,
                color = Color.White.copy(alpha = 0.88f),
                textAlign = TextAlign.Center,
              )
            }
          }
        }

        // Feature Highlights & Sign-In Action Card
        ElevatedCard(
          shape = MaterialTheme.shapes.large,
          modifier = Modifier.fillMaxWidth(),
        ) {
          Column(
            modifier = Modifier.fillMaxWidth().padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
          ) {
            AuthFeatureRow(text = strings.authFeatureRules)
            AuthFeatureRow(text = strings.authFeatureOtpProfiles)
            AuthFeatureRow(text = strings.authFeaturePrivate)

            if (!errorMessage.isNullOrBlank()) {
              Surface(
                shape = MaterialTheme.shapes.small,
                color = StatusError.copy(alpha = 0.12f),
                modifier = Modifier.fillMaxWidth().testTag("auth_error_banner"),
              ) {
                Row(
                  modifier = Modifier.padding(12.dp),
                  verticalAlignment = Alignment.CenterVertically,
                  horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                  Icon(
                    imageVector = Icons.Rounded.Warning,
                    contentDescription = null,
                    tint = StatusError,
                    modifier = Modifier.size(18.dp),
                  )
                  Text(
                    text = errorMessage,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurface,
                  )
                }
              }
            }

            Button(
              onClick = onGoogleSignInClick,
              enabled = !isLoading,
              modifier =
                Modifier.fillMaxWidth()
                  .heightIn(min = 52.dp)
                  .testTag("google_sign_in_button"),
            ) {
              if (isLoading) {
                CircularProgressIndicator(
                  strokeWidth = 2.dp,
                  color = MaterialTheme.colorScheme.onPrimary,
                  modifier = Modifier.size(18.dp),
                )
                Spacer(modifier = Modifier.size(10.dp))
                Text(
                  text = strings.authSigningInLabel,
                  style = MaterialTheme.typography.labelLarge,
                )
              } else {
                Icon(
                  imageVector = AppIcons.VerifiedUser,
                  contentDescription = null,
                  modifier = Modifier.size(20.dp),
                )
                Spacer(modifier = Modifier.size(10.dp))
                Text(
                  text = strings.authSignInGoogleBtn,
                  style = MaterialTheme.typography.labelLarge,
                  fontWeight = FontWeight.SemiBold,
                )
              }
            }

            // Divider + Demo Email Login Option
            Row(
              modifier = Modifier.fillMaxWidth().padding(vertical = 2.dp),
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
              HorizontalDivider(
                modifier = Modifier.weight(1f),
                color = MaterialTheme.colorScheme.outlineVariant,
              )
              Text(
                text = strings.authOrDemoDivider,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                fontWeight = FontWeight.Bold,
              )
              HorizontalDivider(
                modifier = Modifier.weight(1f),
                color = MaterialTheme.colorScheme.outlineVariant,
              )
            }

            OutlinedTextField(
              value = demoEmailInput,
              onValueChange = {
                demoEmailInput = it
                if (demoEmailError != null) demoEmailError = null
              },
              label = { Text(strings.authDemoEmailLabel) },
              placeholder = { Text(strings.authDemoEmailHint) },
              singleLine = true,
              isError = demoEmailError != null,
              supportingText =
                demoEmailError?.let { err ->
                  {
                    Text(
                      text = err,
                      color = StatusError,
                      style = MaterialTheme.typography.labelSmall,
                    )
                  }
                },
              keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
              leadingIcon = {
                Icon(
                  imageVector = Icons.Rounded.Email,
                  contentDescription = null,
                  tint = MaterialTheme.colorScheme.primary,
                )
              },
              modifier = Modifier.fillMaxWidth().testTag("auth_demo_email_input"),
            )

            if (demoEmailInput.trim().lowercase() != DEFAULT_DEMO_EMAIL) {
              Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.End,
              ) {
                TextButton(
                  onClick = {
                    demoEmailInput = DEFAULT_DEMO_EMAIL
                    demoEmailError = null
                  },
                  modifier = Modifier.testTag("auth_demo_quick_fill_btn"),
                ) {
                  Text(strings.authDemoQuickFillBtn, fontWeight = FontWeight.SemiBold)
                }
              }
            }

            FilledTonalButton(
              onClick = {
                val cleaned = demoEmailInput.trim()
                if (isValidDemoEmail(cleaned)) {
                  demoEmailError = null
                  onDemoEmailSignIn(cleaned)
                } else {
                  demoEmailError = strings.authDemoInvalidEmailError
                }
              },
              enabled = !isLoading,
              modifier =
                Modifier.fillMaxWidth()
                  .heightIn(min = 52.dp)
                  .testTag("auth_demo_login_button"),
            ) {
              Icon(
                imageVector = AppIcons.PlayCircle,
                contentDescription = null,
                modifier = Modifier.size(20.dp),
              )
              Spacer(modifier = Modifier.size(8.dp))
              Text(
                text = strings.authDemoSignInBtn,
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.Bold,
              )
            }

            Text(
              text = strings.authDemoHelperNote,
              style = MaterialTheme.typography.bodySmall,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
              textAlign = TextAlign.Center,
              modifier = Modifier.fillMaxWidth(),
            )
          }
        }
      }
    }
  }
}

@Composable
private fun AuthFeatureRow(text: String) {
  Row(
    verticalAlignment = Alignment.CenterVertically,
    horizontalArrangement = Arrangement.spacedBy(10.dp),
  ) {
    Icon(
      imageVector = Icons.Rounded.CheckCircle,
      contentDescription = null,
      tint = StatusSuccess,
      modifier = Modifier.size(20.dp),
    )
    Text(
      text = text,
      style = MaterialTheme.typography.bodyMedium,
      color = MaterialTheme.colorScheme.onSurface,
    )
  }
}

@Composable
private fun AuthLangButton(
  label: String,
  selected: Boolean,
  onClick: () -> Unit,
  testTag: String,
) {
  Surface(
    onClick = onClick,
    shape = CircleShape,
    color = if (selected) MaterialTheme.colorScheme.primary else Color.Transparent,
    modifier = Modifier.heightIn(min = 34.dp).testTag(testTag),
  ) {
    Box(
      contentAlignment = Alignment.Center,
      modifier = Modifier.padding(horizontal = 11.dp, vertical = 5.dp),
    ) {
      Text(
        text = label,
        style = MaterialTheme.typography.labelMedium,
        fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
        color =
          if (selected) MaterialTheme.colorScheme.onPrimary
          else MaterialTheme.colorScheme.onSurfaceVariant,
      )
    }
  }
}
