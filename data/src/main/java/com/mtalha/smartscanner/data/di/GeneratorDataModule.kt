package com.mtalha.smartscanner.data.di

import com.mtalha.smartscanner.data.repository.QrGeneratorRepositoryImpl
import com.mtalha.smartscanner.domain.repository.QrGeneratorRepository
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class GeneratorDataModule {

    @Binds
    @Singleton
    abstract fun bindQrGeneratorRepository(
        impl: QrGeneratorRepositoryImpl
    ): QrGeneratorRepository
}
