package com.mtalha.smartscanner.feature.scanner.ui

import androidx.compose.runtime.Stable
import com.mtalha.smartscanner.core.designsystem.components.NavigationTab
import com.mtalha.smartscanner.domain.model.ScanResult
import com.mtalha.smartscanner.domain.model.ScannerError
import com.mtalha.smartscanner.domain.model.ScannerMode
import com.mtalha.smartscanner.domain.model.ScannerStatus

/**
 * Immutable, `@Stable` UI State for the Scanner Home Screen.
 * Includes full-screen hero viewfinder controls (`isFrontCamera`, `zoomRatio`) and Sprint 14 Dominance (`isBatchMode`, `batchScanCount`).
 */
@Stable
data class ScannerUiState(
    val hasCameraPermission: Boolean = false,
    val isPermissionPermanentlyDenied: Boolean = false,
    val scannerStatus: ScannerStatus = ScannerStatus.PERMISSION_REQUIRED,
    val selectedMode: ScannerMode = ScannerMode.QR,
    val isFlashOn: Boolean = false,
    val hasFlashUnit: Boolean = false,
    val isDarkTheme: Boolean = false,
    val selectedTab: NavigationTab = NavigationTab.SCANNER,
    val detectedResult: ScanResult? = null,
    val pendingScanResult: ScanResult? = null,
    val isScanFinishing: Boolean = false,
    val isScanSuccessFlash: Boolean = false,
    val isScanningPaused: Boolean = false,
    val errorMessage: String? = null,
    val isPremiumUser: Boolean = false,
    val canShowAd: Boolean = false,
    val bannerAdUnitId: String = "",
    val isFrontCamera: Boolean = false,
    val zoomRatio: Float = 1.0f,
    val isCodeCandidateVisible: Boolean = false,
    val isBatchMode: Boolean = false,
    val batchScanCount: Int = 0
)

/**
 * User interactions and lifecycle events for ScannerScreen.
 */
sealed interface ScannerUiEvent {
    data object OnPermissionGranted : ScannerUiEvent
    data object OnPermissionDenied : ScannerUiEvent
    data object OnPermissionPermanentlyDenied : ScannerUiEvent
    data class OnModeSelected(val mode: ScannerMode) : ScannerUiEvent
    data object OnFlashToggled : ScannerUiEvent
    data object OnThemeToggled : ScannerUiEvent
    data class OnTabSelected(val tab: NavigationTab) : ScannerUiEvent
    data class OnBarcodeDetected(val result: ScanResult) : ScannerUiEvent
    data object OnScanSweepCompleted : ScannerUiEvent
    data class OnCodeCandidateVisibilityChanged(val visible: Boolean) : ScannerUiEvent
    data class OnScanError(val error: ScannerError) : ScannerUiEvent
    data object OnScanAnother : ScannerUiEvent
    data object OnDismissError : ScannerUiEvent
    data object OnGatherConsentAndInitAds : ScannerUiEvent
    data object OnOpenAppSettings : ScannerUiEvent
    data object OnFlipCamera : ScannerUiEvent
    data class OnZoomChanged(val ratio: Float) : ScannerUiEvent
    data object OnZoomIn : ScannerUiEvent
    data object OnZoomOut : ScannerUiEvent
    data object OnBatchModeToggled : ScannerUiEvent
}
