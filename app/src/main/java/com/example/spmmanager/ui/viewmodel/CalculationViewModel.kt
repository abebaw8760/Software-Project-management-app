package com.example.spmmanager.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.spmmanager.data.entity.Task
import com.example.spmmanager.data.repository.*
import com.example.spmmanager.data.scheduling.*
import com.example.spmmanager.domain.calculation.*
import kotlinx.coroutines.flow.*
import kotlin.math.ceil
import kotlin.math.max

class CalculationViewModel(
    private val projectId: Long,
    private val taskRepository: TaskRepository,
    private val dependencyRepository: TaskDependencyRepository,
    private val baselineRepository: ProjectBaselineRepository,
    private val costSnapshotRepository: CostSnapshotRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(CalculationUiState())
    val uiState: StateFlow<CalculationUiState> = _uiState

    init {
        combine(
            taskRepository.getTasksByProjectId(projectId),
            dependencyRepository.getDependenciesForProject(projectId),
            baselineRepository.observeLatestBaseline(projectId),
            costSnapshotRepository.getSnapshotsByProjectId(projectId)
        ) { tasks, dependencies, baseline, snapshots ->

            val cpm = computeCpm(tasks, dependencies)
            val pert = computePert(tasks, cpm)
            val evm = computeEvm(tasks, baseline, snapshots)

            CalculationUiState(
                tasks = tasks,
                dependencies = dependencies,
                latestBaseline = baseline,
                snapshots = snapshots,
                cpm = cpm,
                pertSummaries = pert,
                evm = evm
            )
        }.onEach { _uiState.value = it }
            .launchIn(viewModelScope)
    }

    private fun computeCpm(
        tasks: List<Task>,
        dependencies: List<TaskDependency>
    ): CpmResult? {
        if (tasks.isEmpty()) return null

        val depMap = dependencies.groupBy { it.taskId }
            .mapValues { it.value.map { d -> d.predecessorTaskId } }

        val cpmTasks = tasks.map {
            CpmTask(
                id = it.id,
                name = it.title,
                durationDays = resolveDurationDays(it),
                predecessors = depMap[it.id].orEmpty()
            )
        }

        return try {
            CpmCalculator.compute(cpmTasks)
        } catch (_: IllegalArgumentException) {
            null
        }
    }

    private fun computePert(
        tasks: List<Task>,
        cpm: CpmResult?
    ): List<PertSummary> {

        val criticalIds = cpm?.criticalPath?.toSet().orEmpty()

        return tasks.mapNotNull { task ->
            val pert = PertCalculator.calculate(
                PertInput(
                    task.optimisticDays,
                    task.mostLikelyDays,
                    task.pessimisticDays
                )
            ) ?: return@mapNotNull null

            val risk = RiskClassifier.classify(
                expectedDuration = pert.expectedDuration,
                standardDeviation = pert.standardDeviation,
                isCritical = criticalIds.contains(task.id)
            )

            PertSummary(
                taskId = task.id,
                title = task.title,
                expectedDuration = pert.expectedDuration,
                variance = pert.variance,
                standardDeviation = pert.standardDeviation,
                riskLevel = risk
            )
        }
    }

    private fun computeEvm(
        tasks: List<Task>,
        baseline: ProjectBaseline?,
        snapshots: List<CostSnapshot>
    ): EvmResult? {

        val bac = baseline?.bac ?: tasks.sumOf { it.costEstimate }
        if (bac == 0.0) return null

        val snap = snapshots.maxByOrNull { it.timestamp }
        val planned = snap?.plannedPercentComplete ?: 0.0
        val actual = snap?.actualPercentComplete ?: 0.0
        val actualCost = snap?.actualCostToDate ?: tasks.sumOf { it.actualCost }

        return EvmCalculator.calculate(
            EvmInputs(bac, planned, actual, actualCost)
        )
    }

    private fun resolveDurationDays(task: Task): Double {
        task.durationDays?.let { return it.toDouble() }

        val pert = PertCalculator.calculate(
            PertInput(task.optimisticDays, task.mostLikelyDays, task.pessimisticDays)
        )
        if (pert != null) return pert.expectedDuration

        val dayMs = 86_400_000.0
        val fromDates =
            if (task.endDate > task.startDate)
                (task.endDate - task.startDate) / dayMs
            else 0.0

        return max(1.0, ceil(fromDates))
    }
}

data class PertSummary(
    val taskId: Long,
    val title: String,
    val expectedDuration: Double,
    val variance: Double,
    val standardDeviation: Double,
    val riskLevel: RiskLevel
)

data class CalculationUiState(
    val tasks: List<Task> = emptyList(),
    val dependencies: List<TaskDependency> = emptyList(),
    val latestBaseline: ProjectBaseline? = null,
    val snapshots: List<CostSnapshot> = emptyList(),
    val cpm: CpmResult? = null,
    val pertSummaries: List<PertSummary> = emptyList(),
    val evm: EvmResult? = null
)
