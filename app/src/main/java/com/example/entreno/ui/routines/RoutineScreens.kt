package com.example.entreno.ui.routines

import android.net.Uri
import android.widget.MediaController
import android.widget.VideoView
import androidx.annotation.RawRes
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
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import com.example.entreno.R
import com.example.entreno.data.Routine
import com.example.entreno.ui.OutlineSection
import com.example.entreno.ui.Screen
import com.example.entreno.ui.ScreenTitle

data class ExerciseCatalogItem(
    val id: String,
    val name: String,
    @RawRes val videoResId: Int,
)

private val ExerciseCatalog = listOf(
    ExerciseCatalogItem("bench_press", "Press de banca", R.raw.bench_press),
    ExerciseCatalogItem("dumbbell_row", "Remo con mancuerna", R.raw.dumbbell_row),
    ExerciseCatalogItem("squat", "Sentadilla", R.raw.squat),
    ExerciseCatalogItem("shoulder_press", "Press militar", R.raw.shoulder_press),
    ExerciseCatalogItem("lat_pulldown", "Jalón al pecho", R.raw.lat_pulldown),
    ExerciseCatalogItem("roman_deadlift", "Peso muerto rumano", R.raw.roman_deadlift),
    ExerciseCatalogItem("incline_bench_press", "Press inclinado", R.raw.incline_bench_press),
    ExerciseCatalogItem("push_up", "Flexiones", R.raw.push_up),
    ExerciseCatalogItem("pec_dec", "Contractora / Pec deck", R.raw.pec_dec),
    ExerciseCatalogItem("seated_cable_row", "Remo en polea baja", R.raw.seated_cable_row),
    ExerciseCatalogItem("leg_press", "Prensa de pierna", R.raw.leg_press),
    ExerciseCatalogItem("leg_extension", "Extensión de cuádriceps", R.raw.leg_extension),
    ExerciseCatalogItem("seated_leg_curl", "Curl femoral sentado", R.raw.seated_leg_curl),
    ExerciseCatalogItem("calf_raise", "Elevación de gemelos", R.raw.calf_raise),
    ExerciseCatalogItem("lateral_raise", "Elevaciones laterales", R.raw.lateral_raise),
    ExerciseCatalogItem("face_pull", "Face pull en polea", R.raw.face_pull),
    ExerciseCatalogItem("bicep_curl", "Curl de bíceps", R.raw.bicep_curl),
    ExerciseCatalogItem("hammer_curl", "Curl martillo", R.raw.hammer_curl),
    ExerciseCatalogItem("tricep_pulldown", "Extensión de tríceps", R.raw.tricep_pulldown),
    ExerciseCatalogItem("sit_up", "Abdominales", R.raw.sit_up),
)

private fun parseInitialExercises(raw: String?): Set<String> {
    if (raw.isNullOrBlank()) return emptySet()
    val names = raw.split("·").map { it.trim() }.filter { it.isNotEmpty() }.toSet()
    return ExerciseCatalog.filter { it.name in names }.map { it.id }.toSet()
}

private fun parseRoutineExerciseItems(raw: String): List<ExerciseCatalogItem> {
    if (raw.isBlank()) return emptyList()
    val names = raw.split("·").map { it.trim() }.filter { it.isNotEmpty() }
    return names.mapNotNull { name -> ExerciseCatalog.find { it.name == name } }
}

@Composable
private fun ExerciseVideoPlayer(
    @RawRes videoResId: Int,
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    val videoUri = remember(videoResId) {
        Uri.parse("android.resource://${context.packageName}/$videoResId")
    }
    var videoViewRef by remember { mutableStateOf<VideoView?>(null) }

    DisposableEffect(videoResId) {
        onDispose {
            videoViewRef?.stopPlayback()
        }
    }

    AndroidView(
        factory = { ctx ->
            VideoView(ctx).apply {
                val controller = MediaController(ctx).apply {
                    setAnchorView(this@apply)
                }
                setMediaController(controller)
                setVideoURI(videoUri)
                setOnPreparedListener { mp ->
                    mp.isLooping = true
                    start()
                }
                videoViewRef = this
            }
        },
        update = { view ->
            if (view.tag != videoResId) {
                view.tag = videoResId
                view.setVideoURI(videoUri)
                view.start()
            }
        },
        modifier = modifier
            .fillMaxWidth()
            .height(220.dp),
    )
}

@Composable
private fun ExerciseVideoDialog(
    exercise: ExerciseCatalogItem,
    onDismiss: () -> Unit,
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(exercise.name) },
        text = {
            ExerciseVideoPlayer(videoResId = exercise.videoResId)
        },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text("Cerrar")
            }
        },
    )
}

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
    var activeVideoExercise by remember { mutableStateOf<ExerciseCatalogItem?>(null) }

    activeVideoExercise?.let { exercise ->
        ExerciseVideoDialog(
            exercise = exercise,
            onDismiss = { activeVideoExercise = null },
        )
    }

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

                    val matchedExercises = remember(routine.exercises) {
                        parseRoutineExerciseItems(routine.exercises)
                    }
                    if (matchedExercises.isNotEmpty()) {
                        Text(
                            text = "Vídeos de ejercicios",
                            style = MaterialTheme.typography.titleMedium,
                            modifier = Modifier.padding(top = 8.dp),
                        )
                        matchedExercises.forEach { exercise ->
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Text(
                                    text = exercise.name,
                                    modifier = Modifier.weight(1f),
                                )
                                TextButton(onClick = { activeVideoExercise = exercise }) {
                                    Text("Ver vídeo")
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun RoutineEditorScreen(
    routineId: Int?,
    routine: Routine?,
    onSave: (routineId: Int?, name: String, exercises: String) -> Unit,
    onBack: () -> Unit,
) {
    var name by remember(routineId, routine?.name) { mutableStateOf(routine?.name.orEmpty()) }
    var selectedIds by remember(routineId, routine?.exercises) {
        mutableStateOf(parseInitialExercises(routine?.exercises))
    }
    var activeVideoExercise by remember { mutableStateOf<ExerciseCatalogItem?>(null) }

    activeVideoExercise?.let { exercise ->
        ExerciseVideoDialog(
            exercise = exercise,
            onDismiss = { activeVideoExercise = null },
        )
    }

    val orderedSelectedExercises = remember(selectedIds) {
        ExerciseCatalog.filter { it.id in selectedIds }.joinToString(" · ") { it.name }
    }
    val canSave = name.trim().isNotEmpty() && orderedSelectedExercises.isNotEmpty()

    Screen(if (routineId == null) "Nueva rutina" else "Editar rutina", onBack) {
        OutlinedTextField(
            value = name,
            onValueChange = { name = it },
            label = { Text("Nombre de la rutina") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth(),
        )
        OutlineSection(
            "Ejercicios",
            if (orderedSelectedExercises.isEmpty()) "Selecciona al menos un ejercicio." else orderedSelectedExercises,
        )
        ExerciseCatalog.forEach { exercise ->
            val checked = exercise.id in selectedIds
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Checkbox(
                    checked = checked,
                    onCheckedChange = { isChecked ->
                        selectedIds = if (isChecked) {
                            selectedIds + exercise.id
                        } else {
                            selectedIds - exercise.id
                        }
                    },
                )
                Text(
                    text = exercise.name,
                    modifier = Modifier
                        .weight(1f)
                        .padding(start = 8.dp),
                )
                TextButton(onClick = { activeVideoExercise = exercise }) {
                    Text("Ver vídeo")
                }
            }
        }
        Button(
            onClick = {
                onSave(routineId, name, orderedSelectedExercises)
                onBack()
            },
            enabled = canSave,
        ) {
            Text("Guardar rutina")
        }
    }
}