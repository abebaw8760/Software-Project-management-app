package com.example.spmmanager.data.scheduling

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey
import com.example.spmmanager.data.entity.Task

/**
 * Normalized table for task dependencies (predecessor relationships).
 *
 * This provides a cleaner, queryable alternative to the comma-separated
 * predecessorIds field on Task. Use this table for:
 * - CPM (Critical Path Method) calculations
 * - Dependency graph traversal
 * - Finding all successors of a task
 *
 * Relationship: taskId depends on predecessorTaskId
 * (predecessorTaskId must complete before taskId can start)
 *
 * Pros over comma-separated string:
 * - Efficient queries (indexed)
 * - Referential integrity via foreign keys
 * - Easy to add/remove individual dependencies
 *
 * Cons:
 * - Requires join queries
 * - More complex insert/update logic
 */
@Entity(
    tableName = "task_dependencies",
    foreignKeys = [
        ForeignKey(
            entity = Task::class,
            parentColumns = ["id"],
            childColumns = ["task_id"],
            onDelete = ForeignKey.CASCADE
        ),
        ForeignKey(
            entity = Task::class,
            parentColumns = ["id"],
            childColumns = ["predecessor_task_id"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [
        Index(value = ["task_id"]),
        Index(value = ["predecessor_task_id"])
    ]
)
data class TaskDependency(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,

    /**
     * The dependent task (the one that waits).
     * This task cannot start until predecessorTaskId is complete.
     */
    @ColumnInfo(name = "task_id")
    val taskId: Long,

    /**
     * The predecessor task (the one that must finish first).
     */
    @ColumnInfo(name = "predecessor_task_id")
    val predecessorTaskId: Long
)

