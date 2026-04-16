package com.example.tickeitingapp.data.local

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map

val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "auth_prefs")

class TokenManager(private val dataStore: DataStore<Preferences>) {

    companion object {
        private val ACCESS_TOKEN = stringPreferencesKey("access_token")
        private val REFRESH_TOKEN = stringPreferencesKey("refresh_token")
        private val USER_ROLE = stringPreferencesKey("user_role")
        private val USERNAME = stringPreferencesKey("username")
    }

    suspend fun saveTokens(accessToken: String, refreshToken: String) {
        dataStore.edit { prefs ->
            prefs[ACCESS_TOKEN] = accessToken
            prefs[REFRESH_TOKEN] = refreshToken
        }
    }

    suspend fun saveUserInfo(username: String, role: String) {
        dataStore.edit { prefs ->
            prefs[USERNAME] = username
            prefs[USER_ROLE] = role
        }
    }

    suspend fun getAccessToken(): String? =
        dataStore.data.first()[ACCESS_TOKEN]

    suspend fun getRefreshToken(): String? =
        dataStore.data.first()[REFRESH_TOKEN]

    fun getUserRole(): Flow<String?> =
        dataStore.data.map { it[USER_ROLE] }

    fun getUsername(): Flow<String?> =
        dataStore.data.map { it[USERNAME] }

    val isLoggedIn: Flow<Boolean> =
        dataStore.data.map { it[ACCESS_TOKEN] != null }

    suspend fun clearAll() {
        dataStore.edit { it.clear() }
    }
}
