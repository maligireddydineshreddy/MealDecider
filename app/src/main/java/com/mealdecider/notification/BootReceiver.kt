package com.mealdecider.notification

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.mealdecider.MealDeciderApp
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class BootReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action != Intent.ACTION_BOOT_COMPLETED) return
        val app = context.applicationContext as MealDeciderApp
        val pending = goAsync()
        CoroutineScope(Dispatchers.IO).launch {
            try {
                val settings = app.settingsRepository.getSettings()
                NotificationHelper.scheduleAll(context, settings)
            } finally {
                pending.finish()
            }
        }
    }
}
