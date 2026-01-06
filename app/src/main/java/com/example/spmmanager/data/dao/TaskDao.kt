package com.example.spmmanager.data.dao

import androidx.room.*
import com.example.spmmanager.data.entity.Task
import kotlinx.coroutines.flow.Flow

@Dao
interface TaskDao {
    @Query("SELECT * FROM tasks WHERE projectId = :projectId ORDER BY startDate ASC")
    fun getTasksByProjectId(projectId: Long): Flow<List<Task>>

    @Query("SELECT * FROM tasks WHERE id = :id")
    suspend fun getTaskById(id: Long): Task?

    @Query("SELECT * FROM tasks WHERE projectId = :projectId AND status = :status")
    fun getTasksByProjectIdAndStatus(projectId: Long, status: String): Flow<List<Task>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTask(task: Task): Long

    @Update
    suspend fun updateTask(task: Task)

    @Delete
    suspend fun deleteTask(task: Task)

    @Query("DELETE FROM tasks WHERE id = :id")
    suspend fun deleteTaskById(id: Long)
    
    // ===================== NEW QUERIES (v2) - Scheduling & Calculations =====================
    
    /**
     * Get all tasks for a project (non-Flow version for calculations).
     */
    @Query("SELECT * FROM tasks WHERE projectId = :projectId ORDER BY startDate ASC")
    suspend fun getTasksByProjectIdSync(projectId: Long): List<Task>
    
    /**
     * Get multiple tasks by their IDs.
     */
    @Query("SELECT * FROM tasks WHERE id IN (:taskIds)")
    suspend fun getTasksByIds(taskIds: List<Long>): List<Task>
    
    /**
     * Get tasks that have PERT estimates (for PERT calculations).
     */
    @Query("""
        SELECT * FROM tasks 
        WHERE projectId = :projectId 
          AND optimistic_days IS NOT NULL 
          AND most_likely_days IS NOT NULL 
          AND pessimistic_days IS NOT NULL
    """)
    suspend fun getTasksWithPertEstimates(projectId: Long): List<Task>
    
    /**
     * Get sum of cost estimates for a project (for EVM BAC calculation).
     */
    @Query("SELECT COALESCE(SUM(cost_estimate), 0.0) FROM tasks WHERE projectId = :projectId")
    suspend fun getTotalCostEstimate(projectId: Long): Double
    
    /**
     * Get sum of actual costs for a project (for EVM AC calculation).
     */
    @Query("SELECT COALESCE(SUM(actual_cost), 0.0) FROM tasks WHERE projectId = :projectId")
    suspend fun getTotalActualCost(projectId: Long): Double
    
    /**
     * Get weighted average percent complete (for EVM EV calculation).
     * Weight is based on cost_estimate.
     */
    @Query("""
        SELECT CASE 
            WHEN SUM(cost_estimate) = 0 THEN 0.0 
            ELSE SUM(cost_estimate * percent_complete / 100.0) / SUM(cost_estimate) * 100.0 
        END
        FROM tasks WHERE projectId = :projectId
    """)
    suspend fun getWeightedPercentComplete(projectId: Long): Double
    
    /**
     * Update percent complete for a task.
     */
    @Query("UPDATE tasks SET percent_complete = :percentComplete WHERE id = :taskId")
    suspend fun updatePercentComplete(taskId: Long, percentComplete: Double)
    
    /**
     * Update actual cost for a task.
     */
    @Query("UPDATE tasks SET actual_cost = :actualCost WHERE id = :taskId")
    suspend fun updateActualCost(taskId: Long, actualCost: Double)
    
    /**
     * Update cost estimate for a task.
     */
    @Query("UPDATE tasks SET cost_estimate = :costEstimate WHERE id = :taskId")
    suspend fun updateCostEstimate(taskId: Long, costEstimate: Double)
    
    /**
     * Update PERT estimates for a task.
     */
    @Query("""
        UPDATE tasks SET 
            optimistic_days = :optimistic, 
            most_likely_days = :mostLikely, 
            pessimistic_days = :pessimistic 
        WHERE id = :taskId
    """)
    suspend fun updatePertEstimates(taskId: Long, optimistic: Int?, mostLikely: Int?, pessimistic: Int?)
    
    /**
     * Update duration for a task.
     */
    @Query("UPDATE tasks SET duration_days = :durationDays WHERE id = :taskId")
    suspend fun updateDuration(taskId: Long, durationDays: Int?)
    
    /**
     * Get count of incomplete tasks for a project.
     */
    @Query("SELECT COUNT(*) FROM tasks WHERE projectId = :projectId AND status != 'Done'")
    suspend fun getIncompleteTaskCount(projectId: Long): Int
}

