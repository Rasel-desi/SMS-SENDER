package com.example

import android.Manifest
import android.os.Build
import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Send
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.core.app.ActivityCompat
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.automation.MessageAlarmScheduler
import com.example.automation.NotificationHelper
import com.example.automation.WhatsAppLauncher
import com.example.data.ContactGroupEntity
import com.example.data.ForwardChannel
import com.example.data.RecipientEntity
import com.example.data.ScheduledMessageEntity
import com.example.data.SimSlotFilter
import com.example.data.SmsForwardRuleEntity
import com.example.data.WhatsAppType
import com.example.ui.MainViewModel
import com.example.ui.components.AccessibilityDisclosureDialog
import com.example.ui.components.ContactGroupEditorSheet
import com.example.ui.components.GroupSendSheet
import com.example.ui.components.QuickTestSendSheet
import com.example.ui.components.RecipientEditorSheet
import com.example.ui.components.ScheduleEditorSheet
import com.example.ui.components.SmsForwardRuleSheet
import com.example.ui.screens.AccountsScreen
import com.example.ui.screens.AutomationHubScreen
import com.example.ui.screens.DashboardScreen
import com.example.ui.screens.LogsScreen
import com.example.ui.screens.SettingsScreen
import com.example.ui.theme.AppIcons
import com.example.ui.theme.BartaAutoTheme

const val ROUTE_HOME = "home"
const val ROUTE_AUTOMATE = "automate"
const val ROUTE_LOGS = "logs"
const val ROUTE_CONTACTS = "contacts"
const val ROUTE_SETTINGS = "settings"

class MainActivity : ComponentActivity() {
  override fun onCreate(savedInstanceState: Bundle?) {
    super.onCreate(savedInstanceState)
    enableEdgeToEdge()
    NotificationHelper.ensureChannel(this)
    setContent {
      BartaAutoTheme {
        BartaAutoApp()
      }
    }
  }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BartaAutoApp(viewModel: MainViewModel = viewModel()) {
  val context = LocalContext.current
  val lifecycleOwner = LocalLifecycleOwner.current
  val uiState by viewModel.uiState.collectAsStateWithLifecycle()
  val strings = uiState.strings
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
  val activity = context as? ComponentActivity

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
    rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
      viewModel.refreshSystemReadiness()
      if (!granted && activity != null &&
        !ActivityCompat.shouldShowRequestPermissionRationale(
          activity,
          Manifest.permission.READ_PHONE_STATE,
        )
      ) {
        showRestrictedPermissionDialog = true
      }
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

  LaunchedEffect(Unit) {
    viewModel.refreshSystemReadiness()
  }

  DisposableEffect(lifecycleOwner) {
    val observer = LifecycleEventObserver { _, event ->
      if (event == Lifecycle.Event.ON_RESUME) {
        viewModel.refreshSystemReadiness()
      }
    }
    lifecycleOwner.lifecycle.addObserver(observer)
    onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
  }

  BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
    val useNavigationRail = maxWidth >= 600.dp

    Scaffold(
      contentWindowInsets = WindowInsets.safeDrawing,
      topBar = {
        CenterAlignedTopAppBar(
          navigationIcon = {
            if (currentRoute != ROUTE_HOME) {
              IconButton(
                onClick = { navigateToTab(ROUTE_HOME) },
                modifier = Modifier.testTag("top_home_button"),
              ) {
                Icon(
                  imageVector = Icons.Rounded.Home,
                  contentDescription = strings.tabHome,
                  tint = MaterialTheme.colorScheme.primary,
                )
              }
            }
          },
          title = {
            Column {
              Text(
                text = strings.appTitle,
                style = MaterialTheme.typography.titleLarge,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
              )
            }
          },
          colors =
            TopAppBarDefaults.centerAlignedTopAppBarColors(
              containerColor = MaterialTheme.colorScheme.background,
            ),
        )
      },
      bottomBar = {
        if (!useNavigationRail) {
          NavigationBar {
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
              label = { Text(strings.tabHome, maxLines = 1, overflow = TextOverflow.Ellipsis) },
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
              label = { Text(strings.tabAutomate, maxLines = 1, overflow = TextOverflow.Ellipsis) },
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
              label = { Text(strings.tabLogs, maxLines = 1, overflow = TextOverflow.Ellipsis) },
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
              label = { Text(strings.tabContacts, maxLines = 1, overflow = TextOverflow.Ellipsis) },
              modifier = Modifier.testTag("nav_contacts"),
            )
            NavigationBarItem(
              selected = currentRoute == ROUTE_SETTINGS,
              onClick = { navigateToTab(ROUTE_SETTINGS) },
              icon = {
                Icon(
                  imageVector =
                    if (currentRoute == ROUTE_SETTINGS) Icons.Rounded.Settings
                    else Icons.Outlined.Settings,
                  contentDescription = strings.tabSettings,
                )
              },
              label = { Text(strings.tabSettings, maxLines = 1, overflow = TextOverflow.Ellipsis) },
              modifier = Modifier.testTag("nav_settings"),
            )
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
            if (automationMode == 1) {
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
            } else {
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
        }
      },
    ) { innerPadding ->
      Row(modifier = Modifier.fillMaxSize().padding(innerPadding)) {
        if (useNavigationRail) {
          NavigationRail(modifier = Modifier.fillMaxHeight()) {
            NavigationRailItem(
              selected = currentRoute == ROUTE_HOME,
              onClick = { navigateToTab(ROUTE_HOME) },
              icon = { Icon(Icons.Rounded.Home, contentDescription = strings.tabHome) },
              label = { Text(strings.tabHome) },
              modifier = Modifier.testTag("rail_home"),
            )
            NavigationRailItem(
              selected = currentRoute == ROUTE_AUTOMATE,
              onClick = { navigateToTab(ROUTE_AUTOMATE) },
              icon = { Icon(AppIcons.ScheduleSend, contentDescription = strings.tabAutomate) },
              label = { Text(strings.tabAutomate) },
              modifier = Modifier.testTag("rail_automate"),
            )
            NavigationRailItem(
              selected = currentRoute == ROUTE_LOGS,
              onClick = { navigateToTab(ROUTE_LOGS) },
              icon = { Icon(AppIcons.History, contentDescription = strings.tabLogs) },
              label = { Text(strings.tabLogs) },
              modifier = Modifier.testTag("rail_logs"),
            )
            NavigationRailItem(
              selected = currentRoute == ROUTE_CONTACTS,
              onClick = { navigateToTab(ROUTE_CONTACTS) },
              icon = { Icon(AppIcons.Group, contentDescription = strings.tabContacts) },
              label = { Text(strings.tabContacts) },
              modifier = Modifier.testTag("rail_contacts"),
            )
            NavigationRailItem(
              selected = currentRoute == ROUTE_SETTINGS,
              onClick = { navigateToTab(ROUTE_SETTINGS) },
              icon = { Icon(Icons.Rounded.Settings, contentDescription = strings.tabSettings) },
              label = { Text(strings.tabSettings) },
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
                onNavigateLogs = { navigateToTab(ROUTE_LOGS) },
                onNavigateContacts = { navigateToTab(ROUTE_CONTACTS) },
                onNavigateSettings = { navigateToTab(ROUTE_SETTINGS) },
                onNewSchedule = {
                  editingSchedule = null
                  preselectedRecipient = null
                  showScheduleSheet = true
                },
                onNewSmsRule = {
                  editingSmsRule = null
                  showSmsRuleSheet = true
                },
                onAddAccount = {
                  editingRecipient = null
                  showRecipientSheet = true
                },
                onSendScheduleNow = viewModel::sendNow,
                onForwardSmsNow = viewModel::forwardIncomingSmsManually,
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
                onToggleMonitorSim1 = viewModel::setMonitorSim1,
                onToggleMonitorSim2 = viewModel::setMonitorSim2,
                onToggleMonitorWhatsApp = viewModel::setMonitorWhatsApp,
                onToggleWebhookAutoRetry = viewModel::setWebhookAutoRetry,
                onRequestSimPermission = {
                  phoneStatePermissionLauncher.launch(Manifest.permission.READ_PHONE_STATE)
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
                  phoneStatePermissionLauncher.launch(Manifest.permission.READ_PHONE_STATE)
                },
                onOpenAppInfo = { WhatsAppLauncher.openAppInfoSettings(context) },
                onToggleAutoReturn = viewModel::setAutoReturnAfterSend,
                onToggleMonitorSim1 = viewModel::setMonitorSim1,
                onToggleMonitorSim2 = viewModel::setMonitorSim2,
                onToggleMonitorWhatsApp = viewModel::setMonitorWhatsApp,
                onToggleWebhookAutoRetry = viewModel::setWebhookAutoRetry,
                onSelectCountryCode = viewModel::setDefaultCountryCode,
                onSelectLanguage = viewModel::setLanguage,
              )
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
      onRequestSimPermission = {
        phoneStatePermissionLauncher.launch(Manifest.permission.READ_PHONE_STATE)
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
          channel,
          targetEmail,
          targetWebhookUrl,
          simSlotFilter,
          senderFilter,
          keywordFilter,
          includeSenderHeader,
          autoTapEnabled,
        ->
        val selectedRecipient =
          recipientId?.let { id -> uiState.recipients.firstOrNull { it.id == id } }
        val resolvedAppType =
          if (channel == ForwardChannel.WHATSAPP_BUSINESS) WhatsAppType.WHATSAPP_BUSINESS
          else appType
        val isTelegramHandleInput =
          channel == ForwardChannel.TELEGRAM && rawPhone.trim().startsWith("@")
        val resolvedTelegramHandle =
          if (isTelegramHandleInput) rawPhone.trim()
          else selectedRecipient?.telegramHandle.orEmpty()
        val resolvedTelegramPhone =
          when {
            channel != ForwardChannel.TELEGRAM -> ""
            isTelegramHandleInput -> ""
            else -> rawPhone.ifBlank { selectedRecipient?.phoneDigits.orEmpty() }
          }
        val resolvedMessengerTarget =
          if (channel == ForwardChannel.MESSENGER) {
            rawPhone.trim().ifBlank { selectedRecipient?.messengerTarget.orEmpty() }
          } else {
            ""
          }
        val primaryPhoneForRule =
          if (
            isTelegramHandleInput ||
              channel == ForwardChannel.EMAIL ||
              channel == ForwardChannel.MESSENGER ||
              channel == ForwardChannel.WEBHOOK
          ) {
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
          forwardToWhatsApp =
            channel == ForwardChannel.WHATSAPP || channel == ForwardChannel.WHATSAPP_BUSINESS,
          forwardViaSms = channel == ForwardChannel.SMS,
          forwardViaImo = channel == ForwardChannel.IMO,
          forwardViaTelegram = channel == ForwardChannel.TELEGRAM,
          forwardViaMessenger = channel == ForwardChannel.MESSENGER,
          forwardViaViber = channel == ForwardChannel.VIBER,
          forwardViaEmail = channel == ForwardChannel.EMAIL,
          forwardViaWebhook = channel == ForwardChannel.WEBHOOK,
          whatsAppPhone =
            if (
              channel == ForwardChannel.WHATSAPP || channel == ForwardChannel.WHATSAPP_BUSINESS
            ) {
              rawPhone
            } else {
              ""
            },
          smsPhone = if (channel == ForwardChannel.SMS) rawPhone else "",
          imoPhone = if (channel == ForwardChannel.IMO) rawPhone else "",
          telegramPhone = resolvedTelegramPhone,
          messengerTarget = resolvedMessengerTarget,
          viberPhone = if (channel == ForwardChannel.VIBER) rawPhone else "",
          targetEmail = if (channel == ForwardChannel.EMAIL) targetEmail else "",
          telegramHandle = resolvedTelegramHandle,
          targetWebhookUrl = if (channel == ForwardChannel.WEBHOOK) targetWebhookUrl else "",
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
              phoneStatePermissionLauncher.launch(Manifest.permission.READ_PHONE_STATE)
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
          channel,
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
          channel = channel,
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
        phoneStatePermissionLauncher.launch(Manifest.permission.READ_PHONE_STATE)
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
            phoneStatePermissionLauncher.launch(Manifest.permission.READ_PHONE_STATE)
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
}
