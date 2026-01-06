package com.example.spmmanager.data.repository

import com.example.spmmanager.data.dao.TaskDao
import com.example.spmmanager.data.entity.Task
import kotlinx.coroutines.flow.Flow

class TaskRepository(private val taskDao: TaskDao) {
    fun getTasksByProjectId(projectId: Long): Flow<List<Task>> = 
        taskDao.getTasksByProjectId(projectId)

    fun getTasksByProjectIdAndStatus(projectId: Long, status: String): Flow<List<Task>> = 
        taskDao.getTasksByProjectIdAndStatus(projectId, status)

    suspend fun getTaskById(id: Long): Task? = taskDao.getTaskById(id)

    suspend fun insertTask(task: Task): Long = taskDao.insertTask(task)

    suspend fun updateTask(task: Task) = taskDao.updateTask(task)

    suspend fun deleteTask(task: Task) = taskDao.deleteTask(task)

    suspend fun deleteTaskById(id: Long) = taskDao.deleteTaskById(id)
    
    // ===================== NEW METHODS (v2) - Scheduling & Calculations =====================
    
    /**
     * Get all tasks for a project (non-Flow, for calculations).
     */
    suspend fun getTasksByProjectIdSync(projectId: Long): List<Task> =
        taskDao.getTasksByProjectIdSync(projectId)
    
    /**
     * Get multiple tasks by their IDs.
     */
    suspend fun getTasksByIds(taskIds: List<Long>): List<Task> =
        taskDao.getTasksByIds(taskIds)
    
    /**
     * Get tasks with PERT estimates.
     */
    suspend fun getTasksWithPertEstimates(projectId: Long): List<Task> =
        taskDao.getTasksWithPertEstimates(projectId)
    
    /**
     * Get total planned cost for a project (sum of cost_estimate).
     */
    suspend fun getTotalCostEstimate(projectId: Long): Double =
        taskDao.getTotalCostEstimate(projectId)
    
    /**
     * Get total actual cost for a project (sum of actual_cost).
     */
    suspend fun getTotalActualCost(projectId: Long): Double =
        taskDao.getTotalActualCost(projectId)
    
    /**
     * Get weighted percent complete for a project.
     */
    suspend fun getWeightedPercentComplete(projectId: Long): Double =
        taskDao.getWeightedPercentComplete(projectId)
    
    /**
     * Update percent complete for a task.
     */
    suspend fun updatePercentComplete(taskId: Long, percentComplete: Double) =
        taskDao.updatePercentComplete(taskId, percentComplete)
    
    /**
     * Update actual cost for a task.
     */
    suspend fun updateActualCost(taskId: Long, actualCost: Double) =
        taskDao.updateActualCost(taskId, actualCost)
    
    /**
     * Update cost estimate for a task.
     */
    suspend fun updateCostEstimate(taskId: Long, costEstimate: Double) =
        taskDao.updateCostEstimate(taskId, costEstimate)
    
    /**
     * Update PERT estimates for a task.
     */
    suspend fun updatePertEstimates(taskId: Long, optimistic: Int?, mostLikely: Int?, pessimistic: Int?) =
        taskDao.updatePertEstimates(taskId, optimistic, mostLikely, pessimistic)
    
    /**
     * Update task duration.
     */
    suspend fun updateDuration(taskId: Long, durationDays: Int?) =
        taskDao.updateDuration(taskId, durationDays)
    
    /**
     * Get count of incomplete tasks.
     */
    suspend fun getIncompleteTaskCount(projectId: Long): Int =
        taskDao.getIncompleteTaskCount(projectId)
}

