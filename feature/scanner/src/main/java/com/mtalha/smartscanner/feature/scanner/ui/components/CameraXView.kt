package com.mtalha.smartscanner.feature.scanner.ui.components

import android.content.res.Configuration
import android.view.OrientationEventListener
import android.view.Surface
import androidx.camera.core.ImageAnalysis
import androidx.camera.view.PreviewView
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLifecycleOwner
import androidx.compose.ui.viewinterop.AndroidView
import com.mtalha.smartscanner.domain.manager.CameraManager

/**
 * CameraX Preview coupled with ML Kit ImageAnalysis through CameraManager.
 * Strictly adheres to Project Quality Standards (`STRATEGY_KEEP_ONLY_LATEST`, zero memory leaks, orientation syncing).
 */
@Composable
fun CameraXView(
    isFlashOn: Boolean,
    isFrontCamera: Boolean,
    cameraManager: CameraManager,
    imageAnalyzer: ImageAnalysis.Analyzer? = null,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val configuration = LocalConfiguration.current

    val previewView = remember {
        PreviewView(context).apply {
            scaleType = PreviewView.ScaleType.FILL_CENTER
            implementationMode = PreviewView.ImplementationMode.PERFORMANCE
        }
    }

    DisposableEffect(previewView) {
        val orientationEventListener = object : OrientationEventListener(context) {
            override fun onOrientationChanged(orientation: Int) {
                if (orientation == ORIENTATION_UNKNOWN) return
                val targetRotation = when (orientation) {
                    in 45..134 -> Surface.ROTATION_270
                    in 135..224 -> Surface.ROTATION_180
                    in 225..314 -> Surface.ROTATION_90
                    else -> Surface.ROTATION_0
                }
                cameraManager.updateTargetRotation(targetRotation)
            }
        }
        if (orientationEventListener.canDetectOrientation()) {
            orientationEventListener.enable()
        }
        onDispose {
            orientationEventListener.disable()
        }
    }

    LaunchedEffect(configuration.orientation) {
        val rotation = previewView.display?.rotation ?: Surface.ROTATION_0
        cameraManager.updateTargetRotation(rotation)
    }

    LaunchedEffect(lifecycleOwner, previewView, imageAnalyzer, isFrontCamera) {
        val rotation = previewView.display?.rotation ?: Surface.ROTATION_0
        cameraManager.bindCamera(
            lifecycleOwner = lifecycleOwner,
            surfaceProvider = previewView.surfaceProvider,
            imageAnalyzer = imageAnalyzer,
            targetRotation = rotation,
            isFlashOn = isFlashOn,
            useFrontCamera = isFrontCamera
        )
    }

    LaunchedEffect(isFlashOn) {
        cameraManager.enableTorch(isFlashOn)
    }

    DisposableEffect(lifecycleOwner) {
        onDispose {
            cameraManager.unbindCamera()
        }
    }

    AndroidView(
        factory = { previewView },
        modifier = modifier
    )
}
