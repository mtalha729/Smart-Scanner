package com.mtalha.smartscanner.feature.scanner.ui.helper

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.provider.CalendarContract
import android.provider.ContactsContract
import android.util.Patterns
import android.widget.Toast
import com.mtalha.smartscanner.core.common.HapticHelper
import com.mtalha.smartscanner.domain.model.ScanResult

enum class UrlSecurityStatus {
    SECURE,
    UNENCRYPTED_HTTP,
    NUMERIC_IP_OR_OBFUSCATED
}

/**
 * Production-ready handler for all Smart Actions and Play Store Dominance capabilities across SmartScan - QR & Barcode.
 * Enforces strict Google Play Intent Security, Anti-Phishing domain analysis, and Multi-Store shopping.
 */
object ScanResultActionHelper {

    fun checkUrlSafety(url: String): UrlSecurityStatus {
        val trimmed = url.trim()
        if (trimmed.startsWith("http://", true)) {
            return UrlSecurityStatus.UNENCRYPTED_HTTP
        }
        // Check for numeric IP addresses e.g. http://192.168.1.1/login or obfuscation symbols (@)
        val hostPart = trimmed.substringAfter("://", trimmed).substringBefore("/")
        if (hostPart.contains("@") || hostPart.matches(Regex("""^\d{1,3}(\.\d{1,3}){3}(:\d+)?$"""))) {
            return UrlSecurityStatus.NUMERIC_IP_OR_OBFUSCATED
        }
        return UrlSecurityStatus.SECURE
    }

    fun copyText(context: Context, text: String, label: String = "Content") {
        val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager
        clipboard?.setPrimaryClip(ClipData.newPlainText(label, text))
        HapticHelper.vibrateSuccess(context)
        Toast.makeText(context, "$label copied to clipboard", Toast.LENGTH_SHORT).show()
    }

    fun shareText(context: Context, text: String) {
        val sendIntent = Intent(Intent.ACTION_SEND).apply {
            putExtra(Intent.EXTRA_TEXT, text)
            type = "text/plain"
        }
        tryLaunchIntent(context, Intent.createChooser(sendIntent, "Share via"))
    }

    fun openBrowser(context: Context, url: String) {
        val uri = normalizedWebUri(url) ?: run {
            Toast.makeText(context, "Invalid website format", Toast.LENGTH_SHORT).show()
            return
        }
        tryLaunchIntent(context, Intent(Intent.ACTION_VIEW, uri))
    }

    fun isGoogleMapsLink(url: String): Boolean {
        val host = normalizedWebUri(url)?.host?.lowercase() ?: return false
        return host == "maps.google.com" || host.endsWith("google.com") && host.startsWith("maps.") ||
            host == "maps.app.goo.gl" || host.endsWith("googleusercontent.com")
    }

    fun openGoogleMapsLink(context: Context, url: String) {
        val uri = normalizedWebUri(url) ?: return
        val mapsIntent = Intent(Intent.ACTION_VIEW, uri).setPackage("com.google.android.apps.maps")
        try {
            context.startActivity(mapsIntent)
        } catch (_: Exception) {
            tryLaunchIntent(context, Intent(Intent.ACTION_VIEW, uri))
        }
    }

    private fun normalizedWebUri(url: String): Uri? {
        val trimmed = url.trim()
        val target = if (!trimmed.startsWith("http://", true) && !trimmed.startsWith("https://", true)) "https://$trimmed" else trimmed
        val uri = Uri.parse(target)
        return uri.takeIf { it.scheme.equals("http", true) || it.scheme.equals("https", true) }
    }

    // Sprint 14 Dominance: Multi-Store Product Price & Shopping Assistant
    fun openAmazonSearch(context: Context, query: String) {
        val uri = Uri.parse("https://www.amazon.com/s?k=${Uri.encode(query)}")
        tryLaunchIntent(context, Intent(Intent.ACTION_VIEW, uri))
    }

    fun openWalmartSearch(context: Context, query: String) {
        val uri = Uri.parse("https://www.walmart.com/search?q=${Uri.encode(query)}")
        tryLaunchIntent(context, Intent(Intent.ACTION_VIEW, uri))
    }

    fun openEbaySearch(context: Context, query: String) {
        val uri = Uri.parse("https://www.ebay.com/sch/i.html?_nkw=${Uri.encode(query)}")
        tryLaunchIntent(context, Intent(Intent.ACTION_VIEW, uri))
    }

    fun openGoogleBooksSearch(context: Context, query: String) {
        val uri = Uri.parse("https://www.google.com/search?tbm=bks&q=${Uri.encode(query)}")
        tryLaunchIntent(context, Intent(Intent.ACTION_VIEW, uri))
    }

    /** Opens a user-controlled browser search without uploading content to SmartScan. */
    fun searchGoogle(context: Context, query: String) {
        val uri = Uri.parse("https://www.google.com/search?q=${Uri.encode(query)}")
        tryLaunchIntent(context, Intent(Intent.ACTION_VIEW, uri))
    }

    fun callPhone(context: Context, number: String) {
        val cleanNumber = number.filter { it.isDigit() || it == '+' || it == '-' || it == '(' || it == ')' || it == ' ' }
        val intent = Intent(Intent.ACTION_DIAL, Uri.parse("tel:$cleanNumber"))
        tryLaunchIntent(context, intent)
    }

    fun sendSms(context: Context, phoneNumber: String, message: String = "") {
        val cleanNumber = phoneNumber.filter { it.isDigit() || it == '+' || it == '-' }
        val intent = Intent(Intent.ACTION_SENDTO, Uri.parse("smsto:$cleanNumber")).apply {
            if (message.isNotEmpty()) {
                putExtra("sms_body", message)
            }
        }
        tryLaunchIntent(context, intent)
    }

    fun composeEmail(context: Context, address: String, subject: String = "", body: String = "") {
        val intent = Intent(Intent.ACTION_SENDTO, Uri.parse("mailto:${address.trim()}")).apply {
            if (subject.isNotEmpty()) putExtra(Intent.EXTRA_SUBJECT, subject)
            if (body.isNotEmpty()) putExtra(Intent.EXTRA_TEXT, body)
        }
        tryLaunchIntent(context, intent)
    }

    fun openMaps(context: Context, latitude: Double, longitude: Double) {
        val uri = Uri.parse("geo:$latitude,$longitude?q=$latitude,$longitude")
        tryLaunchIntent(context, Intent(Intent.ACTION_VIEW, uri))
    }

    fun createCalendarEvent(context: Context, result: ScanResult) {
        val event = result.calendarInfo
        val intent = Intent(Intent.ACTION_INSERT, CalendarContract.Events.CONTENT_URI).apply {
            putExtra(CalendarContract.Events.TITLE, event?.summary ?: "New Event")
            putExtra(CalendarContract.Events.DESCRIPTION, event?.description ?: "")
            putExtra(CalendarContract.Events.EVENT_LOCATION, event?.location ?: "")
            if (event != null && event.startTimestamp > 0) {
                putExtra(CalendarContract.EXTRA_EVENT_BEGIN_TIME, event.startTimestamp)
            }
            if (event != null && event.endTimestamp > 0) {
                putExtra(CalendarContract.EXTRA_EVENT_END_TIME, event.endTimestamp)
            }
        }
        tryLaunchIntent(context, intent)
    }

    fun saveContact(context: Context, result: ScanResult) {
        val contact = result.contactInfo
        val intent = Intent(Intent.ACTION_INSERT, ContactsContract.Contacts.CONTENT_URI).apply {
            putExtra(ContactsContract.Intents.Insert.NAME, contact?.name ?: "")
            putExtra(ContactsContract.Intents.Insert.PHONE, contact?.phone ?: "")
            putExtra(ContactsContract.Intents.Insert.EMAIL, contact?.email ?: "")
            putExtra(ContactsContract.Intents.Insert.COMPANY, contact?.organization ?: "")
            putExtra(ContactsContract.Intents.Insert.JOB_TITLE, contact?.title ?: "")
        }
        tryLaunchIntent(context, intent)
    }

    fun addContact(context: Context, name: String = "", phone: String = "", email: String = "") {
        val intent = Intent(Intent.ACTION_INSERT, ContactsContract.Contacts.CONTENT_URI).apply {
            putExtra(ContactsContract.Intents.Insert.NAME, name)
            putExtra(ContactsContract.Intents.Insert.PHONE, phone)
            putExtra(ContactsContract.Intents.Insert.EMAIL, email)
        }
        tryLaunchIntent(context, intent)
    }

    fun openWifiSettings(context: Context) {
        tryLaunchIntent(context, Intent(android.provider.Settings.ACTION_WIFI_SETTINGS))
    }

    private fun tryLaunchIntent(context: Context, intent: Intent) {
        try {
            context.startActivity(intent)
        } catch (e: Exception) {
            Toast.makeText(context, "No application installed to perform this action", Toast.LENGTH_SHORT).show()
        }
    }
}
