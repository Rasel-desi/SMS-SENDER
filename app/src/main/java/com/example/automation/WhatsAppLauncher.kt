package com.example.automation

import android.accessibilityservice.AccessibilityServiceInfo
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.provider.Settings
import android.view.accessibility.AccessibilityManager
import androidx.core.app.NotificationManagerCompat
import com.example.data.WhatsAppType

object WhatsAppLauncher {
  fun isPackageInstalled(context: Context, packageName: String): Boolean {
    return try {
      context.packageManager.getPackageInfo(packageName, 0)
      true
    } catch (_: Exception) {
      false
    }
  }

  fun resolveInstalledAppType(context: Context, preferred: WhatsAppType): WhatsAppType? {
    if (isPackageInstalled(context, preferred.packageName)) return preferred
    val fallback =
      if (preferred == WhatsAppType.WHATSAPP) WhatsAppType.WHATSAPP_BUSINESS
      else WhatsAppType.WHATSAPP
    return if (isPackageInstalled(context, fallback.packageName)) fallback else null
  }

  fun buildWhatsAppIntent(
    phoneDigits: String,
    messageText: String,
    packageName: String,
  ): Intent {
    val encodedText = Uri.encode(messageText)
    val cleanDigits = phoneDigits.filter { it.isDigit() }
    val uri = Uri.parse("https://api.whatsapp.com/send?phone=$cleanDigits&text=$encodedText")
    return Intent(Intent.ACTION_VIEW, uri).apply {
      setPackage(packageName)
      addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP)
    }
  }

  fun isAccessibilityServiceEnabled(context: Context): Boolean {
    return try {
      val am =
        context.getSystemService(Context.ACCESSIBILITY_SERVICE) as? AccessibilityManager
          ?: return false
      val expected = ComponentName(context, WhatsAppAutoSendService::class.java)
      val enabledServices =
        am.getEnabledAccessibilityServiceList(AccessibilityServiceInfo.FEEDBACK_ALL_MASK)
      if (
        enabledServices.any {
          val info = it.resolveInfo?.serviceInfo
          info != null && info.packageName == expected.packageName && info.name == expected.className
        }
      ) {
        return true
      }
      val settingValue =
        Settings.Secure.getString(
          context.contentResolver,
          Settings.Secure.ENABLED_ACCESSIBILITY_SERVICES,
        ) ?: return false
      settingValue.split(':').any {
        ComponentName.unflattenFromString(it) == expected
      }
    } catch (_: Exception) {
      false
    }
  }

  fun openAccessibilitySettings(context: Context) {
    try {
      val component = "${context.packageName}/${WhatsAppAutoSendService::class.java.name}"
      val intent =
        Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS).apply {
          addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
          putExtra(":settings:fragment_args_key", component)
        }
      context.startActivity(intent)
    } catch (_: Exception) {
      try {
        context.startActivity(
          Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
          }
        )
      } catch (_: Exception) {}
    }
  }

  fun isNotificationListenerEnabled(context: Context): Boolean {
    return try {
      if (NotificationManagerCompat.getEnabledListenerPackages(context).contains(context.packageName)) {
        return true
      }
      val expected = ComponentName(context, IncomingNotificationListenerService::class.java)
      val settingValue =
        Settings.Secure.getString(context.contentResolver, "enabled_notification_listeners")
          ?: return false
      settingValue.split(':').any { ComponentName.unflattenFromString(it) == expected }
    } catch (_: Exception) {
      false
    }
  }

  fun openNotificationListenerSettings(context: Context) {
    try {
      context.startActivity(
        Intent(Settings.ACTION_NOTIFICATION_LISTENER_SETTINGS).apply {
          addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
      )
    } catch (_: Exception) {
      openAppInfoSettings(context)
    }
  }

  fun openAppInfoSettings(context: Context) {
    try {
      val intent =
        Intent(
            Settings.ACTION_APPLICATION_DETAILS_SETTINGS,
            Uri.fromParts("package", context.packageName, null),
          )
          .apply { addFlags(Intent.FLAG_ACTIVITY_NEW_TASK) }
      context.startActivity(intent)
    } catch (_: Exception) {
      try {
        context.startActivity(
          Intent(Settings.ACTION_SETTINGS).apply { addFlags(Intent.FLAG_ACTIVITY_NEW_TASK) }
        )
      } catch (_: Exception) {}
    }
  }

  fun launchChat(context: Context, intent: Intent): Boolean {
    val service = WhatsAppAutoSendService.instance
    return try {
      if (service != null) {
        service.startActivity(intent)
      } else {
        context.startActivity(intent)
      }
      true
    } catch (_: Exception) {
      false
    }
  }
}
