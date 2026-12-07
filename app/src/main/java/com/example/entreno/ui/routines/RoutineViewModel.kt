package com.example.entreno.ui.routines

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.entreno.data.Routine
import com.example.entreno.data.RoutineRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn

sealed interface RoutineUiState {
    data object Loading : RoutineUiState
    data class Ready(val routines: List<Routine>) : RoutineUiState
    data object Error : RoutineUiState
}

class RoutineViewModel(repository: RoutineRepository) : ViewModel() {
    val uiState = repository.observeRoutines()
        .map<List<Routine>, RoutineUiState> { RoutineUiState.Ready(it) }
        .catch { emit(RoutineUiState.Error) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), RoutineUiState.Loading)
}
