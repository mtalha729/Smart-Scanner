package com.mtalha.smartscanner.core.designsystem.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Brightness4
import androidx.compose.material.icons.filled.Brightness7
import androidx.compose.material.icons.filled.FlashOff
import androidx.compose.material.icons.filled.FlashOn
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.mtalha.smartscanner.core.common.Constants
import com.mtalha.smartscanner.core.designsystem.theme.Spacing

/**
 * Top App Bar strictly following Clean Architecture and UI Excellence specifications:
 * - Height locked to `Constants.TOP_BAR_HEIGHT_DP` (`56dp`).
 * - Enforces `Constants.MIN_TOUCH_TARGET_DP` (`48dp`) touch targets across every icon button.
 * - Smooth `Constants.ANIMATION_DURATION_FAST_MS` (`220ms`) flash and theme color transitions.
 * - Hides the Flash button cleanly if `hasFlashUnit` is false.
 */
@Stable
@Composable
fun ScannerTopAppBar(
    isFlashOn: Boolean,
    hasFlashUnit: Boolean,
    isDarkTheme: Boolean,
    onMenuClick: () -> Unit,
    onFlashToggle: () -> Unit,
    onThemeToggle: () -> Unit,
    onHistoryClick: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .height(Constants.TOP_BAR_HEIGHT_DP.dp)
            .padding(horizontal = Spacing.medium),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        // Left: Hamburger Menu (48dp touch target)
        IconButton(
            onClick = onMenuClick,
            modifier = Modifier.size(Constants.MIN_TOUCH_TARGET_DP.dp)
        ) {
            Icon(
                imageVector = Icons.Default.Menu,
                contentDescription = "Open Navigation Menu",
                tint = MaterialTheme.colorScheme.onBackground
            )
        }

        // Center: Title
        Text(
            text = Constants.APP_NAME,
            style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.SemiBold),
            color = MaterialTheme.colorScheme.onBackground
        )

        // Right: History, Flash Toggle & Theme Toggle (`48dp` touch targets)
        Row(
            horizontalArrangement = Arrangement.spacedBy(4.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(
                onClick = onHistoryClick,
                modifier = Modifier.size(Constants.MIN_TOUCH_TARGET_DP.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.History,
                    contentDescription = "View Scan History",
                    tint = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            if (hasFlashUnit) {
                val flashColor by animateColorAsState(
                    targetValue = if (isFlashOn) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                    animationSpec = tween(durationMillis = Constants.ANIMATION_DURATION_FAST_MS),
                    label = "FlashIconColor"
                )
                IconButton(
                    onClick = onFlashToggle,
                    modifier = Modifier.size(Constants.MIN_TOUCH_TARGET_DP.dp)
                ) {
                    Icon(
                        imageVector = if (isFlashOn) Icons.Default.FlashOn else Icons.Default.FlashOff,
                        contentDescription = if (isFlashOn) "Turn Flashlight Off" else "Turn Flashlight On",
                        tint = flashColor
                    )
                }
            }

            IconButton(
                onClick = onThemeToggle,
                modifier = Modifier.size(Constants.MIN_TOUCH_TARGET_DP.dp)
            ) {
                Icon(
                    imageVector = if (isDarkTheme) Icons.Default.Brightness7 else Icons.Default.Brightness4,
                    contentDescription = "Toggle Dark and Light Theme",
                    tint = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}
