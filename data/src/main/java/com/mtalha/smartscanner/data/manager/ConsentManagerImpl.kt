package com.mtalha.smartscanner.data.manager

import android.app.Activity
import com.mtalha.smartscanner.domain.manager.ConsentManager
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import javax.inject.Inject
import javax.inject.Singleton

/** Version 1.0 no-op consent implementation; no ad SDK is present or initialized. */
@Singleton
class ConsentManagerImpl @Inject constructor() : ConsentManager {
    private val disabled = MutableStateFlow(false)
    override val canRequestAds: StateFlow<Boolean> = disabled.asStateFlow()
    override val isConsentGathered: StateFlow<Boolean> = disabled.asStateFlow()

    override fun gatherConsent(activity: Activity, onConsentCompleted: (canRequestAds: Boolean) -> Unit) {
        onConsentCompleted(false)
    }
    override fun canShowAds(): Boolean = false
}
