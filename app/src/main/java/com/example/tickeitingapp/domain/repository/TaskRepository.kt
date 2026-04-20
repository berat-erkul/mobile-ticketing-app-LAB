package com.example.tickeitingapp.domain.repository

import com.example.tickeitingapp.data.remote.dto.TaskDTO

interface TaskRepository {
    suspend fun getPendingTasks(): Result<List<TaskDTO>>
    suspend fun getArchivedTasks(): Result<List<TaskDTO>>
    suspend fun getTask(taskCode: String): Result<TaskDTO>
    suspend fun getTasksByProject(projectCode: String): Result<List<TaskDTO>>
    suspend fun createTask(task: TaskDTO): Result<TaskDTO>
    suspend fun updateTask(taskCode: String, task: TaskDTO): Result<TaskDTO>
    suspend fun updateTaskStatus(taskCode: String, status: String): Result<TaskDTO>
    suspend fun deleteTask(taskCode: String): Result<Unit>
    suspend fun getEmployeeTasksByProject(projectCode: String): Result<List<TaskDTO>>
}
