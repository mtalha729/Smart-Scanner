package com.mtalha.smartscanner.feature.history.ui.components

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.mtalha.smartscanner.core.designsystem.theme.PrimaryBlue
import com.mtalha.smartscanner.core.designsystem.theme.Spacing

data class HistoryFilterOption(val id: String, val label: String)

val historyFilterOptions = listOf(
    HistoryFilterOption("ALL", "All"),
    HistoryFilterOption("FAVORITES", "Favorites ⭐"),
    HistoryFilterOption("URL", "Links 🌐"),
    HistoryFilterOption("WIFI", "WiFi 📶"),
    HistoryFilterOption("CONTACT_INFO", "Contact 👤"),
    HistoryFilterOption("PHONE", "Phone 📞"),
    HistoryFilterOption("SMS", "SMS 💬"),
    HistoryFilterOption("EMAIL", "Email 📧"),
    HistoryFilterOption("GEO_LOCATION", "Location 📍"),
    HistoryFilterOption("CALENDAR_EVENT", "Calendar 📅"),
    HistoryFilterOption("TEXT", "Text 📄")
)

@Composable
fun HistoryFilterChips(
    selectedFilter: String,
    onFilterSelected: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(Spacing.small),
        verticalAlignment = Alignment.CenterVertically
    ) {
        historyFilterOptions.forEach { option ->
            val isSelected = option.id == selectedFilter
            FilterChip(
                selected = isSelected,
                onClick = { onFilterSelected(option.id) },
                label = {
                    Text(
                        text = option.label,
                        style = MaterialTheme.typography.labelMedium.copy(
                            fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Normal
                        )
                    )
                },
                shape = RoundedCornerShape(18.dp),
                colors = FilterChipDefaults.filterChipColors(
                    selectedContainerColor = PrimaryBlue.copy(alpha = 0.15f),
                    selectedLabelColor = PrimaryBlue,
                    containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                    labelColor = MaterialTheme.colorScheme.onSurfaceVariant
                ),
                border = FilterChipDefaults.filterChipBorder(
                    enabled = true,
                    selected = isSelected,
                    borderColor = if (isSelected) PrimaryBlue else MaterialTheme.colorScheme.outline.copy(alpha = 0.3f)
                ),
                modifier = Modifier.heightIn(min = 36.dp)
            )
        }
    }
}
