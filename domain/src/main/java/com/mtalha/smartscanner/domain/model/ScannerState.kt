package com.mtalha.smartscanner.domain.model

/**
 * Domain representation of the active scanning engine state.
 */
sealed class ScannerState {
    data object PermissionRequired : ScannerState()
    data object Ready : ScannerState()
    data object Scanning : ScannerState()
    data class Detected(val rawValue: String, val format: String) : ScannerState()
    data class Error(val message: String) : ScannerState()
    data object Loading : ScannerState()
}
