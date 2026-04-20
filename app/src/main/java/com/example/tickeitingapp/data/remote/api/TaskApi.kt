package com.example.tickeitingapp.data.remote.api

import com.example.tickeitingapp.data.remote.dto.ResponseWrapper
import com.example.tickeitingapp.data.remote.dto.TaskDTO
import retrofit2.Response
import retrofit2.http.*

interface TaskApi {

    @POST("/task-service/api/v1/task/create")
    suspend fun createTask(@Body task: TaskDTO): Response<ResponseWrapper<TaskDTO>>

    @GET("/task-service/api/v1/task/read/{taskCode}")
    suspend fun getTask(@Path("taskCode") code: String): Response<ResponseWrapper<TaskDTO>>

    @GET("/task-service/api/v1/task/read/all/{projectCode}")
    suspend fun getTasksByProject(@Path("projectCode") code: String): Response<ResponseWrapper<List<TaskDTO>>>

    @GET("/task-service/api/v1/task/read/employee/pending-tasks")
    suspend fun getPendingTasks(): Response<ResponseWrapper<List<TaskDTO>>>

    @GET("/task-service/api/v1/task/read/employee/archive")
    suspend fun getArchivedTasks(): Response<ResponseWrapper<List<TaskDTO>>>

    @PUT("/task-service/api/v1/task/update/{taskCode}")
    suspend fun updateTask(
        @Path("taskCode") code: String,
        @Body task: TaskDTO
    ): Response<ResponseWrapper<TaskDTO>>

    @PUT("/task-service/api/v1/task/update/employee/{taskCode}")
    suspend fun updateTaskStatus(
        @Path("taskCode") code: String,
        @Query("status") status: String
    ): Response<ResponseWrapper<TaskDTO>>

    @DELETE("/task-service/api/v1/task/delete/{taskCode}")
    suspend fun deleteTask(@Path("taskCode") code: String): Response<ResponseWrapper<Unit>>

    @DELETE("/task-service/api/v1/task/delete/project/{projectCode}")
    suspend fun deleteTasksByProject(@Path("projectCode") code: String): Response<ResponseWrapper<Unit>>
}
