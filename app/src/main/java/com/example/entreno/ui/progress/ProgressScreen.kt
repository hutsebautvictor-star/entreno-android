package com.example.entreno.ui.progress

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedCard
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.entreno.data.WeightUnit
import com.example.entreno.ui.ExercisePicker
import com.example.entreno.ui.ListScreen
import com.example.entreno.ui.ScreenTitle
import com.example.entreno.ui.formatKg
import com.example.entreno.ui.rememberSessionDateFormat
import com.example.entreno.ui.summary
import java.util.Date

@Composable
fun ProgressScreen(state: ProgressState, unit: WeightUnit, demo: Boolean) {
    var selectedId by rememberSaveable { mutableStateOf<String?>(null) }
    var volume by rememberSaveable { mutableStateOf(false) }
    val latestId = state.workouts.lastOrNull()?.sets?.firstOrNull()?.exerciseId
    val selected = state.exercises.find { it.id == (selectedId ?: latestId) }
        ?: state.exercises.firstOrNull()
    val results = remember(state.workouts, selected) {
        if (selected == null) emptyList() else resultsFor(state.workouts, selected.id)
    }
    val date = rememberSessionDateFormat()
    ListScreen(spacing = 14.dp) {
        item { ScreenTitle("Progreso") }
        if (selected == null || results.isEmpty()) {
            item { EmptyWorkouts(state) }
            return@ListScreen
        }
        if (demo) item { DemoLabel() }
        item {
            ExercisePicker(state.exercises, selected) { selectedId = it }
        }
        item {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                FilterChip(!volume, { volume = false }, { Text("1RM estimado") })
                FilterChip(volume, { volume = true }, { Text("Volumen") })
            }
        }
        item { ProgressSummary(results, volume, unit) }
        item { Text("Sesiones (${results.size})", style = MaterialTheme.typography.titleLarge) }
        items(results.asReversed()) { result ->
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(date.format(Date(result.date)), style = MaterialTheme.typography.labelLarge)
                val sets = if (result.setCount == 1) "1 serie" else "${result.setCount} series"
                val reps = if (result.reps == 1) "1 repetición" else "${result.reps} repeticiones"
                Text("$sets · $reps")
                Text("Mejor serie · ${result.bestSet.summary(unit)}")
                Text("1RM estimado · ${unit.formatKg(result.estimatedOneRepMaxKg)}")
                Text("Volumen · ${unit.formatKg(result.volumeKg)}")
                HorizontalDivider(Modifier.padding(top = 8.dp))
            }
        }
    }
}

@Composable
private fun ProgressSummary(results: List<SessionResult>, volume: Boolean, unit: WeightUnit) {
    val values = results.map { if (volume) it.volumeKg else it.estimatedOneRepMaxKg }
    val high = values.max()
    OutlinedCard(Modifier.fillMaxWidth()) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Text("Última sesión", style = MaterialTheme.typography.labelLarge)
            Text(
                unit.formatKg(values.last()),
                style = MaterialTheme.typography.headlineLarge,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary,
            )
            Text("Récord · ${unit.formatKg(high)}")
            if (results.size > 1) {
                val low = values.min()
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Column(
                        modifier = Modifier.height(135.dp),
                        verticalArrangement = if (low == high) Arrangement.Center else Arrangement.SpaceBetween,
                    ) {
                        Text(unit.formatKg(high), style = MaterialTheme.typography.labelSmall)
                        if (low != high) Text(unit.formatKg(low), style = MaterialTheme.typography.labelSmall)
                    }
                    TrendChart(values, unit, low, high)
                }
                val shortDate = rememberSessionDateFormat("d MMM")
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text(shortDate.format(Date(results.first().date)))
                    Text(shortDate.format(Date(results.last().date)))
                }
            } else {
                Text("Guarda otra sesión de este ejercicio para ver la evolución.")
            }
            Text(
                if (volume) "Volumen por sesión = suma de peso × repeticiones de cada serie."
                else "Cada punto muestra el 1RM más alto estimado con la fórmula de Epley en esa sesión.",
                style = MaterialTheme.typography.bodySmall,
            )
        }
    }
}

@Composable
private fun TrendChart(values: List<Double>, unit: WeightUnit, low: Double, high: Double) {
    val color = MaterialTheme.colorScheme.primary
    val grid = MaterialTheme.colorScheme.outlineVariant
    val description = "De ${unit.formatKg(values.first())} a ${unit.formatKg(values.last())} en ${values.size} sesiones"
    Canvas(
        Modifier.fillMaxWidth().height(135.dp).padding(6.dp)
            .semantics { contentDescription = description },
    ) {
        for (i in 0..4) {
            val y = size.height * i / 4
            drawLine(grid, Offset(0f, y), Offset(size.width, y), 1.dp.toPx())
        }
        // Cada posición horizontal representa una sesión, incluso si hay dos el mismo día.
        val points = values.mapIndexed { index, value ->
            val ratio = if (high == low) 0.5f else ((value - low) / (high - low)).toFloat()
            Offset(size.width * index / values.lastIndex, size.height * (1f - ratio))
        }
        val area = Path().apply {
            moveTo(0f, size.height)
            points.forEach { lineTo(it.x, it.y) }
            lineTo(size.width, size.height)
            close()
        }
        drawPath(area, Brush.verticalGradient(listOf(color.copy(alpha = 0.22f), color.copy(alpha = 0f))))
        points.zipWithNext { a, b -> drawLine(color, a, b, 3.dp.toPx()) }
        points.forEach { drawCircle(color, 4.dp.toPx(), it) }
    }
}

@Composable
fun EmptyWorkouts(state: ProgressState) {
    when {
        state.loading -> CircularProgressIndicator()
        state.error -> Text("No se pudieron cargar las sesiones.")
        else -> Text("Elige una rutina y guarda tu primera sesión para empezar a ver tus resultados.")
    }
}

@Composable
fun DemoLabel() {
    Text("Modo demo · Incluye sesiones de ejemplo", style = MaterialTheme.typography.bodySmall)
}
