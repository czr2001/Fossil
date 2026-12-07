package com.example.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.model.AppLanguage
import com.example.model.AppSettings
import com.example.model.MusicTheme
import com.example.model.SfxStyle
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.settingsDataStore: DataStore<Preferences> by preferencesDataStore(name = "fossil_quest_settings")

class SettingsManager(private val context: Context) {

    private object Keys {
        val LANGUAGE = stringPreferencesKey("language")
        val MUSIC_THEME = stringPreferencesKey("music_theme")
        val MUSIC_VOLUME = floatPreferencesKey("music_volume")
        val SFX_STYLE = stringPreferencesKey("sfx_style")
        val DARK_THEME = booleanPreferencesKey("dark_theme")
    }

    val settingsFlow: Flow<AppSettings> = context.settingsDataStore.data.map { prefs ->
        AppSettings(
            language = AppLanguage.fromCode(prefs[Keys.LANGUAGE]),
            musicTheme = MusicTheme.fromId(prefs[Keys.MUSIC_THEME]),
            musicVolume = prefs[Keys.MUSIC_VOLUME] ?: 0.65f,
            sfxStyle = SfxStyle.fromId(prefs[Keys.SFX_STYLE]),
            darkTheme = prefs[Keys.DARK_THEME] ?: true
        )
    }

    suspend fun setLanguage(language: AppLanguage) {
        context.settingsDataStore.edit { it[Keys.LANGUAGE] = language.code }
    }

    suspend fun setMusicTheme(theme: MusicTheme) {
        context.settingsDataStore.edit { it[Keys.MUSIC_THEME] = theme.id }
    }

    suspend fun setMusicVolume(volume: Float) {
        context.settingsDataStore.edit { it[Keys.MUSIC_VOLUME] = volume.coerceIn(0f, 1f) }
    }

    suspend fun setSfxStyle(style: SfxStyle) {
        context.settingsDataStore.edit { it[Keys.SFX_STYLE] = style.id }
    }

    suspend fun setDarkTheme(dark: Boolean) {
        context.settingsDataStore.edit { it[Keys.DARK_THEME] = dark }
    }
}
