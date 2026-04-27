package com.mealdecider

import android.app.Application
import android.app.NotificationChannel
import android.app.NotificationManager
import com.mealdecider.data.local.AppDatabase
import com.mealdecider.data.repository.DishRepository
import com.mealdecider.data.repository.MealLogRepository
import com.mealdecider.data.repository.SettingsRepository
import com.mealdecider.domain.usecase.SuggestDishUseCase

class MealDeciderApp : Application() {

    val database by lazy { AppDatabase.getInstance(this) }
    val dishRepository by lazy { DishRepository(database.dishDao()) }
    val mealLogRepository by lazy { MealLogRepository(database.mealLogDao()) }
    val settingsRepository by lazy { SettingsRepository(this) }
    val suggestDishUseCase by lazy { SuggestDishUseCase(dishRepository, mealLogRepository) }

    override fun onCreate() {
        super.onCreate()
        createNotificationChannel()
    }

    private fun createNotificationChannel() {
        val channel = NotificationChannel(
            NOTIFICATION_CHANNEL_ID,
            "Meal Reminders",
            NotificationManager.IMPORTANCE_DEFAULT
        ).apply {
            description = "Daily meal suggestion reminders"
        }
        val manager = getSystemService(NotificationManager::class.java)
        manager.createNotificationChannel(channel)
    }

    companion object {
        const val NOTIFICATION_CHANNEL_ID = "meal_reminders"
    }
}
