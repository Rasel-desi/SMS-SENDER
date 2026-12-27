package com.example.automation

import com.example.data.DemoCheckStatus
import com.example.data.DemoTestCheckItem
import com.example.data.DemoTestReport
import com.example.data.ExtensionProfileEntity
import com.example.data.SmsForwardRuleEntity
import com.example.data.WebUrlUtils
import com.example.data.WebhookRequestConfig
import com.example.ui.SystemReadiness

/**
 * Pure-Kotlin automation diagnostic runner that exercises the real OTP extractor,
 * SMS forward rule matcher, multi-profile extension router, and JSON payload builder
 * against live app state and configuration.
 */
object AutomationDemoRunner {

  fun runDiagnostic(
    sampleSender: String,
    sampleMessage: String,
    sampleSimSlot: Int,
    readiness: SystemReadiness,
    smsRules: List<SmsForwardRuleEntity>,
    extensionProfiles: List<ExtensionProfileEntity>,
    defaultExtensionWebhookUrl: String,
    webhookRequestConfig: WebhookRequestConfig,
    isBengali: Boolean,
  ): DemoTestReport {
    val cleanSender = sampleSender.trim().ifBlank { "bKash" }
    val cleanBody =
      sampleMessage.trim().ifBlank { "Your verification OTP code is 482910 for Demo Check." }
    val extractedOtp = WebLinkSender.extractOtpCode(cleanBody)

    val items = mutableListOf<DemoTestCheckItem>()

    // 1. Core Permissions & Accessibility Readiness
    val missingItems = mutableListOf<String>()
    if (!readiness.hasIncomingSmsPermissions) {
      missingItems += if (isBengali) "SMS অনুমতি" else "SMS permission"
    }
    if (!readiness.isAccessibilityEnabled) {
      missingItems += if (isBengali) "অটো-সেন্ড (Accessibility)" else "Auto-Send Accessibility"
    }
    if (!readiness.canScheduleExactAlarms) {
      missingItems += if (isBengali) "Exact Alarm" else "Exact Alarm"
    }
    val permStatus =
      when {
        missingItems.isEmpty() -> DemoCheckStatus.PASS
        readiness.hasIncomingSmsPermissions || readiness.isAccessibilityEnabled ->
          DemoCheckStatus.WARNING
        else -> DemoCheckStatus.FAIL
      }
    items +=
      DemoTestCheckItem(
        id = "permissions",
        title = if (isBengali) "১. পারমিশন ও অটো-সেন্ড সার্ভিস" else "1. Permissions & Auto-Send",
        detail =
          if (missingItems.isEmpty()) {
            if (isBengali) "সব মূল অনুমতি ও অটো-সেন্ড সার্ভিস সক্রিয় আছে।"
            else "All core permissions and Auto-Send service are active."
          } else {
            val joined = missingItems.joinToString(", ")
            if (isBengali) "বাকি আছে: $joined (সেটিংস থেকে চালু করুন)"
            else "Needs setup: $joined (enable in Settings)"
          },
        status = permStatus,
      )

    // 2. OTP Extraction Test
    items +=
      DemoTestCheckItem(
        id = "otp_extract",
        title = if (isBengali) "২. OTP কোড শনাক্তকরণ" else "2. OTP Code Extraction",
        detail =
          if (extractedOtp.isNotBlank()) {
            if (isBengali) "সফলভাবে OTP কোড শনাক্ত হয়েছে: $extractedOtp"
            else "Successfully extracted OTP code: $extractedOtp"
          } else {
            if (isBengali) "নমুনা মেসেজে ৪-৮ সংখ্যার কোনো OTP পাওয়া যায়নি।"
            else "No 4-8 digit OTP code found in the sample message."
          },
        status = if (extractedOtp.isNotBlank()) DemoCheckStatus.PASS else DemoCheckStatus.WARNING,
      )

    // 3. SMS Forward Rules Match
    val enabledRules = smsRules.filter { it.isEnabled }
    val matchedRules =
      enabledRules.filter { SmsForwarder.matchesRule(it, cleanSender, cleanBody, sampleSimSlot) }
    val ruleStatus =
      when {
        matchedRules.isNotEmpty() -> DemoCheckStatus.PASS
        enabledRules.isEmpty() -> DemoCheckStatus.WARNING
        else -> DemoCheckStatus.WARNING
      }
    items +=
      DemoTestCheckItem(
        id = "sms_rules",
        title = if (isBengali) "৩. SMS ফরওয়ার্ড নিয়ম ম্যাচিং" else "3. SMS Forward Rule Matching",
        detail =
          when {
            matchedRules.isNotEmpty() -> {
              val names = matchedRules.joinToString(", ") { it.ruleName.ifBlank { it.targetName } }
              if (isBengali) "${matchedRules.size}টি নিয়ম মিলেছে → $names"
              else "${matchedRules.size} rule(s) matched → $names"
            }
            enabledRules.isEmpty() ->
              if (isBengali) "কোনো সক্রিয় SMS ফরওয়ার্ড নিয়ম নেই (অটো ট্যাব থেকে তৈরি করুন)।"
              else "No active SMS forward rules yet (create one in Auto tab)."
            else ->
              if (isBengali) "সক্রিয় ${enabledRules.size}টি নিয়মের কোনোটির শর্ত এই মেসেজে মেলেনি।"
              else "None of the ${enabledRules.size} active rules matched this sample."
          },
        status = ruleStatus,
      )

    // 4. Multi-Profile Extension OTP Router Match
    val enabledProfiles = extensionProfiles.filter { it.isEnabled }
    val matchedProfiles =
      SmsForwarder.selectMatchingExtensionProfiles(
        profiles = enabledProfiles,
        sender = cleanSender,
        body = cleanBody,
        simSlotIndex = sampleSimSlot,
      )
    val validProfileLinks =
      matchedProfiles.count { profile ->
        WebUrlUtils.isValid(
          SmsForwarder.resolveProfileWebhookUrl(profile, defaultExtensionWebhookUrl)
        )
      }
    val extStatus =
      when {
        matchedProfiles.isNotEmpty() && validProfileLinks == matchedProfiles.size ->
          DemoCheckStatus.PASS
        matchedProfiles.isNotEmpty() -> DemoCheckStatus.WARNING
        else -> DemoCheckStatus.WARNING
      }
    items +=
      DemoTestCheckItem(
        id = "extension_router",
        title = if (isBengali) "৪. এক্সটেনশন প্রোফাইল ও পিয়ারিং রাউটার" else "4. Extension Profile OTP Router",
        detail =
          when {
            matchedProfiles.isNotEmpty() && validProfileLinks == matchedProfiles.size -> {
              val targets =
                matchedProfiles.joinToString(", ") { "${it.profileName} [${it.pairingCode}]" }
              if (isBengali) "সঠিক প্রোফাইলে রাউট হবে → $targets"
              else "Will route to → $targets"
            }
            matchedProfiles.isNotEmpty() -> {
              val targets =
                matchedProfiles.joinToString(", ") { "${it.profileName} [${it.pairingCode}]" }
              if (isBengali) "প্রোফাইল মিলেছে ($targets), তবে সার্ভার ওয়েব লিংক সেট করা নেই।"
              else "Matched ($targets), but no valid server webhook URL is set."
            }
            enabledProfiles.isEmpty() ->
              if (isBengali) "কোনো এক্সটেনশন প্রোফাইল যুক্ত করা নেই (ঐচ্ছিক)।"
              else "No extension profiles configured yet (optional)."
            else ->
              if (isBengali) "সক্রিয় ${enabledProfiles.size}টি প্রোফাইলের সাথে এই মেসেজ মেলেনি।"
              else "No active extension profile matched this sample."
          },
        status = extStatus,
      )

    // 5. Webhook JSON Payload & Network Pipeline
    val primaryProfile = matchedProfiles.firstOrNull()
    val payloadJson =
      WebLinkSender.buildPayloadJson(
        config = webhookRequestConfig,
        event = "demo_test",
        sender = cleanSender,
        message = cleanBody,
        rawBody = cleanBody,
        simSlot = sampleSimSlot,
        source = if (SimSlotResolver.isWhatsAppSource(sampleSimSlot)) "whatsapp" else "sms",
        pairingCode = primaryProfile?.pairingCode.orEmpty(),
        profileName = primaryProfile?.profileName.orEmpty(),
      )
    val jsonValid = WebLinkSender.isValidJson(payloadJson)
    val pipelineStatus =
      when {
        jsonValid && readiness.isNetworkAvailable -> DemoCheckStatus.PASS
        jsonValid -> DemoCheckStatus.WARNING
        else -> DemoCheckStatus.FAIL
      }
    items +=
      DemoTestCheckItem(
        id = "webhook_pipeline",
        title = if (isBengali) "৫. ওয়েব লিংক JSON ও নেটওয়ার্ক যাচাই" else "5. Web Link JSON & Network",
        detail =
          when {
            jsonValid && readiness.isNetworkAvailable ->
              if (isBengali) "JSON পেলোড সঠিক ও ইন্টারনেট সংযোগ চালু আছে।"
              else "JSON payload validated and internet connection is ready."
            jsonValid ->
              if (isBengali) "JSON পেলোড সঠিক, তবে ইন্টারনেট বন্ধ থাকায় অটো-রিসেন্ড কিউতে থাকবে।"
              else "JSON payload is valid, but internet is offline (will queue for auto-retry)."
            else ->
              if (isBengali) "কাস্টম JSON টেমপ্লেটে ত্রুটি রয়েছে — ওয়েব লিংক API সেটিংস দেখুন।"
              else "Custom JSON template is invalid — check Web Link API settings."
          },
        status = pipelineStatus,
      )

    return DemoTestReport(
      sampleSender = cleanSender,
      sampleMessage = cleanBody,
      extractedOtp = extractedOtp,
      items = items,
    )
  }
}
