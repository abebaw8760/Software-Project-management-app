package com.example.spmmanager.ui.screen

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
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
import com.example.spmmanager.data.entity.Project
import com.example.spmmanager.data.service.AIService
import com.example.spmmanager.ui.viewmodel.ProjectViewModel
import com.example.spmmanager.ui.viewmodel.calculationViewModel
import com.example.spmmanager.ui.viewmodel.projectViewModel
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AIChatScreen(
    onNavigateBack: () -> Unit,
    projectViewModel: ProjectViewModel = projectViewModel()
) {
    val projects by projectViewModel.allProjects.collectAsState()
    var selectedProjectId by remember { mutableStateOf<Long?>(null) }
    var isAnalyzing by remember { mutableStateOf(false) }
    var aiSuggestion by remember { mutableStateOf<String?>(null) }
    var error by remember { mutableStateOf<String?>(null) }
    val scope = rememberCoroutineScope()
    
    // Get calculation data for selected project
    val calculationViewModel = selectedProjectId?.let { 
        calculationViewModel(it, "ai_chat_$it")
    }
    val calcUiState = calculationViewModel?.uiState?.collectAsState()?.value
    
    Scaffold(
        topBar = {
            TopAppBar(
                title = { 
                    Text(
                        "AI Project Analysis",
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
        containerColor = MaterialTheme.colorScheme.background
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(16.dp)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Project Selection Card
            Card(modifier = Modifier.fillMaxWidth()) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text(
                        "Select Project",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    
                    if (projects.isEmpty()) {
                        Text(
                            "No projects available. Create a project first.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    } else {
                        var expanded by remember { mutableStateOf(false) }
                        
                        ExposedDropdownMenuBox(
                            expanded = expanded,
                            onExpandedChange = { expanded = !expanded }
                        ) {
                            OutlinedTextField(
                                value = projects.find { it.id == selectedProjectId }?.title ?: "",
                                onValueChange = {},
                                readOnly = true,
                                label = { Text("Project") },
                                trailingIcon = {
                                    ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded)
                                },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .menuAnchor()
                            )
                            
                            ExposedDropdownMenu(
                                expanded = expanded,
                                onDismissRequest = { expanded = false }
                            ) {
                                projects.forEach { project ->
                                    DropdownMenuItem(
                                        text = { Text(project.title) },
                                        onClick = {
                                            selectedProjectId = project.id
                                            expanded = false
                                            aiSuggestion = null
                                            error = null
                                        }
                                    )
                                }
                            }
                        }
                    }
                }
            }
            
            // Project Summary Card (if project selected)
            selectedProjectId?.let { projectId ->
                val project = projects.find { it.id == projectId }
                project?.let { proj ->
                    Card(modifier = Modifier.fillMaxWidth()) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text(
                                "Project Summary",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold
                            )
                            
                            ProjectInfoRow("Status", proj.status)
                            ProjectInfoRow("Budget", "$${String.format("%.2f", proj.budget)}")
                            
                            calcUiState?.let { state ->
                                val totalTasks = state.tasks.size
                                val completedTasks = state.tasks.count { it.status == "Completed" }
                                ProjectInfoRow("Tasks", "$completedTasks/$totalTasks completed")
                                
                                state.evm?.let { evm ->
                                    HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp))
                                    Text(
                                        "EVM Metrics",
                                        style = MaterialTheme.typography.titleSmall,
                                        fontWeight = FontWeight.Bold
                                    )
                                    ProjectInfoRow("CPI", String.format("%.2f", evm.cpi))
                                    ProjectInfoRow("SPI", String.format("%.2f", evm.spi))
                                    ProjectInfoRow("Cost Variance", "$${String.format("%.2f", evm.cv)}")
                                    ProjectInfoRow("Schedule Variance", "$${String.format("%.2f", evm.sv)}")
                                }
                                
                                state.pertSummaries.takeIf { it.isNotEmpty() }?.let { pert ->
                                    HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp))
                                    Text(
                                        "Risk Analysis",
                                        style = MaterialTheme.typography.titleSmall,
                                        fontWeight = FontWeight.Bold
                                    )
                                    val highRiskCount = pert.count { it.riskLevel.name == "BAD" }
                                    val criticalCount = state.cpm?.criticalPath?.size ?: 0
                                    ProjectInfoRow("High Risk Tasks", highRiskCount.toString())
                                    ProjectInfoRow("Critical Path Tasks", criticalCount.toString())
                                }
                            }
                        }
                    }
                    
                    // AI Analysis Button
                    Button(
                        onClick = {
                            isAnalyzing = true
                            error = null
                            aiSuggestion = null
                            
                            scope.launch {
                                try {
                                    val state = calcUiState
                                    val totalTasks = state?.tasks?.size ?: 0
                                    val completedTasks = state?.tasks?.count { it.status == "Completed" } ?: 0
                                    val evm = state?.evm
                                    val pertSummaries = state?.pertSummaries ?: emptyList()
                                    val criticalPathSize = state?.cpm?.criticalPath?.size ?: 0
                                    val highRiskCount = pertSummaries.count { it.riskLevel.name == "BAD" }
                                    val avgExpectedDuration = pertSummaries.takeIf { it.isNotEmpty() }
                                        ?.map { it.expectedDuration }
                                        ?.average()
                                    
                                    val result = AIService.analyzeProject(
                                        projectTitle = proj.title,
                                        projectDescription = proj.description,
                                        projectStatus = proj.status,
                                        projectBudget = proj.budget,
                                        totalTasks = totalTasks,
                                        completedTasks = completedTasks,
                                        evmCpi = evm?.cpi,
                                        evmSpi = evm?.spi,
                                        evmCv = evm?.cv,
                                        evmSv = evm?.sv,
                                        criticalPathTasks = criticalPathSize,
                                        highRiskTasks = highRiskCount,
                                        pertAverageExpectedDuration = avgExpectedDuration
                                    )
                                    
                                    result.onSuccess {
                                        aiSuggestion = it
                                        isAnalyzing = false
                                    }.onFailure {
                                        error = it.message ?: "Failed to get AI analysis"
                                        isAnalyzing = false
                                    }
                                } catch (e: Exception) {
                                    error = e.message ?: "An error occurred"
                                    isAnalyzing = false
                                }
                            }
                        },
                        enabled = !isAnalyzing,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        if (isAnalyzing) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(16.dp),
                                color = MaterialTheme.colorScheme.onPrimary
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                        }
                        Text(if (isAnalyzing) "Analyzing..." else "Get AI Suggestions")
                    }
                    
                    // AI Suggestion Display
                    aiSuggestion?.let { suggestion ->
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            colors = CardDefaults.cardColors(
                                containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.3f)
                            )
                        ) {
                            Column(
                                modifier = Modifier.padding(16.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Text(
                                    "AI Suggestions",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold
                                )
                                HorizontalDivider()
                                Text(
                                    text = suggestion,
                                    style = MaterialTheme.typography.bodyMedium
                                )
                            }
                        }
                    }
                    
                    // Error Display
                    error?.let { err ->
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            colors = CardDefaults.cardColors(
                                containerColor = MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.3f)
                            )
                        ) {
                            Text(
                                text = "Error: $err",
                                color = MaterialTheme.colorScheme.error,
                                style = MaterialTheme.typography.bodyMedium,
                                modifier = Modifier.padding(16.dp)
                            )
                        }
                    }
                }
            } ?: run {
                // No project selected
                Card(modifier = Modifier.fillMaxWidth()) {
                    Text(
                        "Select a project above to get AI-powered suggestions based on project data.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(16.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun ProjectInfoRow(label: String, value: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            label,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Text(
            value,
            style = MaterialTheme.typography.bodyMedium,
            fontWeight = FontWeight.Medium
        )
    }
}

