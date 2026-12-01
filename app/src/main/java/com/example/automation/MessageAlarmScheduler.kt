package com.example.automation

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.provider.Settings
import com.example.data.RepeatMode
import com.example.data.ScheduledMessageEntity
import java.util.Calendar

object MessageAlarmScheduler {
  const val EXTRA_SCHEDULE_ID = "extra_schedule_id"

  fun canScheduleExactAlarms(context: Context): Boolean {
    return try {
      val alarmManager =
        context.getSystemService(Context.ALARM_SERVICE) as? AlarmManager ?: return false
      if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
        alarmManager.canScheduleExactAlarms()
      } else {
        true
      }
    } catch (_: Exception) {
      false
    }
  }

  fun openExactAlarmSettings(context: Context) {
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
      try {
        val intent =
          Intent(Settings.ACTION_REQUEST_SCHEDULE_EXACT_ALARM).apply {
            data = Uri.parse("package:${context.packageName}")
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
          }
        context.startActivity(intent)
      } catch (_: Exception) {}
    }
  }

  fun schedule(context: Context, item: ScheduledMessageEntity) {
    cancel(context, item.id)
    if (!item.isEnabled) return

    val triggerAt =
      if (item.scheduledTimeMillis <= System.currentTimeMillis()) {
        if (item.repeatMode == RepeatMode.ONCE) {
          System.currentTimeMillis() + 5_000L
        } else {
          computeNextOccurrence(item.scheduledTimeMillis, item.repeatMode)
        }
      } else {
        item.scheduledTimeMillis
      }

    val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as? AlarmManager ?: return
    val pendingIntent = buildPendingIntent(context, item.id)

    try {
      if (canScheduleExactAlarms(context)) {
        alarmManager.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerAt, pendingIntent)
      } else {
        alarmManager.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerAt, pendingIntent)
      }
    } catch (_: SecurityException) {
      try {
        alarmManager.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerAt, pendingIntent)
      } catch (_: Exception) {}
    } catch (_: Exception) {}
  }

  fun cancel(context: Context, scheduleId: Long) {
    try {
      val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as? AlarmManager ?: return
      alarmManager.cancel(buildPendingIntent(context, scheduleId))
    } catch (_: Exception) {}
  }

  fun computeNextOccurrence(currentMillis: Long, repeatMode: RepeatMode): Long {
    val now = System.currentTimeMillis()
    val cal = Calendar.getInstance().apply { timeInMillis = currentMillis }
    when (repeatMode) {
      RepeatMode.ONCE -> return currentMillis
      RepeatMode.HOURLY -> {
        do {
          cal.add(Calendar.HOUR_OF_DAY, 1)
        } while (cal.timeInMillis <= now)
      }
      RepeatMode.DAILY -> {
        do {
          cal.add(Calendar.DAY_OF_YEAR, 1)
        } while (cal.timeInMillis <= now)
      }
      RepeatMode.WEEKLY -> {
        do {
          cal.add(Calendar.WEEK_OF_YEAR, 1)
        } while (cal.timeInMillis <= now)
      }
    }
    return cal.timeInMillis
  }

  private fun buildPendingIntent(context: Context, scheduleId: Long): PendingIntent {
    val intent =
      Intent(context, MessageTriggerReceiver::class.java).apply {
        putExtra(EXTRA_SCHEDULE_ID, scheduleId)
      }
    return PendingIntent.getBroadcast(
      context,
      scheduleId.toInt(),
      intent,
      PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
    )
  }
}
