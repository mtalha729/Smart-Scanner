package com.mtalha.smartscanner.data.di

import com.mtalha.smartscanner.data.manager.CameraManagerImpl
import com.mtalha.smartscanner.data.manager.ScannerManagerImpl
import com.mtalha.smartscanner.data.repository.ScannerRepositoryImpl
import com.mtalha.smartscanner.domain.manager.CameraManager
import com.mtalha.smartscanner.domain.manager.ScannerManager
import com.mtalha.smartscanner.domain.repository.ScannerRepository
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class ScannerDataModule {

    @Binds
    @Singleton
    abstract fun bindScannerRepository(
        impl: ScannerRepositoryImpl
    ): ScannerRepository

    @Binds
    @Singleton
    abstract fun bindCameraManager(
        impl: CameraManagerImpl
    ): CameraManager

    @Binds
    @Singleton
    abstract fun bindScannerManager(
        impl: ScannerManagerImpl
    ): ScannerManager
}
