package com.example.entreno.ui

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import com.example.entreno.data.Exercise
import com.example.entreno.data.WeightUnit
import com.example.entreno.data.WorkoutSet
import java.text.NumberFormat
import java.text.SimpleDateFormat
import java.util.Locale

val WeightUnit.factor: Double get() = if (this == WeightUnit.KG) 1.0 else 2.20462262

fun WeightUnit.formatKg(kg: Double): String {
    val number = NumberFormat.getNumberInstance().apply { maximumFractionDigits = 2 }
    return "${number.format(kg * factor)} ${name.lowercase()}"
}

fun WorkoutSet.summary(unit: WeightUnit): String = "$reps × ${unit.formatKg(weightKg)}"

@Composable
fun rememberSessionDateFormat(pattern: String = "d MMM yyyy · HH:mm"): SimpleDateFormat =
    remember(pattern) { SimpleDateFormat(pattern, Locale.forLanguageTag("es")) }

@Composable
fun ExercisePicker(exercises: List<Exercise>, selected: Exercise, onSelect: (String) -> Unit) {
    var expanded by remember { mutableStateOf(false) }
    Box {
        OutlinedButton(onClick = { expanded = true }, modifier = Modifier.fillMaxWidth()) {
            Text("${selected.name}  ▾")
        }
        DropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
            exercises.forEach { exercise ->
                DropdownMenuItem(
                    text = { Text(exercise.name) },
                    onClick = {
                        expanded = false
                        onSelect(exercise.id)
                    },
                )
            }
        }
    }
}
