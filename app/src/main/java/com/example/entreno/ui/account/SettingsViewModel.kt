package com.example.entreno.ui.account

import androidx.lifecycle.ViewModel
import com.example.entreno.data.Settings
import com.example.entreno.data.SettingsRepository
import com.example.entreno.data.ThemeMode
import com.example.entreno.data.WeightUnit
import kotlinx.coroutines.flow.StateFlow

class SettingsViewModel(private val repository: SettingsRepository) : ViewModel() {
    val settings: StateFlow<Settings> = repository.settings

    fun setThemeMode(mode: ThemeMode) = repository.setThemeMode(mode)
    fun setWeightUnit(unit: WeightUnit) = repository.setWeightUnit(unit)
}