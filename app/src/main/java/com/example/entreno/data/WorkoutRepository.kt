package com.example.entreno.data

import java.util.Calendar
import kotlinx.coroutines.flow.map

// Adaptador para las dos rutinas actuales. El catálogo definitivo podrá dar su propio ID.
data class Exercise(val id: String, val name: String)

fun Routine.exerciseList(): List<Exercise> = exercises.split('·')
    .map { it.trim() }
    .filter { it.isNotEmpty() }
    .distinct()
    .map { Exercise(it.lowercase(), it) }

class WorkoutRepository(private val dao: WorkoutDao) {
    // Room genera los usuarios a partir del 1. El 0 queda reservado para la demo.
    private val examples by lazy { demoWorkouts() }

    fun observeWorkouts(userId: Int?) = dao.observeWorkouts(userId ?: 0).map { workouts ->
        if (userId == null) (examples + workouts).sortedBy { it.session.finishedAt } else workouts
    }

    suspend fun saveWorkout(userId: Int?, routine: Routine, sets: List<WorkoutSet>) {
        require(sets.isNotEmpty())
        require(sets.all { it.reps > 0 && it.weightKg.isFinite() && it.weightKg >= 0 })
        val session = WorkoutSession(
            userId = userId ?: 0,
            routineId = routine.id,
            routineName = routine.name,
            finishedAt = System.currentTimeMillis(),
        )
        dao.save(session, sets)
    }
}

val sampleRoutines = listOf(
    Routine(1, "Tren superior", "Press de banca · Remo con mancuerna"),
    Routine(2, "Pierna", "Sentadilla · Prensa"),
)

// Las sesiones de muestra solo se generan en memoria. Sus IDs negativos no chocan con Room.
private fun demoWorkouts(): List<Workout> {
    val gains = listOf(0.0, 2.5, 2.5, 5.0, 4.0, 7.5)
    return List(12) { index ->
        val routine = sampleRoutines[index % 2]
        val date = Calendar.getInstance().apply { add(Calendar.DAY_OF_YEAR, -36 + index * 3) }
        val session = WorkoutSession(index - 12L, 0, routine.id, routine.name, date.timeInMillis)
        val sets = routine.exerciseList().flatMap { exercise ->
            val start = when (exercise.name) {
                "Press de banca" -> 40.0
                "Remo con mancuerna" -> 15.0
                "Sentadilla" -> 55.0
                else -> 80.0
            }
            val weight = start + gains[index / 2]
            listOf(
                WorkoutSet(sessionId = session.id, exerciseId = exercise.id,
                    exerciseName = exercise.name, weightKg = weight - 2.5, reps = 10),
                WorkoutSet(sessionId = session.id, exerciseId = exercise.id,
                    exerciseName = exercise.name, weightKg = weight, reps = 8),
            )
        }
        Workout(session, sets)
    }
}
