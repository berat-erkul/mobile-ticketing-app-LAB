package com.example.tickeitingapp.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.tickeitingapp.data.local.TokenManager
import com.example.tickeitingapp.data.remote.dto.TaskDTO
import com.example.tickeitingapp.domain.repository.ProjectRepository
import com.example.tickeitingapp.domain.repository.TaskRepository
import com.example.tickeitingapp.util.UiState
import kotlinx.coroutines.flow.first
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class TaskListViewModel @Inject constructor(
    private val taskRepository: TaskRepository,
    private val projectRepository: ProjectRepository,
    private val tokenManager: TokenManager
) : ViewModel() {

    private val _tasks = MutableStateFlow<UiState<List<TaskDTO>>>(UiState.Loading)
    val tasks: StateFlow<UiState<List<TaskDTO>>> = _tasks.asStateFlow()

    private val _selectedFilter = MutableStateFlow("Tümü")
    val selectedFilter: StateFlow<String> = _selectedFilter.asStateFlow()

    val userRole = tokenManager.getUserRole()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    init {
        loadTasks()
    }

    fun loadTasks() {
        viewModelScope.launch {
            _tasks.value = UiState.Loading
            val role = tokenManager.getUserRole().first()

            if (role == "Admin" || role == "Manager") {
                // For Admin/Manager, find the first project and show its tasks
                projectRepository.getAllProjectsWithDetails()
                    .onSuccess { projects ->
                        if (projects.isEmpty()) {
                            _tasks.value = UiState.Success(emptyList())
                        } else {
                            val firstProjectCode = projects.first().projectCode ?: ""
                            taskRepository.getTasksByProject(firstProjectCode)
                                .onSuccess { tasks ->
                                    _tasks.value = if (tasks.isEmpty()) UiState.Success(emptyList()) else UiState.Success(tasks)
                                }
                                .onFailure { _tasks.value = UiState.Error(it.message ?: "Görevler alınamadı") }
                        }
                    }
                    .onFailure { _tasks.value = UiState.Error(it.message ?: "Projeler alınamadı") }
            } else {
                // Employee: fetch both pending and archived to show all statuses
                val pendingResult = taskRepository.getPendingTasks()
                val archivedResult = taskRepository.getArchivedTasks()
                
                val pending = pendingResult.getOrDefault(emptyList())
                val archived = archivedResult.getOrDefault(emptyList())
                val allTasks = pending + archived

                if (pendingResult.isFailure && archivedResult.isFailure) {
                    _tasks.value = UiState.Error(pendingResult.exceptionOrNull()?.message ?: "Görevler yüklenemedi")
                } else {
                    _tasks.value = UiState.Success(allTasks)
                }
            }
        }
    }

    fun setFilter(filter: String) {
        _selectedFilter.value = filter
    }

    fun getFilteredTasks(tasks: List<TaskDTO>, filter: String): List<TaskDTO> {
        return when (filter) {
            "Devam Ediyor" -> tasks.filter { it.taskStatus == "IN_PROGRESS" }
            "Açık" -> tasks.filter { it.taskStatus == "OPEN" }
            "Tamamlandı" -> tasks.filter { it.taskStatus == "COMPLETED" }
            else -> tasks
        }
    }

    fun toggleTaskStatus(task: TaskDTO) {
        viewModelScope.launch {
            val newStatus = if (task.taskStatus == "COMPLETED") "OPEN" else "COMPLETED"
            taskRepository.updateTaskStatus(task.taskCode ?: return@launch, newStatus)
                .onSuccess {
                    loadTasks() // Refresh tasks
                }
        }
    }

    fun employeeUpdateStatus(taskCode: String, newStatus: String) {
        viewModelScope.launch {
            taskRepository.updateTaskStatus(taskCode, newStatus)
                .onSuccess {
                    loadTasks()
                }
        }
    }
}
