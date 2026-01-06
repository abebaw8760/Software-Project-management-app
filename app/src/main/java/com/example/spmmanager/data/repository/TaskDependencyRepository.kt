package com.example.spmmanager.data.repository

import com.example.spmmanager.data.dao.TaskDependencyDao
import com.example.spmmanager.data.scheduling.TaskDependency
import kotlinx.coroutines.flow.Flow

/**
 * Repository for TaskDependency data access.
 * Provides a clean API for managing task dependencies (CPM).
 */
class TaskDependencyRepository(private val dependencyDao: TaskDependencyDao) {
    
    /**
     * Get all predecessors for a task.
     */
    fun getPredecessors(taskId: Long): Flow<List<TaskDependency>> =
        dependencyDao.getPredecessorsForTask(taskId)
    
    /**
     * Get all successors for a task.
     */
    fun getSuccessors(taskId: Long): Flow<List<TaskDependency>> =
        dependencyDao.getSuccessorsForTask(taskId)
    
    /**
     * Get predecessor IDs (non-Flow, for calculations).
     */
    suspend fun getPredecessorIds(taskId: Long): List<Long> =
        dependencyDao.getPredecessorIds(taskId)
    
    /**
     * Get successor IDs (non-Flow, for calculations).
     */
    suspend fun getSuccessorIds(taskId: Long): List<Long> =
        dependencyDao.getSuccessorIds(taskId)
    
    /**
     * Get all dependencies for a project.
     */
    fun getDependenciesForProject(projectId: Long): Flow<List<TaskDependency>> =
        dependencyDao.getDependenciesForProject(projectId)
    
    /**
     * Get all dependencies for a project (sync version for calculations).
     */
    suspend fun getDependenciesForProjectSync(projectId: Long): List<TaskDependency> =
        dependencyDao.getDependenciesForProjectSync(projectId)
    
    /**
     * Check if a dependency exists.
     */
    suspend fun dependencyExists(taskId: Long, predecessorId: Long): Boolean =
        dependencyDao.dependencyExists(taskId, predecessorId)
    
    /**
     * Add a dependency. Returns the generated ID (or -1 if already exists).
     */
    suspend fun addDependency(taskId: Long, predecessorId: Long): Long =
        dependencyDao.insertDependency(
            TaskDependency(taskId = taskId, predecessorTaskId = predecessorId)
        )
    
    /**
     * Add multiple dependencies at once.
     */
    suspend fun addDependencies(dependencies: List<TaskDependency>) =
        dependencyDao.insertDependencies(dependencies)
    
    /**
     * Remove a specific dependency.
     */
    suspend fun removeDependency(taskId: Long, predecessorId: Long) =
        dependencyDao.deleteDependency(taskId, predecessorId)
    
    /**
     * Remove all dependencies involving a task.
     */
    suspend fun removeAllDependenciesForTask(taskId: Long) =
        dependencyDao.deleteAllDependenciesForTask(taskId)
    
    /**
     * Replace all predecessors for a task with a new set.
     */
    suspend fun replacePredecessors(taskId: Long, predecessorIds: List<Long>) {
        dependencyDao.deletePredecessorsForTask(taskId)
        if (predecessorIds.isNotEmpty()) {
            val dependencies = predecessorIds.map { predId ->
                TaskDependency(taskId = taskId, predecessorTaskId = predId)
            }
            dependencyDao.insertDependencies(dependencies)
        }
    }
    
    /**
     * Get predecessor count for a task.
     */
    suspend fun getPredecessorCount(taskId: Long): Int =
        dependencyDao.getPredecessorCount(taskId)
}

