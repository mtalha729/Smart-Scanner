package com.mtalha.smartscanner.feature.settings.ui

import com.mtalha.smartscanner.core.designsystem.components.NavigationTab
import com.mtalha.smartscanner.domain.model.UserPreferences

data class SettingsUiState(
    val preferences: UserPreferences = UserPreferences(),
    val activeSubScreen: String? = null, // null (main settings), "PRIVACY", or "ABOUT"
    val showThemeDialog: Boolean = false,
    val showClearHistoryConfirm: Boolean = false,
    val showDeleteFavoritesConfirm: Boolean = false,
    val isExporting: Boolean = false,
    val toastMessage: String? = null,
    val selectedTab: NavigationTab = NavigationTab.SETTINGS,
    val isPremiumUser: Boolean = false,
    val bannerAdUnitId: String = ""
)

sealed interface SettingsUiEvent {
    data class OnSubScreenSelected(val screen: String?) : SettingsUiEvent
    data class OnThemeSelected(val mode: String) : SettingsUiEvent
    data class OnBeepToggled(val enabled: Boolean) : SettingsUiEvent
    data class OnVibrateToggled(val enabled: Boolean) : SettingsUiEvent
    data class OnAutoZoomToggled(val enabled: Boolean) : SettingsUiEvent
    data class OnAutoFocusToggled(val enabled: Boolean) : SettingsUiEvent
    data class OnRememberFlashlightToggled(val enabled: Boolean) : SettingsUiEvent
    data object OnShowThemeDialog : SettingsUiEvent
    data object OnDismissDialogs : SettingsUiEvent
    data object OnClearHistoryRequested : SettingsUiEvent
    data object OnClearHistoryConfirmed : SettingsUiEvent
    data object OnDeleteFavoritesRequested : SettingsUiEvent
    data object OnDeleteFavoritesConfirmed : SettingsUiEvent
    data object OnExportCsvClicked : SettingsUiEvent
    data class OnTabSelected(val tab: NavigationTab) : SettingsUiEvent
    data object OnDismissToast : SettingsUiEvent
}
