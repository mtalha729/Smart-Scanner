package com.mtalha.smartscanner.domain.model

/**
 * Pure Clean Architecture Domain Enum for active scanning modes (`QR`, `Barcode`, `WiFi`).
 */
enum class ScannerMode(val title: String) {
    QR("QR"),
    BARCODE("Barcode"),
    WIFI("WiFi")
}
