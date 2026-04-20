package com.example.tickeitingapp.data.repository

import com.example.tickeitingapp.data.remote.api.UserApi
import com.example.tickeitingapp.data.remote.dto.UserDTO
import com.example.tickeitingapp.domain.repository.UserRepository
import com.example.tickeitingapp.util.safeApiCall
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class UserRepositoryImpl @Inject constructor(
    private val api: UserApi
) : UserRepository {

    override suspend fun getAllUsers(): Result<List<UserDTO>> = safeApiCall {
        val response = api.getAllUsers()
        if (response.isSuccessful && response.body()?.success == true) {
            response.body()?.data ?: emptyList()
        } else {
            throw Exception(response.body()?.message ?: "Kullanıcılar alınamadı")
        }
    }

    override suspend fun getEmployees(): Result<List<UserDTO>> = safeApiCall {
        val response = api.getEmployees()
        if (response.isSuccessful && response.body()?.success == true) {
            response.body()?.data ?: emptyList()
        } else {
            throw Exception(response.body()?.message ?: "Çalışanlar alınamadı")
        }
    }

    override suspend fun getUser(userName: String): Result<UserDTO> = safeApiCall {
        val response = api.getUser(userName)
        if (response.isSuccessful && response.body()?.success == true) {
            response.body()?.data ?: throw Exception("Kullanıcı bulunamadı")
        } else {
            throw Exception(response.body()?.message ?: "Kullanıcı alınamadı")
        }
    }

    override suspend fun createUser(user: UserDTO): Result<UserDTO> = safeApiCall {
        val response = api.createUser(user)
        if (response.isSuccessful && response.body()?.success == true) {
            response.body()?.data ?: throw Exception("Kullanıcı oluşturulamadı")
        } else {
            throw Exception(response.body()?.message ?: "Kullanıcı oluşturulamadı")
        }
    }

    override suspend fun updateUser(userName: String, user: UserDTO): Result<UserDTO> = safeApiCall {
        val response = api.updateUser(userName, user)
        if (response.isSuccessful && response.body()?.success == true) {
            response.body()?.data ?: throw Exception("Kullanıcı güncellenemedi")
        } else {
            throw Exception(response.body()?.message ?: "Kullanıcı güncellenemedi")
        }
    }

    override suspend fun deleteUser(userName: String): Result<Unit> = safeApiCall {
        val response = api.deleteUser(userName)
        if (response.isSuccessful && response.body()?.success == true) {
            Unit
        } else {
            throw Exception(response.body()?.message ?: "Kullanıcı silinemedi")
        }
    }
}
