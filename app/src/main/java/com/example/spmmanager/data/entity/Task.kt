package com.example.spmmanager.data.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

/**
 * Task entity with scheduling and cost fields for CPM, PERT, and EVM calculations.
 *
 * This entity supports multiple project management methodologies:
 * - CPM (Critical Path Method): Uses durationDays and predecessorIds for dependency tracking
 * - PERT (Program Evaluation and Review Technique): Uses optimisticDays, mostLikelyDays, and pessimisticDays
 * - EVM (Earned Value Management): Uses costEstimate, actualCost, and percentComplete
 *
 * Existing fields (preserved from v1):
 *   - id: Unique task identifier (auto-generated)
 *   - projectId: Foreign key reference to the parent project
 *   - title: Task name/title
 *   - description: Detailed task description
 *   - startDate: Task start date (stored as epoch milliseconds)
 *   - endDate: Task end date (stored as epoch milliseconds)
 *   - assignee: Primary assignee name
 *   - cost: Legacy cost field (preserved for backward compatibility)
 *   - status: Task status (e.g., "To-do", "Doing", "Done")
 *
 * New fields (added in v2):
 *   - durationDays: Duration in days for CPM calculations (nullable)
 *   - optimisticDays: Optimistic duration estimate for PERT (nullable)
 *   - mostLikelyDays: Most likely duration estimate for PERT (nullable)
 *   - pessimisticDays: Pessimistic duration estimate for PERT (nullable)
 *   - costEstimate: Planned/budgeted cost for EVM (default: 0.0)
 *   - actualCost: Actual cost incurred for EVM (default: 0.0)
 *   - percentComplete: Task completion percentage 0.0-100.0 for EVM earned value
 *   - predecessorIds: Comma-separated list of predecessor task IDs for dependencies
 *   - resourceIds: Comma-separated list of resource/user IDs assigned to this task
 *
 * @see Project The parent project entity
 */
@Entity(
    tableName = "tasks",
    foreignKeys = [
        ForeignKey(
            entity = Project::class,
            parentColumns = ["id"],
            childColumns = ["projectId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index(value = ["projectId"])]
)
data class Task(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,

    val projectId: Long,

    val title: String,

    val description: String,

    // Stored as epoch milliseconds (non-nullable, existing field)
    val startDate: Long,

    // Stored as epoch milliseconds (non-nullable, existing field)
    val endDate: Long,

    val assignee: String,

    // Legacy cost field (preserved for backward compatibility)
    val cost: Double,

    // e.g., "To-do", "Doing", "Done"
    val status: String,

    // ===================== NEW FIELDS (v2) =====================

    /**
     * Duration in days (computed or user-provided).
     * Nullable for tasks where duration is not yet determined.
     */
    @ColumnInfo(name = "duration_days")
    val durationDays: Int? = null,

    /**
     * Optimistic duration estimate for PERT calculation.
     * Nullable if PERT is not used.
     */
    @ColumnInfo(name = "optimistic_days")
    val optimisticDays: Int? = null,

    /**
     * Most likely duration estimate for PERT calculation.
     * Nullable if PERT is not used.
     */
    @ColumnInfo(name = "most_likely_days")
    val mostLikelyDays: Int? = null,

    /**
     * Pessimistic duration estimate for PERT calculation.
     * Nullable if PERT is not used.
     */
    @ColumnInfo(name = "pessimistic_days")
    val pessimisticDays: Int? = null,

    /**
     * Planned/budgeted cost for this task (for EVM calculations).
     */
    @ColumnInfo(name = "cost_estimate", defaultValue = "0.0")
    val costEstimate: Double = 0.0,

    /**
     * Actual cost incurred for this task (for EVM calculations).
     */
    @ColumnInfo(name = "actual_cost", defaultValue = "0.0")
    val actualCost: Double = 0.0,

    /**
     * Percentage of task completion (0.0 to 100.0).
     * Used for EVM earned value calculations.
     */
    @ColumnInfo(name = "percent_complete", defaultValue = "0.0")
    val percentComplete: Double = 0.0,

    /**
     * Comma-separated list of predecessor task IDs for dependency tracking.
     * Example: "1,3,5" means this task depends on tasks with IDs 1, 3, and 5.
     * Note: For normalized queries, use TaskDependency table instead.
     */
    @ColumnInfo(name = "predecessor_ids")
    val predecessorIds: String? = null,

    /**
     * Comma-separated list of resource/user IDs assigned to this task.
     * Example: "2,4" means users with IDs 2 and 4 are assigned.
     */
    @ColumnInfo(name = "resource_ids")
    val resourceIds: String? = null
)

