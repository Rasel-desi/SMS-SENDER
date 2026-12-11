package com.example.automation

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.example.BartaAutoApplication
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

class BootCompletedReceiver : BroadcastReceiver() {
  override fun onReceive(context: Context, intent: Intent) {
    val action = intent.action ?: return
    if (
      action != Intent.ACTION_BOOT_COMPLETED && action != Intent.ACTION_MY_PACKAGE_REPLACED
    ) {
      return
    }

    val appContext = context.applicationContext ?: context
    val pendingResult = goAsync()
    CoroutineScope(Dispatchers.IO).launch {
      try {
        val repo = BartaAutoApplication.repositoryFor(appContext)
        val activeSchedules = repo.getAllEnabledSchedules()
        activeSchedules.forEach { schedule ->
          MessageAlarmScheduler.schedule(appContext, schedule)
        }
        if (repo.webhookAutoRetry.first()) {
          WebhookRetryScheduler.scheduleNextAlarm(appContext, repo)
        }
      } catch (_: Exception) {
      } finally {
        pendingResult.finish()
      }
    }
  }
}
