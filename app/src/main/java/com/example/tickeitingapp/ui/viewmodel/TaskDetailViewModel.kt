package com.example.tickeitingapp.ui.viewmodel

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.tickeitingapp.data.remote.dto.TaskDTO
import com.example.tickeitingapp.domain.repository.TaskRepository
import com.example.tickeitingapp.util.UiState
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject
import com.example.tickeitingapp.data.local.TokenManager

@HiltViewModel
class TaskDetailViewModel @Inject constructor(
    private val taskRepository: TaskRepository,
    private val tokenManager: TokenManager,
    savedStateHandle: SavedStateHandle
) : ViewModel() {

    private val taskCode: String = savedStateHandle["taskCode"] ?: ""

    private val _task = MutableStateFlow<UiState<TaskDTO>>(UiState.Loading)
    val task: StateFlow<UiState<TaskDTO>> = _task.asStateFlow()

    private val _updateState = MutableStateFlow<UiState<Unit>>(UiState.Idle)
    val updateState: StateFlow<UiState<Unit>> = _updateState.asStateFlow()

    val userRole: StateFlow<String?> = tokenManager.getUserRole()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    init {
        if (taskCode.isNotBlank()) loadTask()
    }

    fun loadTask() {
        viewModelScope.launch {
            _task.value = UiState.Loading
            taskRepository.getTask(taskCode)
                .onSuccess { _task.value = UiState.Success(it) }
                .onFailure { _task.value = UiState.Error(it.message ?: "Görev yüklenemedi") }
        }
    }

    fun updateStatus(newStatus: String) {
        viewModelScope.launch {
            _updateState.value = UiState.Loading
            val statusMap = mapOf(
                "Açık" to "OPEN",
                "Devam Ediyor" to "IN_PROGRESS",
                "Tamamlandı" to "COMPLETED"
            )
            val apiStatus = statusMap[newStatus] ?: newStatus

            taskRepository.updateTaskStatus(taskCode, apiStatus)
                .onSuccess {
                    _updateState.value = UiState.Success(Unit)
                    loadTask()
                }
                .onFailure {
                    _updateState.value = UiState.Error(it.message ?: "Durum güncellenemedi")
                }
        }
    }

    fun resetUpdateState() {
        _updateState.value = UiState.Idle
    }

    fun employeeUpdateStatus(newStatus: String) {
        viewModelScope.launch {
            _updateState.value = UiState.Loading
            taskRepository.updateTaskStatus(taskCode, newStatus)
                .onSuccess {
                    _updateState.value = UiState.Success(Unit)
                    loadTask()
                }
                .onFailure {
                    _updateState.value = UiState.Error(it.message ?: "Görev durumu güncellenemedi")
                }
        }
    }
}
