package com.mtalha.smartscanner.core.designsystem.theme

import androidx.compose.ui.graphics.Color

/** Central SmartScan color tokens. UI components consume these through MaterialTheme. */

// SmartScan brand / navigation accents
// PrimaryBlue: used for active/selected states — lighter than before so it feels fresh, not heavy
val PrimaryBlue = Color(0xFF1A73E8)          // Google-blue style — bright, readable, lighter than old #2456A6
val PrimaryBlueVariant = Color(0xFF1558B0)   // pressed/container tint
val PrimaryBlueLight = Color(0xFFE8F1FD)     // container background (chips, nav indicator, etc.)
val DarkAccentBlue = Color(0xFF8DB0EA)       // dark theme active
val DarkSelectedSurface = Color(0xFF202A38)  // dark theme selected container

// Light: pure black primary text, warm-neutral surfaces
val LightBackground = Color(0xFFFAF9F7)
val LightSurface = Color(0xFFFEFDFB)
val LightSurfaceVariant = Color(0xFFF3F1EC)
val LightPrimaryText = Color(0xFF000000)     // pure jet-black for titles / primary labels
val LightSecondaryText = Color(0xFF55575A)   // medium grey — fine for subtitles
val LightTertiaryText = Color(0xFF737579)    // lighter grey — fine for hints
val LightDisabledText = Color(0xFFA6A7A8)
val LightBorder = Color(0xFFE3E0DA)

// Dark: layered charcoal surfaces with warm off-white text for AMOLED/OLED comfort.
val DarkBackground = Color(0xFF0F1012)
val DarkSurface = Color(0xFF191A1D)
val DarkSurfaceVariant = Color(0xFF222327)
val DarkPrimaryText = Color(0xFFF1EFE9)
val DarkSecondaryText = Color(0xFFB7B4AD)
val DarkTertiaryText = Color(0xFF94928D)
val DarkDisabledText = Color(0xFF6D6C69)
val DarkBorder = Color(0xFF303136)

// Status colors retain clear semantic meaning.
val SuccessGreen = Color(0xFF27AE60)
val ErrorRed = Color(0xFFEB5757)
val WarningYellow = Color(0xFFF2C94C)
val OverlayDark = Color(0x22000000)
