package com.mtalha.smartscanner.feature.scanner.ui.components

import androidx.camera.core.ImageAnalysis
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.mtalha.smartscanner.domain.manager.CameraManager
import com.mtalha.smartscanner.domain.model.ScannerMode

/**
 * Full-Screen Hero Viewfinder section (`Edge-to-Edge`).
 * Integrates live CameraXView coupled with the ML Kit analyzer and a clear universal 4-bracket overlay.
 */
@Composable
fun CameraPreviewContainer(
    hasPermission: Boolean,
    isPermanentlyDenied: Boolean,
    isFlashOn: Boolean,
    isFrontCamera: Boolean,
    isDetected: Boolean,
    isCodeCandidateVisible: Boolean,
    isScanFinishing: Boolean,
    onScanSweepFinished: () -> Unit,
    scannerMode: ScannerMode = ScannerMode.QR,
    cameraManager: CameraManager,
    imageAnalyzer: ImageAnalysis.Analyzer? = null,
    showPermissionCard: Boolean = true,
    onRequestPermission: () -> Unit,
    onOpenSettings: () -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .fillMaxWidth()
    ) {
        if (!hasPermission) {
            if (showPermissionCard) {
                CameraPermissionCard(
                    isPermanentlyDenied = isPermanentlyDenied,
                    onRequestPermission = onRequestPermission,
                    onOpenSettings = onOpenSettings,
                    modifier = Modifier.fillMaxSize()
                )
            }
        } else {
            CameraXView(
                isFlashOn = isFlashOn,
                isFrontCamera = isFrontCamera,
                cameraManager = cameraManager,
                imageAnalyzer = imageAnalyzer,
                modifier = Modifier.fillMaxSize()
            )
            ScannerOverlay(
                isDetected = isDetected,
                isCodeCandidateVisible = isCodeCandidateVisible,
                isScanFinishing = isScanFinishing,
                onScanSweepFinished = onScanSweepFinished,
                scannerMode = scannerMode,
                modifier = Modifier.fillMaxSize()
            )
        }
    }
}
