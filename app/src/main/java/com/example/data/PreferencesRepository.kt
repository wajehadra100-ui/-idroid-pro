package com.example.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.ui.theme.AppThemeMode
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.idroidDataStore: DataStore<Preferences> by preferencesDataStore(name = "idroid_prefs")

data class PersistedSettings(
    val themeMode: AppThemeMode = AppThemeMode.DARK,
    val islandConfig: IslandConfig = IslandConfig.INFINIX_SMART_8_PRO,
    val focusModeEnabled: Boolean = false,
)

class PreferencesRepository(private val context: Context) {

    private object Keys {
        val THEME_MODE = stringPreferencesKey("theme_mode")
        val ISLAND_ENABLED = booleanPreferencesKey("island_enabled")
        val ISLAND_WIDTH = floatPreferencesKey("island_width_dp")
        val ISLAND_HEIGHT = floatPreferencesKey("island_height_dp")
        val ISLAND_OFFSET = floatPreferencesKey("island_offset_dp")
        val ISLAND_ACCENT = stringPreferencesKey("island_accent")
        val ISLAND_PRESET = stringPreferencesKey("island_preset")
        val FOCUS_MODE = booleanPreferencesKey("focus_mode")
    }

    val settingsFlow: Flow<PersistedSettings> = context.idroidDataStore.data.map { prefs ->
        PersistedSettings(
            themeMode = AppThemeMode.fromKey(prefs[Keys.THEME_MODE]),
            islandConfig = IslandConfig(
                enabled = prefs[Keys.ISLAND_ENABLED] ?: true,
                widthDp = (prefs[Keys.ISLAND_WIDTH] ?: 132f).coerceIn(88f, 210f),
                heightDp = (prefs[Keys.ISLAND_HEIGHT] ?: 36f).coerceIn(26f, 48f),
                topOffsetDp = (prefs[Keys.ISLAND_OFFSET] ?: 8f).coerceIn(0f, 32f),
                accent = IslandAccent.fromKey(prefs[Keys.ISLAND_ACCENT]),
                presetKey = prefs[Keys.ISLAND_PRESET] ?: "infinix",
            ),
            focusModeEnabled = prefs[Keys.FOCUS_MODE] ?: false,
        )
    }

    suspend fun saveThemeMode(mode: AppThemeMode) {
        context.idroidDataStore.edit { it[Keys.THEME_MODE] = mode.key }
    }

    suspend fun saveIslandConfig(config: IslandConfig) {
        context.idroidDataStore.edit {
            it[Keys.ISLAND_ENABLED] = config.enabled
            it[Keys.ISLAND_WIDTH] = config.widthDp
            it[Keys.ISLAND_HEIGHT] = config.heightDp
            it[Keys.ISLAND_OFFSET] = config.topOffsetDp
            it[Keys.ISLAND_ACCENT] = config.accent.key
            it[Keys.ISLAND_PRESET] = config.presetKey
        }
    }

    suspend fun saveFocusMode(enabled: Boolean) {
        context.idroidDataStore.edit { it[Keys.FOCUS_MODE] = enabled }
    }
}
