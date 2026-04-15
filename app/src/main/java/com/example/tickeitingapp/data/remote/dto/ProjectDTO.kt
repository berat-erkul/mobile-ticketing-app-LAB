package com.example.tickeitingapp.data.remote.dto

import com.google.gson.annotations.SerializedName

data class ProjectDTO(
    val projectCode: String? = null,
    val projectName: String? = null,
    val assignedManager: String? = null,
    val startDate: String? = null,
    val endDate: String? = null,
    val projectStatus: String? = null,
    val projectDetail: String? = null,
    @SerializedName("completedTaskCount")
    val completeTaskCount: Int? = null,
    @SerializedName("nonCompletedTaskCount")
    val incompleteTaskCount: Int? = null,
    val imageUrl: String? = null
)
