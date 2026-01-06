package com.example.spmmanager.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.ViewModelStoreOwner
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalContext
import com.example.spmmanager.ProjectFlowApplication
import com.example.spmmanager.data.repository.*

@Composable
fun projectViewModel(): ProjectViewModel {
    val context = LocalContext.current
    val application = context.applicationContext as ProjectFlowApplication
    val repository = application.projectRepository
    
    return viewModel(
        factory = object : ViewModelProvider.Factory {
            @Suppress("UNCHECKED_CAST")
            override fun <T : ViewModel> create(modelClass: Class<T>): T {
                return ProjectViewModel(repository) as T
            }
        }
    )
}

@Composable
fun taskViewModel(projectId: Long): TaskViewModel {
    val context = LocalContext.current
    val application = context.applicationContext as ProjectFlowApplication
    val repository = application.taskRepository
    
    return viewModel(
        factory = object : ViewModelProvider.Factory {
            @Suppress("UNCHECKED_CAST")
            override fun <T : ViewModel> create(modelClass: Class<T>): T {
                return TaskViewModel(repository, projectId) as T
            }
        }
    )
}

@Composable
fun riskViewModel(projectId: Long): RiskViewModel {
    val context = LocalContext.current
    val application = context.applicationContext as ProjectFlowApplication
    val repository = application.riskRepository
    
    return viewModel(
        factory = object : ViewModelProvider.Factory {
            @Suppress("UNCHECKED_CAST")
            override fun <T : ViewModel> create(modelClass: Class<T>): T {
                return RiskViewModel(repository, projectId) as T
            }
        }
    )
}

@Composable
fun procurementViewModel(projectId: Long): ProcurementViewModel {
    val context = LocalContext.current
    val application = context.applicationContext as ProjectFlowApplication
    val repository = application.procurementRepository
    
    return viewModel(
        factory = object : ViewModelProvider.Factory {
            @Suppress("UNCHECKED_CAST")
            override fun <T : ViewModel> create(modelClass: Class<T>): T {
                return ProcurementViewModel(repository, projectId) as T
            }
        }
    )
}

@Composable
fun teamMemberViewModel(projectId: Long): TeamMemberViewModel {
    val context = LocalContext.current
    val application = context.applicationContext as ProjectFlowApplication
    val repository = application.teamMemberRepository
    
    return viewModel(
        factory = object : ViewModelProvider.Factory {
            @Suppress("UNCHECKED_CAST")
            override fun <T : ViewModel> create(modelClass: Class<T>): T {
                return TeamMemberViewModel(repository, projectId) as T
            }
        }
    )
}

@Composable
fun communicationLogViewModel(projectId: Long): CommunicationLogViewModel {
    val context = LocalContext.current
    val application = context.applicationContext as ProjectFlowApplication
    val repository = application.communicationLogRepository
    
    return viewModel(
        factory = object : ViewModelProvider.Factory {
            @Suppress("UNCHECKED_CAST")
            override fun <T : ViewModel> create(modelClass: Class<T>): T {
                return CommunicationLogViewModel(repository, projectId) as T
            }
        }
    )
}

@Composable
fun qualityChecklistViewModel(projectId: Long): QualityChecklistViewModel {
    val context = LocalContext.current
    val application = context.applicationContext as ProjectFlowApplication
    val repository = application.qualityChecklistRepository
    
    return viewModel(
        factory = object : ViewModelProvider.Factory {
            @Suppress("UNCHECKED_CAST")
            override fun <T : ViewModel> create(modelClass: Class<T>): T {
                return QualityChecklistViewModel(repository, projectId) as T
            }
        }
    )
}

@Composable
fun calculationViewModel(projectId: Long, key: String? = null): CalculationViewModel {
    val context = LocalContext.current
    val application = context.applicationContext as ProjectFlowApplication
    val taskRepo = application.taskRepository
    val depRepo = application.taskDependencyRepository
    val baselineRepo = application.projectBaselineRepository
    val snapshotRepo = application.costSnapshotRepository

    return viewModel(
        key = key,
        factory = object : ViewModelProvider.Factory {
            @Suppress("UNCHECKED_CAST")
            override fun <T : ViewModel> create(modelClass: Class<T>): T {
                return CalculationViewModel(
                    projectId = projectId,
                    taskRepository = taskRepo,
                    dependencyRepository = depRepo,
                    baselineRepository = baselineRepo,
                    costSnapshotRepository = snapshotRepo
                ) as T
            }
        }
    )
}

