package com.example.tickeitingapp.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.tickeitingapp.data.remote.dto.UserDTO
import com.example.tickeitingapp.domain.repository.UserRepository
import com.example.tickeitingapp.util.UiState
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class UserListViewModel @Inject constructor(
    private val userRepository: UserRepository
) : ViewModel() {

    private val _users = MutableStateFlow<UiState<List<UserDTO>>>(UiState.Loading)
    val users: StateFlow<UiState<List<UserDTO>>> = _users.asStateFlow()

    init {
        loadUsers()
    }

    fun loadUsers() {
        viewModelScope.launch {
            _users.value = UiState.Loading
            userRepository.getAllUsers()
                .onSuccess { list ->
                    _users.value = if (list.isEmpty()) UiState.Success(emptyList()) else UiState.Success(list)
                }
                .onFailure { _users.value = UiState.Error(it.message ?: "Kullanıcılar yüklenemedi") }
        }
    }
}
