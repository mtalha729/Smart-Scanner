package com.mtalha.smartscanner.domain.usecase

import android.graphics.Bitmap
import com.mtalha.smartscanner.domain.repository.QrGeneratorRepository
import javax.inject.Inject

class GenerateQrCodeUseCase @Inject constructor(
    private val repository: QrGeneratorRepository
) {
    suspend operator fun invoke(payload: String, sizePx: Int = 1024): Bitmap? {
        if (payload.isBlank()) return null
        return repository.generateQrBitmap(payload, sizePx)
    }
}
