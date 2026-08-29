package com.mtalha.smartscanner.domain.model

/**
 * Clean Architecture Domain Model for a Scan History record.
 * Wraps the full ScanResult together with persistence properties (`isFavorite`, `scanSource`).
 */
data class ScanHistoryItem(
    val id: String,
    val result: ScanResult,
    val isFavorite: Boolean = false,
    val scanSource: String = "CAMERA"
)
