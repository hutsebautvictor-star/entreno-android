package com.example.entreno.ui.training

import android.database.SQLException
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.entreno.data.Routine
import com.example.entreno.data.WorkoutRepository
import com.example.entreno.data.WorkoutSet
import kotlinx.coroutines.launch

class WorkoutViewModel(
    private val repository: WorkoutRepository,
    private val userId: Int?,
) : ViewModel() {
    var sets by mutableStateOf(emptyList<WorkoutSet>())
        private set
    var saving by mutableStateOf(false)
        private set
    var saved by mutableStateOf(false)
        private set
    var error by mutableStateOf(false)
        private set

    fun addSet(set: WorkoutSet) {
        if (!saving && !saved) sets = sets + set
    }

    fun undo() {
        if (!saving && !saved) sets = sets.dropLast(1)
    }

    fun finish(routine: Routine) {
        if (sets.isEmpty() || saving || saved) return
        saving = true
        error = false
        viewModelScope.launch {
            try {
                repository.saveWorkout(userId, routine, sets)
                saved = true
            } catch (_: SQLException) {
                error = true
            } finally {
                saving = false
            }
        }
    }
}
