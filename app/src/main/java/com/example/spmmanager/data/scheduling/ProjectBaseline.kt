package com.example.spmmanager.data.scheduling

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey
import com.example.spmmanager.data.entity.Project

/**
 * Stores baseline data for a project, used in Earned Value Management (EVM) calculations.
 *
 * A baseline captures the original planned budget and schedule against which
 * actual performance is measured.
 */
@Entity(
    tableName = "project_baselines",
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
data class ProjectBaseline(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,

    /**
     * Reference to the parent project.
     */
    @ColumnInfo(name = "project_id")
    val projectId: Long,

    /**
     * Budget at Completion (BAC) - the total planned budget for the project.
     * This is the baseline against which EVM metrics are calculated.
     */
    @ColumnInfo(name = "bac", defaultValue = "0.0")
    val bac: Double = 0.0,

    /**
     * Baseline start date (epoch milliseconds).
     * Nullable if not yet established.
     */
    @ColumnInfo(name = "baseline_start")
    val baselineStart: Long? = null,

    /**
     * Baseline finish/end date (epoch milliseconds).
     * Nullable if not yet established.
     */
    @ColumnInfo(name = "baseline_finish")
    val baselineFinish: Long? = null,

    /**
     * Timestamp when this baseline was created (epoch milliseconds).
     */
    @ColumnInfo(name = "created_at")
    val createdAt: Long,

    /**
     * Timestamp of the last snapshot taken against this baseline.
     * Nullable if no snapshots have been taken yet.
     */
    @ColumnInfo(name = "last_snapshot_at")
    val lastSnapshotAt: Long? = null
)

