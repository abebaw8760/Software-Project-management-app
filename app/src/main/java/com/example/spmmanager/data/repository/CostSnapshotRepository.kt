package com.example.spmmanager.data.repository

import com.example.spmmanager.data.dao.CostSnapshotDao
import com.example.spmmanager.data.scheduling.CostSnapshot
import kotlinx.coroutines.flow.Flow

/**
 * Repository for CostSnapshot data access.
 * Provides a clean API for EVM snapshot operations.
 */
class CostSnapshotRepository(private val snapshotDao: CostSnapshotDao) {
    
    /**
     * Get all snapshots for a project (oldest first for charting).
     */
    fun getSnapshotsByProjectId(projectId: Long): Flow<List<CostSnapshot>> =
        snapshotDao.getSnapshotsByProjectId(projectId)
    
    /**
     * Get snapshots in descending order (most recent first).
     */
    fun getSnapshotsDescending(projectId: Long): Flow<List<CostSnapshot>> =
        snapshotDao.getSnapshotsByProjectIdDesc(projectId)
    
    /**
     * Get the most recent snapshot for a project.
     */
    suspend fun getLatestSnapshot(projectId: Long): CostSnapshot? =
        snapshotDao.getLatestSnapshotForProject(projectId)
    
    /**
     * Get snapshots within a specific time range.
     */
    fun getSnapshotsInRange(projectId: Long, startTime: Long, endTime: Long): Flow<List<CostSnapshot>> =
        snapshotDao.getSnapshotsInRange(projectId, startTime, endTime)
    
    /**
     * Get a snapshot by ID.
     */
    suspend fun getSnapshotById(id: Long): CostSnapshot? =
        snapshotDao.getSnapshotById(id)
    
    /**
     * Record a new snapshot. Returns the generated ID.
     */
    suspend fun recordSnapshot(snapshot: CostSnapshot): Long =
        snapshotDao.insertSnapshot(snapshot)
    
    /**
     * Record multiple snapshots at once.
     */
    suspend fun recordSnapshots(snapshots: List<CostSnapshot>) =
        snapshotDao.insertSnapshots(snapshots)
    
    /**
     * Update a snapshot.
     */
    suspend fun updateSnapshot(snapshot: CostSnapshot) =
        snapshotDao.updateSnapshot(snapshot)
    
    /**
     * Delete a snapshot.
     */
    suspend fun deleteSnapshot(snapshot: CostSnapshot) =
        snapshotDao.deleteSnapshot(snapshot)
    
    /**
     * Delete all snapshots for a project.
     */
    suspend fun deleteAllForProject(projectId: Long) =
        snapshotDao.deleteSnapshotsForProject(projectId)
    
    /**
     * Get the count of snapshots for a project.
     */
    suspend fun getSnapshotCount(projectId: Long): Int =
        snapshotDao.getSnapshotCountForProject(projectId)
}

