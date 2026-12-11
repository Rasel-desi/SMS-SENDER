package com.example.automation

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.example.BartaAutoApplication
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class WebhookRetryReceiver : BroadcastReceiver() {
  override fun onReceive(context: Context, intent: Intent) {
    if (intent.action != WebhookRetryScheduler.ACTION_RETRY_WEBHOOK) return

    val appContext = context.applicationContext ?: context
    val pendingResult = goAsync()
    CoroutineScope(Dispatchers.IO).launch {
      try {
        val repo = BartaAutoApplication.repositoryFor(appContext)
        WebhookRetryScheduler.processDueRetries(appContext, repo)
      } catch (_: Exception) {
      } finally {
        pendingResult.finish()
      }
    }
  }
}
