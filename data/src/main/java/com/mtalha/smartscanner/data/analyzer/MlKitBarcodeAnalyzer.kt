package com.mtalha.smartscanner.data.analyzer

import android.annotation.SuppressLint
import androidx.camera.core.ImageAnalysis
import androidx.camera.core.ImageProxy
import com.google.mlkit.vision.barcode.BarcodeScanner
import com.google.mlkit.vision.barcode.BarcodeScannerOptions
import com.google.mlkit.vision.barcode.BarcodeScanning
import com.google.mlkit.vision.barcode.common.Barcode
import com.google.mlkit.vision.common.InputImage
import com.mtalha.smartscanner.core.common.Constants
import com.mtalha.smartscanner.domain.model.ScanResult
import com.mtalha.smartscanner.domain.model.ScannerError
import com.mtalha.smartscanner.domain.model.ScannerMode
import com.mtalha.smartscanner.domain.model.ScannerStatus
import java.util.concurrent.atomic.AtomicBoolean
import java.util.concurrent.atomic.AtomicLong
import javax.inject.Inject

/**
 * Universal High-Speed ML Kit Barcode Analyzer.
 * Uses `Barcode.FORMAT_ALL_FORMATS` (or all 13 specific format flags) across ALL modes
 * so pointing the live camera at any barcode, QR code, WiFi payload, or data matrix
 * on physical hardware guarantees instantaneous recognition without format mismatch drops.
 */
class MlKitBarcodeAnalyzer @Inject constructor() : ImageAnalysis.Analyzer {

    var activeMode: () -> ScannerMode = { ScannerMode.QR }
    var isPaused: () -> Boolean = { false }
    var onBarcodeDetected: (ScanResult) -> Unit = {}
    var onScanError: (ScannerError) -> Unit = {}
    var onScanGuidance: (ScannerStatus) -> Unit = {}
    var onAutoZoomTrigger: (Float) -> Unit = {}
    var onCodeCandidateVisible: (Boolean) -> Unit = {}

    private val isProcessing = AtomicBoolean(false)
    private val isCandidateVisible = AtomicBoolean(false)
    private val frameCounter = AtomicLong(0)

    // Universal scanner detecting all standard 1D/2D formats instantaneously
    private val universalScanner: BarcodeScanner by lazy {
        val options = BarcodeScannerOptions.Builder()
            .setBarcodeFormats(
                Barcode.FORMAT_QR_CODE,
                Barcode.FORMAT_CODE_128,
                Barcode.FORMAT_CODE_39,
                Barcode.FORMAT_CODE_93,
                Barcode.FORMAT_CODABAR,
                Barcode.FORMAT_EAN_13,
                Barcode.FORMAT_EAN_8,
                Barcode.FORMAT_ITF,
                Barcode.FORMAT_UPC_A,
                Barcode.FORMAT_UPC_E,
                Barcode.FORMAT_PDF417,
                Barcode.FORMAT_AZTEC,
                Barcode.FORMAT_DATA_MATRIX
            )
            // Emits visual candidates before their payload is fully decoded, allowing the UI
            // to react without changing the barcode decoding path.
            .enableAllPotentialBarcodes()
            .build()
        BarcodeScanning.getClient(options)
    }

    @SuppressLint("UnsafeOptInUsageError")
    override fun analyze(imageProxy: ImageProxy) {
        val mediaImage = imageProxy.image
        if (mediaImage == null || isPaused() || !isProcessing.compareAndSet(false, true)) {
            imageProxy.close()
            return
        }

        val count = frameCounter.incrementAndGet()
        // Check Y-plane luminance every 12 frames to prompt low light guidance
        if (count % Constants.LOW_LIGHT_SAMPLE_FRAME_INTERVAL == 0L && mediaImage.planes.isNotEmpty()) {
            val buffer = mediaImage.planes[0].buffer
            val remaining = buffer.remaining()
            if (remaining > 100) {
                var sum = 0L
                val sampleCount = minOf(remaining, 100)
                val step = remaining / sampleCount
                for (i in 0 until sampleCount) {
                    sum += (buffer.get(i * step).toInt() and 0xFF)
                }
                val averageLuminance = sum / sampleCount
                if (averageLuminance < Constants.LOW_LIGHT_LUMINANCE_THRESHOLD) {
                    onScanGuidance(ScannerStatus.LOW_LIGHT)
                }
            }
        }

        val mode = activeMode()

        try {
            val inputImage = InputImage.fromMediaImage(mediaImage, imageProxy.imageInfo.rotationDegrees)
            universalScanner.process(inputImage)
                .addOnSuccessListener { barcodes: List<Barcode> ->
                    if (!isPaused()) {
                        updateCandidateVisibility(
                            barcodes.any { barcode -> isInsideScannerTarget(barcode, imageProxy.width, imageProxy.height) }
                        )
                        if (barcodes.isNotEmpty()) {
                            // Prioritize mode filter if multiple items appear, but always match any valid code seen
                            val targetBarcode: Barcode? = barcodes.firstOrNull { barcode: Barcode ->
                                if (mode == ScannerMode.WIFI) {
                                    barcode.valueType == Barcode.TYPE_WIFI || (barcode.rawValue?.startsWith("WIFI:", true) == true)
                                } else if (mode == ScannerMode.QR) {
                                    barcode.format == Barcode.FORMAT_QR_CODE || barcode.format == Barcode.FORMAT_DATA_MATRIX || barcode.format == Barcode.FORMAT_AZTEC
                                } else {
                                    barcode.format != Barcode.FORMAT_QR_CODE
                                }
                            } ?: barcodes.firstOrNull { barcode: Barcode -> !barcode.rawValue.isNullOrBlank() }

                            if (targetBarcode != null) {
                                val box = targetBarcode.boundingBox
                                if (box != null && imageProxy.width > 0) {
                                    val widthRatio = box.width().toFloat() / imageProxy.width.toFloat()
                                    if (widthRatio < Constants.TARGET_BOUNDING_BOX_WIDTH_RATIO) {
                                        onScanGuidance(ScannerStatus.MOVE_CLOSER)
                                        onAutoZoomTrigger(Constants.TARGET_AUTO_ZOOM_RATIO)
                                    } else {
                                        onScanGuidance(ScannerStatus.HOLD_STEADY)
                                    }
                                }

                                try {
                                    val result = MlKitResultParser.parse(targetBarcode)
                                    if (result.rawValue.isNotEmpty()) {
                                        onBarcodeDetected(result)
                                    } else {
                                        onScanError(ScannerError.EmptyResult)
                                    }
                                } catch (e: Exception) {
                                    onScanError(ScannerError.InvalidData("Corrupted barcode payload"))
                                }
                            } else {
                                onScanGuidance(ScannerStatus.MOVE_CLOSER)
                            }
                        } else {
                            if (count % Constants.LOW_LIGHT_SAMPLE_FRAME_INTERVAL != 0L) {
                                onScanGuidance(ScannerStatus.READY_TO_SCAN)
                            }
                        }
                    }
                }
                .addOnFailureListener {
                    onScanError(ScannerError.MlKitInitFailure)
                }
                .addOnCompleteListener {
                    imageProxy.close()
                    isProcessing.set(false)
                }
        } catch (e: Exception) {
            imageProxy.close()
            isProcessing.set(false)
            onScanError(ScannerError.CameraUnavailable)
        }
    }

    /**
     * Candidate detection is deliberately inexpensive: ML Kit has already located the code, and
     * this only tests whether its centre lies in the central scan target. It does not decode data.
     */
    private fun isInsideScannerTarget(barcode: Barcode, imageWidth: Int, imageHeight: Int): Boolean {
        val bounds = barcode.boundingBox ?: return false
        if (imageWidth <= 0 || imageHeight <= 0) return false
        val centerX = bounds.centerX().toFloat() / imageWidth
        val centerY = bounds.centerY().toFloat() / imageHeight
        return centerX in 0.15f..0.85f && centerY in 0.18f..0.82f
    }

    private fun updateCandidateVisibility(visible: Boolean) {
        if (isCandidateVisible.getAndSet(visible) != visible) {
            onCodeCandidateVisible(visible)
        }
    }
}
