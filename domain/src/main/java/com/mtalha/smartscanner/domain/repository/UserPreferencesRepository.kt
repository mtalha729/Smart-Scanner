package com.mtalha.smartscanner.domain.repository

import com.mtalha.smartscanner.domain.model.UserPreferences
import kotlinx.coroutines.flow.Flow

/**
 * Clean Architecture repository contract for managing DataStore user settings.
 */
interface UserPreferencesRepository {
    val userPreferencesFlow: Flow<UserPreferences>
    suspend fun updateThemeMode(mode: String)
    suspend fun updateBeepOnScan(enabled: Boolean)
    suspend fun updateVibrateOnScan(enabled: Boolean)
    suspend fun updateAutoZoom(enabled: Boolean)
    suspend fun updateAutoFocus(enabled: Boolean)
    suspend fun updateRememberFlashlightState(enabled: Boolean)
    suspend fun updateLastFlashlightState(enabled: Boolean)
}
