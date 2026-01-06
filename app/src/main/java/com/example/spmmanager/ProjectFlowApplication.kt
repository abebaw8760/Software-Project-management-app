package com.example.spmmanager

import android.app.Application
import androidx.room.Room
import com.example.spmmanager.data.database.Migrations
import com.example.spmmanager.data.database.ProjectFlowDatabase
import com.example.spmmanager.data.repository.*

class ProjectFlowApplication : Application() {
    val database: ProjectFlowDatabase by lazy {
        Room.databaseBuilder(
            applicationContext,
            ProjectFlowDatabase::class.java,
            "projectflow_database"
        )
            .addMigrations(Migrations.MIGRATION_1_2)
            .build()
    }

    val projectRepository: ProjectRepository by lazy {
        ProjectRepository(database.projectDao())
    }

    val taskRepository: TaskRepository by lazy {
        TaskRepository(database.taskDao())
    }

    val riskRepository: RiskRepository by lazy {
        RiskRepository(database.riskDao())
    }

    val procurementRepository: ProcurementRepository by lazy {
        ProcurementRepository(database.procurementDao())
    }

    val teamMemberRepository: TeamMemberRepository by lazy {
        TeamMemberRepository(database.teamMemberDao())
    }

    val communicationLogRepository: CommunicationLogRepository by lazy {
        CommunicationLogRepository(database.communicationLogDao())
    }

    val qualityChecklistRepository: QualityChecklistRepository by lazy {
        QualityChecklistRepository(database.qualityChecklistDao())
    }
    
    // New repositories (v2) - Scheduling & Cost tracking
    val projectBaselineRepository: ProjectBaselineRepository by lazy {
        ProjectBaselineRepository(database.projectBaselineDao())
    }
    
    val costSnapshotRepository: CostSnapshotRepository by lazy {
        CostSnapshotRepository(database.costSnapshotDao())
    }
    
    val taskDependencyRepository: TaskDependencyRepository by lazy {
        TaskDependencyRepository(database.taskDependencyDao())
    }
}

