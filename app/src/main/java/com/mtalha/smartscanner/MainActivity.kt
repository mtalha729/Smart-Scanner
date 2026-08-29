package com.mtalha.smartscanner

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DrawerValue
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalNavigationDrawer
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberDrawerState
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.mtalha.smartscanner.core.designsystem.theme.PrimaryBlue
import com.mtalha.smartscanner.core.designsystem.theme.ScannerCorners
import androidx.hilt.navigation.compose.hiltViewModel
import com.mtalha.smartscanner.core.designsystem.components.NavigationTab
import com.mtalha.smartscanner.core.designsystem.theme.SmartScannerTheme
import com.mtalha.smartscanner.feature.gallery.ui.GalleryScreen
import com.mtalha.smartscanner.feature.gallery.ui.GalleryUiEvent
import com.mtalha.smartscanner.feature.gallery.ui.GalleryViewModel
import com.mtalha.smartscanner.feature.generator.ui.GeneratorScreen
import com.mtalha.smartscanner.feature.history.ui.HistoryScreen
import com.mtalha.smartscanner.feature.scanner.ui.ScannerScreen
import com.mtalha.smartscanner.feature.scanner.ui.ScannerViewModel
import com.mtalha.smartscanner.feature.settings.ui.SettingsScreen
import com.mtalha.smartscanner.feature.settings.ui.SettingsUiEvent
import com.mtalha.smartscanner.feature.settings.ui.SettingsViewModel
import com.mtalha.smartscanner.navigation.ScannerNavigationDrawerContent
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.launch

/**
 * Main Single-Activity entry point for SmartScan - QR & Barcode.
 * Upgraded with full-screen edge-to-edge camera layout and Material 3 ModalNavigationDrawer
 * matching the exact speed, aesthetics, and options of the #1 Google Play app.
 */
@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            val scannerViewModel: ScannerViewModel = hiltViewModel()
            val galleryViewModel: GalleryViewModel = hiltViewModel()
            val settingsViewModel: SettingsViewModel = hiltViewModel()

            val scannerUiState by scannerViewModel.uiState.collectAsState()
            val settingsUiState by settingsViewModel.uiState.collectAsState()

            var currentScreen by remember { mutableStateOf("SCANNER") }
            var showExitConfirmation by rememberSaveable { mutableStateOf(false) }
            val context = LocalContext.current
            val galleryPicker = rememberLauncherForActivityResult(
                contract = ActivityResultContracts.PickVisualMedia()
            ) { uri ->
                if (uri != null) {
                    galleryViewModel.onEvent(GalleryUiEvent.OnImageSelected(uri.toString()))
                    currentScreen = "GALLERY"
                }
            }
            val galleryFallbackPicker = rememberLauncherForActivityResult(
                contract = ActivityResultContracts.GetContent()
            ) { uri ->
                if (uri != null) {
                    galleryViewModel.onEvent(GalleryUiEvent.OnImageSelected(uri.toString()))
                    currentScreen = "GALLERY"
                }
            }
            fun openGalleryPicker() {
                if (ActivityResultContracts.PickVisualMedia.isPhotoPickerAvailable(context)) {
                    galleryPicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                } else {
                    galleryFallbackPicker.launch("image/*")
                }
            }
            val drawerState = rememberDrawerState(initialValue = DrawerValue.Closed)
            val coroutineScope = rememberCoroutineScope()

            fun navigateToTab(tab: NavigationTab) {
                // Keep one authoritative selected-tab value for the scanner home. This prevents
                // a previous tab from remaining highlighted when users return with one tap.
                scannerViewModel.onEvent(
                    com.mtalha.smartscanner.feature.scanner.ui.ScannerUiEvent.OnTabSelected(tab)
                )
                // Gallery opens the Android picker directly. The Gallery screen is shown only
                // after an image is selected, avoiding an intermediate empty-screen flash.
                if (tab == NavigationTab.GALLERY) {
                    galleryViewModel.onEvent(GalleryUiEvent.OnSelectAnotherPhoto)
                    openGalleryPicker()
                    return
                }
                currentScreen = when (tab) {
                    NavigationTab.SCANNER -> "SCANNER"
                    NavigationTab.GALLERY -> "GALLERY"
                    NavigationTab.GENERATE -> "GENERATE"
                    NavigationTab.SETTINGS -> "SETTINGS"
                }
            }

            val themePreference = settingsUiState.preferences.themeMode
            val isDark = when (themePreference) {
                "LIGHT" -> false
                "DARK" -> true
                else -> isSystemInDarkTheme() || scannerUiState.isDarkTheme
            }

            SmartScannerTheme(darkTheme = isDark) {
                BackHandler {
                    when {
                        drawerState.isOpen -> coroutineScope.launch { drawerState.close() }
                        showExitConfirmation -> showExitConfirmation = false
                        currentScreen == "SCANNER" -> showExitConfirmation = true
                        else -> {
                            currentScreen = "SCANNER"
                            scannerViewModel.onEvent(
                                com.mtalha.smartscanner.feature.scanner.ui.ScannerUiEvent.OnTabSelected(
                                    NavigationTab.SCANNER
                                )
                            )
                        }
                    }
                }

                ModalNavigationDrawer(
                    drawerState = drawerState,
                    drawerContent = {
                        ScannerNavigationDrawerContent(
                            currentScreen = currentScreen,
                            onNavigateTo = { screen, subArg ->
                                if (screen == "GALLERY") {
                                    galleryViewModel.onEvent(GalleryUiEvent.OnSelectAnotherPhoto)
                                    openGalleryPicker()
                                } else {
                                    currentScreen = screen
                                }
                                coroutineScope.launch { drawerState.close() }
                                if (screen == "SETTINGS" && subArg != null) {
                                    settingsViewModel.onEvent(SettingsUiEvent.OnSubScreenSelected(subArg))
                                } else if (screen == "SETTINGS") {
                                    settingsViewModel.onEvent(SettingsUiEvent.OnSubScreenSelected(null))
                                }
                            }
                        )
                    }
                ) {
                    when (currentScreen) {
                        "SCANNER" -> {
                            ScannerScreen(
                                onOpenDrawer = { coroutineScope.launch { drawerState.open() } },
                                onGalleryClick = { openGalleryPicker() },
                                onNavigateToTab = ::navigateToTab,
                                viewModel = scannerViewModel
                            )
                        }
                        "GALLERY" -> {
                            GalleryScreen(
                                onBackClick = {
                                    galleryViewModel.onEvent(GalleryUiEvent.OnSelectAnotherPhoto)
                                    currentScreen = "SCANNER"
                                    scannerViewModel.onEvent(com.mtalha.smartscanner.feature.scanner.ui.ScannerUiEvent.OnTabSelected(NavigationTab.SCANNER))
                                },
                                onHistoryClick = {
                                    galleryViewModel.onEvent(GalleryUiEvent.OnSelectAnotherPhoto)
                                    currentScreen = "HISTORY"
                                },
                                onNavigateToTab = ::navigateToTab,
                                viewModel = galleryViewModel
                            )
                        }
                        "GENERATE" -> {
                            GeneratorScreen(
                                onBackClick = {
                                    currentScreen = "SCANNER"
                                    scannerViewModel.onEvent(com.mtalha.smartscanner.feature.scanner.ui.ScannerUiEvent.OnTabSelected(NavigationTab.SCANNER))
                                },
                                onHistoryClick = { currentScreen = "HISTORY" },
                                onNavigateToTab = ::navigateToTab
                            )
                        }
                        "SETTINGS" -> {
                            SettingsScreen(
                                onBackClick = {
                                    currentScreen = "SCANNER"
                                    scannerViewModel.onEvent(com.mtalha.smartscanner.feature.scanner.ui.ScannerUiEvent.OnTabSelected(NavigationTab.SCANNER))
                                },
                                onNavigateToTab = ::navigateToTab,
                                viewModel = settingsViewModel
                            )
                        }
                        "HISTORY" -> {
                            HistoryScreen(
                                onBackClick = { currentScreen = "SCANNER" }
                            )
                        }
                    }
                }

                if (showExitConfirmation) {
                    AlertDialog(
                        onDismissRequest = { showExitConfirmation = false },
                        title = {
                            Text(
                                text = "Exit SmartScan - QR & Barcode?",
                                style = MaterialTheme.typography.headlineSmall
                            )
                        },
                        text = {
                            Text(
                                text = "Are you sure you want to exit SmartScan - QR & Barcode?",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        },
                        confirmButton = {
                            Button(
                                onClick = { this@MainActivity.finish() },
                                shape = ScannerCorners.Button,
                                colors = ButtonDefaults.buttonColors(containerColor = PrimaryBlue)
                            ) {
                                Text("Exit")
                            }
                        },
                        dismissButton = {
                            TextButton(
                                onClick = { showExitConfirmation = false },
                                shape = ScannerCorners.Button
                            ) {
                                Text("Cancel", color = PrimaryBlue)
                            }
                        },
                        shape = RoundedCornerShape(28.dp),
                        containerColor = MaterialTheme.colorScheme.surface
                    )
                }
            }
        }
    }
}
