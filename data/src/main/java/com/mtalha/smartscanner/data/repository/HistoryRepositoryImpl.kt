package com.mtalha.smartscanner.data.repository

import android.content.Context
import android.net.Uri
import androidx.core.content.FileProvider
import com.mtalha.smartscanner.core.database.dao.ScanDao
import com.mtalha.smartscanner.core.database.entity.ScanEntity
import com.mtalha.smartscanner.domain.model.BarcodeContentType
import com.mtalha.smartscanner.domain.model.BarcodeFormatType
import com.mtalha.smartscanner.domain.model.ScanHistoryItem
import com.mtalha.smartscanner.domain.model.ScanResult
import com.mtalha.smartscanner.domain.repository.HistoryRepository
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream
import java.io.PrintWriter
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class HistoryRepositoryImpl @Inject constructor(
    private val scanDao: ScanDao,
    @ApplicationContext private val context: Context
) : HistoryRepository {

    override fun getHistory(
        searchQuery: String,
        filterType: String,
        onlyFavorites: Boolean
    ): Flow<List<ScanHistoryItem>> {
        val targetContentType = if (filterType == "ALL" || filterType == "FAVORITES") "ALL" else filterType
        return scanDao.getFilteredScans(
            query = searchQuery,
            contentType = targetContentType,
            onlyFavorites = onlyFavorites
        ).map { entities ->
            entities.map { entity ->
                mapEntityToHistoryItem(entity)
            }
        }
    }

    override suspend fun saveScanResult(result: ScanResult, source: String) {
        val entity = ScanEntity(
            id = result.id,
            rawValue = result.rawValue,
            displayValue = result.displayValue,
            format = result.format.name,
            contentType = result.contentType.name,
            timestamp = result.timestamp,
            isFavorite = false,
            scanSource = source
        )
        scanDao.insertScan(entity)
    }

    override suspend fun toggleFavorite(id: String, isFavorite: Boolean) {
        scanDao.updateFavoriteStatus(id, isFavorite)
    }

    override suspend fun deleteScan(id: String) {
        scanDao.deleteScansByIds(listOf(id))
    }

    override suspend fun deleteScans(ids: List<String>) {
        scanDao.deleteScansByIds(ids)
    }

    override suspend fun clearHistory() {
        scanDao.clearAllHistory()
    }

    override suspend fun exportHistoryToCsv(): Uri? = withContext(Dispatchers.IO) {
        try {
            val entities = scanDao.getAllScans().first()
            if (entities.isEmpty()) return@withContext null

            val exportDir = File(context.cacheDir, "exports")
            if (!exportDir.exists()) {
                exportDir.mkdirs()
            } else {
                val now = System.currentTimeMillis()
                exportDir.listFiles()?.forEach { file ->
                    if (now - file.lastModified() > 86400000L) {
                        file.delete()
                    }
                }
            }

            val csvFile = File(exportDir, "SmartScanner_History_${System.currentTimeMillis()}.csv")
            val dateFormat = SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault())

            FileOutputStream(csvFile).use { fos ->
                PrintWriter(fos).use { writer ->
                    writer.println("ID,Timestamp,Date,ContentType,Format,RawValue,DisplayValue,ScanSource,IsFavorite")
                    for (entity in entities) {
                        val dateStr = dateFormat.format(Date(entity.timestamp))
                        val cleanRaw = entity.rawValue.replace("\"", "\"\"").replace("\n", " ")
                        val cleanDisplay = entity.displayValue.replace("\"", "\"\"").replace("\n", " ")
                        writer.println("\"${entity.id}\",\"${entity.timestamp}\",\"$dateStr\",\"${entity.contentType}\",\"${entity.format}\",\"$cleanRaw\",\"$cleanDisplay\",\"${entity.scanSource}\",\"${entity.isFavorite}\"")
                    }
                }
            }

            try {
                FileProvider.getUriForFile(context, "${context.packageName}.provider", csvFile)
            } catch (e: Exception) {
                Uri.fromFile(csvFile)
            }
        } catch (e: Exception) {
            null
        }
    }

    private fun mapEntityToHistoryItem(entity: ScanEntity): ScanHistoryItem {
        val format = try {
            BarcodeFormatType.valueOf(entity.format)
        } catch (e: Exception) {
            BarcodeFormatType.UNKNOWN
        }
        val contentType = try {
            BarcodeContentType.valueOf(entity.contentType)
        } catch (e: Exception) {
            BarcodeContentType.TEXT
        }

        val scanResult = ScanResult(
            id = entity.id,
            timestamp = entity.timestamp,
            rawValue = entity.rawValue,
            displayValue = entity.displayValue,
            format = format,
            contentType = contentType
        )

        return ScanHistoryItem(
            id = entity.id,
            result = scanResult,
            isFavorite = entity.isFavorite,
            scanSource = entity.scanSource
        )
    }
}
