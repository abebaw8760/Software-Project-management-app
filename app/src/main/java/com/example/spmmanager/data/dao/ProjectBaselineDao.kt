package com.example.spmmanager.data.dao

import androidx.room.*
import com.example.spmmanager.data.scheduling.ProjectBaseline
import kotlinx.coroutines.flow.Flow

/**
 * DAO for ProjectBaseline entity.
 * Provides access to EVM baseline data for projects.
 */
@Dao
interface ProjectBaselineDao {
    
    /**
     * Get all baselines for a specific project, ordered by creation date (newest first).
     */
    @Query("SELECT * FROM project_baselines WHERE project_id = :projectId ORDER BY created_at DESC")
    fun getBaselinesByProjectId(projectId: Long): Flow<List<ProjectBaseline>>
    
    /**
     * Get the most recent (active) baseline for a project.
     */
    @Query("SELECT * FROM project_baselines WHERE project_id = :projectId ORDER BY created_at DESC LIMIT 1")
    suspend fun getLatestBaselineForProject(projectId: Long): ProjectBaseline?
    
    /**
     * Get the most recent baseline as a Flow for reactive updates.
     */
    @Query("SELECT * FROM project_baselines WHERE project_id = :projectId ORDER BY created_at DESC LIMIT 1")
    fun observeLatestBaselineForProject(projectId: Long): Flow<ProjectBaseline?>
    
    /**
     * Get a specific baseline by ID.
     */
    @Query("SELECT * FROM project_baselines WHERE id = :id")
    suspend fun getBaselineById(id: Long): ProjectBaseline?
    
    /**
     * Insert a new baseline. Returns the generated ID.
     */
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertBaseline(baseline: ProjectBaseline): Long
    
    /**
     * Update an existing baseline.
     */
    @Update
    suspend fun updateBaseline(baseline: ProjectBaseline)
    
    /**
     * Update the lastSnapshotAt timestamp for a baseline.
     */
    @Query("UPDATE project_baselines SET last_snapshot_at = :timestamp WHERE id = :baselineId")
    suspend fun updateLastSnapshotTime(baselineId: Long, timestamp: Long)
    
    /**
     * Delete a baseline.
     */
    @Delete
    suspend fun deleteBaseline(baseline: ProjectBaseline)
    
    /**
     * Delete all baselines for a project.
     */
    @Query("DELETE FROM project_baselines WHERE project_id = :projectId")
    suspend fun deleteBaselinesForProject(projectId: Long)
}

