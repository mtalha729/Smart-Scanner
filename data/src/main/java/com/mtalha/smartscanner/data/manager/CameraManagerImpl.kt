package com.mtalha.smartscanner.data.manager

import android.content.Context
import android.util.Log
import androidx.camera.core.CameraControl
import androidx.camera.core.CameraInfo
import androidx.camera.core.CameraSelector
import androidx.camera.core.FocusMeteringAction
import androidx.camera.core.ImageAnalysis
import androidx.camera.core.Preview
import androidx.camera.core.resolutionselector.ResolutionSelector
import androidx.camera.core.resolutionselector.ResolutionStrategy
import androidx.camera.core.SurfaceOrientedMeteringPointFactory
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.core.content.ContextCompat
import androidx.lifecycle.LifecycleOwner
import com.mtalha.smartscanner.core.common.Constants
import com.mtalha.smartscanner.domain.manager.CameraManager
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.suspendCancellableCoroutine
import java.util.concurrent.ExecutorService
import java.util.concurrent.Executors
import javax.inject.Inject
import javax.inject.Singleton
import kotlin.coroutines.resume
import kotlin.coroutines.resumeWithException
import kotlin.math.abs

@Singleton
class CameraManagerImpl @Inject constructor(
    @ApplicationContext private val context: Context
) : CameraManager {

    private var cameraProvider: ProcessCameraProvider? = null
    private var cameraControl: CameraControl? = null
    private var cameraInfo: CameraInfo? = null
    private var preview: Preview? = null
    private var imageAnalysis: ImageAnalysis? = null
    private var analysisExecutor: ExecutorService? = null

    private val _hasFlashUnit = MutableStateFlow(false)
    override val hasFlashUnit: StateFlow<Boolean> = _hasFlashUnit.asStateFlow()

    private val _currentZoomRatio = MutableStateFlow(1.0f)
    override val currentZoomRatio: StateFlow<Float> = _currentZoomRatio.asStateFlow()

    private val _isFrontCamera = MutableStateFlow(false)
    override val isFrontCamera: StateFlow<Boolean> = _isFrontCamera.asStateFlow()

    private var lastZoomTime: Long = 0L

    private suspend fun getOrFetchCameraProvider(): ProcessCameraProvider {
        cameraProvider?.let { return it }
        return suspendCancellableCoroutine { continuation ->
            val future = ProcessCameraProvider.getInstance(context)
            future.addListener({
                try {
                    val provider = future.get()
                    cameraProvider = provider
                    if (continuation.isActive) {
                        continuation.resume(provider)
                    }
                } catch (e: Exception) {
                    if (continuation.isActive) {
                        continuation.resumeWithException(e)
                    }
                }
            }, ContextCompat.getMainExecutor(context))
        }
    }

    override suspend fun bindCamera(
        lifecycleOwner: LifecycleOwner,
        surfaceProvider: Preview.SurfaceProvider,
        imageAnalyzer: ImageAnalysis.Analyzer?,
        targetRotation: Int,
        isFlashOn: Boolean,
        useFrontCamera: Boolean
    ) {
        try {
            val provider = getOrFetchCameraProvider()

            val previewUseCase = Preview.Builder()
                .setTargetRotation(targetRotation)
                .build()
                .also {
                    it.setSurfaceProvider(surfaceProvider)
                    preview = it
                }

            val analysisUseCase = imageAnalyzer?.let { analyzer ->
                analysisExecutor?.shutdown()
                val executor = Executors.newSingleThreadExecutor().also { analysisExecutor = it }

                ImageAnalysis.Builder()
                    .setResolutionSelector(
                        ResolutionSelector.Builder()
                            .setResolutionStrategy(
                                ResolutionStrategy(
                                    android.util.Size(1280, 720),
                                    ResolutionStrategy.FALLBACK_RULE_CLOSEST_HIGHER_THEN_LOWER
                                )
                            )
                            .build()
                    )
                    .setTargetRotation(targetRotation)
                    .setBackpressureStrategy(ImageAnalysis.STRATEGY_KEEP_ONLY_LATEST)
                    .build()
                    .also {
                        it.setAnalyzer(executor, analyzer)
                        imageAnalysis = it
                    }
            }

            val cameraSelector = if (useFrontCamera) {
                CameraSelector.DEFAULT_FRONT_CAMERA
            } else {
                CameraSelector.DEFAULT_BACK_CAMERA
            }
            _isFrontCamera.value = useFrontCamera

            provider.unbindAll()
            val useCases = if (analysisUseCase != null) {
                arrayOf(previewUseCase, analysisUseCase)
            } else {
                arrayOf(previewUseCase)
            }

            val boundCamera = provider.bindToLifecycle(
                lifecycleOwner,
                cameraSelector,
                *useCases
            )

            cameraControl = boundCamera.cameraControl
            cameraInfo = boundCamera.cameraInfo

            val hasFlash = boundCamera.cameraInfo.hasFlashUnit()
            _hasFlashUnit.value = hasFlash

            if (hasFlash && !useFrontCamera) {
                boundCamera.cameraControl.enableTorch(isFlashOn)
            }

            boundCamera.cameraInfo.zoomState.observe(lifecycleOwner) { zoomState ->
                _currentZoomRatio.value = zoomState.zoomRatio
            }

            startAutoFocus()
        } catch (e: Exception) {
            Log.e("CameraManagerImpl", "Camera binding failed", e)
        }
    }

    override fun updateTargetRotation(targetRotation: Int) {
        try {
            preview?.targetRotation = targetRotation
            imageAnalysis?.targetRotation = targetRotation
        } catch (e: Exception) {
            Log.e("CameraManagerImpl", "Failed to update target rotation", e)
        }
    }

    override fun autoZoomTo(targetRatio: Float) {
        try {
            val control = cameraControl ?: return
            val info = cameraInfo ?: return
            val zoomState = info.zoomState.value ?: return

            val minZoom = zoomState.minZoomRatio
            val maxZoom = minOf(zoomState.maxZoomRatio, Constants.MAX_DIGITAL_ZOOM_RATIO)
            val clampedRatio = targetRatio.coerceIn(minZoom, maxZoom)
            val currentRatio = _currentZoomRatio.value

            val currentTime = System.currentTimeMillis()
            if (abs(currentRatio - clampedRatio) > 0.2f && (currentTime - lastZoomTime > Constants.ZOOM_COOLDOWN_MS)) {
                lastZoomTime = currentTime
                control.setZoomRatio(clampedRatio)
            }
        } catch (e: Exception) {
            Log.e("CameraManagerImpl", "Failed to perform auto zoom", e)
        }
    }

    override fun setLinearZoom(ratio: Float) {
        try {
            val control = cameraControl ?: return
            val info = cameraInfo ?: return
            val zoomState = info.zoomState.value ?: return

            val minZoom = zoomState.minZoomRatio
            val maxZoom = minOf(zoomState.maxZoomRatio, Constants.MAX_DIGITAL_ZOOM_RATIO)
            val clampedRatio = ratio.coerceIn(minZoom, maxZoom)
            lastZoomTime = System.currentTimeMillis()
            control.setZoomRatio(clampedRatio)
        } catch (e: Exception) {
            Log.e("CameraManagerImpl", "Failed to set manual linear zoom", e)
        }
    }

    override fun resetZoom() {
        try {
            lastZoomTime = 0L
            cameraControl?.setLinearZoom(0f)
            _currentZoomRatio.value = 1.0f
        } catch (e: Exception) {
            Log.e("CameraManagerImpl", "Failed to reset zoom", e)
        }
    }

    override fun startAutoFocus() {
        try {
            val control = cameraControl ?: return
            val factory = SurfaceOrientedMeteringPointFactory(1.0f, 1.0f)
            val point = factory.createPoint(0.5f, 0.5f)
            val action = FocusMeteringAction.Builder(point, FocusMeteringAction.FLAG_AF)
                .setAutoCancelDuration(3, java.util.concurrent.TimeUnit.SECONDS)
                .build()
            control.startFocusAndMetering(action)
        } catch (e: Exception) {
            Log.e("CameraManagerImpl", "Failed to trigger auto focus", e)
        }
    }

    override fun unbindCamera() {
        try {
            cameraProvider?.unbindAll()
            analysisExecutor?.shutdown()
        } catch (e: Exception) {
            Log.e("CameraManagerImpl", "Error during camera unbind", e)
        } finally {
            cameraControl = null
            cameraInfo = null
            preview = null
            imageAnalysis = null
            analysisExecutor = null
        }
    }

    override fun enableTorch(enable: Boolean) {
        try {
            if (cameraInfo?.hasFlashUnit() == true && !_isFrontCamera.value) {
                cameraControl?.enableTorch(enable)
            }
        } catch (e: Exception) {
            Log.e("CameraManagerImpl", "Failed to toggle torch", e)
        }
    }

    override fun queryFlashUnit(): Boolean {
        return cameraInfo?.hasFlashUnit() == true
    }
}
