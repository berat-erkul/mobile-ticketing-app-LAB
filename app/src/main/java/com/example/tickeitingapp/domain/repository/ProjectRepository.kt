package com.example.tickeitingapp.domain.repository

import com.example.tickeitingapp.data.remote.dto.ProjectDTO

interface ProjectRepository {
    suspend fun getAllProjectsWithDetails(): Result<List<ProjectDTO>>
    suspend fun getAllProjectsAdmin(): Result<List<ProjectDTO>>
    suspend fun getAllProjectsManager(): Result<List<ProjectDTO>>
    suspend fun getProject(projectCode: String): Result<ProjectDTO>
    suspend fun createProject(project: ProjectDTO): Result<ProjectDTO>
    suspend fun updateProject(projectCode: String, project: ProjectDTO): Result<ProjectDTO>
    suspend fun completeProject(projectCode: String): Result<ProjectDTO>
    suspend fun deleteProject(projectCode: String): Result<Unit>
    suspend fun saveLocalImageUrl(projectCode: String, url: String)
    suspend fun getProjectsForEmployee(): Result<List<ProjectDTO>>
}
