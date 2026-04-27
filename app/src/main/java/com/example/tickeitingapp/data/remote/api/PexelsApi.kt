package com.example.tickeitingapp.data.remote.api

import com.example.tickeitingapp.BuildConfig
import com.example.tickeitingapp.data.remote.dto.PexelsResponse
import retrofit2.Response
import retrofit2.http.GET
import retrofit2.http.Header
import retrofit2.http.Query

interface PexelsApi {
    @GET("v1/search")
    suspend fun searchPhotos(
        @Query("query") query: String,
        @Query("per_page") perPage: Int = 1,
        @Query("page") page: Int = 1,
        @Header("Authorization") apiKey: String = BuildConfig.PEXELS_API_KEY
    ): Response<PexelsResponse>

    companion object {
        const val BASE_URL = "https://api.pexels.com/"
    }
}
