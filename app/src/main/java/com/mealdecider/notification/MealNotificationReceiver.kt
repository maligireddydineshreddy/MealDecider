package com.mealdecider.notification

import android.app.NotificationManager
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import androidx.core.app.NotificationCompat
import com.mealdecider.MealDeciderApp
import com.mealdecider.MainActivity
import com.mealdecider.R
import com.mealdecider.domain.model.MealType
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class MealNotificationReceiver : BroadcastReceiver() {

    companion object {
        const val EXTRA_MEAL_TYPE = "meal_type"
    }

    override fun onReceive(context: Context, intent: Intent) {
        val mealTypeName = intent.getStringExtra(EXTRA_MEAL_TYPE) ?: return
        val mealType = MealType.fromName(mealTypeName)
        val app = context.applicationContext as MealDeciderApp

        val pending = goAsync()
        CoroutineScope(Dispatchers.IO).launch {
            try {
                val alreadySelected = app.mealLogRepository.hasLogForToday(mealType)
                if (!alreadySelected) {
                    showNotification(context, mealType)
                }
            } finally {
                pending.finish()
            }
        }
    }

    private fun showNotification(context: Context, mealType: MealType) {
        val tapIntent = Intent(context, MainActivity::class.java).apply {
            putExtra(EXTRA_MEAL_TYPE, mealType.name)
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
        }
        val tapPending = PendingIntent.getActivity(
            context,
            mealType.notificationRequestCode + 100,
            tapIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val notification = NotificationCompat.Builder(context, MealDeciderApp.NOTIFICATION_CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_notification)
            .setContentTitle(mealType.notificationTitle)
            .setContentText("Tap to get a suggestion for ${mealType.displayName.lowercase()}")
            .setAutoCancel(true)
            .setContentIntent(tapPending)
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
            .build()

        context.getSystemService(NotificationManager::class.java)
            .notify(mealType.notificationRequestCode, notification)
    }
}
