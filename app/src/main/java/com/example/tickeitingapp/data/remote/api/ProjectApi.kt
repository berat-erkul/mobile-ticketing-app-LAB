package com.example.tickeitingapp.data.remote.api

import com.example.tickeitingapp.data.remote.dto.ProjectDTO
import com.example.tickeitingapp.data.remote.dto.ResponseWrapper
import retrofit2.Response
import retrofit2.http.*

interface ProjectApi {

    @POST("/project-service/api/v1/project/create")
    suspend fun createProject(@Body project: ProjectDTO): Response<ResponseWrapper<ProjectDTO>>

    @GET("/project-service/api/v1/project/read/{projectCode}")
    suspend fun getProject(@Path("projectCode") code: String): Response<ResponseWrapper<ProjectDTO>>

    @GET("/project-service/api/v1/project/read/all/details")
    suspend fun getAllProjectsWithDetails(): Response<ResponseWrapper<List<ProjectDTO>>>

    @GET("/project-service/api/v1/project/read/all/admin")
    suspend fun getAllProjectsAdmin(): Response<ResponseWrapper<List<ProjectDTO>>>

    @GET("/project-service/api/v1/project/read/all/manager")
    suspend fun getAllProjectsManager(): Response<ResponseWrapper<List<ProjectDTO>>>

    @PUT("/project-service/api/v1/project/update/{projectCode}")
    suspend fun updateProject(
        @Path("projectCode") code: String,
        @Body project: ProjectDTO
    ): Response<ResponseWrapper<ProjectDTO>>

    @PUT("/project-service/api/v1/project/complete/{projectCode}")
    suspend fun completeProject(@Path("projectCode") code: String): Response<ResponseWrapper<ProjectDTO>>

    @DELETE("/project-service/api/v1/project/delete/{projectCode}")
    suspend fun deleteProject(@Path("projectCode") code: String): Response<ResponseWrapper<Unit>>
}
