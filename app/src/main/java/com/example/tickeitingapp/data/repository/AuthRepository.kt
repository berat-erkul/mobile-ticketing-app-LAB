package com.example.tickeitingapp.data.repository

import android.util.Base64
import android.util.Log
import com.example.tickeitingapp.BuildConfig
import com.example.tickeitingapp.data.local.TokenManager
import com.example.tickeitingapp.data.remote.dto.TokenResponse
import com.google.gson.Gson
import com.google.gson.JsonParser
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.FormBody
import okhttp3.OkHttpClient
import okhttp3.Request
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class AuthRepository @Inject constructor(
    private val tokenManager: TokenManager
) {
    private val client = OkHttpClient()
    private val tokenUrl = "${BuildConfig.KEYCLOAK_URL}/realms/cydeo-dev/protocol/openid-connect/token"

    suspend fun login(username: String, password: String): Result<String> = withContext(Dispatchers.IO) {
        try {
            val formBuilder = FormBody.Builder()
                .add("grant_type", "password")
                .add("client_id", "ticketing-app")
                .add("username", username)
                .add("password", password)

            if (BuildConfig.KEYCLOAK_CLIENT_SECRET.isNotBlank()) {
                formBuilder.add("client_secret", BuildConfig.KEYCLOAK_CLIENT_SECRET)
            }

            val formBody = formBuilder.build()

            val request = Request.Builder()
                .url(tokenUrl)
                .post(formBody)
                .build()

            val response = client.newCall(request).execute()

            if (response.isSuccessful) {
                val body = response.body?.string()
                val tokenResponse = Gson().fromJson(body, TokenResponse::class.java)
                tokenManager.saveTokens(tokenResponse.accessToken, tokenResponse.refreshToken ?: "")

                val role = extractRoleFromToken(tokenResponse.accessToken) ?: "Employee"
                tokenManager.saveUserInfo(username, role)

                Result.success(role)
            } else {
                val errorBody = response.body?.string() ?: "Giriş başarısız"
                Result.failure(Exception(parseKeycloakError(errorBody)))
            }
        } catch (e: Exception) {
            Result.failure(Exception("Bağlantı hatası: ${e.message}"))
        }
    }

    suspend fun logout() {
        tokenManager.clearAll()
    }

    private val knownRoles = listOf("Admin", "Manager", "Employee")

    private fun extractRoleFromToken(token: String): String? {
        return try {
            val parts = token.split(".")
            if (parts.size < 2) return null
            val payload = String(Base64.decode(parts[1], Base64.URL_SAFE or Base64.NO_PADDING))
            val json = JsonParser.parseString(payload).asJsonObject

            val allRoles = mutableListOf<String>()

            json.getAsJsonObject("realm_access")
                ?.getAsJsonArray("roles")
                ?.forEach { allRoles.add(it.asString) }

            json.getAsJsonObject("resource_access")
                ?.getAsJsonObject("ticketing-app")
                ?.getAsJsonArray("roles")
                ?.forEach { allRoles.add(it.asString) }

            Log.d("AuthRepository", "JWT roles: $allRoles")

            allRoles.firstOrNull { role ->
                knownRoles.any { it.equals(role, ignoreCase = true) }
            }?.let { matched ->
                knownRoles.first { it.equals(matched, ignoreCase = true) }
            }
        } catch (e: Exception) {
            Log.e("AuthRepository", "Role extraction failed", e)
            null
        }
    }

    private fun parseKeycloakError(errorBody: String): String {
        return try {
            val json = JsonParser.parseString(errorBody).asJsonObject
            json.get("error_description")?.asString ?: "Giriş başarısız"
        } catch (e: Exception) {
            "Giriş başarısız"
        }
    }
}
