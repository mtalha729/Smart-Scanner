package com.mtalha.smartscanner.core.common

/**
 * Central repository of all production dimensions, animation durations,
 * scan thresholds, and configuration constants across SmartScan - QR & Barcode.
 * Replaces scattered magic numbers to ensure clean, maintainable Clean Architecture.
 */
object Constants {
    const val APP_NAME = "SmartScan - QR & Barcode"
    // Version 1.0 is ad-free. The ad implementation remains available for a future release.
    const val ADS_ENABLED_VERSION_1 = false

    // Hero Camera & Banner Dimensions
    const val CAMERA_PREVIEW_HEIGHT_FRACTION = 0.45f
    const val AD_BANNER_HEIGHT_DP = 50
    const val BOTTOM_SAFE_AREA_DP = 16
    const val TOP_BAR_HEIGHT_DP = 56
    const val MIN_TOUCH_TARGET_DP = 48
    const val TABLET_MAX_CONTENT_WIDTH_DP = 640

    // Scan Engine Cooldowns & Thresholds
    const val SCAN_DUPLICATE_COOLDOWN_MS = 1800L
    const val ZOOM_COOLDOWN_MS = 1100L
    const val LOW_LIGHT_SAMPLE_FRAME_INTERVAL = 12L
    const val LOW_LIGHT_LUMINANCE_THRESHOLD = 42L
    // Trigger modest optical/digital assistance earlier for distant or slightly soft codes.
    const val TARGET_BOUNDING_BOX_WIDTH_RATIO = 0.25f
    const val TARGET_AUTO_ZOOM_RATIO = 2.4f
    const val MAX_DIGITAL_ZOOM_RATIO = 3.2f

    // Animation & Motion Scale (`durationMillis`)
    const val ANIMATION_DURATION_FAST_MS = 220
    const val ANIMATION_DURATION_MEDIUM_MS = 280
    const val ANIMATION_DURATION_LASER_MS = 1800
    const val ANIMATION_DURATION_PULSE_MS = 1000

    // QR & Gallery Bitmap Resolution Constants
    const val QR_DEFAULT_BITMAP_SIZE_PX = 1024
    const val GALLERY_MAX_BITMAP_DIMENSION_PX = 2048
}
