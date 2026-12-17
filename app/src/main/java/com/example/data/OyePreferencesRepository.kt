package com.example.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.emptyPreferences
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import java.io.IOException

private val Context.oyeDataStore: DataStore<Preferences> by preferencesDataStore(name = "oye_prefs")

class OyePreferencesRepository(private val context: Context) {

    private object Keys {
        val THEME = stringPreferencesKey("theme_key")
        val COLOR_MODE = stringPreferencesKey("color_mode")
        val GRAIN = booleanPreferencesKey("grain_enabled")
        val FX = booleanPreferencesKey("fx_enabled")
        val OYE_MODE = stringPreferencesKey("oye_mode")
        val CUSTOM_MODE_LABEL = stringPreferencesKey("custom_mode_label")
        val TTS_SCOPE = stringPreferencesKey("tts_scope")
        val BT_AUTO = booleanPreferencesKey("bt_auto")
        val SMART_FILTER = booleanPreferencesKey("smart_filter")
        val WAITLIST_EMAIL = stringPreferencesKey("waitlist_email")
    }

    val preferences: Flow<OyePreferences> = context.oyeDataStore.data
        .catch { e ->
            if (e is IOException) emit(emptyPreferences()) else throw e
        }
        .map { p ->
            OyePreferences(
                themeKey = AtmosphereKey.fromId(p[Keys.THEME]),
                colorMode = ColorMode.fromId(p[Keys.COLOR_MODE]),
                grainEnabled = p[Keys.GRAIN] ?: true,
                fxEnabled = p[Keys.FX] ?: true,
                oyeMode = OyeMode.fromId(p[Keys.OYE_MODE]),
                customModeLabel = p[Keys.CUSTOM_MODE_LABEL] ?: "At Gym",
                ttsScope = TtsScope.fromId(p[Keys.TTS_SCOPE]),
                btAuto = p[Keys.BT_AUTO] ?: true,
                smartFilter = p[Keys.SMART_FILTER] ?: true,
                savedWaitlistEmail = p[Keys.WAITLIST_EMAIL] ?: ""
            )
        }

    suspend fun setTheme(key: AtmosphereKey) {
        context.oyeDataStore.edit { it[Keys.THEME] = key.id }
    }

    suspend fun setColorMode(mode: ColorMode) {
        context.oyeDataStore.edit { it[Keys.COLOR_MODE] = mode.id }
    }

    suspend fun setGrain(enabled: Boolean) {
        context.oyeDataStore.edit { it[Keys.GRAIN] = enabled }
    }

    suspend fun setFx(enabled: Boolean) {
        context.oyeDataStore.edit { it[Keys.FX] = enabled }
    }

    suspend fun setOyeMode(mode: OyeMode) {
        context.oyeDataStore.edit { it[Keys.OYE_MODE] = mode.id }
    }

    suspend fun setCustomModeLabel(label: String) {
        context.oyeDataStore.edit { it[Keys.CUSTOM_MODE_LABEL] = label }
    }

    suspend fun setTtsScope(scope: TtsScope) {
        context.oyeDataStore.edit { it[Keys.TTS_SCOPE] = scope.id }
    }

    suspend fun setBtAuto(enabled: Boolean) {
        context.oyeDataStore.edit { it[Keys.BT_AUTO] = enabled }
    }

    suspend fun setSmartFilter(enabled: Boolean) {
        context.oyeDataStore.edit { it[Keys.SMART_FILTER] = enabled }
    }

    suspend fun saveWaitlistEmail(email: String) {
        context.oyeDataStore.edit { it[Keys.WAITLIST_EMAIL] = email }
    }
}
