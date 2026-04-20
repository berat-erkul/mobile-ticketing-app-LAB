package com.example.tickeitingapp.data.repository

import com.example.tickeitingapp.data.remote.api.TaskApi
import com.example.tickeitingapp.data.remote.dto.TaskDTO
import com.example.tickeitingapp.domain.repository.TaskRepository
import com.example.tickeitingapp.util.safeApiCall
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class TaskRepositoryImpl @Inject constructor(
    private val api: TaskApi
) : TaskRepository {

    override suspend fun getPendingTasks(): Result<List<TaskDTO>> = safeApiCall {
        val response = api.getPendingTasks()
        if (response.isSuccessful && response.body()?.success == true) {
            response.body()?.data ?: emptyList()
        } else {
            throw Exception(response.body()?.message ?: "Görevler alınamadı")
        }
    }

    override suspend fun getArchivedTasks(): Result<List<TaskDTO>> = safeApiCall {
        val response = api.getArchivedTasks()
        if (response.isSuccessful && response.body()?.success == true) {
            response.body()?.data ?: emptyList()
        } else {
            throw Exception(response.body()?.message ?: "Arşivlenmiş görevler alınamadı")
        }
    }

    override suspend fun getTask(taskCode: String): Result<TaskDTO> = safeApiCall {
        val response = api.getTask(taskCode)
        if (response.isSuccessful && response.body()?.success == true) {
            response.body()?.data ?: throw Exception("Görev bulunamadı")
        } else {
            throw Exception(response.body()?.message ?: "Görev alınamadı")
        }
    }

    override suspend fun getTasksByProject(projectCode: String): Result<List<TaskDTO>> = safeApiCall {
        val response = api.getTasksByProject(projectCode)
        if (response.isSuccessful && response.body()?.success == true) {
            response.body()?.data ?: emptyList()
        } else {
            throw Exception(response.body()?.message ?: "Proje görevleri alınamadı")
        }
    }

    override suspend fun createTask(task: TaskDTO): Result<TaskDTO> = safeApiCall {
        val response = api.createTask(task)
        if (response.isSuccessful && response.body()?.success == true) {
            response.body()?.data ?: throw Exception("Görev oluşturulamadı")
        } else {
            throw Exception(response.body()?.message ?: "Görev oluşturulamadı")
        }
    }

    override suspend fun updateTask(taskCode: String, task: TaskDTO): Result<TaskDTO> = safeApiCall {
        val response = api.updateTask(taskCode, task)
        if (response.isSuccessful && response.body()?.success == true) {
            response.body()?.data ?: throw Exception("Görev güncellenemedi")
        } else {
            throw Exception(response.body()?.message ?: "Görev güncellenemedi")
        }
    }

    override suspend fun updateTaskStatus(taskCode: String, status: String): Result<TaskDTO> = safeApiCall {
        val response = api.updateTaskStatus(taskCode, status)
        if (response.isSuccessful && response.body()?.success == true) {
            response.body()?.data ?: throw Exception("Görev durumu güncellenemedi")
        } else {
            throw Exception(response.body()?.message ?: "Görev durumu güncellenemedi")
        }
    }

    override suspend fun deleteTask(taskCode: String): Result<Unit> = safeApiCall {
        val response = api.deleteTask(taskCode)
        if (response.isSuccessful && response.body()?.success == true) {
            Unit
        } else {
            throw Exception(response.body()?.message ?: "Görev silinemedi")
        }
    }

    override suspend fun getEmployeeTasksByProject(projectCode: String): Result<List<TaskDTO>> = safeApiCall {
        // Fetch both pending and archived tasks
        val pending = getPendingTasks().getOrDefault(emptyList())
        val archived = getArchivedTasks().getOrDefault(emptyList())
        
        // Merge and filter by projectCode
        (pending + archived).filter { it.projectCode == projectCode }
    }
}
