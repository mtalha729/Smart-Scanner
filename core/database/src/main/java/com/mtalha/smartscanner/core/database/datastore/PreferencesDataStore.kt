package com.mtalha.smartscanner.core.database.datastore

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.emptyPreferences
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.mtalha.smartscanner.domain.model.UserPreferences
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import java.io.IOException
import javax.inject.Inject
import javax.inject.Singleton

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "smart_scanner_preferences")

@Singleton
class PreferencesDataStore @Inject constructor(
    @ApplicationContext private val context: Context
) {
    private object Keys {
        val THEME_MODE = stringPreferencesKey("theme_mode")
        val BEEP_ON_SCAN = booleanPreferencesKey("beep_on_scan")
        val VIBRATE_ON_SCAN = booleanPreferencesKey("vibrate_on_scan")
        val AUTO_ZOOM = booleanPreferencesKey("auto_zoom")
        val AUTO_FOCUS = booleanPreferencesKey("auto_focus")
        val REMEMBER_FLASHLIGHT = booleanPreferencesKey("remember_flashlight")
        val LAST_FLASHLIGHT_STATE = booleanPreferencesKey("last_flashlight_state")
    }

    val userPreferencesFlow: Flow<UserPreferences> = context.dataStore.data
        .catch { exception ->
            if (exception is IOException) {
                emit(emptyPreferences())
            } else {
                throw exception
            }
        }
        .map { preferences ->
            UserPreferences(
                themeMode = preferences[Keys.THEME_MODE] ?: "SYSTEM",
                beepOnScan = preferences[Keys.BEEP_ON_SCAN] ?: true,
                vibrateOnScan = preferences[Keys.VIBRATE_ON_SCAN] ?: true,
                autoZoom = preferences[Keys.AUTO_ZOOM] ?: true,
                autoFocus = preferences[Keys.AUTO_FOCUS] ?: true,
                rememberFlashlightState = preferences[Keys.REMEMBER_FLASHLIGHT] ?: false,
                lastFlashlightState = preferences[Keys.LAST_FLASHLIGHT_STATE] ?: false
            )
        }

    suspend fun setThemeMode(mode: String) {
        context.dataStore.edit { it[Keys.THEME_MODE] = mode }
    }

    suspend fun setBeepOnScan(enabled: Boolean) {
        context.dataStore.edit { it[Keys.BEEP_ON_SCAN] = enabled }
    }

    suspend fun setVibrateOnScan(enabled: Boolean) {
        context.dataStore.edit { it[Keys.VIBRATE_ON_SCAN] = enabled }
    }

    suspend fun setAutoZoom(enabled: Boolean) {
        context.dataStore.edit { it[Keys.AUTO_ZOOM] = enabled }
    }

    suspend fun setAutoFocus(enabled: Boolean) {
        context.dataStore.edit { it[Keys.AUTO_FOCUS] = enabled }
    }

    suspend fun setRememberFlashlightState(enabled: Boolean) {
        context.dataStore.edit { it[Keys.REMEMBER_FLASHLIGHT] = enabled }
    }

    suspend fun setLastFlashlightState(enabled: Boolean) {
        context.dataStore.edit { it[Keys.LAST_FLASHLIGHT_STATE] = enabled }
    }
}
