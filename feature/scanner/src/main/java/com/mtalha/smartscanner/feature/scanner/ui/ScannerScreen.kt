package com.mtalha.smartscanner.feature.scanner.ui

import android.Manifest
import android.app.Activity
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.provider.Settings
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLifecycleOwner
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import com.mtalha.smartscanner.core.designsystem.components.ScannerBottomNavigation
import com.mtalha.smartscanner.core.designsystem.theme.Spacing
import com.mtalha.smartscanner.feature.scanner.ui.components.BannerAdComposable
import com.mtalha.smartscanner.feature.scanner.ui.components.CameraPreviewContainer
import com.mtalha.smartscanner.feature.scanner.ui.components.DetectedResultBottomSheet
import com.mtalha.smartscanner.feature.scanner.ui.components.StatusCapsule
import com.mtalha.smartscanner.feature.scanner.ui.components.TopOverlayBar
import com.mtalha.smartscanner.feature.scanner.ui.components.ZoomControlBar

/**
 * Main Home Screen (`feature:scanner`).
 * Automated Clean Architecture (`No Mode Selection Menu & No Gallery Duplicate on Top Bar`):
 * - Edge-to-Edge full-screen hero camera viewfinder.
 * - Floating transparent top bar with menu (`≡`), torch (`⚡`) and camera lens switch (`🔄`).
 * - Universal ML Kit vision engine automatically detects and classifies any QR/Barcode/WiFi payload immediately.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ScannerScreen(
    onOpenDrawer: () -> Unit = {},
    onGalleryClick: () -> Unit = {},
    onNavigateToTab: (com.mtalha.smartscanner.core.designsystem.components.NavigationTab) -> Unit = {},
    viewModel: ScannerViewModel = hiltViewModel(),
    modifier: Modifier = Modifier
) {
    val uiState by viewModel.uiState.collectAsState()
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    var initialCameraRequestStarted by rememberSaveable { mutableStateOf(false) }
    var isCameraPermissionDialogVisible by rememberSaveable { mutableStateOf(false) }
    LaunchedEffect(uiState.errorMessage) {
        uiState.errorMessage?.let { errorMsg ->
            Toast.makeText(context, errorMsg, Toast.LENGTH_SHORT).show()
            viewModel.onEvent(ScannerUiEvent.OnDismissError)
        }
    }

    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { isGranted ->
        isCameraPermissionDialogVisible = false
        if (isGranted) {
            viewModel.onEvent(ScannerUiEvent.OnPermissionGranted)
        } else {
            val activity = context as? Activity
            val shouldShowRationale = activity?.let {
                ActivityCompat.shouldShowRequestPermissionRationale(it, Manifest.permission.CAMERA)
            } ?: true

            if (!shouldShowRationale) {
                viewModel.onEvent(ScannerUiEvent.OnPermissionPermanentlyDenied)
            } else {
                viewModel.onEvent(ScannerUiEvent.OnPermissionDenied)
            }
        }
    }

    // The Scanner tab is the app's primary action. Android shows its normal permission sheet
    // once on first launch; denial remains fully user-controlled via the preview permission card.
    LaunchedEffect(uiState.hasCameraPermission, uiState.isPermissionPermanentlyDenied) {
        val hasPermission = ContextCompat.checkSelfPermission(context, Manifest.permission.CAMERA) == PackageManager.PERMISSION_GRANTED
        if (!hasPermission && !initialCameraRequestStarted && !uiState.isPermissionPermanentlyDenied) {
            initialCameraRequestStarted = true
            isCameraPermissionDialogVisible = true
            permissionLauncher.launch(Manifest.permission.CAMERA)
        }
    }

    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                val hasPerm = ContextCompat.checkSelfPermission(
                    context,
                    Manifest.permission.CAMERA
                ) == PackageManager.PERMISSION_GRANTED
                if (hasPerm) {
                    viewModel.onEvent(ScannerUiEvent.OnPermissionGranted)
                }

                (context as? Activity)?.let { activity ->
                    viewModel.gatherConsentAndInitAds(activity)
                }
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
        }
    }

    Scaffold(
        bottomBar = {
            Column {
                BannerAdComposable(
                    canShowAd = uiState.canShowAd,
                    isPremiumUser = uiState.isPremiumUser,
                    adUnitId = uiState.bannerAdUnitId,
                    modifier = Modifier.fillMaxWidth()
                )
                ScannerBottomNavigation(
                    selectedTab = uiState.selectedTab,
                    onTabSelected = { tab ->
                        if (tab == com.mtalha.smartscanner.core.designsystem.components.NavigationTab.GALLERY) {
                            onGalleryClick()
                        } else {
                            onNavigateToTab(tab)
                        }
                    }
                )
            }
        },
        containerColor = MaterialTheme.colorScheme.background,
        modifier = modifier.fillMaxSize()
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(
                    top = innerPadding.calculateTopPadding(),
                    bottom = innerPadding.calculateBottomPadding()
                )
        ) {
            // 1. Full-Screen Hero Viewfinder (Edge-to-Edge) with universal automatic code recognition
            CameraPreviewContainer(
                hasPermission = uiState.hasCameraPermission,
                isPermanentlyDenied = uiState.isPermissionPermanentlyDenied,
                isFlashOn = uiState.isFlashOn,
                isFrontCamera = uiState.isFrontCamera,
                isDetected = uiState.isScanSuccessFlash,
                isCodeCandidateVisible = uiState.isCodeCandidateVisible,
                isScanFinishing = uiState.isScanFinishing,
                onScanSweepFinished = { viewModel.onEvent(ScannerUiEvent.OnScanSweepCompleted) },
                scannerMode = uiState.selectedMode,
                cameraManager = viewModel.cameraManager,
                imageAnalyzer = viewModel.scannerManager.getImageAnalyzer(),
                showPermissionCard = !isCameraPermissionDialogVisible,
                onRequestPermission = {
                    isCameraPermissionDialogVisible = true
                    permissionLauncher.launch(Manifest.permission.CAMERA)
                },
                onOpenSettings = { openSystemAppSettings(context) },
                modifier = Modifier
                    .fillMaxWidth()
                    .fillMaxHeight(0.91f)
                    .clickable { viewModel.cameraManager.startAutoFocus() }
            )

            // 2. Minimal floating top controls: menu, flashlight, and camera switch.
            TopOverlayBar(
                isFlashOn = uiState.isFlashOn,
                hasFlashUnit = uiState.hasFlashUnit,
                onMenuClick = onOpenDrawer,
                onFlashToggle = { viewModel.onEvent(ScannerUiEvent.OnFlashToggled) },
                onFlipCamera = { viewModel.onEvent(ScannerUiEvent.OnFlipCamera) },
                modifier = Modifier.align(Alignment.TopCenter)
            )

            // 3. Overlaid bottom controls: scanner guidance and interactive zoom.
            Column(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .fillMaxWidth()
                    .padding(horizontal = Spacing.medium, vertical = Spacing.medium),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(Spacing.mediumSmall)
            ) {
                StatusCapsule(status = uiState.scannerStatus)

                if (uiState.hasCameraPermission && !uiState.isPermissionPermanentlyDenied) {
                    ZoomControlBar(
                        zoomRatio = uiState.zoomRatio,
                        onZoomChange = { viewModel.onEvent(ScannerUiEvent.OnZoomChanged(it)) },
                        onZoomOut = { viewModel.onEvent(ScannerUiEvent.OnZoomOut) },
                        onZoomIn = { viewModel.onEvent(ScannerUiEvent.OnZoomIn) },
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }
        }
    }

    uiState.detectedResult?.let { scanResult ->
        DetectedResultBottomSheet(
            result = scanResult,
            isPremiumUser = uiState.isPremiumUser,
            adUnitId = uiState.bannerAdUnitId,
            onScanAnother = { viewModel.onEvent(ScannerUiEvent.OnScanAnother) }
        )
    }
}

private fun openSystemAppSettings(context: Context) {
    val intent = Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS).apply {
        data = Uri.fromParts("package", context.packageName, null)
    }
    context.startActivity(intent)
}
