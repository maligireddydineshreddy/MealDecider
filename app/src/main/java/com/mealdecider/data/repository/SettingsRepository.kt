package com.mealdecider.data.repository

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.*
import androidx.datastore.preferences.preferencesDataStore
import com.mealdecider.domain.model.AppSettings
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import java.io.IOException

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "settings")

class SettingsRepository(private val context: Context) {

    private object Keys {
        val REPETITION_DAYS = intPreferencesKey("repetition_days")
        val BREAKFAST_ENABLED = booleanPreferencesKey("breakfast_enabled")
        val BREAKFAST_HOUR = intPreferencesKey("breakfast_hour")
        val BREAKFAST_MINUTE = intPreferencesKey("breakfast_minute")
        val LUNCH_ENABLED = booleanPreferencesKey("lunch_enabled")
        val LUNCH_HOUR = intPreferencesKey("lunch_hour")
        val LUNCH_MINUTE = intPreferencesKey("lunch_minute")
        val DINNER_ENABLED = booleanPreferencesKey("dinner_enabled")
        val DINNER_HOUR = intPreferencesKey("dinner_hour")
        val DINNER_MINUTE = intPreferencesKey("dinner_minute")
        val ONBOARDING_DONE = booleanPreferencesKey("onboarding_done")
    }

    val settingsFlow: Flow<AppSettings> = context.dataStore.data
        .catch { e -> if (e is IOException) emit(emptyPreferences()) else throw e }
        .map { prefs -> prefs.toSettings() }

    suspend fun getSettings(): AppSettings =
        context.dataStore.data
            .catch { e -> if (e is IOException) emit(emptyPreferences()) else throw e }
            .map { it.toSettings() }
            .first()

    suspend fun setRepetitionDays(days: Int) = update { it[Keys.REPETITION_DAYS] = days }
    suspend fun setBreakfastEnabled(enabled: Boolean) = update { it[Keys.BREAKFAST_ENABLED] = enabled }
    suspend fun setBreakfastTime(hour: Int, minute: Int) = update {
        it[Keys.BREAKFAST_HOUR] = hour; it[Keys.BREAKFAST_MINUTE] = minute
    }
    suspend fun setLunchEnabled(enabled: Boolean) = update { it[Keys.LUNCH_ENABLED] = enabled }
    suspend fun setLunchTime(hour: Int, minute: Int) = update {
        it[Keys.LUNCH_HOUR] = hour; it[Keys.LUNCH_MINUTE] = minute
    }
    suspend fun setDinnerEnabled(enabled: Boolean) = update { it[Keys.DINNER_ENABLED] = enabled }
    suspend fun setDinnerTime(hour: Int, minute: Int) = update {
        it[Keys.DINNER_HOUR] = hour; it[Keys.DINNER_MINUTE] = minute
    }
    suspend fun setOnboardingCompleted() = update { it[Keys.ONBOARDING_DONE] = true }

    private suspend fun update(block: (MutablePreferences) -> Unit) {
        context.dataStore.edit(block)
    }

    private fun Preferences.toSettings() = AppSettings(
        repetitionDays = this[Keys.REPETITION_DAYS] ?: 3,
        breakfastEnabled = this[Keys.BREAKFAST_ENABLED] ?: true,
        breakfastHour = this[Keys.BREAKFAST_HOUR] ?: 6,
        breakfastMinute = this[Keys.BREAKFAST_MINUTE] ?: 0,
        lunchEnabled = this[Keys.LUNCH_ENABLED] ?: true,
        lunchHour = this[Keys.LUNCH_HOUR] ?: 12,
        lunchMinute = this[Keys.LUNCH_MINUTE] ?: 0,
        dinnerEnabled = this[Keys.DINNER_ENABLED] ?: true,
        dinnerHour = this[Keys.DINNER_HOUR] ?: 18,
        dinnerMinute = this[Keys.DINNER_MINUTE] ?: 30,
        onboardingCompleted = this[Keys.ONBOARDING_DONE] ?: false
    )
}
