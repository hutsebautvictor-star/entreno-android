package com.example.entreno.ui.progress

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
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
import androidx.compose.ui.Alignment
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
import com.example.entreno.ui.ScreenTitle
import com.example.entreno.ui.formatKg
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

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
    val date = remember { SimpleDateFormat("d MMM yyyy · HH:mm", Locale.forLanguageTag("es")) }
    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
        LazyColumn(
            modifier = Modifier.widthIn(max = 600.dp).fillMaxSize(),
            contentPadding = PaddingValues(24.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            item { ScreenTitle("Progreso") }
            if (selected == null || results.isEmpty()) {
                item { EmptyWorkouts(state) }
                return@LazyColumn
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
            item {
                val values = results.map { if (volume) it.volumeKg else it.estimatedOneRepMaxKg }
                OutlinedCard(Modifier.fillMaxWidth()) {
                    Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Text("Última sesión", style = MaterialTheme.typography.labelLarge)
                        Text(
                            unit.formatKg(values.last()),
                            style = MaterialTheme.typography.headlineLarge,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary,
                        )
                        Text("Récord · ${unit.formatKg(values.max())}")
                        if (results.size > 1) {
                            val low = values.min()
                            val high = values.max()
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                Column(
                                    modifier = Modifier.height(135.dp),
                                    verticalArrangement = if (low == high) Arrangement.Center else Arrangement.SpaceBetween,
                                ) {
                                    Text(unit.formatKg(high), style = MaterialTheme.typography.labelSmall)
                                    if (low != high) Text(unit.formatKg(low), style = MaterialTheme.typography.labelSmall)
                                }
                                TrendChart(values, unit)
                            }
                            val shortDate = SimpleDateFormat("d MMM", Locale.forLanguageTag("es"))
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
            item { Text("Sesiones (${results.size})", style = MaterialTheme.typography.titleLarge) }
            items(results.asReversed()) { result ->
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(date.format(Date(result.date)), style = MaterialTheme.typography.labelLarge)
                    val sets = if (result.setCount == 1) "1 serie" else "${result.setCount} series"
                    val reps = if (result.reps == 1) "1 repetición" else "${result.reps} repeticiones"
                    Text("$sets · $reps")
                    val best = result.bestSet
                    Text("Mejor serie · ${best.reps} × ${unit.formatKg(best.weightKg)}")
                    Text("1RM estimado · ${unit.formatKg(result.estimatedOneRepMaxKg)}")
                    Text("Volumen · ${unit.formatKg(result.volumeKg)}")
                    HorizontalDivider(Modifier.padding(top = 8.dp))
                }
            }
        }
    }
}

@Composable
private fun TrendChart(values: List<Double>, unit: WeightUnit) {
    val color = MaterialTheme.colorScheme.primary
    val grid = MaterialTheme.colorScheme.outlineVariant
    val low = values.min()
    val high = values.max()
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
