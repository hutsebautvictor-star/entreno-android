package com.example.entreno.ui.account

import androidx.lifecycle.ViewModel
import com.example.entreno.data.Settings
import com.example.entreno.data.SettingsRepository
import com.example.entreno.data.ThemeMode
import com.example.entreno.data.WeightUnit
import com.example.entreno.reminders.ReminderScheduler
import kotlinx.coroutines.flow.StateFlow

class SettingsViewModel(
    private val repository: SettingsRepository,
    private val scheduler: ReminderScheduler,
) : ViewModel() {

    val settings: StateFlow<Settings> = repository.settings

    init {
        // Vuelve a programar el aviso al abrir la app (por si el móvil se reinició).
        val current = settings.value
        scheduler.schedule(current.reminderDays, current.reminderHour, current.reminderMinute)
    }

    fun setThemeMode(mode: ThemeMode) = repository.setThemeMode(mode)
    fun setWeightUnit(unit: WeightUnit) = repository.setWeightUnit(unit)

    fun setReminder(days: Set<Int>, hour: Int, minute: Int) {
        repository.setReminder(days, hour, minute)
        scheduler.schedule(days, hour, minute)
    }
}