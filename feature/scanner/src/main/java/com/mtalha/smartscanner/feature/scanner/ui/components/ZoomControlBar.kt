package com.mtalha.smartscanner.feature.scanner.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ZoomIn
import androidx.compose.material.icons.filled.ZoomOut
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.mtalha.smartscanner.core.common.Constants

/**
 * Interactive Thumb Zoom Slider (`[-] ---●--- [+]`).
 * Overlaid at the bottom of the viewfinder right above the ad banner, exactly matching
 * the ergonomics of the #1 Play Store app.
 */
@Composable
fun ZoomControlBar(
    zoomRatio: Float,
    onZoomChange: (Float) -> Unit,
    onZoomOut: () -> Unit,
    onZoomIn: () -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 12.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        // Pure black icons and slider — clearly visible on the camera viewfinder background
        val sliderBlack = androidx.compose.ui.graphics.Color(0xFF000000)

        IconButton(
            onClick = onZoomOut,
            modifier = Modifier.size(34.dp)
        ) {
            Icon(
                imageVector = Icons.Default.ZoomOut,
                contentDescription = "Zoom Out",
                tint = sliderBlack
            )
        }

        Slider(
            value = zoomRatio,
            onValueChange = onZoomChange,
            valueRange = 1.0f..Constants.MAX_DIGITAL_ZOOM_RATIO,
            colors = SliderDefaults.colors(
                thumbColor = sliderBlack,
                activeTrackColor = sliderBlack,
                inactiveTrackColor = sliderBlack.copy(alpha = 0.30f)
            ),
            modifier = Modifier.weight(1f).height(32.dp).padding(horizontal = 6.dp)
        )

        IconButton(
            onClick = onZoomIn,
            modifier = Modifier.size(34.dp)
        ) {
            Icon(
                imageVector = Icons.Default.ZoomIn,
                contentDescription = "Zoom In",
                tint = sliderBlack
            )
        }
    }
}
