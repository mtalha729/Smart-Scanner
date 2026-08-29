package com.mtalha.smartscanner.data.repository

import com.mtalha.smartscanner.core.database.datastore.PreferencesDataStore
import com.mtalha.smartscanner.domain.model.UserPreferences
import com.mtalha.smartscanner.domain.repository.UserPreferencesRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class UserPreferencesRepositoryImpl @Inject constructor(
    private val dataStore: PreferencesDataStore
) : UserPreferencesRepository {

    override val userPreferencesFlow: Flow<UserPreferences> = dataStore.userPreferencesFlow

    override suspend fun updateThemeMode(mode: String) {
        dataStore.setThemeMode(mode)
    }

    override suspend fun updateBeepOnScan(enabled: Boolean) {
        dataStore.setBeepOnScan(enabled)
    }

    override suspend fun updateVibrateOnScan(enabled: Boolean) {
        dataStore.setVibrateOnScan(enabled)
    }

    override suspend fun updateAutoZoom(enabled: Boolean) {
        dataStore.setAutoZoom(enabled)
    }

    override suspend fun updateAutoFocus(enabled: Boolean) {
        dataStore.setAutoFocus(enabled)
    }

    override suspend fun updateRememberFlashlightState(enabled: Boolean) {
        dataStore.setRememberFlashlightState(enabled)
    }

    override suspend fun updateLastFlashlightState(enabled: Boolean) {
        dataStore.setLastFlashlightState(enabled)
    }
}
