package com.mtalha.smartscanner.core.designsystem.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Shapes
import androidx.compose.ui.unit.dp

/**
 * Exact corner radii from Master Project Specification:
 * - Cards: 28dp
 * - Buttons: 18dp
 * - Navigation: 26dp
 * - Preview: 32dp
 * - Segmented Control: 20dp
 */

object ScannerCorners {
    val Card = RoundedCornerShape(28.dp)
    val Button = RoundedCornerShape(18.dp)
    val Navigation = RoundedCornerShape(26.dp)
    val Preview = RoundedCornerShape(32.dp)
    val SegmentedControl = RoundedCornerShape(20.dp)
    val Capsule = RoundedCornerShape(50) // For status bar capsule
}

val SmartScannerShapes = Shapes(
    extraSmall = RoundedCornerShape(8.dp),
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(18.dp), // Button
    large = RoundedCornerShape(28.dp),  // Card
    extraLarge = RoundedCornerShape(32.dp) // Preview
)
