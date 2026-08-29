package com.mtalha.smartscanner.core.designsystem.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.mtalha.smartscanner.core.common.Constants
import com.mtalha.smartscanner.core.designsystem.theme.ScannerCorners
import com.mtalha.smartscanner.core.designsystem.theme.Spacing
import com.mtalha.smartscanner.domain.model.ScannerMode

/**
 * Mode Selector following exact Material 3, accessibility, and UI Excellence standards:
 * - Three options (`QR`, `Barcode`, `WiFi`) imported directly from Clean Architecture `domain.model.ScannerMode`.
 * - Minimum `Constants.MIN_TOUCH_TARGET_DP` (`48dp`) touch height for effortless one-handed reachability.
 * - Enforces TalkBack `Role.RadioButton` semantics for visually impaired navigation.
 * - Smooth 60 FPS selection color transitions (`Constants.ANIMATION_DURATION_FAST_MS`).
 */
@Stable
@Composable
fun ScannerSegmentedControl(
    selectedMode: ScannerMode,
    onModeSelected: (ScannerMode) -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .heightIn(min = Constants.MIN_TOUCH_TARGET_DP.dp)
            .clip(RoundedCornerShape(24.dp))
            .background(MaterialTheme.colorScheme.surfaceVariant)
            .padding(4.dp),
        horizontalArrangement = Arrangement.spacedBy(4.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        ScannerMode.entries.forEach { mode ->
            val isSelected = mode == selectedMode
            val backgroundColor by animateColorAsState(
                targetValue = if (isSelected) MaterialTheme.colorScheme.surface else MaterialTheme.colorScheme.surfaceVariant,
                animationSpec = tween(durationMillis = Constants.ANIMATION_DURATION_FAST_MS, easing = FastOutSlowInEasing),
                label = "SegmentBackgroundAnimation"
            )
            val textColor by animateColorAsState(
                targetValue = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                animationSpec = tween(durationMillis = Constants.ANIMATION_DURATION_FAST_MS, easing = FastOutSlowInEasing),
                label = "SegmentTextAnimation"
            )

            Box(
                modifier = Modifier
                    .weight(1f)
                    .heightIn(min = 40.dp)
                    .clip(ScannerCorners.SegmentedControl)
                    .background(backgroundColor)
                    .clickable { onModeSelected(mode) }
                    .semantics {
                        role = Role.RadioButton
                        contentDescription = "${mode.title} scanning mode"
                    }
                    .padding(horizontal = Spacing.small, vertical = Spacing.small),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = mode.title,
                    style = MaterialTheme.typography.labelLarge.copy(
                        fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Medium
                    ),
                    color = textColor
                )
            }
        }
    }
}
