package com.example.tickeitingapp.data.remote.dto

import com.google.gson.annotations.SerializedName

data class FreepikResponse(
    val data: List<FreepikResource>
)

data class FreepikResource(
    val id: Int,
    val title: String,
    val url: String,
    val image: FreepikImage
)

data class FreepikImage(
    val source: String
)
