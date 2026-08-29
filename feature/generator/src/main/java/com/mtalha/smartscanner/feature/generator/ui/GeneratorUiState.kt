package com.mtalha.smartscanner.feature.generator.ui

import android.graphics.Bitmap
import com.mtalha.smartscanner.core.designsystem.components.NavigationTab
import com.mtalha.smartscanner.domain.model.BarcodeGeneratorInput
import com.mtalha.smartscanner.domain.model.BarcodeGeneratorType
import com.mtalha.smartscanner.domain.model.GeneratorInput
import com.mtalha.smartscanner.domain.model.GeneratorType

/**
 * Immutable UI State for the QR + Barcode Generator Studio.
 * activeSection drives which tab (QR / Barcode) is visible.
 */
data class GeneratorUiState(
    // ── Section toggle ─────────────────────────────────────────
    val activeSection: GeneratorSection = GeneratorSection.QR,

    // ── QR state (unchanged) ───────────────────────────────────
    val selectedType: GeneratorType = GeneratorType.TEXT,
    val activeForm: GeneratorInput = GeneratorInput.TextForm(),
    val generatedBitmap: Bitmap? = null,
    val generatedPayload: String = "",
    val isGenerating: Boolean = false,

    // ── Barcode state (new) ────────────────────────────────────
    val selectedBarcodeType: BarcodeGeneratorType = BarcodeGeneratorType.CODE_128,
    val activeBarcodeForm: BarcodeGeneratorInput = BarcodeGeneratorInput.Code128Form(),
    val generatedBarcodeBitmap: Bitmap? = null,
    val generatedBarcodePayload: String = "",
    val isGeneratingBarcode: Boolean = false,

    // ── Shared ─────────────────────────────────────────────────
    val isSaving: Boolean = false,
    val errorMessage: String? = null,
    val successMessage: String? = null,
    val selectedTab: NavigationTab = NavigationTab.GENERATE,
    val isDarkTheme: Boolean = false,
    val isPremiumUser: Boolean = false,
    val bannerAdUnitId: String = ""
)

enum class GeneratorSection { QR, BARCODE }

sealed interface GeneratorUiEvent {
    // Section
    data class OnSectionSelected(val section: GeneratorSection) : GeneratorUiEvent

    // QR events (unchanged)
    data class OnTypeSelected(val type: GeneratorType) : GeneratorUiEvent
    data class OnInputChanged(val form: GeneratorInput) : GeneratorUiEvent
    data object OnGenerateClicked : GeneratorUiEvent
    data object OnSavePngClicked : GeneratorUiEvent
    data object OnShareClicked : GeneratorUiEvent
    data object OnCopyContentClicked : GeneratorUiEvent
    data object OnGenerateAnother : GeneratorUiEvent

    // Barcode events (new)
    data class OnBarcodeTypeSelected(val type: BarcodeGeneratorType) : GeneratorUiEvent
    data class OnBarcodeInputChanged(val form: BarcodeGeneratorInput) : GeneratorUiEvent
    data object OnGenerateBarcodeClicked : GeneratorUiEvent
    data object OnSaveBarcodePngClicked : GeneratorUiEvent
    data object OnShareBarcodeClicked : GeneratorUiEvent
    data object OnGenerateAnotherBarcode : GeneratorUiEvent

    // Shared
    data class OnTabSelected(val tab: NavigationTab) : GeneratorUiEvent
    data object OnThemeToggled : GeneratorUiEvent
    data object OnDismissMessage : GeneratorUiEvent
}
