package com.mtalha.smartscanner.feature.settings.ui

import android.content.Context
import android.content.Intent
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.mtalha.smartscanner.core.common.HapticHelper
import com.mtalha.smartscanner.core.database.dao.ScanDao
import com.mtalha.smartscanner.domain.manager.AdManager
import com.mtalha.smartscanner.domain.model.UserPreferences
import com.mtalha.smartscanner.domain.repository.UserPreferencesRepository
import com.mtalha.smartscanner.domain.usecase.ExportHistoryCsvUseCase
import com.mtalha.smartscanner.domain.usecase.ManageHistoryUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class SettingsViewModel @Inject constructor(
    private val preferencesRepository: UserPreferencesRepository,
    private val manageHistoryUseCase: ManageHistoryUseCase,
    private val exportHistoryCsvUseCase: ExportHistoryCsvUseCase,
    private val scanDao: ScanDao,
    private val adManager: AdManager
) : ViewModel() {

    private val _uiState = MutableStateFlow(SettingsUiState(bannerAdUnitId = adManager.getTestBannerAdId()))
    val uiState: StateFlow<SettingsUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            preferencesRepository.userPreferencesFlow.collect { prefs ->
                _uiState.update { it.copy(preferences = prefs) }
            }
        }
        viewModelScope.launch {
            adManager.isPremiumUser.collect { isPremium ->
                _uiState.update { it.copy(isPremiumUser = isPremium) }
            }
        }
    }

    fun onEvent(event: SettingsUiEvent, context: Context? = null) {
        when (event) {
            is SettingsUiEvent.OnSubScreenSelected -> {
                _uiState.update { it.copy(activeSubScreen = event.screen) }
            }
            is SettingsUiEvent.OnThemeSelected -> {
                viewModelScope.launch(Dispatchers.IO) {
                    preferencesRepository.updateThemeMode(event.mode)
                }
                _uiState.update { it.copy(showThemeDialog = false) }
            }
            is SettingsUiEvent.OnBeepToggled -> {
                viewModelScope.launch(Dispatchers.IO) {
                    preferencesRepository.updateBeepOnScan(event.enabled)
                }
            }
            is SettingsUiEvent.OnVibrateToggled -> {
                viewModelScope.launch(Dispatchers.IO) {
                    preferencesRepository.updateVibrateOnScan(event.enabled)
                }
            }
            is SettingsUiEvent.OnAutoZoomToggled -> {
                viewModelScope.launch(Dispatchers.IO) {
                    preferencesRepository.updateAutoZoom(event.enabled)
                }
            }
            is SettingsUiEvent.OnAutoFocusToggled -> {
                viewModelScope.launch(Dispatchers.IO) {
                    preferencesRepository.updateAutoFocus(event.enabled)
                }
            }
            is SettingsUiEvent.OnRememberFlashlightToggled -> {
                viewModelScope.launch(Dispatchers.IO) {
                    preferencesRepository.updateRememberFlashlightState(event.enabled)
                }
            }
            SettingsUiEvent.OnShowThemeDialog -> {
                _uiState.update { it.copy(showThemeDialog = true) }
            }
            SettingsUiEvent.OnDismissDialogs -> {
                _uiState.update {
                    it.copy(
                        showThemeDialog = false,
                        showClearHistoryConfirm = false,
                        showDeleteFavoritesConfirm = false
                    )
                }
            }
            SettingsUiEvent.OnClearHistoryRequested -> {
                _uiState.update { it.copy(showClearHistoryConfirm = true) }
            }
            SettingsUiEvent.OnClearHistoryConfirmed -> {
                viewModelScope.launch(Dispatchers.IO) {
                    manageHistoryUseCase.clearAll()
                }
                _uiState.update {
                    it.copy(
                        showClearHistoryConfirm = false,
                        toastMessage = "All scan history cleared successfully"
                    )
                }
            }
            SettingsUiEvent.OnDeleteFavoritesRequested -> {
                _uiState.update { it.copy(showDeleteFavoritesConfirm = true) }
            }
            SettingsUiEvent.OnDeleteFavoritesConfirmed -> {
                viewModelScope.launch(Dispatchers.IO) {
                    val all = scanDao.getAllScans().first()
                    val favIds = all.filter { it.isFavorite }.map { it.id }
                    if (favIds.isNotEmpty()) {
                        manageHistoryUseCase.deleteScans(favIds)
                    }
                }
                _uiState.update {
                    it.copy(
                        showDeleteFavoritesConfirm = false,
                        toastMessage = "All favorites deleted successfully"
                    )
                }
            }
            SettingsUiEvent.OnExportCsvClicked -> {
                if (context == null) return
                _uiState.update { it.copy(isExporting = true) }
                viewModelScope.launch(Dispatchers.IO) {
                    val uri = exportHistoryCsvUseCase()
                    if (uri != null) {
                        _uiState.update { it.copy(isExporting = false, toastMessage = "History CSV prepared for export") }
                        val shareIntent = Intent(Intent.ACTION_SEND).apply {
                            type = "text/csv"
                            putExtra(Intent.EXTRA_STREAM, uri)
                            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                        }
                        context.startActivity(Intent.createChooser(shareIntent, "Export Scan History CSV"))
                    } else {
                        _uiState.update { it.copy(isExporting = false, toastMessage = "No history available to export") }
                    }
                }
            }
            is SettingsUiEvent.OnTabSelected -> {
                _uiState.update { it.copy(selectedTab = event.tab) }
            }
            SettingsUiEvent.OnDismissToast -> {
                _uiState.update { it.copy(toastMessage = null) }
            }
        }
    }
}
