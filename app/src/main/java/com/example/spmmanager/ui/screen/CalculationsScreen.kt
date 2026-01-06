package com.example.spmmanager.ui.screen

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Save
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import android.widget.Toast
import com.example.spmmanager.ProjectFlowApplication
import com.example.spmmanager.data.entity.Project
import com.example.spmmanager.data.entity.Task
import com.example.spmmanager.data.scheduling.CostSnapshot
import com.example.spmmanager.data.scheduling.ProjectBaseline
import com.example.spmmanager.domain.calculation.*
import com.example.spmmanager.ui.viewmodel.CalculationUiState
import com.example.spmmanager.ui.viewmodel.calculationViewModel
import com.example.spmmanager.ui.viewmodel.projectViewModel
import com.example.spmmanager.ui.viewmodel.taskViewModel
import kotlin.math.ceil
import kotlin.math.max
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CalculationsScreen(
    onNavigateBack: () -> Unit,
    initialProjectId: Long = 0L
) {
    var selectedProjectId by remember { mutableStateOf(initialProjectId) }
    val projectViewModel = projectViewModel()
    val projects by projectViewModel.allProjects.collectAsState()
    
    val calculationViewModel = calculationViewModel(
        projectId = selectedProjectId,
        key = if (selectedProjectId != 0L) selectedProjectId.toString() else null
    )
    val uiState by calculationViewModel.uiState.collectAsState()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Calculations") },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Back")
                    }
                }
            )
        }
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
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.surfaceVariant
                )
            ) {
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
                            "No projects available. Please create a project first.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    } else {
                        if (selectedProjectId == 0L) {
                            Text(
                                "Please select a project from the list below:",
                                style = MaterialTheme.typography.bodyMedium
                            )
                        } else {
                            val selectedProject = projects.find { it.id == selectedProjectId }
                            if (selectedProject != null) {
                                OutlinedCard(
                                    modifier = Modifier.fillMaxWidth(),
                                    colors = CardDefaults.outlinedCardColors(
                                        containerColor = MaterialTheme.colorScheme.primaryContainer
                                    )
                                ) {
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(12.dp),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = androidx.compose.ui.Alignment.CenterVertically
                                    ) {
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(
                                                selectedProject.title,
                                                style = MaterialTheme.typography.titleSmall,
                                                fontWeight = FontWeight.Bold
                                            )
                                            Text(
                                                "Selected for calculations",
                                                style = MaterialTheme.typography.bodySmall,
                                                color = MaterialTheme.colorScheme.onPrimaryContainer
                                            )
                                        }
                                        TextButton(onClick = { selectedProjectId = 0L }) {
                                            Text("Change")
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
            
            // Project List (shown when no project is selected or when user wants to change)
            if (selectedProjectId == 0L && projects.isNotEmpty()) {
                Card(modifier = Modifier.fillMaxWidth()) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            "Available Projects",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold
                        )
                        HorizontalDivider()
                        
                        LazyColumn(
                            modifier = Modifier.heightIn(max = 300.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            items(projects) { project ->
                                ProjectSelectionItem(
                                    project = project,
                                    onClick = { selectedProjectId = project.id }
                                )
                            }
                        }
                    }
                }
            }
            
            // Calculations (shown when a project is selected)
            if (selectedProjectId != 0L) {
                CalculationInputCard(
                    projectId = selectedProjectId
                )
            }
        }
    }
}

@Composable
private fun ProjectSelectionItem(
    project: Project,
    onClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(8.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = androidx.compose.ui.Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    project.title,
                    style = MaterialTheme.typography.bodyLarge,
                    fontWeight = FontWeight.Medium
                )
                Text(
                    project.description,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 2
                )
            }
        }
    }
}

enum class CalculationType {
    PERT,
    EVM
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CalculationInputCard(
    projectId: Long
) {
    var calculationType by remember { mutableStateOf<CalculationType?>(null) }
    var expandedType by remember { mutableStateOf(false) }
    
    // PERT fields
    var optimisticDays by remember { mutableStateOf("") }
    var mostLikelyDays by remember { mutableStateOf("") }
    var pessimisticDays by remember { mutableStateOf("") }
    var pertResult by remember { mutableStateOf<PertResult?>(null) }
    
    // EVM fields
    var ac by remember { mutableStateOf("") }
    var selectedDay by remember { mutableStateOf("1") }
    var percentComplete by remember { mutableStateOf("0") }
    var evmResult by remember { mutableStateOf<EvmResult?>(null) }
    var expandedDay by remember { mutableStateOf(false) }
    
    // Task selection
    val taskViewModel = taskViewModel(projectId)
    val tasks by taskViewModel.tasks.collectAsState()
    var selectedTaskId by remember { mutableStateOf<Long?>(null) }
    var expandedTask by remember { mutableStateOf(false) }
    
    // Calculate total project budget from tasks
    val totalProjectBudget: Double = remember(tasks) {
        tasks.sumOf { it.costEstimate }
    }
    
    // Get selected task and calculate expected duration
    val selectedTask = remember(selectedTaskId, tasks) {
        tasks.find { it.id == selectedTaskId }
    }
    
    // Calculate expected duration from task - PRIORITIZE PERT calculation
    val expectedDuration: Double = remember(selectedTask) {
        selectedTask?.let { task ->
            // First try PERT calculation (user wants PERT, not durationDays)
            val pert = com.example.spmmanager.domain.calculation.PertCalculator.calculate(
                com.example.spmmanager.domain.calculation.PertInput(
                    task.optimisticDays,
                    task.mostLikelyDays,
                    task.pessimisticDays
                )
            )
            pert?.expectedDuration ?: run {
                // If PERT not available, try durationDays
                task.durationDays?.toDouble() ?: run {
                    // Fallback: calculate from dates
                    val dayMs = 86_400_000.0
                    if (task.endDate > task.startDate) {
                        max(1.0, ceil((task.endDate - task.startDate) / dayMs))
                    } else {
                        1.0
                    }
                }
            }
        } ?: 1.0
    }

    // Auto-calculate PV based on selected day and expected duration
    // Formula: PV = (selected day / expected duration) * total project budget
    val calculatedPv: String = remember(selectedDay, expectedDuration, totalProjectBudget) {
        val day = selectedDay.toDoubleOrNull() ?: 0.0
        val duration = expectedDuration
        if (duration > 0 && totalProjectBudget > 0) {
            // PV = (day / duration) * totalProjectBudget
            val pvValue = (day / duration) * totalProjectBudget
            String.format("%.2f", pvValue)
        } else {
            "0.00"
        }
    }
    
    // Get repositories for saving EVM data
    val context = LocalContext.current
    val application = context.applicationContext as ProjectFlowApplication
    val baselineRepository = application.projectBaselineRepository
    val costSnapshotRepository = application.costSnapshotRepository
    val coroutineScope = rememberCoroutineScope()
    
    Card(modifier = Modifier.fillMaxWidth()) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                "Calculate & Save",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
            HorizontalDivider()
            
            // Calculation Type Dropdown
            ExposedDropdownMenuBox(
                expanded = expandedType,
                onExpandedChange = { expandedType = !expandedType }
            ) {
                OutlinedTextField(
                    value = calculationType?.name ?: "Select Calculation Type",
                    onValueChange = {},
                    readOnly = true,
                    trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expandedType) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .menuAnchor()
                )
                ExposedDropdownMenu(
                    expanded = expandedType,
                    onDismissRequest = { expandedType = false }
                ) {
                    CalculationType.values().forEach { type ->
                        DropdownMenuItem(
                            text = { Text(type.name) },
                            onClick = {
                                calculationType = type
                                expandedType = false
                                // Reset results when changing type
                                pertResult = null
                                evmResult = null
                            }
                        )
                    }
                }
            }
            
            // Task Selection Dropdown
            if (tasks.isNotEmpty()) {
                ExposedDropdownMenuBox(
                    expanded = expandedTask,
                    onExpandedChange = { expandedTask = !expandedTask }
                ) {
                    val selectedTask = tasks.find { it.id == selectedTaskId }
                    OutlinedTextField(
                        value = selectedTask?.title ?: "Select Task",
                        onValueChange = {},
                        readOnly = true,
                        trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expandedTask) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .menuAnchor()
                    )
                    ExposedDropdownMenu(
                        expanded = expandedTask,
                        onDismissRequest = { expandedTask = false }
                    ) {
                        tasks.forEach { task ->
                            DropdownMenuItem(
                                text = { Text(task.title) },
                                onClick = {
                                    selectedTaskId = task.id
                                    expandedTask = false
                                }
                            )
                        }
                    }
                }
            }
            
            // PERT Input Fields
            if (calculationType == CalculationType.PERT) {
                Text(
                    "PERT Calculation",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold
                )
                
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedTextField(
                        value = optimisticDays,
                        onValueChange = { optimisticDays = it },
                        label = { Text("O (Optimistic)") },
                        modifier = Modifier.weight(1f),
                        singleLine = true
                    )
                    OutlinedTextField(
                        value = mostLikelyDays,
                        onValueChange = { mostLikelyDays = it },
                        label = { Text("M (Most Likely)") },
                        modifier = Modifier.weight(1f),
                        singleLine = true
                    )
                    OutlinedTextField(
                        value = pessimisticDays,
                        onValueChange = { pessimisticDays = it },
                        label = { Text("P (Pessimistic)") },
                        modifier = Modifier.weight(1f),
                        singleLine = true
                    )
                }
                
                Button(
                    onClick = {
                        val o = optimisticDays.toIntOrNull()
                        val m = mostLikelyDays.toIntOrNull()
                        val p = pessimisticDays.toIntOrNull()
                        
                        if (o != null && m != null && p != null) {
                            pertResult = PertCalculator.calculate(
                                PertInput(o, m, p)
                            )
                        }
                    },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Calculate PERT")
                }
                
                // PERT Results
                pertResult?.let { result ->
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(
                            containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.3f)
                        )
                    ) {
                        Column(
                            modifier = Modifier.padding(12.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Text(
                                "PERT Results",
                                fontWeight = FontWeight.Bold
                            )
                            Text("Expected Duration: ${String.format("%.2f", result.expectedDuration)} days")
                            Text("Variance: ${String.format("%.2f", result.variance)}")
                            Text("Standard Deviation: ${String.format("%.2f", result.standardDeviation)}")
                        }
                    }
                }
            }
            
            // EVM Input Fields
            if (calculationType == CalculationType.EVM) {
                Text(
                    "EVM Calculation",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold
                )
                
                // Display total project budget (read-only)
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.surfaceVariant
                    )
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(12.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = androidx.compose.ui.Alignment.CenterVertically
                    ) {
                        Text(
                            "Total Project Budget (BAC):",
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = FontWeight.Medium
                        )
                        Text(
                            "$${String.format("%.2f", totalProjectBudget)}",
                            style = MaterialTheme.typography.bodyLarge,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                }
                
                // Auto-fill percent complete from selected task if available
                LaunchedEffect(selectedTaskId) {
                    selectedTask?.let { task ->
                        if (percentComplete == "0") {
                            percentComplete = String.format("%.1f", task.percentComplete)
                        }
                    }
                }
                OutlinedTextField(
                    value = percentComplete,
                    onValueChange = {percentComplete = it},
                    label = { Text("Percent Complete Of Task") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                    suffix = { Text("%") }
                )
                OutlinedTextField(
                    value = ac,
                    onValueChange = { ac = it },
                    label = { Text("AC (Actual Cost)") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                    prefix = { Text("$") }
                )
                
                ExposedDropdownMenuBox(
                    expanded = expandedDay,
                    onExpandedChange = { expandedDay = !expandedDay },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    OutlinedTextField(
                        value = selectedDay,
                        onValueChange = { selectedDay = it },
                        label = { Text("Day") },
                        readOnly = true,
                        trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expandedDay) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .menuAnchor(),
                        singleLine = true
                    )
                    ExposedDropdownMenu(
                        expanded = expandedDay,
                        onDismissRequest = { expandedDay = false }
                    ) {
                        (1 ..  expectedDuration.toInt()).forEach { day ->
                            DropdownMenuItem(
                                text = { Text("Day $day") },
                                onClick = {
                                    selectedDay = day.toString()
                                    expandedDay = false
                                }
                            )
                        }
                    }
                }
                
                Button(
                    onClick = {
                        val bacValue: Double = totalProjectBudget // Total project budget (sum of all task cost estimates)
                        val pvValue: Double = calculatedPv.toDoubleOrNull() ?: 0.0
                        val acValue: Double = ac.toDoubleOrNull() ?: 0.0
                        val percent: Double = percentComplete.toDoubleOrNull()?.coerceIn(0.0, 100.0) ?: 0.0
                        
                        // Calculate planned percent from PV and BAC
                        // PV = BAC × plannedPercent, so plannedPercent = PV / BAC
                        val plannedPercent: Double = if (bacValue > 0.0) {
                            ((pvValue / bacValue) * 100.0).coerceIn(0.0, 100.0)
                        } else {
                            // Fallback: calculate from selected day and expected duration
                            val day: Double = selectedDay.toDoubleOrNull() ?: 1.0
                            val duration: Double = expectedDuration
                            if (duration > 0) {
                                ((day / duration) * 100.0).coerceIn(0.0, 100.0)
                            } else {
                                0.0
                            }
                        }
                        
                        // EV = Total Project Budget × Percent Complete (from "Percent Complete Of Task" field)
                        // EvmCalculator calculates: EV = BAC × (actualPercentComplete / 100)
                        // So: EV = totalProjectBudget × (percent / 100)
                        evmResult = EvmCalculator.calculate(
                            EvmInputs(
                                bac = bacValue, // Total project budget
                                plannedPercentComplete = plannedPercent,
                                actualPercentComplete = percent, // Percent Complete Of Task - used to calculate EV
                                actualCost = acValue
                            )
                        )
                    },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Calculate EVM")
                }
                
                // EVM Results
                evmResult?.let { result ->
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(
                            containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.3f)
                        )
                    ) {
                        Column(
                            modifier = Modifier.padding(12.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Text(
                                "EVM Results",
                                fontWeight = FontWeight.Bold
                            )
                            Text("PV: ${String.format("%.2f", result.pv)}")
                            Text("EV: ${String.format("%.2f", result.ev)}")
                            Text("AC: ${String.format("%.2f", result.ac)}")
                            Text("CV: ${String.format("%.2f", result.cv)}")
                            Text("SV: ${String.format("%.2f", result.sv)}")
                            Text("CPI: ${String.format("%.2f", result.cpi)}")
                            Text("SPI: ${String.format("%.2f", result.spi)}")
                        }
                    }
                }
            }
            
            // Save Button
            if (selectedTaskId != null && (
                (calculationType == CalculationType.PERT && pertResult != null) ||
                (calculationType == CalculationType.EVM && evmResult != null)
            )) {
                Button(
                    onClick = {
                        val task = tasks.find { it.id == selectedTaskId }
                        if (task != null) {
                            when (calculationType) {
                                CalculationType.PERT -> {
                                    pertResult?.let {
                                        val o = optimisticDays.toIntOrNull()
                                        val m = mostLikelyDays.toIntOrNull()
                                        val p = pessimisticDays.toIntOrNull()
                                        if (o != null && m != null && p != null) {
                                            taskViewModel.updateTask(
                                                task.copy(
                                                    optimisticDays = o,
                                                    mostLikelyDays = m,
                                                    pessimisticDays = p,
                                                    durationDays = it.expectedDuration.toInt()
                                                )
                                            )
                                            // Show success toast
                                            Toast.makeText(
                                                context,
                                                "Successfully saved",
                                                Toast.LENGTH_SHORT
                                            ).show()
                                        }
                                    }
                                }
                                CalculationType.EVM -> {
                                    evmResult?.let { result ->
                                        val acValue = ac.toDoubleOrNull() ?: 0.0
                                        val percent = percentComplete.toDoubleOrNull()?.coerceIn(0.0, 100.0) ?: 0.0
                                        val pvValue = calculatedPv.toDoubleOrNull() ?: 0.0
                                        
                                        // Update task with actual cost and percent complete
                                        taskViewModel.updateTask(
                                            task.copy(
                                                actualCost = acValue,
                                                percentComplete = percent
                                            )
                                        )
                                        
                                        // Save EVM data to database
                                        coroutineScope.launch {
                                            // Calculate planned percent complete from PV and BAC
                                            val plannedPercent = if (totalProjectBudget > 0.0) {
                                                ((pvValue / totalProjectBudget) * 100.0).coerceIn(0.0, 100.0)
                                            } else {
                                                0.0
                                            }
                                            
                                            // Get or create baseline
                                            var baseline = baselineRepository.getLatestBaseline(projectId)
                                            if (baseline == null) {
                                                // Create new baseline
                                                val baselineId = baselineRepository.createBaseline(
                                                    ProjectBaseline(
                                                        projectId = projectId,
                                                        bac = totalProjectBudget,
                                                        createdAt = System.currentTimeMillis(),
                                                        lastSnapshotAt = null
                                                    )
                                                )
                                                baseline = baselineRepository.getBaselineById(baselineId)
                                            } else if (baseline.bac != totalProjectBudget) {
                                                // Update baseline if BAC changed
                                                baseline = baseline.copy(bac = totalProjectBudget)
                                                baselineRepository.updateBaseline(baseline)
                                            }
                                            
                                            // Create cost snapshot with EVM data
                                            val currentTime = System.currentTimeMillis()
                                            val snapshot = CostSnapshot(
                                                projectId = projectId,
                                                timestamp = currentTime,
                                                plannedPercentComplete = plannedPercent,
                                                actualPercentComplete = percent,
                                                actualCostToDate = acValue
                                            )
                                            
                                            // Save snapshot
                                            costSnapshotRepository.recordSnapshot(snapshot)
                                            
                                            // Update baseline's last snapshot timestamp
                                            baseline?.let {
                                                baselineRepository.updateBaseline(
                                                    it.copy(lastSnapshotAt = currentTime)
                                                )
                                            }
                                            
                                            // Show success toast
                                            Toast.makeText(
                                                context,
                                                "Successfully saved",
                                                Toast.LENGTH_SHORT
                                            ).show()
                                        }
                                    }
                                }
                                null -> {}
                            }
                        }
                    },
                    modifier = Modifier.fillMaxWidth(),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.primary
                    )
                ) {
                    Icon(Icons.Default.Save, contentDescription = null)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Save to Task")
                }
            }
        }
    }
}
