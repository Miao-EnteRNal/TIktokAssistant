package com.example.dramaapp.data.local.datasource

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.*
import androidx.datastore.preferences.preferencesDataStore
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import java.io.IOException
import javax.inject.Inject
import javax.inject.Singleton

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "user_preferences")

@Singleton
class UserPreferencesDataSource @Inject constructor(
    @ApplicationContext private val context: Context
) {
    private object PreferencesKeys {
        val LAST_WATCHED_VIDEO_ID = longPreferencesKey("last_watched_video_id")
        val PLAYBACK_POSITION = longPreferencesKey("playback_position")
        val VIDEO_ID_FOR_POSITION = longPreferencesKey("video_id_for_position")
    }

    val lastWatchedVideoId: Flow<Long?> = context.dataStore.data
        .catch { exception ->
            if (exception is IOException) {
                emit(emptyPreferences())
            } else {
                throw exception
            }
        }
        .map { preferences ->
            preferences[PreferencesKeys.LAST_WATCHED_VIDEO_ID]
        }

    val playbackPosition: Flow<Pair<Long, Long>?> = context.dataStore.data
        .catch { exception ->
            if (exception is IOException) {
                emit(emptyPreferences())
            } else {
                throw exception
            }
        }
        .map { preferences ->
            val videoId = preferences[PreferencesKeys.VIDEO_ID_FOR_POSITION]
            val position = preferences[PreferencesKeys.PLAYBACK_POSITION]
            if (videoId != null && position != null) {
                Pair(videoId, position)
            } else {
                null
            }
        }

    suspend fun saveLastWatchedVideo(videoId: Long) {
        context.dataStore.edit { preferences ->
            preferences[PreferencesKeys.LAST_WATCHED_VIDEO_ID] = videoId
        }
    }

    suspend fun savePlaybackPosition(videoId: Long, position: Long) {
        context.dataStore.edit { preferences ->
            preferences[PreferencesKeys.VIDEO_ID_FOR_POSITION] = videoId
            preferences[PreferencesKeys.PLAYBACK_POSITION] = position
        }
    }

    suspend fun clearPlaybackPosition() {
        context.dataStore.edit { preferences ->
            preferences.remove(PreferencesKeys.PLAYBACK_POSITION)
            preferences.remove(PreferencesKeys.VIDEO_ID_FOR_POSITION)
        }
    }
}
