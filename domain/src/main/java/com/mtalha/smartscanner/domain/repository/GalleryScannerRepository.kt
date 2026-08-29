package com.mtalha.smartscanner.domain.repository

import com.mtalha.smartscanner.domain.model.GalleryScanResponse

/**
 * Clean Architecture repository contract for scanning static gallery images.
 */
interface GalleryScannerRepository {
    suspend fun scanImageFromUri(uriString: String): GalleryScanResponse
}
