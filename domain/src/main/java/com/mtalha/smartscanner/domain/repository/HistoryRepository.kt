package com.mtalha.smartscanner.domain.repository

import android.net.Uri
import com.mtalha.smartscanner.domain.model.ScanHistoryItem
import com.mtalha.smartscanner.domain.model.ScanResult
import kotlinx.coroutines.flow.Flow

/**
 * Clean Architecture repository contract for local scan history persistence and CSV exporting.
 */
interface HistoryRepository {
    fun getHistory(searchQuery: String, filterType: String, onlyFavorites: Boolean): Flow<List<ScanHistoryItem>>
    suspend fun saveScanResult(result: ScanResult, source: String = "CAMERA")
    suspend fun toggleFavorite(id: String, isFavorite: Boolean)
    suspend fun deleteScan(id: String)
    suspend fun deleteScans(ids: List<String>)
    suspend fun clearHistory()
    suspend fun exportHistoryToCsv(): Uri?
}
