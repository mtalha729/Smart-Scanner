package com.mtalha.smartscanner.data.analyzer

import android.util.Patterns
import com.google.mlkit.vision.barcode.common.Barcode
import com.mtalha.smartscanner.domain.model.BarcodeContentType
import com.mtalha.smartscanner.domain.model.BarcodeFormatType
import com.mtalha.smartscanner.domain.model.CalendarEventInfo
import com.mtalha.smartscanner.domain.model.ContactInfo
import com.mtalha.smartscanner.domain.model.EmailInfo
import com.mtalha.smartscanner.domain.model.GeoPoint
import com.mtalha.smartscanner.domain.model.PhoneInfo
import com.mtalha.smartscanner.domain.model.ScanResult
import com.mtalha.smartscanner.domain.model.SmsInfo
import com.mtalha.smartscanner.domain.model.UrlInfo
import com.mtalha.smartscanner.domain.model.WifiInfo

/**
 * Production-ready parser transforming raw Google ML Kit Barcode objects into typed Domain ScanResults.
 * Enforces strict validation for malformed WiFi QR codes, invalid URLs, and unsupported payloads.
 */
object MlKitResultParser {

    fun parse(barcode: Barcode): ScanResult {
        val rawValue = barcode.rawValue ?: ""
        if (rawValue.isBlank()) {
            return ScanResult(
                rawValue = "",
                displayValue = "Empty QR or Barcode",
                format = BarcodeFormatType.UNKNOWN,
                contentType = BarcodeContentType.UNSUPPORTED,
                errorMessage = "Scanned code contains no readable data."
            )
        }

        val displayValue = barcode.displayValue ?: rawValue

        val formatType = when (barcode.format) {
            Barcode.FORMAT_QR_CODE -> BarcodeFormatType.QR_CODE
            Barcode.FORMAT_CODE_128 -> BarcodeFormatType.CODE_128
            Barcode.FORMAT_CODE_39 -> BarcodeFormatType.CODE_39
            Barcode.FORMAT_CODE_93 -> BarcodeFormatType.CODE_93
            Barcode.FORMAT_CODABAR -> BarcodeFormatType.CODABAR
            Barcode.FORMAT_EAN_13 -> BarcodeFormatType.EAN_13
            Barcode.FORMAT_EAN_8 -> BarcodeFormatType.EAN_8
            Barcode.FORMAT_ITF -> BarcodeFormatType.ITF
            Barcode.FORMAT_UPC_A -> BarcodeFormatType.UPC_A
            Barcode.FORMAT_UPC_E -> BarcodeFormatType.UPC_E
            Barcode.FORMAT_PDF417 -> BarcodeFormatType.PDF417
            Barcode.FORMAT_AZTEC -> BarcodeFormatType.AZTEC
            Barcode.FORMAT_DATA_MATRIX -> BarcodeFormatType.DATA_MATRIX
            else -> BarcodeFormatType.UNKNOWN
        }

        if (formatType == BarcodeFormatType.UNKNOWN && barcode.valueType == Barcode.TYPE_UNKNOWN) {
            return ScanResult(
                rawValue = rawValue,
                displayValue = displayValue,
                format = formatType,
                contentType = BarcodeContentType.UNSUPPORTED,
                errorMessage = "Unsupported barcode format detected."
            )
        }

        var errorMessage: String? = null

        val contentType = when (barcode.valueType) {
            Barcode.TYPE_URL -> BarcodeContentType.URL
            Barcode.TYPE_WIFI -> BarcodeContentType.WIFI
            Barcode.TYPE_CONTACT_INFO -> BarcodeContentType.CONTACT_INFO
            Barcode.TYPE_EMAIL -> BarcodeContentType.EMAIL
            Barcode.TYPE_PHONE -> BarcodeContentType.PHONE
            Barcode.TYPE_SMS -> BarcodeContentType.SMS
            Barcode.TYPE_GEO -> BarcodeContentType.GEO_LOCATION
            Barcode.TYPE_CALENDAR_EVENT -> BarcodeContentType.CALENDAR_EVENT
            Barcode.TYPE_PRODUCT -> BarcodeContentType.PRODUCT
            else -> {
                if (formatType == BarcodeFormatType.EAN_13 || formatType == BarcodeFormatType.UPC_A || formatType == BarcodeFormatType.EAN_8) {
                    BarcodeContentType.PRODUCT
                } else if (rawValue.startsWith("http://", true) || rawValue.startsWith("https://", true) || Patterns.WEB_URL.matcher(rawValue).matches()) {
                    BarcodeContentType.URL
                } else if (rawValue.startsWith("WIFI:", true)) {
                    BarcodeContentType.WIFI
                } else if (rawValue.startsWith("MECARD:", true) || rawValue.startsWith("BEGIN:VCARD", true)) {
                    BarcodeContentType.CONTACT_INFO
                } else if (rawValue.startsWith("geo:", true)) {
                    BarcodeContentType.GEO_LOCATION
                } else {
                    BarcodeContentType.TEXT
                }
            }
        }

        var wifiInfo: WifiInfo? = null
        if (contentType == BarcodeContentType.WIFI) {
            val wifi = barcode.wifi
            if (wifi != null) {
                val ssid = wifi.ssid ?: ""
                if (ssid.isBlank()) {
                    errorMessage = "Malformed WiFi QR code: missing network name (SSID)."
                } else {
                    val encryption = when (wifi.encryptionType) {
                        Barcode.WiFi.TYPE_WPA -> "WPA/WPA2"
                        Barcode.WiFi.TYPE_WEP -> "WEP"
                        Barcode.WiFi.TYPE_OPEN -> "Open"
                        else -> "WPA/WPA2"
                    }
                    wifiInfo = WifiInfo(
                        ssid = ssid,
                        password = wifi.password ?: "",
                        encryptionType = encryption
                    )
                }
            } else if (rawValue.startsWith("WIFI:", true)) {
                // Parse manual WIFI string payload e.g. WIFI:S:MyNet;P:pass;T:WPA;;
                try {
                    val ssidMatch = Regex("S:([^;]+);").find(rawValue)?.groupValues?.get(1) ?: ""
                    if (ssidMatch.isBlank()) {
                        errorMessage = "Malformed WiFi QR code: missing network name (SSID)."
                    } else {
                        val passMatch = Regex("P:([^;]*);").find(rawValue)?.groupValues?.get(1) ?: ""
                        val typeMatch = Regex("T:([^;]+);").find(rawValue)?.groupValues?.get(1) ?: "WPA"
                        wifiInfo = WifiInfo(ssid = ssidMatch, password = passMatch, encryptionType = typeMatch)
                    }
                } catch (e: Exception) {
                    errorMessage = "Malformed WiFi QR code syntax."
                }
            } else {
                errorMessage = "Malformed WiFi QR code."
            }
        }

        var contactInfo: ContactInfo? = null
        barcode.contactInfo?.let { contact ->
            val name = contact.name?.formattedName ?: "${contact.name?.first ?: ""} ${contact.name?.last ?: ""}".trim()
            val phone = contact.phones.firstOrNull()?.number ?: ""
            val email = contact.emails.firstOrNull()?.address ?: ""
            contactInfo = ContactInfo(
                name = name.ifEmpty { "Unknown Contact" },
                organization = contact.organization ?: "",
                title = contact.title ?: "",
                phone = phone,
                email = email
            )
        }

        var urlInfo: UrlInfo? = null
        if (contentType == BarcodeContentType.URL) {
            barcode.url?.let { url ->
                val targetUrl = url.url ?: rawValue
                if (targetUrl.isBlank()) {
                    errorMessage = "Invalid website URL."
                } else {
                    urlInfo = UrlInfo(
                        title = url.title ?: targetUrl,
                        url = targetUrl
                    )
                }
            } ?: run {
                if (rawValue.startsWith("http://", true) || rawValue.startsWith("https://", true) || Patterns.WEB_URL.matcher(rawValue).matches()) {
                    urlInfo = UrlInfo(title = rawValue, url = rawValue)
                } else {
                    errorMessage = "Invalid website URL."
                }
            }
        }

        var emailInfo: EmailInfo? = null
        barcode.email?.let { email ->
            emailInfo = EmailInfo(
                address = email.address ?: "",
                subject = email.subject ?: "",
                body = email.body ?: ""
            )
        }

        var phoneInfo: PhoneInfo? = null
        barcode.phone?.let { phone ->
            phoneInfo = PhoneInfo(number = phone.number ?: rawValue)
        }

        var smsInfo: SmsInfo? = null
        barcode.sms?.let { sms ->
            smsInfo = SmsInfo(
                phoneNumber = sms.phoneNumber ?: "",
                message = sms.message ?: ""
            )
        }

        var geoPoint: GeoPoint? = null
        barcode.geoPoint?.let { geo ->
            geoPoint = GeoPoint(
                latitude = geo.lat,
                longitude = geo.lng
            )
        }

        var calendarInfo: CalendarEventInfo? = null
        barcode.calendarEvent?.let { cal ->
            calendarInfo = CalendarEventInfo(
                summary = cal.summary ?: "Calendar Event",
                description = cal.description ?: "",
                location = cal.location ?: "",
                startTimestamp = cal.start?.rawValue?.let { parseMlKitDate(it) } ?: System.currentTimeMillis(),
                endTimestamp = cal.end?.rawValue?.let { parseMlKitDate(it) } ?: (System.currentTimeMillis() + 3600000L)
            )
        }

        val finalType = if (errorMessage != null) BarcodeContentType.UNSUPPORTED else contentType

        return ScanResult(
            rawValue = rawValue,
            displayValue = displayValue,
            format = formatType,
            contentType = finalType,
            wifiInfo = wifiInfo,
            contactInfo = contactInfo,
            urlInfo = urlInfo,
            emailInfo = emailInfo,
            phoneInfo = phoneInfo,
            smsInfo = smsInfo,
            geoPoint = geoPoint,
            calendarInfo = calendarInfo,
            errorMessage = errorMessage
        )
    }

    private fun parseMlKitDate(dateStr: String): Long {
        return try {
            val cleanStr = dateStr.replace("Z", "").take(15)
            val format = java.text.SimpleDateFormat("yyyyMMdd'T'HHmmss", java.util.Locale.US)
            format.parse(cleanStr)?.time ?: System.currentTimeMillis()
        } catch (_: Exception) {
            System.currentTimeMillis()
        }
    }
}
