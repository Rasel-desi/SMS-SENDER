package com.example.ui.strings

import com.example.automation.SimSlotResolver
import com.example.data.AppLanguage
import com.example.data.ForwardChannel
import com.example.data.LogStatus
import com.example.data.RepeatMode
import com.example.data.ScheduleStatus
import com.example.data.SimSlotFilter
import com.example.data.SmsSendStatus
import com.example.data.WhatsAppType

sealed class AppStrings {
  abstract val appTitle: String
  abstract val subtitleTagline: String
  abstract val tabHome: String
  abstract val tabAutomate: String
  abstract val tabLogs: String
  abstract val tabContacts: String
  abstract val tabSettings: String
  abstract val tabSchedules: String
  abstract val tabSmsForward: String
  abstract val tabAccounts: String
  abstract val tabSetupAndLogs: String
  abstract val dashboardGreeting: String
  abstract val quickActionsTitle: String
  abstract val quickNavigationTitle: String
  abstract val recentIncomingSmsTitle: String
  abstract val upcomingSchedulesTitle: String
  abstract val viewAll: String
  abstract val incomingSmsCountLabel: String
  abstract val newScheduleShort: String
  abstract val newSmsRuleShort: String
  abstract val addAccountShort: String
  abstract val newAutoMessage: String
  abstract val newSmsRule: String
  abstract val addAccount: String
  abstract val activeRulesLabel: String
  abstract val sentCountLabel: String
  abstract val savedAccountsLabel: String
  abstract val autoSendReady: String
  abstract val autoSendNeedsSetup: String
  abstract val setupNow: String
  abstract val filterAll: String
  abstract val filterActive: String
  abstract val filterSent: String
  abstract val emptySchedulesTitle: String
  abstract val emptySchedulesBody: String
  abstract val emptySmsRulesTitle: String
  abstract val emptySmsRulesBody: String
  abstract val emptyAccountsTitle: String
  abstract val emptyAccountsBody: String
  abstract val emptyLogsTitle: String
  abstract val emptyLogsBody: String
  abstract val sendNow: String
  abstract val testForwardBtn: String
  abstract val edit: String
  abstract val delete: String
  abstract val scheduleForAccount: String
  abstract val recipientNameLabel: String
  abstract val mobileNumberLabel: String
  abstract val phoneNumberLabel: String
  abstract val phoneHint: String
  abstract val countryCodeLabel: String
  abstract val whatsAppAppLabel: String
  abstract val whatsAppPersonal: String
  abstract val whatsAppBusiness: String
  abstract val deliveryMediumLabel: String
  abstract val channelWhatsApp: String
  abstract val channelWaBusiness: String
  abstract val channelSms: String
  abstract val channelImo: String
  abstract val channelTelegram: String
  abstract val channelMessenger: String
  abstract val channelViber: String
  abstract val channelEmail: String
  abstract val channelWebhook: String
  abstract val whatsAppPhoneLabel: String
  abstract val smsPhoneLabel: String
  abstract val imoPhoneLabel: String
  abstract val telegramPhoneLabel: String
  abstract val messengerTargetLabel: String
  abstract val messengerTargetHint: String
  abstract val viberPhoneLabel: String
  abstract val targetEmailLabel: String
  abstract val targetEmailHint: String
  abstract val targetWebhookLabel: String
  abstract val targetWebhookHint: String
  abstract val telegramHandleLabel: String
  abstract val telegramHandleHint: String
  abstract val channelInstalledLabel: String
  abstract val channelNotInstalledLabel: String
  abstract val channelReadyLabel: String
  abstract val noteLabel: String
  abstract val pickFromContacts: String
  abstract val saveAccount: String
  abstract val cancel: String
  abstract val saveSchedule: String
  abstract val saveRule: String
  abstract val createScheduleTitle: String
  abstract val editScheduleTitle: String
  abstract val createSmsRuleTitle: String
  abstract val editSmsRuleTitle: String
  abstract val ruleNameLabel: String
  abstract val ruleNameHint: String
  abstract val selectAccountLabel: String
  abstract val orEnterNumber: String
  abstract val messageContentLabel: String
  abstract val messagePlaceholder: String
  abstract val scheduleDateTimeLabel: String
  abstract val pickDate: String
  abstract val pickTime: String
  abstract val quickPresetsLabel: String
  abstract val presetIn1Min: String
  abstract val presetIn15Min: String
  abstract val presetIn1Hour: String
  abstract val presetTomorrow9Am: String
  abstract val repeatLabel: String
  abstract val autoTapTitle: String
  abstract val autoTapDesc: String
  abstract val forwardChannelsLabel: String
  abstract val forwardToWhatsAppLabel: String
  abstract val forwardViaSmsLabel: String
  abstract val forwardViaSmsDesc: String
  abstract val senderFilterLabel: String
  abstract val senderFilterHint: String
  abstract val keywordFilterLabel: String
  abstract val keywordFilterHint: String
  abstract val includeSenderHeaderTitle: String
  abstract val includeSenderHeaderDesc: String
  abstract val allIncomingSmsBadge: String
  abstract val forwardedCountFormat: String
  abstract val smsPermissionActive: String
  abstract val smsPermissionMissing: String
  abstract val grantSmsPermissionBtn: String
  abstract val smsReceiveTitle: String
  abstract val smsReceiveGrantedDesc: String
  abstract val smsReceiveDeniedDesc: String
  abstract val setupChecklistTitle: String
  abstract val accessibilityTitle: String
  abstract val accessibilityEnabledDesc: String
  abstract val accessibilityDisabledDesc: String
  abstract val enableAccessibilityBtn: String
  abstract val exactAlarmTitle: String
  abstract val exactAlarmGrantedDesc: String
  abstract val exactAlarmDeniedDesc: String
  abstract val allowExactAlarmBtn: String
  abstract val notificationsTitle: String
  abstract val notificationsGrantedDesc: String
  abstract val notificationsDeniedDesc: String
  abstract val allowNotificationsBtn: String
  abstract val whatsAppInstallTitle: String
  abstract val whatsAppInstalledDesc: String
  abstract val whatsAppMissingDesc: String
  abstract val autoReturnTitle: String
  abstract val autoReturnDesc: String
  abstract val languageTitle: String
  abstract val logsSectionTitle: String
  abstract val clearLogsBtn: String
  abstract val disclosureTitle: String
  abstract val disclosureBody: String
  abstract val disclosureAgree: String
  abstract val disclosureLater: String
  abstract val validationMissingNameOrPhone: String
  abstract val validationMissingEmail: String
  abstract val validationMissingWebhook: String
  abstract val validationMissingMessage: String
  abstract val validationMissingChannel: String
  abstract val validationMissingChannelTargetFormat: String
  abstract val whatsAppNotFoundToast: String
  abstract val channelNotFoundFormat: String
  abstract val messageTriggeredToast: String
  abstract val smsTestTriggeredToast: String
  abstract val webhookSendSuccessToast: String
  abstract val webhookSendFailedToastFormat: String
  abstract val smsPermissionGrantedToast: String
  abstract val smsPermissionDeniedToast: String
  abstract val smsTabInbox: String
  abstract val smsTabRules: String
  abstract val refreshInboxBtn: String
  abstract val emptyIncomingSmsTitle: String
  abstract val emptyIncomingSmsBody: String
  abstract val forwardSmsNowBtn: String
  abstract val resendSmsBtn: String
  abstract val noActiveRuleToast: String
  abstract val logsFilterSuccess: String
  abstract val logsFilterFailed: String
  abstract val totalLogsLabel: String
  abstract val settingsTitle: String
  abstract val installedAppsSectionTitle: String
  abstract val preferencesSectionTitle: String
  abstract val searchContactsHint: String
  abstract val contactsCountFormat: String
  abstract val contactPlatformLabel: String
  abstract val allPlatformsFilter: String
  abstract val editAccountTitle: String
  abstract val noMatchingContactsTitle: String
  abstract val noMatchingContactsBody: String
  abstract val clearFiltersBtn: String
  abstract val openSettingsBtn: String
  abstract val deliveryDateLabel: String
  abstract val deliveryTimeLabel: String
  abstract val logsTotalLabel: String
  abstract val logsDeliveredLabel: String
  abstract val logsSearchHint: String
  abstract val deliveryStatusDetailLabel: String
  abstract val retryBtn: String
  abstract val retryingMessageToast: String
  abstract val filterRulesScreenTitle: String
  abstract val filterRulesShort: String
  abstract val filterRulesSubtitle: String
  abstract val filterRulesSearchHint: String
  abstract val filterModeAll: String
  abstract val filterModeActive: String
  abstract val filterModeStrict: String
  abstract val ruleConditionSenderLabel: String
  abstract val ruleConditionKeywordLabel: String
  abstract val ruleConditionAnySender: String
  abstract val ruleConditionAnyKeyword: String
  abstract val ruleActionForwardLabel: String
  abstract val ruleSimulatorTitle: String
  abstract val ruleSimulatorDesc: String
  abstract val sampleSenderLabel: String
  abstract val sampleSenderHint: String
  abstract val sampleBodyLabel: String
  abstract val sampleBodyHint: String
  abstract val simulatorMatchedFormat: String
  abstract val simulatorNoMatch: String
  abstract val addSenderTokenHint: String
  abstract val addKeywordTokenHint: String
  abstract val addTokenBtn: String
  abstract val strictFilterCountLabel: String
  abstract val openFilterRulesBtn: String
  abstract val noMatchingRulesTitle: String
  abstract val noMatchingRulesBody: String
  abstract val quickTestSendFab: String
  abstract val quickTestSendTitle: String
  abstract val quickTestSendSubtitle: String
  abstract val quickTestDefaultMessage: String
  abstract val sendTestMessageBtn: String
  abstract val noContactsForTestTitle: String
  abstract val noContactsForTestBody: String
  abstract val simSlotLabel: String
  abstract val simSlotAll: String
  abstract val simSlot1: String
  abstract val simSlot2: String
  abstract val simSlotConditionLabel: String
  abstract val simSlotRouteSummaryAll: String
  abstract val simSlotRouteSummary1: String
  abstract val simSlotRouteSummary2: String
  abstract val dualSimPermissionHint: String
  abstract val grantDualSimPermissionBtn: String
  abstract val sampleSimLabel: String
  abstract val simPermissionTitle: String
  abstract val simPermissionGrantedDesc: String
  abstract val simPermissionDeniedDesc: String
  abstract val simMonitoringSectionTitle: String
  abstract val simMonitoringSubtitle: String
  abstract val monitorSim1Title: String
  abstract val monitorSim1EnabledDesc: String
  abstract val monitorSim1DisabledDesc: String
  abstract val monitorSim2Title: String
  abstract val monitorSim2EnabledDesc: String
  abstract val monitorSim2DisabledDesc: String
  abstract val simMonitoringAllPausedHint: String
  abstract val contactsSubTabContacts: String
  abstract val contactsSubTabGroups: String
  abstract val createGroupBtn: String
  abstract val createGroupTitle: String
  abstract val editGroupTitle: String
  abstract val groupNameLabel: String
  abstract val groupNameHint: String
  abstract val groupDescriptionLabel: String
  abstract val groupMembersLabel: String
  abstract val saveGroupBtn: String
  abstract val assignGroupsLabel: String
  abstract val allGroupsFilter: String
  abstract val emptyGroupsTitle: String
  abstract val emptyGroupsBody: String
  abstract val groupMembersCountFormat: String
  abstract val sendToGroupBtn: String
  abstract val sendToGroupTitle: String
  abstract val sendToGroupSubtitleFormat: String
  abstract val groupChannelModePreferred: String
  abstract val groupMessageSentToastFormat: String
  abstract val validationMissingGroupName: String
  abstract val validationMissingGroupTarget: String
  abstract val targetModeSingleLabel: String
  abstract val targetModeGroupLabel: String
  abstract val selectGroupLabel: String
  abstract val groupTargetBadgeFormat: String
  abstract val noContactsForGroupHint: String
  abstract val groupForwardEmptyMembersError: String
  abstract val confirmOk: String
  abstract val deleteConfirmTitle: String
  abstract val deleteItemConfirmBodyFormat: String
  abstract val clearAllConfirmTitle: String
  abstract val clearLogsConfirmBody: String
  abstract val clearInboxBtn: String
  abstract val clearInboxConfirmBody: String
  abstract val copyBtn: String
  abstract val copiedToClipboardToast: String
  abstract val searchIncomingSmsHint: String
  abstract val selectAllBtn: String
  abstract val clearSelectionBtn: String
  abstract val defaultCountryCodeTitle: String
  abstract val defaultCountryCodeDesc: String
  abstract val setupProgressFormat: String
  abstract val setupAllReadyBadge: String
  abstract val groupRuleEmptyMembersWarning: String
  abstract val groupChannelReadyFormat: String
  abstract val groupSendResultToastFormat: String
  abstract val groupSendResultWithFailedToastFormat: String
  abstract val quickTemplatesLabel: String
  abstract val openAppInfoBtn: String
  abstract val restrictedSettingsTitle: String
  abstract val restrictedSettingsGuide: String
  abstract val scheduleActionModeLabel: String
  abstract val scheduleModeWriteMessage: String
  abstract val scheduleModeForwardSms: String
  abstract val forwardIncomingSimTitle: String
  abstract val forwardIncomingSim1Desc: String
  abstract val forwardIncomingSim2Desc: String
  abstract val validationSelectAtLeastOneSim: String
  abstract val saveIncomingForwardBtn: String
  abstract val incomingForwardRuleSavedToast: String
  abstract val incomingSourceWhatsApp: String
  abstract val incomingSourceWaBusiness: String
  abstract val notificationListenerTitle: String
  abstract val notificationListenerGrantedDesc: String
  abstract val notificationListenerDeniedDesc: String
  abstract val grantNotificationListenerBtn: String
  abstract val monitorWhatsAppTitle: String
  abstract val monitorWhatsAppEnabledDesc: String
  abstract val monitorWhatsAppDisabledDesc: String
  abstract val forwardSourceSimSms: String
  abstract val forwardSourceWhatsApp: String
  abstract val whatsAppForwardRouteSummary: String
  abstract val whatsAppPermissionHint: String
  abstract val webhookAutoRetryTitle: String
  abstract val webhookAutoRetryEnabledDesc: String
  abstract val webhookAutoRetryDisabledDesc: String
  abstract val webhookPendingRetriesFormat: String
  abstract val retryNowBtn: String
  abstract val clearQueueBtn: String
  abstract val webhookRetryNonePendingToast: String
  abstract val webhookApiConfigTitle: String
  abstract val webhookApiConfigSubtitle: String
  abstract val webhookApiConfigBtn: String
  abstract val webhookApiConfiguredBadge: String
  abstract val webhookAuthHeaderLabel: String
  abstract val webhookSecretTokenLabel: String
  abstract val webhookSecretTokenHint: String
  abstract val webhookCustomHeadersLabel: String
  abstract val webhookCustomHeadersHint: String
  abstract val webhookJsonTemplateLabel: String
  abstract val webhookJsonTemplateHint: String
  abstract val webhookPresetDefault: String
  abstract val webhookPresetExtensionOtp: String
  abstract val webhookPresetSimpleText: String
  abstract val webhookInsertPlaceholderLabel: String
  abstract val webhookJsonPreviewLabel: String
  abstract val webhookJsonValidLabel: String
  abstract val webhookJsonInvalidError: String
  abstract val webhookSaveConfigBtn: String
  abstract val webhookResetConfigBtn: String
  abstract val webhookConfigSavedToast: String
  abstract val statusOnShort: String
  abstract val statusOffShort: String
  abstract val dashStatusAutoSendLabel: String
  abstract val dashStatusSmsLabel: String
  abstract val dashStatusWhatsAppLabel: String
  abstract val dashStatusAutoSendDesc: String
  abstract val dashStatusSmsDesc: String
  abstract val dashStatusWhatsAppDesc: String
  abstract val dashReadinessSummaryFormat: String
  abstract val dashExtensionBannerTitle: String
  abstract val dashExtensionBannerSubtitle: String
  abstract val dashExtensionCountFormat: String
  abstract val newProfileShort: String
  abstract val tabExtensionProfiles: String
  abstract val extDefaultServerUrlLabel: String
  abstract val extDefaultServerUrlHint: String
  abstract val extSaveServerUrlBtn: String
  abstract val extServerUrlSavedToast: String
  abstract val extNewProfileBtn: String
  abstract val extCreateProfileTitle: String
  abstract val extEditProfileTitle: String
  abstract val extProfileNameLabel: String
  abstract val extProfileNameHint: String
  abstract val extPairingCodeLabel: String
  abstract val extPairingCodeHint: String
  abstract val extProfileWebhookOptionalLabel: String
  abstract val extProfileWebhookOptionalHint: String
  abstract val extOnlyOtpTitle: String
  abstract val extOnlyOtpDesc: String
  abstract val extOnlyOtpBadge: String
  abstract val extKeywordFilterLabel: String
  abstract val extKeywordFilterHint: String
  abstract val extSaveProfileBtn: String
  abstract val extTestOtpBtn: String
  abstract val extTestOtpSentToastFormat: String
  abstract val extTestOtpMissingUrlToast: String
  abstract val extEmptyProfilesTitle: String
  abstract val extEmptyProfilesBody: String
  abstract val extValidationMissingNameOrCode: String
  abstract val extSearchHint: String
  abstract val extRouteTesterTitle: String
  abstract val extRouteTesterDesc: String
  abstract val extRouteTesterMatchedFormat: String
  abstract val extRouteTesterNoMatch: String
  abstract val extUsingDefaultUrlBadge: String
  abstract val extOpenSettingsBtn: String
  abstract val extReceiveLinkLabel: String
  abstract val extReceiveLinkHint: String
  abstract val extReceiveLinkSupporting: String
  abstract val extProfileNameOptionalLabel: String
  abstract val extValidationMissingCode: String
  abstract val extValidationMissingUrl: String
  abstract val extQuickSetupTip: String
  abstract val appUpdateSectionTitle: String
  abstract val appUpdateSubtitle: String
  abstract val currentVersionLabel: String
  abstract val checkUpdateBtn: String
  abstract val checkingUpdateLabel: String
  abstract val updateUpToDateLabel: String
  abstract val updateAvailableBadge: String
  abstract val updateAvailableTitleFormat: String
  abstract val updateNowBtn: String
  abstract val updateReleaseNotesLabel: String
  abstract val updateConfigureUrlBtn: String
  abstract val updateAutoCheckTitle: String
  abstract val updateAutoCheckDesc: String
  abstract val updateUrlDialogTitle: String
  abstract val updateUrlDialogDesc: String
  abstract val updateUrlInputLabel: String
  abstract val updateUrlInputHint: String
  abstract val updateSampleJsonLabel: String
  abstract val updateCopySampleJsonBtn: String
  abstract val updateSaveUrlBtn: String
  abstract val updateUrlSavedToast: String
  abstract val updateNotConfiguredTitle: String
  abstract val updateNotConfiguredDesc: String
  abstract val updateNotConfiguredToast: String
  abstract val updateNoInternetError: String
  abstract val updateUpToDateToast: String
  abstract val updateFoundToastFormat: String
  abstract val updateCheckFailedToastFormat: String
  abstract val updateOpenLinkFailedToast: String
  abstract val updateMandatoryBadge: String
  abstract val dashUpdateBannerTitleFormat: String
  abstract val dashUpdateBannerSubtitle: String
  abstract val developerSectionTitle: String
  abstract val developerNameLabel: String
  abstract val developerRoleLabel: String
  abstract val developerEmailLabel: String
  abstract val developerPhoneLabel: String
  abstract val developerWebsiteLabel: String
  abstract val developerPackageLabel: String
  abstract val developerEditBtn: String
  abstract val developerEditDialogTitle: String
  abstract val developerSaveBtn: String
  abstract val developerEmailActionBtn: String
  abstract val developerCallActionBtn: String
  abstract val developerWebsiteActionBtn: String
  abstract val developerInfoSavedToast: String
  abstract val developerActionUnavailableToast: String
  abstract val themeSwitchToDarkDesc: String
  abstract val themeSwitchToLightDesc: String
  abstract val developedByLabel: String
  abstract val demoTestTitle: String
  abstract val demoTestSubtitle: String
  abstract val demoTestShortBtn: String
  abstract val demoTestRunBtn: String
  abstract val demoTestPresetBkash: String
  abstract val demoTestPresetExtension: String
  abstract val demoTestPresetGeneral: String
  abstract val demoTestResultSummaryFormat: String
  abstract val demoTestTriggerNotifBtn: String
  abstract val demoTestOpenQuickSendBtn: String
  abstract val demoTestNotifSentToast: String
  abstract val demoTestCompletedToastFormat: String
  abstract val demoTestExtractedOtpLabel: String
  abstract val demoTestNoOtpLabel: String
  abstract val demoTestLogNotice: String
  abstract val authWelcomeTitle: String
  abstract val authWelcomeSubtitle: String
  abstract val authFeatureRules: String
  abstract val authFeatureOtpProfiles: String
  abstract val authFeaturePrivate: String
  abstract val authSignInGoogleBtn: String
  abstract val authSigningInLabel: String
  abstract val authCancelledMsg: String
  abstract val authCloudAutoSyncNote: String
  abstract val cloudSyncSectionTitle: String
  abstract val cloudSyncSubtitle: String
  abstract val cloudConnectedBadge: String
  abstract val cloudConnectingBadge: String
  abstract val cloudRulesCountLabel: String
  abstract val cloudProfilesCountLabel: String
  abstract val cloudContactsCountLabel: String
  abstract val cloudBackupBtn: String
  abstract val cloudRestoreBtn: String
  abstract val cloudSignOutBtn: String
  abstract val cloudSyncingLabel: String
  abstract val cloudBackupSuccessFormat: String
  abstract val cloudRestoreSuccessFormat: String
  abstract val cloudRestoreEmptyMsg: String
  abstract val cloudSyncErrorFormat: String
  abstract val updateHiddenDefaultActiveLabel: String
  abstract val dashQuickSendCardTitle: String
  abstract val dashQuickSendCardSubtitle: String
  abstract val dashQuickSendOpenBtn: String
  abstract val drawerMenuContentDesc: String
  abstract val drawerSectionMain: String
  abstract val drawerSectionTools: String
  abstract val drawerSectionApp: String
  abstract val drawerItemDashboard: String
  abstract val drawerItemIncomingSms: String
  abstract val drawerItemForwardRules: String
  abstract val drawerItemSchedules: String
  abstract val drawerItemOtpRouter: String
  abstract val drawerItemContacts: String
  abstract val drawerItemGroups: String
  abstract val drawerItemLogs: String
  abstract val drawerItemWebhooks: String
  abstract val drawerItemQuickSend: String
  abstract val drawerItemDemoTest: String
  abstract val drawerItemAppUpdate: String
  abstract val drawerItemSettings: String
  abstract val drawerItemDeveloper: String
  abstract val drawerAccountSignedInBadge: String
  abstract val drawerSystemReadyFormat: String
  abstract val drawerQuickThemeLight: String
  abstract val drawerQuickThemeDark: String
  abstract val inAppUpdateTitle: String
  abstract val inAppUpdateNoUninstallBadge: String
  abstract val inAppUpdateNoUninstallNote: String
  abstract val inAppUpdatePlayAvailableTitle: String
  abstract val inAppUpdatePlayAvailableDescFormat: String
  abstract val inAppUpdatePlayDownloadingFormat: String
  abstract val inAppUpdatePlayReadyTitle: String
  abstract val inAppUpdatePlayReadyDesc: String
  abstract val inAppUpdateStartPlayBtn: String
  abstract val inAppUpdateRestartInstallBtn: String
  abstract val inAppUpdateInstallingLabel: String
  abstract val inAppUpdateOpenCenterBtn: String
  abstract val inAppUpdateCancelledToast: String
  abstract val inAppUpdateFailedToast: String
  abstract val authOrDemoDivider: String
  abstract val authDemoEmailLabel: String
  abstract val authDemoEmailHint: String
  abstract val authDemoQuickFillBtn: String
  abstract val authDemoSignInBtn: String
  abstract val authDemoHelperNote: String
  abstract val authDemoInvalidEmailError: String
  abstract val demoModeTitle: String
  abstract val demoModeBadge: String
  abstract val demoModeSubtitle: String
  abstract val demoUpgradeGoogleBtn: String
  abstract val webhookScreenTitle: String
  abstract val webhookScreenSubtitle: String
  abstract val webhookOpenSettingsBtn: String
  abstract val webhookEndpointsSectionTitle: String
  abstract val webhookEndpointsCountFormat: String
  abstract val webhookAddEndpointBtn: String
  abstract val webhookEditEndpointTitle: String
  abstract val webhookNewEndpointTitle: String
  abstract val webhookEmptyTitle: String
  abstract val webhookEmptySubtitle: String
  abstract val webhookEndpointNameLabel: String
  abstract val webhookEndpointNameHint: String
  abstract val webhookEndpointUrlLabel: String
  abstract val webhookEndpointUrlHint: String
  abstract val webhookHttpsWarningText: String
  abstract val webhookInvalidUrlError: String
  abstract val webhookUseGlobalHeadersTitle: String
  abstract val webhookUseGlobalHeadersDesc: String
  abstract val webhookEndpointHeadersTitle: String
  abstract val webhookGlobalHeadersTitle: String
  abstract val webhookGlobalHeadersSubtitle: String
  abstract val webhookHeaderNameLabel: String
  abstract val webhookHeaderValueLabel: String
  abstract val webhookAddHeaderBtn: String
  abstract val webhookInvalidHeaderNameError: String
  abstract val webhookEmptyHeadersHint: String
  abstract val webhookHeadersCountFormat: String
  abstract val webhookTestPostBtn: String
  abstract val webhookTestingLabel: String
  abstract val webhookTestSuccessFormat: String
  abstract val webhookTestFailedFormat: String
  abstract val webhookLastHttpBadgeFormat: String
  abstract val webhookDeliveredCountFormat: String
  abstract val webhookEndpointSavedToast: String
  abstract val webhookEndpointDeletedToast: String
  abstract val webhookDeleteEndpointTitle: String
  abstract val webhookDeleteEndpointMessageFormat: String
  abstract val webhookFiltersOptionalTitle: String
  abstract val webhookOverrideJsonTitle: String
  abstract val webhookOverrideJsonHint: String
  abstract val webhookRetrySectionTitle: String
  abstract val webhookRetryNowBtn: String
  abstract val webhookClearQueueBtn: String
  abstract val webhookBackContentDesc: String
  abstract val webhookMethodPostBadge: String
  abstract val webhookGlobalHeadersIncludedBadge: String
  abstract val webhookEndpointOnlyHeadersBadge: String
  abstract val webhookPairingSectionTitle: String
  abstract val webhookPairingSectionSubtitle: String
  abstract val webhookPairingEnableTitle: String
  abstract val webhookPairingEnableDesc: String
  abstract val webhookPairingNumberLabel: String
  abstract val webhookPairingNumberHint: String
  abstract val webhookPairingGenerateBtn: String
  abstract val webhookPairingSaveBtn: String
  abstract val webhookPairingActiveBadgeFormat: String
  abstract val webhookPairingOffBadge: String
  abstract val webhookPairingInvalidError: String
  abstract val webhookPairingSavedToastFormat: String
  abstract val webhookPairingDisabledToast: String
  abstract val webhookPairingHelperNote: String
  abstract val webhookEndpointPairingTitle: String
  abstract val webhookEndpointPairingDesc: String
  abstract val webhookEndpointPairingFallbackHintFormat: String
  abstract val webhookOnlyOtpTitle: String
  abstract val webhookOnlyOtpDesc: String
  abstract val webhookOnlyOtpBadge: String
  abstract val authTabLogin: String
  abstract val authTabRegister: String
  abstract val authTabRecover: String
  abstract val authEmailLabel: String
  abstract val authEmailHint: String
  abstract val authPasswordLabel: String
  abstract val authPasswordHint: String
  abstract val authConfirmPasswordLabel: String
  abstract val authNewPasswordLabel: String
  abstract val authFullNameLabel: String
  abstract val authFullNameHint: String
  abstract val authShowPasswordDesc: String
  abstract val authHidePasswordDesc: String
  abstract val authLoginBtn: String
  abstract val authCreateAccountBtn: String
  abstract val authForgotPasswordBtn: String
  abstract val authNoAccountPrompt: String
  abstract val authRegisterNowBtn: String
  abstract val authHaveAccountPrompt: String
  abstract val authBackToLoginBtn: String
  abstract val authSecurityQuestionLabel: String
  abstract val authSecurityQuestion0: String
  abstract val authSecurityQuestion1: String
  abstract val authSecurityQuestion2: String
  abstract val authSecurityQuestion3: String
  abstract val authRecoveryAnswerLabel: String
  abstract val authRecoveryAnswerHint: String
  abstract val authRecoveryHelperNote: String
  abstract val authFindAccountBtn: String
  abstract val authResetPasswordBtn: String
  abstract val authChangeEmailBtn: String
  abstract val authOrOtherOptionsDivider: String
  abstract val authDemoSectionToggle: String
  abstract val authPasswordStrengthWeak: String
  abstract val authPasswordStrengthFair: String
  abstract val authPasswordStrengthGood: String
  abstract val authPasswordStrengthStrong: String
  abstract val authErrInvalidEmail: String
  abstract val authErrEmptyName: String
  abstract val authErrWeakPassword: String
  abstract val authErrPasswordMismatch: String
  abstract val authErrEmptyRecoveryAnswer: String
  abstract val authErrAccountExists: String
  abstract val authErrAccountNotFound: String
  abstract val authErrWrongPasswordFormat: String
  abstract val authErrWrongRecoveryFormat: String
  abstract val authErrAccountLockedFormat: String
  abstract val authPasswordResetSuccessMsg: String
  abstract val authRegisterSuccessMsg: String
  abstract val emailAccountBadge: String
  abstract val emailAccountTitle: String
  abstract val emailAccountSubtitle: String
  abstract val selectOneOrMoreChannelsHint: String
  abstract val selectedChannelsCountFormat: String
  abstract val validationSelectAtLeastOneChannel: String
  abstract val multiChannelDispatchSummaryToastFormat: String
  abstract val waBgSavedToast: String
  abstract val waBgInvalidTestPhoneToast: String
  abstract val waBgSendSuccessToast: String
  abstract val waBgSendFailedToastFormat: String
  abstract val waBgActiveBannerTitle: String
  abstract val waBgActiveBannerDesc: String
  abstract val waBgInactiveBannerTitle: String
  abstract val waBgInactiveBannerDesc: String
  abstract val waBgConfigureBtn: String
  abstract val waBgCardTitle: String
  abstract val waBgCardSubtitle: String
  abstract val waBgEnableSwitchTitle: String
  abstract val waBgEnableSwitchDesc: String
  abstract val waBgProviderLabel: String
  abstract val waBgProviderMetaCloud: String
  abstract val waBgProviderCustomGateway: String
  abstract val waBgPhoneNumberIdLabel: String
  abstract val waBgPhoneNumberIdHint: String
  abstract val waBgAccessTokenLabel: String
  abstract val waBgAccessTokenHint: String
  abstract val waBgApiVersionLabel: String
  abstract val waBgGatewayUrlLabel: String
  abstract val waBgGatewayUrlHint: String
  abstract val waBgAuthHeaderLabel: String
  abstract val waBgSaveConfigBtn: String
  abstract val waBgStatusReady: String
  abstract val waBgStatusNeedsSetup: String
  abstract val waBgStatusOff: String
  abstract val waBgTestSectionTitle: String
  abstract val waBgTestPhoneLabel: String
  abstract val waBgTestMessageLabel: String
  abstract val waBgTestSendBtn: String
  abstract val waBgTestSending: String
  abstract val waBgStatusAccepted: String
  abstract val waBgStatusFailed: String
  abstract val waBgSetupGuideNote: String
  abstract val waBgBadgeShort: String
  abstract val webhookReceiverPairingLabel: String
  abstract val webhookReceiverPairingHint: String
  abstract val webhookReceiverPairingHelper: String
  abstract val webhookJsonPreviewHiddenHint: String
  abstract val webhookJsonInfoShowDesc: String
  abstract val webhookJsonInfoHideDesc: String
  abstract val dashWelcomeAccountFormat: String
  abstract val simNumberUnavailableLabel: String

  fun securityQuestionByIndex(index: Int): String =
    when (index) {
      1 -> authSecurityQuestion1
      2 -> authSecurityQuestion2
      3 -> authSecurityQuestion3
      else -> authSecurityQuestion0
    }

  fun repeatLabel(mode: RepeatMode): String =
    when (mode) {
      RepeatMode.ONCE -> if (isBengali) "একবার" else "Once"
      RepeatMode.HOURLY -> if (isBengali) "প্রতি ঘণ্টায়" else "Hourly"
      RepeatMode.DAILY -> if (isBengali) "প্রতিদিন" else "Daily"
      RepeatMode.WEEKLY -> if (isBengali) "প্রতি সপ্তাহে" else "Weekly"
    }

  fun statusLabel(status: ScheduleStatus): String =
    when (status) {
      ScheduleStatus.PENDING -> if (isBengali) "অপেক্ষমান" else "Pending"
      ScheduleStatus.SENT -> if (isBengali) "পাঠানো হয়েছে" else "Sent"
      ScheduleStatus.FAILED -> if (isBengali) "ব্যর্থ" else "Failed"
      ScheduleStatus.PAUSED -> if (isBengali) "বিরতি" else "Paused"
    }

  fun logStatusLabel(status: LogStatus): String =
    when (status) {
      LogStatus.AUTO_SENT -> if (isBengali) "অটো পাঠানো হয়েছে" else "Auto-Sent"
      LogStatus.WHATSAPP_API_SENT ->
        if (isBengali) "ব্যাকগ্রাউন্ড WhatsApp-এ গেছে" else "Background WhatsApp Sent"
      LogStatus.OPENED_CHAT -> if (isBengali) "চ্যাট খোলা হয়েছে" else "Chat Opened"
      LogStatus.TRIGGERED -> if (isBengali) "নোটিফিকেশন পাঠানো" else "Alert Posted"
      LogStatus.SMS_FORWARDED -> if (isBengali) "SMS ফরওয়ার্ড হয়েছে" else "SMS Forwarded"
      LogStatus.SMS_SENT -> if (isBengali) "SMS পাঠানো হয়েছে" else "SMS Sent"
      LogStatus.CHANNEL_SENT -> if (isBengali) "মাধ্যমে খোলা/পাঠানো" else "Channel Opened"
      LogStatus.WEBHOOK_SENT ->
        if (isBengali) "ওয়েব লিংকে পাঠানো হয়েছে" else "Sent to Web Link"
      LogStatus.FAILED -> if (isBengali) "ব্যর্থ" else "Failed"
    }

  fun whatsAppLabel(type: WhatsAppType): String =
    when (type) {
      WhatsAppType.WHATSAPP -> whatsAppPersonal
      WhatsAppType.WHATSAPP_BUSINESS -> whatsAppBusiness
    }

  fun forwardChannelLabel(channel: ForwardChannel): String =
    when (channel) {
      ForwardChannel.WHATSAPP -> channelWhatsApp
      ForwardChannel.WHATSAPP_BUSINESS -> channelWaBusiness
      ForwardChannel.SMS -> channelSms
      ForwardChannel.IMO -> channelImo
      ForwardChannel.TELEGRAM -> channelTelegram
      ForwardChannel.MESSENGER -> channelMessenger
      ForwardChannel.VIBER -> channelViber
      ForwardChannel.EMAIL -> channelEmail
      ForwardChannel.WEBHOOK -> channelWebhook
    }

  fun phoneFieldLabel(channel: ForwardChannel): String =
    when (channel) {
      ForwardChannel.WHATSAPP,
      ForwardChannel.WHATSAPP_BUSINESS -> whatsAppPhoneLabel
      ForwardChannel.SMS -> smsPhoneLabel
      ForwardChannel.IMO -> imoPhoneLabel
      ForwardChannel.TELEGRAM -> telegramPhoneLabel
      ForwardChannel.MESSENGER -> messengerTargetLabel
      ForwardChannel.VIBER -> viberPhoneLabel
      ForwardChannel.EMAIL -> targetEmailLabel
      ForwardChannel.WEBHOOK -> targetWebhookLabel
    }

  fun smsStatusLabel(status: SmsSendStatus): String =
    when (status) {
      SmsSendStatus.PENDING -> if (isBengali) "পাঠানো হচ্ছে..." else "Sending..."
      SmsSendStatus.SENT_WHATSAPP ->
        if (isBengali) "WhatsApp-এ পাঠানো হয়েছে" else "Sent to WhatsApp"
      SmsSendStatus.OPENED_WHATSAPP ->
        if (isBengali) "WhatsApp খোলা হয়েছে" else "WhatsApp Opened"
      SmsSendStatus.SENT_SMS -> if (isBengali) "SMS-এ পাঠানো হয়েছে" else "Sent via SMS"
      SmsSendStatus.SENT_WEBHOOK ->
        if (isBengali) "ওয়েব লিংকে পাঠানো হয়েছে" else "Sent to Web Link"
      SmsSendStatus.SENT_BOTH ->
        if (isBengali) "একাধিক মাধ্যমে পাঠানো হয়েছে" else "Sent to Multiple Channels"
      SmsSendStatus.OPENED_APP ->
        if (isBengali) "অ্যাপ/মাধ্যমে খোলা হয়েছে" else "Opened in App"
      SmsSendStatus.SENT_AUTO ->
        if (isBengali) "অটোমেটিক পাঠানো হয়েছে" else "Auto-Sent"
      SmsSendStatus.NO_MATCHING_RULE ->
        if (isBengali) "পাঠানো হয়নি (সেটিংস মেলেনি)" else "Not Sent (No Setting Match)"
      SmsSendStatus.NOT_SENT -> if (isBengali) "পাঠানো হয়নি" else "Not Sent"
      SmsSendStatus.FAILED -> if (isBengali) "পাঠানো ব্যর্থ হয়েছে" else "Send Failed"
    }

  fun simSlotFilterLabel(filter: SimSlotFilter): String =
    when (filter) {
      SimSlotFilter.ALL -> simSlotAll
      SimSlotFilter.SIM_1 -> simSlot1
      SimSlotFilter.SIM_2 -> simSlot2
      SimSlotFilter.WHATSAPP -> incomingSourceWhatsApp
    }

  fun incomingSimBadge(simSlotIndex: Int): String? =
    when (simSlotIndex) {
      1 -> simSlot1
      2 -> simSlot2
      SimSlotResolver.SOURCE_WHATSAPP -> incomingSourceWhatsApp
      SimSlotResolver.SOURCE_WHATSAPP_BUSINESS -> incomingSourceWaBusiness
      else -> null
    }

  private val isBengali: Boolean
    get() = tabHome == "হোম"

  object Bengali : AppStrings() {
    override val appTitle = "Sms Sender"
    override val subtitleTagline = "স্বয়ংক্রিয় মেসেজ ও SMS ফরওয়ার্ডার"
    override val tabHome = "হোম"
    override val tabAutomate = "অটো"
    override val tabLogs = "লগ"
    override val tabContacts = "কনট্যাক্ট"
    override val tabSettings = "সেটিংস"
    override val tabSchedules = "শিডিউল"
    override val tabSmsForward = "SMS"
    override val tabAccounts = "অ্যাকাউন্ট"
    override val tabSetupAndLogs = "সেটআপ"
    override val dashboardGreeting = "অটোমেশন ড্যাশবোর্ড"
    override val quickActionsTitle = "দ্রুত কাজ"
    override val quickNavigationTitle = "সব বিভাগে যান"
    override val recentIncomingSmsTitle = "সাম্প্রতিক আসা SMS"
    override val upcomingSchedulesTitle = "সক্রিয় শিডিউল মেসেজ"
    override val viewAll = "সব দেখুন"
    override val incomingSmsCountLabel = "আসা SMS"
    override val newScheduleShort = "অটো মেসেজ"
    override val newSmsRuleShort = "নতুন SMS"
    override val addAccountShort = "অ্যাকাউন্ট"
    override val newAutoMessage = "নতুন অটো মেসেজ"
    override val newSmsRule = "নতুন SMS সেটিংস"
    override val addAccount = "অ্যাকাউন্ট যোগ করুন"
    override val activeRulesLabel = "সক্রিয় SMS সেটিংস"
    override val sentCountLabel = "পাঠানো মেসেজ"
    override val savedAccountsLabel = "সেট অ্যাকাউন্ট"
    override val autoSendReady = "অটো-সেন্ড চালু আছে — নির্ধারিত সময়ে মেসেজ স্বয়ংক্রিয়ভাবে যাবে"
    override val autoSendNeedsSetup = "পূর্ণ অটো-সেন্ডের জন্য অ্যাক্সেসিবিলিটি সার্ভিস চালু করুন"
    override val setupNow = "সেটআপ"
    override val filterAll = "সব"
    override val filterActive = "সক্রিয়"
    override val filterSent = "সম্পন্ন"
    override val emptySchedulesTitle = "এখনও কোনো অটো মেসেজ সেট করা নেই"
    override val emptySchedulesBody =
      "প্রথমে একটি অ্যাকাউন্ট বা মাধ্যম নির্বাচন করে সময় ও মেসেজ সেট করুন। নির্ধারিত সময়েই মেসেজ পৌঁছে যাবে।"
    override val emptySmsRulesTitle = "কোনো SMS অটো-ফরওয়ার্ড সেটিংস সেট করা নেই"
    override val emptySmsRulesBody =
      "ফোনে আসা SMS কোন নম্বর, ইমু, টেলিগ্রাম, মেসেঞ্জার, ভাইবার, ইমেইল, ওয়েব লিংক বা হোয়াটসঅ্যাপে যাবে তা এখানে সেট করুন।"
    override val emptyAccountsTitle = "কোনো অ্যাকাউন্ট সেট করা নেই"
    override val emptyAccountsBody =
      "আপনি যাদের কাছে অটোমেটিক মেসেজ পাঠাতে চান, তাদের নাম, মোবাইল নাম্বার, টেলিগ্রাম বা ইমেইল এখানে সেভ করে রাখুন।"
    override val emptyLogsTitle = "কোনো মেসেজ হিস্ট্রি নেই"
    override val emptyLogsBody = "যখনই কোনো অটো মেসেজ বা SMS ফরওয়ার্ড হবে, তার বিস্তারিত এখানে দেখা যাবে।"
    override val sendNow = "এখনই পাঠান"
    override val testForwardBtn = "টেস্ট ফরওয়ার্ড"
    override val edit = "সম্পাদনা"
    override val delete = "মুছুন"
    override val scheduleForAccount = "মেসেজ সেট করুন"
    override val recipientNameLabel = "প্রাপকের নাম"
    override val mobileNumberLabel = "মোবাইল নাম্বার"
    override val phoneNumberLabel = "মোবাইল / হোয়াটসঅ্যাপ নাম্বার"
    override val phoneHint = "যেমন: 01712345678"
    override val countryCodeLabel = "কোড"
    override val whatsAppAppLabel = "হোয়াটসঅ্যাপ ধরন"
    override val whatsAppPersonal = "WhatsApp"
    override val whatsAppBusiness = "WA Business"
    override val deliveryMediumLabel = "পাঠানোর মাধ্যম"
    override val channelWhatsApp = "WhatsApp"
    override val channelWaBusiness = "WA Business"
    override val channelSms = "SMS (সিম)"
    override val channelImo = "ইমু (imo)"
    override val channelTelegram = "টেলিগ্রাম"
    override val channelMessenger = "মেসেঞ্জার"
    override val channelViber = "ভাইবার"
    override val channelEmail = "ইমেইল"
    override val channelWebhook = "ওয়েব লিংক"
    override val whatsAppPhoneLabel = "WhatsApp নম্বর"
    override val smsPhoneLabel = "সিম SMS নম্বর"
    override val imoPhoneLabel = "ইমু (imo) নম্বর"
    override val telegramPhoneLabel = "টেলিগ্রাম নম্বর"
    override val messengerTargetLabel = "মেসেঞ্জার নম্বর / ইউজারনেম"
    override val messengerTargetHint = "যেমন: 01712345678 বা username"
    override val viberPhoneLabel = "ভাইবার (Viber) নম্বর"
    override val targetEmailLabel = "প্রাপকের ইমেইল ঠিকানা"
    override val targetEmailHint = "যেমন: name@example.com"
    override val targetWebhookLabel = "ওয়েব লিংক URL (Webhook)"
    override val targetWebhookHint = "যেমন: https://example.com/sms-webhook"
    override val telegramHandleLabel = "টেলিগ্রাম ইউজারনেম (ঐচ্ছিক)"
    override val telegramHandleHint = "যেমন: @username (না দিলে নম্বর ব্যবহার হবে)"
    override val channelInstalledLabel = "ইনস্টল আছে"
    override val channelNotInstalledLabel = "ইনস্টল নেই"
    override val channelReadyLabel = "প্রস্তুত"
    override val noteLabel = "নোট (ঐচ্ছিক)"
    override val pickFromContacts = "ফোনবুক থেকে নিন"
    override val saveAccount = "অ্যাকাউন্ট সেভ করুন"
    override val cancel = "বাতিল"
    override val saveSchedule = "শিডিউল সেভ করুন"
    override val saveRule = "সেটিংস সেভ করুন"
    override val createScheduleTitle = "নতুন অটো মেসেজ সেট করুন"
    override val editScheduleTitle = "অটো মেসেজ সম্পাদনা"
    override val createSmsRuleTitle = "নতুন SMS ফরওয়ার্ড সেটিংস"
    override val editSmsRuleTitle = "SMS ফরওয়ার্ড সেটিংস সম্পাদনা"
    override val ruleNameLabel = "সেটিংসের নাম (ঐচ্ছিক)"
    override val ruleNameHint = "যেমন: ব্যাংকের SMS বা অফিস অ্যালার্ট"
    override val selectAccountLabel = "সেট করা অ্যাকাউন্ট বাছাই করুন"
    override val orEnterNumber = "অথবা প্রাপকের তথ্য লিখুন"
    override val messageContentLabel = "মেসেজ লিখুন"
    override val messagePlaceholder = "যে মেসেজটি অটোমেটিক পাঠানো হবে..."
    override val scheduleDateTimeLabel = "পাঠানোর তারিখ ও সময়"
    override val pickDate = "তারিখ"
    override val pickTime = "সময়"
    override val quickPresetsLabel = "দ্রুত সময়"
    override val presetIn1Min = "১ মিনিট পর"
    override val presetIn15Min = "১৫ মিনিট পর"
    override val presetIn1Hour = "১ ঘণ্টা পর"
    override val presetTomorrow9Am = "আগামীকাল ৯টা"
    override val repeatLabel = "পুনরাবৃত্তি"
    override val autoTapTitle = "অটো-সেন্ড বাটন চাপুন"
    override val autoTapDesc = "সার্ভিস চালু থাকলে WhatsApp ও টেলিগ্রাম খুলে অটোমেটিক Send চাপবে"
    override val forwardChannelsLabel = "SMS সেন্ডের মাধ্যমসমূহ বাছাই করুন"
    override val forwardToWhatsAppLabel = "WhatsApp / WA Business-এ পাঠান"
    override val forwardViaSmsLabel = "সিম SMS হিসেবে পাঠান"
    override val forwardViaSmsDesc = "ফোনের সিম থেকে নির্ধারিত নম্বরে সরাসরি SMS ফরওয়ার্ড হবে"
    override val senderFilterLabel = "নির্দিষ্ট প্রেরকের নম্বর/নাম (ঐচ্ছিক)"
    override val senderFilterHint = "ফাঁকা রাখলে সব নম্বরের SMS যাবে (যেমন: bKash, 017...)"
    override val keywordFilterLabel = "নির্দিষ্ট শব্দ ফিল্টার (ঐচ্ছিক)"
    override val keywordFilterHint = "যেমন: OTP, Taka, Alert (কমা দিয়ে একাধিক)"
    override val includeSenderHeaderTitle = "প্রেরকের নম্বর সহ পাঠান"
    override val includeSenderHeaderDesc = "মেসেজের শুরুতে কে SMS পাঠিয়েছে তা যুক্ত থাকবে"
    override val allIncomingSmsBadge = "সব আসা SMS"
    override val forwardedCountFormat = "ফরওয়ার্ড হয়েছে: %d বার"
    override val smsPermissionActive = "SMS গ্রহণ অনুমতি চালু আছে — নতুন SMS এলেই অটো ফরওয়ার্ড হবে"
    override val smsPermissionMissing = "ফোনে আসা SMS ধরার জন্য SMS অনুমতি দিন"
    override val grantSmsPermissionBtn = "অনুমতি দিন"
    override val smsReceiveTitle = "আসা SMS পড়ার অনুমতি (READ_SMS ও RECEIVE_SMS)"
    override val smsReceiveGrantedDesc = "অনুমোদিত — ফোনে নতুন SMS এলেই অ্যাপ সেটি পড়ে ফরওয়ার্ড করবে"
    override val smsReceiveDeniedDesc = "আসা SMS ধরতে READ_SMS ও RECEIVE_SMS অনুমতি চালু করুন"
    override val setupChecklistTitle = "অটোমেশন প্রস্তুতি চেকলিস্ট"
    override val accessibilityTitle = "অ্যাক্সেসিবিলিটি অটো-সেন্ড সার্ভিস"
    override val accessibilityEnabledDesc = "সক্রিয় আছে — নির্ধারিত সময়ে মেসেজ স্বয়ংক্রিয়ভাবে পাঠানো হবে"
    override val accessibilityDisabledDesc = "বন্ধ আছে — চালু করলে হাতের স্পর্শ ছাড়াই মেসেজ যাবে"
    override val enableAccessibilityBtn = "চালু করুন"
    override val exactAlarmTitle = "সঠিক সময়ে অ্যালার্ম অনুমতি"
    override val exactAlarmGrantedDesc = "অনুমোদিত — একদম সঠিক মিনিটে মেসেজ ট্রিগার হবে"
    override val exactAlarmDeniedDesc = "সঠিক সময়ে পাঠানোর জন্য Exact Alarm চালু করুন"
    override val allowExactAlarmBtn = "অনুমতি দিন"
    override val notificationsTitle = "নোটিফিকেশন সতর্কতা"
    override val notificationsGrantedDesc = "চালু আছে — মেসেজ পাঠানো হলে বা প্রয়োজন হলে সতর্কতা পাবেন"
    override val notificationsDeniedDesc = "ব্যাকগ্রাউন্ড রিমাইন্ডার ও স্ট্যাটাস পেতে চালু করুন"
    override val allowNotificationsBtn = "চালু করুন"
    override val whatsAppInstallTitle = "মেসেজিং ও ইমেইল অ্যাপ পরীক্ষা"
    override val whatsAppInstalledDesc = "ফোনে WhatsApp পাওয়া গেছে — ইমু/টেলিগ্রাম/মেসেঞ্জার/ভাইবার/ইমেইল ব্যবহারযোগ্য"
    override val whatsAppMissingDesc = "ফোনে WhatsApp পাওয়া যায়নি; অন্য ইনস্টল করা মাধ্যম ব্যবহার করা যাবে"
    override val autoReturnTitle = "পাঠানোর পর অ্যাপে ফিরে আসুন"
    override val autoReturnDesc = "মেসেজ অটো সেন্ড হওয়ার পর স্বয়ংক্রিয়ভাবে ব্যাক করবে"
    override val languageTitle = "অ্যাপের ভাষা / App Language"
    override val logsSectionTitle = "মেসেজ ডেলিভারি লগ"
    override val clearLogsBtn = "লগ মুছুন"
    override val disclosureTitle = "অ্যাক্সেসিবিলিটি সার্ভিস ব্যবহারের সম্মতি"
    override val disclosureBody =
      "SMS- Sender শুধুমাত্র আপনার নির্ধারিত সময়ে বা SMS ফরওয়ার্ডের সময় চ্যাট অ্যাপের 'Send' বাটন স্বয়ংক্রিয়ভাবে চাপার জন্য Android Accessibility Service ব্যবহার করে।\n\n• এটি আপনার কোনো ব্যক্তিগত চ্যাট বা পাসওয়ার্ড সংরক্ষণ করে না।\n• শুধুমাত্র আপনি যখন কোনো অটো মেসেজ বা ফরওয়ার্ড ট্রিগার করেন, তখনই কাজ করে।\n• আপনি যেকোনো সময় ফোনের Settings থেকে এটি বন্ধ করতে পারবেন।"
    override val disclosureAgree = "বুঝেছি, সেটিংসে যান"
    override val disclosureLater = "পরে করব"
    override val validationMissingNameOrPhone = "অনুগ্রহ করে প্রাপকের সঠিক ফোন নম্বর দিন"
    override val validationMissingEmail = "ইমেইলে পাঠাতে সঠিক ইমেইল ঠিকানা লিখুন"
    override val validationMissingWebhook =
      "অনুগ্রহ করে সঠিক ওয়েব লিংক URL লিখুন (যেমন: https://example.com/webhook)"
    override val validationMissingMessage = "অনুগ্রহ করে পাঠানোর জন্য মেসেজ লিখুন"
    override val validationMissingChannel =
      "অন্তত একটি মাধ্যম চালু করুন (WhatsApp, SMS, ইমু, টেলিগ্রাম, মেসেঞ্জার, ভাইবার, ইমেইল বা ওয়েব লিংক)"
    override val validationMissingChannelTargetFormat = "অনুগ্রহ করে %s-এর জন্য সঠিক নম্বর বা তথ্য লিখুন"
    override val whatsAppNotFoundToast = "ফোনে WhatsApp ইনস্টল করা পাওয়া যায়নি"
    override val channelNotFoundFormat = "ফোনে %s ইনস্টল বা সেট করা পাওয়া যায়নি"
    override val messageTriggeredToast = "নির্বাচিত মাধ্যমে পাঠানো শুরু হয়েছে"
    override val smsTestTriggeredToast = "টেস্ট SMS ফরওয়ার্ড শুরু হয়েছে"
    override val webhookSendSuccessToast = "ওয়েব লিংকে মেসেজ সফলভাবে পাঠানো হয়েছে"
    override val webhookSendFailedToastFormat = "ওয়েব লিংকে পাঠানো ব্যর্থ হয়েছে: %s"
    override val smsPermissionGrantedToast = "SMS পড়ার ও গ্রহণের অনুমতি চালু হয়েছে"
    override val smsPermissionDeniedToast = "SMS অনুমতি দেওয়া হয়নি — ফোনের Settings থেকে অনুমতি দিন"
    override val smsTabInbox = "আসা SMS"
    override val smsTabRules = "SMS সেটিংস"
    override val refreshInboxBtn = "রিফ্রেশ"
    override val emptyIncomingSmsTitle = "এখনও কোনো আসা SMS নেই"
    override val emptyIncomingSmsBody =
      "SMS অনুমতি চালু থাকলে আপনার ফোনে আসা SMS এবং সেগুলো পাঠানো হয়েছে কিনা তার স্ট্যাটাস এখানে দেখা যাবে।"
    override val forwardSmsNowBtn = "এখনই পাঠান"
    override val resendSmsBtn = "আবার পাঠান"
    override val noActiveRuleToast = "পাঠানোর জন্য প্রথমে একটি SMS ফরওয়ার্ড সেটিংস তৈরি ও চালু করুন"
    override val logsFilterSuccess = "সফল"
    override val logsFilterFailed = "ব্যর্থ"
    override val totalLogsLabel = "মেসেজ লগ"
    override val settingsTitle = "সেটিংস ও অনুমতি"
    override val installedAppsSectionTitle = "মেসেজিং মাধ্যম অবস্থা"
    override val preferencesSectionTitle = "পছন্দসমূহ"
    override val searchContactsHint = "নাম, নম্বর বা ইমেইল দিয়ে খুঁজুন..."
    override val contactsCountFormat = "মোট কনট্যাক্ট: %d"
    override val contactPlatformLabel = "যোগাযোগের প্ল্যাটফর্ম"
    override val allPlatformsFilter = "সব প্ল্যাটফর্ম"
    override val editAccountTitle = "কনট্যাক্ট সম্পাদনা"
    override val noMatchingContactsTitle = "কোনো মিল খুঁজে পাওয়া যায়নি"
    override val noMatchingContactsBody = "অনুগ্রহ করে অন্য নাম বা ফোন নম্বর দিয়ে আবার খুঁজুন।"
    override val clearFiltersBtn = "সার্চ মুছুন"
    override val openSettingsBtn = "সেটিংস"
    override val deliveryDateLabel = "তারিখ"
    override val deliveryTimeLabel = "সময়"
    override val logsTotalLabel = "মোট"
    override val logsDeliveredLabel = "সেন্ড সফল"
    override val logsSearchHint = "প্রাপক, নম্বর বা মেসেজ খুঁজুন..."
    override val deliveryStatusDetailLabel = "বিস্তারিত স্ট্যাটাস"
    override val retryBtn = "পুনরায় চেষ্টা"
    override val retryingMessageToast = "মেসেজটি আবার পাঠানোর চেষ্টা করা হচ্ছে..."
    override val filterRulesScreenTitle = "SMS সেটিংস"
    override val filterRulesShort = "SMS সেটিংস"
    override val filterRulesSubtitle =
      "শুধুমাত্র নির্দিষ্ট প্রেরকের কাছ থেকে নির্ধারিত শব্দযুক্ত SMS এলেই নির্বাচিত প্ল্যাটফর্মে স্বয়ংক্রিয়ভাবে ফরওয়ার্ড হবে।"
    override val filterRulesSearchHint = "সেটিংস, প্রেরক বা শব্দ দিয়ে খুঁজুন..."
    override val filterModeAll = "সব সেটিংস"
    override val filterModeActive = "সক্রিয়"
    override val filterModeStrict = "ফিল্টারযুক্ত"
    override val ruleConditionSenderLabel = "যদি প্রেরক মেলে"
    override val ruleConditionKeywordLabel = "এবং মেসেজে শব্দ থাকে"
    override val ruleConditionAnySender = "যেকোনো প্রেরক"
    override val ruleConditionAnyKeyword = "যেকোনো শব্দ"
    override val ruleActionForwardLabel = "তবে ফরওয়ার্ড হবে"
    override val ruleSimulatorTitle = "লাইভ ফিল্টার টেস্টার"
    override val ruleSimulatorDesc = "নমুনা প্রেরক ও SMS লিখে পরীক্ষা করুন কোন সেটিংসটি কাজ করবে।"
    override val sampleSenderLabel = "নমুনা প্রেরক"
    override val sampleSenderHint = "যেমন: bKash বা +8801712345678"
    override val sampleBodyLabel = "নমুনা SMS মেসেজ"
    override val sampleBodyHint = "যেমন: You received Tk 500 Cash In"
    override val simulatorMatchedFormat = "%dটি সক্রিয় সেটিংস মিলেছে"
    override val simulatorNoMatch = "কোনো সক্রিয় সেটিংসের শর্ত মেলেনি — ফরওয়ার্ড হবে না"
    override val addSenderTokenHint = "প্রেরক যোগ করুন (যেমন: bKash, Bank)"
    override val addKeywordTokenHint = "শব্দ যোগ করুন (যেমন: OTP, Cash In)"
    override val addTokenBtn = "যোগ"
    override val strictFilterCountLabel = "ফিল্টারযুক্ত"
    override val openFilterRulesBtn = "SMS ফিল্টার ও লাইভ টেস্টার"
    override val noMatchingRulesTitle = "কোনো মিল খুঁজে পাওয়া যায়নি"
    override val noMatchingRulesBody = "অন্য নাম, প্রেরক বা শব্দ দিয়ে খুঁজুন অথবা সার্চ ও ফিল্টার মুছুন।"
    override val quickTestSendFab = "টেস্ট পাঠান"
    override val quickTestSendTitle = "দ্রুত টেস্ট মেসেজ পাঠান"
    override val quickTestSendSubtitle =
      "সেভ করা কনট্যাক্ট ও মাধ্যম বেছে নিয়ে সাথে সাথে টেস্ট মেসেজ পাঠান।"
    override val quickTestDefaultMessage = "SMS- Sender থেকে টেস্ট মেসেজ পাঠানো হয়েছে।"
    override val sendTestMessageBtn = "টেস্ট মেসেজ পাঠান"
    override val noContactsForTestTitle = "কোনো কনট্যাক্ট সেভ করা নেই"
    override val noContactsForTestBody =
      "টেস্ট মেসেজ পাঠাতে প্রথমে অন্তত একটি কনট্যাক্ট বা অ্যাকাউন্ট যোগ করুন।"
    override val simSlotLabel = "কোন সিমের SMS যাবে"
    override val simSlotAll = "সব সিম"
    override val simSlot1 = "সিম ১"
    override val simSlot2 = "সিম ২"
    override val simSlotConditionLabel = "যদি সিম হয়"
    override val simSlotRouteSummaryAll = "সিম ১ ও সিম ২ উভয় সিমের SMS নির্ধারিত মাধ্যমে যাবে"
    override val simSlotRouteSummary1 = "শুধুমাত্র সিম ১-এ আসা SMS নির্ধারিত মাধ্যমে যাবে"
    override val simSlotRouteSummary2 = "শুধুমাত্র সিম ২-এ আসা SMS নির্ধারিত মাধ্যমে যাবে"
    override val dualSimPermissionHint = "সিম ১ ও সিম ২ আলাদাভাবে চিনতে SIM অনুমতি দিন"
    override val grantDualSimPermissionBtn = "SIM অনুমতি দিন"
    override val sampleSimLabel = "নমুনা সিম"
    override val simPermissionTitle = "সিম ১ ও সিম ২ শনাক্তকরণ (READ_PHONE_STATE)"
    override val simPermissionGrantedDesc = "অনুমোদিত — সিম ১ ও সিম ২ আলাদাভাবে শনাক্ত করা যাচ্ছে"
    override val simPermissionDeniedDesc = "সিম ১ ও সিম ২ আলাদাভাবে চিনতে Phone/SIM অনুমতি দিন"
    override val simMonitoringSectionTitle = "কোন সিমের SMS মনিটর হবে"
    override val simMonitoringSubtitle =
      "কোন সিম কার্ডে আসা SMS অটো-ফরওয়ার্ডের জন্য নজরদারি করা হবে তা চালু বা বন্ধ করুন।"
    override val monitorSim1Title = "সিম ১ মনিটর করুন"
    override val monitorSim1EnabledDesc = "সিম ১-এ আসা SMS নিয়ম অনুযায়ী অটো-ফরওয়ার্ড হবে"
    override val monitorSim1DisabledDesc = "সিম ১-এ আসা SMS অটো-ফরওয়ার্ড বন্ধ আছে"
    override val monitorSim2Title = "সিম ২ মনিটর করুন"
    override val monitorSim2EnabledDesc = "সিম ২-এ আসা SMS নিয়ম অনুযায়ী অটো-ফরওয়ার্ড হবে"
    override val monitorSim2DisabledDesc = "সিম ২-এ আসা SMS অটো-ফরওয়ার্ড বন্ধ আছে"
    override val simMonitoringAllPausedHint =
      "সিম ১ ও সিম ২ উভয়ই বন্ধ থাকায় স্বয়ংক্রিয় SMS ফরওয়ার্ড বন্ধ থাকবে।"
    override val contactsSubTabContacts = "কনট্যাক্ট"
    override val contactsSubTabGroups = "গ্রুপ"
    override val createGroupBtn = "নতুন গ্রুপ"
    override val createGroupTitle = "নতুন কনট্যাক্ট গ্রুপ"
    override val editGroupTitle = "গ্রুপ সম্পাদনা"
    override val groupNameLabel = "গ্রুপের নাম"
    override val groupNameHint = "যেমন: পরিবার, অফিস, ভিআইপি"
    override val groupDescriptionLabel = "বিবরণ (ঐচ্ছিক)"
    override val groupMembersLabel = "গ্রুপের সদস্য নির্বাচন করুন"
    override val saveGroupBtn = "গ্রুপ সেভ করুন"
    override val assignGroupsLabel = "গ্রুপে যুক্ত করুন (ঐচ্ছিক)"
    override val allGroupsFilter = "সব গ্রুপ"
    override val emptyGroupsTitle = "এখনও কোনো কনট্যাক্ট গ্রুপ নেই"
    override val emptyGroupsBody =
      "পরিবার, অফিস বা বন্ধুদের গ্রুপ তৈরি করুন যাতে একসাথে সবার কাছে মেসেজ বা SMS ফরওয়ার্ড করতে পারেন।"
    override val groupMembersCountFormat = "%d জন সদস্য"
    override val sendToGroupBtn = "গ্রুপে পাঠান"
    override val sendToGroupTitle = "পুরো গ্রুপে মেসেজ পাঠান"
    override val sendToGroupSubtitleFormat = "গ্রুপ '%s'-এর %d জন সদস্যের কাছে একসাথে মেসেজ পাঠানো হবে।"
    override val groupChannelModePreferred = "প্রতিটি কনট্যাক্টের পছন্দের মাধ্যম"
    override val groupMessageSentToastFormat = "গ্রুপ '%s'-এ পাঠানো শুরু হয়েছে (%d জন)"
    override val validationMissingGroupName = "অনুগ্রহ করে গ্রুপের নাম লিখুন"
    override val validationMissingGroupTarget = "অনুগ্রহ করে একটি কনট্যাক্ট গ্রুপ নির্বাচন করুন"
    override val targetModeSingleLabel = "একজন প্রাপক"
    override val targetModeGroupLabel = "কনট্যাক্ট গ্রুপ"
    override val selectGroupLabel = "কনট্যাক্ট গ্রুপ বাছাই করুন"
    override val groupTargetBadgeFormat = "গ্রুপ: %s (%d জন)"
    override val noContactsForGroupHint = "গ্রুপে যোগ করার জন্য প্রথমে কনট্যাক্ট তৈরি করুন।"
    override val groupForwardEmptyMembersError = "এই গ্রুপে কোনো সদস্য নেই"
    override val confirmOk = "ঠিক আছে"
    override val deleteConfirmTitle = "মুছে ফেলার নিশ্চিতকরণ"
    override val deleteItemConfirmBodyFormat = "আপনি কি নিশ্চিতভাবে '%s' মুছে ফেলতে চান?"
    override val clearAllConfirmTitle = "সবগুলো মুছে ফেলবেন?"
    override val clearLogsConfirmBody = "সকল মেসেজ ডেলিভারি লগ স্থায়ীভাবে মুছে যাবে।"
    override val clearInboxBtn = "ইনবক্স মুছুন"
    override val clearInboxConfirmBody = "অ্যাপে সংরক্ষিত সব আসা SMS তালিকা থেকে মুছে যাবে।"
    override val copyBtn = "কপি"
    override val copiedToClipboardToast = "ক্লিপবোর্ডে কপি হয়েছে"
    override val searchIncomingSmsHint = "প্রেরক বা SMS মেসেজ খুঁজুন..."
    override val selectAllBtn = "সব বাছাই"
    override val clearSelectionBtn = "সব বাদ"
    override val defaultCountryCodeTitle = "ডিফল্ট কান্ট্রি কোড"
    override val defaultCountryCodeDesc = "স্থানীয় ফোন নম্বরের আগে স্বয়ংক্রিয়ভাবে এই কোড যুক্ত হবে"
    override val setupProgressFormat = "অটোমেশন প্রস্তুতি: %d / %d সম্পন্ন"
    override val setupAllReadyBadge = "সব অনুমতি ও সার্ভিস প্রস্তুত"
    override val groupRuleEmptyMembersWarning = "সতর্কতা: এই গ্রুপে এখনও কোনো সদস্য নেই।"
    override val groupChannelReadyFormat = "%d / %d জন সদস্যের এই মাধ্যমে তথ্য সেট আছে"
    override val groupSendResultToastFormat = "গ্রুপ '%s': %d জনকে পাঠানো শুরু হয়েছে"
    override val groupSendResultWithFailedToastFormat = "গ্রুপ '%s': %d সফল, %d ব্যর্থ"
    override val quickTemplatesLabel = "দ্রুত টেমপ্লেট"
    override val openAppInfoBtn = "অ্যাপ ইনফো খুলুন"
    override val restrictedSettingsTitle = "পারমিশন বা অ্যাক্সেসিবিলিটি চালু হচ্ছে না?"
    override val restrictedSettingsGuide =
      "অ্যান্ড্রয়েড ১৩+ ফোনে সরাসরি APK ইনস্টল করলে সিকিউরিটির কারণে SMS ও Accessibility বন্ধ থাকতে পারে। সমাধান: 'অ্যাপ ইনফো খুলুন' > উপরে ডানদিকে (⋮) মেনু > 'Allow restricted settings' চাপুন, এরপর Permissions ও Accessibility চালু করুন।"
    override val scheduleActionModeLabel = "অটোমেশন ধরন"
    override val scheduleModeWriteMessage = "মেসেজ লিখুন"
    override val scheduleModeForwardSms = "ইনকামিং SMS ফরওয়ার্ড"
    override val forwardIncomingSimTitle = "কোন সিমের ইনকামিং SMS ফরওয়ার্ড হবে"
    override val forwardIncomingSim1Desc = "সিম ১-এ আসা SMS স্বয়ংক্রিয়ভাবে প্রাপকের কাছে যাবে"
    override val forwardIncomingSim2Desc = "সিম ২-এ আসা SMS স্বয়ংক্রিয়ভাবে প্রাপকের কাছে যাবে"
    override val validationSelectAtLeastOneSim = "অনুগ্রহ করে অন্তত সিম ১ অথবা সিম ২ নির্বাচন করুন"
    override val saveIncomingForwardBtn = "অটো ফরওয়ার্ড সেভ করুন"
    override val incomingForwardRuleSavedToast = "ইনকামিং মেসেজ অটো ফরওয়ার্ড সেট করা হয়েছে"
    override val incomingSourceWhatsApp = "WhatsApp"
    override val incomingSourceWaBusiness = "WA Business"
    override val notificationListenerTitle = "WhatsApp নোটিফিকেশন অ্যাক্সেস"
    override val notificationListenerGrantedDesc =
      "সিমের SMS ছাড়াই ইনকামিং WhatsApp ও WA Business মেসেজ পড়ে অটো ফরওয়ার্ড করতে পারবে।"
    override val notificationListenerDeniedDesc =
      "সিমের SMS অনুমতি ছাড়াই WhatsApp মেসেজ অটো ফরওয়ার্ড করতে Notification Access চালু করুন।"
    override val grantNotificationListenerBtn = "নোটিফিকেশন অনুমতি"
    override val monitorWhatsAppTitle = "WhatsApp মেসেজ অটো ফরওয়ার্ড"
    override val monitorWhatsAppEnabledDesc =
      "WhatsApp ও WA Business-এ আসা মেসেজ মিললে অটো ফরওয়ার্ড হবে"
    override val monitorWhatsAppDisabledDesc =
      "WhatsApp ইনকামিং মেসেজ অটো ফরওয়ার্ড সাময়িকভাবে বন্ধ আছে"
    override val forwardSourceSimSms = "সিম SMS"
    override val forwardSourceWhatsApp = "WhatsApp মেসেজ"
    override val whatsAppForwardRouteSummary =
      "সিমের SMS ছাড়াই WhatsApp ও WA Business-এ আসা ইনকামিং মেসেজ অটো ফরওয়ার্ড হবে (নোটিফিকেশন অন থাকতে হবে)।"
    override val whatsAppPermissionHint =
      "WhatsApp মেসেজ পড়তে নিচের বাটন থেকে Notification Access চালু করুন।"
    override val webhookAutoRetryTitle = "ওয়েব লিংক অটো-রিসেন্ড"
    override val webhookAutoRetryEnabledDesc =
      "চালু আছে — ওয়েব লিংকে পাঠানো ব্যর্থ হলে স্বয়ংক্রিয়ভাবে আবার পাঠাবে"
    override val webhookAutoRetryDisabledDesc =
      "বন্ধ আছে — ওয়েব লিংকে পাঠানো ব্যর্থ হলে পুনরায় স্বয়ংক্রিয় চেষ্টা করবে না"
    override val webhookPendingRetriesFormat = "অপেক্ষমান রিসেন্ড: %dটি"
    override val retryNowBtn = "এখনই পাঠান"
    override val clearQueueBtn = "কিউ মুছুন"
    override val webhookRetryNonePendingToast = "পুনরায় পাঠানোর মতো কোনো মেসেজ অপেক্ষমান নেই"
    override val webhookApiConfigTitle = "ওয়েব লিংক ও এক্সটেনশন API সেটিংস"
    override val webhookApiConfigSubtitle =
      "আপনার ওয়েব এক্সটেনশন বা সার্ভারের জন্য সিক্রেট টোকেন, কাস্টম হেডার এবং নির্দিষ্ট JSON ফরম্যাট সেট করুন।"
    override val webhookApiConfigBtn = "হেডার ও JSON সেট করুন"
    override val webhookApiConfiguredBadge = "কাস্টম API চালু"
    override val webhookAuthHeaderLabel = "অথেনটিকেশন হেডার নাম"
    override val webhookSecretTokenLabel = "সিক্রেট টোকেন / API Key (ঐচ্ছিক)"
    override val webhookSecretTokenHint = "যেমন: Bearer your_secret_token"
    override val webhookCustomHeadersLabel = "অতিরিক্ত কাস্টম হেডার (প্রতি লাইনে একটি)"
    override val webhookCustomHeadersHint = "যেমন:\nX-Extension-Id: my-chrome-ext\nX-Source: android"
    override val webhookJsonTemplateLabel = "কাস্টম JSON ফরম্যাট (ফাঁকা রাখলে ডিফল্ট যাবে)"
    override val webhookJsonTemplateHint = "{\"sender\":\"{{sender}}\",\"otp\":\"{{otp}}\"}"
    override val webhookPresetDefault = "ডিফল্ট JSON"
    override val webhookPresetExtensionOtp = "এক্সটেনশন + OTP"
    override val webhookPresetSimpleText = "সহজ টেক্সট"
    override val webhookInsertPlaceholderLabel = "ভ্যারিয়েবল যুক্ত করতে চাপুন"
    override val webhookJsonPreviewLabel = "লাইভ JSON প্রিভিউ"
    override val webhookJsonValidLabel = "সঠিক JSON"
    override val webhookJsonInvalidError = "JSON ফরম্যাটটি সঠিক নয় — অনুগ্রহ করে ব্র্যাকেট বা কোটেশন ঠিক করুন"
    override val webhookSaveConfigBtn = "API সেটিংস সেভ করুন"
    override val webhookResetConfigBtn = "ডিফল্ট করুন"
    override val webhookConfigSavedToast = "ওয়েব লিংক API ও JSON সেটিংস সেভ হয়েছে"
    override val statusOnShort = "চালু"
    override val statusOffShort = "বন্ধ"
    override val dashStatusAutoSendLabel = "অটো-সেন্ড"
    override val dashStatusSmsLabel = "SMS"
    override val dashStatusWhatsAppLabel = "WhatsApp"
    override val dashStatusAutoSendDesc =
      "অটো-সেন্ড (Accessibility Service): চালু থাকলে WhatsApp বা Telegram-এ মেসেজ খোলার পর হাতের স্পর্শ ছাড়াই নিজে থেকেই Send বাটনে চাপ দেয়।"
    override val dashStatusSmsDesc =
      "SMS অনুমতি (READ & RECEIVE SMS): চালু থাকলে আপনার ফোনের সিম ১ ও সিম ২-এ আসা নতুন SMS ও OTP অ্যাপ সাথে সাথে ধরে অটো ফরওয়ার্ড করতে পারে।"
    override val dashStatusWhatsAppDesc =
      "WhatsApp স্ট্যাটাস: আপনার ফোনে WhatsApp / WA Business ইনস্টল আছে কিনা তা দেখায়, যাতে অটো মেসেজ ও SMS ফরওয়ার্ড WhatsApp-এ পাঠানো যায়।"
    override val dashReadinessSummaryFormat = "%d/%d প্রস্তুত"
    override val dashExtensionBannerTitle = "মাল্টি-প্রোফাইল OTP রাউটার"
    override val dashExtensionBannerSubtitle =
      "পিয়ারিং কোড দিয়ে প্রতিটি ব্রাউজার প্রোফাইলে আলাদা নির্দিষ্ট OTP পাঠান"
    override val dashExtensionCountFormat = "%dটি সক্রিয় প্রোফাইল"
    override val newProfileShort = "OTP প্রোফাইল"
    override val tabExtensionProfiles = "প্রোফাইল"
    override val extDefaultServerUrlLabel = "এক্সটেনশন সার্ভার ওয়েব লিংক (সব প্রোফাইলের জন্য)"
    override val extDefaultServerUrlHint = "https://your-server.com/api/otp অথবা .../otp/{{pairingCode}}"
    override val extSaveServerUrlBtn = "লিংক সেভ"
    override val extServerUrlSavedToast = "এক্সটেনশন সার্ভার লিংক সেভ হয়েছে"
    override val extNewProfileBtn = "নতুন প্রোফাইল"
    override val extCreateProfileTitle = "নতুন এক্সটেনশন প্রোফাইল"
    override val extEditProfileTitle = "এক্সটেনশন প্রোফাইল সম্পাদনা"
    override val extProfileNameLabel = "প্রোফাইলের নাম"
    override val extProfileNameHint = "যেমন: Profile 1 - Dhaka / Account A"
    override val extPairingCodeLabel = "পিয়ারিং কোড (Pairing Code)"
    override val extPairingCodeHint = "যেমন: PAIR-101 বা এক্সটেনশনের কোড"
    override val extProfileWebhookOptionalLabel = "আলাদা ওয়েব লিংক (ঐচ্ছিক)"
    override val extProfileWebhookOptionalHint =
      "ফাঁকা রাখলে উপরের ডিফল্ট সার্ভার লিংক ব্যবহার হবে। চাইলে {{pairingCode}} বসাতে পারেন।"
    override val extOnlyOtpTitle = "শুধুমাত্র OTP মেসেজ পাঠান"
    override val extOnlyOtpDesc =
      "চালু থাকলে মেসেজে ৪-৮ সংখ্যার OTP কোড থাকলেই কেবল এই প্রোফাইলে যাবে (প্রমোশনাল SMS বাদ পড়বে)"
    override val extOnlyOtpBadge = "শুধু OTP"
    override val extKeywordFilterLabel = "নির্দিষ্ট প্রোফাইল চেনার শব্দ / নম্বর (ঐচ্ছিক)"
    override val extKeywordFilterHint =
      "যেমন: 01711, BGDC123, Rahat (একই সিমে একাধিক প্রোফাইল আলাদা করতে কমা দিয়ে লিখুন)"
    override val extSaveProfileBtn = "প্রোফাইল সেভ করুন"
    override val extTestOtpBtn = "টেস্ট OTP"
    override val extTestOtpSentToastFormat = "'%s' [%s]-এ টেস্ট OTP (482910) সফলভাবে পাঠানো হয়েছে"
    override val extTestOtpMissingUrlToast =
      "প্রথমে উপরে এক্সটেনশন সার্ভার লিংক অথবা প্রোফাইলের নিজস্ব ওয়েব লিংক সেট করুন"
    override val extEmptyProfilesTitle = "কোনো এক্সটেনশন প্রোফাইল যুক্ত করা নেই"
    override val extEmptyProfilesBody =
      "প্রতিটি ব্রাউজার প্রোফাইলের জন্য আলাদা পিয়ারিং কোড ও সিম/শব্দ ফিল্টার সেট করুন। তাহলে নির্দিষ্ট প্রোফাইলের OTP শুধুমাত্র সেই প্রোফাইলেই যাবে।"
    override val extValidationMissingNameOrCode =
      "অনুগ্রহ করে প্রোফাইলের নাম এবং পিয়ারিং কোড উভয়ই লিখুন"
    override val extSearchHint = "প্রোফাইল নাম, পিয়ারিং কোড বা শব্দ খুঁজুন..."
    override val extRouteTesterTitle = "লাইভ OTP রাউট টেস্টার"
    override val extRouteTesterDesc =
      "নমুনা সিম ও SMS লিখে এখনই দেখুন কোন প্রোফাইল ও পিয়ারিং কোডে OTP যাবে।"
    override val extRouteTesterMatchedFormat = "যাবে → %s"
    override val extRouteTesterNoMatch = "কোনো সক্রিয় প্রোফাইলের শর্ত মেলেনি"
    override val extUsingDefaultUrlBadge = "ডিফল্ট সার্ভার"
    override val extOpenSettingsBtn = "সেটিংসে যান"
    override val extReceiveLinkLabel = "এক্সটেনশন রিসিভ লিংক (Webhook URL)"
    override val extReceiveLinkHint = "https://your-extension.com/webhook (বা {{pairingCode}})"
    override val extReceiveLinkSupporting = "ফাঁকা রাখলে উপরের ডিফল্ট সার্ভার লিংক ব্যবহার হবে।"
    override val extProfileNameOptionalLabel = "প্রোফাইলের নাম (ঐচ্ছিক)"
    override val extValidationMissingCode = "অনুগ্রহ করে এক্সটেনশনের পিয়ারিং নাম্বার/কোড লিখুন"
    override val extValidationMissingUrl = "অনুগ্রহ করে একটি সঠিক http:// বা https:// রিসিভ লিংক দিন"
    override val extQuickSetupTip =
      "এক্সটেনশনের রিসিভ লিংক ও পিয়ারিং নাম্বার বসিয়ে সেভ করলেই OTP অটো চলে যাবে।"
    override val appUpdateSectionTitle = "অ্যাপ আপডেট"
    override val appUpdateSubtitle =
      "অ্যাপের নতুন ভার্সন এলে এখান থেকেই চেক করে সরাসরি আপডেট ডাউনলোড ও ইনস্টল করতে পারবেন।"
    override val currentVersionLabel = "বর্তমান ভার্সন"
    override val checkUpdateBtn = "আপডেট চেক করুন"
    override val checkingUpdateLabel = "নতুন আপডেট খোঁজা হচ্ছে..."
    override val updateUpToDateLabel = "আপনার অ্যাপটি সর্বশেষ ভার্সনে আছে"
    override val updateAvailableBadge = "নতুন আপডেট"
    override val updateAvailableTitleFormat = "নতুন ভার্সন %s পাওয়া গেছে"
    override val updateNowBtn = "এখনই আপডেট করুন"
    override val updateReleaseNotesLabel = "নতুন যা যুক্ত হয়েছে"
    override val updateConfigureUrlBtn = "আপডেট লিংক সেট করুন"
    override val updateAutoCheckTitle = "অ্যাপ খোলার সময় অটো আপডেট চেক"
    override val updateAutoCheckDesc =
      "ইন্টারনেট চালু থাকলে অ্যাপ খোলার সাথে সাথে নতুন ভার্সন আছে কিনা পরীক্ষা করবে"
    override val updateUrlDialogTitle = "অ্যাপ আপডেট সোর্স লিংক"
    override val updateUrlDialogDesc =
      "আপনার JSON আপডেট ফাইল লিংক অথবা GitHub Repository / Release লিংক দিন। নতুন ভার্সন প্রকাশ করলেই অ্যাপ নিজে থেকেই আপডেট দেখাবে।"
    override val updateUrlInputLabel = "আপডেট JSON বা GitHub লিংক"
    override val updateUrlInputHint = "https://github.com/user/repo অথবা .../update.json"
    override val updateSampleJsonLabel = "নমুনা update.json ফরম্যাট"
    override val updateCopySampleJsonBtn = "নমুনা JSON কপি"
    override val updateSaveUrlBtn = "সেভ ও চেক করুন"
    override val updateUrlSavedToast = "আপডেট লিংক সেভ হয়েছে"
    override val updateNotConfiguredTitle = "আপডেট লিংক সেট করা হয়নি"
    override val updateNotConfiguredDesc =
      "নিচের 'আপডেট লিংক সেট করুন' বাটনে চাপ দিয়ে আপনার সার্ভারের update.json বা GitHub Release লিংক যুক্ত করুন।"
    override val updateNotConfiguredToast = "প্রথমে একটি আপডেট JSON বা GitHub লিংক সেট করুন"
    override val updateNoInternetError = "ইন্টারনেট সংযোগ নেই — সংযোগ চালু করে আবার চেষ্টা করুন"
    override val updateUpToDateToast = "আপনার অ্যাপটি ইতিমধ্যেই সর্বশেষ ভার্সনে আছে"
    override val updateFoundToastFormat = "নতুন আপডেট %s পাওয়া গেছে!"
    override val updateCheckFailedToastFormat = "আপডেট চেক ব্যর্থ হয়েছে: %s"
    override val updateOpenLinkFailedToast = "আপডেট লিংক খোলা যায়নি"
    override val updateMandatoryBadge = "জরুরি আপডেট"
    override val dashUpdateBannerTitleFormat = "নতুন আপডেট %s প্রস্তুত!"
    override val dashUpdateBannerSubtitle = "সর্বশেষ ফিচার ও ফিক্স পেতে এখনই আপডেট করুন"
    override val developerSectionTitle = "ডেভেলপার পরিচিতি"
    override val developerNameLabel = "ডেভেলপারের নাম"
    override val developerRoleLabel = "পদবি / বিবরণ"
    override val developerEmailLabel = "ইমেইল"
    override val developerPhoneLabel = "ফোন / WhatsApp (ঐচ্ছিক)"
    override val developerWebsiteLabel = "ওয়েবসাইট / পোর্টফোলিও (ঐচ্ছিক)"
    override val developerPackageLabel = "অ্যাপ আইডি"
    override val developerEditBtn = "সম্পাদনা"
    override val developerEditDialogTitle = "ডেভেলপার তথ্য সম্পাদনা"
    override val developerSaveBtn = "তথ্য সেভ করুন"
    override val developerEmailActionBtn = "ইমেইল করুন"
    override val developerCallActionBtn = "কল / সাপোর্ট"
    override val developerWebsiteActionBtn = "ওয়েবসাইট"
    override val developerInfoSavedToast = "ডেভেলপার তথ্য সেভ হয়েছে"
    override val developerActionUnavailableToast = "এই অ্যাকশন খোলার অ্যাপ পাওয়া যায়নি"
    override val themeSwitchToDarkDesc = "ডার্ক থিম চালু করুন"
    override val themeSwitchToLightDesc = "লাইট থিম চালু করুন"
    override val developedByLabel = "ডেভেলপার"
    override val demoTestTitle = "অটোমেশন ডেমো টেস্ট"
    override val demoTestSubtitle =
      "কোনো আসল খরচ বা ঝুঁকি ছাড়াই SMS নিয়ম, OTP এক্সট্রাকশন, প্রোফাইল রাউটিং এবং ওয়েব লিংক JSON যাচাই করুন।"
    override val demoTestShortBtn = "ডেমো টেস্ট"
    override val demoTestRunBtn = "ডেমো টেস্ট চালান"
    override val demoTestPresetBkash = "bKash OTP"
    override val demoTestPresetExtension = "এক্সটেনশন OTP"
    override val demoTestPresetGeneral = "সাধারণ SMS"
    override val demoTestResultSummaryFormat = "ফলাফল: %d / %d ধাপ সফল"
    override val demoTestTriggerNotifBtn = "টেস্ট নোটিফিকেশন"
    override val demoTestOpenQuickSendBtn = "লাইভ মেসেজ টেস্ট"
    override val demoTestNotifSentToast = "ডেমো নোটিফিকেশন পাঠানো হয়েছে"
    override val demoTestCompletedToastFormat = "ডেমো টেস্ট সম্পন্ন: %d / %d ধাপ সফল"
    override val demoTestExtractedOtpLabel = "শনাক্তকৃত OTP"
    override val demoTestNoOtpLabel = "পাওয়া যায়নি"
    override val demoTestLogNotice = "ডেমো টেস্ট রিপোর্ট লগে সংরক্ষণ করা হয়েছে"
    override val authWelcomeTitle = "ক্লাউড সিঙ্কসহ নিরাপদ SMS অটোমেশন"
    override val authWelcomeSubtitle =
      "আপনার SMS নিয়ম, এক্সটেনশন OTP প্রোফাইল এবং কন্টাক্টগুলো নিরাপদে ক্লাউডে সংরক্ষণ ও রিস্টোর করতে Google অ্যাকাউন্ট দিয়ে সাইন ইন করুন।"
    override val authFeatureRules = "SMS ফরওয়ার্ড নিয়ম ও ওয়েব লিংক ব্যাকআপ"
    override val authFeatureOtpProfiles = "মাল্টি-প্রোফাইল OTP পেয়ারিং কোড সিঙ্ক"
    override val authFeaturePrivate = "শুধুমাত্র আপনার নিজস্ব Google অ্যাকাউন্টে সুরক্ষিত"
    override val authSignInGoogleBtn = "Google দিয়ে সাইন ইন করুন"
    override val authSigningInLabel = "সাইন ইন হচ্ছে..."
    override val authCancelledMsg = "সাইন ইন বাতিল করা হয়েছে। এগিয়ে যেতে আপনার Google অ্যাকাউন্ট নির্বাচন করুন।"
    override val authCloudAutoSyncNote =
      "Google দিয়ে সাইন ইন করলে আপনার সকল নিয়ম, পিয়ারিং নাম্বার, এক্সটেনশন প্রোফাইল ও কন্টাক্ট মূল ক্লাউড সার্ভারে অটো সেভ হবে এবং অ্যাপ নতুন করে ইন্সটল করলেও অটো ফিরে আসবে। ইমেইল/পাসওয়ার্ড শুধু এই ফোনে লোকালি থাকে।"
    override val cloudSyncSectionTitle = "Firebase ক্লাউড সিঙ্ক ও অ্যাকাউন্ট"
    override val cloudSyncSubtitle =
      "আপনার SMS নিয়ম, OTP প্রোফাইল এবং কন্টাক্টগুলো ক্লাউডে ব্যাকআপ রাখুন বা অন্য ফোনে রিস্টোর করুন।"
    override val cloudConnectedBadge = "ক্লাউড যুক্ত"
    override val cloudConnectingBadge = "সংযোগ হচ্ছে..."
    override val cloudRulesCountLabel = "নিয়ম"
    override val cloudProfilesCountLabel = "প্রোফাইল"
    override val cloudContactsCountLabel = "কন্টাক্ট"
    override val cloudBackupBtn = "ক্লাউডে ব্যাকআপ"
    override val cloudRestoreBtn = "ক্লাউড রিস্টোর"
    override val cloudSignOutBtn = "সাইন আউট"
    override val cloudSyncingLabel = "ক্লাউড সিঙ্ক চলছে..."
    override val cloudBackupSuccessFormat = "ব্যাকআপ সফল: %d নিয়ম, %d প্রোফাইল, %d কন্টাক্ট"
    override val cloudRestoreSuccessFormat = "রিস্টোর সফল: %d নিয়ম, %d প্রোফাইল, %d কন্টাক্ট যুক্ত হয়েছে"
    override val cloudRestoreEmptyMsg = "ক্লাউডে কোনো সংরক্ষিত ব্যাকআপ পাওয়া যায়নি"
    override val cloudSyncErrorFormat = "ক্লাউড সিঙ্ক ব্যর্থ: %s"
    override val updateHiddenDefaultActiveLabel = "ডিফল্ট সুরক্ষিত আপডেট সার্ভার সক্রিয় আছে"
    override val dashQuickSendCardTitle = "তাৎক্ষণিক টেস্ট সেন্ড"
    override val dashQuickSendCardSubtitle =
      "WhatsApp, SMS বা ওয়েব লিংকে সরাসরি এক ক্লিকে টেস্ট মেসেজ পাঠিয়ে যাচাই করুন।"
    override val dashQuickSendOpenBtn = "টেস্ট পাঠান"
    override val drawerMenuContentDesc = "সাইড মেনু খুলুন"
    override val drawerSectionMain = "মূল ফিচারসমূহ"
    override val drawerSectionTools = "ওয়েব লিংক ও টুলস"
    override val drawerSectionApp = "অ্যাপ ও সিস্টেম"
    override val drawerItemDashboard = "ড্যাশবোর্ড"
    override val drawerItemIncomingSms = "ইনকামিং SMS ইনবক্স"
    override val drawerItemForwardRules = "SMS ফরওয়ার্ড নিয়ম"
    override val drawerItemSchedules = "শিডিউল অটো-সেন্ড"
    override val drawerItemOtpRouter = "মাল্টি-প্রোফাইল OTP রাউটার"
    override val drawerItemContacts = "কন্টাক্ট তালিকা"
    override val drawerItemGroups = "কন্টাক্ট গ্রুপ"
    override val drawerItemLogs = "ডেলিভারি লগস"
    override val drawerItemWebhooks = "ওয়েববুক ও OTP পিয়ারিং"
    override val drawerItemQuickSend = "তাৎক্ষণিক টেস্ট সেন্ড"
    override val drawerItemDemoTest = "অটোমেশন ডেমো টেস্ট"
    override val drawerItemAppUpdate = "ইন-অ্যাপ আপডেট"
    override val drawerItemSettings = "সেটিংস ও পারমিশন"
    override val drawerItemDeveloper = "ডেভেলপার পরিচিতি"
    override val drawerAccountSignedInBadge = "ক্লাউড সিঙ্ক"
    override val drawerSystemReadyFormat = "সিস্টেম প্রস্তুত: %d/%d"
    override val drawerQuickThemeLight = "লাইট মোড"
    override val drawerQuickThemeDark = "ডার্ক মোড"
    override val inAppUpdateTitle = "ইন-অ্যাপ আপডেট সেন্টার"
    override val inAppUpdateNoUninstallBadge = "আনইন্সটল ছাড়াই আপডেট"
    override val inAppUpdateNoUninstallNote =
      "অ্যাপটি আনইন্সটল না করেই সরাসরি এখান থেকে নতুন ভার্সনে আপডেট করতে পারবেন — আপনার সব নিয়ম, কন্টাক্ট ও ডেটা সুরক্ষিত থাকবে।"
    override val inAppUpdatePlayAvailableTitle = "সরাসরি ইন-অ্যাপ আপডেট প্রস্তুত"
    override val inAppUpdatePlayAvailableDescFormat =
      "নতুন ভার্সন (Build %d) সরাসরি অ্যাপের ভেতর থেকেই ইনস্টল করা যাবে।"
    override val inAppUpdatePlayDownloadingFormat = "আপডেট ডাউনলোড হচ্ছে... %d%%"
    override val inAppUpdatePlayReadyTitle = "আপডেট ডাউনলোড সম্পন্ন"
    override val inAppUpdatePlayReadyDesc =
      "অ্যাপটি আনইন্সটল না করেই ইনস্টল সম্পন্ন করতে নিচের বাটনে ট্যাপ করুন।"
    override val inAppUpdateStartPlayBtn = "অ্যাপ থেকেই আপডেট করুন"
    override val inAppUpdateRestartInstallBtn = "রিস্টার্ট করে আপডেট সম্পন্ন করুন"
    override val inAppUpdateInstallingLabel = "আপডেট ইনস্টল হচ্ছে..."
    override val inAppUpdateOpenCenterBtn = "আপডেট সেন্টার খুলুন"
    override val inAppUpdateCancelledToast = "ইন-অ্যাপ আপডেট বাতিল করা হয়েছে"
    override val inAppUpdateFailedToast = "ইন-অ্যাপ আপডেট চালু করা যায়নি, রিলিজ লিংক থেকে চেষ্টা করুন"
    override val authOrDemoDivider = "অথবা ডেমো ইমেইল দিয়ে লগিন"
    override val authDemoEmailLabel = "ডেমো ইমেইল ঠিকানা"
    override val authDemoEmailHint = "যেমন: demo@smssender.app"
    override val authDemoQuickFillBtn = "ডিফল্ট ডেমো ইমেইল"
    override val authDemoSignInBtn = "ডেমো ইমেইল দিয়ে লগিন করুন"
    override val authDemoHelperNote =
      "রিয়েল ইমেইল ছাড়াই অ্যাপের সব SMS অটোমেশন, OTP পিয়ারিং, ওয়েববুক ও ডেমো টেস্ট ফাংশান ব্যবহার করতে পারবেন।"
    override val authDemoInvalidEmailError =
      "অনুগ্রহ করে সঠিক ইমেইল ফরম্যাট লিখুন (যেমন: demo@smssender.app)"
    override val demoModeTitle = "ডেমো অ্যাকাউন্ট সক্রিয়"
    override val demoModeBadge = "ডেমো মোড"
    override val demoModeSubtitle =
      "সব অটোমেশন ও ওয়েববুক ফাংশান লোকাল মোডে চালু আছে। ক্লাউড ব্যাকআপ ও সিঙ্ক চালু করতে চাইলে Google দিয়ে কানেক্ট করুন।"
    override val demoUpgradeGoogleBtn = "Google ক্লাউড কানেক্ট"
    override val webhookScreenTitle = "ওয়েববুক সেটিংস"
    override val webhookScreenSubtitle =
      "আগত SMS স্বয়ংক্রিয়ভাবে বাহ্যিক ওয়েব সার্ভারে পাঠাতে কাস্টম HTTP POST এন্ডপয়েন্ট ও হেডার সেট করুন।"
    override val webhookOpenSettingsBtn = "ওয়েববুক সেটিংস"
    override val webhookEndpointsSectionTitle = "HTTP POST এন্ডপয়েন্টসমূহ"
    override val webhookEndpointsCountFormat = "%dটি সক্রিয় / %dটি মোট"
    override val webhookAddEndpointBtn = "নতুন এন্ডপয়েন্ট"
    override val webhookEditEndpointTitle = "ওয়েববুক এন্ডপয়েন্ট সম্পাদনা"
    override val webhookNewEndpointTitle = "নতুন HTTP POST এন্ডপয়েন্ট"
    override val webhookEmptyTitle = "কোনো HTTP POST এন্ডপয়েন্ট যুক্ত করা হয়নি"
    override val webhookEmptySubtitle =
      "আপনার সার্ভার, Zapier, n8n, Slack বা কাস্টম API লিংক যুক্ত করুন — SMS এলেই JSON আকারে HTTP POST চলে যাবে।"
    override val webhookEndpointNameLabel = "এন্ডপয়েন্টের নাম"
    override val webhookEndpointNameHint = "যেমন: My Server API / Slack Hook"
    override val webhookEndpointUrlLabel = "HTTP POST এন্ডপয়েন্ট URL"
    override val webhookEndpointUrlHint = "https://api.example.com/sms-webhook"
    override val webhookHttpsWarningText =
      "নিরাপত্তার জন্য HTTPS URL ব্যবহার করা উত্তম (HTTP ডেটা এনক্রিপ্টেড নয়)।"
    override val webhookInvalidUrlError =
      "অনুগ্রহ করে সঠিক http:// বা https:// URL লিখুন"
    override val webhookUseGlobalHeadersTitle = "গ্লোবাল অথ ও হেডার যুক্ত করুন"
    override val webhookUseGlobalHeadersDesc =
      "চালু রাখলে গ্লোবাল সিক্রেট টোকেন ও হেডারগুলো এই এন্ডপয়েন্টের সাথে স্বয়ংক্রিয়ভাবে যাবে"
    override val webhookEndpointHeadersTitle = "এই এন্ডপয়েন্টের কাস্টম HTTP হেডার"
    override val webhookGlobalHeadersTitle = "গ্লোবাল অথেনটিকেশন ও HTTP হেডার"
    override val webhookGlobalHeadersSubtitle =
      "সব ওয়েববুক ও এক্সটেনশন HTTP POST রিকোয়েস্টের সাথে এই হেডারগুলো পাঠানো হবে।"
    override val webhookHeaderNameLabel = "হেডার নাম"
    override val webhookHeaderValueLabel = "হেডার ভ্যালু"
    override val webhookAddHeaderBtn = "হেডার যোগ করুন"
    override val webhookInvalidHeaderNameError =
      "সঠিক হেডার নাম দিন (যেমন: X-API-Key, ফাঁকা বা Host/Content-Length নয়)"
    override val webhookEmptyHeadersHint = "কোনো কাস্টম হেডার যুক্ত করা হয়নি"
    override val webhookHeadersCountFormat = "%dটি হেডার"
    override val webhookTestPostBtn = "টেস্ট POST"
    override val webhookTestingLabel = "পাঠানো হচ্ছে..."
    override val webhookTestSuccessFormat = "সফল • HTTP %d (%d ms)"
    override val webhookTestFailedFormat = "ব্যর্থ • %s (%d ms)"
    override val webhookLastHttpBadgeFormat = "HTTP %d"
    override val webhookDeliveredCountFormat = "%dটি পাঠানো হয়েছে"
    override val webhookEndpointSavedToast = "ওয়েববুক এন্ডপয়েন্ট সেভ হয়েছে"
    override val webhookEndpointDeletedToast = "ওয়েববুক এন্ডপয়েন্ট মুছে ফেলা হয়েছে"
    override val webhookDeleteEndpointTitle = "এন্ডপয়েন্ট মুছে ফেলবেন?"
    override val webhookDeleteEndpointMessageFormat =
      "\"%s\" এন্ডপয়েন্টটি মুছে ফেললে এতে আর স্বয়ংক্রিয়ভাবে SMS ফরওয়ার্ড হবে না।"
    override val webhookFiltersOptionalTitle = "সিম ও SMS ফিল্টার (ঐচ্ছিক)"
    override val webhookOverrideJsonTitle = "কাস্টম JSON বডি ওভাররাইড (ঐচ্ছিক)"
    override val webhookOverrideJsonHint = "ফাঁকা রাখলে গ্লোবাল JSON টেমপ্লেট ব্যবহৃত হবে"
    override val webhookRetrySectionTitle = "ডেলিভারি ও অটো-রিসেন্ড কিউ"
    override val webhookRetryNowBtn = "এখনই রিসেন্ড করুন"
    override val webhookClearQueueBtn = "কিউ মুছুন"
    override val webhookBackContentDesc = "ফিরে যান"
    override val webhookMethodPostBadge = "POST"
    override val webhookGlobalHeadersIncludedBadge = "গ্লোবাল হেডার যুক্ত"
    override val webhookEndpointOnlyHeadersBadge = "শুধু এন্ডপয়েন্ট হেডার"
    override val webhookPairingSectionTitle = "ওয়েব লিংক OTP পিয়ারিং সিস্টেম"
    override val webhookPairingSectionSubtitle =
      "ওয়েব লিংকে OTP পাঠানোর জন্য পিয়ারিং সিস্টেম চালু করুন এবং আপনার পিয়ারিং নাম্বার বসান।"
    override val webhookPairingEnableTitle = "OTP পিয়ারিং সিস্টেম চালু করুন"
    override val webhookPairingEnableDesc =
      "চালু থাকলে প্রতিটি ওয়েব লিংক POST-এ পিয়ারিং নাম্বার (JSON ও X-Pairing-Number হেডার) যুক্ত হবে"
    override val webhookPairingNumberLabel = "পিয়ারিং নাম্বার (Pairing Number)"
    override val webhookPairingNumberHint = "যেমন: 482910 বা PAIR-101"
    override val webhookPairingGenerateBtn = "অটো নাম্বার"
    override val webhookPairingSaveBtn = "পিয়ারিং সেভ করুন"
    override val webhookPairingActiveBadgeFormat = "পিয়ারিং: %s"
    override val webhookPairingOffBadge = "পিয়ারিং বন্ধ"
    override val webhookPairingInvalidError =
      "সঠিক পিয়ারিং নাম্বার লিখুন (অন্তত ২ অক্ষর/সংখ্যা, যেমন: 482910 বা PAIR-101)"
    override val webhookPairingSavedToastFormat = "ওয়েব লিংক পিয়ারিং সিস্টেম চালু হয়েছে (%s)"
    override val webhookPairingDisabledToast = "ওয়েব লিংক পিয়ারিং সিস্টেম বন্ধ করা হয়েছে"
    override val webhookPairingHelperNote =
      "URL-এ {{pairingNumber}} বা {{pairingCode}} বসাতে পারেন — এছাড়াও JSON বডি ও X-Pairing-Number হেডারে স্বয়ংক্রিয়ভাবে যাবে।"
    override val webhookEndpointPairingTitle = "এই ওয়েব লিংকে OTP পিয়ারিং চালু করুন"
    override val webhookEndpointPairingDesc =
      "এই এন্ডপয়েন্টের জন্য আলাদা পিয়ারিং নাম্বার সেট করুন (ফাঁকা রাখলে গ্লোবাল পিয়ারিং নাম্বার যাবে)"
    override val webhookEndpointPairingFallbackHintFormat = "ফাঁকা রাখলে গ্লোবাল পিয়ারিং (%s) ব্যবহৃত হবে"
    override val webhookOnlyOtpTitle = "শুধুমাত্র OTP মেসেজ পাঠান"
    override val webhookOnlyOtpDesc =
      "চালু থাকলে মেসেজে ৪-৮ সংখ্যার OTP কোড থাকলেই কেবল এই ওয়েব লিংকে পাঠানো হবে"
    override val webhookOnlyOtpBadge = "শুধু OTP"
    override val authTabLogin = "লগিন"
    override val authTabRegister = "রেজিস্ট্রেশন"
    override val authTabRecover = "রিকভারি"
    override val authEmailLabel = "ইমেইল ঠিকানা"
    override val authEmailHint = "যেমন: name@example.com"
    override val authPasswordLabel = "পাসওয়ার্ড"
    override val authPasswordHint = "কমপক্ষে ৬ অক্ষরের পাসওয়ার্ড"
    override val authConfirmPasswordLabel = "পাসওয়ার্ড নিশ্চিত করুন"
    override val authNewPasswordLabel = "নতুন পাসওয়ার্ড"
    override val authFullNameLabel = "পূর্ণ নাম"
    override val authFullNameHint = "আপনার নাম লিখুন"
    override val authShowPasswordDesc = "পাসওয়ার্ড দেখুন"
    override val authHidePasswordDesc = "পাসওয়ার্ড লুকান"
    override val authLoginBtn = "ইমেইল ও পাসওয়ার্ড দিয়ে লগিন"
    override val authCreateAccountBtn = "নতুন অ্যাকাউন্ট তৈরি করুন"
    override val authForgotPasswordBtn = "পাসওয়ার্ড ভুলে গেছেন?"
    override val authNoAccountPrompt = "অ্যাকাউন্ট নেই?"
    override val authRegisterNowBtn = "রেজিস্ট্রেশন করুন"
    override val authHaveAccountPrompt = "আগে থেকেই অ্যাকাউন্ট আছে?"
    override val authBackToLoginBtn = "লগিনে ফিরে যান"
    override val authSecurityQuestionLabel = "পাসওয়ার্ড রিকভারি প্রশ্ন"
    override val authSecurityQuestion0 = "আপনার প্রিয় শহরের নাম কী?"
    override val authSecurityQuestion1 = "আপনার প্রথম স্কুলের নাম কী?"
    override val authSecurityQuestion2 = "আপনার প্রিয় খাবারের নাম কী?"
    override val authSecurityQuestion3 = "আপনার গোপন রিকভারি কোড বা শব্দ"
    override val authRecoveryAnswerLabel = "রিকভারি উত্তর / গোপন কোড"
    override val authRecoveryAnswerHint = "পাসওয়ার্ড ভুলে গেলে রিসেট করতে এটি লাগবে"
    override val authRecoveryHelperNote =
      "অ্যাকাউন্টের ইমেইল দিন, তারপর আপনার রিকভারি উত্তর যাচাই করে নতুন পাসওয়ার্ড সেট করুন।"
    override val authFindAccountBtn = "অ্যাকাউন্ট খুঁজুন"
    override val authResetPasswordBtn = "নতুন পাসওয়ার্ড সেট করুন"
    override val authChangeEmailBtn = "ইমেইল পরিবর্তন করুন"
    override val authOrOtherOptionsDivider = "অথবা অন্য মাধ্যমে লগিন"
    override val authDemoSectionToggle = "ডেমো ইমেইল দিয়ে তাৎক্ষণিক লগিন"
    override val authPasswordStrengthWeak = "দুর্বল (কমপক্ষে ৬ অক্ষর)"
    override val authPasswordStrengthFair = "মোটামুটি"
    override val authPasswordStrengthGood = "ভালো"
    override val authPasswordStrengthStrong = "শক্তিশালী"
    override val authErrInvalidEmail = "অনুগ্রহ করে সঠিক ইমেইল ঠিকানা লিখুন।"
    override val authErrEmptyName = "অনুগ্রহ করে আপনার নাম লিখুন।"
    override val authErrWeakPassword = "পাসওয়ার্ড কমপক্ষে ৬ অক্ষরের হতে হবে।"
    override val authErrPasswordMismatch = "দুই ঘরের পাসওয়ার্ড এক নয়।"
    override val authErrEmptyRecoveryAnswer = "কমপক্ষে ২ অক্ষরের রিকভারি উত্তর লিখুন।"
    override val authErrAccountExists = "এই ইমেইলে আগেই অ্যাকাউন্ট রয়েছে। সরাসরি লগিন করুন।"
    override val authErrAccountNotFound =
      "এই ইমেইলে কোনো অ্যাকাউন্ট পাওয়া যায়নি। নতুন অ্যাকাউন্ট তৈরি করতে রেজিস্ট্রেশন করুন।"
    override val authErrWrongPasswordFormat = "পাসওয়ার্ড সঠিক নয়। আর %d বার চেষ্টা করতে পারবেন।"
    override val authErrWrongRecoveryFormat =
      "রিকভারি উত্তর মেলেনি। আর %d বার চেষ্টা করতে পারবেন।"
    override val authErrAccountLockedFormat =
      "অনেকবার ভুল চেষ্টার কারণে সাময়িকভাবে লক আছে। %d সেকেন্ড পর আবার চেষ্টা করুন।"
    override val authPasswordResetSuccessMsg =
      "পাসওয়ার্ড সফলভাবে রিসেট হয়েছে! এখন নতুন পাসওয়ার্ড দিয়ে লগিন করুন।"
    override val authRegisterSuccessMsg = "অ্যাকাউন্ট সফলভাবে তৈরি হয়েছে!"
    override val emailAccountBadge = "ইমেইল অ্যাকাউন্ট"
    override val emailAccountTitle = "ইমেইল অ্যাকাউন্ট সক্রিয়"
    override val emailAccountSubtitle =
      "আপনার পাসওয়ার্ড সুরক্ষিতভাবে সংরক্ষিত আছে এবং সব অটোমেশন চালু রয়েছে। ক্লাউড ব্যাকআপ ও সিঙ্ক চালু করতে চাইলে Google যুক্ত করতে পারেন।"
    override val selectOneOrMoreChannelsHint =
      "একসাথে এক বা একাধিক মাধ্যম সিলেক্ট করুন — নির্ধারিত সময়ে সব মাধ্যমেই পাঠানো হবে"
    override val selectedChannelsCountFormat = "%dটি মাধ্যম সিলেক্টেড"
    override val validationSelectAtLeastOneChannel = "কমপক্ষে ১টি পাঠানোর মাধ্যম সিলেক্ট করুন।"
    override val multiChannelDispatchSummaryToastFormat =
      "%d/%d টি মাধ্যমে পাঠানো হয়েছে — লগে বিস্তারিত স্ট্যাটাস দেখুন"
    override val waBgSavedToast = "ব্যাকগ্রাউন্ড WhatsApp সেটিংস সংরক্ষিত হয়েছে"
    override val waBgInvalidTestPhoneToast = "টেস্ট পাঠানোর জন্য সঠিক WhatsApp নম্বর দিন"
    override val waBgSendSuccessToast = "ব্যাকগ্রাউন্ড থেকে সরাসরি WhatsApp-এ পাঠানো হয়েছে"
    override val waBgSendFailedToastFormat = "পাঠানো ব্যর্থ: %s"
    override val waBgActiveBannerTitle = "ব্যাকগ্রাউন্ড WhatsApp ডাইরেক্ট সেন্ড চালু"
    override val waBgActiveBannerDesc =
      "ডিভাইসের WhatsApp অ্যাপে না ঢুকেই সরাসরি ব্যাকগ্রাউন্ড থেকে প্রাপকের WhatsApp-এ যাবে ও লগে স্ট্যাটাস দেখা যাবে।"
    override val waBgInactiveBannerTitle = "WhatsApp ব্যাকগ্রাউন্ড সেন্ড সেটআপ করুন"
    override val waBgInactiveBannerDesc =
      "অ্যাপ না খুলে ব্যাকগ্রাউন্ড থেকেই সরাসরি WhatsApp-এ পাঠাতে চাইলে সেটিংস থেকে Cloud API / Gateway যুক্ত করুন।"
    override val waBgConfigureBtn = "সেটআপ করুন"
    override val waBgCardTitle = "ব্যাকগ্রাউন্ড WhatsApp ডাইরেক্ট সেন্ড"
    override val waBgCardSubtitle =
      "ডিভাইসের WhatsApp অ্যাপে প্রবেশ না করেই অ্যাপের ব্যাকগ্রাউন্ড থেকে সরাসরি প্রাপকের WhatsApp-এ মেসেজ ও ফরওয়ার্ড পাঠান এবং ডেলিভারি স্ট্যাটাস দেখুন।"
    override val waBgEnableSwitchTitle = "ব্যাকগ্রাউন্ড WhatsApp সেন্ড চালু করুন"
    override val waBgEnableSwitchDesc =
      "চালু থাকলে WhatsApp ফরওয়ার্ড বা অটো মেসেজ পাঠালে ডিভাইসের WhatsApp খুলবে না, সরাসরি ব্যাকগ্রাউন্ড API দিয়ে যাবে।"
    override val waBgProviderLabel = "ব্যাকগ্রাউন্ড কানেকশন মাধ্যম"
    override val waBgProviderMetaCloud = "Meta Cloud API"
    override val waBgProviderCustomGateway = "কাস্টম গেটওয়ে"
    override val waBgPhoneNumberIdLabel = "WhatsApp Phone Number ID"
    override val waBgPhoneNumberIdHint = "যেমন: 109876543210987"
    override val waBgAccessTokenLabel = "API Access Token / Secret"
    override val waBgAccessTokenHint = "Meta Permanent Token অথবা Gateway Token"
    override val waBgApiVersionLabel = "Graph API ভার্সন"
    override val waBgGatewayUrlLabel = "কাস্টম WhatsApp গেটওয়ে HTTPS URL"
    override val waBgGatewayUrlHint = "https://your-gateway.example.com/send-whatsapp"
    override val waBgAuthHeaderLabel = "অথেনটিকেশন হেডার নাম"
    override val waBgSaveConfigBtn = "ব্যাকগ্রাউন্ড WhatsApp সংরক্ষণ করুন"
    override val waBgStatusReady = "ব্যাকগ্রাউন্ড রেডি"
    override val waBgStatusNeedsSetup = "তথ্য দিন"
    override val waBgStatusOff = "বন্ধ"
    override val waBgTestSectionTitle = "লাইভ ব্যাকগ্রাউন্ড টেস্ট ও ডেলিভারি স্ট্যাটাস"
    override val waBgTestPhoneLabel = "প্রাপকের WhatsApp নম্বর"
    override val waBgTestMessageLabel = "টেস্ট মেসেজ"
    override val waBgTestSendBtn = "ব্যাকগ্রাউন্ডে টেস্ট পাঠান"
    override val waBgTestSending = "ব্যাকগ্রাউন্ডে পাঠানো হচ্ছে..."
    override val waBgStatusAccepted = "সফলভাবে গেছে"
    override val waBgStatusFailed = "ব্যর্থ হয়েছে"
    override val waBgSetupGuideNote =
      "Meta WhatsApp Business Cloud API (developers.facebook.com) অথবা আপনার নিজস্ব WhatsApp Bridge/Gateway HTTPS লিংক যুক্ত করলে ডিভাইসের WhatsApp অ্যাপ ছাড়াই সরাসরি প্রাপকের WhatsApp-এ ডেলিভারি হবে এবং প্রতিটি মেসেজের স্ট্যাটাস লগে দেখা যাবে।"
    override val waBgBadgeShort = "ব্যাকগ্রাউন্ড WA চালু"
    override val webhookReceiverPairingLabel = "ওয়েব রিসিভার পিয়ারিং নাম্বার / কোড"
    override val webhookReceiverPairingHint = "ওয়েবে রিসিভারের দেওয়া পিয়ারিং নাম্বার বসান (যেমন: 482910)"
    override val webhookReceiverPairingHelper =
      "OTP ফরওয়ার্ড হওয়া ওয়েব লিংকে রিসিভারের দেওয়া পিয়ারিং নাম্বারটি এখানে বসান।"
    override val webhookJsonPreviewHiddenHint = "JSON কোড দেখতে ডানদিকের (i) বাটনে ক্লিক করুন"
    override val webhookJsonInfoShowDesc = "JSON কোড দেখান"
    override val webhookJsonInfoHideDesc = "JSON কোড লুকান"
    override val dashWelcomeAccountFormat = "স্বাগতম, %s"
    override val simNumberUnavailableLabel = "নাম্বার পাওয়া যায়নি"
  }

  object English : AppStrings() {
    override val appTitle = "Sms Sender"
    override val subtitleTagline = "Auto Messaging & SMS Forwarder"
    override val tabHome = "Home"
    override val tabAutomate = "Auto"
    override val tabLogs = "Logs"
    override val tabContacts = "Contacts"
    override val tabSettings = "Settings"
    override val tabSchedules = "Schedule"
    override val tabSmsForward = "SMS"
    override val tabAccounts = "Accounts"
    override val tabSetupAndLogs = "Setup"
    override val dashboardGreeting = "Automation Dashboard"
    override val quickActionsTitle = "Quick Actions"
    override val quickNavigationTitle = "Jump To Section"
    override val recentIncomingSmsTitle = "Recent Incoming SMS"
    override val upcomingSchedulesTitle = "Active Scheduled Messages"
    override val viewAll = "View All"
    override val incomingSmsCountLabel = "Incoming SMS"
    override val newScheduleShort = "Auto Msg"
    override val newSmsRuleShort = "New SMS"
    override val addAccountShort = "Account"
    override val newAutoMessage = "New Auto Message"
    override val newSmsRule = "New SMS Settings"
    override val addAccount = "Add Account"
    override val activeRulesLabel = "Active SMS Settings"
    override val sentCountLabel = "Auto-Sent"
    override val savedAccountsLabel = "Saved Accounts"
    override val autoSendReady = "Auto-Send Active — scheduled messages will send automatically"
    override val autoSendNeedsSetup = "Enable Accessibility Service for hands-free auto-sending"
    override val setupNow = "Setup"
    override val filterAll = "All"
    override val filterActive = "Active"
    override val filterSent = "Completed"
    override val emptySchedulesTitle = "No scheduled messages yet"
    override val emptySchedulesBody =
      "Select a recipient and delivery medium, write your message, and pick a time to automate delivery."
    override val emptySmsRulesTitle = "No SMS forwarding settings yet"
    override val emptySmsRulesBody =
      "Choose where incoming SMS should forward: WhatsApp, SMS, imo, Telegram, Messenger, Viber, Email, or Web Link."
    override val emptyAccountsTitle = "No accounts configured"
    override val emptyAccountsBody =
      "Save recipient phone numbers, Telegram usernames, and emails here for quick scheduling or forwarding."
    override val emptyLogsTitle = "No delivery logs yet"
    override val emptyLogsBody = "Every scheduled send and forwarded SMS appears here with its status."
    override val sendNow = "Send Now"
    override val testForwardBtn = "Test Forward"
    override val edit = "Edit"
    override val delete = "Delete"
    override val scheduleForAccount = "Schedule Message"
    override val recipientNameLabel = "Recipient Name"
    override val mobileNumberLabel = "Mobile Number"
    override val phoneNumberLabel = "Mobile / WhatsApp Number"
    override val phoneHint = "e.g. 01712345678"
    override val countryCodeLabel = "Code"
    override val whatsAppAppLabel = "WhatsApp Edition"
    override val whatsAppPersonal = "WhatsApp"
    override val whatsAppBusiness = "WA Business"
    override val deliveryMediumLabel = "Delivery Medium"
    override val channelWhatsApp = "WhatsApp"
    override val channelWaBusiness = "WA Business"
    override val channelSms = "SMS (SIM)"
    override val channelImo = "imo"
    override val channelTelegram = "Telegram"
    override val channelMessenger = "Messenger"
    override val channelViber = "Viber"
    override val channelEmail = "Email"
    override val channelWebhook = "Web Link"
    override val whatsAppPhoneLabel = "WhatsApp Number"
    override val smsPhoneLabel = "SIM SMS Number"
    override val imoPhoneLabel = "imo Number"
    override val telegramPhoneLabel = "Telegram Number"
    override val messengerTargetLabel = "Messenger Number / Username"
    override val messengerTargetHint = "e.g. 01712345678 or username"
    override val viberPhoneLabel = "Viber Number"
    override val targetEmailLabel = "Target Email Address"
    override val targetEmailHint = "e.g. name@example.com"
    override val targetWebhookLabel = "Web Link URL (Webhook)"
    override val targetWebhookHint = "e.g. https://example.com/sms-webhook"
    override val telegramHandleLabel = "Telegram Username (optional)"
    override val telegramHandleHint = "e.g. @username (falls back to number)"
    override val channelInstalledLabel = "Installed"
    override val channelNotInstalledLabel = "Not installed"
    override val channelReadyLabel = "Ready"
    override val noteLabel = "Note (optional)"
    override val pickFromContacts = "Pick from Contacts"
    override val saveAccount = "Save Account"
    override val cancel = "Cancel"
    override val saveSchedule = "Save Schedule"
    override val saveRule = "Save Settings"
    override val createScheduleTitle = "Schedule Auto Message"
    override val editScheduleTitle = "Edit Auto Message"
    override val createSmsRuleTitle = "New SMS Settings"
    override val editSmsRuleTitle = "Edit SMS Settings"
    override val ruleNameLabel = "Setting Name (optional)"
    override val ruleNameHint = "e.g. Bank Alerts or Office SMS"
    override val selectAccountLabel = "Choose Saved Account"
    override val orEnterNumber = "Or enter recipient details"
    override val messageContentLabel = "Message Text"
    override val messagePlaceholder = "Write the message to send automatically..."
    override val scheduleDateTimeLabel = "Delivery Date & Time"
    override val pickDate = "Date"
    override val pickTime = "Time"
    override val quickPresetsLabel = "Quick Time"
    override val presetIn1Min = "In 1 min"
    override val presetIn15Min = "In 15 min"
    override val presetIn1Hour = "In 1 hour"
    override val presetTomorrow9Am = "Tomorrow 9 AM"
    override val repeatLabel = "Repeat"
    override val autoTapTitle = "Auto-tap Send button"
    override val autoTapDesc = "Uses Accessibility Service to tap Send automatically in WhatsApp & Telegram"
    override val forwardChannelsLabel = "Forwarding Mediums"
    override val forwardToWhatsAppLabel = "Forward to WhatsApp / WA Business"
    override val forwardViaSmsLabel = "Forward via SIM SMS"
    override val forwardViaSmsDesc = "Sends an SMS copy from your SIM directly to the target phone number"
    override val senderFilterLabel = "Filter by Sender (optional)"
    override val senderFilterHint = "Leave blank for all senders (e.g. bKash, +88017)"
    override val keywordFilterLabel = "Filter by Keyword (optional)"
    override val keywordFilterHint = "e.g. OTP, Bank, Alert (comma separated)"
    override val includeSenderHeaderTitle = "Include original sender"
    override val includeSenderHeaderDesc = "Adds who sent the SMS at the top of the forwarded message"
    override val allIncomingSmsBadge = "All Incoming SMS"
    override val forwardedCountFormat = "Forwarded: %d times"
    override val smsPermissionActive = "SMS Listener Active — incoming SMS will auto-forward"
    override val smsPermissionMissing = "Grant SMS permission to detect incoming SMS on your phone"
    override val grantSmsPermissionBtn = "Grant"
    override val smsReceiveTitle = "Incoming SMS Access (READ_SMS & RECEIVE_SMS)"
    override val smsReceiveGrantedDesc = "Allowed — incoming SMS messages trigger matching SMS settings"
    override val smsReceiveDeniedDesc = "Grant READ_SMS & RECEIVE_SMS to intercept incoming text messages"
    override val setupChecklistTitle = "Automation Readiness"
    override val accessibilityTitle = "Accessibility Auto-Send Service"
    override val accessibilityEnabledDesc = "Enabled — supported messages tap Send automatically"
    override val accessibilityDisabledDesc = "Disabled — enable for hands-free automatic sending"
    override val enableAccessibilityBtn = "Enable"
    override val exactAlarmTitle = "Exact Alarm Timing"
    override val exactAlarmGrantedDesc = "Allowed — messages trigger at the exact scheduled minute"
    override val exactAlarmDeniedDesc = "Grant Exact Alarm access for precise delivery timing"
    override val allowExactAlarmBtn = "Allow"
    override val notificationsTitle = "Notification Alerts"
    override val notificationsGrantedDesc = "Allowed — you receive delivery confirmations and fallback prompts"
    override val notificationsDeniedDesc = "Allow notifications for background alerts and status"
    override val allowNotificationsBtn = "Allow"
    override val whatsAppInstallTitle = "Messaging & Email Apps Check"
    override val whatsAppInstalledDesc = "WhatsApp is installed; imo, Telegram, Messenger, Viber & Email supported"
    override val whatsAppMissingDesc = "WhatsApp was not detected; other installed channels still work"
    override val autoReturnTitle = "Return after sending"
    override val autoReturnDesc = "Automatically navigate back after tapping Send"
    override val languageTitle = "App Language / অ্যাপের ভাষা"
    override val logsSectionTitle = "Message Delivery Log"
    override val clearLogsBtn = "Clear Logs"
    override val disclosureTitle = "Accessibility Service Disclosure"
    override val disclosureBody =
      "SMS- Sender uses Android Accessibility Service strictly to tap the 'Send' button when your own scheduled or SMS-forwarded message triggers.\n\n• It never reads, logs, or transmits your private chats or personal data.\n• It activates only during the brief window of a triggered send.\n• You can disable it anytime in Android Settings."
    override val disclosureAgree = "I Understand, Open Settings"
    override val disclosureLater = "Not Now"
    override val validationMissingNameOrPhone = "Please enter a valid recipient phone number"
    override val validationMissingEmail = "Please enter a valid email address"
    override val validationMissingWebhook =
      "Please enter a valid Web Link URL (e.g. https://example.com/webhook)"
    override val validationMissingMessage = "Please enter a message to send"
    override val validationMissingChannel =
      "Enable at least one medium (WhatsApp, SMS, imo, Telegram, Messenger, Viber, Email, or Web Link)"
    override val validationMissingChannelTargetFormat = "Please enter a valid number or target for %s"
    override val whatsAppNotFoundToast = "WhatsApp is not installed on this phone"
    override val channelNotFoundFormat = "%s is not installed or configured on this phone"
    override val messageTriggeredToast = "Launching selected channel to send"
    override val smsTestTriggeredToast = "Running test SMS forward"
    override val webhookSendSuccessToast = "Message sent to Web Link successfully"
    override val webhookSendFailedToastFormat = "Failed to send to Web Link: %s"
    override val smsPermissionGrantedToast = "SMS read and receive permissions granted"
    override val smsPermissionDeniedToast = "SMS permission denied — enable it in App Settings to intercept SMS"
    override val smsTabInbox = "Incoming SMS"
    override val smsTabRules = "SMS Settings"
    override val refreshInboxBtn = "Refresh"
    override val emptyIncomingSmsTitle = "No incoming SMS yet"
    override val emptyIncomingSmsBody =
      "Once SMS permissions are granted, incoming messages on your phone and their delivery status appear here."
    override val forwardSmsNowBtn = "Forward Now"
    override val resendSmsBtn = "Resend"
    override val noActiveRuleToast = "Please create or enable an SMS setting first"
    override val logsFilterSuccess = "Success"
    override val logsFilterFailed = "Failed"
    override val totalLogsLabel = "Message Logs"
    override val settingsTitle = "Settings & Permissions"
    override val installedAppsSectionTitle = "Channel Availability"
    override val preferencesSectionTitle = "Preferences"
    override val searchContactsHint = "Search by name, phone, or email..."
    override val contactsCountFormat = "Total Contacts: %d"
    override val contactPlatformLabel = "Preferred Platform"
    override val allPlatformsFilter = "All Platforms"
    override val editAccountTitle = "Edit Contact"
    override val noMatchingContactsTitle = "No matching contacts"
    override val noMatchingContactsBody = "Try searching with a different name, phone number, or platform."
    override val clearFiltersBtn = "Clear Search"
    override val openSettingsBtn = "Settings"
    override val deliveryDateLabel = "Date"
    override val deliveryTimeLabel = "Time"
    override val logsTotalLabel = "Total"
    override val logsDeliveredLabel = "Delivered"
    override val logsSearchHint = "Search recipient, number, or text..."
    override val deliveryStatusDetailLabel = "Status Details"
    override val retryBtn = "Retry"
    override val retryingMessageToast = "Retrying message delivery..."
    override val filterRulesScreenTitle = "SMS Settings"
    override val filterRulesShort = "SMS Settings"
    override val filterRulesSubtitle =
      "Only incoming SMS from matching senders containing your required keywords will auto-forward to configured platforms."
    override val filterRulesSearchHint = "Search SMS settings, senders, or keywords..."
    override val filterModeAll = "All Settings"
    override val filterModeActive = "Active"
    override val filterModeStrict = "Filtered"
    override val ruleConditionSenderLabel = "IF Sender matches"
    override val ruleConditionKeywordLabel = "AND Contains keyword"
    override val ruleConditionAnySender = "Any Sender"
    override val ruleConditionAnyKeyword = "Any Keyword"
    override val ruleActionForwardLabel = "THEN Forward to"
    override val ruleSimulatorTitle = "Live Filter Tester"
    override val ruleSimulatorDesc = "Test a sample sender and SMS message to preview which SMS settings trigger."
    override val sampleSenderLabel = "Sample Sender"
    override val sampleSenderHint = "e.g. bKash or +8801712345678"
    override val sampleBodyLabel = "Sample SMS Message"
    override val sampleBodyHint = "e.g. You received Tk 500 Cash In"
    override val simulatorMatchedFormat = "%d active setting(s) matched"
    override val simulatorNoMatch = "No active SMS setting matched — SMS will not be forwarded"
    override val addSenderTokenHint = "Add sender (e.g. bKash, Bank)"
    override val addKeywordTokenHint = "Add keyword (e.g. OTP, Cash In)"
    override val addTokenBtn = "Add"
    override val strictFilterCountLabel = "Filtered"
    override val openFilterRulesBtn = "Open SMS Filters & Tester"
    override val noMatchingRulesTitle = "No matching SMS settings"
    override val noMatchingRulesBody = "Try another keyword or sender, or clear active filters."
    override val quickTestSendFab = "Test Send"
    override val quickTestSendTitle = "Quick Test Message"
    override val quickTestSendSubtitle =
      "Select a saved contact and platform to trigger an immediate test send."
    override val quickTestDefaultMessage = "Test message sent from SMS- Sender."
    override val sendTestMessageBtn = "Send Test Message"
    override val noContactsForTestTitle = "No saved contacts yet"
    override val noContactsForTestBody =
      "Add at least one contact first to trigger a quick manual test send."
    override val simSlotLabel = "Incoming SIM Card"
    override val simSlotAll = "All SIMs"
    override val simSlot1 = "SIM 1"
    override val simSlot2 = "SIM 2"
    override val simSlotConditionLabel = "IF Received on SIM"
    override val simSlotRouteSummaryAll = "SMS from both SIM 1 & SIM 2 will forward"
    override val simSlotRouteSummary1 = "Only SMS received on SIM 1 will forward"
    override val simSlotRouteSummary2 = "Only SMS received on SIM 2 will forward"
    override val dualSimPermissionHint = "Grant SIM/Phone access to accurately separate SIM 1 & SIM 2"
    override val grantDualSimPermissionBtn = "Allow SIM Access"
    override val sampleSimLabel = "Sample SIM"
    override val simPermissionTitle = "Dual-SIM Detection (READ_PHONE_STATE)"
    override val simPermissionGrantedDesc = "Allowed — SIM 1 & SIM 2 incoming SMS can be routed separately"
    override val simPermissionDeniedDesc = "Grant Phone/SIM access to accurately separate SIM 1 & SIM 2"
    override val simMonitoringSectionTitle = "SIM Card Monitoring"
    override val simMonitoringSubtitle =
      "Toggle which SIM slots are monitored for incoming SMS auto-forwarding."
    override val monitorSim1Title = "Monitor SIM 1"
    override val monitorSim1EnabledDesc = "Incoming SMS on SIM 1 will trigger matching auto-forward settings"
    override val monitorSim1DisabledDesc = "Auto-forwarding for SIM 1 incoming SMS is paused"
    override val monitorSim2Title = "Monitor SIM 2"
    override val monitorSim2EnabledDesc = "Incoming SMS on SIM 2 will trigger matching auto-forward settings"
    override val monitorSim2DisabledDesc = "Auto-forwarding for SIM 2 incoming SMS is paused"
    override val simMonitoringAllPausedHint =
      "Both SIM 1 and SIM 2 are off — automatic SMS forwarding is currently paused."
    override val contactsSubTabContacts = "Contacts"
    override val contactsSubTabGroups = "Groups"
    override val createGroupBtn = "New Group"
    override val createGroupTitle = "New Contact Group"
    override val editGroupTitle = "Edit Contact Group"
    override val groupNameLabel = "Group Name"
    override val groupNameHint = "e.g. Family, Office, VIP"
    override val groupDescriptionLabel = "Description (optional)"
    override val groupMembersLabel = "Select Group Members"
    override val saveGroupBtn = "Save Group"
    override val assignGroupsLabel = "Assign to Groups (optional)"
    override val allGroupsFilter = "All Groups"
    override val emptyGroupsTitle = "No contact groups yet"
    override val emptyGroupsBody =
      "Organize contacts into groups like Family or Team to forward messages to everyone at once."
    override val groupMembersCountFormat = "%d member(s)"
    override val sendToGroupBtn = "Forward to Group"
    override val sendToGroupTitle = "Forward to Entire Group"
    override val sendToGroupSubtitleFormat =
      "Send this message to '%s' (%d member(s)) at once."
    override val groupChannelModePreferred = "Each contact's preferred platform"
    override val groupMessageSentToastFormat = "Sending to group '%s' (%d contacts)"
    override val validationMissingGroupName = "Please enter a group name"
    override val validationMissingGroupTarget = "Please select a contact group"
    override val targetModeSingleLabel = "Single Contact"
    override val targetModeGroupLabel = "Contact Group"
    override val selectGroupLabel = "Choose Contact Group"
    override val groupTargetBadgeFormat = "Group: %s (%d)"
    override val noContactsForGroupHint = "Add contacts first to organize them into this group."
    override val groupForwardEmptyMembersError = "This group has no members yet"
    override val confirmOk = "OK"
    override val deleteConfirmTitle = "Confirm Delete"
    override val deleteItemConfirmBodyFormat = "Are you sure you want to delete '%s'?"
    override val clearAllConfirmTitle = "Clear All?"
    override val clearLogsConfirmBody = "All delivery logs will be permanently deleted."
    override val clearInboxBtn = "Clear Inbox"
    override val clearInboxConfirmBody = "All saved incoming SMS items will be cleared from the app."
    override val copyBtn = "Copy"
    override val copiedToClipboardToast = "Copied to clipboard"
    override val searchIncomingSmsHint = "Search sender or SMS message..."
    override val selectAllBtn = "Select All"
    override val clearSelectionBtn = "Clear"
    override val defaultCountryCodeTitle = "Default Country Code"
    override val defaultCountryCodeDesc = "Automatically prepended when saving local phone numbers"
    override val setupProgressFormat = "Automation Readiness: %d / %d ready"
    override val setupAllReadyBadge = "All permissions & services ready"
    override val groupRuleEmptyMembersWarning = "Note: This group currently has 0 members."
    override val groupChannelReadyFormat = "%d of %d members have details for this channel"
    override val groupSendResultToastFormat = "Group '%s': dispatched to %d member(s)"
    override val groupSendResultWithFailedToastFormat = "Group '%s': %d sent, %d skipped/failed"
    override val quickTemplatesLabel = "Quick Templates"
    override val openAppInfoBtn = "Open App Info"
    override val restrictedSettingsTitle = "SMS or Accessibility blocked?"
    override val restrictedSettingsGuide =
      "On Android 13+ phones, sideloaded APKs lock SMS & Accessibility under Restricted Settings. Fix: tap 'Open App Info' > top-right (⋮) menu > 'Allow restricted settings', then enable SMS & Accessibility."
    override val scheduleActionModeLabel = "Automation Mode"
    override val scheduleModeWriteMessage = "Write Message"
    override val scheduleModeForwardSms = "Incoming SMS Forward"
    override val forwardIncomingSimTitle = "Forward Incoming SMS by SIM"
    override val forwardIncomingSim1Desc = "Automatically forward SMS received on SIM 1"
    override val forwardIncomingSim2Desc = "Automatically forward SMS received on SIM 2"
    override val validationSelectAtLeastOneSim = "Please select at least SIM 1 or SIM 2"
    override val saveIncomingForwardBtn = "Save Auto Forward"
    override val incomingForwardRuleSavedToast = "Incoming auto-forward rule saved"
    override val incomingSourceWhatsApp = "WhatsApp"
    override val incomingSourceWaBusiness = "WA Business"
    override val notificationListenerTitle = "WhatsApp Notification Access"
    override val notificationListenerGrantedDesc =
      "Reads incoming WhatsApp & WA Business notifications to forward without SIM SMS permissions."
    override val notificationListenerDeniedDesc =
      "Enable Notification Access to auto-forward incoming WhatsApp messages without SIM SMS."
    override val grantNotificationListenerBtn = "Allow Access"
    override val monitorWhatsAppTitle = "WhatsApp Auto-Forwarding"
    override val monitorWhatsAppEnabledDesc =
      "Incoming WhatsApp & WA Business messages will be forwarded automatically"
    override val monitorWhatsAppDisabledDesc =
      "Incoming WhatsApp message auto-forwarding is paused"
    override val forwardSourceSimSms = "SIM SMS"
    override val forwardSourceWhatsApp = "WhatsApp"
    override val whatsAppForwardRouteSummary =
      "Forwards incoming WhatsApp & WA Business messages without needing SIM SMS permissions (keep notifications enabled)."
    override val whatsAppPermissionHint =
      "Grant Notification Access so the app can read incoming WhatsApp messages."
    override val webhookAutoRetryTitle = "Web Link Auto-Retry"
    override val webhookAutoRetryEnabledDesc =
      "ON — automatically retries failed Web Link deliveries in the background"
    override val webhookAutoRetryDisabledDesc =
      "OFF — failed Web Link sends will wait for manual retry"
    override val webhookPendingRetriesFormat = "Pending Retries: %d"
    override val retryNowBtn = "Retry Now"
    override val clearQueueBtn = "Clear Queue"
    override val webhookRetryNonePendingToast = "No pending Web Link retries"
    override val webhookApiConfigTitle = "Web Link & Extension API Settings"
    override val webhookApiConfigSubtitle =
      "Configure a secret token, custom HTTP headers, and custom JSON payload format for your web extension or server."
    override val webhookApiConfigBtn = "Headers & JSON"
    override val webhookApiConfiguredBadge = "Custom API Active"
    override val webhookAuthHeaderLabel = "Auth Header Name"
    override val webhookSecretTokenLabel = "Secret Token / API Key (optional)"
    override val webhookSecretTokenHint = "e.g. Bearer your_secret_token"
    override val webhookCustomHeadersLabel = "Extra Custom Headers (one per line)"
    override val webhookCustomHeadersHint = "e.g.\nX-Extension-Id: my-chrome-ext\nX-Source: android"
    override val webhookJsonTemplateLabel = "Custom JSON Payload (leave blank for default)"
    override val webhookJsonTemplateHint = "{\"sender\":\"{{sender}}\",\"otp\":\"{{otp}}\"}"
    override val webhookPresetDefault = "Default JSON"
    override val webhookPresetExtensionOtp = "Extension + OTP"
    override val webhookPresetSimpleText = "Simple Text"
    override val webhookInsertPlaceholderLabel = "Tap to insert variable"
    override val webhookJsonPreviewLabel = "Live JSON Preview"
    override val webhookJsonValidLabel = "Valid JSON"
    override val webhookJsonInvalidError = "Invalid JSON syntax — please check braces and quotes"
    override val webhookSaveConfigBtn = "Save API Settings"
    override val webhookResetConfigBtn = "Reset"
    override val webhookConfigSavedToast = "Web Link API & JSON settings saved"
    override val statusOnShort = "ON"
    override val statusOffShort = "OFF"
    override val dashStatusAutoSendLabel = "Auto-Send"
    override val dashStatusSmsLabel = "SMS"
    override val dashStatusWhatsAppLabel = "WhatsApp"
    override val dashStatusAutoSendDesc =
      "Auto-Send (Accessibility Service): When enabled, it automatically taps the Send button in WhatsApp or Telegram without manual touch."
    override val dashStatusSmsDesc =
      "SMS Access (READ & RECEIVE SMS): Allows the app to detect incoming SIM 1 & SIM 2 SMS and OTPs in real time for instant auto-forwarding."
    override val dashStatusWhatsAppDesc =
      "WhatsApp Status: Confirms WhatsApp or WhatsApp Business is installed on this phone so scheduled and forwarded messages can be delivered."
    override val dashReadinessSummaryFormat = "%d/%d Ready"
    override val dashExtensionBannerTitle = "Multi-Profile OTP Router"
    override val dashExtensionBannerSubtitle =
      "Pair each browser profile with its pairing code to route specific OTPs accurately"
    override val dashExtensionCountFormat = "%d Active Profile(s)"
    override val newProfileShort = "OTP Profile"
    override val tabExtensionProfiles = "Profiles"
    override val extDefaultServerUrlLabel = "Default Extension Server URL (shared by profiles)"
    override val extDefaultServerUrlHint = "https://your-server.com/api/otp or .../otp/{{pairingCode}}"
    override val extSaveServerUrlBtn = "Save URL"
    override val extServerUrlSavedToast = "Default extension server URL saved"
    override val extNewProfileBtn = "New Profile"
    override val extCreateProfileTitle = "New Extension Profile"
    override val extEditProfileTitle = "Edit Extension Profile"
    override val extProfileNameLabel = "Profile Name"
    override val extProfileNameHint = "e.g. Profile 1 - Slot A"
    override val extPairingCodeLabel = "Pairing Code"
    override val extPairingCodeHint = "e.g. PAIR-101 from browser extension"
    override val extProfileWebhookOptionalLabel = "Custom Profile URL (optional)"
    override val extProfileWebhookOptionalHint =
      "Leave blank to use Default Server URL above. Supports {{pairingCode}} placeholder."
    override val extOnlyOtpTitle = "Only forward OTP messages"
    override val extOnlyOtpDesc =
      "When ON, only messages containing a 4-8 digit OTP code will route to this profile"
    override val extOnlyOtpBadge = "OTP Only"
    override val extKeywordFilterLabel = "Profile Match Keywords / Digits (optional)"
    override val extKeywordFilterHint =
      "e.g. 01711, BGDC123, AccountA (comma-separated to isolate profiles on same SIM)"
    override val extSaveProfileBtn = "Save Profile"
    override val extTestOtpBtn = "Test OTP"
    override val extTestOtpSentToastFormat = "Test OTP (482910) sent to '%s' [%s]"
    override val extTestOtpMissingUrlToast =
      "Set a Default Extension Server URL above or a Custom Profile URL first"
    override val extEmptyProfilesTitle = "No extension profiles yet"
    override val extEmptyProfilesBody =
      "Add a profile with each browser extension's pairing code and SIM/keyword filter so every OTP goes only to its matching profile."
    override val extValidationMissingNameOrCode =
      "Please enter both Profile Name and Pairing Code"
    override val extSearchHint = "Search profile name, pairing code, or keyword..."
    override val extRouteTesterTitle = "Live OTP Route Tester"
    override val extRouteTesterDesc =
      "Enter a sample SIM and SMS/OTP to verify which profile & pairing code will receive it."
    override val extRouteTesterMatchedFormat = "Routes to → %s"
    override val extRouteTesterNoMatch = "No active extension profile matched"
    override val extUsingDefaultUrlBadge = "Default URL"
    override val extOpenSettingsBtn = "Open Settings"
    override val extReceiveLinkLabel = "Extension Receive Link (Webhook URL)"
    override val extReceiveLinkHint = "https://your-extension.com/webhook (supports {{pairingCode}})"
    override val extReceiveLinkSupporting = "Leave blank to use the default server URL above."
    override val extProfileNameOptionalLabel = "Profile Name (optional)"
    override val extValidationMissingCode = "Please enter the extension's pairing number/code"
    override val extValidationMissingUrl = "Please enter a valid http:// or https:// receive link"
    override val extQuickSetupTip =
      "Paste your extension receive link & pairing number — OTPs auto-forward immediately."
    override val appUpdateSectionTitle = "App Updates"
    override val appUpdateSubtitle =
      "Check for new app releases directly inside the app and download updates without uninstalling."
    override val currentVersionLabel = "Installed Version"
    override val checkUpdateBtn = "Check for Update"
    override val checkingUpdateLabel = "Checking for updates..."
    override val updateUpToDateLabel = "You are on the latest version"
    override val updateAvailableBadge = "Update Ready"
    override val updateAvailableTitleFormat = "Version %s is available"
    override val updateNowBtn = "Update Now"
    override val updateReleaseNotesLabel = "What's New"
    override val updateConfigureUrlBtn = "Set Update Source"
    override val updateAutoCheckTitle = "Auto-check updates on launch"
    override val updateAutoCheckDesc =
      "Automatically check for newer releases when the app opens with internet"
    override val updateUrlDialogTitle = "App Update Source URL"
    override val updateUrlDialogDesc =
      "Paste your hosted update.json URL or GitHub Repository / Release URL. Whenever you publish a higher version, the app detects it automatically."
    override val updateUrlInputLabel = "Update JSON or GitHub URL"
    override val updateUrlInputHint = "https://github.com/user/repo or .../update.json"
    override val updateSampleJsonLabel = "Sample update.json format"
    override val updateCopySampleJsonBtn = "Copy Sample JSON"
    override val updateSaveUrlBtn = "Save & Check"
    override val updateUrlSavedToast = "Update source URL saved"
    override val updateNotConfiguredTitle = "Update source not set"
    override val updateNotConfiguredDesc =
      "Tap 'Set Update Source' below to add your update.json link or GitHub repository URL."
    override val updateNotConfiguredToast = "Please set an update JSON or GitHub URL first"
    override val updateNoInternetError = "No internet connection — please reconnect and try again"
    override val updateUpToDateToast = "Your app is already up to date"
    override val updateFoundToastFormat = "New update %s available!"
    override val updateCheckFailedToastFormat = "Update check failed: %s"
    override val updateOpenLinkFailedToast = "Could not open the update link"
    override val updateMandatoryBadge = "Required"
    override val dashUpdateBannerTitleFormat = "Update %s Available!"
    override val dashUpdateBannerSubtitle = "Tap to get the latest improvements and fixes"
    override val developerSectionTitle = "Developer Details"
    override val developerNameLabel = "Developer Name"
    override val developerRoleLabel = "Role / Bio"
    override val developerEmailLabel = "Email"
    override val developerPhoneLabel = "Phone / Support (optional)"
    override val developerWebsiteLabel = "Website / Portfolio (optional)"
    override val developerPackageLabel = "Package ID"
    override val developerEditBtn = "Edit"
    override val developerEditDialogTitle = "Edit Developer Details"
    override val developerSaveBtn = "Save Details"
    override val developerEmailActionBtn = "Email"
    override val developerCallActionBtn = "Call"
    override val developerWebsiteActionBtn = "Website"
    override val developerInfoSavedToast = "Developer details saved"
    override val developerActionUnavailableToast = "No app found to handle this action"
    override val themeSwitchToDarkDesc = "Switch to Dark Theme"
    override val themeSwitchToLightDesc = "Switch to Light Theme"
    override val developedByLabel = "Developed by"
    override val demoTestTitle = "Automation Demo Test"
    override val demoTestSubtitle =
      "Safely test SMS rules, OTP detection, extension profile routing, and JSON payload without sending real SMS."
    override val demoTestShortBtn = "Demo Test"
    override val demoTestRunBtn = "Run Demo Test"
    override val demoTestPresetBkash = "bKash OTP"
    override val demoTestPresetExtension = "Extension OTP"
    override val demoTestPresetGeneral = "General SMS"
    override val demoTestResultSummaryFormat = "Result: %d / %d checks passed"
    override val demoTestTriggerNotifBtn = "Test Notification"
    override val demoTestOpenQuickSendBtn = "Live Send Test"
    override val demoTestNotifSentToast = "Demo notification posted"
    override val demoTestCompletedToastFormat = "Demo test complete: %d / %d checks passed"
    override val demoTestExtractedOtpLabel = "Extracted OTP"
    override val demoTestNoOtpLabel = "None found"
    override val demoTestLogNotice = "Demo test report saved to Logs"
    override val authWelcomeTitle = "Secure SMS Automation with Cloud Sync"
    override val authWelcomeSubtitle =
      "Sign in with your Google account to safely back up and restore your SMS forwarding rules, multi-profile OTP routers, and contacts."
    override val authFeatureRules = "Backup SMS rules & Web Link endpoints"
    override val authFeatureOtpProfiles = "Sync multi-profile OTP pairing codes"
    override val authFeaturePrivate = "Strictly private to your Google account"
    override val authSignInGoogleBtn = "Sign in with Google"
    override val authSigningInLabel = "Signing in..."
    override val authCancelledMsg = "Sign-in was cancelled. Please select a Google account to continue."
    override val authCloudAutoSyncNote =
      "Signing in with Google automatically saves all rules, pairing numbers, extension profiles & contacts to the cloud server and restores them after reinstall. Email/Password stays local on this device."
    override val cloudSyncSectionTitle = "Firebase Cloud Sync & Account"
    override val cloudSyncSubtitle =
      "Back up your SMS rules, extension OTP profiles, and contacts to the cloud or restore them anytime."
    override val cloudConnectedBadge = "Cloud Connected"
    override val cloudConnectingBadge = "Connecting..."
    override val cloudRulesCountLabel = "Rules"
    override val cloudProfilesCountLabel = "Profiles"
    override val cloudContactsCountLabel = "Contacts"
    override val cloudBackupBtn = "Backup to Cloud"
    override val cloudRestoreBtn = "Restore Cloud"
    override val cloudSignOutBtn = "Sign Out"
    override val cloudSyncingLabel = "Syncing with Firebase..."
    override val cloudBackupSuccessFormat = "Backup complete: %d rules, %d profiles, %d contacts"
    override val cloudRestoreSuccessFormat = "Restored %d rules, %d profiles, %d contacts from cloud"
    override val cloudRestoreEmptyMsg = "No saved cloud backup found for this account yet"
    override val cloudSyncErrorFormat = "Cloud sync failed: %s"
    override val updateHiddenDefaultActiveLabel = "Built-in protected update server active"
    override val dashQuickSendCardTitle = "Quick Live Test Send"
    override val dashQuickSendCardSubtitle =
      "Send an instant test message via WhatsApp, SMS, or Web Link with one tap."
    override val dashQuickSendOpenBtn = "Send Test"
    override val drawerMenuContentDesc = "Open navigation menu"
    override val drawerSectionMain = "Core Features"
    override val drawerSectionTools = "Web Link & Tools"
    override val drawerSectionApp = "App & System"
    override val drawerItemDashboard = "Dashboard"
    override val drawerItemIncomingSms = "Incoming SMS Inbox"
    override val drawerItemForwardRules = "SMS Forward Rules"
    override val drawerItemSchedules = "Scheduled Auto-Send"
    override val drawerItemOtpRouter = "Multi-Profile OTP Router"
    override val drawerItemContacts = "Contacts"
    override val drawerItemGroups = "Contact Groups"
    override val drawerItemLogs = "Delivery Logs"
    override val drawerItemWebhooks = "Webhooks & OTP Pairing"
    override val drawerItemQuickSend = "Quick Live Test Send"
    override val drawerItemDemoTest = "Automation Demo Test"
    override val drawerItemAppUpdate = "In-App Update"
    override val drawerItemSettings = "Settings & Permissions"
    override val drawerItemDeveloper = "Developer Info"
    override val drawerAccountSignedInBadge = "Cloud Sync"
    override val drawerSystemReadyFormat = "System Ready: %d/%d"
    override val drawerQuickThemeLight = "Light Mode"
    override val drawerQuickThemeDark = "Dark Mode"
    override val inAppUpdateTitle = "In-App Update Center"
    override val inAppUpdateNoUninstallBadge = "Update Without Uninstalling"
    override val inAppUpdateNoUninstallNote =
      "Update directly to the latest version without uninstalling the app — all your saved rules, contacts, and pairing settings stay intact."
    override val inAppUpdatePlayAvailableTitle = "Direct In-App Update Ready"
    override val inAppUpdatePlayAvailableDescFormat =
      "New build (Build %d) is ready to download and apply right inside the app."
    override val inAppUpdatePlayDownloadingFormat = "Downloading update... %d%%"
    override val inAppUpdatePlayReadyTitle = "Update Ready to Apply"
    override val inAppUpdatePlayReadyDesc =
      "Tap below to restart and finish installing without uninstalling."
    override val inAppUpdateStartPlayBtn = "Update Inside App"
    override val inAppUpdateRestartInstallBtn = "Restart & Apply Update"
    override val inAppUpdateInstallingLabel = "Installing update..."
    override val inAppUpdateOpenCenterBtn = "Open Update Center"
    override val inAppUpdateCancelledToast = "In-app update cancelled"
    override val inAppUpdateFailedToast = "Could not start Play update flow; try the release link"
    override val authOrDemoDivider = "OR LOGIN WITH DEMO EMAIL"
    override val authDemoEmailLabel = "Demo Email Address"
    override val authDemoEmailHint = "e.g. demo@smssender.app"
    override val authDemoQuickFillBtn = "Default Demo Email"
    override val authDemoSignInBtn = "Login with Demo Email"
    override val authDemoHelperNote =
      "Use all SMS automation, OTP pairing, webhooks, and demo test features right away without a real email."
    override val authDemoInvalidEmailError =
      "Please enter a valid email format (e.g. demo@smssender.app)"
    override val demoModeTitle = "Demo Account Active"
    override val demoModeBadge = "Demo Mode"
    override val demoModeSubtitle =
      "All automation and webhook features are running locally. Connect your Google account anytime to enable Cloud Backup & Sync."
    override val demoUpgradeGoogleBtn = "Connect Google Cloud"
    override val webhookScreenTitle = "Webhook Settings"
    override val webhookScreenSubtitle =
      "Configure custom HTTP POST endpoints, authentication headers, and JSON payloads to forward SMS messages to external web services."
    override val webhookOpenSettingsBtn = "Webhook Settings"
    override val webhookEndpointsSectionTitle = "HTTP POST Endpoints"
    override val webhookEndpointsCountFormat = "%d active / %d total"
    override val webhookAddEndpointBtn = "Add Endpoint"
    override val webhookEditEndpointTitle = "Edit Webhook Endpoint"
    override val webhookNewEndpointTitle = "New HTTP POST Endpoint"
    override val webhookEmptyTitle = "No HTTP POST endpoints configured"
    override val webhookEmptySubtitle =
      "Add your backend API, Zapier, n8n, Slack, or external webhook URL to automatically forward incoming SMS as JSON POST requests."
    override val webhookEndpointNameLabel = "Endpoint Name"
    override val webhookEndpointNameHint = "e.g. Production API / Slack Hook"
    override val webhookEndpointUrlLabel = "HTTP POST Endpoint URL"
    override val webhookEndpointUrlHint = "https://api.example.com/sms-webhook"
    override val webhookHttpsWarningText =
      "HTTPS is strongly recommended — plain HTTP sends SMS data unencrypted."
    override val webhookInvalidUrlError =
      "Please enter a valid http:// or https:// endpoint URL"
    override val webhookUseGlobalHeadersTitle = "Include Global Auth & Headers"
    override val webhookUseGlobalHeadersDesc =
      "Merge global secret token and custom headers with this endpoint's headers"
    override val webhookEndpointHeadersTitle = "Endpoint Custom HTTP Headers"
    override val webhookGlobalHeadersTitle = "Global Auth & Custom HTTP Headers"
    override val webhookGlobalHeadersSubtitle =
      "Applied automatically to all HTTP POST webhook deliveries and extension profiles."
    override val webhookHeaderNameLabel = "Header Name"
    override val webhookHeaderValueLabel = "Header Value"
    override val webhookAddHeaderBtn = "Add Header"
    override val webhookInvalidHeaderNameError =
      "Invalid header name (use letters, digits, hyphens; Host/Content-Length blocked)"
    override val webhookEmptyHeadersHint = "No custom headers added yet"
    override val webhookHeadersCountFormat = "%d headers"
    override val webhookTestPostBtn = "Test POST"
    override val webhookTestingLabel = "Sending..."
    override val webhookTestSuccessFormat = "Success • HTTP %d (%d ms)"
    override val webhookTestFailedFormat = "Failed • %s (%d ms)"
    override val webhookLastHttpBadgeFormat = "HTTP %d"
    override val webhookDeliveredCountFormat = "%d delivered"
    override val webhookEndpointSavedToast = "Webhook endpoint saved"
    override val webhookEndpointDeletedToast = "Webhook endpoint deleted"
    override val webhookDeleteEndpointTitle = "Delete webhook endpoint?"
    override val webhookDeleteEndpointMessageFormat =
      "Removing \"%s\" will stop forwarding incoming SMS messages to this URL."
    override val webhookFiltersOptionalTitle = "SIM & SMS Filters (Optional)"
    override val webhookOverrideJsonTitle = "Per-Endpoint JSON Override (Optional)"
    override val webhookOverrideJsonHint = "Leave blank to use the global JSON payload template"
    override val webhookRetrySectionTitle = "Delivery & Auto-Retry Queue"
    override val webhookRetryNowBtn = "Retry Now"
    override val webhookClearQueueBtn = "Clear Queue"
    override val webhookBackContentDesc = "Go back"
    override val webhookMethodPostBadge = "POST"
    override val webhookGlobalHeadersIncludedBadge = "Global headers on"
    override val webhookEndpointOnlyHeadersBadge = "Endpoint headers only"
    override val webhookPairingSectionTitle = "Web Link OTP Pairing System"
    override val webhookPairingSectionSubtitle =
      "Enable pairing for sending OTP messages to web links and set your pairing number."
    override val webhookPairingEnableTitle = "Enable OTP Pairing System"
    override val webhookPairingEnableDesc =
      "Automatically sends the pairing number in JSON payload and X-Pairing-Number header"
    override val webhookPairingNumberLabel = "Pairing Number"
    override val webhookPairingNumberHint = "e.g. 482910 or PAIR-101"
    override val webhookPairingGenerateBtn = "Auto Generate"
    override val webhookPairingSaveBtn = "Save Pairing"
    override val webhookPairingActiveBadgeFormat = "Pairing: %s"
    override val webhookPairingOffBadge = "Pairing Off"
    override val webhookPairingInvalidError =
      "Enter a valid pairing number (2–40 letters, digits, hyphens, e.g. 482910)"
    override val webhookPairingSavedToastFormat = "Web Link pairing enabled (%s)"
    override val webhookPairingDisabledToast = "Web Link pairing disabled"
    override val webhookPairingHelperNote =
      "You can use {{pairingNumber}} or {{pairingCode}} in any URL — it is also included in JSON body and X-Pairing-Number header."
    override val webhookEndpointPairingTitle = "Enable OTP Pairing for this Web Link"
    override val webhookEndpointPairingDesc =
      "Use a dedicated pairing number for this endpoint (or leave blank to use global pairing)"
    override val webhookEndpointPairingFallbackHintFormat = "Leave blank to use global pairing (%s)"
    override val webhookOnlyOtpTitle = "Forward OTP Messages Only"
    override val webhookOnlyOtpDesc =
      "Only send messages containing a 4–8 digit OTP code to this web link"
    override val webhookOnlyOtpBadge = "OTP Only"
    override val authTabLogin = "Login"
    override val authTabRegister = "Register"
    override val authTabRecover = "Recovery"
    override val authEmailLabel = "Email Address"
    override val authEmailHint = "e.g. name@example.com"
    override val authPasswordLabel = "Password"
    override val authPasswordHint = "At least 6 characters"
    override val authConfirmPasswordLabel = "Confirm Password"
    override val authNewPasswordLabel = "New Password"
    override val authFullNameLabel = "Full Name"
    override val authFullNameHint = "Enter your full name"
    override val authShowPasswordDesc = "Show password"
    override val authHidePasswordDesc = "Hide password"
    override val authLoginBtn = "Login with Email & Password"
    override val authCreateAccountBtn = "Create Account"
    override val authForgotPasswordBtn = "Forgot Password?"
    override val authNoAccountPrompt = "Don't have an account?"
    override val authRegisterNowBtn = "Register"
    override val authHaveAccountPrompt = "Already have an account?"
    override val authBackToLoginBtn = "Back to Login"
    override val authSecurityQuestionLabel = "Password Recovery Question"
    override val authSecurityQuestion0 = "What is your favorite city?"
    override val authSecurityQuestion1 = "What was the name of your first school?"
    override val authSecurityQuestion2 = "What is your favorite food?"
    override val authSecurityQuestion3 = "Your secret recovery phrase or PIN"
    override val authRecoveryAnswerLabel = "Recovery Answer / Secret Code"
    override val authRecoveryAnswerHint = "Used to reset your password if you forget it"
    override val authRecoveryHelperNote =
      "Enter your registered email, verify your recovery answer, and choose a new password."
    override val authFindAccountBtn = "Find Account"
    override val authResetPasswordBtn = "Reset Password"
    override val authChangeEmailBtn = "Change Email"
    override val authOrOtherOptionsDivider = "OR CONTINUE WITH"
    override val authDemoSectionToggle = "Quick Login with Demo Email"
    override val authPasswordStrengthWeak = "Weak (min 6 chars)"
    override val authPasswordStrengthFair = "Fair"
    override val authPasswordStrengthGood = "Good"
    override val authPasswordStrengthStrong = "Strong"
    override val authErrInvalidEmail = "Please enter a valid email address."
    override val authErrEmptyName = "Please enter your name."
    override val authErrWeakPassword = "Password must be at least 6 characters."
    override val authErrPasswordMismatch = "Passwords do not match."
    override val authErrEmptyRecoveryAnswer = "Enter a recovery answer (at least 2 characters)."
    override val authErrAccountExists = "An account with this email already exists. Please log in."
    override val authErrAccountNotFound =
      "No account found for this email. Tap Register to create one."
    override val authErrWrongPasswordFormat = "Incorrect password. %d attempts remaining."
    override val authErrWrongRecoveryFormat = "Incorrect recovery answer. %d attempts remaining."
    override val authErrAccountLockedFormat =
      "Too many failed attempts. Please try again in %d seconds."
    override val authPasswordResetSuccessMsg =
      "Password reset successfully! You can now log in with your new password."
    override val authRegisterSuccessMsg = "Account created successfully!"
    override val emailAccountBadge = "Email Account"
    override val emailAccountTitle = "Email Account Active"
    override val emailAccountSubtitle =
      "Your password is securely hashed on this device and all automation features are active. Connect Google anytime for Cloud Backup & Sync."
    override val selectOneOrMoreChannelsHint =
      "Select one or multiple delivery mediums — all selected channels will send together"
    override val selectedChannelsCountFormat = "%d selected"
    override val validationSelectAtLeastOneChannel = "Please select at least 1 delivery medium."
    override val multiChannelDispatchSummaryToastFormat =
      "Sent via %d/%d channels — view detailed status in Delivery Logs"
    override val waBgSavedToast = "Background WhatsApp settings saved"
    override val waBgInvalidTestPhoneToast = "Enter a valid WhatsApp recipient number for testing"
    override val waBgSendSuccessToast = "Sent directly to WhatsApp in background"
    override val waBgSendFailedToastFormat = "Send failed: %s"
    override val waBgActiveBannerTitle = "Background WhatsApp Direct Send Active"
    override val waBgActiveBannerDesc =
      "Messages go straight to the recipient's WhatsApp from the background without opening WhatsApp on this device. Full status appears in Logs."
    override val waBgInactiveBannerTitle = "Enable Background WhatsApp Send"
    override val waBgInactiveBannerDesc =
      "Configure Meta Cloud API or a Custom Gateway in Settings to send WhatsApp messages silently without opening the WhatsApp app."
    override val waBgConfigureBtn = "Configure"
    override val waBgCardTitle = "Background WhatsApp Direct Send"
    override val waBgCardSubtitle =
      "Deliver WhatsApp forwards and scheduled messages directly from the app background without opening WhatsApp on this device, with live delivery status."
    override val waBgEnableSwitchTitle = "Enable Background WhatsApp Send"
    override val waBgEnableSwitchDesc =
      "When ON, WhatsApp forwards and scheduled sends run silently via API without launching the WhatsApp app."
    override val waBgProviderLabel = "Background Connection Provider"
    override val waBgProviderMetaCloud = "Meta Cloud API"
    override val waBgProviderCustomGateway = "Custom Gateway"
    override val waBgPhoneNumberIdLabel = "WhatsApp Phone Number ID"
    override val waBgPhoneNumberIdHint = "e.g. 109876543210987"
    override val waBgAccessTokenLabel = "API Access Token / Secret"
    override val waBgAccessTokenHint = "Meta Permanent Token or Gateway Token"
    override val waBgApiVersionLabel = "Graph API Version"
    override val waBgGatewayUrlLabel = "Custom WhatsApp Gateway HTTPS URL"
    override val waBgGatewayUrlHint = "https://your-gateway.example.com/send-whatsapp"
    override val waBgAuthHeaderLabel = "Authentication Header Name"
    override val waBgSaveConfigBtn = "Save Background WhatsApp"
    override val waBgStatusReady = "BG Ready"
    override val waBgStatusNeedsSetup = "Needs Setup"
    override val waBgStatusOff = "Off"
    override val waBgTestSectionTitle = "Live Background Test & Delivery Status"
    override val waBgTestPhoneLabel = "Recipient WhatsApp Number"
    override val waBgTestMessageLabel = "Test Message"
    override val waBgTestSendBtn = "Send Background Test"
    override val waBgTestSending = "Sending in background..."
    override val waBgStatusAccepted = "Delivered / Accepted"
    override val waBgStatusFailed = "Failed"
    override val waBgSetupGuideNote =
      "Connect Meta WhatsApp Business Cloud API (developers.facebook.com) or your own WhatsApp Bridge/Gateway HTTPS URL to send directly to recipients in the background without opening WhatsApp, and track exact delivery status in Logs."
    override val waBgBadgeShort = "BG WhatsApp ON"
    override val webhookReceiverPairingLabel = "Web Receiver Pairing Number / Code"
    override val webhookReceiverPairingHint = "Enter pairing number given by web receiver (e.g. 482910)"
    override val webhookReceiverPairingHelper =
      "Paste the receiver's pairing number from the web page where OTP messages will be forwarded."
    override val webhookJsonPreviewHiddenHint = "Tap the (i) button on the right to view JSON code"
    override val webhookJsonInfoShowDesc = "Show JSON code"
    override val webhookJsonInfoHideDesc = "Hide JSON code"
    override val dashWelcomeAccountFormat = "Welcome, %s"
    override val simNumberUnavailableLabel = "Number unavailable"
  }

  companion object {
    fun forLanguage(language: AppLanguage): AppStrings =
      when (language) {
        AppLanguage.BENGALI -> Bengali
        AppLanguage.ENGLISH -> English
      }
  }
}
