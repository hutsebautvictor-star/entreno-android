package com.example.entreno.ui.progress

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedCard
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.entreno.data.WeightUnit
import com.example.entreno.ui.ListScreen
import com.example.entreno.ui.ScreenTitle
import com.example.entreno.ui.rememberSessionDateFormat
import com.example.entreno.ui.summary
import java.util.Date

@Composable
fun HistoryScreen(state: ProgressState, unit: WeightUnit, demo: Boolean) {
    val date = rememberSessionDateFormat()
    ListScreen {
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
                        Text(sets.joinToString("  ·  ") { it.summary(unit) })
                    }
                }
            }
        }
    }
}
