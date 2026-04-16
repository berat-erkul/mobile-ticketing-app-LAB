package com.example.tickeitingapp.data.remote.interceptor

import com.example.tickeitingapp.BuildConfig
import com.example.tickeitingapp.data.local.TokenManager

import com.example.tickeitingapp.data.remote.dto.TokenResponse
import com.google.gson.Gson
import kotlinx.coroutines.runBlocking
import okhttp3.*
import java.util.concurrent.TimeUnit

class TokenAuthenticator(
    private val tokenManager: TokenManager
) : Authenticator {

    override fun authenticate(route: Route?, response: Response): Request? {
        if (responseCount(response) >= 2) return null

        val refreshToken = runBlocking { tokenManager.getRefreshToken() } ?: return null

        val tokenUrl = "${BuildConfig.KEYCLOAK_URL}/realms/cydeo-dev/protocol/openid-connect/token"

        val formBuilder = FormBody.Builder()
            .add("grant_type", "refresh_token")
            .add("client_id", "ticketing-app")
            .add("refresh_token", refreshToken)

        if (BuildConfig.KEYCLOAK_CLIENT_SECRET.isNotBlank()) {
            formBuilder.add("client_secret", BuildConfig.KEYCLOAK_CLIENT_SECRET)
        }

        val formBody = formBuilder.build()

        val tokenRequest = Request.Builder()
            .url(tokenUrl)
            .post(formBody)
            .build()

        val client = OkHttpClient.Builder()
            .connectTimeout(10, TimeUnit.SECONDS)
            .readTimeout(10, TimeUnit.SECONDS)
            .build()
            
        val tokenResponse = try {
            val result = client.newCall(tokenRequest).execute()
            val bodyString = result.body?.string()
            if (result.isSuccessful && bodyString != null) {
                Gson().fromJson(bodyString, TokenResponse::class.java)
            } else {
                println("Token refresh failed: ${result.code} - $bodyString")
                null
            }
        } catch (e: Exception) {
            println("Token refresh exception: ${e.message}")
            null
        }

        return if (tokenResponse != null && tokenResponse.accessToken.isNotBlank()) {
            runBlocking {
                // Keycloak might not always return a new refresh token if rotation is disabled.
                // If it's missing, keep using the old one.
                val newRefreshToken = if (tokenResponse.refreshToken.isNullOrBlank()) refreshToken else tokenResponse.refreshToken
                tokenManager.saveTokens(tokenResponse.accessToken, newRefreshToken)
            }
            response.request.newBuilder()
                .header("Authorization", "Bearer ${tokenResponse.accessToken}")
                .build()
        } else {
            // Only clear if refresh explicitly failed (e.g. 400 Bad Request)
            // If it's a network error, we might want to stay logged in but show error.
            // For now, follow the existing logic but be more careful.
            println("Clearing all tokens because refresh failed or returned empty")
            runBlocking { tokenManager.clearAll() }
            null
        }
    }

    private fun responseCount(response: Response): Int {
        var count = 1
        var prior = response.priorResponse
        while (prior != null) {
            count++
            prior = prior.priorResponse
        }
        return count
    }
}
