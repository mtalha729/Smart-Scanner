package com.mtalha.smartscanner.feature.scanner.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.keyframes
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Wifi
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.CompositingStrategy
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.mtalha.smartscanner.core.common.Constants
import com.mtalha.smartscanner.core.designsystem.theme.PrimaryBlue
import com.mtalha.smartscanner.core.designsystem.theme.SuccessGreen
import com.mtalha.smartscanner.domain.model.ScannerMode
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive

/** Context-aware scanner overlay: idle corners are static; the scan line runs only for a visible code candidate. */
@Stable
@Composable
fun ScannerOverlay(
    isDetected: Boolean,
    isCodeCandidateVisible: Boolean,
    isScanFinishing: Boolean,
    onScanSweepFinished: () -> Unit,
    scannerMode: ScannerMode = ScannerMode.QR,
    modifier: Modifier = Modifier
) {
    val isBarcodeMode = scannerMode == ScannerMode.BARCODE
    var keepActiveLine by remember { mutableStateOf(false) }
    var showSuccessLine by remember { mutableStateOf(false) }
    val scanProgress = remember { Animatable(0f) }
    // A concise, visible waiting blink: fully fades out, then smoothly returns with a red glow.
    val idleBreath by rememberInfiniteTransition(label = "IdleGuideBlink").animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = keyframes {
                durationMillis = 900
                0f at 0
                0.95f at 180
                0.95f at 500
                0f at 720
                0f at 900
            },
            repeatMode = RepeatMode.Restart
        ),
        label = "IdleGuideOpacity"
    )

    LaunchedEffect(isCodeCandidateVisible, isDetected, isScanFinishing) {
        when {
            isDetected -> keepActiveLine = false
            isScanFinishing -> { keepActiveLine = false; onScanSweepFinished() }
            isCodeCandidateVisible -> keepActiveLine = true
            else -> { delay(500); keepActiveLine = false }
        }
    }
    LaunchedEffect(keepActiveLine, isDetected) {
        if (keepActiveLine && !isDetected) {
            while (isActive) {
                scanProgress.snapTo(0f)
                scanProgress.animateTo(1f, tween(820, easing = FastOutSlowInEasing))
                scanProgress.animateTo(0f, tween(820, easing = FastOutSlowInEasing))
            }
        } else scanProgress.snapTo(0.5f)
    }
    LaunchedEffect(isDetected) {
        if (isDetected) { showSuccessLine = true; delay(200); showSuccessLine = false }
    }

    val laserAlpha by animateFloatAsState(
        targetValue = when { showSuccessLine -> 1f; isDetected -> 0f; keepActiveLine -> 1f; else -> idleBreath },
        animationSpec = tween(160, easing = FastOutSlowInEasing),
        label = "GuideLineFade"
    )
    val overlayScale by animateFloatAsState(
        targetValue = if (isDetected) 1.04f else 1f,
        animationSpec = tween(180, easing = FastOutSlowInEasing),
        label = "OverlaySuccessScale"
    )

    BoxWithConstraints(
        modifier = modifier.fillMaxSize().scale(overlayScale)
            .graphicsLayer(compositingStrategy = CompositingStrategy.Offscreen),
        contentAlignment = Alignment.Center
    ) {
        val availableFrameWidth = maxOf(0.dp, maxWidth - 32.dp)
        val targetFrameWidth = minOf(if (isBarcodeMode) 336.dp else 292.dp, availableFrameWidth)
        val targetFrameHeight = if (isBarcodeMode) minOf(184.dp, targetFrameWidth * 0.55f) else targetFrameWidth
        val frameWidth by animateDpAsState(targetFrameWidth, tween(280, easing = FastOutSlowInEasing), label = "ScannerFrameWidth")
        val frameHeight by animateDpAsState(targetFrameHeight, tween(280, easing = FastOutSlowInEasing), label = "ScannerFrameHeight")
        val frameOffset by animateDpAsState(28.dp, tween(280, easing = FastOutSlowInEasing), label = "ScannerFrameOffset")

        Canvas(Modifier.fillMaxSize()) {
            val widthPx = frameWidth.toPx()
            val heightPx = frameHeight.toPx()
            val left = (size.width - widthPx) / 2f
            val top = (size.height - heightPx) / 2f + frameOffset.toPx()
            val corner = 20.dp.toPx()
            val length = if (isBarcodeMode) 34.dp.toPx() else 32.dp.toPx()
            val path = Path().apply {
                moveTo(left, top + length); lineTo(left, top + corner); quadraticBezierTo(left, top, left + corner, top); lineTo(left + length, top)
                moveTo(left + widthPx - length, top); lineTo(left + widthPx - corner, top); quadraticBezierTo(left + widthPx, top, left + widthPx, top + corner); lineTo(left + widthPx, top + length)
                moveTo(left + widthPx, top + heightPx - length); lineTo(left + widthPx, top + heightPx - corner); quadraticBezierTo(left + widthPx, top + heightPx, left + widthPx - corner, top + heightPx); lineTo(left + widthPx - length, top + heightPx)
                moveTo(left + length, top + heightPx); lineTo(left + corner, top + heightPx); quadraticBezierTo(left, top + heightPx, left, top + heightPx - corner); lineTo(left, top + heightPx - length)
            }
            // Four independent, rounded SmartScan brackets: no rectangle, glow, shadow, or gradient.
            drawPath(path, PrimaryBlue, style = Stroke(4.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round))

            if (laserAlpha > 0.01f) {
                val isActive = keepActiveLine
                // The idle guide stays exactly in the centre of the scanner target and only
                // breathes in opacity; it never moves until a valid code candidate is visible.
                val idleGuideY = top + heightPx / 2f
                val laserY = if (isActive || isDetected) {
                    top + scanProgress.value * heightPx
                } else {
                    idleGuideY
                }
                val guideColor = when {
                    isDetected || showSuccessLine -> SuccessGreen
                    isActive -> Color(0xFFFFB020) // warm amber while actively reading
                    else -> Color(0xFFFF4D4F) // calm red idle guide
                }
                // Keep the idle red guide unchanged; give the active amber scanner line a stronger glow.
                val glowHeight = if (isActive) 30.dp.toPx() else 18.dp.toPx()
                val lineInset = widthPx * 0.055f
                drawRect(
                    brush = Brush.verticalGradient(
                        listOf(guideColor.copy(alpha = 0f), guideColor.copy(alpha = (if (isActive) 0.38f else 0.20f) * laserAlpha), guideColor.copy(alpha = 0f)),
                        startY = laserY - glowHeight / 2f,
                        endY = laserY + glowHeight / 2f
                    ),
                    topLeft = Offset(left + lineInset, laserY - glowHeight / 2f),
                    size = Size(widthPx - (lineInset * 2f), glowHeight)
                )
                drawLine(
                    color = guideColor.copy(alpha = laserAlpha),
                    start = Offset(left + lineInset, laserY),
                    end = Offset(left + widthPx - lineInset, laserY),
                    strokeWidth = if (isActive) 2.5.dp.toPx() else 1.dp.toPx(),
                    cap = StrokeCap.Round
                )
            }
        }
        if (scannerMode == ScannerMode.WIFI) Icon(Icons.Default.Wifi, null, tint = PrimaryBlue.copy(alpha = 0.72f), modifier = Modifier.graphicsLayer { translationY = frameOffset.toPx() })
    }
}
