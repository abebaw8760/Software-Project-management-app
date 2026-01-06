package com.example.spmmanager.data.dao

import androidx.room.*
import com.example.spmmanager.data.scheduling.TaskDependency
import kotlinx.coroutines.flow.Flow

/**
 * DAO for TaskDependency entity.
 * Provides access to task dependency relationships for CPM calculations.
 */
@Dao
interface TaskDependencyDao {
    
    /**
     * Get all dependencies where the given task is the dependent (waiting) task.
     * Returns all predecessors that must complete before this task can start.
     */
    @Query("SELECT * FROM task_dependencies WHERE task_id = :taskId")
    fun getPredecessorsForTask(taskId: Long): Flow<List<TaskDependency>>
    
    /**
     * Get all dependencies where the given task is the predecessor.
     * Returns all tasks that depend on this task (successors).
     */
    @Query("SELECT * FROM task_dependencies WHERE predecessor_task_id = :taskId")
    fun getSuccessorsForTask(taskId: Long): Flow<List<TaskDependency>>
    
    /**
     * Get predecessor IDs only (useful for calculations).
     */
    @Query("SELECT predecessor_task_id FROM task_dependencies WHERE task_id = :taskId")
    suspend fun getPredecessorIds(taskId: Long): List<Long>
    
    /**
     * Get successor IDs only (useful for calculations).
     */
    @Query("SELECT task_id FROM task_dependencies WHERE predecessor_task_id = :taskId")
    suspend fun getSuccessorIds(taskId: Long): List<Long>
    
    /**
     * Get all dependencies for tasks within a specific project.
     * Requires a join with tasks table.
     */
    @Query("""
        SELECT td.* FROM task_dependencies td
        INNER JOIN tasks t ON td.task_id = t.id
        WHERE t.projectId = :projectId
    """)
    fun getDependenciesForProject(projectId: Long): Flow<List<TaskDependency>>
    
    /**
     * Get all dependencies for a project (non-Flow version for calculations).
     */
    @Query("""
        SELECT td.* FROM task_dependencies td
        INNER JOIN tasks t ON td.task_id = t.id
        WHERE t.projectId = :projectId
    """)
    suspend fun getDependenciesForProjectSync(projectId: Long): List<TaskDependency>
    
    /**
     * Get a specific dependency by ID.
     */
    @Query("SELECT * FROM task_dependencies WHERE id = :id")
    suspend fun getDependencyById(id: Long): TaskDependency?
    
    /**
     * Check if a specific dependency exists.
     */
    @Query("""
        SELECT EXISTS(
            SELECT 1 FROM task_dependencies 
            WHERE task_id = :taskId AND predecessor_task_id = :predecessorId
        )
    """)
    suspend fun dependencyExists(taskId: Long, predecessorId: Long): Boolean
    
    /**
     * Insert a new dependency. Returns the generated ID.
     */
    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertDependency(dependency: TaskDependency): Long
    
    /**
     * Insert multiple dependencies at once.
     */
    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertDependencies(dependencies: List<TaskDependency>)
    
    /**
     * Delete a dependency.
     */
    @Delete
    suspend fun deleteDependency(dependency: TaskDependency)
    
    /**
     * Delete a specific dependency by task and predecessor.
     */
    @Query("DELETE FROM task_dependencies WHERE task_id = :taskId AND predecessor_task_id = :predecessorId")
    suspend fun deleteDependency(taskId: Long, predecessorId: Long)
    
    /**
     * Delete all dependencies for a task (both as dependent and predecessor).
     */
    @Query("DELETE FROM task_dependencies WHERE task_id = :taskId OR predecessor_task_id = :taskId")
    suspend fun deleteAllDependenciesForTask(taskId: Long)
    
    /**
     * Delete all predecessors for a task (to replace with new set).
     */
    @Query("DELETE FROM task_dependencies WHERE task_id = :taskId")
    suspend fun deletePredecessorsForTask(taskId: Long)
    
    /**
     * Count dependencies for a task (how many predecessors it has).
     */
    @Query("SELECT COUNT(*) FROM task_dependencies WHERE task_id = :taskId")
    suspend fun getPredecessorCount(taskId: Long): Int
}

