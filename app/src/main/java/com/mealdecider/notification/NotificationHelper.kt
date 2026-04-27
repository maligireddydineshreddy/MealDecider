package com.mealdecider.notification

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import com.mealdecider.domain.model.AppSettings
import com.mealdecider.domain.model.MealType
import java.util.Calendar

object NotificationHelper {

    fun scheduleAll(context: Context, settings: AppSettings) {
        if (settings.breakfastEnabled) {
            schedule(context, MealType.BREAKFAST, settings.breakfastHour, settings.breakfastMinute)
        } else {
            cancel(context, MealType.BREAKFAST)
        }
        if (settings.lunchEnabled) {
            schedule(context, MealType.LUNCH, settings.lunchHour, settings.lunchMinute)
        } else {
            cancel(context, MealType.LUNCH)
        }
        if (settings.dinnerEnabled) {
            schedule(context, MealType.DINNER, settings.dinnerHour, settings.dinnerMinute)
        } else {
            cancel(context, MealType.DINNER)
        }
    }

    fun schedule(context: Context, mealType: MealType, hour: Int, minute: Int) {
        val alarmManager = context.getSystemService(AlarmManager::class.java)
        val pending = buildPendingIntent(context, mealType)

        val trigger = Calendar.getInstance().apply {
            set(Calendar.HOUR_OF_DAY, hour)
            set(Calendar.MINUTE, minute)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
            if (before(Calendar.getInstance())) add(Calendar.DAY_OF_YEAR, 1)
        }

        alarmManager.setRepeating(
            AlarmManager.RTC_WAKEUP,
            trigger.timeInMillis,
            AlarmManager.INTERVAL_DAY,
            pending
        )
    }

    fun cancel(context: Context, mealType: MealType) {
        val alarmManager = context.getSystemService(AlarmManager::class.java)
        alarmManager.cancel(buildPendingIntent(context, mealType))
    }

    private fun buildPendingIntent(context: Context, mealType: MealType): PendingIntent {
        val intent = Intent(context, MealNotificationReceiver::class.java).apply {
            putExtra(MealNotificationReceiver.EXTRA_MEAL_TYPE, mealType.name)
        }
        return PendingIntent.getBroadcast(
            context,
            mealType.notificationRequestCode,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
    }
}
