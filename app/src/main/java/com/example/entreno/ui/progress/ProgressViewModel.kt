package com.example.entreno.ui.progress

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.entreno.data.Exercise
import com.example.entreno.data.Workout
import com.example.entreno.data.WorkoutRepository
import com.example.entreno.data.WorkoutSet
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn

data class SessionResult(
    val date: Long,
    val bestSet: WorkoutSet,
    val volumeKg: Double,
    val reps: Int,
    val setCount: Int,
) {
    val estimatedOneRepMaxKg: Double = bestSet.estimateOneRepMaxKg()
}

// Epley. Si solo se hizo una repetición, usamos el peso registrado.
private fun WorkoutSet.estimateOneRepMaxKg(): Double =
    if (reps == 1) weightKg else weightKg * (1.0 + reps / 30.0)

fun resultsFor(workouts: List<Workout>, exerciseId: String): List<SessionResult> =
    workouts.mapNotNull { workout ->
        val sets = workout.sets.filter { it.exerciseId == exerciseId }
        if (sets.isEmpty()) return@mapNotNull null
        SessionResult(
            date = workout.session.finishedAt,
            bestSet = sets.maxBy { it.estimateOneRepMaxKg() },
            volumeKg = sets.sumOf { it.weightKg * it.reps },
            reps = sets.sumOf { it.reps },
            setCount = sets.size,
        )
    }

data class ProgressState(
    val loading: Boolean = false,
    val error: Boolean = false,
    val workouts: List<Workout> = emptyList(),
    val exercises: List<Exercise> = emptyList(),
)

class ProgressViewModel(repository: WorkoutRepository, userId: Int?) : ViewModel() {
    val state = repository.observeWorkouts(userId)
        .map { workouts ->
            val exercises = workouts.flatMap { it.sets }
                .distinctBy { it.exerciseId }
                .map { Exercise(it.exerciseId, it.exerciseName) }
                .sortedBy { it.name }
            ProgressState(workouts = workouts, exercises = exercises)
        }
        .catch { emit(ProgressState(error = true)) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), ProgressState(loading = true))
}
