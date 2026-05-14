package com.grameenlight.ui.auth

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.grameenlight.data.repository.AuthRepository
import com.grameenlight.domain.UserRole
import com.grameenlight.ui.common.UiState
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class AuthViewModel @Inject constructor(
    private val repository: AuthRepository
) : ViewModel() {
    private val _state = MutableStateFlow(UiState())
    val state: StateFlow<UiState> = _state.asStateFlow()

    fun login(email: String, password: String) {
        viewModelScope.launch {
            _state.value = UiState(isLoading = true)
            runCatching { repository.login(email, password) }
                .onSuccess { _state.value = UiState(message = "Welcome back") }
                .onFailure { _state.value = UiState(error = it.message ?: "Login failed") }
        }
    }

    fun signup(email: String, password: String, role: UserRole) {
        viewModelScope.launch {
            _state.value = UiState(isLoading = true)
            runCatching { repository.signup(email, password, role) }
                .onSuccess { _state.value = UiState(message = "Account created") }
                .onFailure { _state.value = UiState(error = it.message ?: "Signup failed") }
        }
    }
}
