package com.mtalha.smartscanner.data.manager

import android.content.Context
import com.mtalha.smartscanner.domain.manager.AdManager
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Version 1.0 no-op implementation. It preserves the domain seam for a future monetized
 * release without linking, initializing, or requesting any advertising SDK.
 */
@Singleton
class AdManagerImpl @Inject constructor() : AdManager {
    private val disabled = MutableStateFlow(false)
    override val isAdMobInitialized: StateFlow<Boolean> = disabled.asStateFlow()
    override val isPremiumUser: StateFlow<Boolean> = disabled.asStateFlow()

    override fun initializeSdk(context: Context, onInitialized: () -> Unit) = Unit
    override fun getTestBannerAdId(): String = ""
    override fun setPremiumUserStatus(isPremium: Boolean) = Unit
}
