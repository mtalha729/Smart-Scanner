package com.mtalha.smartscanner.core.database.di

import android.content.Context
import androidx.room.Room
import com.mtalha.smartscanner.core.database.SmartScannerDatabase
import com.mtalha.smartscanner.core.database.dao.ScanDao
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object DatabaseModule {

    @Provides
    @Singleton
    fun provideSmartScannerDatabase(
        @ApplicationContext context: Context
    ): SmartScannerDatabase {
        return Room.databaseBuilder(
            context,
            SmartScannerDatabase::class.java,
            "smart_scanner.db"
        ).build()
    }

    @Provides
    @Singleton
    fun provideScanDao(
        database: SmartScannerDatabase
    ): ScanDao {
        return database.scanDao()
    }
}
