package com.mtalha.smartscanner.feature.history.ui

import com.mtalha.smartscanner.domain.model.ScanHistoryItem

data class HistoryGroup(
    val title: String, // "Today", "Yesterday", "Older"
    val items: List<ScanHistoryItem>
)

data class HistoryUiState(
    val searchQuery: String = "",
    val selectedFilter: String = "ALL",
    val historyGroups: List<HistoryGroup> = emptyList(),
    val totalCount: Int = 0,
    val isLoading: Boolean = true,
    val isSelectionMode: Boolean = false,
    val selectedIds: Set<String> = emptySet(),
    val showClearConfirmDialog: Boolean = false,
    val activeDetailItem: ScanHistoryItem? = null,
    val isPremiumUser: Boolean = false,
    val bannerAdUnitId: String = ""
)

sealed interface HistoryUiEvent {
    data class OnSearchQueryChanged(val query: String) : HistoryUiEvent
    data class OnFilterSelected(val filter: String) : HistoryUiEvent
    data class OnToggleFavorite(val item: ScanHistoryItem) : HistoryUiEvent
    data class OnDeleteItem(val item: ScanHistoryItem) : HistoryUiEvent
    data class OnItemClicked(val item: ScanHistoryItem) : HistoryUiEvent
    data class OnItemLongClicked(val item: ScanHistoryItem) : HistoryUiEvent
    data class OnSelectionToggled(val id: String) : HistoryUiEvent
    data object OnSelectAll : HistoryUiEvent
    data object OnExitSelectionMode : HistoryUiEvent
    data object OnDeleteSelected : HistoryUiEvent
    data object OnClearAllRequested : HistoryUiEvent
    data object OnClearAllConfirmed : HistoryUiEvent
    data object OnClearAllDismissed : HistoryUiEvent
    data object OnDismissDetailSheet : HistoryUiEvent
}
