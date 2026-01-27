package com.example.fitnesstracker.feature.auth

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.fitnesstracker.core.session.SessionManager
import com.example.fitnesstracker.core.util.Result
import com.example.fitnesstracker.data.repository.AuthRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

/**
 * UI State for authentication screens.
 */
data class AuthUiState(
    val isLoading: Boolean = false,
    val isSuccess: Boolean = false,
    val errorMessage: String? = null,
    // Login fields
    val email: String = "",
    val password: String = "",
    // Register fields
    val name: String = "",
    val registerEmail: String = "",
    val registerPassword: String = "",
    val weightKg: String = ""
)

@HiltViewModel
class AuthViewModel @Inject constructor(
    private val authRepository: AuthRepository,
    private val sessionManager: SessionManager
) : ViewModel() {

    private val _uiState = MutableStateFlow(AuthUiState())
    val uiState: StateFlow<AuthUiState> = _uiState.asStateFlow()

    // Login field updates
    fun updateEmail(email: String) {
        _uiState.update { it.copy(email = email, errorMessage = null) }
    }

    fun updatePassword(password: String) {
        _uiState.update { it.copy(password = password, errorMessage = null) }
    }

    // Register field updates
    fun updateName(name: String) {
        _uiState.update { it.copy(name = name, errorMessage = null) }
    }

    fun updateRegisterEmail(email: String) {
        _uiState.update { it.copy(registerEmail = email, errorMessage = null) }
    }

    fun updateRegisterPassword(password: String) {
        _uiState.update { it.copy(registerPassword = password, errorMessage = null) }
    }

    fun updateWeight(weight: String) {
        _uiState.update { it.copy(weightKg = weight, errorMessage = null) }
    }

    fun login() {
        val state = _uiState.value
        if (state.email.isBlank() || state.password.isBlank()) {
            _uiState.update { it.copy(errorMessage = "Please fill in all fields") }
            return
        }

        viewModelScope.launch {
            authRepository.login(state.email, state.password).collect { result ->
                when (result) {
                    is Result.Loading -> {
                        _uiState.update { it.copy(isLoading = true, errorMessage = null) }
                    }
                    is Result.Success -> {
                        sessionManager.setUser(result.data)
                        _uiState.update { it.copy(isLoading = false, isSuccess = true) }
                    }
                    is Result.Error -> {
                        _uiState.update { it.copy(isLoading = false, errorMessage = result.message) }
                    }
                }
            }
        }
    }

    fun register() {
        val state = _uiState.value
        if (state.name.isBlank() || state.registerEmail.isBlank() || 
            state.registerPassword.isBlank() || state.weightKg.isBlank()) {
            _uiState.update { it.copy(errorMessage = "Please fill in all fields") }
            return
        }

        val weight = state.weightKg.toDoubleOrNull()
        if (weight == null || weight <= 0) {
            _uiState.update { it.copy(errorMessage = "Please enter a valid weight") }
            return
        }

        viewModelScope.launch {
            authRepository.register(
                name = state.name,
                email = state.registerEmail,
                password = state.registerPassword,
                weightKg = weight
            ).collect { result ->
                when (result) {
                    is Result.Loading -> {
                        _uiState.update { it.copy(isLoading = true, errorMessage = null) }
                    }
                    is Result.Success -> {
                        // Registration successful - userId is returned
                        // Show success message and prepare for login
                        _uiState.update { 
                            it.copy(
                                isLoading = false, 
                                isSuccess = true,
                                // Auto-fill login fields with registration data
                                email = state.registerEmail,
                                password = state.registerPassword
                            ) 
                        }
                    }
                    is Result.Error -> {
                        _uiState.update { it.copy(isLoading = false, errorMessage = result.message) }
                    }
                }
            }
        }
    }

    fun clearError() {
        _uiState.update { it.copy(errorMessage = null) }
    }

    fun resetState() {
        _uiState.value = AuthUiState()
    }
}
