package com.mtalha.smartscanner.data.di

import com.mtalha.smartscanner.data.repository.GalleryScannerRepositoryImpl
import com.mtalha.smartscanner.domain.repository.GalleryScannerRepository
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class GalleryDataModule {

    @Binds
    @Singleton
    abstract fun bindGalleryScannerRepository(
        impl: GalleryScannerRepositoryImpl
    ): GalleryScannerRepository
}
