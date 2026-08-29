package com.mtalha.smartscanner.feature.scanner.ui.components

import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Call
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Event
import androidx.compose.material.icons.automirrored.filled.OpenInNew
import androidx.compose.material.icons.filled.PersonAdd
import androidx.compose.material.icons.filled.Place
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.material.icons.filled.Sms
import androidx.compose.material.icons.filled.Store
import androidx.compose.material.icons.filled.WarningAmber
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material.icons.filled.Wifi
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.SheetState
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.mtalha.smartscanner.core.designsystem.theme.ErrorRed
import com.mtalha.smartscanner.core.designsystem.theme.ScannerCorners
import com.mtalha.smartscanner.core.designsystem.theme.Spacing
import com.mtalha.smartscanner.core.designsystem.theme.WarningYellow
import com.mtalha.smartscanner.domain.model.BarcodeContentType
import com.mtalha.smartscanner.domain.model.ScanResult
import com.mtalha.smartscanner.feature.scanner.ui.helper.ScanExplainHelper
import com.mtalha.smartscanner.feature.scanner.ui.helper.ScanResultActionHelper
import com.mtalha.smartscanner.feature.scanner.ui.helper.UrlSecurityStatus
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/**
 * Modern Material 3 Modal Bottom Sheet for Scan Result System (`Sprint 14 Play Store Dominance`).
 * Features Anti-Phishing domain safety badges (`Quishing Defense`), Multi-Store Product Price search
 * (`Amazon, Walmart, eBay, Google Books`), exact context-aware actions, and `48dp` touch targets.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DetectedResultBottomSheet(
    result: ScanResult,
    isPremiumUser: Boolean = false,
    adUnitId: String = "",
    onScanAnother: () -> Unit,
    onDismiss: () -> Unit = onScanAnother,
    modifier: Modifier = Modifier,
    sheetState: SheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
) {
    val context = LocalContext.current
    var wifiPasswordVisible by rememberSaveable(result.id) { mutableStateOf(false) }

    val formattedTimestamp = SimpleDateFormat("MMM dd, yyyy • hh:mm a", Locale.getDefault()).format(Date(result.timestamp))

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp),
        containerColor = MaterialTheme.colorScheme.surface,
        modifier = modifier
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = Spacing.large)
                .padding(bottom = Spacing.large)
                .navigationBarsPadding(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Header: Type Icon, Label, Format & Timestamp
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(44.dp)
                            .clip(CircleShape)
                            .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.12f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = result.contentType.iconBadge,
                            style = MaterialTheme.typography.headlineSmall
                        )
                    }
                    Spacer(modifier = Modifier.width(Spacing.mediumSmall))
                    Column {
                        Text(
                            text = result.contentType.label,
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold),
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = "${result.format.label} • $formattedTimestamp",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                OutlinedButton(
                    onClick = {
                        ScanResultActionHelper.copyText(context, result.rawValue, "Result")
                    },
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier.heightIn(min = 36.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.ContentCopy,
                        contentDescription = "Copy",
                        modifier = Modifier.size(16.dp),
                        tint = MaterialTheme.colorScheme.primary
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Copy", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary)
                }
            }

            // Sprint 14 Dominance: URL Security & Anti-Phishing Guard (`Quishing Shield`)
            if (result.contentType == BarcodeContentType.URL) {
                val urlString = result.urlInfo?.url ?: result.rawValue
                val safetyStatus = ScanResultActionHelper.checkUrlSafety(urlString)
                if (safetyStatus != UrlSecurityStatus.SECURE) {
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = Spacing.small),
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = WarningYellow.copy(alpha = 0.15f))
                    ) {
                        Row(
                            modifier = Modifier.padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(imageVector = Icons.Default.WarningAmber, contentDescription = null, tint = WarningYellow, modifier = Modifier.size(24.dp))
                            Spacer(modifier = Modifier.width(10.dp))
                            Column {
                                Text(
                                    text = if (safetyStatus == UrlSecurityStatus.UNENCRYPTED_HTTP) "Caution: Unencrypted Web Link (`HTTP`)" else "Caution: Obfuscated or Numeric IP Link",
                                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Text(
                                    text = "Verify the destination domain before opening to protect your device against QR phishing (`Quishing`).",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }
            }

            // Formatted Content Card
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = ScannerCorners.Card,
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f)
                ),
                elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(Spacing.medium)
                ) {
                    when (result.contentType) {
                        BarcodeContentType.WIFI -> {
                            val wifi = result.wifiInfo
                            val password = wifi?.password.orEmpty()
                            Text("Wi-Fi network", style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold))
                            Spacer(modifier = Modifier.height(Spacing.small))
                            Text("Network name", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            Text(wifi?.ssid ?: "Unknown network", style = MaterialTheme.typography.bodyLarge)
                            Spacer(modifier = Modifier.height(Spacing.small))
                            Text("Security", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            Text(wifi?.encryptionType ?: "WPA/WPA2", style = MaterialTheme.typography.bodyMedium)
                            Spacer(modifier = Modifier.height(Spacing.small))
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text("Password", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                    Text(
                                        text = if (wifiPasswordVisible) password else "•".repeat(password.length.coerceAtLeast(8)),
                                        style = MaterialTheme.typography.bodyMedium,
                                        fontFamily = FontFamily.Monospace
                                    )
                                }
                                OutlinedButton(
                                    onClick = { wifiPasswordVisible = !wifiPasswordVisible },
                                    shape = ScannerCorners.Button
                                ) {
                                    Icon(
                                        imageVector = if (wifiPasswordVisible) Icons.Default.VisibilityOff else Icons.Default.Visibility,
                                        contentDescription = if (wifiPasswordVisible) "Hide password" else "Show password",
                                        modifier = Modifier.size(18.dp),
                                        tint = MaterialTheme.colorScheme.primary
                                    )
                                    Spacer(modifier = Modifier.width(Spacing.extraSmall))
                                    Text(if (wifiPasswordVisible) "Hide" else "Show", color = MaterialTheme.colorScheme.primary)
                                }
                            }
                        }
                        BarcodeContentType.CONTACT_INFO -> {
                            val contact = result.contactInfo
                            Text(contact?.name ?: "Unknown Contact", style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold))
                            if (!contact?.phone.isNullOrEmpty()) {
                                Text("Phone: ${contact?.phone}", style = MaterialTheme.typography.bodyMedium)
                            }
                            if (!contact?.email.isNullOrEmpty()) {
                                Text("Email: ${contact?.email}", style = MaterialTheme.typography.bodyMedium)
                            }
                            if (!contact?.organization.isNullOrEmpty()) {
                                Text("Organization: ${contact?.organization}", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                        }
                        BarcodeContentType.CALENDAR_EVENT -> {
                            val cal = result.calendarInfo
                            Text(cal?.summary ?: "Calendar Event", style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold))
                            if (!cal?.location.isNullOrEmpty()) {
                                Text("Location: ${cal?.location}", style = MaterialTheme.typography.bodyMedium)
                            }
                            if (!cal?.description.isNullOrEmpty()) {
                                Text("Details: ${cal?.description}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                        }
                        BarcodeContentType.GEO_LOCATION -> {
                            val geo = result.geoPoint
                            Text("Coordinates", style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold))
                            Text("Latitude: ${geo?.latitude ?: 0.0}, Longitude: ${geo?.longitude ?: 0.0}", style = MaterialTheme.typography.bodyMedium, fontFamily = FontFamily.Monospace)
                        }
                        BarcodeContentType.EMAIL -> {
                            val email = result.emailInfo
                            Text("To: ${email?.address ?: ""}", style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold))
                            if (!email?.subject.isNullOrEmpty()) {
                                Text("Subject: ${email?.subject}", style = MaterialTheme.typography.bodyMedium)
                            }
                        }
                        BarcodeContentType.PRODUCT -> {
                            Text("Product barcode", style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold))
                            Spacer(modifier = Modifier.height(Spacing.extraSmall))
                            Text(result.rawValue, style = MaterialTheme.typography.headlineSmall, fontFamily = FontFamily.Monospace)
                            Text("${result.format.label} identifier", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        BarcodeContentType.SMS -> {
                            val sms = result.smsInfo
                            Text("Recipient: ${sms?.phoneNumber ?: ""}", style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold))
                            if (!sms?.message.isNullOrEmpty()) {
                                Text("Message: ${sms?.message}", style = MaterialTheme.typography.bodyMedium)
                            }
                        }
                        else -> {
                            Text(
                                text = result.displayValue,
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurface,
                                maxLines = 8,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
            }

            val explanation = ScanExplainHelper.explain(result)
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = Spacing.small),
                shape = ScannerCorners.Card,
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.08f)),
                elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
            ) {
                Column(modifier = Modifier.padding(Spacing.medium)) {
                    Text("Smart Explain", style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold), color = MaterialTheme.colorScheme.primary)
                    Spacer(modifier = Modifier.height(Spacing.extraSmall))
                    Text(explanation.title, style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold))
                    Text(explanation.summary, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Spacer(modifier = Modifier.height(Spacing.extraSmall))
                    Text(explanation.detail, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }

            Spacer(modifier = Modifier.height(Spacing.medium))


            if (!isPremiumUser) {
                BannerAdComposable(
                    canShowAd = true,
                    isPremiumUser = isPremiumUser,
                    adUnitId = adUnitId,
                    modifier = Modifier.fillMaxWidth().padding(vertical = Spacing.small)
                )
            } else {
                Spacer(modifier = Modifier.height(Spacing.large))
            }

            // Primary Smart Action Button (`48dp` Touch Targets)
            when (result.contentType) {
                BarcodeContentType.URL -> {
                    val url = result.urlInfo?.url ?: result.rawValue
                    val isMapsLink = ScanResultActionHelper.isGoogleMapsLink(url)
                    Button(
                        onClick = {
                            if (isMapsLink) ScanResultActionHelper.openGoogleMapsLink(context, url)
                            else ScanResultActionHelper.openBrowser(context, url)
                        }, 
                        shape = ScannerCorners.Button,
                        colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 48.dp)
                    ) {
                        Icon(
                            imageVector = if (isMapsLink) Icons.Default.Place else Icons.AutoMirrored.Filled.OpenInNew,
                            contentDescription = null,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            if (isMapsLink) "Open in Google Maps" else "Open Website",
                            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Medium)
                        )
                    }
                }
                BarcodeContentType.PRODUCT -> {
                    Button(
                        onClick = { ScanResultActionHelper.searchGoogle(context, result.rawValue) },
                        shape = ScannerCorners.Button,
                        colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
                        modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp)
                    ) {
                        Icon(imageVector = Icons.Default.ShoppingCart, contentDescription = null, modifier = Modifier.size(20.dp))
                        Spacer(modifier = Modifier.width(Spacing.small))
                        Text("Search for this product", style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Medium))
                    }
                }
                BarcodeContentType.WIFI -> {
                    Column(verticalArrangement = Arrangement.spacedBy(Spacing.small)) {
                        Button(
                            onClick = { ScanResultActionHelper.openWifiSettings(context) },
                            shape = ScannerCorners.Button,
                            colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
                            modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp)
                        ) {
                            Icon(imageVector = Icons.Default.Wifi, contentDescription = null, modifier = Modifier.size(20.dp))
                            Spacer(modifier = Modifier.width(Spacing.small))
                            Text("Connect to Wi-Fi", style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Medium))
                        }
                        Row(horizontalArrangement = Arrangement.spacedBy(Spacing.small), modifier = Modifier.fillMaxWidth()) {
                            OutlinedButton(
                                onClick = { ScanResultActionHelper.copyText(context, result.wifiInfo?.password.orEmpty(), "Password") },
                                shape = ScannerCorners.Button,
                                modifier = Modifier.weight(1f).heightIn(min = 48.dp)
                            ) { Text("Copy Password", color = MaterialTheme.colorScheme.primary) }
                            OutlinedButton(
                                onClick = { ScanResultActionHelper.copyText(context, result.wifiInfo?.ssid.orEmpty(), "Network name") },
                                shape = ScannerCorners.Button,
                                modifier = Modifier.weight(1f).heightIn(min = 48.dp)
                            ) { Text("Copy Network", color = MaterialTheme.colorScheme.primary) }
                        }
                    }
                }
                BarcodeContentType.CONTACT_INFO -> {
                    Button(
                        onClick = { ScanResultActionHelper.saveContact(context, result) },
                        shape = ScannerCorners.Button,
                        colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 48.dp)
                    ) {
                        Icon(imageVector = Icons.Default.PersonAdd, contentDescription = null, modifier = Modifier.size(20.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Add Contact", style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Medium))
                    }
                }
                BarcodeContentType.PHONE -> {
                    Button(
                        onClick = { ScanResultActionHelper.callPhone(context, result.phoneInfo?.number ?: result.rawValue) },
                        shape = ScannerCorners.Button,
                        colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 48.dp)
                    ) {
                        Icon(imageVector = Icons.Default.Call, contentDescription = null, modifier = Modifier.size(20.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Call Number", style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Medium))
                    }
                }
                BarcodeContentType.SMS -> {
                    Button(
                        onClick = { ScanResultActionHelper.sendSms(context, result.smsInfo?.phoneNumber ?: result.rawValue, result.smsInfo?.message ?: "") },
                        shape = ScannerCorners.Button,
                        colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 48.dp)
                    ) {
                        Icon(imageVector = Icons.Default.Sms, contentDescription = null, modifier = Modifier.size(20.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Send SMS Message", style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Medium))
                    }
                }
                BarcodeContentType.EMAIL -> {
                    Button(
                        onClick = { ScanResultActionHelper.composeEmail(context, result.emailInfo?.address ?: result.rawValue, result.emailInfo?.subject ?: "") },
                        shape = ScannerCorners.Button,
                        colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 48.dp)
                    ) {
                        Icon(imageVector = Icons.Default.Email, contentDescription = null, modifier = Modifier.size(20.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Send Email", style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Medium))
                    }
                }
                BarcodeContentType.GEO_LOCATION -> {
                    Button(
                        onClick = { ScanResultActionHelper.openMaps(context, result.geoPoint?.latitude ?: 0.0, result.geoPoint?.longitude ?: 0.0) },
                        shape = ScannerCorners.Button,
                        colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 48.dp)
                    ) {
                        Icon(imageVector = Icons.Default.Place, contentDescription = null, modifier = Modifier.size(20.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Open in Maps", style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Medium))
                    }
                }
                BarcodeContentType.CALENDAR_EVENT -> {
                    Button(
                        onClick = { ScanResultActionHelper.createCalendarEvent(context, result) },
                        shape = ScannerCorners.Button,
                        colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 48.dp)
                    ) {
                        Icon(imageVector = Icons.Default.Event, contentDescription = null, modifier = Modifier.size(20.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Create Calendar Event", style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Medium))
                    }
                }
                else -> {
                    Button(
                        onClick = { ScanResultActionHelper.searchGoogle(context, result.rawValue) }, 
                        shape = ScannerCorners.Button,
                        colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 48.dp)
                    ) {
                        Icon(imageVector = Icons.Default.Search, contentDescription = null, modifier = Modifier.size(20.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Search on Google", style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Medium))
                    }
                }
            }

            Spacer(modifier = Modifier.height(Spacing.small))

            // Secondary Row: Share & Scan Another
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(Spacing.small)
            ) {
                OutlinedButton(
                        onClick = { ScanResultActionHelper.shareText(context, result.rawValue) },
                        shape = ScannerCorners.Button,
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 48.dp)
                    ) {
                        Icon(imageVector = Icons.Default.Share, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Share", style = MaterialTheme.typography.labelLarge)
                    }

                Button(
                    onClick = onScanAnother,
                    shape = ScannerCorners.Button,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.surfaceVariant,
                        contentColor = MaterialTheme.colorScheme.onSurface
                    ),
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 48.dp)
                ) {
                    Icon(imageVector = Icons.Default.Refresh, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Scan Another", style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold))
                }
            }
        }
    }
}
