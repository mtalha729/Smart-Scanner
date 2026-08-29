package com.mtalha.smartscanner.feature.history.ui

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.SelectAll
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.mtalha.smartscanner.core.designsystem.theme.ErrorRed
import com.mtalha.smartscanner.core.designsystem.theme.PrimaryBlue
import com.mtalha.smartscanner.core.designsystem.theme.Spacing
import com.mtalha.smartscanner.feature.history.ui.components.ClearHistoryConfirmDialog
import com.mtalha.smartscanner.feature.history.ui.components.HistoryEmptyState
import com.mtalha.smartscanner.feature.history.ui.components.HistoryFilterChips
import com.mtalha.smartscanner.feature.history.ui.components.HistoryGroupHeader
import com.mtalha.smartscanner.feature.history.ui.components.HistoryItemCard
import com.mtalha.smartscanner.feature.history.ui.components.HistorySearchBar
import com.mtalha.smartscanner.feature.scanner.ui.components.BannerAdComposable
import com.mtalha.smartscanner.feature.scanner.ui.components.DetectedResultBottomSheet

/**
 * Modern Material 3 History Screen (feature:history).
 * Enforces Sprint 7 Scan History requirements (Search, Filter, Grouping by Today/Yesterday/Older,
 * Favorites, Multi-Select Deletion, and clear all with confirmation dialog).
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HistoryScreen(
    onBackClick: () -> Unit,
    viewModel: HistoryViewModel = hiltViewModel(),
    modifier: Modifier = Modifier
) {
    val uiState by viewModel.uiState.collectAsState()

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
                if (uiState.isSelectionMode) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        IconButton(onClick = { viewModel.onEvent(HistoryUiEvent.OnExitSelectionMode) }) {
                            Icon(imageVector = Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Exit selection")
                        }
                        Text(
                            text = "${uiState.selectedIds.size} Selected",
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold)
                        )
                    }
                    Row {
                        IconButton(onClick = { viewModel.onEvent(HistoryUiEvent.OnSelectAll) }) {
                            Icon(imageVector = Icons.Default.SelectAll, contentDescription = "Select all", tint = PrimaryBlue)
                        }
                        IconButton(onClick = { viewModel.onEvent(HistoryUiEvent.OnDeleteSelected) }) {
                            Icon(imageVector = Icons.Default.Delete, contentDescription = "Delete selected", tint = ErrorRed)
                        }
                    }
                } else {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        IconButton(onClick = onBackClick) {
                            Icon(imageVector = Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                        }
                        Text(
                            text = "Scan History",
                            style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.SemiBold)
                        )
                    }
                    if (uiState.totalCount > 0 || uiState.searchQuery.isNotEmpty() || uiState.selectedFilter != "ALL") {
                        IconButton(onClick = { viewModel.onEvent(HistoryUiEvent.OnClearAllRequested) }) {
                            Icon(imageVector = Icons.Default.DeleteOutline, contentDescription = "Clear all history", tint = ErrorRed)
                        }
                    }
                }
            }
        },
        bottomBar = {
            BannerAdComposable(
                canShowAd = true,
                isPremiumUser = uiState.isPremiumUser,
                adUnitId = uiState.bannerAdUnitId,
                modifier = Modifier.fillMaxWidth()
            )
        },
        containerColor = MaterialTheme.colorScheme.background,
        modifier = modifier.fillMaxSize()
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(horizontal = Spacing.medium)
        ) {
            Spacer(modifier = Modifier.height(4.dp))

            // 1. Search Bar
            HistorySearchBar(
                query = uiState.searchQuery,
                onQueryChanged = { viewModel.onEvent(HistoryUiEvent.OnSearchQueryChanged(it)) }
            )

            Spacer(modifier = Modifier.height(Spacing.mediumSmall))

            // 2. Filter Chips
            HistoryFilterChips(
                selectedFilter = uiState.selectedFilter,
                onFilterSelected = { viewModel.onEvent(HistoryUiEvent.OnFilterSelected(it)) }
            )

            Spacer(modifier = Modifier.height(Spacing.mediumSmall))

            // 3. Grouped History List / Loading / Empty State
            if (uiState.isLoading) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator(color = PrimaryBlue)
                }
            } else if (uiState.historyGroups.isEmpty()) {
                HistoryEmptyState(
                    isSearchingOrFiltering = uiState.searchQuery.isNotEmpty() || uiState.selectedFilter != "ALL"
                )
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    verticalArrangement = Arrangement.spacedBy(Spacing.small)
                ) {
                    uiState.historyGroups.forEach { group ->
                        item(key = "header_${group.title}") {
                            HistoryGroupHeader(title = group.title)
                        }
                        items(items = group.items, key = { it.id }) { item ->
                            HistoryItemCard(
                                item = item,
                                isSelectionMode = uiState.isSelectionMode,
                                isSelected = uiState.selectedIds.contains(item.id),
                                onItemClick = { viewModel.onEvent(HistoryUiEvent.OnItemClicked(item)) },
                                onItemLongClick = { viewModel.onEvent(HistoryUiEvent.OnItemLongClicked(item)) },
                                onToggleFavorite = { viewModel.onEvent(HistoryUiEvent.OnToggleFavorite(item)) }
                            )
                        }
                    }
                    item {
                        Spacer(modifier = Modifier.height(24.dp))
                    }
                }
            }
        }
    }

    if (uiState.showClearConfirmDialog) {
        ClearHistoryConfirmDialog(
            onConfirm = { viewModel.onEvent(HistoryUiEvent.OnClearAllConfirmed) },
            onDismiss = { viewModel.onEvent(HistoryUiEvent.OnClearAllDismissed) }
        )
    }

    uiState.activeDetailItem?.let { historyItem ->
        DetectedResultBottomSheet(
            result = historyItem.result,
            isPremiumUser = uiState.isPremiumUser,
            adUnitId = uiState.bannerAdUnitId,
            onScanAnother = { viewModel.onEvent(HistoryUiEvent.OnDismissDetailSheet) }
        )
    }
}
