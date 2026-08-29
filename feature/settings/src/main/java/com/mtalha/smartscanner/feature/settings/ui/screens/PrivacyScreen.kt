package com.mtalha.smartscanner.feature.settings.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.NoTransfer
import androidx.compose.material.icons.filled.Policy
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.Storage
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.mtalha.smartscanner.core.designsystem.theme.PrimaryBlue
import com.mtalha.smartscanner.core.designsystem.theme.ScannerCorners
import com.mtalha.smartscanner.core.designsystem.theme.Spacing

/** Transparent, user-facing Privacy & Security information and controls. */
@Composable
fun PrivacyScreen(modifier: Modifier = Modifier) {
    @Composable
    fun infoCard(icon: androidx.compose.ui.graphics.vector.ImageVector, title: String, body: String) {
        Card(shape = ScannerCorners.Card, colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
            Row(Modifier.fillMaxWidth().padding(Spacing.medium), verticalAlignment = Alignment.Top) {
                Icon(icon, null, tint = PrimaryBlue, modifier = Modifier.size(24.dp))
                Column(Modifier.padding(start = Spacing.medium)) {
                    Text(title, style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold))
                    Spacer(Modifier.height(Spacing.extraSmall))
                    Text(body, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
        }
    }

    Column(
        modifier = modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(Spacing.medium),
        verticalArrangement = Arrangement.spacedBy(Spacing.medium)
    ) {
        Card(shape = ScannerCorners.Card, colors = CardDefaults.cardColors(containerColor = PrimaryBlue.copy(alpha = 0.10f))) {
            Column(Modifier.padding(Spacing.large)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.Security, null, tint = PrimaryBlue, modifier = Modifier.size(28.dp))
                    Text("Privacy & Security", style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold), modifier = Modifier.padding(start = Spacing.small))
                }
                Spacer(Modifier.height(Spacing.small))
                Text("SmartScan is designed to keep scanning private, clear, and under your control.", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }

        infoCard(Icons.Default.NoTransfer, "Local scanning", "QR codes, barcodes, and gallery images are processed on your device whenever possible. SmartScan does not upload scanned images or code content for recognition.")
        infoCard(Icons.Default.CameraAlt, "Permissions", "Camera access is used only while you choose to scan. Gallery scanning uses Android’s photo picker and does not request broad photo-library access. Permissions can be changed anytime in Android Settings.")
        infoCard(Icons.Default.Storage, "Your scan history", "Scan history and preferences are stored locally on your device. They are shared or exported only when you choose an action such as Share or Export.")
        infoCard(Icons.Default.Policy, "Data Safety", "SmartScan does not sell scanned content. Advertising is disabled in Version 1.0. Review the Play Store Data Safety section before installing updates.")


    }
}
