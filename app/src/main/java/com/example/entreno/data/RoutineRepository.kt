package com.example.entreno.data

class RoutineRepository(private val routineDao: RoutineDao) {
    fun observeRoutines() = routineDao.observeRoutines()

    suspend fun saveRoutine(routine: Routine) = routineDao.upsert(routine)

    suspend fun deleteRoutine(routine: Routine) = routineDao.delete(routine)
}