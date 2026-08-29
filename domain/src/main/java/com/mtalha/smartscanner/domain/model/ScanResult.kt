package com.mtalha.smartscanner.domain.model

/**
 * Pure Clean Architecture Domain Model for QR & Barcode scan results.
 * Contains rich type classifications, formatted display strings, validation states,
 * and typed metadata to power production-ready Smart Actions.
 */
data class ScanResult(
    val id: String = java.util.UUID.randomUUID().toString(),
    val timestamp: Long = System.currentTimeMillis(),
    val rawValue: String,
    val displayValue: String,
    val format: BarcodeFormatType,
    val contentType: BarcodeContentType,
    val wifiInfo: WifiInfo? = null,
    val contactInfo: ContactInfo? = null,
    val urlInfo: UrlInfo? = null,
    val emailInfo: EmailInfo? = null,
    val phoneInfo: PhoneInfo? = null,
    val smsInfo: SmsInfo? = null,
    val geoPoint: GeoPoint? = null,
    val calendarInfo: CalendarEventInfo? = null,
    val errorMessage: String? = null
) {
    fun isValid(): Boolean = errorMessage == null && rawValue.isNotBlank() && contentType != BarcodeContentType.UNSUPPORTED
}

enum class BarcodeFormatType(val label: String) {
    QR_CODE("QR Code"),
    CODE_128("Code 128"),
    CODE_39("Code 39"),
    CODE_93("Code 93"),
    CODABAR("Codabar"),
    EAN_13("EAN-13"),
    EAN_8("EAN-8"),
    ITF("ITF"),
    UPC_A("UPC-A"),
    UPC_E("UPC-E"),
    PDF417("PDF417"),
    AZTEC("Aztec"),
    DATA_MATRIX("Data Matrix"),
    UNKNOWN("Barcode")
}

enum class BarcodeContentType(val label: String, val iconBadge: String) {
    URL("Website Link", "🌐"),
    WIFI("WiFi Network", "📶"),
    CONTACT_INFO("Contact Card", "👤"),
    EMAIL("Email Address", "📧"),
    PHONE("Phone Number", "📞"),
    SMS("SMS Message", "💬"),
    GEO_LOCATION("Location Coordinates", "📍"),
    CALENDAR_EVENT("Calendar Event", "📅"),
    PRODUCT("Product Barcode", "🏷️"),
    TEXT("Plain Text", "📄"),
    UNSUPPORTED("Unsupported Content", "⚠️")
}

data class WifiInfo(
    val ssid: String,
    val password: String,
    val encryptionType: String // WPA, WEP, OPEN
)

data class ContactInfo(
    val name: String,
    val organization: String,
    val title: String,
    val phone: String,
    val email: String
)

data class UrlInfo(
    val title: String,
    val url: String
)

data class EmailInfo(
    val address: String,
    val subject: String,
    val body: String
)

data class PhoneInfo(
    val number: String
)

data class SmsInfo(
    val phoneNumber: String,
    val message: String
)

data class GeoPoint(
    val latitude: Double,
    val longitude: Double
)

data class CalendarEventInfo(
    val summary: String,
    val description: String,
    val location: String,
    val startTimestamp: Long,
    val endTimestamp: Long
)
