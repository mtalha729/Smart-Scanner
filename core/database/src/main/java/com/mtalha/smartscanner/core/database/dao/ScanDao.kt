package com.mtalha.smartscanner.core.database.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.mtalha.smartscanner.core.database.entity.ScanEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface ScanDao {

    @Query("SELECT * FROM scan_history ORDER BY timestamp DESC")
    fun getAllScans(): Flow<List<ScanEntity>>

    @Query("""
        SELECT * FROM scan_history 
        WHERE (:query = '' OR rawValue LIKE '%' || :query || '%' OR displayValue LIKE '%' || :query || '%')
        AND (:contentType = 'ALL' OR contentType = :contentType)
        AND (:onlyFavorites = 0 OR isFavorite = 1)
        ORDER BY timestamp DESC
    """)
    fun getFilteredScans(query: String, contentType: String, onlyFavorites: Boolean): Flow<List<ScanEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertScan(entity: ScanEntity)

    @Delete
    suspend fun deleteScan(entity: ScanEntity)

    @Query("DELETE FROM scan_history WHERE id IN (:ids)")
    suspend fun deleteScansByIds(ids: List<String>)

    @Query("UPDATE scan_history SET isFavorite = :isFavorite WHERE id = :id")
    suspend fun updateFavoriteStatus(id: String, isFavorite: Boolean)

    @Query("DELETE FROM scan_history")
    suspend fun clearAllHistory()
}
