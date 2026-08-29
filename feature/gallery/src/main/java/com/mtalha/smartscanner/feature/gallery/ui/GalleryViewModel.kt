package com.mtalha.smartscanner.feature.gallery.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.mtalha.smartscanner.core.designsystem.components.NavigationTab
import com.mtalha.smartscanner.domain.manager.AdManager
import com.mtalha.smartscanner.domain.model.GalleryScanResponse
import com.mtalha.smartscanner.domain.repository.UserPreferencesRepository
import com.mtalha.smartscanner.domain.usecase.SaveScanResultUseCase
import com.mtalha.smartscanner.domain.usecase.ScanGalleryImageUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class GalleryViewModel @Inject constructor(
    private val scanGalleryImageUseCase: ScanGalleryImageUseCase,
    private val saveScanResultUseCase: SaveScanResultUseCase,
    private val userPreferencesRepository: UserPreferencesRepository,
    private val adManager: AdManager
) : ViewModel() {

    private val _uiState = MutableStateFlow(GalleryUiState(bannerAdUnitId = adManager.getTestBannerAdId()))
    val uiState: StateFlow<GalleryUiState> = _uiState.asStateFlow()
    private var galleryScanJob: Job? = null

    init {
        viewModelScope.launch {
            userPreferencesRepository.userPreferencesFlow.collect { prefs ->
                val isDark = when (prefs.themeMode) {
                    "LIGHT" -> false
                    "DARK" -> true
                    else -> _uiState.value.isDarkTheme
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

    fun onEvent(event: GalleryUiEvent) {
        when (event) {
            is GalleryUiEvent.OnImageSelected -> {
                val uri = event.uriString
                if (uri == null) {
                    _uiState.update { it.copy(errorMessage = "No image selected.") }
                    return
                }

                _uiState.update {
                    it.copy(
                        selectedImageUri = uri,
                        isScanning = true,
                        errorMessage = null,
                        scanResults = emptyList(),
                        activeResult = null,
                        isMultipleCodesModalOpen = false
                    )
                }

                galleryScanJob?.cancel()
                galleryScanJob = viewModelScope.launch(Dispatchers.IO) {
                    when (val response = scanGalleryImageUseCase(uri)) {
                        is GalleryScanResponse.Success -> {
                            val results = response.results
                            if (results.size == 1) {
                                val singleResult = results.first()
                                saveScanResultUseCase(singleResult, "GALLERY")
                                _uiState.update {
                                    it.copy(
                                        isScanning = false,
                                        activeResult = singleResult,
                                        scanResults = results
                                    )
                                }
                            } else {
                                results.forEach { saveScanResultUseCase(it, "GALLERY") }
                                _uiState.update {
                                    it.copy(
                                        isScanning = false,
                                        scanResults = results,
                                        isMultipleCodesModalOpen = true
                                    )
                                }
                            }
                        }
                        GalleryScanResponse.NoCodeFound -> {
                            _uiState.update {
                                it.copy(
                                    isScanning = false,
                                    errorMessage = "No QR code or barcode found in the selected image."
                                )
                            }
                        }
                        GalleryScanResponse.CorruptedImage -> {
                            _uiState.update {
                                it.copy(
                                    isScanning = false,
                                    errorMessage = "Selected image is corrupted or cannot be decoded."
                                )
                            }
                        }
                        GalleryScanResponse.UnsupportedImage -> {
                            _uiState.update {
                                it.copy(
                                    isScanning = false,
                                    errorMessage = "Unsupported image format selected."
                                )
                            }
                        }
                        is GalleryScanResponse.Error -> {
                            _uiState.update {
                                it.copy(
                                    isScanning = false,
                                    errorMessage = response.message
                                )
                            }
                        }
                    }
                }
            }
            GalleryUiEvent.OnSelectAnotherPhoto -> {
                galleryScanJob?.cancel()
                _uiState.update {
                    it.copy(
                        selectedImageUri = null,
                        isScanning = false,
                        scanResults = emptyList(),
                        activeResult = null,
                        errorMessage = null,
                        isMultipleCodesModalOpen = false
                    )
                }
            }
            is GalleryUiEvent.OnResultSelected -> {
                _uiState.update {
                    it.copy(
                        activeResult = event.result,
                        isMultipleCodesModalOpen = false
                    )
                }
            }
            is GalleryUiEvent.OnTabSelected -> {
                _uiState.update { it.copy(selectedTab = event.tab) }
            }
            GalleryUiEvent.OnThemeToggled -> {
                viewModelScope.launch(Dispatchers.IO) {
                    val nextTheme = if (_uiState.value.isDarkTheme) "LIGHT" else "DARK"
                    userPreferencesRepository.updateThemeMode(nextTheme)
                }
            }
            GalleryUiEvent.OnDismissDetailSheet -> {
                _uiState.update { it.copy(activeResult = null) }
            }
            GalleryUiEvent.OnDismissError -> {
                _uiState.update { it.copy(errorMessage = null) }
            }
            GalleryUiEvent.OnDismissMultipleCodesModal -> {
                _uiState.update { it.copy(isMultipleCodesModalOpen = false) }
            }
        }
    }
}
