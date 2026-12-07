package com.example.entreno.data

class RoutineRepository(private val routineDao: RoutineDao) {
    fun observeRoutines() = routineDao.observeRoutines()
}
