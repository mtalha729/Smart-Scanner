package com.mtalha.smartscanner.domain.model

/**
 * Pure Clean Architecture response state when scanning static images from the device gallery.
 */
sealed class GalleryScanResponse {
    data class Success(val results: List<ScanResult>) : GalleryScanResponse()
    data object NoCodeFound : GalleryScanResponse()
    data object CorruptedImage : GalleryScanResponse()
    data object UnsupportedImage : GalleryScanResponse()
    data class Error(val message: String) : GalleryScanResponse()
}
