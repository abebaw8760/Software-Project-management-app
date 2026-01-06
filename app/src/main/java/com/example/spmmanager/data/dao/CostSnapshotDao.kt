package com.example.spmmanager.data.dao

import androidx.room.*
import com.example.spmmanager.data.scheduling.CostSnapshot
import kotlinx.coroutines.flow.Flow

/**
 * DAO for CostSnapshot entity.
 * Provides access to EVM cost/progress snapshots for trending analysis.
 */
@Dao
interface CostSnapshotDao {
    
    /**
     * Get all snapshots for a project, ordered by timestamp (oldest first for charting).
     */
    @Query("SELECT * FROM cost_snapshots WHERE project_id = :projectId ORDER BY timestamp ASC")
    fun getSnapshotsByProjectId(projectId: Long): Flow<List<CostSnapshot>>
    
    /**
     * Get snapshots in descending order (most recent first).
     */
    @Query("SELECT * FROM cost_snapshots WHERE project_id = :projectId ORDER BY timestamp DESC")
    fun getSnapshotsByProjectIdDesc(projectId: Long): Flow<List<CostSnapshot>>
    
    /**
     * Get the most recent snapshot for a project.
     */
    @Query("SELECT * FROM cost_snapshots WHERE project_id = :projectId ORDER BY timestamp DESC LIMIT 1")
    suspend fun getLatestSnapshotForProject(projectId: Long): CostSnapshot?
    
    /**
     * Get snapshots within a date range (useful for filtering by period).
     */
    @Query("""
        SELECT * FROM cost_snapshots 
        WHERE project_id = :projectId 
          AND timestamp >= :startTime 
          AND timestamp <= :endTime 
        ORDER BY timestamp ASC
    """)
    fun getSnapshotsInRange(projectId: Long, startTime: Long, endTime: Long): Flow<List<CostSnapshot>>
    
    /**
     * Get a specific snapshot by ID.
     */
    @Query("SELECT * FROM cost_snapshots WHERE id = :id")
    suspend fun getSnapshotById(id: Long): CostSnapshot?
    
    /**
     * Insert a new snapshot. Returns the generated ID.
     */
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSnapshot(snapshot: CostSnapshot): Long
    
    /**
     * Insert multiple snapshots at once.
     */
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSnapshots(snapshots: List<CostSnapshot>)
    
    /**
     * Update an existing snapshot.
     */
    @Update
    suspend fun updateSnapshot(snapshot: CostSnapshot)
    
    /**
     * Delete a snapshot.
     */
    @Delete
    suspend fun deleteSnapshot(snapshot: CostSnapshot)
    
    /**
     * Delete all snapshots for a project.
     */
    @Query("DELETE FROM cost_snapshots WHERE project_id = :projectId")
    suspend fun deleteSnapshotsForProject(projectId: Long)
    
    /**
     * Get the count of snapshots for a project (useful for analytics).
     */
    @Query("SELECT COUNT(*) FROM cost_snapshots WHERE project_id = :projectId")
    suspend fun getSnapshotCountForProject(projectId: Long): Int
}

