package com.mtalha.smartscanner.feature.settings.ui

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.widget.Toast
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.ColorLens
import androidx.compose.material.icons.filled.DeleteForever
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.FileDownload
import androidx.compose.material.icons.filled.FlashOn
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.PrivacyTip
import androidx.compose.material.icons.filled.RateReview
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.StarBorder
import androidx.compose.material.icons.filled.Vibration
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.ZoomIn
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.mtalha.smartscanner.core.designsystem.components.ScannerBottomNavigation
import com.mtalha.smartscanner.core.designsystem.theme.ErrorRed
import com.mtalha.smartscanner.core.designsystem.theme.PrimaryBlue
import com.mtalha.smartscanner.core.designsystem.theme.ScannerCorners
import com.mtalha.smartscanner.core.designsystem.theme.Spacing
import com.mtalha.smartscanner.feature.settings.ui.components.SettingsActionRow
import com.mtalha.smartscanner.feature.settings.ui.components.SettingsCategoryHeader
import com.mtalha.smartscanner.feature.settings.ui.components.SettingsToggleRow
import com.mtalha.smartscanner.feature.settings.ui.components.ThemeSelectorDialog
import com.mtalha.smartscanner.feature.scanner.ui.components.BannerAdComposable
import com.mtalha.smartscanner.feature.settings.ui.screens.AboutScreen

/**
 * Main Settings Screen (`feature:settings`).
 * Enforces Sprint 10 requirements: Theme DataStore persistence, Multilingual options,
 * Scanner feedback toggles (`Beep`, `Vibrate`, `Zoom`, `Focus`, `Flashlight`), History CSV Exporting,
 * Privacy screen, About details (`Build 100`), and Rate/Share options.
 */
@Composable
fun SettingsScreen(
    onBackClick: () -> Unit,
    onNavigateToTab: (com.mtalha.smartscanner.core.designsystem.components.NavigationTab) -> Unit = {},
    viewModel: SettingsViewModel = hiltViewModel(),
    modifier: Modifier = Modifier
) {
    val uiState by viewModel.uiState.collectAsState()
    val context = LocalContext.current
    val scrollState = rememberScrollState()

    LaunchedEffect(uiState.toastMessage) {
        uiState.toastMessage?.let { msg ->
            Toast.makeText(context, msg, Toast.LENGTH_SHORT).show()
            viewModel.onEvent(SettingsUiEvent.OnDismissToast)
        }
    }

    Scaffold(
        topBar = {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .statusBarsPadding()
                    .height(56.dp)
                    .padding(horizontal = Spacing.medium),
                verticalAlignment = Alignment.CenterVertically
            ) {
                if (uiState.activeSubScreen != null) {
                    IconButton(onClick = { viewModel.onEvent(SettingsUiEvent.OnSubScreenSelected(null)) }) {
                        Icon(imageVector = Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back to Settings")
                    }
                    Text(
                        text = when (uiState.activeSubScreen) {
                            "ABOUT" -> "About SmartScan - QR & Barcode"
                            else -> "Settings"
                        },
                        style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.SemiBold),
                        modifier = Modifier.padding(start = 4.dp)
                    )
                } else {
                    IconButton(onClick = onBackClick) {
                        Icon(imageVector = Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back to Scanner")
                    }
                    Text(
                        text = "Settings & Preferences",
                        style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.SemiBold),
                        modifier = Modifier.padding(start = 4.dp)
                    )
                }
            }
        },
        bottomBar = {
            Column {
                BannerAdComposable(
                    canShowAd = true,
                    isPremiumUser = uiState.isPremiumUser,
                    adUnitId = uiState.bannerAdUnitId,
                    modifier = Modifier.fillMaxWidth()
                )
                ScannerBottomNavigation(
                    selectedTab = uiState.selectedTab,
                    onTabSelected = onNavigateToTab
                )
            }
        },
        containerColor = MaterialTheme.colorScheme.background,
        modifier = modifier.fillMaxSize()
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            when (uiState.activeSubScreen) {
                "ABOUT" -> AboutScreen(modifier = Modifier.fillMaxSize())
                else -> {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .verticalScroll(scrollState)
                            .padding(horizontal = Spacing.medium),
                        verticalArrangement = Arrangement.spacedBy(Spacing.small)
                    ) {
                        // Category 1: Theme & Display
                        SettingsCategoryHeader("APPEARANCE")
                        SettingsActionRow(
                            title = "Appearance Theme",
                            subtitle = when (uiState.preferences.themeMode) {
                                "LIGHT" -> "Light Mode"
                                "DARK" -> "Dark Mode"
                                else -> "Follow System Default"
                            },
                            icon = Icons.Default.ColorLens,
                            onClick = { viewModel.onEvent(SettingsUiEvent.OnShowThemeDialog) },
                            trailingText = uiState.preferences.themeMode
                        )

                        SettingsCategoryHeader("SCANNER")
                        SettingsToggleRow(title = "Beep on Scan", subtitle = "Play a confirmation sound", icon = Icons.AutoMirrored.Filled.VolumeUp, checked = uiState.preferences.beepOnScan, onCheckedChange = { viewModel.onEvent(SettingsUiEvent.OnBeepToggled(it)) })
                        SettingsToggleRow(title = "Vibrate on Scan", subtitle = "Vibrate after a successful scan", icon = Icons.Default.Vibration, checked = uiState.preferences.vibrateOnScan, onCheckedChange = { viewModel.onEvent(SettingsUiEvent.OnVibrateToggled(it)) })
                        SettingsToggleRow(title = "Auto Zoom", subtitle = "Zoom toward small codes", icon = Icons.Default.ZoomIn, checked = uiState.preferences.autoZoom, onCheckedChange = { viewModel.onEvent(SettingsUiEvent.OnAutoZoomToggled(it)) })
                        SettingsToggleRow(title = "Remember Flashlight", subtitle = "Keep your flashlight choice", icon = Icons.Default.FlashOn, checked = uiState.preferences.rememberFlashlightState, onCheckedChange = { viewModel.onEvent(SettingsUiEvent.OnRememberFlashlightToggled(it)) })

                        SettingsCategoryHeader("HISTORY")
                        SettingsActionRow("Export History", "Save your scan history as CSV", Icons.Default.FileDownload, onClick = { viewModel.onEvent(SettingsUiEvent.OnExportCsvClicked, context) })
                        SettingsActionRow("Delete Favorites", "Remove all saved favorites", Icons.Default.StarBorder, onClick = { viewModel.onEvent(SettingsUiEvent.OnDeleteFavoritesRequested) }, isDestructive = true)
                        SettingsActionRow("Clear Scan History", "Permanently delete local history", Icons.Default.DeleteForever, onClick = { viewModel.onEvent(SettingsUiEvent.OnClearHistoryRequested) }, isDestructive = true)

                        SettingsCategoryHeader("PRIVACY & SECURITY")
                        SettingsActionRow("Privacy Policy", "How SmartScan protects your information", Icons.Default.PrivacyTip, onClick = { tryLaunchIntent(context, Intent(Intent.ACTION_VIEW, Uri.parse("https://smartscansupport.github.io/privacy-policy/"))) })
                        SettingsCategoryHeader("SUPPORT")
                        SettingsActionRow("Contact Developer", "Get help or send feedback", Icons.Default.Email, onClick = { tryLaunchIntent(context, Intent(Intent.ACTION_SENDTO, Uri.parse("mailto:smartscansupport@gmail.com"))) })
                        SettingsActionRow("Rate App", "Rate SmartScan on Google Play", Icons.Default.RateReview, onClick = { tryLaunchIntent(context, Intent(Intent.ACTION_VIEW, Uri.parse("market://details?id=com.mtalha.smartscanner"))) })
                        SettingsActionRow("Share App", "Share SmartScan with friends", Icons.Default.Share, onClick = {
                            val share = Intent(Intent.ACTION_SEND).apply { type = "text/plain"; putExtra(Intent.EXTRA_TEXT, "Try SmartScan - QR & Barcode: https://play.google.com/store/apps/details?id=com.mtalha.smartscanner") }
                            tryLaunchIntent(context, Intent.createChooser(share, "Share SmartScan"))
                        })

                        SettingsCategoryHeader("ABOUT")
                        SettingsActionRow("About SmartScan", "Version 1.0.0", Icons.Default.Info, onClick = { viewModel.onEvent(SettingsUiEvent.OnSubScreenSelected("ABOUT")) })
                        Spacer(Modifier.height(Spacing.large))
                    }
                }
            }
        }
    }

    if (uiState.showThemeDialog) {
        ThemeSelectorDialog(
            currentTheme = uiState.preferences.themeMode,
            onThemeSelected = { viewModel.onEvent(SettingsUiEvent.OnThemeSelected(it)) },
            onDismiss = { viewModel.onEvent(SettingsUiEvent.OnDismissDialogs) }
        )
    }
    if (uiState.showClearHistoryConfirm) {
        AlertDialog(
            onDismissRequest = { viewModel.onEvent(SettingsUiEvent.OnDismissDialogs) },
            title = { Text("Clear Scan History?") },
            text = { Text("This permanently deletes all local scan records.") },
            confirmButton = { Button(onClick = { viewModel.onEvent(SettingsUiEvent.OnClearHistoryConfirmed) }, colors = ButtonDefaults.buttonColors(containerColor = ErrorRed)) { Text("Clear") } },
            dismissButton = { TextButton(onClick = { viewModel.onEvent(SettingsUiEvent.OnDismissDialogs) }) { Text("Cancel") } }
        )
    }
    if (uiState.showDeleteFavoritesConfirm) {
        AlertDialog(
            onDismissRequest = { viewModel.onEvent(SettingsUiEvent.OnDismissDialogs) },
            title = { Text("Delete Favorites?") },
            text = { Text("This permanently removes all saved favorites.") },
            confirmButton = { Button(onClick = { viewModel.onEvent(SettingsUiEvent.OnDeleteFavoritesConfirmed) }, colors = ButtonDefaults.buttonColors(containerColor = ErrorRed)) { Text("Delete") } },
            dismissButton = { TextButton(onClick = { viewModel.onEvent(SettingsUiEvent.OnDismissDialogs) }) { Text("Cancel") } }
        )
    }
}

private fun tryLaunchIntent(context: Context, intent: Intent) {
    try { context.startActivity(intent) } catch (_: Exception) { Toast.makeText(context, "No app available for this action", Toast.LENGTH_SHORT).show() }
}
