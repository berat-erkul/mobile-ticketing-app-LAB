package com.example.tickeitingapp.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.tickeitingapp.data.local.TokenManager
import com.example.tickeitingapp.data.repository.AuthRepository
import com.example.tickeitingapp.util.UiState
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class LoginViewModel @Inject constructor(
    private val authRepository: AuthRepository,
    private val tokenManager: TokenManager
) : ViewModel() {

    private val _loginState = MutableStateFlow<UiState<String>>(UiState.Idle)
    val loginState: StateFlow<UiState<String>> = _loginState.asStateFlow()

    val isLoggedIn = tokenManager.isLoggedIn

    fun login(username: String, password: String) {
        if (username.isBlank() || password.isBlank()) {
            _loginState.value = UiState.Error("Kullanıcı adı ve şifre boş olamaz")
            return
        }

        viewModelScope.launch {
            _loginState.value = UiState.Loading
            authRepository.login(username, password)
                .onSuccess { role -> _loginState.value = UiState.Success(role) }
                .onFailure { _loginState.value = UiState.Error(it.message ?: "Giriş başarısız") }
        }
    }

    fun resetState() {
        _loginState.value = UiState.Idle
    }
}
