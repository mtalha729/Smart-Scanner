package com.mtalha.smartscanner.core.designsystem.theme

import android.app.Activity
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat

private val LightColorScheme = lightColorScheme(
    primary = PrimaryBlue,
    onPrimary = LightSurface,
    primaryContainer = PrimaryBlueLight,
    onPrimaryContainer = PrimaryBlueVariant,
    background = LightBackground,
    onBackground = LightPrimaryText,   // pure #000000 — titles, body text
    surface = LightSurface,
    onSurface = LightPrimaryText,      // pure #000000 — all primary labels on cards
    surfaceVariant = LightSurfaceVariant,
    onSurfaceVariant = LightSecondaryText, // #55575A grey — subtitles, idle nav labels
    outline = LightBorder,
    error = ErrorRed,
    // secondary role reused for idle icon/text in bottom nav to match M3 nav bar spec
    secondary = Color(0xFF444444),         // dark-grey for idle nav icons — not pure black, not grayish
    onSecondary = LightSurface,
    secondaryContainer = PrimaryBlueLight,
    onSecondaryContainer = PrimaryBlue
)

private val DarkColorScheme = darkColorScheme(
    primary = DarkAccentBlue,
    onPrimary = DarkBackground,
    primaryContainer = DarkSelectedSurface,
    onPrimaryContainer = DarkAccentBlue,
    background = DarkBackground,
    onBackground = DarkPrimaryText,
    surface = DarkSurface,
    onSurface = DarkPrimaryText,
    surfaceVariant = DarkSurfaceVariant,
    onSurfaceVariant = DarkSecondaryText,
    outline = DarkBorder,
    error = ErrorRed
)

@Composable
fun SmartScannerTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme
    val view = LocalView.current

    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as? Activity)?.window
            if (window != null) {
                // Edge-to-edge system bars are transparent from the app theme. Avoid deprecated
                // direct status/navigation-bar color APIs on Android 15+.
                WindowCompat.getInsetsController(window, view).isAppearanceLightStatusBars = !darkTheme
                WindowCompat.getInsetsController(window, view).isAppearanceLightNavigationBars = !darkTheme
            }
        }
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = SmartScannerTypography,
        shapes = SmartScannerShapes,
        content = content
    )
}
