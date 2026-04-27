package com.mealdecider.ui.screens.settings

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.mealdecider.data.repository.SettingsRepository
import com.mealdecider.domain.model.AppSettings
import com.mealdecider.notification.NotificationHelper
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class SettingsViewModel(
    private val settingsRepository: SettingsRepository,
    private val context: Context
) : ViewModel() {

    val settings: StateFlow<AppSettings> = settingsRepository.settingsFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), AppSettings())

    fun setRepetitionDays(days: Int) {
        viewModelScope.launch { settingsRepository.setRepetitionDays(days) }
    }

    fun setBreakfastEnabled(enabled: Boolean) {
        viewModelScope.launch {
            settingsRepository.setBreakfastEnabled(enabled)
            reschedule()
        }
    }

    fun setBreakfastTime(hour: Int, minute: Int) {
        viewModelScope.launch {
            settingsRepository.setBreakfastTime(hour, minute)
            reschedule()
        }
    }

    fun setLunchEnabled(enabled: Boolean) {
        viewModelScope.launch {
            settingsRepository.setLunchEnabled(enabled)
            reschedule()
        }
    }

    fun setLunchTime(hour: Int, minute: Int) {
        viewModelScope.launch {
            settingsRepository.setLunchTime(hour, minute)
            reschedule()
        }
    }

    fun setDinnerEnabled(enabled: Boolean) {
        viewModelScope.launch {
            settingsRepository.setDinnerEnabled(enabled)
            reschedule()
        }
    }

    fun setDinnerTime(hour: Int, minute: Int) {
        viewModelScope.launch {
            settingsRepository.setDinnerTime(hour, minute)
            reschedule()
        }
    }

    private suspend fun reschedule() {
        val s = settingsRepository.getSettings()
        NotificationHelper.scheduleAll(context, s)
    }

    class Factory(private val repo: SettingsRepository, private val ctx: Context) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T =
            SettingsViewModel(repo, ctx) as T
    }
}
