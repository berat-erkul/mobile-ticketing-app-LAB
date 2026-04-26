package com.example.tickeitingapp.ui.viewmodel

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.tickeitingapp.data.remote.dto.UserDTO
import com.example.tickeitingapp.domain.repository.UserRepository
import com.example.tickeitingapp.util.UiState
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class UserDetailViewModel @Inject constructor(
    private val userRepository: UserRepository,
    savedStateHandle: SavedStateHandle
) : ViewModel() {

    private val userName: String = checkNotNull(savedStateHandle["userName"])

    private val _userState = MutableStateFlow<UiState<UserDTO>>(UiState.Loading)
    val userState = _userState.asStateFlow()

    private val _updateState = MutableStateFlow<UiState<UserDTO>?>(null)
    val updateState = _updateState.asStateFlow()

    init {
        loadUser()
    }

    fun loadUser() {
        viewModelScope.launch {
            _userState.value = UiState.Loading
            userRepository.getUser(userName)
                .onSuccess { user ->
                    _userState.value = UiState.Success(user)
                }
                .onFailure { error ->
                    _userState.value = UiState.Error(error.message ?: "Kullanıcı bilgileri alınamadı")
                }
        }
    }

    fun updateUser(updatedUser: UserDTO) {
        viewModelScope.launch {
            _updateState.value = UiState.Loading
            userRepository.updateUser(userName, updatedUser)
                .onSuccess { user ->
                    _updateState.value = UiState.Success(user)
                    _userState.value = UiState.Success(user) // Update UI state too
                }
                .onFailure { error ->
                    _updateState.value = UiState.Error(error.message ?: "Güncelleme başarısız")
                }
        }
    }

    fun resetUpdateState() {
        _updateState.value = null
    }
}
