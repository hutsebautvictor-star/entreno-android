package com.example.entreno

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.entreno.ui.EntrenoNavHost
import com.example.entreno.ui.account.AccountViewModel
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
        }
        val provider = ViewModelProvider(this, factory)
        val routineViewModel = provider[RoutineViewModel::class.java]
        val accountViewModel = provider[AccountViewModel::class.java]

        setContent {
            EntrenoTheme {
                EntrenoNavHost(routineViewModel, accountViewModel)
            }
        }
    }
}