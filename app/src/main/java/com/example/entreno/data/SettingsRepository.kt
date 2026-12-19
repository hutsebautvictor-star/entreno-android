package com.example.entreno.data

import android.content.SharedPreferences
import androidx.core.content.edit
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

enum class ThemeMode { SYSTEM, LIGHT, DARK }
enum class WeightUnit { KG, LB }

data class Settings(
    val themeMode: ThemeMode = ThemeMode.SYSTEM,
    val weightUnit: WeightUnit = WeightUnit.KG,
    val reminderDays: Set<Int> = emptySet(),
    val reminderHour: Int = 18,
    val reminderMinute: Int = 0,
)

class SettingsRepository(private val prefs: SharedPreferences) {

    private val _settings = MutableStateFlow(read())
    val settings: StateFlow<Settings> = _settings.asStateFlow()

    fun setThemeMode(mode: ThemeMode) {
        prefs.edit { putString(KEY_THEME, mode.name) }
        _settings.update { it.copy(themeMode = mode) }
    }

    fun setWeightUnit(unit: WeightUnit) {
        prefs.edit { putString(KEY_UNIT, unit.name) }
        _settings.update { it.copy(weightUnit = unit) }
    }

    fun setReminder(days: Set<Int>, hour: Int, minute: Int) {
        prefs.edit {
            putStringSet(KEY_DAYS, days.map { it.toString() }.toSet())
            putInt(KEY_HOUR, hour)
            putInt(KEY_MINUTE, minute)
        }
        _settings.update { it.copy(reminderDays = days, reminderHour = hour, reminderMinute = minute) }
    }

    private fun read() = Settings(
        themeMode = ThemeMode.valueOf(prefs.getString(KEY_THEME, null) ?: ThemeMode.SYSTEM.name),
        weightUnit = WeightUnit.valueOf(prefs.getString(KEY_UNIT, null) ?: WeightUnit.KG.name),
        reminderDays = prefs.getStringSet(KEY_DAYS, null)?.map { it.toInt() }?.toSet() ?: emptySet(),
        reminderHour = prefs.getInt(KEY_HOUR, 18),
        reminderMinute = prefs.getInt(KEY_MINUTE, 0),
    )

    private companion object {
        const val KEY_THEME = "theme_mode"
        const val KEY_UNIT = "weight_unit"
        const val KEY_DAYS = "reminder_days"
        const val KEY_HOUR = "reminder_hour"
        const val KEY_MINUTE = "reminder_minute"
    }
}
