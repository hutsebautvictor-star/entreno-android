package com.example.entreno.ui.training

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.entreno.data.Routine
import com.example.entreno.data.WeightUnit
import com.example.entreno.data.WorkoutSet
import com.example.entreno.data.exerciseList
import com.example.entreno.ui.ExercisePicker
import com.example.entreno.ui.Screen
import com.example.entreno.ui.factor
import com.example.entreno.ui.formatKg

@Composable
fun WorkoutScreen(
    routine: Routine?,
    unit: WeightUnit,
    workout: WorkoutViewModel,
    onBack: () -> Unit,
    onSaved: () -> Unit,
) {
    LaunchedEffect(workout.saved) {
        if (workout.saved) onSaved()
    }
    Screen(routine?.name ?: "Entrenamiento activo", onBack) {
        val exercises = routine?.exerciseList().orEmpty()
        if (routine == null || exercises.isEmpty()) {
            Text("No hay ejercicios disponibles.")
            return@Screen
        }
        var selectedId by rememberSaveable { mutableStateOf(exercises.first().id) }
        val exercise = exercises.find { it.id == selectedId } ?: exercises.first()
        var weight by rememberSaveable(selectedId, unit) { mutableStateOf("") }
        var reps by rememberSaveable(selectedId) { mutableStateOf("") }
        ExercisePicker(exercises, exercise) { selectedId = it }
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            OutlinedTextField(
                value = weight,
                onValueChange = { weight = it },
                label = { Text("Peso (${unit.name.lowercase()})") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                singleLine = true,
                modifier = Modifier.weight(1f),
            )
            OutlinedTextField(
                value = reps,
                onValueChange = { reps = it },
                label = { Text("Repeticiones") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                singleLine = true,
                modifier = Modifier.weight(1f),
            )
        }
        val kg = weight.replace(',', '.').toDoubleOrNull()?.div(unit.factor)
        val count = reps.toIntOrNull()
        val validWeight = kg != null && kg in 0.0..10000.0
        val validReps = count != null && count in 1..10000
        if (weight.isNotEmpty() && !validWeight) {
            Text("Revisa el peso de la serie.", color = MaterialTheme.colorScheme.error)
        }
        if (reps.isNotEmpty() && !validReps) {
            Text("Revisa el número de repeticiones.", color = MaterialTheme.colorScheme.error)
        }
        OutlinedButton(
            enabled = validWeight && validReps && !workout.saving,
            onClick = {
                if (kg != null && count != null) {
                    workout.addSet(WorkoutSet(exerciseId = exercise.id, exerciseName = exercise.name,
                        weightKg = kg, reps = count))
                    reps = ""
                }
            },
        ) { Text("Añadir serie") }
        if (workout.sets.isNotEmpty()) {
            Text("Series registradas", style = MaterialTheme.typography.titleMedium)
            workout.sets.forEach {
                Text("${it.exerciseName} · ${it.reps} × ${unit.formatKg(it.weightKg)}")
            }
            TextButton(onClick = workout::undo, enabled = !workout.saving) { Text("Deshacer última serie") }
        }
        if (workout.error) Text("No se pudo guardar la sesión. Inténtalo de nuevo.")
        Button(
            enabled = workout.sets.isNotEmpty() && !workout.saving,
            onClick = { workout.finish(routine) },
        ) { Text("Guardar sesión") }
    }
}
