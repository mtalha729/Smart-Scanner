package com.mtalha.smartscanner.domain.manager

import android.app.Activity
import kotlinx.coroutines.flow.StateFlow

/**
 * Clean Architecture contract for Google User Messaging Platform (UMP) consent management.
 * Enforces strict compliance with Google Play consent requirements before any banner request.
 */
interface ConsentManager {
    val canRequestAds: StateFlow<Boolean>
    val isConsentGathered: StateFlow<Boolean>

    fun gatherConsent(activity: Activity, onConsentCompleted: (canRequestAds: Boolean) -> Unit = {})
    fun canShowAds(): Boolean
}
