package com.example

import com.example.automation.MessageAlarmScheduler
import com.example.automation.SmsForwarder
import com.example.data.PhoneUtils
import com.example.data.RepeatMode
import com.example.data.SmsForwardRuleEntity
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class ExampleUnitTest {
  @Test
  fun normalizeDigits_handlesLocalBangladeshiFormat() {
    assertEquals("8801712345678", PhoneUtils.normalizeDigits("01712-345678", "880"))
    assertEquals("8801712345678", PhoneUtils.normalizeDigits("+880 1712 345678", "880"))
    assertEquals("919876543210", PhoneUtils.normalizeDigits("9876543210", "91"))
  }

  @Test
  fun computeNextOccurrence_advancesIntoFuture() {
    val past = System.currentTimeMillis() - 10_000L
    val nextDaily = MessageAlarmScheduler.computeNextOccurrence(past, RepeatMode.DAILY)
    assertTrue(nextDaily > System.currentTimeMillis())
  }

  @Test
  fun smsForwarder_matchesSenderAndKeywordFilters() {
    val openRule =
      SmsForwardRuleEntity(
        ruleName = "All",
        targetName = "Target",
        targetPhone = "8801712345678",
      )
    assertTrue(SmsForwarder.matchesRule(openRule, "+8801900000000", "Hello world"))

    val filteredRule =
      openRule.copy(senderFilter = "bKash, Nagad", keywordFilter = "Cash In, Received")
    assertTrue(
      SmsForwarder.matchesRule(filteredRule, "bKash", "You have received Tk 500.00 Cash In")
    )
    assertFalse(SmsForwarder.matchesRule(filteredRule, "Grameenphone", "You have received 1GB"))
    assertFalse(SmsForwarder.matchesRule(filteredRule, "bKash", "Your PIN changed"))
  }

  @Test
  fun enabledChannels_includesAllSelectedMediums() {
    val allRule =
      SmsForwardRuleEntity(
        ruleName = "Multi",
        targetName = "Target",
        targetPhone = "8801712345678",
        appType = com.example.data.WhatsAppType.WHATSAPP_BUSINESS,
        forwardToWhatsApp = true,
        forwardViaSms = true,
        forwardViaImo = true,
        forwardViaTelegram = true,
        forwardViaMessenger = true,
        forwardViaViber = true,
        forwardViaEmail = true,
        forwardViaWebhook = true,
        targetEmail = "user@example.com",
        targetWebhookUrl = "https://webhook.site/abc-123",
      )
    val channels = allRule.enabledChannels()
    assertEquals(
      listOf(
        com.example.data.ForwardChannel.WHATSAPP_BUSINESS,
        com.example.data.ForwardChannel.SMS,
        com.example.data.ForwardChannel.IMO,
        com.example.data.ForwardChannel.TELEGRAM,
        com.example.data.ForwardChannel.MESSENGER,
        com.example.data.ForwardChannel.VIBER,
        com.example.data.ForwardChannel.EMAIL,
        com.example.data.ForwardChannel.WEBHOOK,
      ),
      channels,
    )
  }

  @Test
  fun destinationForChannel_returnsChannelSpecificNumbers() {
    val rule =
      SmsForwardRuleEntity(
        ruleName = "Custom Numbers",
        targetName = "Target",
        targetPhone = "8801700000000",
        whatsAppPhone = "8801711111111",
        smsPhone = "8801822222222",
        imoPhone = "8801933333333",
        telegramPhone = "8801644444444",
        messengerTarget = "john.messenger",
        viberPhone = "8801555555555",
        targetEmail = "user@example.com",
        targetWebhookUrl = "https://webhook.site/abc-123",
      )
    assertEquals("8801711111111", rule.phoneForChannel(com.example.data.ForwardChannel.WHATSAPP))
    assertEquals("8801822222222", rule.phoneForChannel(com.example.data.ForwardChannel.SMS))
    assertEquals("8801933333333", rule.phoneForChannel(com.example.data.ForwardChannel.IMO))
    assertEquals("8801644444444", rule.phoneForChannel(com.example.data.ForwardChannel.TELEGRAM))
    assertEquals("john.messenger", rule.destinationForChannel(com.example.data.ForwardChannel.MESSENGER))
    assertEquals("8801555555555", rule.phoneForChannel(com.example.data.ForwardChannel.VIBER))
    assertEquals("user@example.com", rule.destinationForChannel(com.example.data.ForwardChannel.EMAIL))
    assertEquals(
      "https://webhook.site/abc-123",
      rule.destinationForChannel(com.example.data.ForwardChannel.WEBHOOK),
    )
  }

  @Test
  fun recipientEntity_storesNameNumberAndPlatform() {
    val viberContact =
      com.example.data.RecipientEntity(
        displayName = "Karim",
        phoneDigits = "8801712345678",
        preferredPlatform = com.example.data.ForwardChannel.VIBER,
      )
    assertEquals("Karim", viberContact.displayName)
    assertEquals("8801712345678", viberContact.phoneDigits)
    assertEquals(com.example.data.ForwardChannel.VIBER, viberContact.preferredPlatform)
    assertEquals("8801712345678", viberContact.destinationForPlatform())

    val telegramContact =
      com.example.data.RecipientEntity(
        displayName = "Nadia",
        phoneDigits = "8801812345678",
        preferredPlatform = com.example.data.ForwardChannel.TELEGRAM,
        telegramHandle = "@nadia_chat",
      )
    assertEquals("@nadia_chat", telegramContact.destinationForPlatform())

    val messengerContact =
      com.example.data.RecipientEntity(
        displayName = "Hasan",
        phoneDigits = "",
        preferredPlatform = com.example.data.ForwardChannel.MESSENGER,
        messengerTarget = "hasan.bd",
      )
    assertEquals("hasan.bd", messengerContact.destinationForPlatform())

    val emailContact =
      com.example.data.RecipientEntity(
        displayName = "Office",
        phoneDigits = "",
        preferredPlatform = com.example.data.ForwardChannel.EMAIL,
        email = "office@example.com",
      )
    assertEquals("office@example.com", emailContact.destinationForPlatform())

    val webhookContact =
      com.example.data.RecipientEntity(
        displayName = "Server Hook",
        phoneDigits = "",
        preferredPlatform = com.example.data.ForwardChannel.WEBHOOK,
        webhookUrl = "https://api.example.com/sms-hook",
      )
    assertEquals("https://api.example.com/sms-hook", webhookContact.destinationForPlatform())
  }

  @Test
  fun filterContacts_matchesNameAndPhoneNumbers() {
    val contacts =
      listOf(
        com.example.data.RecipientEntity(
          id = 1,
          displayName = "Rahim Uddin",
          phoneDigits = "8801712345678",
          preferredPlatform = com.example.data.ForwardChannel.WHATSAPP,
        ),
        com.example.data.RecipientEntity(
          id = 2,
          displayName = "Sadia Akter",
          phoneDigits = "8801987654321",
          preferredPlatform = com.example.data.ForwardChannel.VIBER,
        ),
      )

    assertEquals(1, com.example.ui.screens.filterContacts(contacts, "rahim").size)
    assertEquals(1, com.example.ui.screens.filterContacts(contacts, "01712-345").size)
    assertEquals(1, com.example.ui.screens.filterContacts(contacts, "+8801987").size)
    assertEquals(
      1,
      com.example.ui.screens.filterContacts(
        contacts,
        "",
        selectedPlatform = com.example.data.ForwardChannel.VIBER,
      ).size,
    )
    assertEquals(2, com.example.ui.screens.filterContacts(contacts, "").size)
  }

  @Test
  fun deliveryLog_formatsDateAndTimeSeparatelyAndFilters() {
    val sampleCal =
      java.util.Calendar.getInstance().apply {
        set(2026, java.util.Calendar.NOVEMBER, 29, 14, 35, 10)
      }
    val dateStr =
      com.example.ui.screens.formatDeliveryDate(sampleCal.timeInMillis, java.util.Locale.ENGLISH)
    val timeStr =
      com.example.ui.screens.formatDeliveryTime(sampleCal.timeInMillis, java.util.Locale.ENGLISH)
    assertTrue(dateStr.contains("29"))
    assertTrue(dateStr.contains("2026"))
    assertTrue(timeStr.contains("02:35:10"))

    val logs =
      listOf(
        com.example.data.MessageLogEntity(
          id = 1,
          recipientName = "Tanvir",
          recipientPhone = "8801712345678",
          messageText = "OTP 1234",
          status = com.example.data.LogStatus.SMS_SENT,
          detail = "SMS forwarded",
          timestamp = sampleCal.timeInMillis,
        ),
        com.example.data.MessageLogEntity(
          id = 2,
          recipientName = "Nadia",
          recipientPhone = "8801911111111",
          messageText = "Meeting alert",
          status = com.example.data.LogStatus.FAILED,
          detail = "Permission missing",
          timestamp = sampleCal.timeInMillis,
        ),
      )

    assertEquals(
      1,
      com.example.ui.screens.filterMessageLogs(logs, com.example.ui.screens.LogFilter.SUCCESS).size,
    )
    assertEquals(
      1,
      com.example.ui.screens.filterMessageLogs(logs, com.example.ui.screens.LogFilter.FAILED).size,
    )
    assertEquals(
      1,
      com.example.ui.screens.filterMessageLogs(logs, com.example.ui.screens.LogFilter.ALL, "01712")
        .size,
    )
  }

  @Test
  fun inferRetryChannel_detectsPlatformsAndCleansRecipientSuffix() {
    assertEquals("Nadia", com.example.ui.stripChannelLabelSuffix("Nadia (WhatsApp)"))
    assertEquals("Office", com.example.ui.stripChannelLabelSuffix("Office (WA Business)"))

    val waBusinessLog =
      com.example.data.MessageLogEntity(
        recipientName = "Client (WA Business)",
        recipientPhone = "8801712345678",
        messageText = "Hello",
        status = com.example.data.LogStatus.FAILED,
        detail = "WA Business is not installed/configured on this device",
      )
    assertEquals(
      com.example.data.ForwardChannel.WHATSAPP_BUSINESS,
      com.example.ui.inferRetryChannel(waBusinessLog),
    )

    val smsLog =
      com.example.data.MessageLogEntity(
        recipientName = "Tanvir",
        recipientPhone = "8801712345678",
        messageText = "OTP",
        status = com.example.data.LogStatus.FAILED,
        detail = "SEND_SMS permission not granted",
      )
    assertEquals(com.example.data.ForwardChannel.SMS, com.example.ui.inferRetryChannel(smsLog))

    val imoLog =
      com.example.data.MessageLogEntity(
        recipientName = "Karim (imo)",
        recipientPhone = "8801912345678",
        messageText = "Hi",
        status = com.example.data.LogStatus.FAILED,
        detail = "imo is not installed/configured on this device",
      )
    assertEquals(com.example.data.ForwardChannel.IMO, com.example.ui.inferRetryChannel(imoLog))

    val telegramLog =
      com.example.data.MessageLogEntity(
        recipientName = "Nadia",
        recipientPhone = "@nadia_chat",
        messageText = "Ping",
        status = com.example.data.LogStatus.FAILED,
        detail = "Could not open channel",
      )
    assertEquals(
      com.example.data.ForwardChannel.TELEGRAM,
      com.example.ui.inferRetryChannel(telegramLog),
    )

    val viberRecipientFallback =
      com.example.data.RecipientEntity(
        id = 10,
        displayName = "Hasan",
        phoneDigits = "8801812345678",
        preferredPlatform = com.example.data.ForwardChannel.VIBER,
      )
    val unknownDetailLog =
      com.example.data.MessageLogEntity(
        recipientName = "Hasan",
        recipientPhone = "8801812345678",
        messageText = "Checking in",
        status = com.example.data.LogStatus.FAILED,
        detail = "Delivery interrupted",
      )
    assertEquals(
      com.example.data.ForwardChannel.VIBER,
      com.example.ui.inferRetryChannel(unknownDetailLog, listOf(viberRecipientFallback)),
    )
  }

  @Test
  fun filterTokenParser_parsesAndFormatsDistinctTokens() {
    val tokens = com.example.ui.screens.parseFilterTokens("bKash, Nagad, bkash ,  ")
    assertEquals(listOf("bKash", "Nagad"), tokens)
    assertEquals("bKash, Nagad", com.example.ui.screens.formatFilterTokens(tokens))
  }

  @Test
  fun typographyAndConverters_initializeSafelyWithoutStartupCrash() {
    assertEquals(
      com.example.ui.theme.BartaDisplayFontFamily,
      com.example.ui.theme.Typography.headlineMedium.fontFamily,
    )
    assertEquals(
      com.example.ui.theme.BartaBodyFontFamily,
      com.example.ui.theme.Typography.bodyLarge.fontFamily,
    )

    val converters = com.example.data.Converters()
    assertEquals(com.example.data.WhatsAppType.WHATSAPP, converters.toWhatsAppType("UNKNOWN"))
    assertEquals(com.example.data.ForwardChannel.WHATSAPP, converters.toForwardChannel("UNKNOWN"))
    assertEquals(com.example.data.RepeatMode.ONCE, converters.toRepeatMode("UNKNOWN"))
    assertEquals(com.example.data.ScheduleStatus.PENDING, converters.toScheduleStatus("UNKNOWN"))
    assertEquals(com.example.data.LogStatus.TRIGGERED, converters.toLogStatus("UNKNOWN"))
    assertEquals(com.example.data.SmsSendStatus.NOT_SENT, converters.toSmsSendStatus("UNKNOWN"))
  }

  @Test
  fun whatsAppUiAutomationHelper_detectsComposerSendButtonAndTextInputNeed() {
    assertTrue(
      com.example.automation.WhatsAppUiAutomationHelper.shouldInputText(
        currentText = "",
        isShowingHint = false,
        hintText = "Message",
        desiredText = "Hello BartaAuto",
      )
    )
    assertTrue(
      com.example.automation.WhatsAppUiAutomationHelper.shouldInputText(
        currentText = "Message",
        isShowingHint = true,
        hintText = "Message",
        desiredText = "Hello BartaAuto",
      )
    )
    assertFalse(
      com.example.automation.WhatsAppUiAutomationHelper.shouldInputText(
        currentText = "Hello BartaAuto",
        isShowingHint = false,
        hintText = "Message",
        desiredText = "Hello BartaAuto",
      )
    )

    assertTrue(
      com.example.automation.WhatsAppUiAutomationHelper.isSearchField(
        viewId = "com.whatsapp:id/search_src_text",
        hintText = "Search...",
        contentDesc = null,
      )
    )
    assertFalse(
      com.example.automation.WhatsAppUiAutomationHelper.isSearchField(
        viewId = "com.whatsapp:id/entry",
        hintText = "Message",
        contentDesc = "Type a message",
      )
    )

    assertTrue(
      com.example.automation.WhatsAppUiAutomationHelper.isVoiceNoteButton(
        viewId = "com.whatsapp:id/voice_note_btn",
        contentDesc = "Voice message",
      )
    )
    assertFalse(
      com.example.automation.WhatsAppUiAutomationHelper.isVoiceNoteButton(
        viewId = "com.whatsapp:id/send",
        contentDesc = "Send",
      )
    )
    assertTrue(
      com.example.automation.WhatsAppUiAutomationHelper.isSendActionLabel(
        contentDesc = "Send",
        text = null,
      )
    )
    assertTrue(
      com.example.automation.WhatsAppUiAutomationHelper.isSendActionLabel(
        contentDesc = "পাঠান",
        text = null,
      )
    )
  }

  @Test
  fun appStrings_usesSmsSettingsTerminologyConsistently() {
    val en = com.example.ui.strings.AppStrings.English
    val bn = com.example.ui.strings.AppStrings.Bengali

    assertEquals("SMS Settings", en.smsTabRules)
    assertEquals("SMS Settings", en.filterRulesScreenTitle)
    assertEquals("SMS Settings", en.filterRulesShort)
    assertEquals("New SMS Settings", en.createSmsRuleTitle)
    assertEquals("Edit SMS Settings", en.editSmsRuleTitle)
    assertFalse(en.ruleSimulatorTitle.contains("Rule", ignoreCase = true))
    assertFalse(en.smsReceiveGrantedDesc.contains("rules", ignoreCase = true))

    assertEquals("SMS সেটিংস", bn.smsTabRules)
    assertEquals("SMS সেটিংস", bn.filterRulesScreenTitle)
    assertEquals("SMS সেটিংস", bn.filterRulesShort)
    assertFalse(bn.smsTabRules.contains("নিয়ম"))
    assertFalse(bn.filterRulesScreenTitle.contains("নিয়ম"))
  }

  @Test
  fun buildQuickTestSchedule_mapsRecipientAndChannelCorrectly() {
    val waContact =
      com.example.data.RecipientEntity(
        id = 7,
        displayName = "Rahim",
        phoneDigits = "8801712345678",
        preferredPlatform = com.example.data.ForwardChannel.WHATSAPP_BUSINESS,
        email = "rahim@example.com",
        telegramHandle = "@rahim_bd",
      )

    val waSchedule =
      com.example.ui.buildQuickTestSchedule(
        recipient = waContact,
        channel = com.example.data.ForwardChannel.WHATSAPP_BUSINESS,
        messageText = "  Test ping  ",
        autoTapEnabled = true,
      )
    assertEquals(7L, waSchedule.recipientId)
    assertEquals("Rahim", waSchedule.recipientName)
    assertEquals("8801712345678", waSchedule.recipientPhone)
    assertEquals(com.example.data.WhatsAppType.WHATSAPP_BUSINESS, waSchedule.appType)
    assertEquals(com.example.data.ForwardChannel.WHATSAPP_BUSINESS, waSchedule.channel)
    assertEquals("Test ping", waSchedule.messageText)
    assertTrue(waSchedule.autoTapEnabled)

    val emailSchedule =
      com.example.ui.buildQuickTestSchedule(
        recipient = waContact,
        channel = com.example.data.ForwardChannel.EMAIL,
        messageText = "Email test",
        autoTapEnabled = false,
      )
    assertEquals("rahim@example.com", emailSchedule.targetEmail)
    assertEquals("", emailSchedule.recipientPhone)
    assertEquals(com.example.data.ForwardChannel.EMAIL, emailSchedule.channel)
    assertFalse(emailSchedule.autoTapEnabled)
  }

  @Test
  fun dualSimRouting_separatesSim1AndSim2DestinationsAccurately() {
    val sim1Rule =
      SmsForwardRuleEntity(
        id = 10,
        ruleName = "SIM 1 -> WhatsApp",
        targetName = "Personal WA",
        targetPhone = "8801711111111",
        simSlotFilter = com.example.data.SimSlotFilter.SIM_1,
        forwardToWhatsApp = true,
        isEnabled = true,
      )
    val sim2Rule =
      SmsForwardRuleEntity(
        id = 20,
        ruleName = "SIM 2 -> Telegram",
        targetName = "Office TG",
        targetPhone = "8801822222222",
        simSlotFilter = com.example.data.SimSlotFilter.SIM_2,
        forwardToWhatsApp = false,
        forwardViaTelegram = true,
        isEnabled = true,
      )
    val allSimRule =
      SmsForwardRuleEntity(
        id = 30,
        ruleName = "All SIM -> Email",
        targetName = "Archive",
        targetPhone = "",
        targetEmail = "archive@example.com",
        simSlotFilter = com.example.data.SimSlotFilter.ALL,
        forwardToWhatsApp = false,
        forwardViaEmail = true,
        isEnabled = true,
      )

    assertTrue(SmsForwarder.matchesRule(sim1Rule, "Bank", "OTP 4455", simSlotIndex = 1))
    assertFalse(SmsForwarder.matchesRule(sim1Rule, "Bank", "OTP 4455", simSlotIndex = 2))
    assertFalse(SmsForwarder.matchesRule(sim1Rule, "Bank", "OTP 4455", simSlotIndex = 0))

    assertTrue(SmsForwarder.matchesRule(sim2Rule, "Bank", "OTP 4455", simSlotIndex = 2))
    assertFalse(SmsForwarder.matchesRule(sim2Rule, "Bank", "OTP 4455", simSlotIndex = 1))

    assertTrue(SmsForwarder.matchesRule(allSimRule, "Bank", "OTP 4455", simSlotIndex = 1))
    assertTrue(SmsForwarder.matchesRule(allSimRule, "Bank", "OTP 4455", simSlotIndex = 2))
    assertTrue(SmsForwarder.matchesRule(allSimRule, "Bank", "OTP 4455", simSlotIndex = 0))

    val rules = listOf(sim1Rule, sim2Rule, allSimRule)
    assertEquals(
      listOf(sim1Rule, allSimRule),
      rules.filter { SmsForwarder.matchesRule(it, "Bank", "Alert", simSlotIndex = 1) },
    )
    assertEquals(
      listOf(sim2Rule, allSimRule),
      rules.filter { SmsForwarder.matchesRule(it, "Bank", "Alert", simSlotIndex = 2) },
    )

    assertEquals(1, com.example.automation.SimSlotResolver.slotIndexToSimNumber(0))
    assertEquals(2, com.example.automation.SimSlotResolver.slotIndexToSimNumber(1))
    assertEquals(0, com.example.automation.SimSlotResolver.slotIndexToSimNumber(-1))

    val sim2Body = SmsForwarder.formatForwardedBody(sim2Rule, "bKash", "Tk 500 received", simSlotIndex = 2)
    assertTrue(sim2Body.contains("(SIM 2)"))

    val converters = com.example.data.Converters()
    assertEquals(
      com.example.data.SimSlotFilter.SIM_2,
      converters.toSimSlotFilter(converters.fromSimSlotFilter(com.example.data.SimSlotFilter.SIM_2)),
    )
    assertEquals(com.example.data.SimSlotFilter.ALL, converters.toSimSlotFilter("UNKNOWN_VALUE"))
  }

  @Test
  fun simMonitoring_enforcesPerSimTogglesAccurately() {
    assertTrue(com.example.automation.SimSlotResolver.isSimMonitored(1, monitorSim1 = true, monitorSim2 = false))
    assertFalse(com.example.automation.SimSlotResolver.isSimMonitored(2, monitorSim1 = true, monitorSim2 = false))

    assertFalse(com.example.automation.SimSlotResolver.isSimMonitored(1, monitorSim1 = false, monitorSim2 = true))
    assertTrue(com.example.automation.SimSlotResolver.isSimMonitored(2, monitorSim1 = false, monitorSim2 = true))

    assertTrue(com.example.automation.SimSlotResolver.isSimMonitored(0, monitorSim1 = true, monitorSim2 = false))
    assertFalse(com.example.automation.SimSlotResolver.isSimMonitored(0, monitorSim1 = false, monitorSim2 = false))

    val en = com.example.ui.strings.AppStrings.English
    val bn = com.example.ui.strings.AppStrings.Bengali
    assertTrue(en.monitorSim1Title.contains("SIM 1"))
    assertTrue(en.monitorSim2Title.contains("SIM 2"))
    assertTrue(bn.monitorSim1Title.isNotBlank())
    assertTrue(bn.monitorSim2Title.isNotBlank())
  }

  @Test
  fun contactGroups_resolveTargetsFilterContactsAndFormatStrings() {
    val vipGroup =
      com.example.data.ContactGroupEntity(
        id = 100L,
        name = "VIP Team",
        description = "Key alerts",
      )
    val familyGroup =
      com.example.data.ContactGroupEntity(
        id = 200L,
        name = "Family",
        description = "",
      )

    val membership =
      com.example.data.ContactGroupMemberCrossRef(
        groupId = vipGroup.id,
        recipientId = 1L,
      )
    assertEquals(100L, membership.groupId)
    assertEquals(1L, membership.recipientId)

    val members =
      listOf(
        com.example.data.RecipientEntity(
          id = 1L,
          displayName = "Rahim",
          phoneDigits = "8801712345678",
          preferredPlatform = com.example.data.ForwardChannel.WHATSAPP,
          email = "rahim@example.com",
          telegramHandle = "@rahim_vip",
        ),
        com.example.data.RecipientEntity(
          id = 2L,
          displayName = "Karim",
          phoneDigits = "8801812345678",
          preferredPlatform = com.example.data.ForwardChannel.MESSENGER,
          messengerTarget = "karim.bd",
        ),
        com.example.data.RecipientEntity(
          id = 3L,
          displayName = "Nadia",
          phoneDigits = "8801912345678",
          preferredPlatform = com.example.data.ForwardChannel.EMAIL,
          email = "nadia@example.com",
        ),
      )

    val groupRule =
      SmsForwardRuleEntity(
        id = 55L,
        ruleName = "VIP Group Forward",
        targetName = vipGroup.name,
        targetPhone = "",
        groupId = vipGroup.id,
        groupName = vipGroup.name,
        forwardToWhatsApp = true,
        forwardViaTelegram = true,
        forwardViaEmail = true,
      )

    val resolvedGroupTargets = SmsForwarder.resolveTargetsForRule(groupRule, members.take(2))
    assertEquals(2, resolvedGroupTargets.size)
    assertEquals("Rahim", resolvedGroupTargets[0].recipientName)
    assertEquals(
      "8801712345678",
      resolvedGroupTargets[0].destinationForChannel(com.example.data.ForwardChannel.WHATSAPP),
    )
    assertEquals(
      "@rahim_vip",
      resolvedGroupTargets[0].destinationForChannel(com.example.data.ForwardChannel.TELEGRAM),
    )
    assertEquals(
      "rahim@example.com",
      resolvedGroupTargets[0].destinationForChannel(com.example.data.ForwardChannel.EMAIL),
    )
    assertEquals("Karim", resolvedGroupTargets[1].recipientName)
    assertEquals(
      "karim.bd",
      resolvedGroupTargets[1].destinationForChannel(com.example.data.ForwardChannel.MESSENGER),
    )

    val legacyRule =
      SmsForwardRuleEntity(
        id = 56L,
        ruleName = "Single Target",
        targetName = "Solo",
        targetPhone = "8801700000000",
        whatsAppPhone = "8801799999999",
      )
    val resolvedSingle = SmsForwarder.resolveTargetsForRule(legacyRule, members)
    assertEquals(1, resolvedSingle.size)
    assertEquals("Solo", resolvedSingle[0].recipientName)
    assertEquals(
      "8801799999999",
      resolvedSingle[0].destinationForChannel(com.example.data.ForwardChannel.WHATSAPP),
    )

    val recipientGroupsMap =
      mapOf(
        1L to listOf(vipGroup),
        2L to listOf(vipGroup, familyGroup),
        3L to listOf(familyGroup),
      )
    val vipFiltered =
      com.example.ui.screens.filterContacts(
        contacts = members,
        query = "",
        selectedGroupId = vipGroup.id,
        recipientGroupsMap = recipientGroupsMap,
      )
    assertEquals(listOf(1L, 2L), vipFiltered.map { it.id })

    val queryByGroupName =
      com.example.ui.screens.filterContacts(
        contacts = members,
        query = "Family",
        recipientGroupsMap = recipientGroupsMap,
      )
    assertEquals(listOf(2L, 3L), queryByGroupName.map { it.id })

    val en = com.example.ui.strings.AppStrings.English
    val bn = com.example.ui.strings.AppStrings.Bengali
    assertTrue(String.format(en.sendToGroupSubtitleFormat, vipGroup.name, 2).contains("VIP Team"))
    assertTrue(String.format(bn.sendToGroupSubtitleFormat, vipGroup.name, 2).contains("VIP Team"))
    assertTrue(String.format(en.groupTargetBadgeFormat, vipGroup.name, 2).contains("VIP Team"))
    assertTrue(String.format(bn.groupTargetBadgeFormat, vipGroup.name, 2).contains("VIP Team"))
    assertTrue(String.format(en.groupMembersCountFormat, 2).contains("2"))
    assertTrue(String.format(bn.groupMembersCountFormat, 2).contains("2"))
  }

  @Test
  fun formatDisplayAndScheduleTarget_preserveUsernamesHandlesAndDigits() {
    assertEquals("hasan.bd", PhoneUtils.formatDisplay("hasan.bd"))
    assertEquals("@nadia_chat", PhoneUtils.formatDisplay("@nadia_chat"))
    assertEquals("+8801712345678", PhoneUtils.formatDisplay("8801712345678"))
    assertEquals("", PhoneUtils.formatDisplay("   "))

    assertEquals(
      "hasan.bd",
      com.example.ui.normalizeScheduleTarget(
        rawInput = "hasan.bd",
        countryCode = "880",
        channel = com.example.data.ForwardChannel.MESSENGER,
      ),
    )
    assertEquals(
      "",
      com.example.ui.normalizeScheduleTarget(
        rawInput = "@nadia_chat",
        countryCode = "880",
        channel = com.example.data.ForwardChannel.TELEGRAM,
      ),
    )
    assertEquals(
      "8801712345678",
      com.example.ui.normalizeScheduleTarget(
        rawInput = "01712-345678",
        countryCode = "880",
        channel = com.example.data.ForwardChannel.TELEGRAM,
      ),
    )
    assertEquals(
      "8801712345678",
      com.example.ui.normalizeScheduleTarget(
        rawInput = "01712-345678",
        countryCode = "880",
        channel = com.example.data.ForwardChannel.WHATSAPP,
      ),
    )
  }

  @Test
  fun countReadyMembersAndFilterIncomingSms_workAcrossChannelsAndSimFilters() {
    val members =
      listOf(
        com.example.data.RecipientEntity(
          id = 1L,
          displayName = "Rahim",
          phoneDigits = "8801712345678",
          preferredPlatform = com.example.data.ForwardChannel.WHATSAPP,
          email = "rahim@example.com",
        ),
        com.example.data.RecipientEntity(
          id = 2L,
          displayName = "Karim",
          phoneDigits = "",
          preferredPlatform = com.example.data.ForwardChannel.MESSENGER,
          messengerTarget = "karim.bd",
        ),
        com.example.data.RecipientEntity(
          id = 3L,
          displayName = "Office",
          phoneDigits = "",
          preferredPlatform = com.example.data.ForwardChannel.EMAIL,
          email = "office@example.com",
        ),
      )

    assertEquals(3, SmsForwarder.countReadyMembers(members, null))
    assertEquals(1, SmsForwarder.countReadyMembers(members, com.example.data.ForwardChannel.WHATSAPP))
    assertEquals(2, SmsForwarder.countReadyMembers(members, com.example.data.ForwardChannel.MESSENGER))
    assertEquals(2, SmsForwarder.countReadyMembers(members, com.example.data.ForwardChannel.EMAIL))

    val inbox =
      listOf(
        com.example.data.IncomingSmsEntity(
          id = 1L,
          smsContentKey = "bkash-1",
          sender = "bKash",
          body = "You received Tk 500",
          receivedAt = 1_700_000_000_000L,
          simSlotIndex = 1,
          targetName = "Accounts",
        ),
        com.example.data.IncomingSmsEntity(
          id = 2L,
          smsContentKey = "nagad-2",
          sender = "Nagad",
          body = "Cash In Tk 1000",
          receivedAt = 1_700_000_005_000L,
          simSlotIndex = 2,
          targetName = "Office",
        ),
      )

    assertEquals(
      1,
      com.example.ui.screens.filterIncomingSms(inbox, "", com.example.data.SimSlotFilter.SIM_1).size,
    )
    assertEquals(
      1,
      com.example.ui.screens.filterIncomingSms(inbox, "Cash In", com.example.data.SimSlotFilter.ALL).size,
    )
    assertEquals(
      0,
      com.example.ui.screens.filterIncomingSms(inbox, "Cash In", com.example.data.SimSlotFilter.SIM_1).size,
    )
  }

  @Test
  fun localizedAuditStrings_formatWithoutErrors() {
    val en = com.example.ui.strings.AppStrings.English
    val bn = com.example.ui.strings.AppStrings.Bengali

    listOf(en, bn).forEach { s ->
      assertEquals("Sms Sender", s.appTitle)
      assertTrue(s.disclosureBody.contains("SMS- Sender"))
      assertTrue(s.quickTestDefaultMessage.contains("SMS- Sender"))
      assertFalse(s.disclosureBody.contains("BartaAuto"))
      assertFalse(s.disclosureBody.contains("বার্তা অটো"))
      assertTrue(String.format(s.setupProgressFormat, 3, 5).contains("3"))
      assertTrue(String.format(s.groupChannelReadyFormat, 2, 4).contains("2"))
      assertTrue(String.format(s.groupSendResultToastFormat, "Team", 4).contains("Team"))
      assertTrue(String.format(s.groupSendResultWithFailedToastFormat, "Team", 3, 1).contains("1"))
      assertTrue(String.format(s.deleteItemConfirmBodyFormat, "Rule A").contains("Rule A"))
      assertTrue(s.openAppInfoBtn.isNotBlank())
      assertTrue(s.restrictedSettingsTitle.isNotBlank())
      assertTrue(s.restrictedSettingsGuide.isNotBlank())
      assertTrue(s.scheduleActionModeLabel.isNotBlank())
      assertTrue(s.scheduleModeWriteMessage.isNotBlank())
      assertTrue(s.scheduleModeForwardSms.isNotBlank())
      assertTrue(s.forwardIncomingSimTitle.isNotBlank())
      assertTrue(s.forwardIncomingSim1Desc.isNotBlank())
      assertTrue(s.forwardIncomingSim2Desc.isNotBlank())
      assertTrue(s.validationSelectAtLeastOneSim.isNotBlank())
      assertTrue(s.saveIncomingForwardBtn.isNotBlank())
      assertTrue(s.incomingForwardRuleSavedToast.isNotBlank())
      assertTrue(s.incomingSourceWhatsApp.isNotBlank())
      assertTrue(s.incomingSourceWaBusiness.isNotBlank())
      assertTrue(s.notificationListenerTitle.isNotBlank())
      assertTrue(s.notificationListenerGrantedDesc.isNotBlank())
      assertTrue(s.notificationListenerDeniedDesc.isNotBlank())
      assertTrue(s.grantNotificationListenerBtn.isNotBlank())
      assertTrue(s.monitorWhatsAppTitle.isNotBlank())
      assertTrue(s.monitorWhatsAppEnabledDesc.isNotBlank())
      assertTrue(s.monitorWhatsAppDisabledDesc.isNotBlank())
      assertTrue(s.forwardSourceSimSms.isNotBlank())
      assertTrue(s.forwardSourceWhatsApp.isNotBlank())
      assertTrue(s.whatsAppForwardRouteSummary.isNotBlank())
      assertTrue(s.whatsAppPermissionHint.isNotBlank())
      assertTrue(s.channelWebhook.isNotBlank())
      assertTrue(s.targetWebhookLabel.isNotBlank())
      assertTrue(s.validationMissingWebhook.isNotBlank())
      assertTrue(s.webhookSendSuccessToast.isNotBlank())
      assertTrue(String.format(s.webhookSendFailedToastFormat, "HTTP 500").contains("HTTP 500"))
    }
  }

  @Test
  fun whatsAppNotificationParser_andRouting_isolateWhatsAppFromSimRules() {
    val parsedPersonal =
      com.example.automation.WhatsAppNotificationParser.parseRawMessage(
        packageName = "com.whatsapp",
        title = "Rahim",
        text = "Payment done Tk 500",
      )
    assertEquals("Rahim", parsedPersonal?.sender)
    assertEquals("Payment done Tk 500", parsedPersonal?.body)
    assertEquals(
      com.example.automation.SimSlotResolver.SOURCE_WHATSAPP,
      parsedPersonal?.sourceSlot,
    )

    val parsedGroup =
      com.example.automation.WhatsAppNotificationParser.parseRawMessage(
        packageName = "com.whatsapp.w4b",
        title = "Team Group: Nadia",
        text = "Old text",
        conversationTitle = "Team Group",
        lastMessageSender = "Nadia",
        lastMessageText = "Invoice approved",
      )
    assertEquals("Team Group: Nadia", parsedGroup?.sender)
    assertEquals("Invoice approved", parsedGroup?.body)
    assertEquals(
      com.example.automation.SimSlotResolver.SOURCE_WHATSAPP_BUSINESS,
      parsedGroup?.sourceSlot,
    )

    assertEquals(
      null,
      com.example.automation.WhatsAppNotificationParser.parseRawMessage(
        packageName = "com.whatsapp",
        title = "WhatsApp",
        text = "Checking for new messages",
      ),
    )
    assertEquals(
      null,
      com.example.automation.WhatsAppNotificationParser.parseRawMessage(
        packageName = "com.whatsapp",
        title = "Rahim",
        text = "5 messages from 2 chats",
      ),
    )
    assertEquals(
      null,
      com.example.automation.WhatsAppNotificationParser.parseRawMessage(
        packageName = "com.whatsapp",
        title = "Rahim",
        text = "💬 WhatsApp from Karim\n\nHello",
      ),
    )
    assertEquals(
      null,
      com.example.automation.WhatsAppNotificationParser.parseRawMessage(
        packageName = "com.google.android.apps.messaging",
        title = "Bank",
        text = "OTP 1234",
      ),
    )

    val simAllRule =
      SmsForwardRuleEntity(
        ruleName = "All SIM",
        targetName = "Target",
        targetPhone = "8801712345678",
        simSlotFilter = com.example.data.SimSlotFilter.ALL,
      )
    val waRule =
      SmsForwardRuleEntity(
        ruleName = "WA Rule",
        targetName = "Target",
        targetPhone = "8801712345678",
        simSlotFilter = com.example.data.SimSlotFilter.WHATSAPP,
        forwardToWhatsApp = false,
        forwardViaSms = true,
      )

    assertFalse(
      SmsForwarder.matchesRule(
        simAllRule,
        "Rahim",
        "Hi",
        simSlotIndex = com.example.automation.SimSlotResolver.SOURCE_WHATSAPP,
      )
    )
    assertTrue(
      SmsForwarder.matchesRule(
        waRule,
        "Rahim",
        "Hi",
        simSlotIndex = com.example.automation.SimSlotResolver.SOURCE_WHATSAPP,
      )
    )
    assertTrue(
      SmsForwarder.matchesRule(
        waRule,
        "Nadia",
        "Order",
        simSlotIndex = com.example.automation.SimSlotResolver.SOURCE_WHATSAPP_BUSINESS,
      )
    )
    assertFalse(SmsForwarder.matchesRule(waRule, "bKash", "OTP", simSlotIndex = 1))

    val formattedWa =
      SmsForwarder.formatForwardedBody(
        waRule,
        "Rahim",
        "Hello",
        simSlotIndex = com.example.automation.SimSlotResolver.SOURCE_WHATSAPP,
      )
    assertTrue(formattedWa.startsWith("💬 WhatsApp from Rahim"))
  }

  @Test
  fun webUrlUtilsAndWebhookRouting_validateNormalizeAndResolveTargets() {
    assertEquals(
      "https://webhook.site/abc-123",
      com.example.data.WebUrlUtils.normalize("webhook.site/abc-123"),
    )
    assertEquals(
      "http://192.168.1.5:8080/sms",
      com.example.data.WebUrlUtils.normalize("http://192.168.1.5:8080/sms"),
    )
    assertTrue(com.example.data.WebUrlUtils.isValid("https://webhook.site/abc-123"))
    assertTrue(com.example.data.WebUrlUtils.isValid("webhook.site/abc-123"))
    assertTrue(com.example.data.WebUrlUtils.isValid("http://192.168.1.5:8080/sms"))
    assertTrue(com.example.data.WebUrlUtils.isValid("localhost:3000/hook"))
    assertFalse(com.example.data.WebUrlUtils.isValid(""))
    assertFalse(com.example.data.WebUrlUtils.isValid("not a valid url"))
    assertFalse(com.example.data.WebUrlUtils.isValid("javascript:alert(1)"))

    val webhookMember =
      com.example.data.RecipientEntity(
        id = 11L,
        displayName = "ERP Webhook",
        phoneDigits = "",
        preferredPlatform = com.example.data.ForwardChannel.WEBHOOK,
        webhookUrl = "https://api.example.com/sms",
      )
    val smsOnlyMember =
      com.example.data.RecipientEntity(
        id = 12L,
        displayName = "Rahim",
        phoneDigits = "8801712345678",
        preferredPlatform = com.example.data.ForwardChannel.SMS,
      )
    assertEquals(
      1,
      SmsForwarder.countReadyMembers(
        listOf(webhookMember, smsOnlyMember),
        com.example.data.ForwardChannel.WEBHOOK,
      ),
    )

    val quickWebhookSchedule =
      com.example.ui.buildQuickTestSchedule(
        recipient = webhookMember,
        channel = com.example.data.ForwardChannel.WEBHOOK,
        messageText = "Test webhook payload",
        autoTapEnabled = false,
      )
    assertEquals(com.example.data.ForwardChannel.WEBHOOK, quickWebhookSchedule.channel)
    assertEquals("https://api.example.com/sms", quickWebhookSchedule.targetWebhookUrl)
    assertEquals("", quickWebhookSchedule.recipientPhone)

    val webhookLogByName =
      com.example.data.MessageLogEntity(
        recipientName = "ERP Webhook (Web Link)",
        recipientPhone = "https://api.example.com/sms",
        messageText = "OTP 9988",
        status = com.example.data.LogStatus.FAILED,
        detail = "HTTP 502",
      )
    assertEquals(
      com.example.data.ForwardChannel.WEBHOOK,
      com.example.ui.inferRetryChannel(webhookLogByName),
    )

    val webhookLogByUrlOnly =
      com.example.data.MessageLogEntity(
        recipientName = "Server",
        recipientPhone = "http://192.168.0.10:5000/hook",
        messageText = "Alert",
        status = com.example.data.LogStatus.FAILED,
        detail = "Connection timeout",
      )
    assertEquals(
      com.example.data.ForwardChannel.WEBHOOK,
      com.example.ui.inferRetryChannel(webhookLogByUrlOnly),
    )

    val filteredByUrl =
      com.example.ui.screens.filterContacts(
        listOf(webhookMember, smsOnlyMember),
        "api.example.com",
      )
    assertEquals(listOf(11L), filteredByUrl.map { it.id })
  }

  @Test
  fun webhookAutoRetry_computesBackoffAndBuildsRetryEntityAndStrings() {
    assertEquals(30_000L, com.example.automation.WebhookRetryScheduler.retryDelayMillisForAttempt(1))
    assertEquals(120_000L, com.example.automation.WebhookRetryScheduler.retryDelayMillisForAttempt(2))
    assertEquals(300_000L, com.example.automation.WebhookRetryScheduler.retryDelayMillisForAttempt(3))
    assertEquals(900_000L, com.example.automation.WebhookRetryScheduler.retryDelayMillisForAttempt(4))
    assertEquals(1_800_000L, com.example.automation.WebhookRetryScheduler.retryDelayMillisForAttempt(5))

    val fixedNow = 1_700_000_000_000L
    val entity =
      com.example.automation.WebhookRetryScheduler.buildRetryEntity(
        targetName = "ERP Server",
        webhookUrl = "api.example.com/hook",
        event = "incoming_forward",
        sender = "bKash",
        message = "Cash In Tk 500",
        rawBody = "Cash In Tk 500",
        simSlot = 1,
        source = "sms",
        ruleName = "bKash Hook",
        originalTimestampMillis = fixedNow - 1_000L,
        errorDetail = "HTTP 503",
        incomingSmsId = 42L,
        scheduledMessageId = 0L,
        nowMillis = fixedNow,
      )
    assertEquals("https://api.example.com/hook", entity.webhookUrl)
    assertEquals(0, entity.attemptCount)
    assertEquals(5, entity.maxAttempts)
    assertEquals(fixedNow + 30_000L, entity.nextRetryAtMillis)
    assertEquals(42L, entity.incomingSmsId)
    assertEquals(null, entity.scheduledMessageId)

    val en = com.example.ui.strings.AppStrings.English
    val bn = com.example.ui.strings.AppStrings.Bengali
    listOf(en, bn).forEach { s ->
      assertTrue(s.webhookAutoRetryTitle.isNotBlank())
      assertTrue(s.webhookAutoRetryEnabledDesc.isNotBlank())
      assertTrue(s.webhookAutoRetryDisabledDesc.isNotBlank())
      assertTrue(String.format(s.webhookPendingRetriesFormat, 3).contains("3"))
      assertTrue(s.retryNowBtn.isNotBlank())
      assertTrue(s.clearQueueBtn.isNotBlank())
      assertTrue(s.webhookRetryNonePendingToast.isNotBlank())
      assertTrue(s.webhookApiConfigTitle.isNotBlank())
      assertTrue(s.webhookSaveConfigBtn.isNotBlank())
    }
  }

  @Test
  fun webhookCustomHeadersAndJsonTemplate_parseEscapeAndValidateAccurately() {
    assertEquals("482910", com.example.automation.WebLinkSender.extractOtpCode("Your OTP is 482910"))
    assertEquals("7741", com.example.automation.WebLinkSender.extractOtpCode("আপনার কোড: 7741"))
    assertEquals("", com.example.automation.WebLinkSender.extractOtpCode("Hello without numbers"))

    val config =
      com.example.data.WebhookRequestConfig(
        authHeaderName = "X-API-Key",
        secretToken = "secret_12345",
        customHeadersRaw =
          "X-Extension-Id: chrome-ext-01\nX-Source: android\nContent-Length: 999\nInvalid Header: bad",
        customJsonTemplate = com.example.automation.WebLinkSender.EXTENSION_OTP_TEMPLATE,
      )
    val headers = com.example.automation.WebLinkSender.parseCustomHeaders(config)
    assertEquals("secret_12345", headers["X-API-Key"])
    assertEquals("chrome-ext-01", headers["X-Extension-Id"])
    assertEquals("android", headers["X-Source"])
    assertFalse(headers.containsKey("Content-Length"))
    assertFalse(headers.containsKey("Invalid Header"))

    val payload =
      com.example.automation.WebLinkSender.buildPayloadJson(
        config = config,
        event = "incoming_forward",
        sender = "bKash \"Official\"",
        message = "Line 1\nLine 2 OTP 901234",
        rawBody = "Line 1\nLine 2 OTP 901234",
        simSlot = 2,
        source = "sms",
        timestampMillis = 1_700_000_000_000L,
      )
    assertTrue(com.example.automation.WebLinkSender.isValidJson(payload))
    assertTrue(payload.contains("\"otp\":\"901234\""))
    assertTrue(payload.contains("\"sim\":2"))
    assertTrue(payload.contains("bKash \\\"Official\\\""))

    val defaultPayload =
      com.example.automation.WebLinkSender.buildPayloadJson(
        config = com.example.data.WebhookRequestConfig(),
        event = "incoming_forward",
        sender = "Bank",
        message = "Code is 556677",
        rawBody = "Code is 556677",
        simSlot = 1,
        source = "sms",
        timestampMillis = 1_700_000_000_000L,
      )
    assertTrue(com.example.automation.WebLinkSender.isValidJson(defaultPayload))
    assertTrue(defaultPayload.contains("\"otp\":\"556677\""))

    assertTrue(com.example.automation.WebLinkSender.validateTemplate(""))
    assertTrue(
      com.example.automation.WebLinkSender.validateTemplate(
        com.example.automation.WebLinkSender.EXTENSION_OTP_TEMPLATE
      )
    )
    assertTrue(
      com.example.automation.WebLinkSender.validateTemplate(
        com.example.automation.WebLinkSender.SIMPLE_TEXT_TEMPLATE
      )
    )
    assertFalse(
      com.example.automation.WebLinkSender.validateTemplate("{\"broken\": {{sender}}")
    )
  }

  @Test
  fun extensionProfileRouting_isolatesSpecificOtpToMatchingProfileAndPairingCode() {
    val profileA =
      com.example.data.ExtensionProfileEntity(
        id = 1L,
        profileName = "Profile 1 - Rahat",
        pairingCode = "PAIR-101",
        webhookUrl = "",
        simSlotFilter = com.example.data.SimSlotFilter.SIM_1,
        senderFilter = "IVAC",
        keywordFilter = "BGDC101, 01711",
        onlyOtpMessages = true,
        isEnabled = true,
      )
    val profileB =
      com.example.data.ExtensionProfileEntity(
        id = 2L,
        profileName = "Profile 2 - Karim",
        pairingCode = "PAIR-202",
        webhookUrl = "https://ext.example.com/custom/{{pairingCode}}",
        simSlotFilter = com.example.data.SimSlotFilter.SIM_1,
        senderFilter = "IVAC",
        keywordFilter = "BGDC202, 01722",
        onlyOtpMessages = true,
        isEnabled = true,
      )
    val profileSim2 =
      com.example.data.ExtensionProfileEntity(
        id = 3L,
        profileName = "Profile 3 - SIM2",
        pairingCode = "PAIR-303",
        webhookUrl = "",
        simSlotFilter = com.example.data.SimSlotFilter.SIM_2,
        onlyOtpMessages = true,
        isEnabled = true,
      )
    val catchAllSim1 =
      com.example.data.ExtensionProfileEntity(
        id = 4L,
        profileName = "Fallback SIM1",
        pairingCode = "PAIR-999",
        webhookUrl = "",
        simSlotFilter = com.example.data.SimSlotFilter.SIM_1,
        onlyOtpMessages = true,
        isEnabled = true,
      )
    val profiles = listOf(profileA, profileB, profileSim2, catchAllSim1)

    // Specific keyword match goes ONLY to Profile 1 (not Profile 2 and not Fallback SIM1)
    val matchA =
      SmsForwarder.selectMatchingExtensionProfiles(
        profiles = profiles,
        sender = "IVAC-BD",
        body = "Your OTP is 482910 for BGDC101",
        simSlotIndex = 1,
      )
    assertEquals(listOf("PAIR-101"), matchA.map { it.pairingCode })

    // Specific keyword match for Profile 2 goes ONLY to Profile 2
    val matchB =
      SmsForwarder.selectMatchingExtensionProfiles(
        profiles = profiles,
        sender = "IVAC-BD",
        body = "OTP 993311 for mobile 01722",
        simSlotIndex = 1,
      )
    assertEquals(listOf("PAIR-202"), matchB.map { it.pairingCode })

    // Non-OTP promo message is skipped when onlyOtpMessages = true
    val promoMatch =
      SmsForwarder.selectMatchingExtensionProfiles(
        profiles = profiles,
        sender = "IVAC-BD",
        body = "Appointment window opens soon for BGDC101",
        simSlotIndex = 1,
      )
    assertTrue(promoMatch.isEmpty())

    // SIM 2 OTP goes ONLY to Profile 3
    val matchSim2 =
      SmsForwarder.selectMatchingExtensionProfiles(
        profiles = profiles,
        sender = "IVAC-BD",
        body = "Verification code: 654321",
        simSlotIndex = 2,
      )
    assertEquals(listOf("PAIR-303"), matchSim2.map { it.pairingCode })

    // Unmatched SIM 1 OTP falls back cleanly to Catch-all SIM1
    val fallbackMatch =
      SmsForwarder.selectMatchingExtensionProfiles(
        profiles = profiles,
        sender = "Bank",
        body = "Your OTP is 112233",
        simSlotIndex = 1,
      )
    assertEquals(listOf("PAIR-999"), fallbackMatch.map { it.pairingCode })

    // URL placeholder substitution + default server URL fallback
    assertEquals(
      "https://api.example.com/otp/PAIR-101",
      SmsForwarder.resolveProfileWebhookUrl(profileA, "https://api.example.com/otp/{{pairingCode}}"),
    )
    assertEquals(
      "https://ext.example.com/custom/PAIR-202",
      SmsForwarder.resolveProfileWebhookUrl(profileB, "https://api.example.com/otp/{{pairingCode}}"),
    )

    // Pairing headers + JSON payload
    val headers =
      com.example.automation.WebLinkSender.buildRequestHeaders(
        config = com.example.data.WebhookRequestConfig(secretToken = "Bearer tok"),
        pairingCode = "PAIR-101",
        profileName = "Profile 1 - Rahat",
      )
    assertEquals("Bearer tok", headers["Authorization"])
    assertEquals("PAIR-101", headers["X-Pairing-Code"])
    assertEquals("Profile 1 - Rahat", headers["X-Profile-Name"])

    val json =
      com.example.automation.WebLinkSender.buildPayloadJson(
        config =
          com.example.data.WebhookRequestConfig(
            customJsonTemplate = com.example.automation.WebLinkSender.EXTENSION_OTP_TEMPLATE
          ),
        event = "extension_otp",
        sender = "IVAC-BD",
        message = "Your OTP is 482910 for BGDC101",
        rawBody = "Your OTP is 482910 for BGDC101",
        simSlot = 1,
        source = "sms",
        pairingCode = "PAIR-101",
        profileName = "Profile 1 - Rahat",
        timestampMillis = 1_700_000_000_000L,
      )
    assertTrue(com.example.automation.WebLinkSender.isValidJson(json))
    assertTrue(json.contains("\"pairingCode\":\"PAIR-101\""))
    assertTrue(json.contains("\"profileName\":\"Profile 1 - Rahat\""))
    assertTrue(json.contains("\"otp\":\"482910\""))

    // Retry entity preserves pairingCode & profileName
    val retry =
      com.example.automation.WebhookRetryScheduler.buildRetryEntity(
        targetName = "Profile 1 - Rahat [PAIR-101]",
        webhookUrl = "https://api.example.com/otp/{{pairingCode}}",
        event = "extension_otp",
        sender = "IVAC-BD",
        message = "Your OTP is 482910",
        rawBody = "Your OTP is 482910",
        simSlot = 1,
        source = "sms",
        ruleName = "Profile 1 - Rahat",
        originalTimestampMillis = 1_700_000_000_000L,
        errorDetail = "HTTP 503",
        pairingCode = "PAIR-101",
        profileName = "Profile 1 - Rahat",
      )
    assertEquals("https://api.example.com/otp/PAIR-101", retry.webhookUrl)
    assertEquals("PAIR-101", retry.pairingCode)
    assertEquals("Profile 1 - Rahat", retry.profileName)
  }

  @Test
  fun appUpdateManager_parsesCustomAndGithubManifestsAndComparesVersions() {
    // GitHub repo URL normalization
    assertEquals(
      "https://api.github.com/repos/raseldev/sms-sender/releases/latest",
      com.example.automation.AppUpdateManager.normalizeUpdateCheckUrl(
        "https://github.com/raseldev/sms-sender"
      ),
    )
    assertEquals(
      "https://api.github.com/repos/raseldev/sms-sender/releases/latest",
      com.example.automation.AppUpdateManager.normalizeUpdateCheckUrl(
        "github.com/raseldev/sms-sender/releases"
      ),
    )
    assertEquals(
      "https://example.com/update.json",
      com.example.automation.AppUpdateManager.normalizeUpdateCheckUrl("example.com/update.json"),
    )

    // Hidden default update URL fallback & custom override
    assertTrue(com.example.automation.AppUpdateManager.DEFAULT_HIDDEN_UPDATE_URL.startsWith("https://"))
    assertEquals(
      com.example.automation.AppUpdateManager.DEFAULT_HIDDEN_UPDATE_URL,
      com.example.automation.AppUpdateManager.resolveEffectiveUpdateUrl(""),
    )
    assertEquals(
      "https://custom.example.com/update.json",
      com.example.automation.AppUpdateManager.resolveEffectiveUpdateUrl("custom.example.com/update.json"),
    )

    // Custom JSON manifest parsing (including SAMPLE_UPDATE_JSON)
    val customParsed =
      com.example.automation.AppUpdateManager.parseUpdateManifest(
        com.example.automation.AppUpdateManager.SAMPLE_UPDATE_JSON
      )
    assertEquals(13, customParsed?.versionCode)
    assertEquals("2.2", customParsed?.versionName)
    assertEquals("https://example.com/releases/sms-sender-v2.2.apk", customParsed?.updateUrl)
    assertFalse(customParsed?.isMandatory ?: true)
    assertEquals("v2.2 (Build 13)", customParsed?.displayVersion)

    // GitHub Releases API JSON parsing prefers .apk asset browser_download_url
    val githubJson =
      """
      {
        "url": "https://api.github.com/repos/raseldev/sms-sender/releases/123",
        "html_url": "https://github.com/raseldev/sms-sender/releases/tag/v1.3.0",
        "tag_name": "v1.3.0",
        "body": "Faster OTP routing\nBug fixes",
        "assets": [
          {
            "name": "checksums.txt",
            "browser_download_url": "https://github.com/raseldev/sms-sender/releases/download/v1.3.0/checksums.txt"
          },
          {
            "name": "sms-sender-v1.3.0.apk",
            "browser_download_url": "https://github.com/raseldev/sms-sender/releases/download/v1.3.0/sms-sender-v1.3.0.apk"
          }
        ]
      }
      """
        .trimIndent()
    val ghParsed = com.example.automation.AppUpdateManager.parseUpdateManifest(githubJson)
    assertEquals(0, ghParsed?.versionCode)
    assertEquals("v1.3.0", ghParsed?.versionName)
    assertEquals(
      "https://github.com/raseldev/sms-sender/releases/download/v1.3.0/sms-sender-v1.3.0.apk",
      ghParsed?.updateUrl,
    )
    assertTrue(ghParsed?.changelog?.contains("Faster OTP routing") == true)

    // Invalid manifest returns null
    assertEquals(null, com.example.automation.AppUpdateManager.parseUpdateManifest("not json"))
    assertEquals(
      null,
      com.example.automation.AppUpdateManager.parseUpdateManifest("""{"versionCode": 3}"""),
    )

    // Version comparison (versionCode & semver)
    assertTrue(com.example.automation.AppUpdateManager.isNewerVersion(2, "1.1", 3, "1.2"))
    assertFalse(com.example.automation.AppUpdateManager.isNewerVersion(2, "1.1", 2, "1.1"))
    assertFalse(com.example.automation.AppUpdateManager.isNewerVersion(3, "1.2", 2, "1.1"))
    assertTrue(com.example.automation.AppUpdateManager.isNewerVersion(2, "1.1", 0, "v1.2"))
    assertTrue(com.example.automation.AppUpdateManager.isNewerVersion(2, "1.2", 0, "1.10.0"))
    assertFalse(com.example.automation.AppUpdateManager.isNewerVersion(2, "1.10", 0, "1.2"))

    // Bilingual update, side menu, quick test, & developer strings format cleanly
    listOf(com.example.ui.strings.AppStrings.Bengali, com.example.ui.strings.AppStrings.English)
      .forEach { s ->
        assertTrue(s.appUpdateSectionTitle.isNotBlank())
        assertTrue(s.updateHiddenDefaultActiveLabel.isNotBlank())
        assertTrue(s.inAppUpdateTitle.isNotBlank())
        assertTrue(s.inAppUpdateNoUninstallBadge.isNotBlank())
        assertTrue(s.inAppUpdateStartPlayBtn.isNotBlank())
        assertTrue(s.inAppUpdateRestartInstallBtn.isNotBlank())
        assertTrue(s.dashQuickSendCardTitle.isNotBlank())
        assertTrue(s.drawerMenuContentDesc.isNotBlank())
        assertTrue(s.drawerSectionMain.isNotBlank())
        assertTrue(s.drawerSectionTools.isNotBlank())
        assertTrue(s.drawerSectionApp.isNotBlank())
        assertTrue(s.drawerItemAppUpdate.isNotBlank())
        assertTrue(s.authDemoSignInBtn.isNotBlank())
        assertTrue(s.demoModeTitle.isNotBlank())
        assertTrue(s.demoUpgradeGoogleBtn.isNotBlank())
        assertTrue(s.developerSectionTitle.isNotBlank())
        assertTrue(String.format(s.updateAvailableTitleFormat, "v2.0").contains("v2.0"))
        assertTrue(String.format(s.dashUpdateBannerTitleFormat, "v2.0").contains("v2.0"))
        assertTrue(String.format(s.updateFoundToastFormat, "v2.0").contains("v2.0"))
        assertTrue(String.format(s.updateCheckFailedToastFormat, "HTTP 404").contains("HTTP 404"))
        assertTrue(String.format(s.inAppUpdatePlayDownloadingFormat, 65).contains("65"))
        assertTrue(String.format(s.drawerSystemReadyFormat, 3, 3).contains("3"))
        assertTrue(s.themeSwitchToDarkDesc.isNotBlank())
        assertTrue(s.themeSwitchToLightDesc.isNotBlank())
        assertTrue(s.demoTestTitle.isNotBlank())
        assertTrue(String.format(s.demoTestResultSummaryFormat, 4, 5).contains("4"))
      }

    // PlayInAppUpdateUiState progress calculation handles valid & edge cases safely
    val dlMid = com.example.automation.PlayInAppUpdateUiState.Downloading(500L, 1000L)
    assertEquals(50, dlMid.progressPercent)
    val dlZero = com.example.automation.PlayInAppUpdateUiState.Downloading(0L, 0L)
    assertEquals(0, dlZero.progressPercent)
    val dlOver = com.example.automation.PlayInAppUpdateUiState.Downloading(1500L, 1000L)
    assertEquals(100, dlOver.progressPercent)
  }

  @Test
  fun automationDemoRunner_andDeveloperDefaults_workAccurately() {
    assertEquals("মোঃ মনিরুজ্জামান রাসেল", com.example.data.DeveloperInfo().name)

    val readySystem =
      com.example.ui.SystemReadiness(
        isWhatsAppInstalled = true,
        isNetworkAvailable = true,
        isAccessibilityEnabled = true,
        canScheduleExactAlarms = true,
        hasReceiveSmsPermission = true,
        hasReadSmsPermission = true,
      )
    val rule =
      SmsForwardRuleEntity(
        id = 1L,
        ruleName = "bKash Alerts",
        targetName = "Admin",
        targetPhone = "8801712345678",
        senderFilter = "bKash",
        keywordFilter = "OTP",
        simSlotFilter = com.example.data.SimSlotFilter.SIM_1,
        isEnabled = true,
      )
    val profile =
      com.example.data.ExtensionProfileEntity(
        id = 1L,
        profileName = "Profile 1",
        pairingCode = "PAIR-101",
        webhookUrl = "https://api.example.com/otp/{{pairingCode}}",
        simSlotFilter = com.example.data.SimSlotFilter.SIM_1,
        senderFilter = "bKash",
        onlyOtpMessages = true,
        isEnabled = true,
      )

    val report =
      com.example.automation.AutomationDemoRunner.runDiagnostic(
        sampleSender = "bKash",
        sampleMessage = "Your bKash OTP is 482910",
        sampleSimSlot = 1,
        readiness = readySystem,
        smsRules = listOf(rule),
        extensionProfiles = listOf(profile),
        defaultExtensionWebhookUrl = "",
        webhookRequestConfig = com.example.data.WebhookRequestConfig(),
        isBengali = true,
      )

    assertEquals("482910", report.extractedOtp)
    assertEquals(5, report.items.size)
    assertEquals(5, report.passedCount)

    // Demo email login validation
    assertTrue(com.example.ui.isValidDemoEmail(com.example.ui.DEFAULT_DEMO_EMAIL))
    assertTrue(com.example.ui.isValidDemoEmail("tester+1@example.org"))
    assertFalse(com.example.ui.isValidDemoEmail(""))
    assertFalse(com.example.ui.isValidDemoEmail("not-an-email"))
    assertFalse(com.example.ui.isValidDemoEmail("user@domain"))
  }

  @Test
  fun webhookSettings_headerCodecConfigMergeAndEndpointMatchingWorkSafely() {
    // Header name validation blocks spaces and forbidden hop-by-hop headers
    assertTrue(com.example.data.WebhookHeaderCodec.isValidHeaderName("X-API-Key"))
    assertTrue(com.example.data.WebhookHeaderCodec.isValidHeaderName("Authorization"))
    assertFalse(com.example.data.WebhookHeaderCodec.isValidHeaderName("Host"))
    assertFalse(com.example.data.WebhookHeaderCodec.isValidHeaderName("Content-Length"))
    assertFalse(com.example.data.WebhookHeaderCodec.isValidHeaderName("Transfer-Encoding"))
    assertFalse(com.example.data.WebhookHeaderCodec.isValidHeaderName("Bad Header"))

    // Sensitive header detection and masking
    assertTrue(com.example.data.WebhookHeaderCodec.isSensitiveHeader("Authorization"))
    assertTrue(com.example.data.WebhookHeaderCodec.isSensitiveHeader("X-Webhook-Secret"))
    assertFalse(com.example.data.WebhookHeaderCodec.isSensitiveHeader("X-Source"))
    assertEquals("Bear••••99", com.example.data.WebhookHeaderCodec.maskValue("Bearer token-99"))
    assertEquals("••••••", com.example.data.WebhookHeaderCodec.maskValue("abc"))

    // Parse & serialize strips CRLF injection attempts and deduplicates case-insensitively
    val parsed =
      com.example.data.WebhookHeaderCodec.parseLines(
        "X-Source: old\nX-Source: android\nHost: evil.com\nX-Api-Key: secret123\r\n"
      )
    assertEquals(2, parsed.size)
    assertEquals("X-Source", parsed[0].name)
    assertEquals("android", parsed[0].value)
    assertEquals("X-Api-Key", parsed[1].name)
    assertEquals("secret123", parsed[1].value)
    val serialized = com.example.data.WebhookHeaderCodec.serializeLines(parsed)
    assertEquals("X-Source: android\nX-Api-Key: secret123", serialized)

    // Merge global + per-endpoint config preserves global auth when enabled and overrides matching keys
    val globalCfg =
      com.example.data.WebhookRequestConfig(
        authHeaderName = "Authorization",
        secretToken = "Bearer global-tok",
        customHeadersRaw = "X-Env: prod\nX-Tenant: default",
        customJsonTemplate = """{"global":"{{otp}}"}""",
      )
    val mergedWithGlobal =
      com.example.automation.WebLinkSender.mergeRequestConfig(
        globalConfig = globalCfg,
        extraHeadersRaw = "X-Tenant: billing\nX-Custom: yes",
        customJsonTemplate = "",
        useGlobalHeaders = true,
      )
    val mergedHeaders = com.example.automation.WebLinkSender.parseCustomHeaders(mergedWithGlobal)
    assertEquals("Bearer global-tok", mergedHeaders["Authorization"])
    assertEquals("prod", mergedHeaders["X-Env"])
    assertEquals("billing", mergedHeaders["X-Tenant"])
    assertEquals("yes", mergedHeaders["X-Custom"])
    assertEquals("""{"global":"{{otp}}"}""", mergedWithGlobal.customJsonTemplate)

    val endpointOnly =
      com.example.automation.WebLinkSender.mergeRequestConfig(
        globalConfig = globalCfg,
        extraHeadersRaw = "X-Only: local",
        customJsonTemplate = """{"msg":"{{rawBody}}"}""",
        useGlobalHeaders = false,
      )
    val onlyHeaders = com.example.automation.WebLinkSender.parseCustomHeaders(endpointOnly)
    assertEquals(1, onlyHeaders.size)
    assertEquals("local", onlyHeaders["X-Only"])
    assertEquals("""{"msg":"{{rawBody}}"}""", endpointOnly.customJsonTemplate)

    // WebhookEndpointEntity matching respects enabled flag, URL validity, SIM slot, sender, and keyword
    val endpoint =
      com.example.data.WebhookEndpointEntity(
        id = 1L,
        name = "ERP Hook",
        url = "https://api.example.com/sms",
        isEnabled = true,
        simSlotFilter = com.example.data.SimSlotFilter.SIM_1,
        senderFilter = "bKash,Nagad",
        keywordFilter = "OTP,code",
      )
    assertTrue(
      com.example.automation.SmsForwarder.matchesWebhookEndpoint(
        endpoint = endpoint,
        sender = "bKash",
        body = "Your OTP is 482910",
        simSlotIndex = 1,
      )
    )
    assertFalse(
      com.example.automation.SmsForwarder.matchesWebhookEndpoint(
        endpoint = endpoint,
        sender = "bKash",
        body = "Your OTP is 482910",
        simSlotIndex = 2,
      )
    )
    assertFalse(
      com.example.automation.SmsForwarder.matchesWebhookEndpoint(
        endpoint = endpoint.copy(isEnabled = false),
        sender = "bKash",
        body = "Your OTP is 482910",
        simSlotIndex = 1,
      )
    )
    assertFalse(
      com.example.automation.SmsForwarder.matchesWebhookEndpoint(
        endpoint = endpoint.copy(url = "javascript:alert(1)"),
        sender = "bKash",
        body = "Your OTP is 482910",
        simSlotIndex = 1,
      )
    )

    // Bilingual Webhook Settings screen strings
    listOf(com.example.ui.strings.AppStrings.Bengali, com.example.ui.strings.AppStrings.English)
      .forEach { s ->
        assertTrue(s.webhookScreenTitle.isNotBlank())
        assertTrue(s.webhookAddEndpointBtn.isNotBlank())
        assertTrue(s.webhookTestPostBtn.isNotBlank())
        assertTrue(String.format(s.webhookEndpointsCountFormat, 1, 2).contains("1"))
        assertTrue(String.format(s.webhookTestSuccessFormat, 200, 120L).contains("200"))
      }
  }

  @Test
  fun webLinkOtpPairing_numberValidationHeadersUrlAndOtpFilteringWorkSafely() {
    // PairingNumberUtils validates, sanitizes, and generates 6-digit pairing numbers
    assertTrue(com.example.data.PairingNumberUtils.isValid("482910"))
    assertTrue(com.example.data.PairingNumberUtils.isValid("PAIR-101"))
    assertFalse(com.example.data.PairingNumberUtils.isValid(""))
    assertFalse(com.example.data.PairingNumberUtils.isValid("1"))
    assertFalse(com.example.data.PairingNumberUtils.isValid("bad number"))
    assertEquals("482910", com.example.data.PairingNumberUtils.sanitize(" 482910\r\n "))
    val generated = com.example.data.PairingNumberUtils.generateSixDigitCode()
    assertEquals(6, generated.length)
    assertTrue(generated.all { it.isDigit() })

    // Global pairing fallback & explicit override
    val globalPairingCfg =
      com.example.data.WebhookRequestConfig(
        pairingEnabled = true,
        defaultPairingNumber = "556677",
      )
    assertEquals("556677", globalPairingCfg.effectivePairingNumber)
    assertEquals(
      "556677",
      com.example.automation.WebLinkSender.resolveEffectivePairingCode("", globalPairingCfg),
    )
    assertEquals(
      "990011",
      com.example.automation.WebLinkSender.resolveEffectivePairingCode("990011", globalPairingCfg),
    )
    val disabledGlobalCfg = globalPairingCfg.copy(pairingEnabled = false)
    assertEquals("", disabledGlobalCfg.effectivePairingNumber)

    // URL placeholder substitution supports both {{pairingNumber}} and {{pairingCode}}
    val resolvedUrl =
      com.example.automation.WebLinkSender.resolveTargetUrl(
        rawUrl = "https://otp.example.com/push/{{pairingNumber}}?code={{pairingCode}}",
        pairingCode = "556677",
      )
    assertEquals("https://otp.example.com/push/556677?code=556677", resolvedUrl)

    // Headers include both X-Pairing-Number and X-Pairing-Code
    val headers =
      com.example.automation.WebLinkSender.buildRequestHeaders(
        config = globalPairingCfg,
        pairingCode = "",
        profileName = "Main OTP",
      )
    assertEquals("556677", headers["X-Pairing-Number"])
    assertEquals("556677", headers["X-Pairing-Code"])
    assertEquals("Main OTP", headers["X-Profile-Name"])

    // Default JSON payload includes pairingNumber, pairingCode, and extracted OTP
    val payload =
      com.example.automation.WebLinkSender.buildPayloadJson(
        config = globalPairingCfg,
        event = "webhook_otp_pairing",
        sender = "bKash",
        message = "Your OTP is 482910",
        rawBody = "Your OTP is 482910",
        simSlot = 1,
        source = "sms",
      )
    assertTrue(com.example.automation.WebLinkSender.isValidJson(payload))
    assertTrue(payload.contains("\"pairingNumber\":\"556677\""))
    assertTrue(payload.contains("\"pairingCode\":\"556677\""))
    assertTrue(payload.contains("\"otp\":\"482910\""))

    // Endpoint matching supports {{pairingNumber}} URLs and enforces onlyOtpMessages
    val otpEndpoint =
      com.example.data.WebhookEndpointEntity(
        id = 10L,
        name = "OTP Receiver",
        url = "https://otp.example.com/hook/{{pairingNumber}}",
        isEnabled = true,
        pairingEnabled = true,
        pairingNumber = "778899",
        onlyOtpMessages = true,
      )
    assertTrue(
      com.example.automation.SmsForwarder.matchesWebhookEndpoint(
        endpoint = otpEndpoint,
        sender = "IVAC",
        body = "Your verification OTP is 619204",
        simSlotIndex = 1,
      )
    )
    assertFalse(
      com.example.automation.SmsForwarder.matchesWebhookEndpoint(
        endpoint = otpEndpoint,
        sender = "Promo",
        body = "Special discount offer today only!",
        simSlotIndex = 1,
      )
    )

    // Bilingual pairing strings check
    listOf(com.example.ui.strings.AppStrings.Bengali, com.example.ui.strings.AppStrings.English)
      .forEach { s ->
        assertTrue(s.webhookPairingSectionTitle.isNotBlank())
        assertTrue(s.webhookPairingNumberLabel.isNotBlank())
        assertTrue(s.webhookPairingSaveBtn.isNotBlank())
        assertTrue(String.format(s.webhookPairingActiveBadgeFormat, "556677").contains("556677"))
      }
  }

  @Test
  fun passwordSecurityAndBilingualAccountAuth_hashVerifyAndValidateSafely() {
    // Email normalization & validation
    assertEquals("user@example.com", com.example.data.PasswordSecurity.normalizeEmail("  User@Example.COM "))
    assertTrue(com.example.data.PasswordSecurity.isValidEmail("rasel.dev+1@example.com"))
    assertFalse(com.example.data.PasswordSecurity.isValidEmail("not-an-email"))
    assertFalse(com.example.data.PasswordSecurity.isValidEmail("a@b"))

    // Password validation & strength scoring
    assertEquals(
      com.example.data.PasswordValidationIssue.BLANK_ONLY,
      com.example.data.PasswordSecurity.validatePassword("      "),
    )
    assertEquals(
      com.example.data.PasswordValidationIssue.TOO_SHORT,
      com.example.data.PasswordSecurity.validatePassword("12345"),
    )
    assertEquals(null, com.example.data.PasswordSecurity.validatePassword("pass123"))
    assertEquals(0, com.example.data.PasswordSecurity.passwordStrengthScore("123"))
    assertEquals(1, com.example.data.PasswordSecurity.passwordStrengthScore("abcdef"))
    assertEquals(2, com.example.data.PasswordSecurity.passwordStrengthScore("secret123"))
    assertEquals(3, com.example.data.PasswordSecurity.passwordStrengthScore("Secret@2026"))

    // Salted PBKDF2 hashing produces unique salts and verifies accurately
    val hash1 = com.example.data.PasswordSecurity.hashSecret("MyPass#2026")
    val hash2 = com.example.data.PasswordSecurity.hashSecret("MyPass#2026")
    assertFalse(hash1.saltHex == hash2.saltHex)
    assertFalse(hash1.hashEncoded == hash2.hashEncoded)
    assertFalse(hash1.hashEncoded.contains("MyPass#2026"))
    assertTrue(
      com.example.data.PasswordSecurity.verifySecret("MyPass#2026", hash1.saltHex, hash1.hashEncoded)
    )
    assertTrue(
      com.example.data.PasswordSecurity.verifySecret("MyPass#2026", hash2.saltHex, hash2.hashEncoded)
    )
    assertFalse(
      com.example.data.PasswordSecurity.verifySecret("WrongPass", hash1.saltHex, hash1.hashEncoded)
    )
    assertFalse(
      com.example.data.PasswordSecurity.verifySecret("MyPass#2026", "badhex", hash1.hashEncoded)
    )

    // Recovery answer normalization ignores case & extra whitespace
    val normalizedAnswer =
      com.example.data.PasswordSecurity.normalizeRecoveryAnswer("  Dhaka   City ")
    assertEquals("dhaka city", normalizedAnswer)
    val answerHash = com.example.data.PasswordSecurity.hashSecret(normalizedAnswer)
    assertTrue(
      com.example.data.PasswordSecurity.verifySecret(
        com.example.data.PasswordSecurity.normalizeRecoveryAnswer("DHAKA city"),
        answerHash.saltHex,
        answerHash.hashEncoded,
      )
    )

    // Bilingual Login / Register / Password Recovery strings format cleanly
    listOf(com.example.ui.strings.AppStrings.Bengali, com.example.ui.strings.AppStrings.English)
      .forEach { s ->
        assertTrue(s.authTabLogin.isNotBlank())
        assertTrue(s.authTabRegister.isNotBlank())
        assertTrue(s.authTabRecover.isNotBlank())
        assertTrue(s.authCreateAccountBtn.isNotBlank())
        assertTrue(s.authForgotPasswordBtn.isNotBlank())
        assertTrue(s.authResetPasswordBtn.isNotBlank())
        assertTrue(s.securityQuestionByIndex(0).isNotBlank())
        assertTrue(s.securityQuestionByIndex(1).isNotBlank())
        assertTrue(s.securityQuestionByIndex(2).isNotBlank())
        assertTrue(s.securityQuestionByIndex(3).isNotBlank())
        assertTrue(String.format(s.authErrWrongPasswordFormat, 3).contains("3"))
        assertTrue(String.format(s.authErrWrongRecoveryFormat, 2).contains("2"))
        assertTrue(String.format(s.authErrAccountLockedFormat, 90).contains("90"))
      }
  }
}
