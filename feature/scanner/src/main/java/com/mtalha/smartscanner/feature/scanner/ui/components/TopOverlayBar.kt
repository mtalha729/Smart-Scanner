package com.mtalha.smartscanner.feature.scanner.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Cameraswitch
import androidx.compose.material.icons.filled.FlashOff
import androidx.compose.material.icons.filled.FlashOn
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.mtalha.smartscanner.core.common.Constants
import com.mtalha.smartscanner.core.designsystem.theme.PrimaryBlue

/**
 * Minimal floating camera toolbar: navigation, flashlight, and lens switch.
 * History remains available in the navigation drawer, avoiding duplicate home-screen access.
 */
@Stable
@Composable
fun TopOverlayBar(
    isFlashOn: Boolean,
    hasFlashUnit: Boolean,
    onMenuClick: () -> Unit,
    onFlashToggle: () -> Unit,
    onFlipCamera: () -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 12.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(46.dp)
                .clip(CircleShape)
                .background(Color(0x6611151F)),
            contentAlignment = Alignment.Center
        ) {
            IconButton(onClick = onMenuClick, modifier = Modifier.size(46.dp)) {
                Icon(
                    imageVector = Icons.Default.Menu,
                    contentDescription = "Open navigation menu",
                    tint = Color.White
                )
            }
        }

        Spacer(modifier = Modifier.weight(1f))

        Row(horizontalArrangement = Arrangement.spacedBy(10.dp), verticalAlignment = Alignment.CenterVertically) {
            if (hasFlashUnit) {
                val flashColor by animateColorAsState(
                    targetValue = if (isFlashOn) PrimaryBlue else Color.White,
                    animationSpec = tween(Constants.ANIMATION_DURATION_FAST_MS),
                    label = "FlashOverlayColor"
                )
                Box(
                    modifier = Modifier
                        .size(46.dp)
                        .clip(CircleShape)
                        .background(Color(0x6611151F)),
                    contentAlignment = Alignment.Center
                ) {
                    IconButton(onClick = onFlashToggle, modifier = Modifier.size(46.dp)) {
                        Icon(
                            imageVector = if (isFlashOn) Icons.Default.FlashOn else Icons.Default.FlashOff,
                            contentDescription = if (isFlashOn) "Turn flashlight off" else "Turn flashlight on",
                            tint = flashColor
                        )
                    }
                }
            }

            Box(
                modifier = Modifier
                    .size(46.dp)
                    .clip(CircleShape)
                    .background(Color(0x6611151F)),
                contentAlignment = Alignment.Center
            ) {
                IconButton(onClick = onFlipCamera, modifier = Modifier.size(46.dp)) {
                    Icon(
                        imageVector = Icons.Default.Cameraswitch,
                        contentDescription = "Switch camera",
                        tint = Color.White
                    )
                }
            }
        }
    }
}
