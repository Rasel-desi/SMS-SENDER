package com.example

import android.app.Application
import android.content.Context
import com.example.automation.NotificationHelper
import com.example.data.AppDatabase
import com.example.data.AutoMessageRepository

class BartaAutoApplication : Application() {
  val database: AppDatabase by lazy { AppDatabase.getInstance(this) }

  val repository: AutoMessageRepository by lazy { AutoMessageRepository(this, database) }

  override fun onCreate() {
    super.onCreate()
    NotificationHelper.ensureChannel(this)
  }

  companion object {
    fun repositoryFor(context: Context): AutoMessageRepository {
      val app = context.applicationContext as? BartaAutoApplication
      if (app != null) {
        return app.repository
      }
      val safeContext = context.applicationContext ?: context
      return AutoMessageRepository(safeContext, AppDatabase.getInstance(safeContext))
    }
  }
}
