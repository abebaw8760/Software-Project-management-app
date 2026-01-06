package com.example.spmmanager.data.database

import androidx.room.Database
import androidx.room.RoomDatabase
import com.example.spmmanager.data.dao.*
import com.example.spmmanager.data.entity.*
import com.example.spmmanager.data.scheduling.CostSnapshot
import com.example.spmmanager.data.scheduling.ProjectBaseline
import com.example.spmmanager.data.scheduling.TaskDependency

@Database(
    entities = [
        // Existing entities (v1)
        Project::class,
        Task::class,
        Risk::class,
        Procurement::class,
        TeamMember::class,
        CommunicationLog::class,
        QualityChecklist::class,
        // New entities (v2) - Scheduling & Cost tracking
        ProjectBaseline::class,
        CostSnapshot::class,
        TaskDependency::class
    ],
    version = 2,
    exportSchema = false
)
abstract class ProjectFlowDatabase : RoomDatabase() {
    // Existing DAOs (v1)
    abstract fun projectDao(): ProjectDao
    abstract fun taskDao(): TaskDao
    abstract fun riskDao(): RiskDao
    abstract fun procurementDao(): ProcurementDao
    abstract fun teamMemberDao(): TeamMemberDao
    abstract fun communicationLogDao(): CommunicationLogDao
    abstract fun qualityChecklistDao(): QualityChecklistDao
    
    // New DAOs (v2) - Scheduling & Cost tracking
    abstract fun projectBaselineDao(): ProjectBaselineDao
    abstract fun costSnapshotDao(): CostSnapshotDao
    abstract fun taskDependencyDao(): TaskDependencyDao
}

