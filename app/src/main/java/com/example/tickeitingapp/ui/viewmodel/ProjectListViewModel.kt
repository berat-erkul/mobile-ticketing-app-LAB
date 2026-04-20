package com.example.tickeitingapp.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.tickeitingapp.data.local.TokenManager
import com.example.tickeitingapp.data.remote.dto.ProjectDTO
import com.example.tickeitingapp.domain.repository.ProjectRepository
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
class ProjectListViewModel @Inject constructor(
    private val projectRepository: ProjectRepository,
    private val tokenManager: TokenManager
) : ViewModel() {

    private val _projects = MutableStateFlow<UiState<List<ProjectDTO>>>(UiState.Loading)
    val projects: StateFlow<UiState<List<ProjectDTO>>> = _projects.asStateFlow()

    val userRole = tokenManager.getUserRole()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    init {
        loadProjects()
    }

    fun loadProjects() {
        viewModelScope.launch {
            _projects.value = UiState.Loading
            val role = tokenManager.getUserRole().first()

            val result = when (role) {
                "Admin" -> projectRepository.getAllProjectsAdmin()
                "Manager" -> projectRepository.getAllProjectsWithDetails()
                "Employee" -> projectRepository.getProjectsForEmployee()
                else -> projectRepository.getProjectsForEmployee()
            }

            result
                .onSuccess { list ->
                    _projects.value = if (list.isEmpty()) UiState.Success(emptyList()) else UiState.Success(list)
                }
                .onFailure { _projects.value = UiState.Error(it.message ?: "Projeler yüklenemedi") }
        }
    }
}
