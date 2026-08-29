package com.mtalha.smartscanner.domain.usecase

import com.mtalha.smartscanner.domain.model.ScanHistoryItem
import com.mtalha.smartscanner.domain.repository.HistoryRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class GetHistoryUseCase @Inject constructor(
    private val repository: HistoryRepository
) {
    operator fun invoke(
        searchQuery: String = "",
        filterType: String = "ALL",
        onlyFavorites: Boolean = false
    ): Flow<List<ScanHistoryItem>> {
        return repository.getHistory(searchQuery.trim(), filterType, onlyFavorites)
    }
}
