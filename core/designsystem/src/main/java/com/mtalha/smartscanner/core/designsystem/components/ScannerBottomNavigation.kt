package com.mtalha.smartscanner.core.designsystem.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Create
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.PhotoLibrary
import androidx.compose.material.icons.filled.QrCodeScanner
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.mtalha.smartscanner.core.common.Constants
import com.mtalha.smartscanner.core.designsystem.theme.ScannerCorners
import com.mtalha.smartscanner.core.designsystem.theme.Spacing

enum class NavigationTab(val title: String, val icon: ImageVector) {
    SCANNER("Scanner", Icons.Default.QrCodeScanner),
    GALLERY("Gallery", Icons.Default.PhotoLibrary),
    GENERATE("Generate", Icons.Default.Create),
    SETTINGS("Settings", Icons.Default.Settings)
}

/**
 * Bottom Navigation following exact Material 3, accessibility, and safe area guidelines:
 * - Respects `WindowInsets.navigationBars` (`windowInsetsPadding`) first.
 * - Always keeps at least `16dp` safe spacing from the bottom system navigation area (`padding(bottom = 16.dp)`).
 * - Caps width (`Constants.TABLET_MAX_CONTENT_WIDTH_DP` = `640dp`) on Tablets and Foldables for ergonomic reach.
 * - Enforces large minimum touch targets (`Constants.MIN_TOUCH_TARGET_DP` = `48dp`) across every tab.
 * - Enforces TalkBack `Role.Tab` semantics for visually impaired users.
 * - Smooth `60 FPS` indicator scale and color transitions without excessive bounce or flash.
 */
@Stable
@Composable
fun ScannerBottomNavigation(
    selectedTab: NavigationTab,
    onTabSelected: (NavigationTab) -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .windowInsetsPadding(WindowInsets.navigationBars.only(WindowInsetsSides.Bottom + WindowInsetsSides.Horizontal))
            .padding(bottom = Spacing.extraSmall, top = Spacing.extraSmall, start = Spacing.medium, end = Spacing.medium),
        contentAlignment = Alignment.Center
    ) {
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = Constants.TABLET_MAX_CONTENT_WIDTH_DP.dp),
            shape = ScannerCorners.Navigation,
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.surface
            ),
            elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 13.dp, horizontal = Spacing.mediumSmall),
                horizontalArrangement = Arrangement.SpaceEvenly,
                verticalAlignment = Alignment.CenterVertically
            ) {
                NavigationTab.entries.forEach { tab ->
                    val isSelected = tab == selectedTab
                    // Idle: dark grey (visible, not washed-out) — Active: PrimaryBlue (lighter blue)
                    val idleColor = Color(0xFF444444)
                    val contentColor by animateColorAsState(
                        targetValue = if (isSelected) MaterialTheme.colorScheme.primary else idleColor,
                        animationSpec = tween(durationMillis = Constants.ANIMATION_DURATION_FAST_MS, easing = FastOutSlowInEasing),
                        label = "TabColorAnimation"
                    )
                    val indicatorBackgroundColor by animateColorAsState(
                        targetValue = if (isSelected) MaterialTheme.colorScheme.primaryContainer else Color.Transparent,
                        animationSpec = tween(durationMillis = Constants.ANIMATION_DURATION_FAST_MS, easing = FastOutSlowInEasing),
                        label = "TabIndicatorBgAnimation"
                    )
                    val itemScale by animateFloatAsState(
                        targetValue = if (isSelected) 1.03f else 1.0f,
                        animationSpec = tween(durationMillis = Constants.ANIMATION_DURATION_FAST_MS, easing = FastOutSlowInEasing),
                        label = "TabScaleAnimation"
                    )

                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .scale(itemScale)
                            .clip(RoundedCornerShape(20.dp))
                            .clickable { onTabSelected(tab) }
                            .semantics {
                                role = Role.Tab
                                selected = isSelected
                                contentDescription = "${tab.title} tab"
                            }
                            .heightIn(min = Constants.MIN_TOUCH_TARGET_DP.dp)
                            .padding(horizontal = Spacing.small, vertical = 4.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        // Material 3 style indicator behind icon
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(16.dp))
                                .background(indicatorBackgroundColor)
                                .padding(horizontal = 16.dp, vertical = 4.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = tab.icon,
                                contentDescription = null,
                                tint = contentColor,
                                modifier = Modifier.size(26.dp)
                            )
                        }
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = tab.title,
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Medium
                            ),
                            color = contentColor
                        )
                    }
                }
            }
        }
    }
}
