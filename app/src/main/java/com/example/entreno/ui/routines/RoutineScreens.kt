package com.example.entreno.ui.routines

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedCard
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.entreno.data.Routine
import com.example.entreno.ui.ListScreen
import com.example.entreno.ui.OutlineSection
import com.example.entreno.ui.Screen
import com.example.entreno.ui.ScreenTitle

@Composable
fun RoutinesScreen(state: RoutineUiState, onCreate: () -> Unit, onRoutine: (Int) -> Unit) {
    ListScreen {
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

@Composable
fun RoutineDetailScreen(
    state: RoutineUiState,
    id: Int,
    onBack: () -> Unit,
    onEdit: () -> Unit,
    onDelete: (Routine) -> Unit,
    onTrain: () -> Unit,
) {
    Screen("Detalle de rutina", onBack) {
        when (state) {
            RoutineUiState.Loading -> CircularProgressIndicator()
            RoutineUiState.Error -> Text("No se pudo cargar la rutina.")
            is RoutineUiState.Ready -> {
                val routine = state.routines.find { it.id == id }
                if (routine == null) {
                    Text("No se encontró la rutina.")
                    return@Screen
                }
                OutlineSection(routine.name, routine.exercises)
                Button(onClick = onTrain) { Text("Empezar entrenamiento") }
                OutlinedButton(onClick = onEdit) { Text("Editar rutina") }
                DeleteRoutineButton(routine) {
                    onDelete(routine)
                    onBack()
                }
                val exercises = remember(routine) { routine.catalogExercises() }
                if (exercises.isNotEmpty()) {
                    Text(
                        "Vídeos de ejercicios",
                        style = MaterialTheme.typography.titleMedium,
                        modifier = Modifier.padding(top = 8.dp),
                    )
                    exercises.forEach { exercise ->
                        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                            Text(exercise.name, Modifier.weight(1f))
                            ExerciseVideoButton(exercise)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun DeleteRoutineButton(routine: Routine, onConfirm: () -> Unit) {
    var confirmDelete by rememberSaveable(routine.id) { mutableStateOf(false) }
    TextButton(onClick = { confirmDelete = true }) {
        Text("Eliminar rutina", color = MaterialTheme.colorScheme.error)
    }
    if (!confirmDelete) return

    AlertDialog(
        onDismissRequest = { confirmDelete = false },
        title = { Text("¿Eliminar «${routine.name}»?") },
        text = { Text("Se conservarán los entrenamientos del historial. Esta acción no se puede deshacer.") },
        dismissButton = {
            TextButton(onClick = { confirmDelete = false }) { Text("Cancelar") }
        },
        confirmButton = {
            TextButton(onClick = {
                confirmDelete = false
                onConfirm()
            }) {
                Text("Eliminar", color = MaterialTheme.colorScheme.error)
            }
        },
    )
}

@Composable
fun RoutineEditorScreen(
    routineId: Int?,
    routine: Routine?,
    onSave: (routineId: Int?, name: String, exercises: String) -> Unit,
    onBack: () -> Unit,
) {
    var name by rememberSaveable(routineId, routine?.name) { mutableStateOf(routine?.name.orEmpty()) }
    var selectedNames by rememberSaveable(routineId, routine?.exercises) {
        mutableStateOf(routine?.catalogExercises().orEmpty().map { it.name })
    }
    var search by rememberSaveable(routineId) { mutableStateOf("") }
    val results = remember(search) { searchExercises(search) }
    // El orden de la rutina no depende del filtro ni del orden de selección.
    val exercises = remember(selectedNames) {
        exerciseCatalog.filter { it.name in selectedNames }.joinToString(" · ") { it.name }
    }

    Screen(
        title = if (routineId == null) "Nueva rutina" else "Editar rutina",
        onBack = onBack,
        titleAction = {
            Button(
                onClick = {
                    onSave(routineId, name, exercises)
                    onBack()
                },
                enabled = name.isNotBlank() && exercises.isNotEmpty(),
            ) {
                Text("Guardar rutina")
            }
        },
    ) {
        OutlinedTextField(
            value = name,
            onValueChange = { name = it },
            label = { Text("Nombre de la rutina") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth(),
        )
        OutlineSection(
            "Ejercicios",
            exercises.ifEmpty { "Selecciona al menos un ejercicio." },
        )
        OutlinedTextField(
            value = search,
            onValueChange = { search = it },
            label = { Text("Buscar por nombre o grupo muscular") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth(),
            trailingIcon = {
                if (search.isNotEmpty()) {
                    TextButton(onClick = { search = "" }) { Text("Limpiar") }
                }
            },
        )
        if (results.isEmpty()) {
            Text("No se encontraron ejercicios. Prueba con otro nombre o grupo muscular.")
        }
        results.forEach { exercise ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Checkbox(
                    checked = exercise.name in selectedNames,
                    onCheckedChange = { checked ->
                        selectedNames = if (checked) selectedNames + exercise.name else selectedNames - exercise.name
                    },
                )
                Column(Modifier.weight(1f).padding(start = 8.dp)) {
                    Text(exercise.name)
                    Text(
                        exercise.muscleGroup,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                ExerciseVideoButton(exercise)
            }
        }
    }
}
