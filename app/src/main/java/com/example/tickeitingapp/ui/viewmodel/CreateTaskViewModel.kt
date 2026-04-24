package com.example.tickeitingapp.ui.viewmodel

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.tickeitingapp.data.remote.dto.TaskDTO
import com.example.tickeitingapp.data.remote.dto.UserDTO
import com.example.tickeitingapp.domain.repository.TaskRepository
import com.example.tickeitingapp.domain.repository.UserRepository
import com.example.tickeitingapp.util.UiState
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class CreateTaskViewModel @Inject constructor(
    private val taskRepository: TaskRepository,
    private val userRepository: UserRepository,
    savedStateHandle: SavedStateHandle
) : ViewModel() {

    val projectCode: String = savedStateHandle["projectCode"] ?: ""

    private val _employees = MutableStateFlow<UiState<List<UserDTO>>>(UiState.Loading)
    val employees: StateFlow<UiState<List<UserDTO>>> = _employees.asStateFlow()

    private val _createState = MutableStateFlow<UiState<Unit>>(UiState.Idle)
    val createState: StateFlow<UiState<Unit>> = _createState.asStateFlow()

    init {
        loadEmployees()
    }

    private fun loadEmployees() {
        viewModelScope.launch {
            userRepository.getEmployees()
                .onSuccess { employeeList ->
                    _employees.value = UiState.Success(employeeList)
                }
                .onFailure { _employees.value = UiState.Error(it.message ?: "Çalışanlar yüklenemedi") }
        }
    }

    fun createTask(title: String, code: String, description: String, assignedEmployee: String) {
        if (title.isBlank()) {
            _createState.value = UiState.Error("Görev başlığı boş olamaz")
            return
        }
        if (title.length < 3 || title.length > 16) {
            _createState.value = UiState.Error("Görev başlığı 3-16 karakter arasında olmalıdır")
            return
        }
        if (code.length != 5) {
            _createState.value = UiState.Error("Görev kodu tam 5 karakter olmalıdır")
            return
        }
        if (assignedEmployee.isBlank()) {
            _createState.value = UiState.Error("Lütfen bir çalışan seçin")
            return
        }

        viewModelScope.launch {
            _createState.value = UiState.Loading
            val task = TaskDTO(
                taskSubject = title,
                taskCode = code,
                taskDetail = description,
                projectCode = projectCode,
                assignedEmployee = assignedEmployee
            )
            taskRepository.createTask(task)
                .onSuccess { _createState.value = UiState.Success(Unit) }
                .onFailure { _createState.value = UiState.Error(it.message ?: "Görev oluşturulamadı") }
        }
    }

    fun resetState() {
        _createState.value = UiState.Idle
    }
}
