package com.mtalha.smartscanner.domain.model

/**
 * Sealed class defining exact error conditions for the Scanner Engine.
 */
sealed class ScannerError(val message: String) {
    data object CameraUnavailable : ScannerError("Camera is currently unavailable.")
    data object MlKitInitFailure : ScannerError("Scanner engine failed to initialize.")
    data object UnsupportedBarcode : ScannerError("Unsupported barcode format detected.")
    data object EmptyResult : ScannerError("Scanned code contains no readable data.")
    data class InvalidData(val reason: String = "The scanned barcode data is invalid or corrupted.") : ScannerError(reason)
}
