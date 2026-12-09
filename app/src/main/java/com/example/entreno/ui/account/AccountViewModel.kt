package com.example.entreno.ui.account

import android.graphics.Bitmap
import android.util.Patterns
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.entreno.data.User
import com.example.entreno.data.UserRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class AccountUiState(
    val isCheckingSession: Boolean = true,
    val isLoading: Boolean = false,
    val error: String? = null,
    val currentUser: User? = null,
    val photo: Bitmap? = null,
)

class AccountViewModel(private val repository: UserRepository) : ViewModel() {

    private val _uiState = MutableStateFlow(AccountUiState())
    val uiState: StateFlow<AccountUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            val user = repository.loggedUser()
            val photo = user?.let { repository.loadProfilePhoto(it.id) }
            _uiState.update { it.copy(isCheckingSession = false, currentUser = user, photo = photo) }
        }
    }

    fun register(name: String, email: String, password: String) {
        if (!Patterns.EMAIL_ADDRESS.matcher(email.trim()).matches()) {
            _uiState.update { it.copy(error = "El correo no es válido") }
            return
        }
        if (password.length < 6) {
            _uiState.update { it.copy(error = "La contraseña debe tener al menos 6 caracteres") }
            return
        }
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, error = null) }
            val user = repository.register(name, email, password)
            _uiState.update {
                if (user == null) {
                    it.copy(isLoading = false, error = "Ya existe una cuenta con ese correo")
                } else {
                    it.copy(isLoading = false, currentUser = user)
                }
            }
        }
    }

    fun login(email: String, password: String) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, error = null) }
            val user = repository.login(email, password)
            val photo = user?.let { repository.loadProfilePhoto(it.id) }
            _uiState.update {
                if (user == null) {
                    it.copy(isLoading = false, error = "Correo o contraseña incorrectos")
                } else {
                    it.copy(isLoading = false, currentUser = user, photo = photo)
                }
            }
        }
    }

    fun updateName(name: String) {
        val user = _uiState.value.currentUser ?: return
        if (name.isBlank()) return
        viewModelScope.launch {
            repository.updateName(user.id, name)
            _uiState.update { it.copy(currentUser = user.copy(name = name.trim())) }
        }
    }

    fun updatePhoto(photo: Bitmap) {
        val user = _uiState.value.currentUser ?: return
        viewModelScope.launch {
            repository.saveProfilePhoto(user.id, photo)
            _uiState.update { it.copy(photo = photo) }
        }
    }

    fun clearError() {
        _uiState.update { it.copy(error = null) }
    }

    fun logout() {
        repository.logout()
        _uiState.value = AccountUiState(isCheckingSession = false)
    }
}