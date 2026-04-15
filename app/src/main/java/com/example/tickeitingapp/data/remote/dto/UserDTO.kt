package com.example.tickeitingapp.data.remote.dto

data class UserDTO(
    val firstName: String? = null,
    val lastName: String? = null,
    val userName: String? = null,
    val password: String? = null,
    val phone: String? = null,
    @com.google.gson.annotations.JsonAdapter(com.example.tickeitingapp.data.remote.adapter.RoleJsonAdapter::class)
    val role: String? = null,
    val gender: String? = null,
    val enabled: Boolean? = null
)
