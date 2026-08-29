package com.mtalha.smartscanner.feature.history.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.mtalha.smartscanner.domain.manager.AdManager
import com.mtalha.smartscanner.domain.model.ScanHistoryItem
import com.mtalha.smartscanner.domain.usecase.GetHistoryUseCase
import com.mtalha.smartscanner.domain.usecase.ManageHistoryUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.util.Calendar
import javax.inject.Inject

@HiltViewModel
class HistoryViewModel @Inject constructor(
    private val getHistoryUseCase: GetHistoryUseCase,
    private val manageHistoryUseCase: ManageHistoryUseCase,
    private val adManager: AdManager
) : ViewModel() {

    private val _searchQuery = MutableStateFlow("")
    private val _selectedFilter = MutableStateFlow("ALL")
    private val _uiControlState = MutableStateFlow(HistoryUiState(bannerAdUnitId = adManager.getTestBannerAdId()))

    init {
        viewModelScope.launch {
            adManager.isPremiumUser.collect { isPremium ->
                _uiControlState.update { it.copy(isPremiumUser = isPremium) }
            }
        }
    }

    @OptIn(ExperimentalCoroutinesApi::class)
    private val _historyItems = combine(_searchQuery, _selectedFilter) { query, filter ->
        Pair(query, filter)
    }.flatMapLatest { (query, filter) ->
        val onlyFavs = filter == "FAVORITES"
        val filterArg = if (onlyFavs) "ALL" else filter
        getHistoryUseCase(searchQuery = query, filterType = filterArg, onlyFavorites = onlyFavs)
    }

    val uiState: StateFlow<HistoryUiState> = combine(
        _uiControlState,
        _historyItems,
        _searchQuery,
        _selectedFilter
    ) { controlState, items, query, filter ->
        val grouped = groupItemsByDate(items)
        controlState.copy(
            searchQuery = query,
            selectedFilter = filter,
            historyGroups = grouped,
            totalCount = items.size,
            isLoading = false
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = HistoryUiState(isLoading = true)
    )

    fun onEvent(event: HistoryUiEvent) {
        when (event) {
            is HistoryUiEvent.OnSearchQueryChanged -> {
                _searchQuery.value = event.query
            }
            is HistoryUiEvent.OnFilterSelected -> {
                _selectedFilter.value = event.filter
            }
            is HistoryUiEvent.OnToggleFavorite -> {
                viewModelScope.launch(Dispatchers.IO) {
                    manageHistoryUseCase.toggleFavorite(event.item.id, !event.item.isFavorite)
                }
            }
            is HistoryUiEvent.OnDeleteItem -> {
                viewModelScope.launch(Dispatchers.IO) {
                    manageHistoryUseCase.deleteScan(event.item.id)
                }
            }
            is HistoryUiEvent.OnItemClicked -> {
                if (_uiControlState.value.isSelectionMode) {
                    toggleSelection(event.item.id)
                } else {
                    _uiControlState.update { it.copy(activeDetailItem = event.item) }
                }
            }
            is HistoryUiEvent.OnItemLongClicked -> {
                if (!_uiControlState.value.isSelectionMode) {
                    _uiControlState.update {
                        it.copy(
                            isSelectionMode = true,
                            selectedIds = setOf(event.item.id)
                        )
                    }
                } else {
                    toggleSelection(event.item.id)
                }
            }
            is HistoryUiEvent.OnSelectionToggled -> {
                toggleSelection(event.id)
            }
            HistoryUiEvent.OnSelectAll -> {
                val allIds = uiState.value.historyGroups.flatMap { group ->
                    group.items.map { it.id }
                }.toSet()
                _uiControlState.update { it.copy(selectedIds = allIds) }
            }
            HistoryUiEvent.OnExitSelectionMode -> {
                _uiControlState.update {
                    it.copy(
                        isSelectionMode = false,
                        selectedIds = emptySet()
                    )
                }
            }
            HistoryUiEvent.OnDeleteSelected -> {
                val toDelete = _uiControlState.value.selectedIds.toList()
                if (toDelete.isNotEmpty()) {
                    viewModelScope.launch(Dispatchers.IO) {
                        manageHistoryUseCase.deleteScans(toDelete)
                    }
                    _uiControlState.update {
                        it.copy(
                            isSelectionMode = false,
                            selectedIds = emptySet()
                        )
                    }
                }
            }
            HistoryUiEvent.OnClearAllRequested -> {
                _uiControlState.update { it.copy(showClearConfirmDialog = true) }
            }
            HistoryUiEvent.OnClearAllConfirmed -> {
                viewModelScope.launch(Dispatchers.IO) {
                    manageHistoryUseCase.clearAll()
                }
                _uiControlState.update {
                    it.copy(
                        showClearConfirmDialog = false,
                        isSelectionMode = false,
                        selectedIds = emptySet()
                    )
                }
            }
            HistoryUiEvent.OnClearAllDismissed -> {
                _uiControlState.update { it.copy(showClearConfirmDialog = false) }
            }
            HistoryUiEvent.OnDismissDetailSheet -> {
                _uiControlState.update { it.copy(activeDetailItem = null) }
            }
        }
    }

    private fun toggleSelection(id: String) {
        val current = _uiControlState.value.selectedIds
        val next = if (current.contains(id)) current - id else current + id
        if (next.isEmpty()) {
            _uiControlState.update { it.copy(isSelectionMode = false, selectedIds = emptySet()) }
        } else {
            _uiControlState.update { it.copy(selectedIds = next) }
        }
    }

    private fun groupItemsByDate(items: List<ScanHistoryItem>): List<HistoryGroup> {
        if (items.isEmpty()) return emptyList()

        val now = Calendar.getInstance()
        val startOfToday = now.apply {
            set(Calendar.HOUR_OF_DAY, 0)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }.timeInMillis

        val startOfYesterday = Calendar.getInstance().apply {
            timeInMillis = startOfToday
            add(Calendar.DAY_OF_YEAR, -1)
        }.timeInMillis

        val todayList = mutableListOf<ScanHistoryItem>()
        val yesterdayList = mutableListOf<ScanHistoryItem>()
        val olderList = mutableListOf<ScanHistoryItem>()

        for (item in items) {
            val ts = item.result.timestamp
            if (ts >= startOfToday) {
                todayList.add(item)
            } else if (ts >= startOfYesterday) {
                yesterdayList.add(item)
            } else {
                olderList.add(item)
            }
        }

        val groups = mutableListOf<HistoryGroup>()
        if (todayList.isNotEmpty()) groups.add(HistoryGroup("Today", todayList))
        if (yesterdayList.isNotEmpty()) groups.add(HistoryGroup("Yesterday", yesterdayList))
        if (olderList.isNotEmpty()) groups.add(HistoryGroup("Older", olderList))

        return groups
    }
}
