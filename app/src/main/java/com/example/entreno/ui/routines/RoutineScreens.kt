package com.example.entreno.ui.routines

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedCard
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.entreno.data.Routine
import com.example.entreno.ui.OutlineSection
import com.example.entreno.ui.Screen
import com.example.entreno.ui.ScreenTitle

@Composable
fun RoutinesScreen(state: RoutineUiState, onCreate: () -> Unit, onRoutine: (Int) -> Unit) {
    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
        LazyColumn(
            modifier = Modifier.widthIn(max = 600.dp).fillMaxSize(),
            contentPadding = PaddingValues(24.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            item {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    ScreenTitle("Mis rutinas")
                    Button(onClick = onCreate) { Text("Nueva rutina") }
                }
            }
            when (state) {
                RoutineUiState.Loading -> item { CircularProgressIndicator() }
                RoutineUiState.Error -> item { Text("No se pudieron cargar las rutinas.") }
                is RoutineUiState.Ready -> {
                    if (state.routines.isEmpty()) {
                        item { Text("Todavía no hay rutinas.") }
                    }
                    items(state.routines, key = { it.id }) { routine ->
                        OutlinedCard(onClick = { onRoutine(routine.id) }, modifier = Modifier.fillMaxWidth()) {
                            Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                Text(routine.name, style = MaterialTheme.typography.titleLarge)
                                Text(routine.exercises)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun RoutineDetailScreen(state: RoutineUiState, id: Int, onBack: () -> Unit, onEdit: () -> Unit, onTrain: () -> Unit) {
    Screen("Detalle de rutina", onBack) {
        when (state) {
            RoutineUiState.Loading -> CircularProgressIndicator()
            RoutineUiState.Error -> Text("No se pudo cargar la rutina.")
            is RoutineUiState.Ready -> {
                val routine = state.routines.find { it.id == id }
                if (routine == null) {
                    Text("No se encontró la rutina.")
                } else {
                    OutlineSection(routine.name, routine.exercises)
                    Button(onClick = onTrain) { Text("Empezar entrenamiento") }
                    OutlinedButton(onClick = onEdit) { Text("Editar rutina") }
                }
            }
        }
    }
}

@Composable
fun RoutineEditorScreen(routineId: Int?, routine: Routine?, onBack: () -> Unit) {
    Screen(if (routineId == null) "Nueva rutina" else "Editar rutina", onBack) {
        OutlinedTextField(
            value = routine?.name.orEmpty(),
            onValueChange = {},
            label = { Text("Nombre de la rutina") },
            enabled = false,
            modifier = Modifier.fillMaxWidth(),
        )
        OutlineSection("Ejercicios", routine?.exercises ?: "Aquí se añadirán los ejercicios de la rutina.")
        Button(onClick = {}, enabled = false) { Text("Guardar rutina") }
    }
}
