package com.mtalha.smartscanner.core.database

import androidx.room.Database
import androidx.room.RoomDatabase
import com.mtalha.smartscanner.core.database.dao.ScanDao
import com.mtalha.smartscanner.core.database.entity.ScanEntity

@Database(
    entities = [ScanEntity::class],
    version = 1,
    exportSchema = false
)
abstract class SmartScannerDatabase : RoomDatabase() {
    abstract fun scanDao(): ScanDao
}
