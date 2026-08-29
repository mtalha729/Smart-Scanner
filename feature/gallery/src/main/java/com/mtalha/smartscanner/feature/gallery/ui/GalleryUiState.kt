package com.mtalha.smartscanner.feature.gallery.ui

import com.mtalha.smartscanner.core.designsystem.components.NavigationTab
import com.mtalha.smartscanner.domain.model.ScanResult

/**
 * Immutable UI State for the Gallery Scanner Screen.
 */
data class GalleryUiState(
    val selectedImageUri: String? = null,
    val isScanning: Boolean = false,
    val scanResults: List<ScanResult> = emptyList(),
    val activeResult: ScanResult? = null,
    val errorMessage: String? = null,
    val isMultipleCodesModalOpen: Boolean = false,
    val selectedTab: NavigationTab = NavigationTab.GALLERY,
    val isDarkTheme: Boolean = false,
    val isPremiumUser: Boolean = false,
    val bannerAdUnitId: String = ""
)

/**
 * User interactions and lifecycle events for GalleryScreen.
 */
sealed interface GalleryUiEvent {
    data class OnImageSelected(val uriString: String?) : GalleryUiEvent
    data object OnSelectAnotherPhoto : GalleryUiEvent
    data class OnResultSelected(val result: ScanResult) : GalleryUiEvent
    data class OnTabSelected(val tab: NavigationTab) : GalleryUiEvent
    data object OnThemeToggled : GalleryUiEvent
    data object OnDismissDetailSheet : GalleryUiEvent
    data object OnDismissError : GalleryUiEvent
    data object OnDismissMultipleCodesModal : GalleryUiEvent
}
