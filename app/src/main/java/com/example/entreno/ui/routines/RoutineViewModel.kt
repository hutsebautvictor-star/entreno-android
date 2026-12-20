package com.example.entreno.ui.routines

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.entreno.data.Routine
import com.example.entreno.data.RoutineRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

sealed interface RoutineUiState {
    data object Loading : RoutineUiState
    data class Ready(val routines: List<Routine>) : RoutineUiState
    data object Error : RoutineUiState
}

class RoutineViewModel(private val repository: RoutineRepository) : ViewModel() {
    val uiState = repository.observeRoutines()
        .map<List<Routine>, RoutineUiState> { RoutineUiState.Ready(it) }
        .catch { emit(RoutineUiState.Error) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), RoutineUiState.Loading)

    fun deleteRoutine(routine: Routine) {
        viewModelScope.launch {
            repository.deleteRoutine(routine)
        }
    }

    fun saveRoutine(routineId: Int?, name: String, exercises: String) {
        val cleanName = name.trim()
        val cleanExercises = exercises.trim()
        if (cleanName.isEmpty() || cleanExercises.isEmpty()) return

        val currentRoutines = (uiState.value as? RoutineUiState.Ready)?.routines.orEmpty()
        val resolvedId = routineId ?: ((currentRoutines.maxOfOrNull { it.id } ?: 0) + 1)

        viewModelScope.launch {
            repository.saveRoutine(
                Routine(
                    id = resolvedId,
                    name = cleanName,
                    exercises = cleanExercises,
                ),
            )
        }
    }
}
