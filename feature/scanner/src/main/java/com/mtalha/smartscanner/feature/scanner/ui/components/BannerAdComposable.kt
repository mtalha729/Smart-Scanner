package com.mtalha.smartscanner.feature.scanner.ui.components

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier

/**
 * Reserved integration seam for a future ad-supported release.
 * Version 1.0 is permanently ad-free: this composable requests nothing and consumes no space.
 */
@Suppress("UNUSED_PARAMETER")
@Composable
fun BannerAdComposable(
    canShowAd: Boolean,
    isPremiumUser: Boolean,
    adUnitId: String,
    modifier: Modifier = Modifier
) = Unit
