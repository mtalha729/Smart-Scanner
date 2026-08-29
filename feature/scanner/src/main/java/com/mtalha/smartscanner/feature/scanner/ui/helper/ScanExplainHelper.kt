package com.mtalha.smartscanner.feature.scanner.ui.helper

import android.net.Uri
import com.mtalha.smartscanner.domain.model.BarcodeContentType
import com.mtalha.smartscanner.domain.model.ScanResult

data class ScanExplanation(
    val title: String,
    val summary: String,
    val detail: String
)

/** Private on-device explanation engine. It never uploads scanned content. */
object ScanExplainHelper {
    fun explain(result: ScanResult): ScanExplanation = when (result.contentType) {
        BarcodeContentType.URL -> explainUrl(result.urlInfo?.url ?: result.rawValue)
        BarcodeContentType.WIFI -> ScanExplanation("Wi-Fi network", "This QR code contains Wi-Fi connection details.", "Review the network name and password before adding it in Android Wi-Fi Settings.")
        BarcodeContentType.CONTACT_INFO -> ScanExplanation("Contact card", "This QR code contains contact information.", "Review the details before saving a contact or calling a number.")
        BarcodeContentType.PHONE -> ScanExplanation("Phone number", "This QR code contains a phone number.", "Opening Call will show the Android dialer; SmartScan never calls automatically.")
        BarcodeContentType.EMAIL -> ScanExplanation("Email message", "This QR code contains an email address or draft.", "Review the recipient and message before sending through your email app.")
        BarcodeContentType.SMS -> ScanExplanation("SMS message", "This QR code contains an SMS recipient or message.", "Review the recipient and text before sending through your SMS app.")
        BarcodeContentType.GEO_LOCATION -> ScanExplanation("Location", "This QR code contains map coordinates.", "Open Maps to review the location and choose directions.")
        BarcodeContentType.CALENDAR_EVENT -> ScanExplanation("Calendar event", "This QR code contains event details.", "Review the date, time, and location before adding it to your calendar.")
        BarcodeContentType.PRODUCT -> ScanExplanation("Product barcode", "This is a retail product identifier.", "Search online to view current product information and prices.")
        BarcodeContentType.TEXT -> ScanExplanation("Text content", "This QR code contains plain text.", "Copy, share, or search the text if you want more information.")
        BarcodeContentType.UNSUPPORTED -> ScanExplanation("Scanned content", "This format is not fully recognized.", "You can still copy, share, or search the raw content.")
    }

    private fun explainUrl(url: String): ScanExplanation {
        val uri = Uri.parse(if (url.startsWith("http", true)) url else "https://$url")
        val host = uri.host?.lowercase().orEmpty()
        val known = when {
            host.endsWith("wikipedia.org") -> "Wikipedia is a public online encyclopedia."
            host.endsWith("youtube.com") || host.endsWith("youtu.be") -> "YouTube is a video-sharing platform."
            host.endsWith("github.com") -> "GitHub is a software development and code-hosting platform."
            host == "maps.app.goo.gl" || host.startsWith("maps.") && host.endsWith("google.com") -> "This is a Google Maps link containing a place, route, or location."
            host.endsWith("play.google.com") -> "This is a Google Play Store link."
            host.endsWith("amazon.com") -> "This is an Amazon shopping link."
            else -> "Website information is not available offline."
        }
        val connection = if (url.startsWith("https://", true)) "Uses an encrypted HTTPS connection." else "Uses HTTP; review the destination before opening."
        return ScanExplanation("Website link", known, connection)
    }
}
