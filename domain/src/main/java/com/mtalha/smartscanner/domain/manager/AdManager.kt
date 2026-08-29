package com.mtalha.smartscanner.domain.manager

import android.content.Context
import kotlinx.coroutines.flow.StateFlow

/**
 * Clean Architecture contract for Google Mobile Ads Banner management.
 * Enforces test mode, asynchronous initialization without UI blocking, and automatic hiding for Premium tiers.
 */
interface AdManager {
    val isAdMobInitialized: StateFlow<Boolean>
    val isPremiumUser: StateFlow<Boolean>

    fun initializeSdk(context: Context, onInitialized: () -> Unit = {})
    fun getTestBannerAdId(): String
    fun setPremiumUserStatus(isPremium: Boolean)
}
