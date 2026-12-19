package com.example.entreno.ui.routines

import androidx.annotation.RawRes
import com.example.entreno.R
import com.example.entreno.data.Routine
import com.example.entreno.data.exerciseList
import java.text.Normalizer

internal data class ExerciseCatalogItem(
    val name: String,
    val muscleGroup: String,
    @param:RawRes val videoResId: Int,
)

internal val exerciseCatalog = listOf(
    ExerciseCatalogItem("Press de banca", "Pecho", R.raw.bench_press),
    ExerciseCatalogItem("Remo con mancuerna", "Espalda", R.raw.dumbbell_row),
    ExerciseCatalogItem("Sentadilla", "Piernas · Cuádriceps y glúteos", R.raw.squat),
    ExerciseCatalogItem("Press militar", "Hombros", R.raw.shoulder_press),
    ExerciseCatalogItem("Jalón al pecho", "Espalda", R.raw.lat_pulldown),
    ExerciseCatalogItem("Peso muerto rumano", "Piernas · Isquiotibiales y glúteos", R.raw.roman_deadlift),
    ExerciseCatalogItem("Press inclinado", "Pecho", R.raw.incline_bench_press),
    ExerciseCatalogItem("Flexiones", "Pecho", R.raw.push_up),
    ExerciseCatalogItem("Contractora / Pec deck", "Pecho", R.raw.pec_dec),
    ExerciseCatalogItem("Remo en polea baja", "Espalda", R.raw.seated_cable_row),
    ExerciseCatalogItem("Prensa de pierna", "Piernas · Cuádriceps", R.raw.leg_press),
    ExerciseCatalogItem("Extensión de cuádriceps", "Piernas · Cuádriceps", R.raw.leg_extension),
    ExerciseCatalogItem("Curl femoral sentado", "Piernas · Isquiotibiales", R.raw.seated_leg_curl),
    ExerciseCatalogItem("Elevación de gemelos", "Piernas · Gemelos", R.raw.calf_raise),
    ExerciseCatalogItem("Elevaciones laterales", "Hombros", R.raw.lateral_raise),
    ExerciseCatalogItem("Face pull en polea", "Hombros", R.raw.face_pull),
    ExerciseCatalogItem("Curl de bíceps", "Brazos · Bíceps", R.raw.bicep_curl),
    ExerciseCatalogItem("Curl martillo", "Brazos · Bíceps", R.raw.hammer_curl),
    ExerciseCatalogItem("Extensión de tríceps", "Brazos · Tríceps", R.raw.tricep_pulldown),
    ExerciseCatalogItem("Abdominales", "Abdomen", R.raw.sit_up),
)

private val accents = Regex("\\p{M}+")

private fun String.searchText(): String =
    Normalizer.normalize(trim().lowercase(), Normalizer.Form.NFD).replace(accents, "")

internal fun searchExercises(search: String): List<ExerciseCatalogItem> {
    val query = search.searchText()
    if (query.isEmpty()) return exerciseCatalog
    return exerciseCatalog.filter { query in it.name.searchText() || query in it.muscleGroup.searchText() }
}

internal fun Routine.catalogExercises(): List<ExerciseCatalogItem> =
    exerciseList().mapNotNull { exercise ->
        // La rutina de ejemplo se guardó con el nombre corto "Prensa".
        val name = if (exercise.name == "Prensa") "Prensa de pierna" else exercise.name
        exerciseCatalog.find { it.name == name }
    }
