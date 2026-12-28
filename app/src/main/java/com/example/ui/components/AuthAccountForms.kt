package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Email
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.MenuAnchorType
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
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.AccountAuthResult
import com.example.data.PasswordSecurity
import com.example.ui.strings.AppStrings
import com.example.ui.theme.AppIcons
import com.example.ui.theme.AppSelectionStyles
import com.example.ui.theme.StatusError
import com.example.ui.theme.StatusSuccess
import com.example.ui.theme.StatusWarning

enum class AuthMode {
  LOGIN,
  REGISTER,
  RECOVER,
}

fun formatAccountAuthError(result: AccountAuthResult, strings: AppStrings): String? =
  when (result) {
    is AccountAuthResult.Success,
    is AccountAuthResult.PasswordResetSuccess -> null
    AccountAuthResult.InvalidEmail -> strings.authErrInvalidEmail
    AccountAuthResult.EmptyName -> strings.authErrEmptyName
    AccountAuthResult.WeakPassword -> strings.authErrWeakPassword
    AccountAuthResult.PasswordMismatch -> strings.authErrPasswordMismatch
    AccountAuthResult.EmptyRecoveryAnswer -> strings.authErrEmptyRecoveryAnswer
    AccountAuthResult.AccountAlreadyExists -> strings.authErrAccountExists
    AccountAuthResult.AccountNotFound -> strings.authErrAccountNotFound
    is AccountAuthResult.WrongPassword ->
      String.format(strings.authErrWrongPasswordFormat, result.remainingAttempts)
    is AccountAuthResult.WrongRecoveryAnswer ->
      String.format(strings.authErrWrongRecoveryFormat, result.remainingAttempts)
    is AccountAuthResult.AccountLocked ->
      String.format(strings.authErrAccountLockedFormat, result.remainingSeconds)
  }

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AuthModeTabs(
  selectedMode: AuthMode,
  onSelectMode: (AuthMode) -> Unit,
  strings: AppStrings,
  modifier: Modifier = Modifier,
) {
  val items =
    listOf(
      Triple(AuthMode.LOGIN, strings.authTabLogin, "auth_mode_login"),
      Triple(AuthMode.REGISTER, strings.authTabRegister, "auth_mode_register"),
      Triple(AuthMode.RECOVER, strings.authTabRecover, "auth_mode_recover"),
    )
  SingleChoiceSegmentedButtonRow(modifier = modifier.fillMaxWidth()) {
    items.forEachIndexed { index, (mode, label, tag) ->
      SegmentedButton(
        selected = selectedMode == mode,
        onClick = { onSelectMode(mode) },
        shape = SegmentedButtonDefaults.itemShape(index = index, count = items.size),
        colors = AppSelectionStyles.segmentedButtonColors(),
        modifier = Modifier.heightIn(min = 48.dp).testTag(tag),
      ) {
        Text(
          text = label,
          style = MaterialTheme.typography.labelLarge,
          fontWeight = if (selectedMode == mode) FontWeight.Bold else FontWeight.Medium,
          maxLines = 1,
          overflow = TextOverflow.Ellipsis,
        )
      }
    }
  }
}

@Composable
fun EmailPasswordLoginForm(
  strings: AppStrings,
  email: String,
  onEmailChange: (String) -> Unit,
  password: String,
  onPasswordChange: (String) -> Unit,
  isBusy: Boolean,
  onSubmitLogin: () -> Unit,
  onOpenRecovery: () -> Unit,
  onSwitchToRegister: () -> Unit,
) {
  var passwordVisible by rememberSaveable { mutableStateOf(false) }

  Column(
    modifier = Modifier.fillMaxWidth(),
    verticalArrangement = Arrangement.spacedBy(12.dp),
  ) {
    OutlinedTextField(
      value = email,
      onValueChange = onEmailChange,
      label = { Text(strings.authEmailLabel) },
      placeholder = { Text(strings.authEmailHint) },
      singleLine = true,
      enabled = !isBusy,
      keyboardOptions =
        KeyboardOptions(
          keyboardType = KeyboardType.Email,
          imeAction = ImeAction.Next,
        ),
      leadingIcon = {
        Icon(
          imageVector = Icons.Rounded.Email,
          contentDescription = null,
          tint = MaterialTheme.colorScheme.primary,
        )
      },
      modifier = Modifier.fillMaxWidth().testTag("auth_login_email_input"),
    )

    OutlinedTextField(
      value = password,
      onValueChange = onPasswordChange,
      label = { Text(strings.authPasswordLabel) },
      placeholder = { Text(strings.authPasswordHint) },
      singleLine = true,
      enabled = !isBusy,
      visualTransformation =
        if (passwordVisible) VisualTransformation.None else PasswordVisualTransformation(),
      keyboardOptions =
        KeyboardOptions(
          keyboardType = KeyboardType.Password,
          imeAction = ImeAction.Done,
        ),
      leadingIcon = {
        Icon(
          imageVector = Icons.Rounded.Lock,
          contentDescription = null,
          tint = MaterialTheme.colorScheme.primary,
        )
      },
      trailingIcon = {
        IconButton(
          onClick = { passwordVisible = !passwordVisible },
          modifier = Modifier.testTag("auth_login_password_toggle"),
        ) {
          Icon(
            imageVector = if (passwordVisible) AppIcons.VisibilityOff else AppIcons.Visibility,
            contentDescription =
              if (passwordVisible) strings.authHidePasswordDesc else strings.authShowPasswordDesc,
          )
        }
      },
      modifier = Modifier.fillMaxWidth().testTag("auth_login_password_input"),
    )

    Row(
      modifier = Modifier.fillMaxWidth(),
      horizontalArrangement = Arrangement.End,
    ) {
      TextButton(
        onClick = onOpenRecovery,
        enabled = !isBusy,
        modifier = Modifier.heightIn(min = 48.dp).testTag("auth_forgot_password_btn"),
      ) {
        Text(
          text = strings.authForgotPasswordBtn,
          style = MaterialTheme.typography.labelLarge,
          fontWeight = FontWeight.SemiBold,
        )
      }
    }

    Button(
      onClick = onSubmitLogin,
      enabled = !isBusy,
      modifier = Modifier.fillMaxWidth().heightIn(min = 52.dp).testTag("auth_email_login_btn"),
    ) {
      if (isBusy) {
        CircularProgressIndicator(
          strokeWidth = 2.dp,
          color = MaterialTheme.colorScheme.onPrimary,
          modifier = Modifier.size(18.dp),
        )
        Spacer(modifier = Modifier.size(10.dp))
        Text(strings.authSigningInLabel, style = MaterialTheme.typography.labelLarge)
      } else {
        Icon(
          imageVector = Icons.Rounded.Lock,
          contentDescription = null,
          modifier = Modifier.size(18.dp),
        )
        Spacer(modifier = Modifier.size(8.dp))
        Text(
          text = strings.authLoginBtn,
          style = MaterialTheme.typography.labelLarge,
          fontWeight = FontWeight.Bold,
        )
      }
    }

    Row(
      modifier = Modifier.fillMaxWidth(),
      horizontalArrangement = Arrangement.Center,
      verticalAlignment = Alignment.CenterVertically,
    ) {
      Text(
        text = strings.authNoAccountPrompt,
        style = MaterialTheme.typography.bodyMedium,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
      )
      TextButton(
        onClick = onSwitchToRegister,
        enabled = !isBusy,
        modifier = Modifier.heightIn(min = 48.dp).testTag("auth_switch_to_register_btn"),
      ) {
        Text(
          text = strings.authRegisterNowBtn,
          style = MaterialTheme.typography.labelLarge,
          fontWeight = FontWeight.Bold,
        )
      }
    }
  }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EmailAccountRegisterForm(
  strings: AppStrings,
  fullName: String,
  onFullNameChange: (String) -> Unit,
  email: String,
  onEmailChange: (String) -> Unit,
  password: String,
  onPasswordChange: (String) -> Unit,
  confirmPassword: String,
  onConfirmPasswordChange: (String) -> Unit,
  selectedQuestionIndex: Int,
  onSelectQuestionIndex: (Int) -> Unit,
  recoveryAnswer: String,
  onRecoveryAnswerChange: (String) -> Unit,
  isBusy: Boolean,
  onSubmitRegister: () -> Unit,
  onSwitchToLogin: () -> Unit,
) {
  var passwordVisible by rememberSaveable { mutableStateOf(false) }
  var confirmVisible by rememberSaveable { mutableStateOf(false) }
  var questionMenuExpanded by remember { mutableStateOf(false) }

  Column(
    modifier = Modifier.fillMaxWidth(),
    verticalArrangement = Arrangement.spacedBy(12.dp),
  ) {
    OutlinedTextField(
      value = fullName,
      onValueChange = onFullNameChange,
      label = { Text(strings.authFullNameLabel) },
      placeholder = { Text(strings.authFullNameHint) },
      singleLine = true,
      enabled = !isBusy,
      keyboardOptions =
        KeyboardOptions(
          capitalization = KeyboardCapitalization.Words,
          imeAction = ImeAction.Next,
        ),
      leadingIcon = {
        Icon(
          imageVector = Icons.Rounded.Person,
          contentDescription = null,
          tint = MaterialTheme.colorScheme.primary,
        )
      },
      modifier = Modifier.fillMaxWidth().testTag("auth_register_name_input"),
    )

    OutlinedTextField(
      value = email,
      onValueChange = onEmailChange,
      label = { Text(strings.authEmailLabel) },
      placeholder = { Text(strings.authEmailHint) },
      singleLine = true,
      enabled = !isBusy,
      keyboardOptions =
        KeyboardOptions(
          keyboardType = KeyboardType.Email,
          imeAction = ImeAction.Next,
        ),
      leadingIcon = {
        Icon(
          imageVector = Icons.Rounded.Email,
          contentDescription = null,
          tint = MaterialTheme.colorScheme.primary,
        )
      },
      modifier = Modifier.fillMaxWidth().testTag("auth_register_email_input"),
    )

    OutlinedTextField(
      value = password,
      onValueChange = onPasswordChange,
      label = { Text(strings.authPasswordLabel) },
      placeholder = { Text(strings.authPasswordHint) },
      singleLine = true,
      enabled = !isBusy,
      visualTransformation =
        if (passwordVisible) VisualTransformation.None else PasswordVisualTransformation(),
      keyboardOptions =
        KeyboardOptions(
          keyboardType = KeyboardType.Password,
          imeAction = ImeAction.Next,
        ),
      leadingIcon = {
        Icon(
          imageVector = Icons.Rounded.Lock,
          contentDescription = null,
          tint = MaterialTheme.colorScheme.primary,
        )
      },
      trailingIcon = {
        IconButton(
          onClick = { passwordVisible = !passwordVisible },
          modifier = Modifier.testTag("auth_register_password_toggle"),
        ) {
          Icon(
            imageVector = if (passwordVisible) AppIcons.VisibilityOff else AppIcons.Visibility,
            contentDescription =
              if (passwordVisible) strings.authHidePasswordDesc else strings.authShowPasswordDesc,
          )
        }
      },
      modifier = Modifier.fillMaxWidth().testTag("auth_register_password_input"),
    )

    if (password.isNotEmpty()) {
      PasswordStrengthMeter(password = password, strings = strings)
    }

    OutlinedTextField(
      value = confirmPassword,
      onValueChange = onConfirmPasswordChange,
      label = { Text(strings.authConfirmPasswordLabel) },
      singleLine = true,
      enabled = !isBusy,
      visualTransformation =
        if (confirmVisible) VisualTransformation.None else PasswordVisualTransformation(),
      keyboardOptions =
        KeyboardOptions(
          keyboardType = KeyboardType.Password,
          imeAction = ImeAction.Next,
        ),
      leadingIcon = {
        Icon(
          imageVector = Icons.Rounded.Lock,
          contentDescription = null,
          tint = MaterialTheme.colorScheme.primary,
        )
      },
      trailingIcon = {
        IconButton(
          onClick = { confirmVisible = !confirmVisible },
          modifier = Modifier.testTag("auth_register_confirm_toggle"),
        ) {
          Icon(
            imageVector = if (confirmVisible) AppIcons.VisibilityOff else AppIcons.Visibility,
            contentDescription =
              if (confirmVisible) strings.authHidePasswordDesc else strings.authShowPasswordDesc,
          )
        }
      },
      modifier = Modifier.fillMaxWidth().testTag("auth_register_confirm_password_input"),
    )

    ExposedDropdownMenuBox(
      expanded = questionMenuExpanded,
      onExpandedChange = { if (!isBusy) questionMenuExpanded = !questionMenuExpanded },
      modifier = Modifier.fillMaxWidth(),
    ) {
      OutlinedTextField(
        value = strings.securityQuestionByIndex(selectedQuestionIndex),
        onValueChange = {},
        readOnly = true,
        enabled = !isBusy,
        label = { Text(strings.authSecurityQuestionLabel) },
        trailingIcon = {
          ExposedDropdownMenuDefaults.TrailingIcon(expanded = questionMenuExpanded)
        },
        modifier =
          Modifier.fillMaxWidth()
            .menuAnchor(MenuAnchorType.PrimaryNotEditable)
            .testTag("auth_register_question_dropdown"),
      )
      ExposedDropdownMenu(
        expanded = questionMenuExpanded,
        onDismissRequest = { questionMenuExpanded = false },
      ) {
        (0..3).forEach { index ->
          DropdownMenuItem(
            text = { Text(strings.securityQuestionByIndex(index)) },
            onClick = {
              onSelectQuestionIndex(index)
              questionMenuExpanded = false
            },
            modifier = Modifier.testTag("auth_register_question_opt_$index"),
          )
        }
      }
    }

    OutlinedTextField(
      value = recoveryAnswer,
      onValueChange = onRecoveryAnswerChange,
      label = { Text(strings.authRecoveryAnswerLabel) },
      placeholder = { Text(strings.authRecoveryAnswerHint) },
      singleLine = true,
      enabled = !isBusy,
      keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
      leadingIcon = {
        Icon(
          imageVector = AppIcons.Key,
          contentDescription = null,
          tint = MaterialTheme.colorScheme.primary,
        )
      },
      modifier = Modifier.fillMaxWidth().testTag("auth_register_recovery_answer_input"),
    )

    Button(
      onClick = onSubmitRegister,
      enabled = !isBusy,
      modifier = Modifier.fillMaxWidth().heightIn(min = 52.dp).testTag("auth_register_submit_btn"),
    ) {
      if (isBusy) {
        CircularProgressIndicator(
          strokeWidth = 2.dp,
          color = MaterialTheme.colorScheme.onPrimary,
          modifier = Modifier.size(18.dp),
        )
        Spacer(modifier = Modifier.size(10.dp))
        Text(strings.authSigningInLabel, style = MaterialTheme.typography.labelLarge)
      } else {
        Icon(
          imageVector = AppIcons.PersonAdd,
          contentDescription = null,
          modifier = Modifier.size(19.dp),
        )
        Spacer(modifier = Modifier.size(8.dp))
        Text(
          text = strings.authCreateAccountBtn,
          style = MaterialTheme.typography.labelLarge,
          fontWeight = FontWeight.Bold,
        )
      }
    }

    Row(
      modifier = Modifier.fillMaxWidth(),
      horizontalArrangement = Arrangement.Center,
      verticalAlignment = Alignment.CenterVertically,
    ) {
      Text(
        text = strings.authHaveAccountPrompt,
        style = MaterialTheme.typography.bodyMedium,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
      )
      TextButton(
        onClick = onSwitchToLogin,
        enabled = !isBusy,
        modifier = Modifier.heightIn(min = 48.dp).testTag("auth_switch_to_login_btn"),
      ) {
        Text(
          text = strings.authBackToLoginBtn,
          style = MaterialTheme.typography.labelLarge,
          fontWeight = FontWeight.Bold,
        )
      }
    }
  }
}

@Composable
fun PasswordRecoveryForm(
  strings: AppStrings,
  email: String,
  onEmailChange: (String) -> Unit,
  foundQuestionIndex: Int?,
  recoveryAnswer: String,
  onRecoveryAnswerChange: (String) -> Unit,
  newPassword: String,
  onNewPasswordChange: (String) -> Unit,
  confirmNewPassword: String,
  onConfirmNewPasswordChange: (String) -> Unit,
  isBusy: Boolean,
  onLookupAccount: () -> Unit,
  onChangeEmail: () -> Unit,
  onResetPassword: () -> Unit,
  onBackToLogin: () -> Unit,
) {
  var newPasswordVisible by rememberSaveable { mutableStateOf(false) }
  var confirmVisible by rememberSaveable { mutableStateOf(false) }

  Column(
    modifier = Modifier.fillMaxWidth(),
    verticalArrangement = Arrangement.spacedBy(12.dp),
  ) {
    Text(
      text = strings.authRecoveryHelperNote,
      style = MaterialTheme.typography.bodySmall,
      color = MaterialTheme.colorScheme.onSurfaceVariant,
    )

    if (foundQuestionIndex == null) {
      OutlinedTextField(
        value = email,
        onValueChange = onEmailChange,
        label = { Text(strings.authEmailLabel) },
        placeholder = { Text(strings.authEmailHint) },
        singleLine = true,
        enabled = !isBusy,
        keyboardOptions =
          KeyboardOptions(
            keyboardType = KeyboardType.Email,
            imeAction = ImeAction.Done,
          ),
        leadingIcon = {
          Icon(
            imageVector = Icons.Rounded.Email,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.primary,
          )
        },
        modifier = Modifier.fillMaxWidth().testTag("auth_recover_email_input"),
      )

      Button(
        onClick = onLookupAccount,
        enabled = !isBusy,
        modifier = Modifier.fillMaxWidth().heightIn(min = 52.dp).testTag("auth_recover_find_btn"),
      ) {
        if (isBusy) {
          CircularProgressIndicator(
            strokeWidth = 2.dp,
            color = MaterialTheme.colorScheme.onPrimary,
            modifier = Modifier.size(18.dp),
          )
        } else {
          Icon(
            imageVector = AppIcons.Key,
            contentDescription = null,
            modifier = Modifier.size(19.dp),
          )
          Spacer(modifier = Modifier.size(8.dp))
          Text(
            text = strings.authFindAccountBtn,
            style = MaterialTheme.typography.labelLarge,
            fontWeight = FontWeight.Bold,
          )
        }
      }
    } else {
      Surface(
        shape = MaterialTheme.shapes.small,
        color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.25f)),
        modifier = Modifier.fillMaxWidth(),
      ) {
        Column(
          modifier = Modifier.fillMaxWidth().padding(12.dp),
          verticalArrangement = Arrangement.spacedBy(6.dp),
        ) {
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
          ) {
            Text(
              text = PasswordSecurity.normalizeEmail(email),
              style = MaterialTheme.typography.labelLarge,
              fontWeight = FontWeight.Bold,
              color = MaterialTheme.colorScheme.primary,
              maxLines = 1,
              overflow = TextOverflow.Ellipsis,
              modifier = Modifier.weight(1f),
            )
            TextButton(
              onClick = onChangeEmail,
              enabled = !isBusy,
              modifier = Modifier.heightIn(min = 48.dp).testTag("auth_recover_change_email_btn"),
            ) {
              Text(strings.authChangeEmailBtn, style = MaterialTheme.typography.labelMedium)
            }
          }
          Text(
            text = strings.authSecurityQuestionLabel,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )
          Text(
            text = strings.securityQuestionByIndex(foundQuestionIndex),
            style = MaterialTheme.typography.bodyMedium,
            fontWeight = FontWeight.SemiBold,
            color = MaterialTheme.colorScheme.onSurface,
          )
        }
      }

      OutlinedTextField(
        value = recoveryAnswer,
        onValueChange = onRecoveryAnswerChange,
        label = { Text(strings.authRecoveryAnswerLabel) },
        placeholder = { Text(strings.authRecoveryAnswerHint) },
        singleLine = true,
        enabled = !isBusy,
        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Next),
        leadingIcon = {
          Icon(
            imageVector = AppIcons.Key,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.primary,
          )
        },
        modifier = Modifier.fillMaxWidth().testTag("auth_recover_answer_input"),
      )

      OutlinedTextField(
        value = newPassword,
        onValueChange = onNewPasswordChange,
        label = { Text(strings.authNewPasswordLabel) },
        placeholder = { Text(strings.authPasswordHint) },
        singleLine = true,
        enabled = !isBusy,
        visualTransformation =
          if (newPasswordVisible) VisualTransformation.None else PasswordVisualTransformation(),
        keyboardOptions =
          KeyboardOptions(
            keyboardType = KeyboardType.Password,
            imeAction = ImeAction.Next,
          ),
        leadingIcon = {
          Icon(
            imageVector = Icons.Rounded.Lock,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.primary,
          )
        },
        trailingIcon = {
          IconButton(
            onClick = { newPasswordVisible = !newPasswordVisible },
            modifier = Modifier.testTag("auth_recover_new_password_toggle"),
          ) {
            Icon(
              imageVector = if (newPasswordVisible) AppIcons.VisibilityOff else AppIcons.Visibility,
              contentDescription =
                if (newPasswordVisible) strings.authHidePasswordDesc
                else strings.authShowPasswordDesc,
            )
          }
        },
        modifier = Modifier.fillMaxWidth().testTag("auth_recover_new_password_input"),
      )

      if (newPassword.isNotEmpty()) {
        PasswordStrengthMeter(password = newPassword, strings = strings)
      }

      OutlinedTextField(
        value = confirmNewPassword,
        onValueChange = onConfirmNewPasswordChange,
        label = { Text(strings.authConfirmPasswordLabel) },
        singleLine = true,
        enabled = !isBusy,
        visualTransformation =
          if (confirmVisible) VisualTransformation.None else PasswordVisualTransformation(),
        keyboardOptions =
          KeyboardOptions(
            keyboardType = KeyboardType.Password,
            imeAction = ImeAction.Done,
          ),
        leadingIcon = {
          Icon(
            imageVector = Icons.Rounded.Lock,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.primary,
          )
        },
        trailingIcon = {
          IconButton(
            onClick = { confirmVisible = !confirmVisible },
            modifier = Modifier.testTag("auth_recover_confirm_toggle"),
          ) {
            Icon(
              imageVector = if (confirmVisible) AppIcons.VisibilityOff else AppIcons.Visibility,
              contentDescription =
                if (confirmVisible) strings.authHidePasswordDesc else strings.authShowPasswordDesc,
            )
          }
        },
        modifier = Modifier.fillMaxWidth().testTag("auth_recover_confirm_password_input"),
      )

      Button(
        onClick = onResetPassword,
        enabled = !isBusy,
        modifier = Modifier.fillMaxWidth().heightIn(min = 52.dp).testTag("auth_recover_reset_btn"),
      ) {
        if (isBusy) {
          CircularProgressIndicator(
            strokeWidth = 2.dp,
            color = MaterialTheme.colorScheme.onPrimary,
            modifier = Modifier.size(18.dp),
          )
        } else {
          Icon(
            imageVector = AppIcons.VerifiedUser,
            contentDescription = null,
            modifier = Modifier.size(19.dp),
          )
          Spacer(modifier = Modifier.size(8.dp))
          Text(
            text = strings.authResetPasswordBtn,
            style = MaterialTheme.typography.labelLarge,
            fontWeight = FontWeight.Bold,
          )
        }
      }
    }

    Row(
      modifier = Modifier.fillMaxWidth(),
      horizontalArrangement = Arrangement.Center,
    ) {
      TextButton(
        onClick = onBackToLogin,
        enabled = !isBusy,
        modifier = Modifier.heightIn(min = 48.dp).testTag("auth_recover_back_to_login_btn"),
      ) {
        Text(
          text = strings.authBackToLoginBtn,
          style = MaterialTheme.typography.labelLarge,
          fontWeight = FontWeight.Bold,
        )
      }
    }
  }
}

@Composable
fun PasswordStrengthMeter(
  password: String,
  strings: AppStrings,
  modifier: Modifier = Modifier,
) {
  val score = PasswordSecurity.passwordStrengthScore(password)
  val (label, activeColor) =
    when (score) {
      0 -> strings.authPasswordStrengthWeak to StatusError
      1 -> strings.authPasswordStrengthFair to StatusWarning
      2 -> strings.authPasswordStrengthGood to MaterialTheme.colorScheme.primary
      else -> strings.authPasswordStrengthStrong to StatusSuccess
    }
  Column(
    modifier = modifier.fillMaxWidth(),
    verticalArrangement = Arrangement.spacedBy(4.dp),
  ) {
    Row(
      modifier = Modifier.fillMaxWidth(),
      horizontalArrangement = Arrangement.spacedBy(6.dp),
    ) {
      repeat(3) { index ->
        val filled = score >= index + 1
        Box(
          modifier =
            Modifier.weight(1f)
              .height(5.dp)
              .clip(RoundedCornerShape(4.dp))
              .background(
                if (filled) activeColor else MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)
              )
        )
      }
    }
    Text(
      text = label,
      style = MaterialTheme.typography.labelSmall,
      fontWeight = FontWeight.SemiBold,
      color = activeColor,
    )
  }
}
