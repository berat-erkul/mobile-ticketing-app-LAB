package com.example.tickeitingapp.data.remote.api

import com.example.tickeitingapp.BuildConfig
import com.example.tickeitingapp.data.remote.dto.FreepikResponse
import retrofit2.Response
import retrofit2.http.GET
import retrofit2.http.Header
import retrofit2.http.Query

interface FreepikApi {
    @GET("v1/resources")
    suspend fun searchResources(
        @Query("query") query: String,
        @Query("filters[content_type]") contentType: String = "photo",
        @Query("limit") limit: Int = 1,
        @Query("page") page: Int = 1,
        @Header("x-freepik-api-key") apiKey: String = BuildConfig.FREEPIK_API_KEY
    ): Response<FreepikResponse>

    companion object {
        const val BASE_URL = "https://api.freepik.com/"
    }
}
