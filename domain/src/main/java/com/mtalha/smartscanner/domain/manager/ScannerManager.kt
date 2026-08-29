package com.mtalha.smartscanner.domain.manager

import androidx.camera.core.ImageAnalysis
import com.mtalha.smartscanner.domain.model.ScanResult
import com.mtalha.smartscanner.domain.model.ScannerError
import com.mtalha.smartscanner.domain.model.ScannerMode
import com.mtalha.smartscanner.domain.model.ScannerStatus
import kotlinx.coroutines.flow.StateFlow

/**
 * Clean Architecture contract for the intelligent ML Kit Scanner Engine.
 * Manages active detection callbacks, guidance prompts (`Move Closer`, `Hold Steady`),
 * duplicate prevention thresholds, batch continuous scanning (`Play Store Dominance`),
 * audio/haptic preferences, and lifecycle release.
 */
interface ScannerManager {
    val batchScanCount: StateFlow<Int>

    fun startScanning(
        mode: ScannerMode,
        onResult: (ScanResult) -> Unit,
        onError: (ScannerError) -> Unit,
        onGuidance: (ScannerStatus) -> Unit = {},
        onCodeCandidateVisible: (Boolean) -> Unit = {}
    )
    fun pauseScanning()
    fun resumeScanning()
    fun setScanMode(mode: ScannerMode)
    fun setDuplicateCooldown(durationMillis: Long)
    fun setFeedbackPreferences(soundEnabled: Boolean, vibrationEnabled: Boolean)
    fun setAutoZoomEnabled(enabled: Boolean)
    fun setBatchModeEnabled(enabled: Boolean)
    fun isBatchModeEnabled(): Boolean
    fun resetBatchSession()
    fun isScanningPaused(): Boolean
    fun getImageAnalyzer(): ImageAnalysis.Analyzer
    fun release()
}
