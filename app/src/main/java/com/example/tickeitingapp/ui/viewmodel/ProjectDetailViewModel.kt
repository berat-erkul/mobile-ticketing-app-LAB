package com.example.tickeitingapp.ui.viewmodel

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.tickeitingapp.data.local.TokenManager
import com.example.tickeitingapp.data.remote.dto.ProjectDTO
import com.example.tickeitingapp.data.remote.dto.TaskDTO
import com.example.tickeitingapp.domain.repository.ProjectRepository
import com.example.tickeitingapp.domain.repository.TaskRepository
import com.example.tickeitingapp.util.UiState
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class ProjectDetailViewModel @Inject constructor(
    private val projectRepository: ProjectRepository,
    private val taskRepository: TaskRepository,
    private val tokenManager: TokenManager,
    private val imageGenerator: com.example.tickeitingapp.util.ImageGenerator,
    savedStateHandle: SavedStateHandle
) : ViewModel() {

    val projectCode: String = savedStateHandle["projectCode"] ?: ""

    private val _project = MutableStateFlow<UiState<ProjectDTO>>(UiState.Loading)
    val project: StateFlow<UiState<ProjectDTO>> = _project.asStateFlow()

    private val _tasks = MutableStateFlow<UiState<List<TaskDTO>>>(UiState.Loading)
    val tasks: StateFlow<UiState<List<TaskDTO>>> = _tasks.asStateFlow()

    private val _completeState = MutableStateFlow<UiState<Unit>>(UiState.Idle)
    val completeState: StateFlow<UiState<Unit>> = _completeState.asStateFlow()

    private val _generatedImage = MutableStateFlow<UiState<String>>(UiState.Idle)
    val generatedImage: StateFlow<UiState<String>> = _generatedImage.asStateFlow()

    val userRole = tokenManager.getUserRole()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    init {
        if (projectCode.isNotBlank()) {
            loadProject()
            loadProjectTasks()
        }
    }

    fun generateImage(prompt: String) {
        viewModelScope.launch {
            _generatedImage.value = UiState.Loading
            try {
                val url = imageGenerator.generateProjectImageUrl(prompt, useAi = true)
                _generatedImage.value = UiState.Success(url)
            } catch (e: Exception) {
                _generatedImage.value = UiState.Error(e.message ?: "Görsel üretilemedi")
            }
        }
    }

    fun saveNewProjectImage(url: String) {
        viewModelScope.launch {
            val currentProject = (project.value as? UiState.Success)?.data ?: return@launch
            
            // 1. Save locally first to ensure it's immediate and persists
            projectRepository.saveLocalImageUrl(projectCode, url)
            
            // 2. Sync with backend
            val updatedProject = currentProject.copy(imageUrl = url)
            projectRepository.updateProject(projectCode, updatedProject)
                .onSuccess {
                    _generatedImage.value = UiState.Idle
                    loadProject() // 3. Refresh to get enriched data
                }
                .onFailure {
                    // Update main state even if API fails, since local is updated
                    loadProject()
                }
        }
    }

    fun resetGeneratedImage() {
        _generatedImage.value = UiState.Idle
    }

    fun loadProject() {
        viewModelScope.launch {
            _project.value = UiState.Loading
            projectRepository.getProject(projectCode)
                .onSuccess { proj ->
                    _project.value = UiState.Success(proj)
                }
                .onFailure { _project.value = UiState.Error(it.message ?: "Proje yüklenemedi") }
        }
    }

    fun loadProjectTasks() {
        viewModelScope.launch {
            _tasks.value = UiState.Loading
            val role = tokenManager.getUserRole().first()
            
            val result = if (role == "Employee") {
                taskRepository.getEmployeeTasksByProject(projectCode)
            } else {
                taskRepository.getTasksByProject(projectCode)
            }

            result
                .onSuccess { _tasks.value = UiState.Success(it) }
                .onFailure { _tasks.value = UiState.Error(it.message ?: "Görevler yüklenemedi") }
        }
    }

    fun completeProject() {
        viewModelScope.launch {
            _completeState.value = UiState.Loading
            projectRepository.completeProject(projectCode)
                .onSuccess {
                    _completeState.value = UiState.Success(Unit)
                    loadProject()
                }
                .onFailure {
                    _completeState.value = UiState.Error(it.message ?: "Proje tamamlanamadı")
                }
        }
    }

    fun resetCompleteState() {
        _completeState.value = UiState.Idle
    }

    fun toggleTaskStatus(task: TaskDTO) {
        viewModelScope.launch {
            val newStatus = if (task.taskStatus == "COMPLETED") "OPEN" else "COMPLETED"
            taskRepository.updateTaskStatus(task.taskCode ?: return@launch, newStatus)
                .onSuccess {
                    loadProjectTasks() // Refresh tasks
                    loadProject() // Refresh project stats
                }
        }
    }

    fun employeeUpdateStatus(taskCode: String, newStatus: String) {
        viewModelScope.launch {
            taskRepository.updateTaskStatus(taskCode, newStatus)
                .onSuccess {
                    loadProjectTasks()
                }
        }
    }
}
