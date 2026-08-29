package com.mtalha.smartscanner.domain.usecase

import com.mtalha.smartscanner.domain.model.GalleryScanResponse
import com.mtalha.smartscanner.domain.repository.GalleryScannerRepository
import javax.inject.Inject

class ScanGalleryImageUseCase @Inject constructor(
    private val repository: GalleryScannerRepository
) {
    suspend operator fun invoke(uriString: String): GalleryScanResponse {
        return repository.scanImageFromUri(uriString)
    }
}
