package com.mtalha.smartscanner.domain.model

import android.net.Uri
import android.util.Patterns

// ─── QR Code generator types (existing) ──────────────────────────────────────
enum class GeneratorType(val label: String, val iconBadge: String) {
    TEXT("Plain Text", "📄"),
    URL("Website Link", "🌐"),
    WIFI("WiFi Network", "📶"),
    CONTACT("Contact Card", "👤"),
    PHONE("Phone Number", "📞"),
    SMS("SMS Message", "💬"),
    EMAIL("Email Address", "📧"),
    LOCATION("Geo Coordinates", "📍"),
    CALENDAR("Calendar Event", "📅")
}

// ─── Barcode generator types (new) ────────────────────────────────────────────
// ZXing BarcodeFormat names used directly in QrGeneratorRepositoryImpl
enum class BarcodeGeneratorType(
    val label: String,
    val iconBadge: String,
    val hint: String,
    val description: String
) {
    CODE_128(
        label = "Code 128",
        iconBadge = "▌▌",
        hint = "Text, numbers, any printable ASCII",
        description = "Most versatile barcode — used in shipping, logistics & inventory worldwide."
    ),
    EAN_13(
        label = "EAN-13",
        iconBadge = "▌▌",
        hint = "Exactly 12 digits (check digit auto-added)",
        description = "Global standard for retail product barcodes (grocery, consumer goods)."
    ),
    EAN_8(
        label = "EAN-8",
        iconBadge = "▌▌",
        hint = "Exactly 7 digits (check digit auto-added)",
        description = "Compact version of EAN-13 for small product packaging."
    ),
    UPC_A(
        label = "UPC-A",
        iconBadge = "▌▌",
        hint = "Exactly 11 digits (check digit auto-added)",
        description = "US & Canada retail standard — found on most supermarket products."
    ),
    CODE_39(
        label = "Code 39",
        iconBadge = "▌▌",
        hint = "Letters A–Z, digits 0–9, symbols - . $ / + % SPACE",
        description = "Used in automotive, defence & healthcare for part labelling."
    ),
    ITF(
        label = "ITF (Interleaved 2 of 5)",
        iconBadge = "▌▌",
        hint = "Even number of digits only",
        description = "Used on corrugated cartons and outer packaging in retail supply chains."
    )
}

// ─── Input sealed class (QR existing + Barcode new) ──────────────────────────
sealed class GeneratorInput {
    abstract fun isValid(): Boolean
    abstract fun toQrPayload(): String
    abstract val type: GeneratorType

    data class TextForm(
        val text: String = ""
    ) : GeneratorInput() {
        override val type: GeneratorType = GeneratorType.TEXT
        override fun isValid(): Boolean = text.isNotBlank()
        override fun toQrPayload(): String = text.trim()
    }

    data class UrlForm(
        val url: String = ""
    ) : GeneratorInput() {
        override val type: GeneratorType = GeneratorType.URL
        override fun isValid(): Boolean {
            val trimmed = url.trim()
            if (trimmed.isEmpty()) return false
            val checkUrl = if (!trimmed.startsWith("http://", true) && !trimmed.startsWith("https://", true)) {
                "https://$trimmed"
            } else {
                trimmed
            }
            return Patterns.WEB_URL.matcher(checkUrl).matches()
        }
        override fun toQrPayload(): String {
            val trimmed = url.trim()
            return if (!trimmed.startsWith("http://", true) && !trimmed.startsWith("https://", true)) {
                "https://$trimmed"
            } else {
                trimmed
            }
        }
    }

    data class WifiForm(
        val ssid: String = "",
        val password: String = "",
        val encryption: String = "WPA" // WPA, WEP, nopass
    ) : GeneratorInput() {
        override val type: GeneratorType = GeneratorType.WIFI
        override fun isValid(): Boolean = ssid.isNotBlank() && (encryption == "nopass" || password.isNotEmpty())
        override fun toQrPayload(): String {
            val passField = if (encryption == "nopass") "" else "P:${password.trim()};"
            val hiddenField = "H:false;"
            return "WIFI:S:${ssid.trim()};T:$encryption;$passField$hiddenField;"
        }
    }

    data class ContactForm(
        val name: String = "",
        val organization: String = "",
        val title: String = "",
        val phone: String = "",
        val email: String = ""
    ) : GeneratorInput() {
        override val type: GeneratorType = GeneratorType.CONTACT
        override fun isValid(): Boolean = name.isNotBlank() && (phone.isNotBlank() || email.isNotBlank())
        override fun toQrPayload(): String {
            return buildString {
                appendLine("BEGIN:VCARD")
                appendLine("VERSION:3.0")
                appendLine("FN:${name.trim()}")
                if (organization.isNotBlank()) appendLine("ORG:${organization.trim()}")
                if (title.isNotBlank()) appendLine("TITLE:${title.trim()}")
                if (phone.isNotBlank()) appendLine("TEL:${phone.trim()}")
                if (email.isNotBlank()) appendLine("EMAIL:${email.trim()}")
                append("END:VCARD")
            }
        }
    }

    data class PhoneForm(
        val phone: String = ""
    ) : GeneratorInput() {
        override val type: GeneratorType = GeneratorType.PHONE
        override fun isValid(): Boolean = phone.isNotBlank() && phone.any { it.isDigit() }
        override fun toQrPayload(): String = "tel:${phone.trim()}"
    }

    data class SmsForm(
        val phone: String = "",
        val message: String = ""
    ) : GeneratorInput() {
        override val type: GeneratorType = GeneratorType.SMS
        override fun isValid(): Boolean = phone.isNotBlank() && phone.any { it.isDigit() }
        override fun toQrPayload(): String = "smsto:${phone.trim()}:${message.trim()}"
    }

    data class EmailForm(
        val address: String = "",
        val subject: String = "",
        val body: String = ""
    ) : GeneratorInput() {
        override val type: GeneratorType = GeneratorType.EMAIL
        override fun isValid(): Boolean = address.isNotBlank() && Patterns.EMAIL_ADDRESS.matcher(address.trim()).matches()
        override fun toQrPayload(): String {
            val addr = address.trim()
            val subj = Uri.encode(subject.trim())
            val bd = Uri.encode(body.trim())
            return "mailto:$addr?subject=$subj&body=$bd"
        }
    }

    data class LocationForm(
        val latitude: String = "",
        val longitude: String = ""
    ) : GeneratorInput() {
        override val type: GeneratorType = GeneratorType.LOCATION
        override fun isValid(): Boolean {
            val lat = latitude.toDoubleOrNull()
            val lon = longitude.toDoubleOrNull()
            return lat != null && lon != null && lat in -90.0..90.0 && lon in -180.0..180.0
        }
        override fun toQrPayload(): String {
            return "geo:${latitude.trim()},${longitude.trim()}?q=${latitude.trim()},${longitude.trim()}"
        }
    }

    data class CalendarForm(
        val title: String = "",
        val location: String = "",
        val description: String = "",
        val startDate: String = "", // e.g. 20260715T120000Z
        val endDate: String = ""
    ) : GeneratorInput() {
        override val type: GeneratorType = GeneratorType.CALENDAR
        override fun isValid(): Boolean = title.isNotBlank()
        override fun toQrPayload(): String {
            return buildString {
                appendLine("BEGIN:VEVENT")
                appendLine("SUMMARY:${title.trim()}")
                if (location.isNotBlank()) appendLine("LOCATION:${location.trim()}")
                if (description.isNotBlank()) appendLine("DESCRIPTION:${description.trim()}")
                val start = startDate.ifBlank { "20260715T120000Z" }
                val end = endDate.ifBlank { "20260715T130000Z" }
                appendLine("DTSTART:$start")
                appendLine("DTEND:$end")
                append("END:VEVENT")
            }
        }
    }
}

// ─── Barcode input sealed class (separate from QR GeneratorInput) ─────────────
sealed class BarcodeGeneratorInput {
    abstract fun isValid(): Boolean
    abstract fun toPayload(): String
    abstract val type: BarcodeGeneratorType

    /** Code 128 — accepts any printable ASCII */
    data class Code128Form(val content: String = "") : BarcodeGeneratorInput() {
        override val type = BarcodeGeneratorType.CODE_128
        override fun isValid() = content.isNotBlank()
        override fun toPayload() = content.trim()
    }

    /** EAN-13 — user enters 12 digits; check digit computed by ZXing */
    data class Ean13Form(val digits: String = "") : BarcodeGeneratorInput() {
        override val type = BarcodeGeneratorType.EAN_13
        override fun isValid() = digits.trim().length == 12 && digits.trim().all { it.isDigit() }
        override fun toPayload() = digits.trim()
    }

    /** EAN-8 — user enters 7 digits; check digit computed by ZXing */
    data class Ean8Form(val digits: String = "") : BarcodeGeneratorInput() {
        override val type = BarcodeGeneratorType.EAN_8
        override fun isValid() = digits.trim().length == 7 && digits.trim().all { it.isDigit() }
        override fun toPayload() = digits.trim()
    }

    /** UPC-A — user enters 11 digits; check digit computed by ZXing */
    data class UpcAForm(val digits: String = "") : BarcodeGeneratorInput() {
        override val type = BarcodeGeneratorType.UPC_A
        override fun isValid() = digits.trim().length == 11 && digits.trim().all { it.isDigit() }
        override fun toPayload() = digits.trim()
    }

    /** Code 39 — uppercase letters, digits, limited symbols */
    data class Code39Form(val content: String = "") : BarcodeGeneratorInput() {
        private val allowed = Regex("^[A-Z0-9 \\-.$/+%]*$")
        override val type = BarcodeGeneratorType.CODE_39
        override fun isValid() = content.trim().isNotBlank() && allowed.matches(content.trim().uppercase())
        override fun toPayload() = content.trim().uppercase()
    }

    /** ITF — even number of digits */
    data class ItfForm(val digits: String = "") : BarcodeGeneratorInput() {
        override val type = BarcodeGeneratorType.ITF
        override fun isValid(): Boolean {
            val t = digits.trim()
            return t.isNotBlank() && t.all { it.isDigit() } && t.length % 2 == 0
        }
        override fun toPayload() = digits.trim()
    }
}
