package com.mtalha.smartscanner.domain.usecase

import com.mtalha.smartscanner.domain.repository.HistoryRepository
import javax.inject.Inject

class ManageHistoryUseCase @Inject constructor(
    private val repository: HistoryRepository
) {
    suspend fun toggleFavorite(id: String, isFavorite: Boolean) {
        repository.toggleFavorite(id, isFavorite)
    }

    suspend fun deleteScan(id: String) {
        repository.deleteScan(id)
    }

    suspend fun deleteScans(ids: List<String>) {
        if (ids.isNotEmpty()) {
            repository.deleteScans(ids)
        }
    }

    suspend fun clearAll() {
        repository.clearHistory()
    }
}
