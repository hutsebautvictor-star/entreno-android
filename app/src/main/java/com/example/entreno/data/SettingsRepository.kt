package com.example.entreno.data

import android.content.SharedPreferences
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

enum class ThemeMode { SYSTEM, LIGHT, DARK }
enum class WeightUnit { KG, LB }

data class Settings(
    val themeMode: ThemeMode = ThemeMode.SYSTEM,
    val weightUnit: WeightUnit = WeightUnit.KG,
)

class SettingsRepository(private val prefs: SharedPreferences) {

    private val _settings = MutableStateFlow(read())
    val settings: StateFlow<Settings> = _settings.asStateFlow()

    fun setThemeMode(mode: ThemeMode) {
        prefs.edit().putString(KEY_THEME, mode.name).apply()
        _settings.update { it.copy(themeMode = mode) }
    }

    fun setWeightUnit(unit: WeightUnit) {
        prefs.edit().putString(KEY_UNIT, unit.name).apply()
        _settings.update { it.copy(weightUnit = unit) }
    }

    private fun read() = Settings(
        themeMode = ThemeMode.valueOf(prefs.getString(KEY_THEME, null) ?: ThemeMode.SYSTEM.name),
        weightUnit = WeightUnit.valueOf(prefs.getString(KEY_UNIT, null) ?: WeightUnit.KG.name),
    )

    private companion object {
        const val KEY_THEME = "theme_mode"
        const val KEY_UNIT = "weight_unit"
    }
}