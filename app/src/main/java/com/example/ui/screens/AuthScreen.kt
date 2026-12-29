package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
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
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Send
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Email
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material.icons.rounded.KeyboardArrowUp
import androidx.compose.material.icons.rounded.Warning
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.rememberCoroutineScope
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
import com.example.data.AccountAuthResult
import com.example.data.AppLanguage
import com.example.data.AppThemeMode
import com.example.data.DeveloperInfo
import com.example.data.PasswordSecurity
import com.example.ui.DEFAULT_DEMO_EMAIL
import com.example.ui.components.AuthMode
import com.example.ui.components.AuthModeTabs
import com.example.ui.components.DeveloperSignatureBar
import com.example.ui.components.EmailAccountRegisterForm
import com.example.ui.components.EmailPasswordLoginForm
import com.example.ui.components.PasswordRecoveryForm
import com.example.ui.components.formatAccountAuthError
import com.example.ui.isValidDemoEmail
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
import kotlinx.coroutines.launch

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
  onEmailPasswordLogin: suspend (email: String, password: String) -> AccountAuthResult,
  onRegisterEmailAccount:
    suspend (
      displayName: String,
      email: String,
      password: String,
      confirmPassword: String,
      recoveryQuestionIndex: Int,
      recoveryAnswer: String,
    ) -> AccountAuthResult,
  onLookupRecoveryQuestion: suspend (email: String) -> Int?,
  onResetEmailPassword:
    suspend (
      email: String,
      recoveryAnswer: String,
      newPassword: String,
      confirmNewPassword: String,
    ) -> AccountAuthResult,
  onGoogleSignInClick: () -> Unit,
  onDemoEmailSignIn: (String) -> Unit,
  onDeveloperClick: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val isDark = themeMode == AppThemeMode.DARK
  val coroutineScope = rememberCoroutineScope()

  var authMode by rememberSaveable { mutableStateOf(AuthMode.LOGIN) }
  var isAccountActionBusy by rememberSaveable { mutableStateOf(false) }
  var localFormError by rememberSaveable { mutableStateOf<String?>(null) }
  var localFormSuccess by rememberSaveable { mutableStateOf<String?>(null) }

  // Shared email + login fields
  var emailInput by rememberSaveable { mutableStateOf("") }
  var loginPassword by rememberSaveable { mutableStateOf("") }

  // Registration fields
  var registerName by rememberSaveable { mutableStateOf("") }
  var registerPassword by rememberSaveable { mutableStateOf("") }
  var registerConfirmPassword by rememberSaveable { mutableStateOf("") }
  var registerQuestionIndex by rememberSaveable { mutableIntStateOf(0) }
  var registerRecoveryAnswer by rememberSaveable { mutableStateOf("") }

  // Recovery fields
  var recoverFoundQuestionIndex by rememberSaveable { mutableStateOf<Int?>(null) }
  var recoverAnswer by rememberSaveable { mutableStateOf("") }
  var recoverNewPassword by rememberSaveable { mutableStateOf("") }
  var recoverConfirmPassword by rememberSaveable { mutableStateOf("") }

  // Collapsible Quick Demo Email Login
  var showDemoSection by rememberSaveable { mutableStateOf(false) }
  var demoEmailInput by rememberSaveable { mutableStateOf(DEFAULT_DEMO_EMAIL) }
  var demoEmailError by rememberSaveable { mutableStateOf<String?>(null) }

  val combinedError = localFormError ?: errorMessage
  val anyBusy = isLoading || isAccountActionBusy

  fun switchMode(target: AuthMode) {
    authMode = target
    localFormError = null
    if (target != AuthMode.LOGIN) {
      localFormSuccess = null
    }
    if (target == AuthMode.RECOVER) {
      recoverFoundQuestionIndex = null
      recoverAnswer = ""
      recoverNewPassword = ""
      recoverConfirmPassword = ""
    }
  }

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
          .padding(horizontal = 18.dp, vertical = 10.dp),
      contentAlignment = Alignment.TopCenter,
    ) {
      Column(
        modifier =
          Modifier.fillMaxSize()
            .widthIn(max = 520.dp)
            .verticalScroll(rememberScrollState()),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(14.dp),
      ) {
        // Top utility row: Brand + Theme toggle + Bengali/English pill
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

        // Compact Branded Hero Header
        Surface(
          shape = MaterialTheme.shapes.large,
          shadowElevation = 2.dp,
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
                .padding(horizontal = 20.dp, vertical = 18.dp),
          ) {
            Row(
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(14.dp),
              modifier = Modifier.fillMaxWidth(),
            ) {
              Box(
                modifier =
                  Modifier.size(48.dp)
                    .clip(CircleShape)
                    .background(Color.White.copy(alpha = 0.18f)),
                contentAlignment = Alignment.Center,
              ) {
                Icon(
                  imageVector = AppIcons.VerifiedUser,
                  contentDescription = null,
                  tint = Color.White,
                  modifier = Modifier.size(26.dp),
                )
              }
              Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(3.dp),
              ) {
                Text(
                  text = strings.authWelcomeTitle,
                  style = MaterialTheme.typography.titleMedium,
                  fontWeight = FontWeight.Bold,
                  color = Color.White,
                )
                Text(
                  text = strings.authWelcomeSubtitle,
                  style = MaterialTheme.typography.bodySmall,
                  color = Color.White.copy(alpha = 0.90f),
                )
              }
            }
          }
        }

        // Primary Authentication Card (Login / Registration / Password Recovery + Google + Demo)
        ElevatedCard(
          shape = MaterialTheme.shapes.large,
          modifier = Modifier.fillMaxWidth(),
        ) {
          Column(
            modifier = Modifier.fillMaxWidth().padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
          ) {
            AuthModeTabs(
              selectedMode = authMode,
              onSelectMode = ::switchMode,
              strings = strings,
            )

            if (!localFormSuccess.isNullOrBlank()) {
              Surface(
                shape = MaterialTheme.shapes.small,
                color = StatusSuccess.copy(alpha = 0.14f),
                modifier = Modifier.fillMaxWidth().testTag("auth_success_banner"),
              ) {
                Row(
                  modifier = Modifier.padding(12.dp),
                  verticalAlignment = Alignment.CenterVertically,
                  horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                  Icon(
                    imageVector = Icons.Rounded.CheckCircle,
                    contentDescription = null,
                    tint = StatusSuccess,
                    modifier = Modifier.size(18.dp),
                  )
                  Text(
                    text = localFormSuccess.orEmpty(),
                    style = MaterialTheme.typography.bodySmall,
                    fontWeight = FontWeight.Medium,
                    color = MaterialTheme.colorScheme.onSurface,
                  )
                }
              }
            }

            if (!combinedError.isNullOrBlank()) {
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
                    text = combinedError,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurface,
                  )
                }
              }
            }

            when (authMode) {
              AuthMode.LOGIN -> {
                EmailPasswordLoginForm(
                  strings = strings,
                  email = emailInput,
                  onEmailChange = {
                    emailInput = it
                    localFormError = null
                  },
                  password = loginPassword,
                  onPasswordChange = {
                    loginPassword = it
                    localFormError = null
                  },
                  isBusy = anyBusy,
                  onSubmitLogin = {
                    coroutineScope.launch {
                      isAccountActionBusy = true
                      localFormError = null
                      localFormSuccess = null
                      val result = onEmailPasswordLogin(emailInput, loginPassword)
                      if (result is AccountAuthResult.Success) {
                        loginPassword = ""
                      } else {
                        localFormError = formatAccountAuthError(result, strings)
                      }
                      isAccountActionBusy = false
                    }
                  },
                  onOpenRecovery = { switchMode(AuthMode.RECOVER) },
                  onSwitchToRegister = { switchMode(AuthMode.REGISTER) },
                )
              }

              AuthMode.REGISTER -> {
                EmailAccountRegisterForm(
                  strings = strings,
                  fullName = registerName,
                  onFullNameChange = {
                    registerName = it
                    localFormError = null
                  },
                  email = emailInput,
                  onEmailChange = {
                    emailInput = it
                    localFormError = null
                  },
                  password = registerPassword,
                  onPasswordChange = {
                    registerPassword = it
                    localFormError = null
                  },
                  confirmPassword = registerConfirmPassword,
                  onConfirmPasswordChange = {
                    registerConfirmPassword = it
                    localFormError = null
                  },
                  selectedQuestionIndex = registerQuestionIndex,
                  onSelectQuestionIndex = { registerQuestionIndex = it },
                  recoveryAnswer = registerRecoveryAnswer,
                  onRecoveryAnswerChange = {
                    registerRecoveryAnswer = it
                    localFormError = null
                  },
                  isBusy = anyBusy,
                  onSubmitRegister = {
                    coroutineScope.launch {
                      isAccountActionBusy = true
                      localFormError = null
                      localFormSuccess = null
                      val result =
                        onRegisterEmailAccount(
                          registerName,
                          emailInput,
                          registerPassword,
                          registerConfirmPassword,
                          registerQuestionIndex,
                          registerRecoveryAnswer,
                        )
                      if (result is AccountAuthResult.Success) {
                        registerPassword = ""
                        registerConfirmPassword = ""
                        registerRecoveryAnswer = ""
                      } else {
                        localFormError = formatAccountAuthError(result, strings)
                      }
                      isAccountActionBusy = false
                    }
                  },
                  onSwitchToLogin = { switchMode(AuthMode.LOGIN) },
                )
              }

              AuthMode.RECOVER -> {
                PasswordRecoveryForm(
                  strings = strings,
                  email = emailInput,
                  onEmailChange = {
                    emailInput = it
                    localFormError = null
                  },
                  foundQuestionIndex = recoverFoundQuestionIndex,
                  recoveryAnswer = recoverAnswer,
                  onRecoveryAnswerChange = {
                    recoverAnswer = it
                    localFormError = null
                  },
                  newPassword = recoverNewPassword,
                  onNewPasswordChange = {
                    recoverNewPassword = it
                    localFormError = null
                  },
                  confirmNewPassword = recoverConfirmPassword,
                  onConfirmNewPasswordChange = {
                    recoverConfirmPassword = it
                    localFormError = null
                  },
                  isBusy = anyBusy,
                  onLookupAccount = {
                    val normalized = PasswordSecurity.normalizeEmail(emailInput)
                    if (!PasswordSecurity.isValidEmail(normalized)) {
                      localFormError = strings.authErrInvalidEmail
                      return@PasswordRecoveryForm
                    }
                    coroutineScope.launch {
                      isAccountActionBusy = true
                      localFormError = null
                      val qIdx = onLookupRecoveryQuestion(normalized)
                      if (qIdx == null) {
                        localFormError = strings.authErrAccountNotFound
                      } else {
                        recoverFoundQuestionIndex = qIdx
                      }
                      isAccountActionBusy = false
                    }
                  },
                  onChangeEmail = {
                    recoverFoundQuestionIndex = null
                    recoverAnswer = ""
                    recoverNewPassword = ""
                    recoverConfirmPassword = ""
                    localFormError = null
                  },
                  onResetPassword = {
                    coroutineScope.launch {
                      isAccountActionBusy = true
                      localFormError = null
                      val result =
                        onResetEmailPassword(
                          emailInput,
                          recoverAnswer,
                          recoverNewPassword,
                          recoverConfirmPassword,
                        )
                      if (result is AccountAuthResult.PasswordResetSuccess) {
                        recoverFoundQuestionIndex = null
                        recoverAnswer = ""
                        recoverNewPassword = ""
                        recoverConfirmPassword = ""
                        loginPassword = ""
                        localFormSuccess = strings.authPasswordResetSuccessMsg
                        authMode = AuthMode.LOGIN
                      } else {
                        localFormError = formatAccountAuthError(result, strings)
                      }
                      isAccountActionBusy = false
                    }
                  },
                  onBackToLogin = { switchMode(AuthMode.LOGIN) },
                )
              }
            }

            // Divider + Google Sign-In & Collapsible Demo Email Login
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
                text = strings.authOrOtherOptionsDivider,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                fontWeight = FontWeight.Bold,
              )
              HorizontalDivider(
                modifier = Modifier.weight(1f),
                color = MaterialTheme.colorScheme.outlineVariant,
              )
            }

            OutlinedButton(
              onClick = {
                localFormError = null
                localFormSuccess = null
                onGoogleSignInClick()
              },
              enabled = !anyBusy,
              modifier =
                Modifier.fillMaxWidth()
                  .heightIn(min = 52.dp)
                  .testTag("google_sign_in_button"),
            ) {
              if (isLoading) {
                CircularProgressIndicator(
                  strokeWidth = 2.dp,
                  modifier = Modifier.size(18.dp),
                )
                Spacer(modifier = Modifier.size(10.dp))
                Text(
                  text = strings.authSigningInLabel,
                  style = MaterialTheme.typography.labelLarge,
                )
              } else {
                Icon(
                  imageVector = AppIcons.CloudDone,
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

            Text(
              text = strings.authCloudAutoSyncNote,
              style = MaterialTheme.typography.bodySmall,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
              modifier = Modifier.fillMaxWidth().padding(horizontal = 4.dp),
            )

            // Expandable Quick Demo Email Section (preserves Demo Email Login cleanly)
            Surface(
              onClick = { showDemoSection = !showDemoSection },
              shape = MaterialTheme.shapes.small,
              color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f),
              modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp).testTag("auth_demo_toggle_btn"),
            ) {
              Row(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
              ) {
                Row(
                  verticalAlignment = Alignment.CenterVertically,
                  horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                  Icon(
                    imageVector = AppIcons.PlayCircle,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(19.dp),
                  )
                  Text(
                    text = strings.authDemoSectionToggle,
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onSurface,
                  )
                }
                Icon(
                  imageVector =
                    if (showDemoSection) Icons.Rounded.KeyboardArrowUp
                    else Icons.Rounded.KeyboardArrowDown,
                  contentDescription = null,
                  tint = MaterialTheme.colorScheme.onSurfaceVariant,
                )
              }
            }

            AnimatedVisibility(visible = showDemoSection) {
              Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(10.dp),
              ) {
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
                      modifier = Modifier.heightIn(min = 48.dp).testTag("auth_demo_quick_fill_btn"),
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
                  enabled = !anyBusy,
                  modifier =
                    Modifier.fillMaxWidth()
                      .heightIn(min = 50.dp)
                      .testTag("auth_demo_login_button"),
                ) {
                  Icon(
                    imageVector = AppIcons.PlayCircle,
                    contentDescription = null,
                    modifier = Modifier.size(19.dp),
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
    modifier = Modifier.minimumInteractiveComponentSize().heightIn(min = 36.dp).testTag(testTag),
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
