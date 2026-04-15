package com.example.tickeitingapp.data.remote.dto

data class ResponseWrapper<T>(
    val success: Boolean,
    val statusCode: String? = null,
    val message: String,
    val data: T?
)
