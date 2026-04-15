package com.example.tickeitingapp.data.remote.dto

data class TaskDTO(
    val taskCode: String? = null,
    val taskSubject: String? = null,
    val taskDetail: String? = null,
    val taskStatus: String? = null,
    val assignedDate: String? = null,
    val projectCode: String? = null,
    val assignedEmployee: String? = null,
    val assignedManager: String? = null,
    val lastUpdateDateTime: String? = null
)
