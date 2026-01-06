package com.example.spmmanager.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.example.spmmanager.data.repository.*

class ViewModelFactory(
    private val projectRepository: ProjectRepository,
    private val taskRepository: TaskRepository,
    private val riskRepository: RiskRepository,
    private val procurementRepository: ProcurementRepository,
    private val teamMemberRepository: TeamMemberRepository,
    private val communicationLogRepository: CommunicationLogRepository,
    private val qualityChecklistRepository: QualityChecklistRepository
) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(ProjectViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return ProjectViewModel(projectRepository) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}

