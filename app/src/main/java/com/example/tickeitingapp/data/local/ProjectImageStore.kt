package com.example.tickeitingapp.data.local

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map

val Context.projectDataStore: DataStore<Preferences> by preferencesDataStore(name = "project_prefs")

class ProjectImageStore(private val dataStore: DataStore<Preferences>) {

    suspend fun saveImageUrl(projectCode: String, url: String) {
        val key = stringPreferencesKey("img_$projectCode")
        dataStore.edit { prefs ->
            prefs[key] = url
        }
    }

    suspend fun getImageUrl(projectCode: String): String? {
        val key = stringPreferencesKey("img_$projectCode")
        return dataStore.data.map { it[key] }.first()
    }
}
