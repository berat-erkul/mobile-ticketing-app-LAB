package com.example.tickeitingapp.domain.repository

import com.example.tickeitingapp.data.remote.dto.UserDTO

interface UserRepository {
    suspend fun getAllUsers(): Result<List<UserDTO>>
    suspend fun getEmployees(): Result<List<UserDTO>>
    suspend fun getUser(userName: String): Result<UserDTO>
    suspend fun createUser(user: UserDTO): Result<UserDTO>
    suspend fun updateUser(userName: String, user: UserDTO): Result<UserDTO>
    suspend fun deleteUser(userName: String): Result<Unit>
}
