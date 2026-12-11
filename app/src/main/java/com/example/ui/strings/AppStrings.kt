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
    override val appTitle = "SMS- Sender"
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
  }

  object English : AppStrings() {
    override val appTitle = "SMS- Sender"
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
  }

  companion object {
    fun forLanguage(language: AppLanguage): AppStrings =
      when (language) {
        AppLanguage.BENGALI -> Bengali
        AppLanguage.ENGLISH -> English
      }
  }
}
