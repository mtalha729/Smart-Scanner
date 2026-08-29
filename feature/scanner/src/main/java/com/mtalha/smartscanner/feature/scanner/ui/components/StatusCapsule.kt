package com.mtalha.smartscanner.feature.scanner.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.mtalha.smartscanner.core.common.Constants
import com.mtalha.smartscanner.core.designsystem.theme.ErrorRed
import com.mtalha.smartscanner.core.designsystem.theme.PrimaryBlue
import com.mtalha.smartscanner.core.designsystem.theme.ScannerCorners
import com.mtalha.smartscanner.core.designsystem.theme.Spacing
import com.mtalha.smartscanner.core.designsystem.theme.SuccessGreen
import com.mtalha.smartscanner.core.designsystem.theme.WarningYellow
import com.mtalha.smartscanner.domain.model.ScannerStatus

/**
 * Intelligent Status Capsule following Sprint 12A Guidance & Accessibility specifications:
 * - Displays concise guidance (`Move Closer`, `Hold Steady`, `Low Light • Turn On Flash`).
 * - Enforces TalkBack polite live region announcements (`liveRegion = LiveRegionMode.Polite`)
 *   so visually impaired users receive spoken guidance while scanning.
 * - Enforces `@Stable` Compose optimization (`Constants.ANIMATION_DURATION_FAST_MS` transition).
 */
@Stable
@Composable
fun StatusCapsule(
    status: ScannerStatus,
    modifier: Modifier = Modifier
) {
    val indicatorColor: Color by animateColorAsState(
        targetValue = when (status) {
            ScannerStatus.PERMISSION_REQUIRED -> WarningYellow
            ScannerStatus.READY_TO_SCAN -> PrimaryBlue
            ScannerStatus.SCANNING -> PrimaryBlue
            ScannerStatus.MOVE_CLOSER -> PrimaryBlue
            ScannerStatus.HOLD_STEADY -> SuccessGreen
            ScannerStatus.LOW_LIGHT -> WarningYellow
            ScannerStatus.DETECTED -> SuccessGreen
            ScannerStatus.ERROR -> ErrorRed
            ScannerStatus.LOADING -> MaterialTheme.colorScheme.onSurfaceVariant
        },
        animationSpec = tween(durationMillis = Constants.ANIMATION_DURATION_FAST_MS),
        label = "IndicatorColor"
    )

    Box(
        modifier = modifier
            .semantics {
                liveRegion = LiveRegionMode.Polite
                contentDescription = "Scanner guidance: ${status.label}"
            }
            .shadow(elevation = 5.dp, shape = ScannerCorners.Capsule, ambientColor = Color.Black.copy(alpha = 0.20f), spotColor = Color.Black.copy(alpha = 0.20f))
            .clip(ScannerCorners.Capsule)
            .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.96f))
            .padding(horizontal = Spacing.mediumLarge, vertical = Spacing.small),
        contentAlignment = Alignment.Center
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                modifier = Modifier
                    .size(8.dp)
                    .clip(CircleShape)
                    .background(indicatorColor)
            )
            Spacer(modifier = Modifier.width(Spacing.small))
            Text(
                text = status.label,
                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Medium),
                color = MaterialTheme.colorScheme.onBackground
            )
        }
    }
}
