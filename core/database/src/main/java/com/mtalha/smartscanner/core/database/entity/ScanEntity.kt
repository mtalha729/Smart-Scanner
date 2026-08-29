package com.mtalha.smartscanner.core.database.entity

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

/**
 * Room Database Entity for Scan History (`scan_history` table).
 * Indexed on `timestamp`, `contentType`, and `isFavorite` to ensure log(N) instantaneous
 * query execution speed when filtering or searching across large historical archives.
 */
@Entity(
    tableName = "scan_history",
    indices = [
        Index(value = ["timestamp"]),
        Index(value = ["contentType"]),
        Index(value = ["isFavorite"])
    ]
)
data class ScanEntity(
    @PrimaryKey val id: String,
    val rawValue: String,
    val displayValue: String,
    val format: String,
    val contentType: String,
    val timestamp: Long,
    val isFavorite: Boolean = false,
    val scanSource: String = "CAMERA",
    val metadataJson: String? = null
)
