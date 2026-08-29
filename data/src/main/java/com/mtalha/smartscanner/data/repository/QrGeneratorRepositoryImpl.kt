package com.mtalha.smartscanner.data.repository

import android.content.ContentValues
import android.content.Context
import android.graphics.Bitmap
import android.graphics.Color
import android.net.Uri
import android.os.Build
import android.os.Environment
import android.provider.MediaStore
import androidx.core.content.FileProvider
import com.google.zxing.BarcodeFormat
import com.google.zxing.EncodeHintType
import com.google.zxing.MultiFormatWriter
import com.google.zxing.qrcode.decoder.ErrorCorrectionLevel
import com.mtalha.smartscanner.domain.model.BarcodeGeneratorType
import com.mtalha.smartscanner.domain.repository.QrGeneratorRepository
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class QrGeneratorRepositoryImpl @Inject constructor(
    @ApplicationContext private val context: Context
) : QrGeneratorRepository {

    override suspend fun generateQrBitmap(payload: String, sizePx: Int): Bitmap? = withContext(Dispatchers.Default) {
        try {
            val hints = mapOf(
                EncodeHintType.ERROR_CORRECTION to ErrorCorrectionLevel.M,
                EncodeHintType.MARGIN to 2,
                EncodeHintType.CHARACTER_SET to "UTF-8"
            )

            val bitMatrix = MultiFormatWriter().encode(
                payload,
                BarcodeFormat.QR_CODE,
                sizePx,
                sizePx,
                hints
            )

            val width = bitMatrix.width
            val height = bitMatrix.height
            val pixels = IntArray(width * height)

            for (y in 0 until height) {
                val offset = y * width
                for (x in 0 until width) {
                    pixels[offset + x] = if (bitMatrix[x, y]) Color.BLACK else Color.WHITE
                }
            }

            Bitmap.createBitmap(pixels, width, height, Bitmap.Config.ARGB_8888)
        } catch (e: Exception) {
            null
        }
    }

    override suspend fun generateBarcodeBitmap(payload: String, format: BarcodeGeneratorType): Bitmap? =
        withContext(Dispatchers.Default) {
            try {
                // Map our domain enum → ZXing BarcodeFormat
                val zxingFormat = when (format) {
                    BarcodeGeneratorType.CODE_128 -> BarcodeFormat.CODE_128
                    BarcodeGeneratorType.EAN_13   -> BarcodeFormat.EAN_13
                    BarcodeGeneratorType.EAN_8    -> BarcodeFormat.EAN_8
                    BarcodeGeneratorType.UPC_A    -> BarcodeFormat.UPC_A
                    BarcodeGeneratorType.CODE_39  -> BarcodeFormat.CODE_39
                    BarcodeGeneratorType.ITF      -> BarcodeFormat.ITF
                }

                // Barcodes are landscape: width >> height
                val width  = 900
                val height = 300

                val hints = mapOf(
                    EncodeHintType.MARGIN to 2,
                    EncodeHintType.CHARACTER_SET to "UTF-8"
                )

                val bitMatrix = MultiFormatWriter().encode(
                    payload, zxingFormat, width, height, hints
                )

                val pixels = IntArray(width * height)
                for (y in 0 until height) {
                    val offset = y * width
                    for (x in 0 until width) {
                        pixels[offset + x] = if (bitMatrix[x, y]) Color.BLACK else Color.WHITE
                    }
                }
                Bitmap.createBitmap(pixels, width, height, Bitmap.Config.ARGB_8888)
            } catch (e: Exception) {
                null
            }
        }

    override suspend fun saveQrImageToDevice(bitmap: Bitmap, filename: String): Boolean = withContext(Dispatchers.IO) {
        try {
            val resolver = context.contentResolver
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                val contentValues = ContentValues().apply {
                    put(MediaStore.MediaColumns.DISPLAY_NAME, filename)
                    put(MediaStore.MediaColumns.MIME_TYPE, "image/png")
                    put(MediaStore.MediaColumns.RELATIVE_PATH, Environment.DIRECTORY_PICTURES + "/SmartScanner")
                    put(MediaStore.MediaColumns.IS_PENDING, 1)
                }

                val uri = resolver.insert(MediaStore.Images.Media.EXTERNAL_CONTENT_URI, contentValues)
                    ?: return@withContext false

                resolver.openOutputStream(uri)?.use { stream ->
                    if (!bitmap.compress(Bitmap.CompressFormat.PNG, 100, stream)) {
                        return@withContext false
                    }
                }

                contentValues.clear()
                contentValues.put(MediaStore.MediaColumns.IS_PENDING, 0)
                resolver.update(uri, contentValues, null, null)
                true
            } else {
                // Android 9 (API 28) and below — classic external storage path.
                // WRITE_EXTERNAL_STORAGE runtime permission is requested in the UI layer
                // before this is called, so by the time we reach here it's granted.
                @Suppress("DEPRECATION")
                val picturesDir = Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_PICTURES)
                    ?: return@withContext false
                val appDir = File(picturesDir, "SmartScanner")
                if (!appDir.exists()) {
                    val created = appDir.mkdirs()
                    if (!created && !appDir.isDirectory) return@withContext false
                }
                val file = File(appDir, filename)
                FileOutputStream(file).use { stream ->
                    if (!bitmap.compress(Bitmap.CompressFormat.PNG, 100, stream)) {
                        file.delete()
                        return@withContext false
                    }
                    stream.flush()
                }
                // Notify MediaStore so the image appears in Gallery immediately
                try {
                    val values = ContentValues().apply {
                        put(MediaStore.MediaColumns.DATA, file.absolutePath)
                        put(MediaStore.MediaColumns.MIME_TYPE, "image/png")
                        put(MediaStore.MediaColumns.DISPLAY_NAME, filename)
                    }
                    context.contentResolver.insert(MediaStore.Images.Media.EXTERNAL_CONTENT_URI, values)
                } catch (_: Exception) { /* non-fatal — file is still saved */ }
                true
            }
        } catch (e: Exception) {
            false
        }
    }

    override suspend fun shareQrImage(bitmap: Bitmap, filename: String): Uri? = withContext(Dispatchers.IO) {
        try {
            val shareDir = File(context.cacheDir, "qr_shares")
            if (!shareDir.exists()) {
                shareDir.mkdirs()
            } else {
                // Purge stale temporary QR share files older than 24 hours (`storage cleanliness`)
                val now = System.currentTimeMillis()
                shareDir.listFiles()?.forEach { file ->
                    if (now - file.lastModified() > 86400000L) {
                        file.delete()
                    }
                }
            }

            val shareFile = File(shareDir, filename)
            FileOutputStream(shareFile).use { stream ->
                bitmap.compress(Bitmap.CompressFormat.PNG, 100, stream)
            }
            try {
                FileProvider.getUriForFile(context, "${context.packageName}.provider", shareFile)
            } catch (e: Exception) {
                Uri.fromFile(shareFile)
            }
        } catch (e: Exception) {
            null
        }
    }
}
