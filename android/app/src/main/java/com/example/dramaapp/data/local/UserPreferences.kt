package com.example.dramaapp.data.local

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import java.io.IOException
import javax.inject.Inject
import javax.inject.Singleton

private val Context.userDataStore: DataStore<Preferences> by preferencesDataStore(name = "user_preferences")

@Singleton
class UserPreferences @Inject constructor(
    @ApplicationContext private val context: Context
) {
    private object PreferencesKeys {
        val USER_ID = longPreferencesKey("user_id")
        val USERNAME = stringPreferencesKey("username")
        val AVATAR_URL = stringPreferencesKey("avatar_url")
        val PASSWORD = stringPreferencesKey("password")
        val REMEMBER_PASSWORD = stringPreferencesKey("remember_password")
    }

    val userId: Flow<Long?> = context.userDataStore.data
        .catch { exception ->
            if (exception is IOException) {
                emit(androidx.datastore.preferences.core.emptyPreferences())
            } else {
                throw exception
            }
        }
        .map { preferences ->
            preferences[PreferencesKeys.USER_ID]
        }

    val username: Flow<String?> = context.userDataStore.data
        .catch { exception ->
            if (exception is IOException) {
                emit(androidx.datastore.preferences.core.emptyPreferences())
            } else {
                throw exception
            }
        }
        .map { preferences ->
            preferences[PreferencesKeys.USERNAME]
        }

    val avatarUrl: Flow<String?> = context.userDataStore.data
        .catch { exception ->
            if (exception is IOException) {
                emit(androidx.datastore.preferences.core.emptyPreferences())
            } else {
                throw exception
            }
        }
        .map { preferences ->
            preferences[PreferencesKeys.AVATAR_URL]
        }

    val password: Flow<String?> = context.userDataStore.data
        .catch { exception ->
            if (exception is IOException) {
                emit(androidx.datastore.preferences.core.emptyPreferences())
            } else {
                throw exception
            }
        }
        .map { preferences ->
            preferences[PreferencesKeys.PASSWORD]
        }

    val rememberPassword: Flow<Boolean> = context.userDataStore.data
        .catch { exception ->
            if (exception is IOException) {
                emit(androidx.datastore.preferences.core.emptyPreferences())
            } else {
                throw exception
            }
        }
        .map { preferences ->
            preferences[PreferencesKeys.REMEMBER_PASSWORD]?.toBoolean() ?: false
        }

    suspend fun saveUser(userId: Long, username: String, avatarUrl: String? = null) {
        context.userDataStore.edit { preferences ->
            preferences[PreferencesKeys.USER_ID] = userId
            preferences[PreferencesKeys.USERNAME] = username
            if (avatarUrl != null) {
                preferences[PreferencesKeys.AVATAR_URL] = avatarUrl
            }
        }
    }

    suspend fun updateUsername(username: String) {
        context.userDataStore.edit { preferences ->
            preferences[PreferencesKeys.USERNAME] = username
        }
    }

    suspend fun updateAvatar(avatarUrl: String) {
        context.userDataStore.edit { preferences ->
            preferences[PreferencesKeys.AVATAR_URL] = avatarUrl
        }
    }

    suspend fun clearUser() {
        context.userDataStore.edit { preferences ->
            preferences.remove(PreferencesKeys.USER_ID)
            preferences.remove(PreferencesKeys.USERNAME)
            preferences.remove(PreferencesKeys.AVATAR_URL)
        }
    }

    suspend fun saveRememberPassword(username: String, password: String, remember: Boolean) {
        context.userDataStore.edit { preferences ->
            if (remember) {
                preferences[PreferencesKeys.USERNAME] = username
                preferences[PreferencesKeys.PASSWORD] = password
                preferences[PreferencesKeys.REMEMBER_PASSWORD] = remember.toString()
            } else {
                preferences.remove(PreferencesKeys.PASSWORD)
                preferences.remove(PreferencesKeys.REMEMBER_PASSWORD)
            }
        }
    }

    suspend fun clearPassword() {
        context.userDataStore.edit { preferences ->
            preferences.remove(PreferencesKeys.PASSWORD)
            preferences.remove(PreferencesKeys.REMEMBER_PASSWORD)
        }
    }
}