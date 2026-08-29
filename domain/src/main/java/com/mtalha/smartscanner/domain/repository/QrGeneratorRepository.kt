package com.mtalha.smartscanner.domain.repository

import android.graphics.Bitmap
import android.net.Uri
import com.mtalha.smartscanner.domain.model.BarcodeGeneratorType

/**
 * Clean Architecture repository contract for generating and exporting QR/Barcode images.
 */
interface QrGeneratorRepository {
    suspend fun generateQrBitmap(payload: String, sizePx: Int = 1024): Bitmap?
    suspend fun generateBarcodeBitmap(payload: String, format: BarcodeGeneratorType): Bitmap?
    suspend fun saveQrImageToDevice(bitmap: Bitmap, filename: String): Boolean
    suspend fun shareQrImage(bitmap: Bitmap, filename: String): Uri?
}
