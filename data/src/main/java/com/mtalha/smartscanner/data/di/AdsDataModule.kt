package com.mtalha.smartscanner.data.di

import com.mtalha.smartscanner.data.manager.AdManagerImpl
import com.mtalha.smartscanner.data.manager.ConsentManagerImpl
import com.mtalha.smartscanner.domain.manager.AdManager
import com.mtalha.smartscanner.domain.manager.ConsentManager
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class AdsDataModule {

    @Binds
    @Singleton
    abstract fun bindConsentManager(
        impl: ConsentManagerImpl
    ): ConsentManager

    @Binds
    @Singleton
    abstract fun bindAdManager(
        impl: AdManagerImpl
    ): AdManager
}
