package com.example.data.repository

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.data.model.AudioFilterMode
import com.example.data.model.FilterMode
import com.example.data.model.SafeWatchSettings
import com.example.data.model.VideoAspectRatio
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.safeWatchDataStore: DataStore<Preferences> by preferencesDataStore(
    name = "safewatch_preferences"
)

class SettingsRepository(private val context: Context) {

    private object Keys {
        val SAFE_MODE = booleanPreferencesKey("safe_mode_enabled")
        val BLOCK_ADULT = booleanPreferencesKey("block_adult_scenes")
        val BLOCK_VIOLENCE = booleanPreferencesKey("block_violence_scenes")
        val FILTER_MODE = stringPreferencesKey("filter_mode")
        val ADULT_THRESHOLD = floatPreferencesKey("adult_threshold")
        val VIOLENCE_THRESHOLD = floatPreferencesKey("violence_threshold")
        val SKIP_DURATION = intPreferencesKey("skip_duration_seconds")
        val AUDIO_MODE = stringPreferencesKey("audio_filter_mode")
        val SHOW_HUD = booleanPreferencesKey("show_live_hud")
        val ASPECT_RATIO = stringPreferencesKey("default_aspect_ratio")
    }

    val settingsFlow: Flow<SafeWatchSettings> = context.safeWatchDataStore.data.map { prefs ->
        SafeWatchSettings(
            safeModeEnabled = prefs[Keys.SAFE_MODE] ?: true,
            blockAdultScenes = prefs[Keys.BLOCK_ADULT] ?: true,
            blockViolenceScenes = prefs[Keys.BLOCK_VIOLENCE] ?: true,
            filterMode = runCatching {
                FilterMode.valueOf(prefs[Keys.FILTER_MODE] ?: FilterMode.BLACKOUT.name)
            }.getOrDefault(FilterMode.BLACKOUT),
            adultThreshold = (prefs[Keys.ADULT_THRESHOLD] ?: 0.85f).coerceIn(0.85f, 0.98f),
            violenceThreshold = (prefs[Keys.VIOLENCE_THRESHOLD] ?: 0.85f).coerceIn(0.85f, 0.98f),
            skipDurationSeconds = (prefs[Keys.SKIP_DURATION] ?: 10).coerceIn(10, 60),
            audioFilterMode = runCatching {
                AudioFilterMode.valueOf(prefs[Keys.AUDIO_MODE] ?: AudioFilterMode.MUTE.name)
            }.getOrDefault(AudioFilterMode.MUTE),
            showLiveHud = false,
            defaultAspectRatio = runCatching {
                VideoAspectRatio.valueOf(prefs[Keys.ASPECT_RATIO] ?: VideoAspectRatio.FIT.name)
            }.getOrDefault(VideoAspectRatio.FIT),
        )
    }

    suspend fun setSafeModeEnabled(enabled: Boolean) {
        context.safeWatchDataStore.edit { it[Keys.SAFE_MODE] = enabled }
    }

    suspend fun setBlockAdultScenes(enabled: Boolean) {
        context.safeWatchDataStore.edit { it[Keys.BLOCK_ADULT] = enabled }
    }

    suspend fun setBlockViolenceScenes(enabled: Boolean) {
        context.safeWatchDataStore.edit { it[Keys.BLOCK_VIOLENCE] = enabled }
    }

    suspend fun setFilterMode(mode: FilterMode) {
        context.safeWatchDataStore.edit { it[Keys.FILTER_MODE] = mode.name }
    }

    suspend fun setAdultThreshold(threshold: Float) {
        context.safeWatchDataStore.edit { it[Keys.ADULT_THRESHOLD] = threshold.coerceIn(0.85f, 0.98f) }
    }

    suspend fun setViolenceThreshold(threshold: Float) {
        context.safeWatchDataStore.edit { it[Keys.VIOLENCE_THRESHOLD] = threshold.coerceIn(0.85f, 0.98f) }
    }

    suspend fun setSkipDurationSeconds(seconds: Int) {
        context.safeWatchDataStore.edit { it[Keys.SKIP_DURATION] = seconds }
    }

    suspend fun setAudioFilterMode(mode: AudioFilterMode) {
        context.safeWatchDataStore.edit { it[Keys.AUDIO_MODE] = mode.name }
    }

    suspend fun setShowLiveHud(show: Boolean) {
        context.safeWatchDataStore.edit { it[Keys.SHOW_HUD] = show }
    }

    suspend fun setDefaultAspectRatio(ratio: VideoAspectRatio) {
        context.safeWatchDataStore.edit { it[Keys.ASPECT_RATIO] = ratio.name }
    }
}
