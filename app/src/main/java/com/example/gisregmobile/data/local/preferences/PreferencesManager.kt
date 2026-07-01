package com.example.gisregmobile.data.local.preferences

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton
import kotlin.text.get

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "settings")

/**
 * Менеджер для работы с настройками приложения
 * Использует DataStore Preferences
 */
@Singleton
class PreferencesManager @Inject constructor(
    @ApplicationContext private val context: Context
) {

    // === Ключи настроек ===
    private object PreferencesKeys {
        val SERVER_URL = stringPreferencesKey("server_url")
        val SERVER_PORT = stringPreferencesKey("server_port")
        val API_KEY = stringPreferencesKey("api_key")
        val PHOTO_QUALITY = intPreferencesKey("photo_quality")
        val PHOTO_SIZE = intPreferencesKey("photo_size")
        val LAST_SYNC = stringPreferencesKey("last_sync")
        val USER_NAME = stringPreferencesKey("user_name")
    }

    // === Методы получения настроек ===

    fun getServerUrl(): Flow<String> {
        return context.dataStore.data.map { preferences ->
            preferences[PreferencesKeys.SERVER_URL] ?: ""
        }
    }

    suspend fun getServerUrlSync(): String {
        var result = ""
        context.dataStore.data.map { preferences ->
            result = preferences[PreferencesKeys.SERVER_URL] ?: ""
        }
        return result
    }

    fun getServerPort(): Flow<String> {
        return context.dataStore.data.map { preferences ->
            preferences[PreferencesKeys.SERVER_PORT] ?: "8080"
        }
    }

    suspend fun getServerPortSync(): String {
        var result = "8080"
        context.dataStore.data.map { preferences ->
            result = preferences[PreferencesKeys.SERVER_PORT] ?: "8080"
        }
        return result
    }

    fun getApiKey(): Flow<String> {
        return context.dataStore.data.map { preferences ->
            preferences[PreferencesKeys.API_KEY] ?: ""
        }
    }

    suspend fun getApiKeySync(): String {
        var result = ""
        context.dataStore.data.map { preferences ->
            result = preferences[PreferencesKeys.API_KEY] ?: ""
        }
        return result
    }

    fun getPhotoQuality(): Flow<Int> {
        return context.dataStore.data.map { preferences ->
            preferences[PreferencesKeys.PHOTO_QUALITY] ?: 80
        }
    }

    suspend fun getPhotoQualitySync(): Int {
        var result = 80
        context.dataStore.data.map { preferences ->
            result = preferences[PreferencesKeys.PHOTO_QUALITY] ?: 80
        }
        return result
    }

    fun getPhotoSize(): Flow<Int> {
        return context.dataStore.data.map { preferences ->
            preferences[PreferencesKeys.PHOTO_SIZE] ?: 2048
        }
    }

    suspend fun getPhotoSizeSync(): Int {
        var result = 2048
        context.dataStore.data.map { preferences ->
            result = preferences[PreferencesKeys.PHOTO_SIZE] ?: 2048
        }
        return result
    }

    // === Методы сохранения настроек ===

    suspend fun setServerUrl(url: String) {
        context.dataStore.edit { preferences ->
            preferences[PreferencesKeys.SERVER_URL] = url
        }
    }

    suspend fun setServerPort(port: String) {
        context.dataStore.edit { preferences ->
            preferences[PreferencesKeys.SERVER_PORT] = port
        }
    }

    suspend fun setApiKey(key: String) {
        context.dataStore.edit { preferences ->
            preferences[PreferencesKeys.API_KEY] = key
        }
    }

    suspend fun setPhotoQuality(quality: Int) {
        context.dataStore.edit { preferences ->
            preferences[PreferencesKeys.PHOTO_QUALITY] = quality
        }
    }

    suspend fun setPhotoSize(size: Int) {
        context.dataStore.edit { preferences ->
            preferences[PreferencesKeys.PHOTO_SIZE] = size
        }
    }

    suspend fun setLastSync(timestamp: String) {
        context.dataStore.edit { preferences ->
            preferences[PreferencesKeys.LAST_SYNC] = timestamp
        }
    }

    suspend fun setUserName(name: String) {
        context.dataStore.edit { preferences ->
            preferences[PreferencesKeys.USER_NAME] = name
        }
    }

    // === Дополнительные методы ===

    suspend fun clearAllSettings() {
        context.dataStore.edit { preferences ->
            preferences.clear()
        }
    }
}