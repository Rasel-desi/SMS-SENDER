package com.example.automation

import android.Manifest
import android.annotation.SuppressLint
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.telephony.SubscriptionManager
import androidx.core.content.ContextCompat

object SimSlotResolver {
  const val SOURCE_WHATSAPP = 10
  const val SOURCE_WHATSAPP_BUSINESS = 11

  fun isWhatsAppSource(sourceSlot: Int): Boolean =
    sourceSlot == SOURCE_WHATSAPP || sourceSlot == SOURCE_WHATSAPP_BUSINESS

  fun hasPhoneStatePermission(context: Context): Boolean =
    ContextCompat.checkSelfPermission(context, Manifest.permission.READ_PHONE_STATE) ==
      PackageManager.PERMISSION_GRANTED

  fun hasPhoneNumbersPermission(context: Context): Boolean =
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
      ContextCompat.checkSelfPermission(context, Manifest.permission.READ_PHONE_NUMBERS) ==
        PackageManager.PERMISSION_GRANTED || hasPhoneStatePermission(context)
    } else {
      hasPhoneStatePermission(context)
    }

  @SuppressLint("MissingPermission")
  fun getSimCarrierNames(context: Context): Pair<String, String> {
    if (!hasPhoneStatePermission(context)) return "" to ""
    return try {
      val manager = context.getSystemService(SubscriptionManager::class.java) ?: return "" to ""
      val list = manager.activeSubscriptionInfoList.orEmpty()
      val sim1 =
        list.firstOrNull { it.simSlotIndex == 0 }?.let { info ->
          (info.displayName?.toString()?.takeIf { it.isNotBlank() }
            ?: info.carrierName?.toString()?.takeIf { it.isNotBlank() }).orEmpty()
        }.orEmpty()
      val sim2 =
        list.firstOrNull { it.simSlotIndex == 1 }?.let { info ->
          (info.displayName?.toString()?.takeIf { it.isNotBlank() }
            ?: info.carrierName?.toString()?.takeIf { it.isNotBlank() }).orEmpty()
        }.orEmpty()
      sim1 to sim2
    } catch (_: SecurityException) {
      "" to ""
    } catch (_: Exception) {
      "" to ""
    }
  }

  @SuppressLint("MissingPermission", "HardwareIds")
  fun getSimPhoneNumbers(context: Context): Pair<String, String> {
    if (!hasPhoneStatePermission(context) && !hasPhoneNumbersPermission(context)) return "" to ""
    return try {
      val manager = context.getSystemService(SubscriptionManager::class.java) ?: return "" to ""
      val list = manager.activeSubscriptionInfoList.orEmpty()

      fun readNumber(slotIndex: Int): String {
        val info = list.firstOrNull { it.simSlotIndex == slotIndex } ?: return ""
        val apiNumber =
          if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            runCatching { manager.getPhoneNumber(info.subscriptionId) }.getOrNull().orEmpty()
          } else {
            ""
          }
        @Suppress("DEPRECATION")
        val legacyNumber = runCatching { info.number }.getOrNull().orEmpty()
        return (apiNumber.takeIf { it.isNotBlank() } ?: legacyNumber).trim()
      }

      readNumber(0) to readNumber(1)
    } catch (_: SecurityException) {
      "" to ""
    } catch (_: Exception) {
      "" to ""
    }
  }

  @SuppressLint("MissingPermission")
  fun resolveSimSlotFromSubscriptionId(context: Context, subscriptionId: Int): Int {
    if (subscriptionId < 0 || !hasPhoneStatePermission(context)) return 0
    return try {
      val manager = context.getSystemService(SubscriptionManager::class.java) ?: return 0
      val info =
        manager.getActiveSubscriptionInfo(subscriptionId)
          ?: manager.activeSubscriptionInfoList?.firstOrNull { it.subscriptionId == subscriptionId }
      slotIndexToSimNumber(info?.simSlotIndex ?: -1)
    } catch (_: SecurityException) {
      0
    } catch (_: Exception) {
      0
    }
  }

  fun resolveSimSlotFromIntent(context: Context, intent: Intent): Int {
    val extras = intent.extras ?: return 0

    val slotKeys =
      buildList {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
          add(SubscriptionManager.EXTRA_SLOT_INDEX)
        }
        add("slot")
        add("simSlot")
        add("sim_slot")
        add("phone")
        add("com.android.phone.extra.slot")
      }
    for (key in slotKeys) {
      if (extras.containsKey(key)) {
        val rawSlot = extras.getInt(key, -1)
        val simNumber = slotIndexToSimNumber(rawSlot)
        if (simNumber in 1..2) return simNumber
      }
    }

    val subKeys =
      listOf(
        SubscriptionManager.EXTRA_SUBSCRIPTION_INDEX,
        "subscription",
        "sub_id",
        "simId",
      )
    for (key in subKeys) {
      if (extras.containsKey(key)) {
        val subId = extras.getInt(key, -1)
        val simNumber = resolveSimSlotFromSubscriptionId(context, subId)
        if (simNumber in 1..2) return simNumber
      }
    }

    return 0
  }

  fun slotIndexToSimNumber(slotIndex: Int): Int =
    when (slotIndex) {
      0 -> 1
      1 -> 2
      else -> 0
    }

  fun isSimMonitored(
    simSlotIndex: Int,
    monitorSim1: Boolean,
    monitorSim2: Boolean,
  ): Boolean =
    when (simSlotIndex) {
      1 -> monitorSim1
      2 -> monitorSim2
      else -> monitorSim1 || monitorSim2
    }
}
