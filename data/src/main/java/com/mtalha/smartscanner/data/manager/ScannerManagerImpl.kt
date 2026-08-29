package com.mtalha.smartscanner.data.manager

import android.content.Context
import androidx.camera.core.ImageAnalysis
import com.mtalha.smartscanner.core.common.Constants
import com.mtalha.smartscanner.core.common.HapticHelper
import com.mtalha.smartscanner.core.common.SoundHelper
import com.mtalha.smartscanner.domain.model.ScannerMode
import com.mtalha.smartscanner.data.analyzer.MlKitBarcodeAnalyzer
import com.mtalha.smartscanner.domain.manager.CameraManager
import com.mtalha.smartscanner.domain.manager.ScannerManager
import com.mtalha.smartscanner.domain.model.ScanResult
import com.mtalha.smartscanner.domain.model.ScannerError
import com.mtalha.smartscanner.domain.model.ScannerStatus
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.util.concurrent.atomic.AtomicBoolean
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class ScannerManagerImpl @Inject constructor(
    private val analyzer: MlKitBarcodeAnalyzer,
    private val cameraManager: CameraManager,
    @ApplicationContext private val context: Context
) : ScannerManager {

    private val isPaused = AtomicBoolean(false)
    private var lastScannedRawValue: String? = null
    private var lastScannedTime: Long = 0L

    private var duplicateCooldownMillis: Long = Constants.SCAN_DUPLICATE_COOLDOWN_MS
    private var soundFeedbackEnabled: Boolean = true
    private var vibrationFeedbackEnabled: Boolean = true
    private var autoZoomEnabled: Boolean = true
    private var batchModeEnabled: Boolean = false

    private val _batchScanCount = MutableStateFlow(0)
    override val batchScanCount: StateFlow<Int> = _batchScanCount.asStateFlow()

    private var onResultCallback: (ScanResult) -> Unit = {}
    private var onErrorCallback: (ScannerError) -> Unit = {}
    private var onGuidanceCallback: (ScannerStatus) -> Unit = {}
    private var onCodeCandidateVisibleCallback: (Boolean) -> Unit = {}

    init {
        analyzer.isPaused = { isPaused.get() }
        analyzer.onBarcodeDetected = { scanResult ->
            handleDetectedResult(scanResult)
        }
        analyzer.onScanError = { error ->
            onErrorCallback(error)
        }
        analyzer.onScanGuidance = { status ->
            if (!isPaused.get()) {
                onGuidanceCallback(status)
            }
        }
        analyzer.onAutoZoomTrigger = { zoomRatio ->
            if (!isPaused.get() && autoZoomEnabled) {
                cameraManager.autoZoomTo(zoomRatio)
            }
        }
        analyzer.onCodeCandidateVisible = { visible ->
            if (!isPaused.get()) {
                // Re-focus once when ML Kit first sees a possible code. This improves
                // real-world recognition of slightly soft, distant, or low-contrast labels
                // without running a continuous autofocus loop.
                if (visible) cameraManager.startAutoFocus()
                onCodeCandidateVisibleCallback(visible)
            }
        }
    }

    override fun startScanning(
        mode: ScannerMode,
        onResult: (ScanResult) -> Unit,
        onError: (ScannerError) -> Unit,
        onGuidance: (ScannerStatus) -> Unit,
        onCodeCandidateVisible: (Boolean) -> Unit
    ) {
        this.onResultCallback = onResult
        this.onErrorCallback = onError
        this.onGuidanceCallback = onGuidance
        this.onCodeCandidateVisibleCallback = onCodeCandidateVisible
        setScanMode(mode)
        resumeScanning()
    }

    override fun pauseScanning() {
        isPaused.set(true)
    }

    override fun resumeScanning() {
        isPaused.set(false)
        lastScannedRawValue = null
        cameraManager.resetZoom()
    }

    override fun setScanMode(mode: ScannerMode) {
        analyzer.activeMode = { mode }
        cameraManager.resetZoom()
    }

    override fun setDuplicateCooldown(durationMillis: Long) {
        this.duplicateCooldownMillis = durationMillis
    }

    override fun setFeedbackPreferences(soundEnabled: Boolean, vibrationEnabled: Boolean) {
        this.soundFeedbackEnabled = soundEnabled
        this.vibrationFeedbackEnabled = vibrationEnabled
    }

    override fun setAutoZoomEnabled(enabled: Boolean) {
        autoZoomEnabled = enabled
    }

    override fun setBatchModeEnabled(enabled: Boolean) {
        this.batchModeEnabled = enabled
        if (!enabled) {
            _batchScanCount.value = 0
        }
    }

    override fun isBatchModeEnabled(): Boolean {
        return batchModeEnabled
    }

    override fun resetBatchSession() {
        _batchScanCount.value = 0
    }

    override fun isScanningPaused(): Boolean {
        return isPaused.get()
    }

    override fun getImageAnalyzer(): ImageAnalysis.Analyzer {
        return analyzer
    }

    override fun release() {
        pauseScanning()
        lastScannedRawValue = null
        onResultCallback = {}
        onErrorCallback = {}
        onGuidanceCallback = {}
        onCodeCandidateVisibleCallback = {}
    }

    private fun handleDetectedResult(scanResult: ScanResult) {
        if (isPaused.get()) return

        val rawValue = scanResult.rawValue
        if (rawValue.isBlank()) {
            onErrorCallback(ScannerError.EmptyResult)
            return
        }

        if (!scanResult.isValid()) {
            onErrorCallback(ScannerError.InvalidData(scanResult.errorMessage ?: "Invalid or corrupted barcode payload."))
            return
        }

        val currentTime = System.currentTimeMillis()
        if (rawValue == lastScannedRawValue && (currentTime - lastScannedTime < duplicateCooldownMillis)) {
            return
        }

        lastScannedRawValue = rawValue
        lastScannedTime = currentTime

        if (vibrationFeedbackEnabled) {
            HapticHelper.vibrateSuccess(context)
        }
        if (soundFeedbackEnabled) {
            SoundHelper.playSuccessBeep(context)
        }

        // Sprint 14 Dominance: If Batch Mode is active, do NOT pause scanning and increment live session count
        if (batchModeEnabled) {
            _batchScanCount.value += 1
            onResultCallback(scanResult)
        } else {
            pauseScanning()
            onResultCallback(scanResult)
        }
    }
}
