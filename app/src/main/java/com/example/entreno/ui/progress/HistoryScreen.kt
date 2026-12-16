package com.example.entreno.ui.progress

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
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedCard
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.entreno.data.WeightUnit
import com.example.entreno.ui.ScreenTitle
import com.example.entreno.ui.formatKg
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun HistoryScreen(state: ProgressState, unit: WeightUnit, demo: Boolean) {
    val date = remember { SimpleDateFormat("d MMM yyyy · HH:mm", Locale.forLanguageTag("es")) }
    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
        LazyColumn(
            modifier = Modifier.widthIn(max = 600.dp).fillMaxSize(),
            contentPadding = PaddingValues(24.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            item { ScreenTitle("Historial") }
            if (demo) item { DemoLabel() }
            if (state.workouts.isEmpty()) item { EmptyWorkouts(state) }
            items(state.workouts.asReversed(), key = { it.session.id }) { workout ->
                OutlinedCard(Modifier.fillMaxWidth()) {
                    Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(date.format(Date(workout.session.finishedAt)), style = MaterialTheme.typography.labelLarge)
                        Text(workout.session.routineName, style = MaterialTheme.typography.titleLarge)
                        workout.sets.groupBy { it.exerciseId }.values.forEach { sets ->
                            Text(sets.first().exerciseName, style = MaterialTheme.typography.titleMedium)
                            Text(sets.joinToString("  ·  ") { "${it.reps} × ${unit.formatKg(it.weightKg)}" })
                        }
                    }
                }
            }
        }
    }
}
