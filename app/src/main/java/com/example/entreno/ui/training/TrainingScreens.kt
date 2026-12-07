package com.example.entreno.ui.training

import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import com.example.entreno.data.Routine
import com.example.entreno.ui.OutlineSection
import com.example.entreno.ui.Screen

@Composable
fun WorkoutScreen(routine: Routine?, onBack: () -> Unit) {
    Screen("Entrenamiento activo", onBack) {
        if (routine != null) OutlineSection(routine.name, routine.exercises)
        OutlineSection("Registro de series", "Cada serie tendrá campos de peso y repeticiones.")
        Button(onClick = {}, enabled = false) { Text("Guardar sesión") }
    }
}

@Composable
fun HistoryScreen() {
    Screen("Historial") {
        Text("Aquí aparecerán las sesiones que hayas guardado.")
    }
}

@Composable
fun ProgressScreen() {
    Screen("Progreso") {
        OutlineSection("Gráfico de peso por ejercicio", "Cada punto mostrará el mayor peso registrado en una sesión.")
    }
}
