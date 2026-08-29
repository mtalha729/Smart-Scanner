package com.mtalha.smartscanner.navigation

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Create
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.PhotoLibrary
import androidx.compose.material.icons.filled.QrCodeScanner
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalDrawerSheet
import androidx.compose.material3.NavigationDrawerItem
import androidx.compose.material3.NavigationDrawerItemDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp

/**
 * Material 3 Modal Navigation Drawer content (`exactly matching top Play Store app options`).
 * Provides concise primary navigation for scanning, history, creation, and settings.
 */
@Composable
fun ScannerNavigationDrawerContent(
    currentScreen: String,
    onNavigateTo: (String, String?) -> Unit,
    modifier: Modifier = Modifier,
) {
    ModalDrawerSheet(
        modifier = modifier
            .fillMaxWidth(0.84f)
            .widthIn(max = 320.dp)
            // Explicit safe-area handling prevents drawer content from drawing under
            // status/navigation bars on Samsung, OPPO, gesture, and 3-button devices.
            .systemBarsPadding(),
        drawerShape = RectangleShape,
        drawerContainerColor = MaterialTheme.colorScheme.surface,
    ) {
        Column(
            modifier = Modifier
                .fillMaxHeight()
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            // Header
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 16.dp, horizontal = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Box(
                    modifier = Modifier
                        .size(48.dp)
                        .clip(CircleShape)
                        .background(MaterialTheme.colorScheme.primaryContainer),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        imageVector = Icons.Default.QrCodeScanner,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(26.dp),
                    )
                }
                Spacer(modifier = Modifier.width(14.dp))
                Column {
                    Text(
                        text = "SmartScan",
                        style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                    Text(
                        text = "QR & Barcode • Version 1.0.0",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.primary,
                    )
                }
            }

            HorizontalDivider(
                modifier = Modifier.padding(vertical = 8.dp),
                color = MaterialTheme.colorScheme.outline.copy(alpha = 0.3f),
            )

            DrawerItemRow(
                title = "Scan",
                icon = Icons.Default.QrCodeScanner,
                isSelected = currentScreen == "SCANNER",
                onClick = { onNavigateTo("SCANNER", null) },
            )

            DrawerItemRow(
                title = "Scan Image (Gallery)",
                icon = Icons.Default.PhotoLibrary,
                isSelected = currentScreen == "GALLERY",
                onClick = { onNavigateTo("GALLERY", null) },
            )

            DrawerItemRow(
                title = "Favorites",
                icon = Icons.Default.Star,
                isSelected = currentScreen == "HISTORY_FAV",
                onClick = { onNavigateTo("HISTORY", "FAVORITES") },
            )

            DrawerItemRow(
                title = "Scan History",
                icon = Icons.Default.History,
                isSelected = currentScreen == "HISTORY",
                onClick = { onNavigateTo("HISTORY", "ALL") },
            )

            DrawerItemRow(
                title = "Create QR / Barcode",
                icon = Icons.Default.Create,
                isSelected = currentScreen == "GENERATE",
                onClick = { onNavigateTo("GENERATE", null) },
            )

            DrawerItemRow(
                title = "Settings & Preferences",
                icon = Icons.Default.Settings,
                isSelected = currentScreen == "SETTINGS",
                onClick = { onNavigateTo("SETTINGS", null) },
            )

        }
    }
}

@Composable
private fun DrawerItemRow(
    title: String,
    icon: ImageVector,
    isSelected: Boolean,
    onClick: () -> Unit,
) {
    NavigationDrawerItem(
        label = {
            Text(
                text = title,
                style = MaterialTheme.typography.labelLarge.copy(
                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                ),
            )
        },
        icon = { Icon(imageVector = icon, contentDescription = title) },
        selected = isSelected,
        onClick = onClick,
        colors = NavigationDrawerItemDefaults.colors(
            selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
            selectedIconColor = MaterialTheme.colorScheme.primary,
            selectedTextColor = MaterialTheme.colorScheme.primary,
            unselectedContainerColor = Color.Transparent,
            // Pure black text + icon when not selected — matches user request
            unselectedIconColor = MaterialTheme.colorScheme.onSurface,
            unselectedTextColor = MaterialTheme.colorScheme.onSurface,
        ),
        modifier = Modifier
            .height(48.dp)
            .padding(vertical = 2.dp),
    )
}
