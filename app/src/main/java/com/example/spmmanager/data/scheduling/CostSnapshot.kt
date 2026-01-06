package com.example.spmmanager.data.scheduling

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey
import com.example.spmmanager.data.entity.Project

/**
 * Records a point-in-time snapshot of project cost and progress data.
 *
 * Used for tracking EVM metrics over time:
 * - Planned Value (PV) derived from plannedPercentComplete × BAC
 * - Earned Value (EV) derived from actualPercentComplete × BAC
 * - Actual Cost (AC) recorded as actualCostToDate
 *
 * Multiple snapshots allow trending of cost/schedule performance.
 */
@Entity(
    tableName = "cost_snapshots",
    foreignKeys = [
        ForeignKey(
            entity = Project::class,
            parentColumns = ["id"],
            childColumns = ["project_id"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index(value = ["project_id"])]
)
data class CostSnapshot(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,

    /**
     * Reference to the parent project.
     */
    @ColumnInfo(name = "project_id")
    val projectId: Long,

    /**
     * Timestamp when this snapshot was taken (epoch milliseconds).
     */
    @ColumnInfo(name = "timestamp")
    val timestamp: Long,

    /**
     * Planned percentage of work that should be complete at this point (0.0 to 100.0).
     * Used to calculate Planned Value (PV).
     */
    @ColumnInfo(name = "planned_percent_complete", defaultValue = "0.0")
    val plannedPercentComplete: Double = 0.0,

    /**
     * Actual percentage of work completed at this point (0.0 to 100.0).
     * Used to calculate Earned Value (EV).
     */
    @ColumnInfo(name = "actual_percent_complete", defaultValue = "0.0")
    val actualPercentComplete: Double = 0.0,

    /**
     * Actual cost incurred to date at the time of this snapshot.
     * This is the Actual Cost (AC) in EVM terminology.
     */
    @ColumnInfo(name = "actual_cost_to_date", defaultValue = "0.0")
    val actualCostToDate: Double = 0.0
)

