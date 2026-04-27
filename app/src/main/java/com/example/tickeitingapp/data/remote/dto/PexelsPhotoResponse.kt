package com.example.tickeitingapp.data.remote.dto

import com.google.gson.annotations.SerializedName

data class PexelsResponse(
    val photos: List<PexelsPhoto>,
    @SerializedName("total_results")
    val totalResults: Int
)

data class PexelsPhoto(
    val id: Int,
    val width: Int,
    val height: Int,
    val url: String,
    val photographer: String,
    val src: PexelsPhotoSource
)

data class PexelsPhotoSource(
    val original: String,
    val large2x: String,
    val large: String,
    val medium: String,
    val small: String,
    val portrait: String,
    val landscape: String,
    val tiny: String
)
