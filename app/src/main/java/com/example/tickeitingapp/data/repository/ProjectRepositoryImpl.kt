package com.example.tickeitingapp.data.repository

import android.util.Log
import com.example.tickeitingapp.data.local.ProjectImageStore
import com.example.tickeitingapp.data.remote.api.ProjectApi
import com.example.tickeitingapp.data.remote.dto.ProjectDTO
import com.example.tickeitingapp.domain.repository.ProjectRepository
import com.example.tickeitingapp.domain.repository.TaskRepository
import com.example.tickeitingapp.util.safeApiCall
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.coroutineScope
import retrofit2.Response
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class ProjectRepositoryImpl @Inject constructor(
    private val api: ProjectApi,
    private val imageStore: ProjectImageStore,
    private val taskRepository: TaskRepository
) : ProjectRepository {

    private fun <T> extractError(response: Response<*>, fallback: String): String {
        val bodyMsg = response.body()?.let {
            @Suppress("UNCHECKED_CAST")
            (it as? com.example.tickeitingapp.data.remote.dto.ResponseWrapper<*>)?.message
        }
        if (!bodyMsg.isNullOrBlank()) return bodyMsg

        val errorText = response.errorBody()?.string()
        Log.e("ProjectRepo", "HTTP ${response.code()}: $errorText")
        return when (response.code()) {
            401 ->
                "Kimlik doğrulanamadı (401). Çıkış yapıp tekrar giriş deneyin; gateway jwk-set-uri ile güncellendiyse servisi yeniden başlatın."
            403 -> "Bu işlem için yetkiniz yok (HTTP 403)"
            in 500..599 -> "Sunucu hatası (HTTP ${response.code()})"
            else -> "$fallback (HTTP ${response.code()})"
        }
    }

    private suspend fun enrichProject(project: ProjectDTO): ProjectDTO {
        val code = project.projectCode ?: return project
        val localImage = imageStore.getImageUrl(code)
        return project.copy(imageUrl = localImage)
    }

    private suspend fun enrichProjects(projects: List<ProjectDTO>): List<ProjectDTO> {
        return projects.map { enrichProject(it) }
    }

    override suspend fun getAllProjectsWithDetails(): Result<List<ProjectDTO>> = safeApiCall {
        val response = api.getAllProjectsWithDetails()
        if (response.isSuccessful && response.body()?.success == true) {
            val list = response.body()?.data ?: emptyList()
            enrichProjects(list)
        } else {
            throw Exception(extractError<List<ProjectDTO>>(response, "Projeler alınamadı"))
        }
    }

    override suspend fun getAllProjectsAdmin(): Result<List<ProjectDTO>> = safeApiCall {
        val response = api.getAllProjectsAdmin()
        if (response.isSuccessful && response.body()?.success == true) {
            val list = response.body()?.data ?: emptyList()
            enrichProjects(list)
        } else {
            throw Exception(extractError<List<ProjectDTO>>(response, "Projeler alınamadı"))
        }
    }

    override suspend fun getAllProjectsManager(): Result<List<ProjectDTO>> = safeApiCall {
        val response = api.getAllProjectsManager()
        if (response.isSuccessful && response.body()?.success == true) {
            val list = response.body()?.data ?: emptyList()
            enrichProjects(list)
        } else {
            throw Exception(extractError<List<ProjectDTO>>(response, "Projeler alınamadı"))
        }
    }

    override suspend fun getProject(projectCode: String): Result<ProjectDTO> = safeApiCall {
        val response = api.getProject(projectCode)
        if (response.isSuccessful && response.body()?.success == true) {
            val project = response.body()?.data ?: throw Exception("Proje bulunamadı")
            enrichProject(project)
        } else {
            throw Exception(extractError<ProjectDTO>(response, "Proje alınamadı"))
        }
    }

    override suspend fun createProject(project: ProjectDTO): Result<ProjectDTO> = safeApiCall {
        val response = api.createProject(project)
        if (response.isSuccessful && response.body()?.success == true) {
            val created = response.body()?.data ?: throw Exception("Proje oluşturulamadı")
            // Local persistence for Image URL
            project.imageUrl?.let { url ->
                created.projectCode?.let { code ->
                    imageStore.saveImageUrl(code, url)
                }
            }
            enrichProject(created)
        } else {
            throw Exception(extractError<ProjectDTO>(response, "Proje oluşturulamadı"))
        }
    }

    override suspend fun updateProject(projectCode: String, project: ProjectDTO): Result<ProjectDTO> = safeApiCall {
        val response = api.updateProject(projectCode, project)
        if (response.isSuccessful && response.body()?.success == true) {
            val updated = response.body()?.data ?: throw Exception("Proje güncellenemedi")
            project.imageUrl?.let { url ->
                updated.projectCode?.let { code ->
                    imageStore.saveImageUrl(code, url)
                }
            }
            enrichProject(updated)
        } else {
            throw Exception(extractError<ProjectDTO>(response, "Proje güncellenemedi"))
        }
    }

    override suspend fun completeProject(projectCode: String): Result<ProjectDTO> = safeApiCall {
        val response = api.completeProject(projectCode)
        if (response.isSuccessful && response.body()?.success == true) {
            val completed = response.body()?.data ?: throw Exception("Proje tamamlanamadı")
            enrichProject(completed)
        } else {
            throw Exception(extractError<ProjectDTO>(response, "Proje tamamlanamadı"))
        }
    }

    override suspend fun deleteProject(projectCode: String): Result<Unit> = safeApiCall {
        val response = api.deleteProject(projectCode)
        if (response.isSuccessful && response.body()?.success == true) {
            Unit
        } else {
            throw Exception(extractError<Unit>(response, "Proje silinemedi"))
        }
    }

    override suspend fun saveLocalImageUrl(projectCode: String, url: String) {
        imageStore.saveImageUrl(projectCode, url)
    }

    override suspend fun getProjectsForEmployee(): Result<List<ProjectDTO>> = safeApiCall {
        coroutineScope {
            val pendingTasks = taskRepository.getPendingTasks().getOrDefault(emptyList())
            val archivedTasks = taskRepository.getArchivedTasks().getOrDefault(emptyList())

            val allTasks = pendingTasks + archivedTasks
            val projectCodes = allTasks.mapNotNull { it.projectCode }.distinct()

            val projects = projectCodes.map { code ->
                async { getProject(code).getOrNull() }
            }.awaitAll().filterNotNull()

            projects
        }
    }
}
