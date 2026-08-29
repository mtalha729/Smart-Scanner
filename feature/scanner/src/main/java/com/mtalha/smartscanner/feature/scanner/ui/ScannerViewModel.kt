package com.mtalha.smartscanner.feature.scanner.ui

import android.app.Activity
import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.mtalha.smartscanner.core.common.Constants
import com.mtalha.smartscanner.core.designsystem.components.NavigationTab
import com.mtalha.smartscanner.domain.manager.AdManager
import com.mtalha.smartscanner.domain.manager.CameraManager
import com.mtalha.smartscanner.domain.manager.ConsentManager
import com.mtalha.smartscanner.domain.manager.ScannerManager
import com.mtalha.smartscanner.domain.model.ScannerMode
import com.mtalha.smartscanner.domain.model.ScannerState
import com.mtalha.smartscanner.domain.model.ScannerStatus
import com.mtalha.smartscanner.domain.repository.ScannerRepository
import com.mtalha.smartscanner.domain.repository.UserPreferencesRepository
import com.mtalha.smartscanner.domain.usecase.SaveScanResultUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class ScannerViewModel @Inject constructor(
    private val scannerRepository: ScannerRepository,
    val cameraManager: CameraManager,
    val scannerManager: ScannerManager,
    private val saveScanResultUseCase: SaveScanResultUseCase,
    private val userPreferencesRepository: UserPreferencesRepository,
    private val adManager: AdManager,
    val consentManager: ConsentManager
) : ViewModel() {

    private val _uiState = MutableStateFlow(ScannerUiState(bannerAdUnitId = adManager.getTestBannerAdId()))
    val uiState: StateFlow<ScannerUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            cameraManager.hasFlashUnit.collect { hasFlash ->
                _uiState.update { it.copy(hasFlashUnit = hasFlash) }
            }
        }

        viewModelScope.launch {
            cameraManager.currentZoomRatio.collect { ratio ->
                _uiState.update { it.copy(zoomRatio = ratio) }
            }
        }

        viewModelScope.launch {
            cameraManager.isFrontCamera.collect { isFront ->
                _uiState.update { it.copy(isFrontCamera = isFront) }
            }
        }

        viewModelScope.launch {
            scannerManager.batchScanCount.collect { count ->
                _uiState.update { it.copy(batchScanCount = count) }
            }
        }

        viewModelScope.launch {
            scannerRepository.scannerStatus.collect { status ->
                _uiState.update { state ->
                    val canShow = adManager.isAdMobInitialized.value &&
                            !adManager.isPremiumUser.value &&
                            consentManager.canRequestAds.value &&
                            (status != ScannerStatus.SCANNING && status != ScannerStatus.MOVE_CLOSER)
                    state.copy(
                        scannerStatus = status,
                        canShowAd = canShow
                    )
                }
            }
        }

        viewModelScope.launch {
            adManager.isPremiumUser.collect { isPremium ->
                _uiState.update { state ->
                    val canShow = adManager.isAdMobInitialized.value &&
                            !isPremium &&
                            consentManager.canRequestAds.value &&
                            (state.scannerStatus != ScannerStatus.SCANNING && state.scannerStatus != ScannerStatus.MOVE_CLOSER)
                    state.copy(
                        isPremiumUser = isPremium,
                        canShowAd = canShow
                    )
                }
            }
        }

        viewModelScope.launch {
            userPreferencesRepository.userPreferencesFlow.collect { prefs ->
                scannerManager.setFeedbackPreferences(
                    soundEnabled = prefs.beepOnScan,
                    vibrationEnabled = prefs.vibrateOnScan
                )
                scannerManager.setAutoZoomEnabled(prefs.autoZoom)
                if (prefs.rememberFlashlightState) {
                    _uiState.update { it.copy(isFlashOn = prefs.lastFlashlightState) }
                    cameraManager.enableTorch(prefs.lastFlashlightState)
                }
            }
        }

        scannerManager.setDuplicateCooldown(Constants.SCAN_DUPLICATE_COOLDOWN_MS)
        scannerManager.startScanning(
            mode = _uiState.value.selectedMode,
            onResult = { scanResult ->
                onEvent(ScannerUiEvent.OnBarcodeDetected(scanResult))
            },
            onError = { error ->
                onEvent(ScannerUiEvent.OnScanError(error))
            },
            onGuidance = { guidanceStatus ->
                if (!_uiState.value.isScanningPaused) {
                    scannerRepository.updateStatus(guidanceStatus)
                }
            },
            onCodeCandidateVisible = { visible ->
                onEvent(ScannerUiEvent.OnCodeCandidateVisibilityChanged(visible))
            }
        )
    }

    fun gatherConsentAndInitAds(activity: Activity) {
        if (!Constants.ADS_ENABLED_VERSION_1) return
        consentManager.gatherConsent(activity) { canRequest ->
            if (canRequest) {
                adManager.initializeSdk(activity.applicationContext) {
                    _uiState.update { state ->
                        state.copy(
                            canShowAd = !state.isPremiumUser &&
                                    (state.scannerStatus != ScannerStatus.SCANNING && state.scannerStatus != ScannerStatus.MOVE_CLOSER)
                        )
                    }
                }
            }
        }
    }

    fun onEvent(event: ScannerUiEvent) {
        when (event) {
            ScannerUiEvent.OnPermissionGranted -> {
                _uiState.update {
                    it.copy(
                        hasCameraPermission = true,
                        isPermissionPermanentlyDenied = false
                    )
                }
                scannerRepository.updateState(ScannerState.Ready)
                scannerManager.resumeScanning()
            }
            ScannerUiEvent.OnPermissionDenied -> {
                _uiState.update {
                    it.copy(
                        hasCameraPermission = false,
                        isPermissionPermanentlyDenied = false
                    )
                }
                scannerRepository.updateState(ScannerState.PermissionRequired)
                scannerManager.pauseScanning()
            }
            ScannerUiEvent.OnPermissionPermanentlyDenied -> {
                _uiState.update {
                    it.copy(
                        hasCameraPermission = false,
                        isPermissionPermanentlyDenied = true
                    )
                }
                scannerRepository.updateState(ScannerState.PermissionRequired)
                scannerManager.pauseScanning()
            }
            is ScannerUiEvent.OnModeSelected -> {
                _uiState.update { it.copy(selectedMode = event.mode) }
                scannerManager.setScanMode(event.mode)
                if (_uiState.value.hasCameraPermission && !_uiState.value.isScanningPaused) {
                    scannerRepository.updateStatus(ScannerStatus.READY_TO_SCAN)
                }
            }
            ScannerUiEvent.OnFlashToggled -> {
                if (_uiState.value.hasFlashUnit) {
                    val newFlashState = !_uiState.value.isFlashOn
                    _uiState.update { it.copy(isFlashOn = newFlashState) }
                    cameraManager.enableTorch(newFlashState)
                    viewModelScope.launch(Dispatchers.IO) {
                        userPreferencesRepository.updateLastFlashlightState(newFlashState)
                    }
                }
            }
            ScannerUiEvent.OnThemeToggled -> {
                viewModelScope.launch(Dispatchers.IO) {
                    val nextTheme = if (_uiState.value.isDarkTheme) "LIGHT" else "DARK"
                    userPreferencesRepository.updateThemeMode(nextTheme)
                }
            }
            is ScannerUiEvent.OnTabSelected -> {
                _uiState.update { it.copy(selectedTab = event.tab) }
            }
            is ScannerUiEvent.OnCodeCandidateVisibilityChanged -> {
                if (!_uiState.value.isScanningPaused) {
                    _uiState.update { state ->
                        if (state.isCodeCandidateVisible == event.visible) state
                        else state.copy(isCodeCandidateVisible = event.visible)
                    }
                }
            }
            is ScannerUiEvent.OnBarcodeDetected -> {
                // Sprint 14: Automatically save EVERY scan right to Room history (`ScanDao`)
                viewModelScope.launch(Dispatchers.IO) {
                    saveScanResultUseCase(event.result, "CAMERA")
                }

                if (_uiState.value.isBatchMode) {
                    // In Batch Mode, do not pause scanning or open single-item bottom sheet
                    scannerRepository.updateStatus(ScannerStatus.READY_TO_SCAN)
                } else if (!_uiState.value.isScanningPaused) {
                    // Decoding has completed, but the premium overlay finishes its current sweep
                    // before the green confirmation flash and result sheet are displayed.
                    _uiState.update {
                        it.copy(
                            pendingScanResult = event.result,
                            isScanningPaused = true,
                            isScanFinishing = true,
                            isCodeCandidateVisible = true,
                            errorMessage = null
                        )
                    }
                    scannerRepository.updateStatus(ScannerStatus.SCANNING)
                }
            }
            ScannerUiEvent.OnScanSweepCompleted -> {
                val pendingResult = _uiState.value.pendingScanResult ?: return
                _uiState.update {
                    it.copy(
                        pendingScanResult = null,
                        isScanFinishing = false,
                        isScanSuccessFlash = true,
                        isCodeCandidateVisible = false
                    )
                }
                viewModelScope.launch {
                    // Hold the 200ms success glow, then allow its fade before showing the result.
                    kotlinx.coroutines.delay(350)
                    _uiState.update {
                        it.copy(
                            detectedResult = pendingResult,
                            isScanSuccessFlash = false
                        )
                    }
                    scannerRepository.updateStatus(ScannerStatus.DETECTED)
                }
            }
            is ScannerUiEvent.OnScanError -> {
                _uiState.update { it.copy(errorMessage = event.error.message) }
            }
            ScannerUiEvent.OnScanAnother -> {
                _uiState.update {
                    it.copy(
                        detectedResult = null,
                        pendingScanResult = null,
                        isScanningPaused = false,
                        isScanFinishing = false,
                        isScanSuccessFlash = false,
                        isCodeCandidateVisible = false,
                        errorMessage = null
                    )
                }
                scannerManager.resumeScanning()
                scannerRepository.updateStatus(ScannerStatus.READY_TO_SCAN)
            }
            ScannerUiEvent.OnDismissError -> {
                _uiState.update { it.copy(errorMessage = null) }
            }
            ScannerUiEvent.OnGatherConsentAndInitAds -> {
                // Handled inside ScannerScreen activity callback
            }
            ScannerUiEvent.OnOpenAppSettings -> {
                // Handled inside ScannerScreen activity callback
            }
            ScannerUiEvent.OnFlipCamera -> {
                val nextFront = !_uiState.value.isFrontCamera
                _uiState.update { it.copy(isFrontCamera = nextFront) }
            }
            is ScannerUiEvent.OnZoomChanged -> {
                cameraManager.setLinearZoom(event.ratio)
            }
            ScannerUiEvent.OnZoomIn -> {
                val next = (_uiState.value.zoomRatio + 0.4f).coerceAtMost(Constants.MAX_DIGITAL_ZOOM_RATIO)
                cameraManager.setLinearZoom(next)
            }
            ScannerUiEvent.OnZoomOut -> {
                val next = (_uiState.value.zoomRatio - 0.4f).coerceAtLeast(1.0f)
                cameraManager.setLinearZoom(next)
            }
            ScannerUiEvent.OnBatchModeToggled -> {
                val nextBatch = !_uiState.value.isBatchMode
                _uiState.update { it.copy(isBatchMode = nextBatch) }
                scannerManager.setBatchModeEnabled(nextBatch)
            }
        }
    }

    override fun onCleared() {
        super.onCleared()
        scannerManager.release()
        cameraManager.unbindCamera()
    }
}
