package com.mtalha.smartscanner.feature.generator.ui

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.History
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.TabRowDefaults.SecondaryIndicator
import androidx.compose.material3.TabRowDefaults.tabIndicatorOffset
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.hilt.navigation.compose.hiltViewModel
import com.mtalha.smartscanner.core.designsystem.components.NavigationTab
import com.mtalha.smartscanner.core.designsystem.components.ScannerBottomNavigation
import com.mtalha.smartscanner.core.designsystem.theme.PrimaryBlue
import com.mtalha.smartscanner.core.designsystem.theme.Spacing
import com.mtalha.smartscanner.domain.model.BarcodeGeneratorType
import com.mtalha.smartscanner.feature.generator.ui.components.BarcodeFormInputs
import com.mtalha.smartscanner.feature.generator.ui.components.BarcodeTypePickerRow
import com.mtalha.smartscanner.feature.generator.ui.components.GeneratedBarcodeResultCard
import com.mtalha.smartscanner.feature.generator.ui.components.GeneratedQrResultCard
import com.mtalha.smartscanner.feature.generator.ui.components.GeneratorFormInputs
import com.mtalha.smartscanner.feature.generator.ui.components.GeneratorTypePickerRow
import com.mtalha.smartscanner.feature.scanner.ui.components.BannerAdComposable

/**
 * QR + Barcode Generator Studio.
 * Two tabs: "QR Code" (existing 9 types) and "Barcode" (6 linear barcode types).
 */
@Composable
fun GeneratorScreen(
    onBackClick: () -> Unit,
    onHistoryClick: () -> Unit,
    onNavigateToTab: (NavigationTab) -> Unit = {},
    viewModel: GeneratorViewModel = hiltViewModel(),
    modifier: Modifier = Modifier
) {
    val uiState by viewModel.uiState.collectAsState()
    val context = LocalContext.current

    // Storage permission for Android 9 and below (save to Pictures)
    val storagePermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            // Re-fire the correct save event based on active section
            if (uiState.activeSection == GeneratorSection.QR) {
                viewModel.onEvent(GeneratorUiEvent.OnSavePngClicked, context)
            } else {
                viewModel.onEvent(GeneratorUiEvent.OnSaveBarcodePngClicked, context)
            }
        } else {
            Toast.makeText(
                context,
                "Storage permission is required to save images on this device.",
                Toast.LENGTH_LONG
            ).show()
        }
    }

    // Helper: checks permission then fires the correct save event
    fun requestSaveWithPermission(event: GeneratorUiEvent) {
        if (Build.VERSION.SDK_INT <= Build.VERSION_CODES.P) {
            val granted = ContextCompat.checkSelfPermission(
                context, Manifest.permission.WRITE_EXTERNAL_STORAGE
            ) == PackageManager.PERMISSION_GRANTED
            if (granted) {
                viewModel.onEvent(event, context)
            } else {
                storagePermissionLauncher.launch(Manifest.permission.WRITE_EXTERNAL_STORAGE)
            }
        } else {
            viewModel.onEvent(event, context)
        }
    }

    LaunchedEffect(uiState.errorMessage, uiState.successMessage) {
        uiState.errorMessage?.let {
            Toast.makeText(context, it, Toast.LENGTH_SHORT).show()
            viewModel.onEvent(GeneratorUiEvent.OnDismissMessage)
        }
        uiState.successMessage?.let {
            Toast.makeText(context, it, Toast.LENGTH_SHORT).show()
            viewModel.onEvent(GeneratorUiEvent.OnDismissMessage)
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
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Back to Scanner"
                        )
                    }
                    Text(
                        text = "Generator Studio",
                        style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.SemiBold)
                    )
                }
                IconButton(onClick = onHistoryClick) {
                    Icon(
                        imageVector = Icons.Default.History,
                        contentDescription = "Scan History",
                        tint = MaterialTheme.colorScheme.onSurfaceVariant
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
                .padding(horizontal = Spacing.medium)
                .verticalScroll(rememberScrollState())
        ) {
            Spacer(modifier = Modifier.height(4.dp))

            // ── QR Code / Barcode section tab ──────────────────────────────
            val sectionIndex = if (uiState.activeSection == GeneratorSection.QR) 0 else 1
            TabRow(
                selectedTabIndex = sectionIndex,
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp)),
                containerColor = MaterialTheme.colorScheme.surfaceVariant,
                contentColor = PrimaryBlue,
                indicator = { tabPositions ->
                    SecondaryIndicator(
                        modifier = Modifier.tabIndicatorOffset(tabPositions[sectionIndex]),
                        color = PrimaryBlue
                    )
                }
            ) {
                Tab(
                    selected = uiState.activeSection == GeneratorSection.QR,
                    onClick = { viewModel.onEvent(GeneratorUiEvent.OnSectionSelected(GeneratorSection.QR)) },
                    text = {
                        Text(
                            "QR Code",
                            style = MaterialTheme.typography.labelLarge.copy(
                                fontWeight = if (uiState.activeSection == GeneratorSection.QR) FontWeight.Bold else FontWeight.Normal
                            )
                        )
                    }
                )
                Tab(
                    selected = uiState.activeSection == GeneratorSection.BARCODE,
                    onClick = { viewModel.onEvent(GeneratorUiEvent.OnSectionSelected(GeneratorSection.BARCODE)) },
                    text = {
                        Text(
                            "Barcode",
                            style = MaterialTheme.typography.labelLarge.copy(
                                fontWeight = if (uiState.activeSection == GeneratorSection.BARCODE) FontWeight.Bold else FontWeight.Normal
                            )
                        )
                    }
                )
            }

            Spacer(modifier = Modifier.height(Spacing.medium))

            // ── QR Code section ────────────────────────────────────────────
            if (uiState.activeSection == GeneratorSection.QR) {

                GeneratorTypePickerRow(
                    selectedType = uiState.selectedType,
                    onTypeSelected = { viewModel.onEvent(GeneratorUiEvent.OnTypeSelected(it)) }
                )

                Spacer(modifier = Modifier.height(Spacing.medium))

                val generatedBitmap = uiState.generatedBitmap
                if (generatedBitmap == null) {
                    GeneratorFormInputs(
                        activeForm = uiState.activeForm,
                        isGenerating = uiState.isGenerating,
                        onInputChanged = { viewModel.onEvent(GeneratorUiEvent.OnInputChanged(it)) },
                        onGenerateClicked = { viewModel.onEvent(GeneratorUiEvent.OnGenerateClicked, context) },
                        modifier = Modifier.fillMaxWidth()
                    )
                } else {
                    GeneratedQrResultCard(
                        bitmap = generatedBitmap,
                        type = uiState.selectedType,
                        payload = uiState.generatedPayload,
                        isSaving = uiState.isSaving,
                        onSavePng = { requestSaveWithPermission(GeneratorUiEvent.OnSavePngClicked) },
                        onShare = { viewModel.onEvent(GeneratorUiEvent.OnShareClicked, context) },
                        onCopyContent = { viewModel.onEvent(GeneratorUiEvent.OnCopyContentClicked, context) },
                        onGenerateAnother = { viewModel.onEvent(GeneratorUiEvent.OnGenerateAnother) },
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }

            // ── Barcode section ────────────────────────────────────────────
            if (uiState.activeSection == GeneratorSection.BARCODE) {

                BarcodeTypePickerRow(
                    selectedType = uiState.selectedBarcodeType,
                    onTypeSelected = { viewModel.onEvent(GeneratorUiEvent.OnBarcodeTypeSelected(it)) }
                )

                Spacer(modifier = Modifier.height(Spacing.medium))

                val barcodeBitmap = uiState.generatedBarcodeBitmap
                if (barcodeBitmap == null) {
                    BarcodeFormInputs(
                        activeForm = uiState.activeBarcodeForm,
                        isGenerating = uiState.isGeneratingBarcode,
                        onInputChanged = { viewModel.onEvent(GeneratorUiEvent.OnBarcodeInputChanged(it)) },
                        onGenerateClicked = { viewModel.onEvent(GeneratorUiEvent.OnGenerateBarcodeClicked, context) },
                        modifier = Modifier.fillMaxWidth()
                    )
                } else {
                    GeneratedBarcodeResultCard(
                        bitmap = barcodeBitmap,
                        type = uiState.selectedBarcodeType,
                        payload = uiState.generatedBarcodePayload,
                        isSaving = uiState.isSaving,
                        onSave = { requestSaveWithPermission(GeneratorUiEvent.OnSaveBarcodePngClicked) },
                        onShare = { viewModel.onEvent(GeneratorUiEvent.OnShareBarcodeClicked, context) },
                        onGenerateAnother = { viewModel.onEvent(GeneratorUiEvent.OnGenerateAnotherBarcode) },
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }

            Spacer(modifier = Modifier.height(Spacing.large))
        }
    }
}
