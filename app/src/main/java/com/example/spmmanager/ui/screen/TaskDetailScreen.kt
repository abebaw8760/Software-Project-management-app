 got problempackage com.example.spmmanager.ui.screen

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Calculate
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material.icons.filled.TrendingDown
import androidx.compose.material.icons.filled.TrendingUp
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.spmmanager.data.service.AIService
import com.example.spmmanager.domain.calculation.*
import com.example.spmmanager.navigation.Screen
import com.example.spmmanager.ui.viewmodel.TaskViewModel
import com.example.spmmanager.ui.viewmodel.calculationViewModel
import com.example.spmmanager.ui.viewmodel.taskViewModel
import com.example.spmmanager.ui.viewmodel.CalculationUiState
import com.example.spmmanager.ui.viewmodel.PertSummary
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TaskDetailScreen(
    taskId: Long,
    projectId: Long,
    onNavigateBack: () -> Unit,
    onNavigateToCalculations: () -> Unit,
    taskViewModel: TaskViewModel = taskViewModel(projectId)
) {
    val tasks by taskViewModel.tasks.collectAsState()
    val task = tasks.find { it.id == taskId }
    
    // Get calculation data for PERT Risk Analysis
    val calculationViewModel = calculationViewModel(
        projectId = projectId,
        key = projectId.toString()
    )
    val calcUiState by calculationViewModel.uiState.collectAsState()
    val pertSummary = calcUiState.pertSummaries.find { it.taskId == taskId }
    
    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        task?.title ?: "Task Details",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold
                    )
                },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Back")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.surface
                )
            )
        },
        floatingActionButton = {
            FloatingActionButton(
                onClick = onNavigateToCalculations,
                containerColor = MaterialTheme.colorScheme.primary
            ) {
                Icon(
                    Icons.Default.Calculate,
                    contentDescription = "Calculate PERT, CPM, EVM"
                )
            }
        },
        containerColor = MaterialTheme.colorScheme.background
    ) { paddingValues ->
        if (task == null) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues),
                contentAlignment = androidx.compose.ui.Alignment.Center
            ) {
                Text("Task not found")
            }
        } else {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues)
                    .padding(16.dp)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Card(modifier = Modifier.fillMaxWidth()) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Text(
                            "Task Information",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                        HorizontalDivider()
                        
                        InfoRow("Title", task.title)
                        InfoRow("Description", task.description.ifBlank { "No description" })
                        InfoRow("Status", task.status)
                        InfoRow("Assignee", task.assignee.ifBlank { "Unassigned" })
                        
                        val dateFormat = SimpleDateFormat("MMM dd, yyyy", Locale.getDefault())
                        InfoRow("Start Date", dateFormat.format(Date(task.startDate)))
                        InfoRow("End Date", dateFormat.format(Date(task.endDate)))
                        
                        task.durationDays?.let {
                            InfoRow("Duration", "$it days")
                        }
                        
                        InfoRow("Total Cost", "$${String.format("%.2f", task.cost)}")
                        
                task.predecessorIds?.let {
                    InfoRow("Precedence", it)
                }
            }
        }
        
        // AI Suggest Duration Card
        AISuggestDurationCard(task)
        
        // PERT Risk Analysis (replaces PERT Estimates card)
                if (pertSummary != null) {
                    Card(modifier = Modifier.fillMaxWidth()) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Text(
                                "PERT Risk Analysis",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold
                            )
                            HorizontalDivider()
                            
                            // Risk Level Chip
                            RiskChip(pertSummary.riskLevel)
                            
                            // PERT Results
                            InfoRow("Expected Duration", "${String.format("%.2f", pertSummary.expectedDuration)} days")
                            InfoRow("Variance", String.format("%.2f", pertSummary.variance))
                            InfoRow("Standard Deviation", String.format("%.2f", pertSummary.standardDeviation))
                            
                            // Show if task is on critical path
                            val isCritical = calcUiState.cpm?.criticalPath?.contains(taskId) == true
                            if (isCritical) {
                                Spacer(modifier = Modifier.height(8.dp))
                                AssistChip(
                                    onClick = {},
                                    label = { Text("Critical Path Task") },
                                    colors = AssistChipDefaults.assistChipColors(
                                        containerColor = MaterialTheme.colorScheme.errorContainer
                                    )
                                )
                            }
                        }
                    }
                } else if (task.optimisticDays != null || task.mostLikelyDays != null || task.pessimisticDays != null) {
                    // Fallback: Show basic PERT estimates if calculation not available
                    Card(modifier = Modifier.fillMaxWidth()) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Text(
                                "PERT Estimates",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold
                            )
                            HorizontalDivider()
                            
                            task.optimisticDays?.let { InfoRow("Optimistic", "$it days") }
                            task.mostLikelyDays?.let { InfoRow("Most Likely", "$it days") }
                            task.pessimisticDays?.let { InfoRow("Pessimistic", "$it days") }
                            
                            Text(
                                "Calculate PERT Risk Analysis using the Calculate button",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
                
                // EVM Analysis Card (shows saved EVM data from calculations)
                EvmCard(calcUiState)
                
                // EVM Suggestions Card
                calcUiState.evm?.let { evm ->
                    EvmSuggestionCard(evm)
                }
                
                // AI Explain Metrics Card
                if (calcUiState.evm != null || pertSummary != null) {
                    AIExplainMetricsCard(
                        evm = calcUiState.evm,
                        pertSummary = pertSummary
                    )
                }
                
                // Risk Alert (if high risk)
                val evm = calcUiState.evm
                val isHighRisk = evm != null && (
                    evm.cv < -1000 || 
                    evm.spi < 0.8 || 
                    pertSummary?.riskLevel == RiskLevel.BAD
                )
                if (isHighRisk) {
                    AIRiskAlertCard(
                        evm = evm,
                        pertSummary = pertSummary
                    )
                }
            }
        }
    }
}

@Composable
private fun InfoRow(label: String, value: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            label,
            style = MaterialTheme.typography.bodyMedium,
            fontWeight = FontWeight.Medium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Text(
            value,
            style = MaterialTheme.typography.bodyMedium,
            fontWeight = FontWeight.Normal
        )
    }
}

@Composable
private fun RiskChip(level: RiskLevel) {
    val (label, color) = when (level) {
        RiskLevel.GOOD -> "GOOD" to MaterialTheme.colorScheme.primary
        RiskLevel.ACCEPTABLE -> "ACCEPTABLE" to MaterialTheme.colorScheme.tertiary
        RiskLevel.BAD -> "BAD" to MaterialTheme.colorScheme.error
    }

    AssistChip(
        onClick = {},
        label = { Text(label) },
        colors = AssistChipDefaults.assistChipColors(
            containerColor = color.copy(alpha = 0.15f)
        )
    )
}

@Composable
fun EvmCard(ui: CalculationUiState) {
    Card(modifier = Modifier.fillMaxWidth()) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Text("EVM Analysis", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            HorizontalDivider()

            if (ui.evm == null) {
                Text(
                    "No EVM data available.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            } else {
                InfoRow("Planned Value (PV)", "$${String.format("%.2f", ui.evm.pv)}")
                InfoRow("Earned Value (EV)", "$${String.format("%.2f", ui.evm.ev)}")
                InfoRow("Actual Cost (AC)", "$${String.format("%.2f", ui.evm.ac)}")
                InfoRow("Cost Variance (CV)", "$${String.format("%.2f", ui.evm.cv)}")
                InfoRow("Schedule Variance (SV)", "$${String.format("%.2f", ui.evm.sv)}")
                InfoRow("CPI", String.format("%.2f", ui.evm.cpi))
                InfoRow("SPI", String.format("%.2f", ui.evm.spi))
                InfoRow("EAC", "$${String.format("%.2f", ui.evm.eac)}")
            }
        }
    }
}

@Composable
fun EvmSuggestionCard(evm: EvmResult) {
    val sv = evm.sv
    val cv = evm.cv
    
    // Determine schedule status
    val (scheduleMessage, scheduleIcon, scheduleColor) = when {
        sv < 0 -> Triple(
            "Project is taking longer than planned",
            Icons.Default.TrendingDown,
            MaterialTheme.colorScheme.error
        )
        sv > 0 -> Triple(
            "Project is taking shorter than planned",
            Icons.Default.TrendingUp,
            MaterialTheme.colorScheme.tertiary
        )
        else -> Triple(
            "Project is done within time",
            Icons.Default.CheckCircle,
            MaterialTheme.colorScheme.primary
        )
    }
    
    // Determine cost status
    val (costMessage, costIcon, costColor) = when {
        cv < 0 -> Triple(
            "Over budget",
            Icons.Default.Warning,
            MaterialTheme.colorScheme.error
        )
        cv > 0 -> Triple(
            "Under budget",
            Icons.Default.CheckCircle,
            MaterialTheme.colorScheme.tertiary
        )
        else -> Triple(
            "On budget",
            Icons.Default.CheckCircle,
            MaterialTheme.colorScheme.primary
        )
    }
    
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
        )
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Text(
                "Suggestions & Insights",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
            HorizontalDivider()
            
            // Schedule Variance Suggestion
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = scheduleIcon,
                    contentDescription = null,
                    tint = scheduleColor,
                    modifier = Modifier.size(24.dp)
                )
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        "Schedule Performance",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        fontWeight = FontWeight.Medium
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        scheduleMessage,
                        style = MaterialTheme.typography.bodyMedium,
                        color = scheduleColor
                    )
                    Text(
                        "SV: $${String.format("%.2f", sv)}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
            
            // Cost Variance Suggestion
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = costIcon,
                    contentDescription = null,
                    tint = costColor,
                    modifier = Modifier.size(24.dp)
                )
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        "Cost Performance",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        fontWeight = FontWeight.Medium
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        costMessage,
                        style = MaterialTheme.typography.bodyMedium,
                        color = costColor
                    )
                    Text(
                        "CV: $${String.format("%.2f", cv)}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }
}

@Composable
private fun AISuggestDurationCard(task: com.example.spmmanager.data.entity.Task) {
    var isLoading by remember { mutableStateOf(false) }
    var suggestion by remember { mutableStateOf<String?>(null) }
    var error by remember { mutableStateOf<String?>(null) }
    val scope = rememberCoroutineScope()
    
    Card(modifier = Modifier.fillMaxWidth()) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                "AI Duration Suggestion",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
            HorizontalDivider()
            
            Button(
                onClick = {
                    isLoading = true
                    error = null
                    suggestion = null
                    scope.launch {
                        try {
                            val result = AIService.suggestDuration(
                                title = task.title,
                                description = task.description,
                                durationDays = task.durationDays,
                                optimisticDays = task.optimisticDays,
                                mostLikelyDays = task.mostLikelyDays,
                                pessimisticDays = task.pessimisticDays
                            )
                            result.onSuccess {
                                suggestion = it
                                isLoading = false
                            }.onFailure {
                                error = it.message ?: "Failed to get suggestion"
                                isLoading = false
                            }
                        } catch (e: Exception) {
                            error = e.message ?: "An error occurred"
                            isLoading = false
                        }
                    }
                },
                enabled = !isLoading,
                modifier = Modifier.fillMaxWidth()
            ) {
                if (isLoading) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(16.dp),
                        color = MaterialTheme.colorScheme.onPrimary
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                }
                Text("AI Suggest Duration")
            }
            
            if (suggestion != null) {
                Card(
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.3f)
                    )
                ) {
                    Text(
                        text = suggestion ?: "",
                        modifier = Modifier.padding(12.dp),
                        style = MaterialTheme.typography.bodyMedium
                    )
                }
            }
            
            if (error != null) {
                Text(
                    text = "Error: $error",
                    color = MaterialTheme.colorScheme.error,
                    style = MaterialTheme.typography.bodySmall,
                    modifier = Modifier.padding(vertical = 4.dp)
                )
            }
        }
    }
}

@Composable
private fun AIExplainMetricsCard(
    evm: EvmResult?,
    pertSummary: PertSummary?
) {
    var isLoading by remember { mutableStateOf(false) }
    var explanation by remember { mutableStateOf<String?>(null) }
    var error by remember { mutableStateOf<String?>(null) }
    var isExpanded by remember { mutableStateOf(false) }
    val scope = rememberCoroutineScope()
    
    Card(modifier = Modifier.fillMaxWidth()) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    "AI Metrics Explanation",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
                IconButton(onClick = { isExpanded = !isExpanded }) {
                    Icon(
                        imageVector = if (isExpanded) Icons.Default.ExpandLess else Icons.Default.ExpandMore,
                        contentDescription = if (isExpanded) "Collapse" else "Expand"
                    )
                }
            }
            HorizontalDivider()
            
            Button(
                onClick = {
                    isLoading = true
                    error = null
                    explanation = null
                    scope.launch {
                        try {
                            val result = AIService.explainMetrics(
                                cpi = evm?.cpi,
                                spi = evm?.spi,
                                expectedDuration = pertSummary?.expectedDuration,
                                riskLevel = pertSummary?.riskLevel?.name
                            )
                            result.onSuccess {
                                explanation = it
                                isLoading = false
                                isExpanded = true
                            }.onFailure {
                                error = it.message ?: "Failed to get explanation"
                                isLoading = false
                            }
                        } catch (e: Exception) {
                            error = e.message ?: "An error occurred"
                            isLoading = false
                        }
                    }
                },
                enabled = !isLoading,
                modifier = Modifier.fillMaxWidth()
            ) {
                if (isLoading) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(16.dp),
                        color = MaterialTheme.colorScheme.onPrimary
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                }
                Text("Explain Metrics")
            }
            
            if (isExpanded && explanation != null) {
                Card(
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.3f)
                    )
                ) {
                    Text(
                        text = explanation ?: "",
                        modifier = Modifier.padding(12.dp),
                        style = MaterialTheme.typography.bodyMedium
                    )
                }
            }
            
            if (error != null) {
                Text(
                    text = "Error: $error",
                    color = MaterialTheme.colorScheme.error,
                    style = MaterialTheme.typography.bodySmall,
                    modifier = Modifier.padding(vertical = 4.dp)
                )
            }
        }
    }
}

@Composable
private fun AIRiskAlertCard(
    evm: EvmResult?,
    pertSummary: PertSummary?
) {
    var isLoading by remember { mutableStateOf(false) }
    var insight by remember { mutableStateOf<String?>(null) }
    var error by remember { mutableStateOf<String?>(null) }
    var showInsight by remember { mutableStateOf(false) }
    val scope = rememberCoroutineScope()
    
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.3f)
        )
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    Icons.Default.Warning,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.error
                )
                Text(
                    "AI Alert: High Risk",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.error
                )
            }
            HorizontalDivider()
            
            AssistChip(
                onClick = {
                    if (insight == null && !isLoading) {
                        isLoading = true
                        error = null
                        scope.launch {
                            try {
                                val result = AIService.getRiskInsight(
                                    cv = evm?.cv,
                                    spi = evm?.spi,
                                    riskLevel = pertSummary?.riskLevel?.name
                                )
                                result.onSuccess {
                                    insight = it
                                    showInsight = true
                                    isLoading = false
                                }.onFailure {
                                    error = it.message ?: "Failed to get insight"
                                    isLoading = false
                                }
                            } catch (e: Exception) {
                                error = e.message ?: "An error occurred"
                                isLoading = false
                            }
                        }
                    } else {
                        showInsight = !showInsight
                    }
                },
                label = {
                    if (isLoading) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(16.dp),
                            color = MaterialTheme.colorScheme.error
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Loading...")
                    } else {
                        Text(if (showInsight && insight != null) "Hide Insight" else "Get AI Insight")
                    }
                },
                colors = AssistChipDefaults.assistChipColors(
                    containerColor = MaterialTheme.colorScheme.errorContainer
                )
            )
            
            if (showInsight && insight != null) {
                Card(
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.surface
                    )
                ) {
                    Text(
                        text = insight ?: "",
                        modifier = Modifier.padding(12.dp),
                        style = MaterialTheme.typography.bodyMedium
                    )
                }
            }
            
            if (error != null) {
                Text(
                    text = "Error: $error",
                    color = MaterialTheme.colorScheme.error,
                    style = MaterialTheme.typography.bodySmall,
                    modifier = Modifier.padding(vertical = 4.dp)
                )
            }
        }
    }
}

