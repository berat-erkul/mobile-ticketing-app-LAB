package com.example.tickeitingapp.data.remote.api

import com.example.tickeitingapp.data.remote.dto.ResponseWrapper
import com.example.tickeitingapp.data.remote.dto.UserDTO
import retrofit2.Response
import retrofit2.http.*

interface UserApi {

    @POST("/user-service/api/v1/user/create")
    suspend fun createUser(@Body user: UserDTO): Response<ResponseWrapper<UserDTO>>

    @GET("/user-service/api/v1/user/read/{userName}")
    suspend fun getUser(@Path("userName") userName: String): Response<ResponseWrapper<UserDTO>>

    @GET("/user-service/api/v1/user/read/all")
    suspend fun getAllUsers(): Response<ResponseWrapper<List<UserDTO>>>
    
    @GET("/user-service/api/v1/user/read/employees")
    suspend fun getEmployees(): Response<ResponseWrapper<List<UserDTO>>>

    @GET("/user-service/api/v1/user/check/{username}")
    suspend fun checkUser(@Path("username") username: String): Response<ResponseWrapper<Boolean>>

    @PUT("/user-service/api/v1/user/update/{username}")
    suspend fun updateUser(
        @Path("username") username: String,
        @Body user: UserDTO
    ): Response<ResponseWrapper<UserDTO>>

    @DELETE("/user-service/api/v1/user/delete/{userName}")
    suspend fun deleteUser(@Path("userName") userName: String): Response<ResponseWrapper<Unit>>
}
