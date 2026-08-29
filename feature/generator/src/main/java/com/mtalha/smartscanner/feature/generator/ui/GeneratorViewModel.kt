package com.mtalha.smartscanner.feature.generator.ui

import android.content.Context
import android.content.Intent
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.mtalha.smartscanner.core.common.HapticHelper
import com.mtalha.smartscanner.core.designsystem.components.NavigationTab
import com.mtalha.smartscanner.domain.manager.AdManager
import com.mtalha.smartscanner.domain.model.BarcodeContentType
import com.mtalha.smartscanner.domain.model.BarcodeFormatType
import com.mtalha.smartscanner.domain.model.BarcodeGeneratorInput
import com.mtalha.smartscanner.domain.model.BarcodeGeneratorType
import com.mtalha.smartscanner.domain.model.GeneratorInput
import com.mtalha.smartscanner.domain.model.GeneratorType
import com.mtalha.smartscanner.domain.model.ScanResult
import com.mtalha.smartscanner.domain.repository.QrGeneratorRepository
import com.mtalha.smartscanner.domain.repository.UserPreferencesRepository
import com.mtalha.smartscanner.domain.usecase.GenerateQrCodeUseCase
import com.mtalha.smartscanner.domain.usecase.SaveScanResultUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class GeneratorViewModel @Inject constructor(
    private val generateQrCodeUseCase: GenerateQrCodeUseCase,
    private val qrGeneratorRepository: QrGeneratorRepository,
    private val saveScanResultUseCase: SaveScanResultUseCase,
    private val userPreferencesRepository: UserPreferencesRepository,
    private val adManager: AdManager
) : ViewModel() {

    private val _uiState = MutableStateFlow(GeneratorUiState(bannerAdUnitId = adManager.getTestBannerAdId()))
    val uiState: StateFlow<GeneratorUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            userPreferencesRepository.userPreferencesFlow.collect { prefs ->
                val isDark = when (prefs.themeMode) {
                    "LIGHT" -> false
                    "DARK"  -> true
                    else    -> _uiState.value.isDarkTheme
                }
                _uiState.update { it.copy(isDarkTheme = isDark) }
            }
        }
        viewModelScope.launch {
            adManager.isPremiumUser.collect { isPremium ->
                _uiState.update { it.copy(isPremiumUser = isPremium) }
            }
        }
    }

    fun onEvent(event: GeneratorUiEvent, context: Context? = null) {
        when (event) {

            // ── Section toggle ──────────────────────────────────────────────
            is GeneratorUiEvent.OnSectionSelected -> {
                _uiState.update { it.copy(activeSection = event.section) }
            }

            // ── QR events (unchanged logic) ─────────────────────────────────
            is GeneratorUiEvent.OnTypeSelected -> {
                val defaultForm: GeneratorInput = when (event.type) {
                    GeneratorType.TEXT     -> GeneratorInput.TextForm()
                    GeneratorType.URL      -> GeneratorInput.UrlForm()
                    GeneratorType.WIFI     -> GeneratorInput.WifiForm()
                    GeneratorType.CONTACT  -> GeneratorInput.ContactForm()
                    GeneratorType.PHONE    -> GeneratorInput.PhoneForm()
                    GeneratorType.SMS      -> GeneratorInput.SmsForm()
                    GeneratorType.EMAIL    -> GeneratorInput.EmailForm()
                    GeneratorType.LOCATION -> GeneratorInput.LocationForm()
                    GeneratorType.CALENDAR -> GeneratorInput.CalendarForm()
                }
                _uiState.update {
                    it.copy(
                        selectedType   = event.type,
                        activeForm     = defaultForm,
                        generatedBitmap  = null,
                        generatedPayload = "",
                        errorMessage   = null,
                        successMessage = null
                    )
                }
            }

            is GeneratorUiEvent.OnInputChanged -> {
                _uiState.update { it.copy(activeForm = event.form) }
            }

            GeneratorUiEvent.OnGenerateClicked -> {
                val form = _uiState.value.activeForm
                if (!form.isValid()) {
                    _uiState.update { it.copy(errorMessage = "Please enter valid information to generate QR.") }
                    return
                }
                _uiState.update { it.copy(isGenerating = true, errorMessage = null) }
                viewModelScope.launch(Dispatchers.Default) {
                    val payload = form.toQrPayload()
                    val bitmap  = generateQrCodeUseCase(payload, 1024)
                    if (bitmap != null) {
                        _uiState.update {
                            it.copy(isGenerating = false, generatedBitmap = bitmap, generatedPayload = payload)
                        }
                        if (context != null) HapticHelper.vibrateSuccess(context)
                        val contentType = when (_uiState.value.selectedType) {
                            GeneratorType.TEXT     -> BarcodeContentType.TEXT
                            GeneratorType.URL      -> BarcodeContentType.URL
                            GeneratorType.WIFI     -> BarcodeContentType.WIFI
                            GeneratorType.CONTACT  -> BarcodeContentType.CONTACT_INFO
                            GeneratorType.PHONE    -> BarcodeContentType.PHONE
                            GeneratorType.SMS      -> BarcodeContentType.SMS
                            GeneratorType.EMAIL    -> BarcodeContentType.EMAIL
                            GeneratorType.LOCATION -> BarcodeContentType.GEO_LOCATION
                            GeneratorType.CALENDAR -> BarcodeContentType.CALENDAR_EVENT
                        }
                        saveScanResultUseCase(
                            ScanResult(
                                rawValue     = payload,
                                displayValue = payload,
                                format       = BarcodeFormatType.QR_CODE,
                                contentType  = contentType
                            ),
                            "GENERATE"
                        )
                    } else {
                        _uiState.update { it.copy(isGenerating = false, errorMessage = "Failed to generate QR code.") }
                    }
                }
            }

            GeneratorUiEvent.OnSavePngClicked -> {
                val bitmap = _uiState.value.generatedBitmap ?: return
                _uiState.update { it.copy(isSaving = true) }
                viewModelScope.launch(Dispatchers.IO) {
                    val filename = "SmartQR_${System.currentTimeMillis()}.png"
                    val success  = qrGeneratorRepository.saveQrImageToDevice(bitmap, filename)
                    _uiState.update {
                        it.copy(
                            isSaving       = false,
                            successMessage = if (success) "Image saved to Pictures/SmartScanner ✓" else null,
                            errorMessage   = if (!success) "Failed to save image. Please check storage permissions." else null
                        )
                    }
                }
            }

            GeneratorUiEvent.OnShareClicked -> {
                val bitmap = _uiState.value.generatedBitmap ?: return
                if (context == null) return
                viewModelScope.launch(Dispatchers.IO) {
                    val filename = "ShareQR_${System.currentTimeMillis()}.png"
                    val uri = qrGeneratorRepository.shareQrImage(bitmap, filename)
                    if (uri != null) {
                        val intent = Intent(Intent.ACTION_SEND).apply {
                            type = "image/png"
                            putExtra(Intent.EXTRA_STREAM, uri)
                            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                        }
                        context.startActivity(Intent.createChooser(intent, "Share QR Code via"))
                    } else {
                        _uiState.update { it.copy(errorMessage = "Could not prepare image for sharing") }
                    }
                }
            }

            GeneratorUiEvent.OnCopyContentClicked -> {
                if (context != null) {
                    val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as? android.content.ClipboardManager
                    clipboard?.setPrimaryClip(android.content.ClipData.newPlainText("QR Content", _uiState.value.generatedPayload))
                    HapticHelper.vibrateSuccess(context)
                    _uiState.update { it.copy(successMessage = "Content copied to clipboard") }
                }
            }

            GeneratorUiEvent.OnGenerateAnother -> {
                _uiState.update {
                    it.copy(generatedBitmap = null, generatedPayload = "", errorMessage = null, successMessage = null)
                }
            }

            // ── Barcode events (new) ────────────────────────────────────────
            is GeneratorUiEvent.OnBarcodeTypeSelected -> {
                val defaultForm: BarcodeGeneratorInput = when (event.type) {
                    BarcodeGeneratorType.CODE_128 -> BarcodeGeneratorInput.Code128Form()
                    BarcodeGeneratorType.EAN_13   -> BarcodeGeneratorInput.Ean13Form()
                    BarcodeGeneratorType.EAN_8    -> BarcodeGeneratorInput.Ean8Form()
                    BarcodeGeneratorType.UPC_A    -> BarcodeGeneratorInput.UpcAForm()
                    BarcodeGeneratorType.CODE_39  -> BarcodeGeneratorInput.Code39Form()
                    BarcodeGeneratorType.ITF      -> BarcodeGeneratorInput.ItfForm()
                }
                _uiState.update {
                    it.copy(
                        selectedBarcodeType    = event.type,
                        activeBarcodeForm      = defaultForm,
                        generatedBarcodeBitmap  = null,
                        generatedBarcodePayload = "",
                        errorMessage           = null,
                        successMessage         = null
                    )
                }
            }

            is GeneratorUiEvent.OnBarcodeInputChanged -> {
                _uiState.update { it.copy(activeBarcodeForm = event.form) }
            }

            GeneratorUiEvent.OnGenerateBarcodeClicked -> {
                val form = _uiState.value.activeBarcodeForm
                if (!form.isValid()) {
                    _uiState.update { it.copy(errorMessage = "Please enter valid data for this barcode type.") }
                    return
                }
                _uiState.update { it.copy(isGeneratingBarcode = true, errorMessage = null) }
                viewModelScope.launch(Dispatchers.Default) {
                    val payload = form.toPayload()
                    val bitmap  = qrGeneratorRepository.generateBarcodeBitmap(payload, form.type)
                    if (bitmap != null) {
                        _uiState.update {
                            it.copy(
                                isGeneratingBarcode    = false,
                                generatedBarcodeBitmap  = bitmap,
                                generatedBarcodePayload = payload
                            )
                        }
                        if (context != null) HapticHelper.vibrateSuccess(context)
                    } else {
                        _uiState.update {
                            it.copy(isGeneratingBarcode = false, errorMessage = "Failed to generate barcode. Check your input.")
                        }
                    }
                }
            }

            GeneratorUiEvent.OnSaveBarcodePngClicked -> {
                val bitmap = _uiState.value.generatedBarcodeBitmap ?: return
                _uiState.update { it.copy(isSaving = true) }
                viewModelScope.launch(Dispatchers.IO) {
                    val filename = "SmartBarcode_${System.currentTimeMillis()}.png"
                    val success  = qrGeneratorRepository.saveQrImageToDevice(bitmap, filename)
                    _uiState.update {
                        it.copy(
                            isSaving       = false,
                            successMessage = if (success) "Barcode saved to Pictures/SmartScanner ✓" else null,
                            errorMessage   = if (!success) "Failed to save barcode. Please check storage permissions." else null
                        )
                    }
                }
            }

            GeneratorUiEvent.OnShareBarcodeClicked -> {
                val bitmap = _uiState.value.generatedBarcodeBitmap ?: return
                if (context == null) return
                viewModelScope.launch(Dispatchers.IO) {
                    val filename = "ShareBarcode_${System.currentTimeMillis()}.png"
                    val uri = qrGeneratorRepository.shareQrImage(bitmap, filename)
                    if (uri != null) {
                        val intent = Intent(Intent.ACTION_SEND).apply {
                            type = "image/png"
                            putExtra(Intent.EXTRA_STREAM, uri)
                            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                        }
                        context.startActivity(Intent.createChooser(intent, "Share Barcode via"))
                    } else {
                        _uiState.update { it.copy(errorMessage = "Could not prepare barcode for sharing") }
                    }
                }
            }

            GeneratorUiEvent.OnGenerateAnotherBarcode -> {
                _uiState.update {
                    it.copy(
                        generatedBarcodeBitmap  = null,
                        generatedBarcodePayload = "",
                        errorMessage            = null,
                        successMessage          = null
                    )
                }
            }

            // ── Shared ──────────────────────────────────────────────────────
            is GeneratorUiEvent.OnTabSelected -> {
                _uiState.update { it.copy(selectedTab = event.tab) }
            }
            GeneratorUiEvent.OnThemeToggled -> {
                viewModelScope.launch(Dispatchers.IO) {
                    val nextTheme = if (_uiState.value.isDarkTheme) "LIGHT" else "DARK"
                    userPreferencesRepository.updateThemeMode(nextTheme)
                }
            }
            GeneratorUiEvent.OnDismissMessage -> {
                _uiState.update { it.copy(errorMessage = null, successMessage = null) }
            }
        }
    }

    /**
     * Explicitly recycle QR and barcode bitmaps when ViewModel is destroyed
     * (user leaves app or process is killed). Prevents bitmap memory from being
     * held in cached process state — required for Play's Feb 2027 bitmap memory thresholds.
     */
    override fun onCleared() {
        super.onCleared()
        _uiState.value.generatedBitmap?.recycle()
        _uiState.value.generatedBarcodeBitmap?.recycle()
        _uiState.update { it.copy(generatedBitmap = null, generatedBarcodeBitmap = null) }
    }
}
