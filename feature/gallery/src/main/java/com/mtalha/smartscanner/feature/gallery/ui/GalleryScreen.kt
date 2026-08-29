package com.mtalha.smartscanner.feature.gallery.ui

import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.History
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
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
import com.mtalha.smartscanner.core.designsystem.theme.Spacing
import com.mtalha.smartscanner.feature.gallery.ui.components.GalleryPreviewCard
import com.mtalha.smartscanner.feature.gallery.ui.components.MultipleCodesSelectorModal
import com.mtalha.smartscanner.feature.scanner.ui.components.BannerAdComposable
import com.mtalha.smartscanner.feature.scanner.ui.components.DetectedResultBottomSheet

/**
 * Modern Material 3 Gallery Scanner Screen (`feature:gallery`).
 * Uses Android 13+ Photo Picker (`PickVisualMedia`) with fallback (`GetContent`)
 * without requiring any storage permissions. Connects to `GalleryScannerRepository` and reuses `DetectedResultBottomSheet`.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun GalleryScreen(
    onBackClick: () -> Unit,
    onHistoryClick: () -> Unit,
    onNavigateToTab: (com.mtalha.smartscanner.core.designsystem.components.NavigationTab) -> Unit = {},
    viewModel: GalleryViewModel = hiltViewModel(),
    modifier: Modifier = Modifier
) {
    val uiState by viewModel.uiState.collectAsState()
    val context = LocalContext.current

    LaunchedEffect(uiState.errorMessage) {
        uiState.errorMessage?.let { errorMsg ->
            Toast.makeText(context, errorMsg, Toast.LENGTH_SHORT).show()
            viewModel.onEvent(GalleryUiEvent.OnDismissError)
        }
    }

    // Android 13+ Photo Picker / older device fallback without storage permission requests
    val photoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            viewModel.onEvent(GalleryUiEvent.OnImageSelected(uri.toString()))
        } else {
            // Cancelling the system picker returns directly to the Scanner home screen.
            onBackClick()
        }
    }

    val fallbackPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri ->
        if (uri != null) {
            viewModel.onEvent(GalleryUiEvent.OnImageSelected(uri.toString()))
        } else {
            // Older Android picker cancellation follows the same clean return behavior.
            onBackClick()
        }
    }

    fun launchImagePicker() {
        if (ActivityResultContracts.PickVisualMedia.isPhotoPickerAvailable(context)) {
            photoPickerLauncher.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
        } else {
            fallbackPickerLauncher.launch("image/*")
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
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(onClick = onBackClick) {
                        Icon(imageVector = Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back to Scanner")
                    }
                    Text(
                        text = "Gallery Scanner",
                        style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.SemiBold)
                    )
                }
                IconButton(onClick = onHistoryClick) {
                    Icon(imageVector = Icons.Default.History, contentDescription = "Scan History", tint = MaterialTheme.colorScheme.onSurfaceVariant)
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
                    onTabSelected = { tab ->
                        if (tab != com.mtalha.smartscanner.core.designsystem.components.NavigationTab.GALLERY) {
                            viewModel.onEvent(GalleryUiEvent.OnSelectAnotherPhoto)
                        }
                        onNavigateToTab(tab)
                    }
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
            val selectedUri = uiState.selectedImageUri
            if (selectedUri == null) {
                // Gallery is entered through the direct Android picker. A clean empty surface
                // avoids a duplicate in-app Select Photo button behind system UI.
                Box(modifier = Modifier.fillMaxSize())
            } else {
                GalleryPreviewCard(
                    uriString = selectedUri,
                    isScanning = uiState.isScanning,
                    codesFoundCount = uiState.scanResults.size,
                    onSelectAnotherPhoto = { launchImagePicker() },
                    onShowResultsModal = {
                        viewModel.onEvent(
                            GalleryUiEvent.OnResultSelected(uiState.scanResults.first())
                        )
                    },
                    modifier = Modifier.fillMaxSize()
                )
            }
        }
    }

    uiState.activeResult?.let { scanResult ->
        DetectedResultBottomSheet(
            result = scanResult,
            isPremiumUser = uiState.isPremiumUser,
            adUnitId = uiState.bannerAdUnitId,
            onScanAnother = {
                // The explicit action means scan another Gallery image, so reopen the system picker.
                viewModel.onEvent(GalleryUiEvent.OnSelectAnotherPhoto)
                launchImagePicker()
            },
            onDismiss = {
                // Back/swipe dismiss exits the Gallery session cleanly to live Scanner home.
                viewModel.onEvent(GalleryUiEvent.OnSelectAnotherPhoto)
                onBackClick()
            }
        )
    }

    if (uiState.isMultipleCodesModalOpen && uiState.scanResults.size > 1) {
        MultipleCodesSelectorModal(
            results = uiState.scanResults,
            onSelectResult = { viewModel.onEvent(GalleryUiEvent.OnResultSelected(it)) },
            onDismiss = {
                viewModel.onEvent(GalleryUiEvent.OnSelectAnotherPhoto)
                onBackClick()
            }
        )
    }
}
