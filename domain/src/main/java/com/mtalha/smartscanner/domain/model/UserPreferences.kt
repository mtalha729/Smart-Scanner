package com.mtalha.smartscanner.domain.model

/**
 * Pure Clean Architecture Domain Model for User Preferences.
 */
data class UserPreferences(
    val themeMode: String = "SYSTEM", // SYSTEM, LIGHT, DARK
    val beepOnScan: Boolean = true,
    val vibrateOnScan: Boolean = true,
    val autoZoom: Boolean = true,
    val autoFocus: Boolean = true,
    val rememberFlashlightState: Boolean = false,
    val lastFlashlightState: Boolean = false
)
