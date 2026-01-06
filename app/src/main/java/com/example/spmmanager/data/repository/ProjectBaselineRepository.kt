package com.example.spmmanager.data.repository

import com.example.spmmanager.data.dao.ProjectBaselineDao
import com.example.spmmanager.data.scheduling.ProjectBaseline
import kotlinx.coroutines.flow.Flow

/**
 * Repository for ProjectBaseline data access.
 * Provides a clean API for EVM baseline operations.
 */
class ProjectBaselineRepository(private val baselineDao: ProjectBaselineDao) {
    
    /**
     * Get all baselines for a project (newest first).
     */
    fun getBaselinesByProjectId(projectId: Long): Flow<List<ProjectBaseline>> =
        baselineDao.getBaselinesByProjectId(projectId)
    
    /**
     * Get the most recent baseline for a project.
     */
    suspend fun getLatestBaseline(projectId: Long): ProjectBaseline? =
        baselineDao.getLatestBaselineForProject(projectId)
    
    /**
     * Observe the latest baseline reactively.
     */
    fun observeLatestBaseline(projectId: Long): Flow<ProjectBaseline?> =
        baselineDao.observeLatestBaselineForProject(projectId)
    
    /**
     * Get a baseline by ID.
     */
    suspend fun getBaselineById(id: Long): ProjectBaseline? =
        baselineDao.getBaselineById(id)
    
    /**
     * Create a new baseline. Returns the generated ID.
     */
    suspend fun createBaseline(baseline: ProjectBaseline): Long =
        baselineDao.insertBaseline(baseline)
    
    /**
     * Update an existing baseline.
     */
    suspend fun updateBaseline(baseline: ProjectBaseline) =
        baselineDao.updateBaseline(baseline)
    
    /**
     * Record that a snapshot was taken.
     */
    suspend fun recordSnapshotTime(baselineId: Long, timestamp: Long) =
        baselineDao.updateLastSnapshotTime(baselineId, timestamp)
    
    /**
     * Delete a baseline.
     */
    suspend fun deleteBaseline(baseline: ProjectBaseline) =
        baselineDao.deleteBaseline(baseline)
    
    /**
     * Delete all baselines for a project.
     */
    suspend fun deleteAllForProject(projectId: Long) =
        baselineDao.deleteBaselinesForProject(projectId)
}

