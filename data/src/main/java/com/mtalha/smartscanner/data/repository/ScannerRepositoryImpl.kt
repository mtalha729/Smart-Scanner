package com.mtalha.smartscanner.data.repository

import com.mtalha.smartscanner.domain.model.ScannerState
import com.mtalha.smartscanner.domain.model.ScannerStatus
import com.mtalha.smartscanner.domain.repository.ScannerRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Singleton repository implementation handling live scanning states and capsule status across the app.
 */
@Singleton
class ScannerRepositoryImpl @Inject constructor() : ScannerRepository {

    private val _scannerState = MutableStateFlow<ScannerState>(ScannerState.PermissionRequired)
    override val scannerState: StateFlow<ScannerState> = _scannerState.asStateFlow()

    private val _scannerStatus = MutableStateFlow<ScannerStatus>(ScannerStatus.PERMISSION_REQUIRED)
    override val scannerStatus: StateFlow<ScannerStatus> = _scannerStatus.asStateFlow()

    override fun updateStatus(status: ScannerStatus) {
        _scannerStatus.value = status
    }

    override fun updateState(state: ScannerState) {
        _scannerState.value = state
        when (state) {
            is ScannerState.PermissionRequired -> _scannerStatus.value = ScannerStatus.PERMISSION_REQUIRED
            is ScannerState.Ready -> _scannerStatus.value = ScannerStatus.READY_TO_SCAN
            is ScannerState.Scanning -> _scannerStatus.value = ScannerStatus.SCANNING
            is ScannerState.Detected -> _scannerStatus.value = ScannerStatus.DETECTED
            is ScannerState.Error -> _scannerStatus.value = ScannerStatus.ERROR
            is ScannerState.Loading -> _scannerStatus.value = ScannerStatus.LOADING
        }
    }
}
