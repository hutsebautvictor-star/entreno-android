package com.example.entreno

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.runtime.getValue
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.entreno.data.ThemeMode
import com.example.entreno.ui.EntrenoNavHost
import com.example.entreno.ui.account.AccountViewModel
import com.example.entreno.ui.account.SettingsViewModel
import com.example.entreno.ui.routines.RoutineViewModel
import com.example.entreno.ui.theme.EntrenoTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        val app = application as EntrenoApplication
        val factory = viewModelFactory {
            initializer { RoutineViewModel(app.routineRepository) }
            initializer { AccountViewModel(app.userRepository) }
            initializer { SettingsViewModel(app.settingsRepository, app.reminderScheduler) }
        }
        val provider = ViewModelProvider(this, factory)
        val routineViewModel = provider[RoutineViewModel::class.java]
        val accountViewModel = provider[AccountViewModel::class.java]
        val settingsViewModel = provider[SettingsViewModel::class.java]

        setContent {
            val settings by settingsViewModel.settings.collectAsStateWithLifecycle()
            val darkTheme = when (settings.themeMode) {
                ThemeMode.LIGHT -> false
                ThemeMode.DARK -> true
                ThemeMode.SYSTEM -> isSystemInDarkTheme()
            }
            EntrenoTheme(darkTheme = darkTheme) {
                EntrenoNavHost(routineViewModel, accountViewModel, settingsViewModel, app.workoutRepository)
            }
        }
    }
}
