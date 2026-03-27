package com.cidadeatenta.app.ui.screens.auth

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

sealed interface LoginUiState {
    data object Idle : LoginUiState
    data object Loading : LoginUiState
    data class Success(val isAdmin: Boolean = false) : LoginUiState
    data class Error(val message: String) : LoginUiState
}

class LoginViewModel : ViewModel() {

    private val _uiState = MutableStateFlow<LoginUiState>(LoginUiState.Idle)
    val uiState: StateFlow<LoginUiState> = _uiState

    fun login(email: String, password: String) {
        if (email.isBlank() || password.isBlank()) {
            _uiState.value = LoginUiState.Error("Preencha todos os campos.")
            return
        }
        viewModelScope.launch {
            _uiState.value = LoginUiState.Loading
            // For now, using the mock: any credentials proceed as citizen,
            // admin@cidadeatenta.app goes as admin
            kotlinx.coroutines.delay(600)
            _uiState.value = LoginUiState.Success(isAdmin = email.contains("admin"))
        }
    }

    fun register(name: String, email: String, password: String) {
        if (name.isBlank() || email.isBlank() || password.isBlank()) {
            _uiState.value = LoginUiState.Error("Preencha todos os campos.")
            return
        }
        viewModelScope.launch {
            _uiState.value = LoginUiState.Loading
            kotlinx.coroutines.delay(700)
            _uiState.value = LoginUiState.Success(isAdmin = false)
        }
    }

    fun resetState() {
        _uiState.value = LoginUiState.Idle
    }
}
