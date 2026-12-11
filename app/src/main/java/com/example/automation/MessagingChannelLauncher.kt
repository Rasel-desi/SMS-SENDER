package com.example.automation

import android.content.Context
import android.content.Intent
import android.net.Uri
import com.example.data.ForwardChannel
import com.example.data.WhatsAppType

object MessagingChannelLauncher {
  private val channelPackages: Map<ForwardChannel, List<String>> =
    mapOf(
      ForwardChannel.WHATSAPP to listOf("com.whatsapp"),
      ForwardChannel.WHATSAPP_BUSINESS to listOf("com.whatsapp.w4b"),
      ForwardChannel.IMO to listOf("com.imo.android.imoim", "com.imo.android.imoimbeta"),
      ForwardChannel.TELEGRAM to
        listOf(
          "org.telegram.messenger",
          "org.telegram.messenger.web",
          "org.thunderdog.challegram",
        ),
      ForwardChannel.MESSENGER to listOf("com.facebook.orca", "com.facebook.mlite"),
      ForwardChannel.VIBER to listOf("com.viber.voip"),
    )

  fun resolveChannelPackage(context: Context, channel: ForwardChannel): String? {
    if (channel == ForwardChannel.WHATSAPP || channel == ForwardChannel.WHATSAPP_BUSINESS) {
      val preferred =
        if (channel == ForwardChannel.WHATSAPP_BUSINESS) WhatsAppType.WHATSAPP_BUSINESS
        else WhatsAppType.WHATSAPP
      return WhatsAppLauncher.resolveInstalledAppType(context, preferred)?.packageName
    }
    val candidates = channelPackages[channel] ?: return null
    return candidates.firstOrNull { WhatsAppLauncher.isPackageInstalled(context, it) }
  }

  fun isEmailAvailable(context: Context): Boolean {
    return try {
      val intent = Intent(Intent.ACTION_SENDTO, Uri.parse("mailto:"))
      intent.resolveActivity(context.packageManager) != null
    } catch (_: Exception) {
      false
    }
  }

  fun isChannelAvailable(context: Context, channel: ForwardChannel): Boolean =
    when (channel) {
      ForwardChannel.SMS -> SmsForwarder.hasSendSmsPermission(context)
      ForwardChannel.EMAIL -> isEmailAvailable(context)
      ForwardChannel.WEBHOOK -> WebLinkSender.isNetworkAvailable(context)
      else -> resolveChannelPackage(context, channel) != null
    }

  fun supportsAccessibilityAutoTap(channel: ForwardChannel): Boolean =
    channel == ForwardChannel.WHATSAPP ||
      channel == ForwardChannel.WHATSAPP_BUSINESS ||
      channel == ForwardChannel.TELEGRAM

  fun buildChannelIntent(
    context: Context,
    channel: ForwardChannel,
    phoneDigits: String,
    messageText: String,
    email: String = "",
    telegramHandle: String = "",
    emailSubject: String = "SMS- Sender Message",
  ): Intent? {
    val cleanDigits = phoneDigits.filter { it.isDigit() }
    val encodedText = Uri.encode(messageText)

    return when (channel) {
      ForwardChannel.WHATSAPP,
      ForwardChannel.WHATSAPP_BUSINESS -> {
        val pkg = resolveChannelPackage(context, channel) ?: return null
        if (cleanDigits.isBlank()) return null
        WhatsAppLauncher.buildWhatsAppIntent(cleanDigits, messageText, pkg)
      }
      ForwardChannel.TELEGRAM -> {
        val pkg = resolveChannelPackage(context, channel) ?: return null
        val cleanHandle = telegramHandle.trim().removePrefix("@").filter { !it.isWhitespace() }
        val deepLinkUri =
          when {
            cleanHandle.isNotEmpty() ->
              Uri.parse("https://t.me/$cleanHandle?text=$encodedText")
            cleanDigits.isNotEmpty() ->
              Uri.parse("https://t.me/+$cleanDigits?text=$encodedText")
            else -> null
          }
        if (deepLinkUri != null) {
          Intent(Intent.ACTION_VIEW, deepLinkUri).apply {
            setPackage(pkg)
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP)
          }
        } else {
          Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_TEXT, messageText)
            setPackage(pkg)
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP)
          }
        }
      }
      ForwardChannel.IMO,
      ForwardChannel.MESSENGER,
      ForwardChannel.VIBER -> {
        val pkg = resolveChannelPackage(context, channel) ?: return null
        Intent(Intent.ACTION_SEND).apply {
          type = "text/plain"
          putExtra(Intent.EXTRA_TEXT, messageText)
          setPackage(pkg)
          addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP)
        }
      }
      ForwardChannel.EMAIL -> {
        val cleanEmail = email.trim()
        if (cleanEmail.isEmpty()) return null
        val mailtoUri =
          Uri.parse(
            "mailto:${Uri.encode(cleanEmail)}?subject=${Uri.encode(emailSubject)}&body=$encodedText"
          )
        Intent(Intent.ACTION_SENDTO, mailtoUri).apply {
          putExtra(Intent.EXTRA_EMAIL, arrayOf(cleanEmail))
          putExtra(Intent.EXTRA_SUBJECT, emailSubject)
          putExtra(Intent.EXTRA_TEXT, messageText)
          addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP)
        }
      }
      ForwardChannel.SMS,
      ForwardChannel.WEBHOOK -> null
    }
  }
}
