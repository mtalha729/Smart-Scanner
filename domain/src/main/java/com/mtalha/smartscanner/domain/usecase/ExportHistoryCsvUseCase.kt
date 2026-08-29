package com.mtalha.smartscanner.domain.usecase

import android.net.Uri
import com.mtalha.smartscanner.domain.repository.HistoryRepository
import javax.inject.Inject

class ExportHistoryCsvUseCase @Inject constructor(
    private val repository: HistoryRepository
) {
    suspend operator fun invoke(): Uri? {
        return repository.exportHistoryToCsv()
    }
}
