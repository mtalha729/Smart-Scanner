package com.mtalha.smartscanner.domain.usecase

import com.mtalha.smartscanner.domain.model.ScanResult
import com.mtalha.smartscanner.domain.repository.HistoryRepository
import javax.inject.Inject

class SaveScanResultUseCase @Inject constructor(
    private val repository: HistoryRepository
) {
    suspend operator fun invoke(result: ScanResult, source: String = "CAMERA") {
        if (result.isValid()) {
            repository.saveScanResult(result, source)
        }
    }
}
