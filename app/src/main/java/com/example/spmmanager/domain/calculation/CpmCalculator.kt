package com.example.spmmanager.domain.calculation

/**
 * CPM (Critical Path Method) task representation.
 */
data class CpmTask(
    val id: Long,
    val name: String,
    val durationDays: Double,
    val predecessors: List<Long>
)

/**
 * Result of CPM calculation containing the critical path.
 */
data class CpmResult(
    val criticalPath: List<Long>,
    val totalDuration: Double
)

/**
 * CPM Calculator implementation.
 * Finds the critical path through a network of tasks.
 */
object CpmCalculator {
    
    /**
     * Compute the critical path for a set of tasks.
     * 
     * @param tasks List of tasks with their dependencies
     * @return CpmResult containing the critical path and total duration
     * @throws IllegalArgumentException if there are cycles or invalid dependencies
     */
    fun compute(tasks: List<CpmTask>): CpmResult {
        if (tasks.isEmpty()) {
            throw IllegalArgumentException("Tasks list cannot be empty")
        }
        
        // Build task map for quick lookup
        val taskMap = tasks.associateBy { it.id }
        
        // Validate all predecessor IDs exist
        tasks.forEach { task ->
            task.predecessors.forEach { predId ->
                if (!taskMap.containsKey(predId)) {
                    throw IllegalArgumentException("Predecessor $predId not found for task ${task.id}")
                }
            }
        }
        
        // Check for cycles using DFS
        val visited = mutableSetOf<Long>()
        val recStack = mutableSetOf<Long>()
        
        fun hasCycle(taskId: Long): Boolean {
            if (recStack.contains(taskId)) return true
            if (visited.contains(taskId)) return false
            
            visited.add(taskId)
            recStack.add(taskId)
            
            val task = taskMap[taskId] ?: return false
            for (predId in task.predecessors) {
                if (hasCycle(predId)) return true
            }
            
            recStack.remove(taskId)
            return false
        }
        
        tasks.forEach { task ->
            if (hasCycle(task.id)) {
                throw IllegalArgumentException("Cycle detected in task dependencies")
            }
        }
        
        // Calculate earliest start and finish times (forward pass)
        val earliestStart = mutableMapOf<Long, Double>()
        val earliestFinish = mutableMapOf<Long, Double>()
        
        fun calculateEarliestTimes(taskId: Long) {
            if (earliestStart.containsKey(taskId)) return
            
            val task = taskMap[taskId] ?: return
            
            if (task.predecessors.isEmpty()) {
                earliestStart[taskId] = 0.0
            } else {
                var maxFinish = 0.0
                for (predId in task.predecessors) {
                    calculateEarliestTimes(predId)
                    val predFinish = earliestFinish[predId] ?: 0.0
                    if (predFinish > maxFinish) {
                        maxFinish = predFinish
                    }
                }
                earliestStart[taskId] = maxFinish
            }
            earliestFinish[taskId] = earliestStart[taskId]!! + task.durationDays
        }
        
        // Calculate all earliest times
        tasks.forEach { calculateEarliestTimes(it.id) }
        
        // Find total project duration
        val totalDuration = earliestFinish.values.maxOrNull() ?: 0.0
        
        // Calculate latest start and finish times (backward pass)
        val latestFinish = mutableMapOf<Long, Double>()
        val latestStart = mutableMapOf<Long, Double>()
        
        // Initialize latest finish for tasks with no successors
        val successors = mutableMapOf<Long, MutableList<Long>>()
        tasks.forEach { task ->
            task.predecessors.forEach { predId ->
                successors.getOrPut(predId) { mutableListOf() }.add(task.id)
            }
        }
        
        fun calculateLatestTimes(taskId: Long) {
            if (latestFinish.containsKey(taskId)) return
            
            val task = taskMap[taskId] ?: return
            val taskSuccessors = successors[taskId] ?: emptyList()
            
            if (taskSuccessors.isEmpty()) {
                latestFinish[taskId] = totalDuration
            } else {
                var minStart = Double.MAX_VALUE
                for (succId in taskSuccessors) {
                    calculateLatestTimes(succId)
                    val succStart = latestStart[succId] ?: totalDuration
                    if (succStart < minStart) {
                        minStart = succStart
                    }
                }
                latestFinish[taskId] = minStart
            }
            latestStart[taskId] = latestFinish[taskId]!! - task.durationDays
        }
        
        // Calculate all latest times
        tasks.forEach { calculateLatestTimes(it.id) }
        
        // Find critical path: tasks where earliest start = latest start
        val criticalPath = tasks
            .filter { task ->
                val es = earliestStart[task.id] ?: 0.0
                val ls = latestStart[task.id] ?: 0.0
                kotlin.math.abs(es - ls) < 0.001 // Account for floating point precision
            }
            .sortedBy { earliestStart[it.id] ?: 0.0 }
            .map { it.id }
        
        return CpmResult(
            criticalPath = criticalPath,
            totalDuration = totalDuration
        )
    }
}

