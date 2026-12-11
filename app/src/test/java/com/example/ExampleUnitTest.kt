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
      assertEquals("SMS- Sender", s.appTitle)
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
    }
  }
}
