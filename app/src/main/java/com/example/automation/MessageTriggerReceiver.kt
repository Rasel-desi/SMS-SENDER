package com.example.automation

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.example.BartaAutoApplication
import com.example.data.RepeatMode
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class MessageTriggerReceiver : BroadcastReceiver() {
  override fun onReceive(context: Context, intent: Intent) {
    val scheduleId = intent.getLongExtra(MessageAlarmScheduler.EXTRA_SCHEDULE_ID, -1L)
    if (scheduleId <= 0L) return

    val appContext = context.applicationContext ?: context
    val pendingResult = goAsync()
    CoroutineScope(Dispatchers.IO).launch {
      try {
        val repo = BartaAutoApplication.repositoryFor(appContext)
        val item = repo.getScheduledMessageById(scheduleId) ?: return@launch
        if (!item.isEnabled) return@launch

        val now = System.currentTimeMillis()

        // Reschedule immediately if repeating so next occurrence is never missed
        if (item.repeatMode != RepeatMode.ONCE) {
          val nextTime =
            MessageAlarmScheduler.computeNextOccurrence(item.scheduledTimeMillis, item.repeatMode)
          val updated = item.copy(scheduledTimeMillis = nextTime, lastRunAt = now)
          repo.updateScheduledMessage(updated)
          MessageAlarmScheduler.schedule(appContext, updated)
        }

        ScheduledMessageDispatcher.dispatch(
          context = appContext,
          repository = repo,
          schedule = item,
          sourceTag = "schedule",
          updateScheduleRecord = true,
        )
      } catch (_: Exception) {
      } finally {
        pendingResult.finish()
      }
    }
  }
}
