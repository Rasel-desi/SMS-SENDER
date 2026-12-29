package com.example

import android.Manifest
import android.app.Activity
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import android.widget.Toast
import androidx.core.content.ContextCompat
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.Send
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Menu
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.DrawerValue
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalNavigationDrawer
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.material3.rememberDrawerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.material3.HorizontalDivider
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.core.app.ActivityCompat
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.automation.InAppUpdateController
import com.example.automation.MessageAlarmScheduler
import com.example.automation.NotificationHelper
import com.example.automation.WhatsAppLauncher
import com.example.data.AppLanguage
import com.example.data.AppThemeMode
import com.example.data.ContactGroupEntity
import com.example.data.ExtensionProfileEntity
import com.example.data.ForwardChannel
import com.example.data.LocalAccountSession
import com.example.data.RecipientEntity
import com.example.data.ScheduledMessageEntity
import com.example.data.SimSlotFilter
import com.example.data.SmsForwardRuleEntity
import com.example.data.WebhookEndpointEntity
import com.example.data.WhatsAppType
import com.example.firebase.CloudSyncViewModel
import com.example.firebase.FirestoreCloudRepository
import com.example.firebase.GoogleAuthHelper
import com.example.firebase.GoogleSignInResult
import com.example.firebase.authStateFlow
import com.example.firebase.configureAppCheck
import com.example.ui.MainUiState
import com.example.ui.MainViewModel
import com.example.ui.components.AccessibilityDisclosureDialog
import com.example.ui.components.AppNavigationDrawerContent
import com.example.ui.components.AutomationDemoTestSheet
import com.example.ui.components.ContactGroupEditorSheet
import com.example.ui.components.DeveloperQuickInfoDialog
import com.example.ui.components.DeveloperSignatureBar
import com.example.ui.components.ExtensionProfileSheet
import com.example.ui.components.GroupSendSheet
import com.example.ui.components.InAppUpdateCenterSheet
import com.example.ui.components.QuickTestSendSheet
import com.example.ui.components.RecipientEditorSheet
import com.example.ui.components.ScheduleEditorSheet
import com.example.ui.components.SmsForwardRuleSheet
import com.example.ui.components.WebhookEndpointEditorSheet
import com.example.ui.screens.AccountsScreen
import com.example.ui.screens.AuthScreen
import com.example.ui.screens.AutomationHubScreen
import com.example.ui.screens.DashboardScreen
import com.example.ui.screens.LogsScreen
import com.example.ui.screens.SettingsScreen
import com.example.ui.screens.WebhookSettingsScreen
import com.example.ui.theme.AppIcons
import com.example.ui.theme.AppSelectionStyles
import com.example.ui.theme.BartaAutoTheme
import com.example.ui.theme.TopBarDarkSurface
import com.example.ui.theme.TopBarLightBorder
import com.example.ui.theme.TopBarLightEnd
import com.example.ui.theme.TopBarLightInk
import com.example.ui.theme.TopBarLightMid
import com.example.ui.theme.TopBarLightStart
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.auth.auth
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.launch

const val ROUTE_HOME = "home"
const val ROUTE_AUTOMATE = "automate"
const val ROUTE_LOGS = "logs"
const val ROUTE_CONTACTS = "contacts"
const val ROUTE_SETTINGS = "settings"
const val ROUTE_WEBHOOK_SETTINGS = "webhook_settings"

class MainActivity : ComponentActivity() {
  override fun onCreate(savedInstanceState: Bundle?) {
    super.onCreate(savedInstanceState)
    configureAppCheck(this, intent)
    enableEdgeToEdge()
    NotificationHelper.ensureChannel(this)
    setContent {
      BartaAutoApp()
    }
  }
}

@Composable
fun BartaAutoApp(viewModel: MainViewModel = viewModel()) {
  val context = LocalContext.current
  val uiState by viewModel.uiState.collectAsStateWithLifecycle()
  val auth = remember { runCatching { Firebase.auth }.getOrNull() }
  val currentUser by
    remember(auth) { auth?.authStateFlow() ?: kotlinx.coroutines.flow.flowOf(null) }
      .collectAsStateWithLifecycle(initialValue = auth?.currentUser)
  val coroutineScope = rememberCoroutineScope()

  var isAuthLoading by remember { mutableStateOf(false) }
  var authErrorMessage by remember { mutableStateOf<String?>(null) }
  var showAuthDeveloperDialog by remember { mutableStateOf(false) }

  fun launchGoogleSignIn() {
    if (!isAuthLoading) {
      coroutineScope.launch {
        isAuthLoading = true
        authErrorMessage = null
        when (val result = GoogleAuthHelper.signInWithGoogleInteractive(context)) {
          is GoogleSignInResult.Success -> {
            authErrorMessage = null
            viewModel.signOutLocalAndDemoSessions()
          }
          is GoogleSignInResult.Cancelled -> {
            authErrorMessage = uiState.strings.authCancelledMsg
          }
          is GoogleSignInResult.Error -> {
            authErrorMessage = result.message
            Toast.makeText(context, result.message, Toast.LENGTH_LONG).show()
          }
        }
        isAuthLoading = false
      }
    }
  }

  LaunchedEffect(Unit) {
    if (auth != null && auth.currentUser == null) {
      isAuthLoading = true
      GoogleAuthHelper.attemptAutoSignIn(context)
      isAuthLoading = false
    }
  }

  LaunchedEffect(currentUser?.uid) {
    if (
      currentUser != null &&
        (uiState.demoSessionEmail.isNotBlank() || uiState.localAccountSession.isSignedIn)
    ) {
      viewModel.signOutLocalAndDemoSessions()
    }
  }

  BartaAutoTheme(darkTheme = uiState.themeMode == AppThemeMode.DARK) {
    val signedInUser = currentUser
    val activeLocalSession = uiState.localAccountSession
    val activeDemoEmail = uiState.demoSessionEmail
    if (signedInUser == null && !activeLocalSession.isSignedIn && activeDemoEmail.isBlank()) {
      AuthScreen(
        strings = uiState.strings,
        language = uiState.language,
        themeMode = uiState.themeMode,
        developerInfo = uiState.developerInfo,
        isLoading = isAuthLoading,
        errorMessage = authErrorMessage,
        onSelectLanguage = viewModel::setLanguage,
        onToggleThemeMode = viewModel::toggleThemeMode,
        onEmailPasswordLogin = { email, password ->
          authErrorMessage = null
          viewModel.loginWithEmailAccount(email, password)
        },
        onRegisterEmailAccount = { name, email, pass, confirmPass, qIdx, answer ->
          authErrorMessage = null
          val res =
            viewModel.registerEmailAccount(
              displayName = name,
              email = email,
              password = pass,
              confirmPassword = confirmPass,
              recoveryQuestionIndex = qIdx,
              recoveryAnswer = answer,
            )
          if (res is com.example.data.AccountAuthResult.Success) {
            Toast.makeText(context, uiState.strings.authRegisterSuccessMsg, Toast.LENGTH_SHORT).show()
          }
          res
        },
        onLookupRecoveryQuestion = viewModel::lookupRecoveryQuestion,
        onResetEmailPassword = { email, answer, newPass, confirmNewPass ->
          authErrorMessage = null
          viewModel.resetEmailAccountPassword(
            email = email,
            recoveryAnswer = answer,
            newPassword = newPass,
            confirmNewPassword = confirmNewPass,
          )
        },
        onGoogleSignInClick = ::launchGoogleSignIn,
        onDemoEmailSignIn = { demoEmail ->
          authErrorMessage = null
          viewModel.loginWithDemoEmail(demoEmail)
        },
        onDeveloperClick = { showAuthDeveloperDialog = true },
      )
      if (showAuthDeveloperDialog) {
        DeveloperQuickInfoDialog(
          strings = uiState.strings,
          developerInfo = uiState.developerInfo,
          onSaveDeveloperInfo = viewModel::saveDeveloperInfo,
          onDismiss = { showAuthDeveloperDialog = false },
        )
      }
    } else {
      val sessionKey =
        signedInUser?.uid
          ?: if (activeLocalSession.isSignedIn) "email_${activeLocalSession.email}"
          else "demo_$activeDemoEmail"
      key(sessionKey) {
        AuthenticatedBartaAutoApp(
          currentUser = signedInUser,
          localAccountSession = if (signedInUser == null) activeLocalSession else LocalAccountSession(),
          demoSessionEmail =
            if (signedInUser == null && !activeLocalSession.isSignedIn) activeDemoEmail else "",
          viewModel = viewModel,
          uiState = uiState,
          onConnectGoogleAccount = ::launchGoogleSignIn,
          onSignOut = {
            coroutineScope.launch {
              if (signedInUser != null) {
                GoogleAuthHelper.signOutSafely(context)
              }
              viewModel.signOutLocalAndDemoSessions()
            }
          },
        )
      }
    }
  }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun AuthenticatedBartaAutoApp(
  currentUser: FirebaseUser?,
  localAccountSession: LocalAccountSession,
  demoSessionEmail: String,
  viewModel: MainViewModel,
  uiState: MainUiState,
  onConnectGoogleAccount: () -> Unit,
  onSignOut: () -> Unit,
) {
  val context = LocalContext.current
  val lifecycleOwner = LocalLifecycleOwner.current
  val strings = uiState.strings
  val cloudSyncViewModel: CloudSyncViewModel? =
    if (currentUser != null) {
      viewModel(
        key = currentUser.uid,
        factory =
          viewModelFactory {
            initializer {
              val app = checkNotNull(this[APPLICATION_KEY]) {
                "APPLICATION_KEY missing from CreationExtras"
              }
              val databaseId = app.getString(R.string.firestore_database_id)
              val db = FirebaseFirestore.getInstance(databaseId)
              CloudSyncViewModel(
                cloudRepository = FirestoreCloudRepository(db),
                localRepository = BartaAutoApplication.repositoryFor(app),
                currentUserId = currentUser.uid,
                userDisplayName = currentUser.displayName.orEmpty(),
                userEmail = currentUser.email.orEmpty(),
              )
            }
          },
      )
    } else {
      null
    }
  val cloudSyncState =
    cloudSyncViewModel?.uiState?.collectAsStateWithLifecycle()?.value
  val navController = rememberNavController()
  val backStackEntry by navController.currentBackStackEntryAsState()
  val currentRoute = backStackEntry?.destination?.route ?: ROUTE_HOME

  var automationMode by rememberSaveable { mutableIntStateOf(0) }
  var smsSubTab by rememberSaveable { mutableIntStateOf(0) }
  var contactsSubTab by rememberSaveable { mutableIntStateOf(0) }

  var showScheduleSheet by remember { mutableStateOf(false) }
  var editingSchedule by remember { mutableStateOf<ScheduledMessageEntity?>(null) }
  var preselectedRecipient by remember { mutableStateOf<RecipientEntity?>(null) }

  var showSmsRuleSheet by remember { mutableStateOf(false) }
  var editingSmsRule by remember { mutableStateOf<SmsForwardRuleEntity?>(null) }

  var showRecipientSheet by remember { mutableStateOf(false) }
  var editingRecipient by remember { mutableStateOf<RecipientEntity?>(null) }

  var showGroupEditorSheet by remember { mutableStateOf(false) }
  var editingGroup by remember { mutableStateOf<ContactGroupEntity?>(null) }
  var sendingToGroup by remember { mutableStateOf<ContactGroupEntity?>(null) }

  var showAccessibilityDisclosure by remember { mutableStateOf(false) }
  var showRestrictedPermissionDialog by remember { mutableStateOf(false) }
  var showQuickTestSendSheet by remember { mutableStateOf(false) }
  var showWebhookEndpointSheet by remember { mutableStateOf(false) }
  var editingWebhookEndpoint by remember { mutableStateOf<WebhookEndpointEntity?>(null) }
  var showExtensionProfileSheet by remember { mutableStateOf(false) }
  var editingExtensionProfile by remember { mutableStateOf<ExtensionProfileEntity?>(null) }
  var showDemoTestSheet by remember { mutableStateOf(false) }
  var showInAppUpdateSheet by remember { mutableStateOf(false) }
  var showDeveloperQuickDialog by remember { mutableStateOf(false) }

  val drawerState = rememberDrawerState(initialValue = DrawerValue.Closed)
  val drawerScope = rememberCoroutineScope()
  val inAppUpdateController = remember(context) { InAppUpdateController(context) }
  val playUpdateState by inAppUpdateController.state.collectAsStateWithLifecycle()
  val activity = context as? ComponentActivity

  val playUpdateLauncher =
    rememberLauncherForActivityResult(ActivityResultContracts.StartIntentSenderForResult()) { result ->
      if (result.resultCode != Activity.RESULT_OK) {
        Toast.makeText(context, strings.inAppUpdateCancelledToast, Toast.LENGTH_SHORT).show()
      }
    }

  BackHandler(enabled = drawerState.isOpen) {
    drawerScope.launch { drawerState.close() }
  }

  val notificationLauncher =
    rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) {
      viewModel.refreshSystemReadiness()
    }

  val smsPermissionLauncher =
    rememberLauncherForActivityResult(ActivityResultContracts.RequestMultiplePermissions()) { results ->
      viewModel.refreshSystemReadiness()
      val readGranted = results[Manifest.permission.READ_SMS] == true
      val receiveGranted = results[Manifest.permission.RECEIVE_SMS] == true
      if (readGranted && receiveGranted) {
        Toast.makeText(context, strings.smsPermissionGrantedToast, Toast.LENGTH_SHORT).show()
      } else {
        Toast.makeText(context, strings.smsPermissionDeniedToast, Toast.LENGTH_SHORT).show()
        val canAskAgain =
          activity != null &&
            (ActivityCompat.shouldShowRequestPermissionRationale(
              activity,
              Manifest.permission.READ_SMS,
            ) ||
              ActivityCompat.shouldShowRequestPermissionRationale(
                activity,
                Manifest.permission.RECEIVE_SMS,
              ))
        if (!canAskAgain) {
          showRestrictedPermissionDialog = true
        }
      }
    }

  val sendSmsPermissionLauncher =
    rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
      viewModel.refreshSystemReadiness()
      if (!granted && activity != null &&
        !ActivityCompat.shouldShowRequestPermissionRationale(activity, Manifest.permission.SEND_SMS)
      ) {
        showRestrictedPermissionDialog = true
      }
    }

  val phoneStatePermissionLauncher =
    rememberLauncherForActivityResult(ActivityResultContracts.RequestMultiplePermissions()) {
      viewModel.refreshSystemReadiness()
      val phoneStateGranted =
        ContextCompat.checkSelfPermission(context, Manifest.permission.READ_PHONE_STATE) ==
          PackageManager.PERMISSION_GRANTED
      if (!phoneStateGranted && activity != null &&
        !ActivityCompat.shouldShowRequestPermissionRationale(
          activity,
          Manifest.permission.READ_PHONE_STATE,
        )
      ) {
        showRestrictedPermissionDialog = true
      }
    }

  fun requestDualSimPermissions() {
    val permissions =
      if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
        arrayOf(
          Manifest.permission.READ_PHONE_STATE,
          Manifest.permission.READ_PHONE_NUMBERS,
        )
      } else {
        arrayOf(Manifest.permission.READ_PHONE_STATE)
      }
    phoneStatePermissionLauncher.launch(permissions)
  }

  val accountDisplayName =
    remember(currentUser, localAccountSession, demoSessionEmail) {
      currentUser?.displayName?.takeIf { it.isNotBlank() }
        ?: localAccountSession.displayName.takeIf { it.isNotBlank() }
        ?: currentUser?.email?.substringBefore('@')?.takeIf { it.isNotBlank() }
        ?: localAccountSession.email.substringBefore('@').takeIf { it.isNotBlank() }
        ?: demoSessionEmail.substringBefore('@')
    }

  fun requestCoreSmsPermissions() {
    smsPermissionLauncher.launch(
      arrayOf(
        Manifest.permission.READ_SMS,
        Manifest.permission.RECEIVE_SMS,
        Manifest.permission.SEND_SMS,
      )
    )
  }

  fun navigateToTab(route: String) {
    navController.navigate(route) {
      launchSingleTop = true
      restoreState = true
      popUpTo(ROUTE_HOME) { saveState = true }
    }
  }

  fun openWebhookSettings() {
    navController.navigate(ROUTE_WEBHOOK_SETTINGS) {
      launchSingleTop = true
    }
  }

  fun checkAllUpdates(manual: Boolean = true) {
    inAppUpdateController.checkPlayUpdate()
    viewModel.checkForAppUpdate(manual = manual)
  }

  fun startPlayInAppUpdate() {
    val started = inAppUpdateController.startInAppUpdate(playUpdateLauncher)
    if (!started) {
      Toast.makeText(context, strings.inAppUpdateFailedToast, Toast.LENGTH_SHORT).show()
    }
  }

  fun completePlayInAppUpdate() {
    inAppUpdateController.completeFlexibleUpdate()
  }

  fun closeDrawerAnd(action: () -> Unit) {
    drawerScope.launch { drawerState.close() }
    action()
  }

  LaunchedEffect(Unit) {
    viewModel.refreshSystemReadiness()
    inAppUpdateController.checkPlayUpdate()
  }

  DisposableEffect(lifecycleOwner, inAppUpdateController) {
    val observer = LifecycleEventObserver { _, event ->
      if (event == Lifecycle.Event.ON_RESUME) {
        viewModel.refreshSystemReadiness()
        inAppUpdateController.resumeIfInProgress(playUpdateLauncher)
      }
    }
    lifecycleOwner.lifecycle.addObserver(observer)
    onDispose {
      lifecycleOwner.lifecycle.removeObserver(observer)
      inAppUpdateController.dispose()
    }
  }

  ModalNavigationDrawer(
    drawerState = drawerState,
    gesturesEnabled = currentRoute != ROUTE_WEBHOOK_SETTINGS,
    drawerContent = {
      AppNavigationDrawerContent(
        uiState = uiState,
        currentRoute = currentRoute,
        automationMode = automationMode,
        smsSubTab = smsSubTab,
        contactsSubTab = contactsSubTab,
        accountEmail =
          currentUser?.email
            ?: localAccountSession.email.ifBlank { demoSessionEmail },
        isEmailAccount = currentUser == null && localAccountSession.isSignedIn,
        isDemoAccount =
          currentUser == null && !localAccountSession.isSignedIn && demoSessionEmail.isNotBlank(),
        playUpdateState = playUpdateState,
        onSelectDashboard = { closeDrawerAnd { navigateToTab(ROUTE_HOME) } },
        onSelectIncomingSms = {
          closeDrawerAnd {
            automationMode = 0
            smsSubTab = 0
            navigateToTab(ROUTE_AUTOMATE)
          }
        },
        onSelectForwardRules = {
          closeDrawerAnd {
            automationMode = 0
            smsSubTab = 1
            navigateToTab(ROUTE_AUTOMATE)
          }
        },
        onSelectSchedules = {
          closeDrawerAnd {
            automationMode = 1
            navigateToTab(ROUTE_AUTOMATE)
          }
        },
        onSelectOtpRouter = {
          closeDrawerAnd {
            automationMode = 2
            navigateToTab(ROUTE_AUTOMATE)
          }
        },
        onSelectContacts = {
          closeDrawerAnd {
            contactsSubTab = 0
            navigateToTab(ROUTE_CONTACTS)
          }
        },
        onSelectGroups = {
          closeDrawerAnd {
            contactsSubTab = 1
            navigateToTab(ROUTE_CONTACTS)
          }
        },
        onSelectLogs = { closeDrawerAnd { navigateToTab(ROUTE_LOGS) } },
        onSelectWebhookSettings = { closeDrawerAnd { openWebhookSettings() } },
        onOpenQuickTestSend = { closeDrawerAnd { showQuickTestSendSheet = true } },
        onOpenDemoTest = { closeDrawerAnd { showDemoTestSheet = true } },
        onOpenAppUpdateCenter = {
          closeDrawerAnd {
            showInAppUpdateSheet = true
            checkAllUpdates(manual = false)
          }
        },
        onSelectSettings = { closeDrawerAnd { navigateToTab(ROUTE_SETTINGS) } },
        onOpenDeveloperInfo = { closeDrawerAnd { showDeveloperQuickDialog = true } },
        onToggleTheme = { viewModel.toggleThemeMode() },
        onToggleLanguage = {
          val nextLang =
            if (uiState.language == AppLanguage.BENGALI) AppLanguage.ENGLISH
            else AppLanguage.BENGALI
          viewModel.setLanguage(nextLang)
        },
      )
    },
  ) {
    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
      val useNavigationRail = maxWidth >= 600.dp

      Scaffold(
        contentWindowInsets = WindowInsets.safeDrawing,
        topBar = {
          val isDark = uiState.themeMode == AppThemeMode.DARK
          val topBarBackgroundModifier =
            if (isDark) {
              Modifier.background(TopBarDarkSurface)
            } else {
              Modifier.background(
                Brush.horizontalGradient(
                  colors = listOf(TopBarLightStart, TopBarLightMid, TopBarLightEnd)
                )
              )
            }
          Surface(
            color = Color.Transparent,
            shadowElevation = if (isDark) 2.dp else 4.dp,
            modifier = Modifier.fillMaxWidth(),
          ) {
            Column(modifier = Modifier.fillMaxWidth().then(topBarBackgroundModifier)) {
              TopAppBar(
                navigationIcon = {
                  if (currentRoute == ROUTE_WEBHOOK_SETTINGS) {
                    IconButton(
                      onClick = { navController.popBackStack() },
                      modifier = Modifier.testTag("top_back_button"),
                    ) {
                      Icon(
                        imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                        contentDescription = strings.webhookBackContentDesc,
                        tint = if (isDark) MaterialTheme.colorScheme.primary else TopBarLightInk,
                      )
                    }
                  } else {
                    IconButton(
                      onClick = { drawerScope.launch { drawerState.open() } },
                      modifier = Modifier.testTag("top_menu_button"),
                    ) {
                      Icon(
                        imageVector = Icons.Rounded.Menu,
                        contentDescription = strings.drawerMenuContentDesc,
                        tint = if (isDark) MaterialTheme.colorScheme.primary else TopBarLightInk,
                      )
                    }
                  }
                },
                title = {
                  Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                  ) {
                    if (currentRoute != ROUTE_WEBHOOK_SETTINGS) {
                      Box(
                        modifier =
                          Modifier.size(34.dp)
                            .clip(RoundedCornerShape(11.dp))
                            .background(
                              if (isDark) MaterialTheme.colorScheme.primaryContainer
                              else MaterialTheme.colorScheme.primary
                            ),
                        contentAlignment = Alignment.Center,
                      ) {
                        Icon(
                          imageVector = Icons.AutoMirrored.Rounded.Send,
                          contentDescription = null,
                          tint =
                            if (isDark) MaterialTheme.colorScheme.primary
                            else MaterialTheme.colorScheme.onPrimary,
                          modifier = Modifier.size(18.dp),
                        )
                      }
                    }
                    Text(
                      text =
                        if (currentRoute == ROUTE_WEBHOOK_SETTINGS) strings.webhookScreenTitle
                        else strings.appTitle,
                      style = MaterialTheme.typography.titleLarge,
                      fontWeight = FontWeight.ExtraBold,
                      color = if (isDark) MaterialTheme.colorScheme.onSurface else TopBarLightInk,
                      maxLines = 1,
                      overflow = TextOverflow.Ellipsis,
                      modifier = Modifier.testTag("top_bar_title"),
                    )
                  }
                },
                actions = {
                  IconButton(
                    onClick = viewModel::toggleThemeMode,
                    modifier = Modifier.testTag("top_bar_theme_toggle"),
                  ) {
                    Surface(
                      shape = CircleShape,
                      color =
                        if (isDark) MaterialTheme.colorScheme.surfaceVariant
                        else Color.White.copy(alpha = 0.92f),
                      border =
                        BorderStroke(
                          1.dp,
                          if (isDark) MaterialTheme.colorScheme.outlineVariant else TopBarLightBorder,
                        ),
                      modifier = Modifier.size(38.dp),
                    ) {
                      Box(contentAlignment = Alignment.Center) {
                        Icon(
                          imageVector = if (isDark) AppIcons.LightMode else AppIcons.DarkMode,
                          contentDescription =
                            if (isDark) strings.themeSwitchToLightDesc
                            else strings.themeSwitchToDarkDesc,
                          tint = MaterialTheme.colorScheme.primary,
                          modifier = Modifier.size(20.dp),
                        )
                      }
                    }
                  }
                  TopBarLanguageSwitcher(
                    currentLanguage = uiState.language,
                    isDark = isDark,
                    onSelectLanguage = viewModel::setLanguage,
                    modifier = Modifier.padding(end = 10.dp),
                  )
                },
                colors =
                  TopAppBarDefaults.topAppBarColors(
                    containerColor = Color.Transparent,
                  ),
              )
              HorizontalDivider(
                thickness = if (isDark) 1.dp else 1.5.dp,
                color =
                  if (isDark) MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.7f)
                  else TopBarLightBorder,
              )
            }
          }
        },
        bottomBar = {
          Column {
            DeveloperSignatureBar(
              strings = strings,
              developerInfo = uiState.developerInfo,
              onClick = { showDeveloperQuickDialog = true },
            )
            if (!useNavigationRail) {
              NavigationBar(containerColor = MaterialTheme.colorScheme.surface) {
                val navBarColors = AppSelectionStyles.navigationBarItemColors()
                NavigationBarItem(
                  selected = currentRoute == ROUTE_HOME,
                  onClick = { navigateToTab(ROUTE_HOME) },
                  icon = {
                    Icon(
                      imageVector =
                        if (currentRoute == ROUTE_HOME) Icons.Rounded.Home else Icons.Outlined.Home,
                      contentDescription = strings.tabHome,
                    )
                  },
                  label = {
                    Text(
                      text = strings.tabHome,
                      fontWeight = if (currentRoute == ROUTE_HOME) FontWeight.Bold else FontWeight.Medium,
                      maxLines = 1,
                      overflow = TextOverflow.Ellipsis,
                    )
                  },
                  colors = navBarColors,
                  modifier = Modifier.testTag("nav_home"),
                )
                NavigationBarItem(
                  selected = currentRoute == ROUTE_AUTOMATE,
                  onClick = { navigateToTab(ROUTE_AUTOMATE) },
                  icon = {
                    Icon(
                      imageVector = AppIcons.ScheduleSend,
                      contentDescription = strings.tabAutomate,
                    )
                  },
                  label = {
                    Text(
                      text = strings.tabAutomate,
                      fontWeight = if (currentRoute == ROUTE_AUTOMATE) FontWeight.Bold else FontWeight.Medium,
                      maxLines = 1,
                      overflow = TextOverflow.Ellipsis,
                    )
                  },
                  colors = navBarColors,
                  modifier = Modifier.testTag("nav_automate"),
                )
                NavigationBarItem(
                  selected = currentRoute == ROUTE_LOGS,
                  onClick = { navigateToTab(ROUTE_LOGS) },
                  icon = {
                    Icon(
                      imageVector = AppIcons.History,
                      contentDescription = strings.tabLogs,
                    )
                  },
                  label = {
                    Text(
                      text = strings.tabLogs,
                      fontWeight = if (currentRoute == ROUTE_LOGS) FontWeight.Bold else FontWeight.Medium,
                      maxLines = 1,
                      overflow = TextOverflow.Ellipsis,
                    )
                  },
                  colors = navBarColors,
                  modifier = Modifier.testTag("nav_logs"),
                )
                NavigationBarItem(
                  selected = currentRoute == ROUTE_CONTACTS,
                  onClick = { navigateToTab(ROUTE_CONTACTS) },
                  icon = {
                    Icon(
                      imageVector =
                        if (currentRoute == ROUTE_CONTACTS) AppIcons.Group else AppIcons.GroupOutlined,
                      contentDescription = strings.tabContacts,
                    )
                  },
                  label = {
                    Text(
                      text = strings.tabContacts,
                      fontWeight = if (currentRoute == ROUTE_CONTACTS) FontWeight.Bold else FontWeight.Medium,
                      maxLines = 1,
                      overflow = TextOverflow.Ellipsis,
                    )
                  },
                  colors = navBarColors,
                  modifier = Modifier.testTag("nav_contacts"),
                )
                val isSettingsTab =
                  currentRoute == ROUTE_SETTINGS || currentRoute == ROUTE_WEBHOOK_SETTINGS
                NavigationBarItem(
                  selected = isSettingsTab,
                  onClick = { navigateToTab(ROUTE_SETTINGS) },
                  icon = {
                    Icon(
                      imageVector =
                        if (isSettingsTab) Icons.Rounded.Settings else Icons.Outlined.Settings,
                      contentDescription = strings.tabSettings,
                    )
                  },
                  label = {
                    Text(
                      text = strings.tabSettings,
                      fontWeight = if (isSettingsTab) FontWeight.Bold else FontWeight.Medium,
                      maxLines = 1,
                      overflow = TextOverflow.Ellipsis,
                    )
                  },
                  colors = navBarColors,
                  modifier = Modifier.testTag("nav_settings"),
                )
              }
            }
          }
        },
      floatingActionButton = {
        when (currentRoute) {
          ROUTE_HOME -> {
            ExtendedFloatingActionButton(
              onClick = { showQuickTestSendSheet = true },
              icon = { Icon(Icons.AutoMirrored.Rounded.Send, contentDescription = null) },
              text = { Text(strings.quickTestSendFab) },
              containerColor = MaterialTheme.colorScheme.primary,
              contentColor = MaterialTheme.colorScheme.onPrimary,
              modifier = Modifier.testTag("fab_dashboard_test_send"),
            )
          }
          ROUTE_AUTOMATE -> {
            when (automationMode) {
              1 -> {
                ExtendedFloatingActionButton(
                  onClick = {
                    editingSchedule = null
                    preselectedRecipient = null
                    showScheduleSheet = true
                  },
                  icon = { Icon(Icons.Rounded.Add, contentDescription = null) },
                  text = { Text(strings.newAutoMessage) },
                  containerColor = MaterialTheme.colorScheme.primary,
                  contentColor = MaterialTheme.colorScheme.onPrimary,
                  modifier = Modifier.testTag("fab_new_schedule"),
                )
              }
              2 -> {
                ExtendedFloatingActionButton(
                  onClick = {
                    editingExtensionProfile = null
                    showExtensionProfileSheet = true
                  },
                  icon = { Icon(Icons.Rounded.Add, contentDescription = null) },
                  text = { Text(strings.extNewProfileBtn) },
                  containerColor = MaterialTheme.colorScheme.primary,
                  contentColor = MaterialTheme.colorScheme.onPrimary,
                  modifier = Modifier.testTag("fab_new_extension_profile"),
                )
              }
              else -> {
                ExtendedFloatingActionButton(
                  onClick = {
                    editingSmsRule = null
                    showSmsRuleSheet = true
                  },
                  icon = { Icon(Icons.Rounded.Add, contentDescription = null) },
                  text = { Text(strings.newSmsRule) },
                  containerColor = MaterialTheme.colorScheme.primary,
                  contentColor = MaterialTheme.colorScheme.onPrimary,
                  modifier = Modifier.testTag("fab_new_sms_rule"),
                )
              }
            }
          }
          ROUTE_CONTACTS -> {
            if (contactsSubTab == 1) {
              ExtendedFloatingActionButton(
                onClick = {
                  editingGroup = null
                  showGroupEditorSheet = true
                },
                icon = { Icon(AppIcons.GroupAdd, contentDescription = null) },
                text = { Text(strings.createGroupBtn) },
                containerColor = MaterialTheme.colorScheme.primary,
                contentColor = MaterialTheme.colorScheme.onPrimary,
                modifier = Modifier.testTag("fab_add_group"),
              )
            } else {
              ExtendedFloatingActionButton(
                onClick = {
                  editingRecipient = null
                  showRecipientSheet = true
                },
                icon = { Icon(AppIcons.PersonAdd, contentDescription = null) },
                text = { Text(strings.addAccount) },
                containerColor = MaterialTheme.colorScheme.primary,
                contentColor = MaterialTheme.colorScheme.onPrimary,
                modifier = Modifier.testTag("fab_add_account"),
              )
            }
          }
          ROUTE_WEBHOOK_SETTINGS -> {
            ExtendedFloatingActionButton(
              onClick = {
                editingWebhookEndpoint = null
                showWebhookEndpointSheet = true
              },
              icon = { Icon(Icons.Rounded.Add, contentDescription = null) },
              text = { Text(strings.webhookAddEndpointBtn) },
              containerColor = MaterialTheme.colorScheme.primary,
              contentColor = MaterialTheme.colorScheme.onPrimary,
              modifier = Modifier.testTag("fab_add_webhook_endpoint"),
            )
          }
        }
      },
    ) { innerPadding ->
      Row(modifier = Modifier.fillMaxSize().padding(innerPadding)) {
        if (useNavigationRail) {
          NavigationRail(modifier = Modifier.fillMaxHeight()) {
            val navRailColors = AppSelectionStyles.navigationRailItemColors()
            NavigationRailItem(
              selected = currentRoute == ROUTE_HOME,
              onClick = { navigateToTab(ROUTE_HOME) },
              icon = { Icon(Icons.Rounded.Home, contentDescription = strings.tabHome) },
              label = {
                Text(
                  text = strings.tabHome,
                  fontWeight = if (currentRoute == ROUTE_HOME) FontWeight.Bold else FontWeight.Medium,
                )
              },
              colors = navRailColors,
              modifier = Modifier.testTag("rail_home"),
            )
            NavigationRailItem(
              selected = currentRoute == ROUTE_AUTOMATE,
              onClick = { navigateToTab(ROUTE_AUTOMATE) },
              icon = { Icon(AppIcons.ScheduleSend, contentDescription = strings.tabAutomate) },
              label = {
                Text(
                  text = strings.tabAutomate,
                  fontWeight = if (currentRoute == ROUTE_AUTOMATE) FontWeight.Bold else FontWeight.Medium,
                )
              },
              colors = navRailColors,
              modifier = Modifier.testTag("rail_automate"),
            )
            NavigationRailItem(
              selected = currentRoute == ROUTE_LOGS,
              onClick = { navigateToTab(ROUTE_LOGS) },
              icon = { Icon(AppIcons.History, contentDescription = strings.tabLogs) },
              label = {
                Text(
                  text = strings.tabLogs,
                  fontWeight = if (currentRoute == ROUTE_LOGS) FontWeight.Bold else FontWeight.Medium,
                )
              },
              colors = navRailColors,
              modifier = Modifier.testTag("rail_logs"),
            )
            NavigationRailItem(
              selected = currentRoute == ROUTE_CONTACTS,
              onClick = { navigateToTab(ROUTE_CONTACTS) },
              icon = { Icon(AppIcons.Group, contentDescription = strings.tabContacts) },
              label = {
                Text(
                  text = strings.tabContacts,
                  fontWeight = if (currentRoute == ROUTE_CONTACTS) FontWeight.Bold else FontWeight.Medium,
                )
              },
              colors = navRailColors,
              modifier = Modifier.testTag("rail_contacts"),
            )
            val isSettingsRail =
              currentRoute == ROUTE_SETTINGS || currentRoute == ROUTE_WEBHOOK_SETTINGS
            NavigationRailItem(
              selected = isSettingsRail,
              onClick = { navigateToTab(ROUTE_SETTINGS) },
              icon = { Icon(Icons.Rounded.Settings, contentDescription = strings.tabSettings) },
              label = {
                Text(
                  text = strings.tabSettings,
                  fontWeight = if (isSettingsRail) FontWeight.Bold else FontWeight.Medium,
                )
              },
              colors = navRailColors,
              modifier = Modifier.testTag("rail_settings"),
            )
          }
        }

        Box(modifier = Modifier.weight(1f).fillMaxHeight()) {
          NavHost(
            navController = navController,
            startDestination = ROUTE_HOME,
            enterTransition = { fadeIn(animationSpec = tween(200)) },
            exitTransition = { fadeOut(animationSpec = tween(150)) },
          ) {
            composable(ROUTE_HOME) {
              DashboardScreen(
                uiState = uiState,
                accountDisplayName = accountDisplayName,
                onNavigateSchedules = {
                  automationMode = 1
                  navigateToTab(ROUTE_AUTOMATE)
                },
                onNavigateSms = {
                  automationMode = 0
                  smsSubTab = 0
                  navigateToTab(ROUTE_AUTOMATE)
                },
                onNavigateSmsRules = {
                  automationMode = 0
                  smsSubTab = 1
                  navigateToTab(ROUTE_AUTOMATE)
                },
                onNavigateExtensionProfiles = {
                  automationMode = 2
                  navigateToTab(ROUTE_AUTOMATE)
                },
                onNavigateLogs = { navigateToTab(ROUTE_LOGS) },
                onNavigateContacts = { navigateToTab(ROUTE_CONTACTS) },
                onNavigateSettings = { navigateToTab(ROUTE_SETTINGS) },
                onNavigateWebhookSettings = { openWebhookSettings() },
                onNewSchedule = {
                  editingSchedule = null
                  preselectedRecipient = null
                  showScheduleSheet = true
                },
                onNewSmsRule = {
                  editingSmsRule = null
                  showSmsRuleSheet = true
                },
                onNewExtensionProfile = {
                  editingExtensionProfile = null
                  showExtensionProfileSheet = true
                },
                onAddAccount = {
                  editingRecipient = null
                  showRecipientSheet = true
                },
                onSendScheduleNow = viewModel::sendNow,
                onForwardSmsNow = viewModel::forwardIncomingSmsManually,
                playUpdateState = playUpdateState,
                onStartPlayUpdate = ::startPlayInAppUpdate,
                onCompletePlayUpdate = ::completePlayInAppUpdate,
                onOpenUpdateCenter = { showInAppUpdateSheet = true },
                onOpenQuickTestSend = { showQuickTestSendSheet = true },
                onOpenDemoTest = { showDemoTestSheet = true },
              )
            }

            composable(ROUTE_AUTOMATE) {
              AutomationHubScreen(
                uiState = uiState,
                selectedMode = automationMode,
                onSelectMode = { automationMode = it },
                smsSubTab = smsSubTab,
                onSelectSmsSubTab = { smsSubTab = it },
                onGrantSmsPermission = { requestCoreSmsPermissions() },
                onRefreshInbox = viewModel::syncDeviceInboxSms,
                onClearInbox = viewModel::clearIncomingSms,
                onForwardIncomingSms = viewModel::forwardIncomingSmsManually,
                onToggleRule = viewModel::toggleSmsRuleEnabled,
                onTestRule = viewModel::testSmsForwardRule,
                onEditRule = { rule ->
                  editingSmsRule = rule
                  showSmsRuleSheet = true
                },
                onDeleteRule = viewModel::deleteSmsRule,
                onCreateNewRule = {
                  editingSmsRule = null
                  showSmsRuleSheet = true
                },
                onSelectScheduleFilter = viewModel::setScheduleFilter,
                onOpenSettings = { navigateToTab(ROUTE_SETTINGS) },
                onToggleSchedule = viewModel::toggleScheduleEnabled,
                onSendNow = viewModel::sendNow,
                onEditSchedule = { item ->
                  editingSchedule = item
                  preselectedRecipient = null
                  showScheduleSheet = true
                },
                onDeleteSchedule = viewModel::deleteSchedule,
                onCreateNewSchedule = {
                  editingSchedule = null
                  preselectedRecipient = null
                  showScheduleSheet = true
                },
                onSaveDefaultExtensionUrl = viewModel::setDefaultExtensionWebhookUrl,
                onOpenWebhookConfig = { openWebhookSettings() },
                onToggleExtensionProfile = viewModel::toggleExtensionProfileEnabled,
                onTestExtensionProfileOtp = viewModel::testExtensionProfileOtp,
                onEditExtensionProfile = { profile ->
                  editingExtensionProfile = profile
                  showExtensionProfileSheet = true
                },
                onDeleteExtensionProfile = viewModel::deleteExtensionProfile,
                onCreateNewExtensionProfile = {
                  editingExtensionProfile = null
                  showExtensionProfileSheet = true
                },
                onToggleMonitorSim1 = viewModel::setMonitorSim1,
                onToggleMonitorSim2 = viewModel::setMonitorSim2,
                onToggleMonitorWhatsApp = viewModel::setMonitorWhatsApp,
                onToggleWebhookAutoRetry = viewModel::setWebhookAutoRetry,
                onRequestSimPermission = {
                  requestDualSimPermissions()
                },
                onRequestNotificationAccess = {
                  WhatsAppLauncher.openNotificationListenerSettings(context)
                },
              )
            }

            composable(ROUTE_LOGS) {
              LogsScreen(
                uiState = uiState,
                onClearLogs = viewModel::clearLogs,
                onRetryLog = viewModel::retryFailedLog,
                onToggleWebhookAutoRetry = viewModel::setWebhookAutoRetry,
                onRetryPendingWebhooksNow = viewModel::retryPendingWebhooksNow,
                onClearPendingWebhooks = viewModel::clearPendingWebhookRetries,
                onOpenWebhookConfig = { openWebhookSettings() },
              )
            }

            composable(ROUTE_CONTACTS) {
              AccountsScreen(
                uiState = uiState,
                selectedSubTab = contactsSubTab,
                onSelectSubTab = { contactsSubTab = it },
                onAddAccount = {
                  editingRecipient = null
                  showRecipientSheet = true
                },
                onEditAccount = { recipient ->
                  editingRecipient = recipient
                  showRecipientSheet = true
                },
                onDeleteAccount = viewModel::deleteRecipient,
                onScheduleForAccount = { recipient ->
                  editingSchedule = null
                  preselectedRecipient = recipient
                  showScheduleSheet = true
                },
                onCreateGroup = {
                  editingGroup = null
                  showGroupEditorSheet = true
                },
                onEditGroup = { group ->
                  editingGroup = group
                  showGroupEditorSheet = true
                },
                onDeleteGroup = viewModel::deleteContactGroup,
                onSendToGroup = { group -> sendingToGroup = group },
              )
            }

            composable(ROUTE_SETTINGS) {
              SettingsScreen(
                uiState = uiState,
                onRequestAccessibilitySetup = { showAccessibilityDisclosure = true },
                onRequestExactAlarmSetup = { MessageAlarmScheduler.openExactAlarmSettings(context) },
                onRequestNotificationPermission = {
                  if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                    notificationLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                  }
                },
                onRequestNotificationAccess = {
                  WhatsAppLauncher.openNotificationListenerSettings(context)
                },
                onRequestSmsPermission = { requestCoreSmsPermissions() },
                onRequestSimPermission = {
                  requestDualSimPermissions()
                },
                onOpenAppInfo = { WhatsAppLauncher.openAppInfoSettings(context) },
                onToggleAutoReturn = viewModel::setAutoReturnAfterSend,
                onToggleMonitorSim1 = viewModel::setMonitorSim1,
                onToggleMonitorSim2 = viewModel::setMonitorSim2,
                onToggleMonitorWhatsApp = viewModel::setMonitorWhatsApp,
                onToggleWebhookAutoRetry = viewModel::setWebhookAutoRetry,
                onOpenWebhookConfig = { openWebhookSettings() },
                onSaveWhatsAppBackgroundConfig = viewModel::saveWhatsAppBackgroundConfig,
                onTestWhatsAppBackground = viewModel::testWhatsAppBackgroundSend,
                onDismissWhatsAppBgTest = viewModel::clearWhatsAppBgTestState,
                onSelectCountryCode = viewModel::setDefaultCountryCode,
                onSelectLanguage = viewModel::setLanguage,
                playUpdateState = playUpdateState,
                onCheckForAppUpdate = { checkAllUpdates(manual = true) },
                onStartPlayUpdate = ::startPlayInAppUpdate,
                onCompletePlayUpdate = ::completePlayInAppUpdate,
                onSaveUpdateCheckUrl = viewModel::saveUpdateCheckUrl,
                onToggleAutoCheckUpdates = viewModel::setAutoCheckUpdates,
                onOpenAppUpdateLink = viewModel::openAppUpdateLink,
                onSaveDeveloperInfo = viewModel::saveDeveloperInfo,
                cloudSyncState = cloudSyncState,
                localAccountSession = localAccountSession,
                demoSessionEmail = demoSessionEmail,
                onConnectGoogleAccount = onConnectGoogleAccount,
                onBackupToCloud = {
                  cloudSyncViewModel?.backupLocalToCloud(
                    rules = uiState.smsRules,
                    extensionProfiles = uiState.extensionProfiles,
                    contacts = uiState.recipients,
                    defaultExtensionWebhookUrl = uiState.defaultExtensionWebhookUrl,
                    updateCheckUrl = uiState.updateCheckUrl,
                    defaultCountryCode = uiState.defaultCountryCode,
                    webhookEndpoints = uiState.webhookEndpoints,
                    successMessageFormatter = { r, p, c ->
                      String.format(strings.cloudBackupSuccessFormat, r, p, c)
                    },
                    errorMessageFormatter = { err ->
                      String.format(strings.cloudSyncErrorFormat, err)
                    },
                  )
                },
                onRestoreFromCloud = {
                  cloudSyncViewModel?.restoreCloudToLocal(
                    successMessageFormatter = { r, p, c ->
                      String.format(strings.cloudRestoreSuccessFormat, r, p, c)
                    },
                    emptyCloudMessage = strings.cloudRestoreEmptyMsg,
                    errorMessageFormatter = { err ->
                      String.format(strings.cloudSyncErrorFormat, err)
                    },
                  )
                },
                onSignOut = onSignOut,
              )
            }

            composable(ROUTE_WEBHOOK_SETTINGS) {
              WebhookSettingsScreen(
                uiState = uiState,
                onAddEndpoint = {
                  editingWebhookEndpoint = null
                  showWebhookEndpointSheet = true
                },
                onEditEndpoint = { endpoint ->
                  editingWebhookEndpoint = endpoint
                  showWebhookEndpointSheet = true
                },
                onToggleEndpoint = viewModel::toggleWebhookEndpointEnabled,
                onDeleteEndpoint = viewModel::deleteWebhookEndpoint,
                onTestEndpoint = viewModel::testWebhookEndpoint,
                onDismissTestResult = viewModel::clearWebhookTestState,
                onSavePairingConfig = viewModel::saveWebhookPairingConfig,
                onSaveGlobalConfig = viewModel::saveWebhookRequestConfig,
                onToggleWebhookAutoRetry = viewModel::setWebhookAutoRetry,
                onRetryPendingWebhooksNow = viewModel::retryPendingWebhooksNow,
                onClearPendingWebhooks = viewModel::clearPendingWebhookRetries,
              )
            }
          }
        }
      }
    }
  }
  }

  if (showScheduleSheet) {
    ScheduleEditorSheet(
      strings = strings,
      recipients = uiState.recipients,
      defaultCountryCode = uiState.defaultCountryCode,
      preselectedRecipient = preselectedRecipient,
      editingSchedule = editingSchedule,
      readiness = uiState.readiness,
      whatsAppBgConfig = uiState.whatsAppBackgroundConfig,
      onOpenWhatsAppBgSettings = { navigateToTab(ROUTE_SETTINGS) },
      onRequestSimPermission = {
        requestDualSimPermissions()
      },
      onRequestNotificationAccess = {
        WhatsAppLauncher.openNotificationListenerSettings(context)
      },
      onDismiss = { showScheduleSheet = false },
      onSaveIncomingSmsForward = {
          recipientId,
          recipientName,
          rawPhone,
          countryCode,
          appType,
          channels,
          targetEmail,
          targetWebhookUrl,
          webhookPairingNumber,
          simSlotFilter,
          senderFilter,
          keywordFilter,
          includeSenderHeader,
          autoTapEnabled,
        ->
        val selectedRecipient =
          recipientId?.let { id -> uiState.recipients.firstOrNull { it.id == id } }
        val hasWa =
          ForwardChannel.WHATSAPP in channels || ForwardChannel.WHATSAPP_BUSINESS in channels
        val hasSms = ForwardChannel.SMS in channels
        val hasImo = ForwardChannel.IMO in channels
        val hasTelegram = ForwardChannel.TELEGRAM in channels
        val hasMessenger = ForwardChannel.MESSENGER in channels
        val hasViber = ForwardChannel.VIBER in channels
        val hasEmail = ForwardChannel.EMAIL in channels
        val hasWebhook = ForwardChannel.WEBHOOK in channels
        val resolvedAppType =
          if (ForwardChannel.WHATSAPP_BUSINESS in channels) WhatsAppType.WHATSAPP_BUSINESS
          else appType
        val isTelegramHandleInput =
          hasTelegram && rawPhone.trim().startsWith("@")
        val resolvedTelegramHandle =
          if (isTelegramHandleInput) rawPhone.trim()
          else selectedRecipient?.telegramHandle.orEmpty()
        val resolvedTelegramPhone =
          when {
            !hasTelegram -> ""
            isTelegramHandleInput -> ""
            else -> rawPhone.ifBlank { selectedRecipient?.phoneDigits.orEmpty() }
          }
        val resolvedMessengerTarget =
          if (hasMessenger) {
            rawPhone.trim().ifBlank { selectedRecipient?.messengerTarget.orEmpty() }
          } else {
            ""
          }
        val onlyNonPhoneChannels =
          channels.all {
            it == ForwardChannel.EMAIL ||
              it == ForwardChannel.WEBHOOK ||
              (it == ForwardChannel.TELEGRAM && isTelegramHandleInput) ||
              (it == ForwardChannel.MESSENGER && rawPhone.any { ch -> ch.isLetter() })
          }
        val primaryPhoneForRule =
          if (onlyNonPhoneChannels) {
            selectedRecipient?.phoneDigits.orEmpty()
          } else {
            rawPhone
          }
        val simLabel = strings.simSlotFilterLabel(simSlotFilter)
        val displayTarget =
          recipientName.trim().ifBlank {
            targetWebhookUrl.trim().ifBlank { targetEmail.trim().ifBlank { rawPhone.trim() } }
          }
        val ruleTitle = "$displayTarget ($simLabel)"

        viewModel.saveSmsForwardRule(
          existingId = 0L,
          ruleName = ruleTitle,
          recipientId = recipientId,
          groupId = null,
          groupName = "",
          targetName = recipientName,
          rawPhone = primaryPhoneForRule,
          countryCode = countryCode,
          appType = resolvedAppType,
          forwardToWhatsApp = hasWa,
          forwardViaSms = hasSms,
          forwardViaImo = hasImo,
          forwardViaTelegram = hasTelegram,
          forwardViaMessenger = hasMessenger,
          forwardViaViber = hasViber,
          forwardViaEmail = hasEmail,
          forwardViaWebhook = hasWebhook,
          whatsAppPhone = if (hasWa) rawPhone else "",
          smsPhone = if (hasSms) rawPhone else "",
          imoPhone = if (hasImo) rawPhone else "",
          telegramPhone = resolvedTelegramPhone,
          messengerTarget = resolvedMessengerTarget,
          viberPhone = if (hasViber) rawPhone else "",
          targetEmail = if (hasEmail) targetEmail else "",
          telegramHandle = resolvedTelegramHandle,
          targetWebhookUrl = if (hasWebhook) targetWebhookUrl else "",
          webhookPairingEnabled = hasWebhook && webhookPairingNumber.isNotBlank(),
          webhookPairingNumber = if (hasWebhook) webhookPairingNumber else "",
          senderFilter = senderFilter,
          keywordFilter = keywordFilter,
          simSlotFilter = simSlotFilter,
          includeSenderHeader = includeSenderHeader,
          autoTapEnabled = autoTapEnabled,
        )
        when (simSlotFilter) {
          SimSlotFilter.WHATSAPP -> {
            viewModel.setMonitorWhatsApp(true)
            showScheduleSheet = false
            Toast.makeText(context, strings.incomingForwardRuleSavedToast, Toast.LENGTH_SHORT).show()
            if (!uiState.readiness.hasNotificationListenerAccess) {
              WhatsAppLauncher.openNotificationListenerSettings(context)
            }
          }
          SimSlotFilter.SIM_1,
          SimSlotFilter.SIM_2,
          SimSlotFilter.ALL -> {
            if (simSlotFilter == SimSlotFilter.SIM_1 || simSlotFilter == SimSlotFilter.ALL) {
              viewModel.setMonitorSim1(true)
            }
            if (simSlotFilter == SimSlotFilter.SIM_2 || simSlotFilter == SimSlotFilter.ALL) {
              viewModel.setMonitorSim2(true)
            }
            showScheduleSheet = false
            Toast.makeText(context, strings.incomingForwardRuleSavedToast, Toast.LENGTH_SHORT).show()
            if (!uiState.readiness.hasIncomingSmsPermissions) {
              requestCoreSmsPermissions()
            } else if (
              simSlotFilter != SimSlotFilter.ALL && !uiState.readiness.hasPhoneStatePermission
            ) {
              requestDualSimPermissions()
            }
          }
        }
      },
      onSave = {
          existingId,
          recipientId,
          recipientName,
          rawPhone,
          countryCode,
          appType,
          channels,
          targetEmail,
          targetWebhookUrl,
          messageText,
          scheduledTimeMillis,
          repeatMode,
          autoTapEnabled,
        ->
        viewModel.saveSchedule(
          existingId = existingId,
          recipientId = recipientId,
          recipientName = recipientName,
          rawPhone = rawPhone,
          countryCode = countryCode,
          appType = appType,
          channel = channels.firstOrNull() ?: ForwardChannel.WHATSAPP,
          channels = channels,
          targetEmail = targetEmail,
          targetWebhookUrl = targetWebhookUrl,
          messageText = messageText,
          scheduledTimeMillis = scheduledTimeMillis,
          repeatMode = repeatMode,
          autoTapEnabled = autoTapEnabled,
        )
        showScheduleSheet = false
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
          !uiState.readiness.hasNotificationPermission
        ) {
          notificationLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
        }
      },
    )
  }

  if (showSmsRuleSheet) {
    SmsForwardRuleSheet(
      strings = strings,
      readiness = uiState.readiness,
      recipients = uiState.recipients,
      contactGroups = uiState.contactGroups,
      groupMembersMap = uiState.groupMembersMap,
      defaultCountryCode = uiState.defaultCountryCode,
      editingRule = editingSmsRule,
      onDismiss = { showSmsRuleSheet = false },
      onRequestSendSmsPermission = {
        if (!uiState.readiness.hasSendSmsPermission) {
          sendSmsPermissionLauncher.launch(Manifest.permission.SEND_SMS)
        }
      },
      onRequestDualSimPermission = {
        requestDualSimPermissions()
      },
      onRequestNotificationAccess = {
        WhatsAppLauncher.openNotificationListenerSettings(context)
      },
      onSave = {
          existingId,
          ruleName,
          recipientId,
          groupId,
          groupName,
          targetName,
          rawPhone,
          countryCode,
          appType,
          forwardToWhatsApp,
          forwardViaSms,
          forwardViaImo,
          forwardViaTelegram,
          forwardViaMessenger,
          forwardViaViber,
          forwardViaEmail,
          forwardViaWebhook,
          whatsAppPhone,
          smsPhone,
          imoPhone,
          telegramPhone,
          messengerTarget,
          viberPhone,
          targetEmail,
          telegramHandle,
          targetWebhookUrl,
          webhookPairingEnabled,
          webhookPairingNumber,
          webhookOnlyOtp,
          senderFilter,
          keywordFilter,
          simSlotFilter,
          includeSenderHeader,
          autoTapEnabled,
          existingForwardedCount,
          existingLastForwardedAt,
        ->
        viewModel.saveSmsForwardRule(
          existingId = existingId,
          ruleName = ruleName,
          recipientId = recipientId,
          groupId = groupId,
          groupName = groupName,
          targetName = targetName,
          rawPhone = rawPhone,
          countryCode = countryCode,
          appType = appType,
          forwardToWhatsApp = forwardToWhatsApp,
          forwardViaSms = forwardViaSms,
          forwardViaImo = forwardViaImo,
          forwardViaTelegram = forwardViaTelegram,
          forwardViaMessenger = forwardViaMessenger,
          forwardViaViber = forwardViaViber,
          forwardViaEmail = forwardViaEmail,
          forwardViaWebhook = forwardViaWebhook,
          whatsAppPhone = whatsAppPhone,
          smsPhone = smsPhone,
          imoPhone = imoPhone,
          telegramPhone = telegramPhone,
          messengerTarget = messengerTarget,
          viberPhone = viberPhone,
          targetEmail = targetEmail,
          telegramHandle = telegramHandle,
          targetWebhookUrl = targetWebhookUrl,
          webhookPairingEnabled = webhookPairingEnabled,
          webhookPairingNumber = webhookPairingNumber,
          webhookOnlyOtp = webhookOnlyOtp,
          senderFilter = senderFilter,
          keywordFilter = keywordFilter,
          simSlotFilter = simSlotFilter,
          includeSenderHeader = includeSenderHeader,
          autoTapEnabled = autoTapEnabled,
          existingForwardedCount = existingForwardedCount,
          existingLastForwardedAt = existingLastForwardedAt,
        )
        showSmsRuleSheet = false
        if (simSlotFilter == SimSlotFilter.WHATSAPP) {
          viewModel.setMonitorWhatsApp(true)
          if (!uiState.readiness.hasNotificationListenerAccess) {
            WhatsAppLauncher.openNotificationListenerSettings(context)
          }
        } else {
          if (!uiState.readiness.hasIncomingSmsPermissions) {
            requestCoreSmsPermissions()
          } else if (
            simSlotFilter != SimSlotFilter.ALL && !uiState.readiness.hasPhoneStatePermission
          ) {
            requestDualSimPermissions()
          }
        }
      },
    )
  }

  if (showRecipientSheet) {
    val initialGroupIds =
      editingRecipient?.id?.let { id ->
        uiState.recipientGroupsMap[id]?.map { it.id }?.toSet()
      }.orEmpty()
    RecipientEditorSheet(
      strings = strings,
      defaultCountryCode = uiState.defaultCountryCode,
      editingRecipient = editingRecipient,
      availableGroups = uiState.contactGroups,
      initialGroupIds = initialGroupIds,
      onDismiss = { showRecipientSheet = false },
      onSave = {
          id,
          displayName,
          rawPhone,
          countryCode,
          preferredPlatform,
          appType,
          email,
          telegramHandle,
          messengerTarget,
          webhookUrl,
          note,
          groupIds,
        ->
        viewModel.saveRecipient(
          id = id,
          displayName = displayName,
          rawPhone = rawPhone,
          countryCode = countryCode,
          preferredPlatform = preferredPlatform,
          appType = appType,
          email = email,
          telegramHandle = telegramHandle,
          messengerTarget = messengerTarget,
          webhookUrl = webhookUrl,
          note = note,
          groupIds = groupIds,
        )
        showRecipientSheet = false
      },
    )
  }

  if (showGroupEditorSheet) {
    val initialMemberIds =
      editingGroup?.id?.let { id ->
        uiState.groupMembersMap[id]?.map { it.id }?.toSet()
      }.orEmpty()
    ContactGroupEditorSheet(
      strings = strings,
      recipients = uiState.recipients,
      editingGroup = editingGroup,
      initialMemberIds = initialMemberIds,
      onDismiss = { showGroupEditorSheet = false },
      onSave = { id, name, description, memberIds ->
        viewModel.saveContactGroup(
          id = id,
          name = name,
          description = description,
          memberIds = memberIds,
        )
        showGroupEditorSheet = false
        contactsSubTab = 1
      },
    )
  }

  sendingToGroup?.let { group ->
    val members = uiState.groupMembersMap[group.id].orEmpty()
    GroupSendSheet(
      strings = strings,
      readiness = uiState.readiness,
      group = group,
      members = members,
      onDismiss = { sendingToGroup = null },
      onSend = { targetGroup, channelOverride, text, autoTap ->
        viewModel.sendMessageToGroup(
          group = targetGroup,
          channelOverride = channelOverride,
          messageText = text,
          autoTapEnabled = autoTap,
        )
        sendingToGroup = null
      },
    )
  }

  if (showAccessibilityDisclosure) {
    AccessibilityDisclosureDialog(
      strings = strings,
      onAgree = {
        showAccessibilityDisclosure = false
        WhatsAppLauncher.openAccessibilitySettings(context)
      },
      onOpenAppInfo = {
        showAccessibilityDisclosure = false
        WhatsAppLauncher.openAppInfoSettings(context)
      },
      onDismiss = { showAccessibilityDisclosure = false },
    )
  }

  if (showRestrictedPermissionDialog) {
    AlertDialog(
      onDismissRequest = { showRestrictedPermissionDialog = false },
      title = { Text(strings.restrictedSettingsTitle) },
      text = { Text(strings.restrictedSettingsGuide) },
      confirmButton = {
        TextButton(
          onClick = {
            showRestrictedPermissionDialog = false
            WhatsAppLauncher.openAppInfoSettings(context)
          },
          modifier = Modifier.testTag("restricted_dialog_open_app_info_btn"),
        ) {
          Text(strings.openAppInfoBtn)
        }
      },
      dismissButton = {
        TextButton(
          onClick = { showRestrictedPermissionDialog = false },
          modifier = Modifier.testTag("restricted_dialog_cancel_btn"),
        ) {
          Text(strings.cancel)
        }
      },
    )
  }

  if (showQuickTestSendSheet) {
    QuickTestSendSheet(
      strings = strings,
      readiness = uiState.readiness,
      recipients = uiState.recipients,
      onDismiss = { showQuickTestSendSheet = false },
      onAddAccount = {
        editingRecipient = null
        showRecipientSheet = true
      },
      onSendTest = { recipient, channel, text, autoTap ->
        viewModel.sendQuickTestMessage(
          recipient = recipient,
          channel = channel,
          messageText = text,
          autoTapEnabled = autoTap,
        )
        showQuickTestSendSheet = false
      },
    )
  }

  if (showWebhookEndpointSheet) {
    WebhookEndpointEditorSheet(
      strings = strings,
      editingEndpoint = editingWebhookEndpoint,
      globalPairingNumber = uiState.webhookRequestConfig.effectivePairingNumber,
      onDismiss = { showWebhookEndpointSheet = false },
      onSave = {
          existingId,
          name,
          url,
          simSlotFilter,
          senderFilter,
          keywordFilter,
          customHeadersRaw,
          customJsonTemplate,
          useGlobalHeaders,
          pairingEnabled,
          pairingNumber,
          onlyOtpMessages,
          isEnabled,
          existingForwardedCount,
          existingLastStatusCode,
          existingLastStatusDetail,
          existingLastForwardedAt,
        ->
        viewModel.saveWebhookEndpoint(
          existingId = existingId,
          name = name,
          url = url,
          simSlotFilter = simSlotFilter,
          senderFilter = senderFilter,
          keywordFilter = keywordFilter,
          customHeadersRaw = customHeadersRaw,
          customJsonTemplate = customJsonTemplate,
          useGlobalHeaders = useGlobalHeaders,
          pairingEnabled = pairingEnabled,
          pairingNumber = pairingNumber,
          onlyOtpMessages = onlyOtpMessages,
          isEnabled = isEnabled,
          existingForwardedCount = existingForwardedCount,
          existingLastStatusCode = existingLastStatusCode,
          existingLastStatusDetail = existingLastStatusDetail,
          existingLastForwardedAt = existingLastForwardedAt,
        )
        showWebhookEndpointSheet = false
        if (simSlotFilter == SimSlotFilter.WHATSAPP) {
          viewModel.setMonitorWhatsApp(true)
          if (!uiState.readiness.hasNotificationListenerAccess) {
            WhatsAppLauncher.openNotificationListenerSettings(context)
          }
        } else if (!uiState.readiness.hasIncomingSmsPermissions) {
          requestCoreSmsPermissions()
        }
      },
      onTestDraft = { draftEndpoint ->
        viewModel.testWebhookEndpoint(draftEndpoint)
      },
    )
  }

  if (showExtensionProfileSheet) {
    ExtensionProfileSheet(
      strings = strings,
      editingProfile = editingExtensionProfile,
      defaultServerUrl = uiState.defaultExtensionWebhookUrl,
      onDismiss = { showExtensionProfileSheet = false },
      onSave = {
          existingId,
          profileName,
          pairingCode,
          webhookUrl,
          simSlotFilter,
          senderFilter,
          keywordFilter,
          onlyOtpMessages,
          existingForwardedCount,
          existingLastForwardedAt,
        ->
        viewModel.saveExtensionProfile(
          existingId = existingId,
          profileName = profileName,
          pairingCode = pairingCode,
          webhookUrl = webhookUrl,
          simSlotFilter = simSlotFilter,
          senderFilter = senderFilter,
          keywordFilter = keywordFilter,
          onlyOtpMessages = onlyOtpMessages,
          existingForwardedCount = existingForwardedCount,
          existingLastForwardedAt = existingLastForwardedAt,
        )
        showExtensionProfileSheet = false
        if (simSlotFilter == SimSlotFilter.WHATSAPP) {
          viewModel.setMonitorWhatsApp(true)
          if (!uiState.readiness.hasNotificationListenerAccess) {
            WhatsAppLauncher.openNotificationListenerSettings(context)
          }
        } else {
          if (!uiState.readiness.hasIncomingSmsPermissions) {
            requestCoreSmsPermissions()
          } else if (
            simSlotFilter != SimSlotFilter.ALL && !uiState.readiness.hasPhoneStatePermission
          ) {
            requestDualSimPermissions()
          }
        }
      },
    )
  }

  if (showDemoTestSheet) {
    AutomationDemoTestSheet(
      strings = strings,
      report = uiState.lastDemoTestReport,
      onRunDemoTest = { sender, message, simSlot ->
        viewModel.runAutomationDemoTest(
          sampleSender = sender,
          sampleMessage = message,
          sampleSimSlot = simSlot,
        )
      },
      onTriggerDemoNotification = {
        if (
          Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
            !uiState.readiness.hasNotificationPermission
        ) {
          notificationLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
        } else {
          viewModel.sendDemoTestNotification()
        }
      },
      onOpenQuickLiveSend = { showQuickTestSendSheet = true },
      onOpenSettings = { navigateToTab(ROUTE_SETTINGS) },
      onDismiss = { showDemoTestSheet = false },
    )
  }

  if (showInAppUpdateSheet) {
    InAppUpdateCenterSheet(
      strings = strings,
      playUpdateState = playUpdateState,
      manifestUpdateState = uiState.appUpdateState,
      autoCheckUpdates = uiState.autoCheckUpdates,
      onCheckAllUpdates = { checkAllUpdates(manual = true) },
      onStartPlayUpdate = ::startPlayInAppUpdate,
      onCompletePlayUpdate = ::completePlayInAppUpdate,
      onOpenManifestUpdateLink = { info ->
        showInAppUpdateSheet = false
        viewModel.openAppUpdateLink(info)
      },
      onToggleAutoCheck = viewModel::setAutoCheckUpdates,
      onDismiss = { showInAppUpdateSheet = false },
    )
  }

  if (showDeveloperQuickDialog) {
    DeveloperQuickInfoDialog(
      strings = strings,
      developerInfo = uiState.developerInfo,
      onSaveDeveloperInfo = viewModel::saveDeveloperInfo,
      onDismiss = { showDeveloperQuickDialog = false },
    )
  }
}

@Composable
private fun TopBarLanguageSwitcher(
  currentLanguage: AppLanguage,
  isDark: Boolean,
  onSelectLanguage: (AppLanguage) -> Unit,
  modifier: Modifier = Modifier,
) {
  Surface(
    shape = CircleShape,
    color =
      if (isDark) MaterialTheme.colorScheme.surfaceVariant
      else Color.White.copy(alpha = 0.92f),
    border =
      BorderStroke(
        1.dp,
        if (isDark) MaterialTheme.colorScheme.outlineVariant else TopBarLightBorder,
      ),
    modifier = modifier.heightIn(min = 40.dp),
  ) {
    Row(
      modifier = Modifier.padding(3.dp),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.spacedBy(2.dp),
    ) {
      LanguageTogglePill(
        label = "বাংলা",
        selected = currentLanguage == AppLanguage.BENGALI,
        onClick = { onSelectLanguage(AppLanguage.BENGALI) },
        testTag = "top_lang_bn",
      )
      LanguageTogglePill(
        label = "EN",
        selected = currentLanguage == AppLanguage.ENGLISH,
        onClick = { onSelectLanguage(AppLanguage.ENGLISH) },
        testTag = "top_lang_en",
      )
    }
  }
}

@Composable
private fun LanguageTogglePill(
  label: String,
  selected: Boolean,
  onClick: () -> Unit,
  testTag: String,
) {
  Surface(
    shape = CircleShape,
    color =
      if (selected) MaterialTheme.colorScheme.primary
      else androidx.compose.ui.graphics.Color.Transparent,
    modifier =
      Modifier.minimumInteractiveComponentSize()
        .heightIn(min = 36.dp)
        .clip(CircleShape)
        .clickable(onClick = onClick)
        .testTag(testTag),
  ) {
    Box(
      contentAlignment = Alignment.Center,
      modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
    ) {
      Text(
        text = label,
        style = MaterialTheme.typography.labelMedium,
        fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
        color =
          if (selected) MaterialTheme.colorScheme.onPrimary
          else MaterialTheme.colorScheme.onSurfaceVariant,
        maxLines = 1,
      )
    }
  }
}
