package com.example.youtubefeed.data.preferences

import android.content.Context
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.dataStore by preferencesDataStore("settings")

enum class ThemeMode { System, Light, Dark }

data class SettingsSnapshot(
    val themeMode: ThemeMode = ThemeMode.System,
    val syncIntervalMinutes: Int = 60,
    val notifyOnNewVideos: Boolean = false,
    val autoMarkWatched: Boolean = true,
    val hideShorts: Boolean = false,
)

class SettingsStore(private val context: Context) {

    private object Keys {
        val THEME = stringPreferencesKey("theme")
        val SYNC = intPreferencesKey("sync_minutes")
        val NOTIFY = booleanPreferencesKey("notify")
        val AUTO_WATCHED = booleanPreferencesKey("auto_watched")
        val HIDE_SHORTS = booleanPreferencesKey("hide_shorts")
    }

    val snapshot: Flow<SettingsSnapshot> = context.dataStore.data.map(::toSnapshot)

    private fun toSnapshot(p: Preferences) = SettingsSnapshot(
        themeMode = runCatching { ThemeMode.valueOf(p[Keys.THEME] ?: ThemeMode.System.name) }
            .getOrDefault(ThemeMode.System),
        syncIntervalMinutes = p[Keys.SYNC] ?: 60,
        notifyOnNewVideos = p[Keys.NOTIFY] ?: false,
        autoMarkWatched = p[Keys.AUTO_WATCHED] ?: true,
        hideShorts = p[Keys.HIDE_SHORTS] ?: false,
    )

    suspend fun setTheme(mode: ThemeMode) {
        context.dataStore.edit { it[Keys.THEME] = mode.name }
    }

    suspend fun setSyncInterval(minutes: Int) {
        context.dataStore.edit { it[Keys.SYNC] = minutes }
    }

    suspend fun setNotify(enabled: Boolean) {
        context.dataStore.edit { it[Keys.NOTIFY] = enabled }
    }

    suspend fun setAutoMarkWatched(enabled: Boolean) {
        context.dataStore.edit { it[Keys.AUTO_WATCHED] = enabled }
    }

    suspend fun setHideShorts(enabled: Boolean) {
        context.dataStore.edit { it[Keys.HIDE_SHORTS] = enabled }
    }
}
