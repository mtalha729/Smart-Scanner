package com.mtalha.smartscanner.domain.manager

import androidx.camera.core.ImageAnalysis
import androidx.camera.core.Preview
import androidx.lifecycle.LifecycleOwner
import kotlinx.coroutines.flow.StateFlow

/**
 * Clean Architecture contract for reusable CameraX lifecycle, hardware, auto-focus, lens selection, and zoom management.
 * Enforces fast startup, zero memory leaks, continuous auto-focus, front/back camera toggling, and smooth Auto Zoom.
 */
interface CameraManager {
    val hasFlashUnit: StateFlow<Boolean>
    val currentZoomRatio: StateFlow<Float>
    val isFrontCamera: StateFlow<Boolean>

    suspend fun bindCamera(
        lifecycleOwner: LifecycleOwner,
        surfaceProvider: Preview.SurfaceProvider,
        imageAnalyzer: ImageAnalysis.Analyzer?,
        targetRotation: Int,
        isFlashOn: Boolean,
        useFrontCamera: Boolean = false
    )
    
    fun updateTargetRotation(targetRotation: Int)
    fun autoZoomTo(targetRatio: Float)
    fun setLinearZoom(ratio: Float)
    fun resetZoom()
    fun startAutoFocus()
    fun unbindCamera()
    fun enableTorch(enable: Boolean)
    fun queryFlashUnit(): Boolean
}
