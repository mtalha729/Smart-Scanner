package com.mtalha.smartscanner.domain.repository

import com.mtalha.smartscanner.domain.model.ScannerState
import com.mtalha.smartscanner.domain.model.ScannerStatus
import kotlinx.coroutines.flow.StateFlow

/**
 * Clean Architecture Domain Repository contract for managing scanner states and status.
 */
interface ScannerRepository {
    val scannerState: StateFlow<ScannerState>
    val scannerStatus: StateFlow<ScannerStatus>
    
    fun updateStatus(status: ScannerStatus)
    fun updateState(state: ScannerState)
}
