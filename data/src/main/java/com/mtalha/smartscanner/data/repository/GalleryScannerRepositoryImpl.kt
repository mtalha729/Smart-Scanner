package com.mtalha.smartscanner.data.repository

import android.content.Context
import android.graphics.BitmapFactory
import android.net.Uri
import android.util.Log
import com.google.mlkit.vision.barcode.BarcodeScannerOptions
import com.google.mlkit.vision.barcode.BarcodeScanning
import com.google.mlkit.vision.barcode.common.Barcode
import com.google.mlkit.vision.common.InputImage
import com.mtalha.smartscanner.data.analyzer.MlKitResultParser
import com.mtalha.smartscanner.domain.model.GalleryScanResponse
import com.mtalha.smartscanner.domain.repository.GalleryScannerRepository
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.withContext
import javax.inject.Inject
import javax.inject.Singleton
import kotlin.coroutines.resume

@Singleton
class GalleryScannerRepositoryImpl @Inject constructor(
    @ApplicationContext private val context: Context
) : GalleryScannerRepository {

    private val scannerOptions = BarcodeScannerOptions.Builder()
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
        .build()

    private val scanner = BarcodeScanning.getClient(scannerOptions)

    override suspend fun scanImageFromUri(uriString: String): GalleryScanResponse = withContext(Dispatchers.IO) {
        val uri = Uri.parse(uriString)
        val resolver = context.contentResolver

        val boundsOptions = BitmapFactory.Options().apply {
            inJustDecodeBounds = true
        }
        try {
            resolver.openInputStream(uri)?.use { stream ->
                BitmapFactory.decodeStream(stream, null, boundsOptions)
            }
        } catch (e: Exception) {
            return@withContext GalleryScanResponse.CorruptedImage
        }

        if (boundsOptions.outWidth <= 0 || boundsOptions.outHeight <= 0) {
            return@withContext GalleryScanResponse.CorruptedImage
        }

        var sampleSize = 1
        val maxDimension = 2048
        while (boundsOptions.outWidth / sampleSize > maxDimension || boundsOptions.outHeight / sampleSize > maxDimension) {
            sampleSize *= 2
        }

        val decodeOptions = BitmapFactory.Options().apply {
            inSampleSize = sampleSize
            inPreferredConfig = android.graphics.Bitmap.Config.ARGB_8888
        }

        val bitmap = try {
            resolver.openInputStream(uri)?.use { stream ->
                BitmapFactory.decodeStream(stream, null, decodeOptions)
            }
        } catch (e: Exception) {
            Log.e("GalleryScannerRepo", "Bitmap decoding error", e)
            null
        }

        if (bitmap == null) {
            return@withContext GalleryScanResponse.CorruptedImage
        }

        try {
            val inputImage = InputImage.fromBitmap(bitmap, 0)
            val barcodes: List<Barcode> = suspendCancellableCoroutine { continuation ->
                scanner.process(inputImage)
                    .addOnSuccessListener { list: List<Barcode> ->
                        if (continuation.isActive) {
                            continuation.resume(list)
                        }
                    }
                    .addOnFailureListener {
                        if (continuation.isActive) {
                            continuation.resume(emptyList<Barcode>())
                        }
                    }
            }

            if (barcodes.isEmpty()) {
                return@withContext GalleryScanResponse.NoCodeFound
            }

            val validResults = barcodes.map { barcode: Barcode -> MlKitResultParser.parse(barcode) }
                .filter { it.rawValue.isNotBlank() }

            if (validResults.isEmpty()) {
                GalleryScanResponse.NoCodeFound
            } else {
                GalleryScanResponse.Success(validResults)
            }
        } catch (e: Exception) {
            Log.e("GalleryScannerRepo", "ML Kit processing error", e)
            GalleryScanResponse.Error("Error processing image: ${e.message}")
        } finally {
            if (!bitmap.isRecycled) {
                bitmap.recycle()
            }
        }
    }
}
