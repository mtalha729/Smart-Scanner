package com.mtalha.smartscanner.domain.model

/**
 * Status values for the Scanner Status Capsule.
 * Strictly adheres to Master Project Specification and Sprint 6 intelligence guidance.
 */
enum class ScannerStatus(val label: String) {
    PERMISSION_REQUIRED("Permission Required"),
    READY_TO_SCAN("Ready to Scan"),
    SCANNING("Scanning..."),
    MOVE_CLOSER("Move Closer"),
    HOLD_STEADY("Hold Steady"),
    LOW_LIGHT("Low Light • Turn On Flash"),
    DETECTED("Detected"),
    ERROR("Error"),
    LOADING("Loading")
}
