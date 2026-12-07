package com.example.entreno

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.entreno.ui.EntrenoNavHost
import com.example.entreno.ui.routines.RoutineViewModel
import com.example.entreno.ui.theme.EntrenoTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        val repository = (application as EntrenoApplication).routineRepository
        val factory = viewModelFactory { initializer { RoutineViewModel(repository) } }
        val routineViewModel = ViewModelProvider(this, factory)[RoutineViewModel::class.java]

        setContent {
            EntrenoTheme {
                EntrenoNavHost(routineViewModel)
            }
        }
    }
}
