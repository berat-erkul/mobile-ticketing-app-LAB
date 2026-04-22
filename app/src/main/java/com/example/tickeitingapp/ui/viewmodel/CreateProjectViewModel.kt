package com.example.tickeitingapp.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.tickeitingapp.data.remote.dto.ProjectDTO
import com.example.tickeitingapp.domain.repository.ProjectRepository
import com.example.tickeitingapp.util.UiState
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import javax.inject.Inject

@HiltViewModel
class CreateProjectViewModel @Inject constructor(
    private val projectRepository: ProjectRepository,
    private val imageGenerator: com.example.tickeitingapp.util.ImageGenerator
) : ViewModel() {

    private val _createState = MutableStateFlow<UiState<Unit>>(UiState.Idle)
    val createState: StateFlow<UiState<Unit>> = _createState.asStateFlow()

    private val _generatedImageUrl = MutableStateFlow<String?>(null)
    val generatedImageUrl: StateFlow<String?> = _generatedImageUrl.asStateFlow()

    private val _isGenerating = MutableStateFlow(false)
    val isGenerating: StateFlow<Boolean> = _isGenerating.asStateFlow()

    private val apiFormatter = DateTimeFormatter.ofPattern("yyyy-MM-dd")

    fun searchImage(name: String, detail: String?) {
        viewModelScope.launch {
            _isGenerating.value = true
            val url = imageGenerator.generateProjectImageUrl(name, detail, useAi = true)
            _generatedImageUrl.value = url
            _isGenerating.value = false
        }
    }

    fun searchImageExplicit(query: String) {
        viewModelScope.launch {
            _isGenerating.value = true
            val url = imageGenerator.generateProjectImageUrl(query, useAi = false)
            _generatedImageUrl.value = url
            _isGenerating.value = false
        }
    }

    fun createProject(
        name: String,
        code: String,
        detail: String?,
        startDate: LocalDate?,
        endDate: LocalDate?,
        imageUrl: String? = null
    ) {
        if (name.isBlank() || code.isBlank()) {
            _createState.value = UiState.Error("Proje adı ve kodu boş olamaz")
            return
        }
        if (name.length < 3 || name.length > 16) {
            _createState.value = UiState.Error("Proje adı 3-16 karakter arasında olmalıdır")
            return
        }
        if (code.length != 5) {
            _createState.value = UiState.Error("Proje kodu tam 5 karakter olmalıdır")
            return
        }
        if (startDate == null) {
            _createState.value = UiState.Error("Başlangıç tarihi seçilmelidir")
            return
        }
        if (endDate == null) {
            _createState.value = UiState.Error("Bitiş tarihi seçilmelidir")
            return
        }
        if (endDate.isBefore(startDate)) {
            _createState.value = UiState.Error("Bitiş tarihi başlangıçtan önce olamaz")
            return
        }

        viewModelScope.launch {
            _createState.value = UiState.Loading
            val project = ProjectDTO(
                projectName = name,
                projectCode = code,
                projectDetail = detail,
                startDate = startDate.format(apiFormatter),
                endDate = endDate.format(apiFormatter),
                imageUrl = imageUrl,
                projectStatus = "OPEN" // Set default status for visibility
            )
            projectRepository.createProject(project)
                .onSuccess { _createState.value = UiState.Success(Unit) }
                .onFailure { _createState.value = UiState.Error(it.message ?: "Proje oluşturulamadı") }
        }
    }

    fun resetState() {
        _createState.value = UiState.Idle
    }
}
