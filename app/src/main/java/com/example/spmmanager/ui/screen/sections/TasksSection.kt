package com.example.spmmanager.ui.screen.sections

import androidx.compose.foundation.border
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.spmmanager.ui.theme.*
import com.example.spmmanager.data.entity.Task
import com.example.spmmanager.ui.viewmodel.TaskViewModel
import com.example.spmmanager.ui.viewmodel.taskViewModel
import java.text.SimpleDateFormat
import java.util.*

@Composable
fun TasksSection(
    projectId: Long,
    onNavigateToTaskDetail: ((Long) -> Unit)? = null,
    taskViewModel: TaskViewModel = taskViewModel(projectId)
) {
    val tasks by taskViewModel.tasks.collectAsState()
    var showAddDialog by remember { mutableStateOf(false) }
    var selectedTasks by remember { mutableStateOf<Set<Long>>(emptySet()) }
    var showDeleteDialog by remember { mutableStateOf(false) }
    var taskToUpdate by remember { mutableStateOf<Task?>(null) }
    
    val isSelectionMode = selectedTasks.isNotEmpty()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp)
    ) {
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
        ) {
            Column(
                modifier = Modifier.padding(16.dp)
            ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = if (isSelectionMode) "Tasks (${selectedTasks.size} selected)" else "Tasks",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold
                )
                Row {
                    if (isSelectionMode) {
                        IconButton(onClick = { showDeleteDialog = true }) {
                            Icon(Icons.Default.Delete, contentDescription = "Delete")
                        }
                        TextButton(onClick = { selectedTasks = emptySet() }) {
                            Text("Cancel")
                        }
                    } else {
                        FilledIconButton(
                            onClick = { showAddDialog = true },
                            colors = IconButtonDefaults.filledIconButtonColors(
                                containerColor = MaterialTheme.colorScheme.primary
                            )
                        ) {
                            Icon(Icons.Default.Add, contentDescription = "Add Task")
                        }
                    }
                }
            }
            Spacer(modifier = Modifier.height(12.dp))
            if (tasks.isEmpty()) {
                Text(
                    text = "No tasks yet. Add one to get started!",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(vertical = 8.dp)
                )
            } else {
                tasks.forEach { task ->
                    val isSelected = selectedTasks.contains(task.id)
                    TaskItem(
                        task = task,
                        isSelected = isSelected,
                        isSelectionMode = isSelectionMode,
                        onClick = {
                            if (isSelectionMode) {
                                // Toggle selection when in selection mode
                                selectedTasks = if (isSelected) {
                                    selectedTasks - task.id
                                } else {
                                    selectedTasks + task.id
                                }
                            } else {
                                // Navigate to detail screen if callback provided
                                onNavigateToTaskDetail?.invoke(task.id)
                            }
                        },
                        onLongClick = {
                            // Enter selection mode and select this item
                            if (!isSelectionMode) {
                                selectedTasks = setOf(task.id)
                            } else {
                                selectedTasks = selectedTasks + task.id
                            }
                        },
                        onUpdate = { taskToUpdate = task }
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                }
            }
        }
        }
    }

    if (showAddDialog) {
        AddTaskDialog(
            projectId = projectId,
            onDismiss = { showAddDialog = false },
            onAdd = { task ->
                taskViewModel.insertTask(task)
                showAddDialog = false
            }
        )
    }
    
    if (showDeleteDialog) {
        AlertDialog(
            onDismissRequest = { showDeleteDialog = false },
            title = { Text("Delete Tasks") },
            text = { Text("Are you sure you want to delete ${selectedTasks.size} task(s)?") },
            confirmButton = {
                TextButton(
                    onClick = {
                        selectedTasks.forEach { id ->
                            tasks.find { it.id == id }?.let { taskViewModel.deleteTask(it) }
                        }
                        selectedTasks = emptySet()
                        showDeleteDialog = false
                    }
                ) {
                    Text("Delete", color = MaterialTheme.colorScheme.error)
                }
            },
            dismissButton = {
                TextButton(onClick = { showDeleteDialog = false }) {
                    Text("Cancel")
                }
            }
        )
    }
    
    taskToUpdate?.let { task ->
        UpdateTaskDialog(
            task = task,
            onDismiss = { taskToUpdate = null },
            onUpdate = { updatedTask ->
                taskViewModel.updateTask(updatedTask)
                taskToUpdate = null
            }
        )
    }
}

@Composable
fun TaskItem(
    task: Task,
    isSelected: Boolean = false,
    isSelectionMode: Boolean = false,
    onClick: () -> Unit,
    onLongClick: () -> Unit,
    onUpdate: () -> Unit
) {
    val dateFormat = SimpleDateFormat("MMM dd", Locale.getDefault())
    val statusColor = when (task.status.lowercase()) {
        "to-do" -> TaskTodo
        "doing" -> TaskDoing
        "done" -> TaskDone
        else -> MaterialTheme.colorScheme.onSurfaceVariant
    }
    
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .combinedClickable(
                onClick = onClick,
                onLongClick = onLongClick
            )
            .then(
                if (isSelected) {
                    Modifier.border(3.dp, MaterialTheme.colorScheme.primary, RoundedCornerShape(12.dp))
                } else {
                    Modifier.border(
                        width = 2.dp,
                        color = statusColor.copy(alpha = 0.3f),
                        shape = RoundedCornerShape(12.dp)
                    )
                }
            ),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (isSelected) {
                MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.3f)
            } else {
                MaterialTheme.colorScheme.surface
            }
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp)
        ) {
            Surface(
                modifier = Modifier
                    .width(4.dp)
                    .height(70.dp),
                color = statusColor,
                shape = RoundedCornerShape(2.dp)
            ) {}
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = task.title,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = task.description,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1
                )
                Spacer(modifier = Modifier.height(8.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = statusColor.copy(alpha = 0.15f)
                    ) {
                        Text(
                            text = task.status,
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.SemiBold,
                            color = statusColor,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                        )
                    }
                    if (task.assignee.isNotBlank()) {
                        Text(
                            text = task.assignee,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    if (task.percentComplete > 0) {
                        Text(
                            text = "${task.percentComplete.toInt()}%",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                    Spacer(modifier = Modifier.weight(1f))
                    Text(
                        text = "$${String.format("%.2f", task.costEstimate.takeIf { it > 0 } ?: task.cost)}",
                        style = MaterialTheme.typography.bodySmall,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
            }
        }
        if (isSelected) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(8.dp)
            ) {
                Icon(
                    Icons.Default.Check,
                    contentDescription = "Selected",
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.align(Alignment.TopEnd)
                )
                IconButton(
                    onClick = onUpdate,
                    modifier = Modifier
                        .align(Alignment.BottomEnd)
                        .size(32.dp)
                ) {
                    Icon(
                        Icons.Default.Edit,
                        contentDescription = "Edit",
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun UpdateTaskDialog(
    task: Task,
    onDismiss: () -> Unit,
    onUpdate: (Task) -> Unit
) {
    var title by remember { mutableStateOf(task.title) }
    var description by remember { mutableStateOf(task.description) }
    var assignee by remember { mutableStateOf(task.assignee) }
    var cost by remember { mutableStateOf(task.cost.toString()) }
    var status by remember { mutableStateOf(task.status) }
    
    // Scheduling fields
    val dateFormat = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
    var startDateText by remember { mutableStateOf(dateFormat.format(Date(task.startDate))) }
    var endDateText by remember { mutableStateOf(dateFormat.format(Date(task.endDate))) }
    var durationDays by remember { mutableStateOf(task.durationDays?.toString() ?: "") }
    
    // PERT fields
    var optimisticDays by remember { mutableStateOf(task.optimisticDays?.toString() ?: "") }
    var mostLikelyDays by remember { mutableStateOf(task.mostLikelyDays?.toString() ?: "") }
    var pessimisticDays by remember { mutableStateOf(task.pessimisticDays?.toString() ?: "") }
    
    // Cost & Progress fields
    var costEstimate by remember { mutableStateOf(task.costEstimate.toString()) }
    var actualCost by remember { mutableStateOf(task.actualCost.toString()) }
    var percentComplete by remember { mutableStateOf(task.percentComplete.toString()) }
    
    // Dependencies & Resources
    var predecessorIds by remember { mutableStateOf(task.predecessorIds ?: "") }
    var resourceIds by remember { mutableStateOf(task.resourceIds ?: "") }
    
    val statusOptions = listOf("To-do", "Doing", "Done")

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Update Task") },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(max = 600.dp)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Basic Info Section
                Text("Basic Info", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                Divider()
                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it },
                    label = { Text("Title") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true
                )
                OutlinedTextField(
                    value = description,
                    onValueChange = { description = it },
                    label = { Text("Description") },
                    modifier = Modifier.fillMaxWidth(),
                    maxLines = 2
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedTextField(
                        value = assignee,
                        onValueChange = { assignee = it },
                        label = { Text("Assignee") },
                        modifier = Modifier.weight(1f),
                        singleLine = true
                    )
                    OutlinedTextField(
                        value = cost,
                        onValueChange = { cost = it },
                        label = { Text("Legacy Cost") },
                        modifier = Modifier.weight(1f),
                        singleLine = true,
                        prefix = { Text("$") }
                    )
                }
                var expandedStatus by remember { mutableStateOf(false) }
                ExposedDropdownMenuBox(
                    expanded = expandedStatus,
                    onExpandedChange = { expandedStatus = !expandedStatus }
                ) {
                    OutlinedTextField(
                        value = status,
                        onValueChange = {},
                        readOnly = true,
                        label = { Text("Status") },
                        trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expandedStatus) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .menuAnchor()
                    )
                    ExposedDropdownMenu(
                        expanded = expandedStatus,
                        onDismissRequest = { expandedStatus = false }
                    ) {
                        statusOptions.forEach { option ->
                            DropdownMenuItem(
                                text = { Text(option) },
                                onClick = {
                                    status = option
                                    expandedStatus = false
                                }
                            )
                        }
                    }
                }
                
                // Scheduling Section
                Spacer(modifier = Modifier.height(8.dp))
                Text("Scheduling", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                Divider()
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedTextField(
                        value = startDateText,
                        onValueChange = { startDateText = it },
                        label = { Text("Start Date (YYYY-MM-DD)") },
                        modifier = Modifier.weight(1f),
                        singleLine = true
                    )
                    OutlinedTextField(
                        value = endDateText,
                        onValueChange = { endDateText = it },
                        label = { Text("End Date (YYYY-MM-DD)") },
                        modifier = Modifier.weight(1f),
                        singleLine = true
                    )
                }
                OutlinedTextField(
                    value = durationDays,
                    onValueChange = { durationDays = it },
                    label = { Text("Duration (days, optional)") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true
                )
                
                // PERT Section
                Spacer(modifier = Modifier.height(8.dp))
                Text("PERT Estimates (optional)", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                Divider()
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedTextField(
                        value = optimisticDays,
                        onValueChange = { optimisticDays = it },
                        label = { Text("Optimistic") },
                        modifier = Modifier.weight(1f),
                        singleLine = true
                    )
                    OutlinedTextField(
                        value = mostLikelyDays,
                        onValueChange = { mostLikelyDays = it },
                        label = { Text("Most Likely") },
                        modifier = Modifier.weight(1f),
                        singleLine = true
                    )
                    OutlinedTextField(
                        value = pessimisticDays,
                        onValueChange = { pessimisticDays = it },
                        label = { Text("Pessimistic") },
                        modifier = Modifier.weight(1f),
                        singleLine = true
                    )
                }
                
                // Cost & Progress Section
                Spacer(modifier = Modifier.height(8.dp))
                Text("Cost & Progress", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                Divider()
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedTextField(
                        value = costEstimate,
                        onValueChange = { costEstimate = it },
                        label = { Text("Cost Estimate") },
                        modifier = Modifier.weight(1f),
                        singleLine = true,
                        prefix = { Text("$") }
                    )
                    OutlinedTextField(
                        value = actualCost,
                        onValueChange = { actualCost = it },
                        label = { Text("Actual Cost") },
                        modifier = Modifier.weight(1f),
                        singleLine = true,
                        prefix = { Text("$") }
                    )
                }
                OutlinedTextField(
                    value = percentComplete,
                    onValueChange = { percentComplete = it },
                    label = { Text("Percent Complete (0-100)") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                    suffix = { Text("%") }
                )
                
                // Dependencies & Resources Section
                Spacer(modifier = Modifier.height(8.dp))
                Text("Dependencies & Resources", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                Divider()
                OutlinedTextField(
                    value = predecessorIds,
                    onValueChange = { predecessorIds = it },
                    label = { Text("Predecessor IDs (comma-separated)") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                    placeholder = { Text("e.g., 1,3,5") }
                )
                OutlinedTextField(
                    value = resourceIds,
                    onValueChange = { resourceIds = it },
                    label = { Text("Resource IDs (comma-separated)") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                    placeholder = { Text("e.g., 2,4") }
                )
            }
        },
        confirmButton = {
            TextButton(
                onClick = {
                    if (title.isNotBlank()) {
                        val startDateMillis = try {
                            dateFormat.parse(startDateText)?.time ?: task.startDate
                        } catch (_: Exception) { task.startDate }
                        val endDateMillis = try {
                            dateFormat.parse(endDateText)?.time ?: task.endDate
                        } catch (_: Exception) { task.endDate }
                        
                        onUpdate(
                            task.copy(
                                title = title,
                                description = description,
                                assignee = assignee,
                                cost = cost.toDoubleOrNull() ?: task.cost,
                                status = status,
                                startDate = startDateMillis,
                                endDate = endDateMillis,
                                durationDays = durationDays.toIntOrNull(),
                                optimisticDays = optimisticDays.toIntOrNull(),
                                mostLikelyDays = mostLikelyDays.toIntOrNull(),
                                pessimisticDays = pessimisticDays.toIntOrNull(),
                                costEstimate = costEstimate.toDoubleOrNull() ?: task.costEstimate,
                                actualCost = actualCost.toDoubleOrNull() ?: task.actualCost,
                                percentComplete = percentComplete.toDoubleOrNull()?.coerceIn(0.0, 100.0) ?: task.percentComplete,
                                predecessorIds = predecessorIds.ifBlank { null },
                                resourceIds = resourceIds.ifBlank { null }
                            )
                        )
                    }
                }
            ) {
                Text("Update")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel")
            }
        }
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddTaskDialog(
    projectId: Long,
    onDismiss: () -> Unit,
    onAdd: (Task) -> Unit
) {
    var title by remember { mutableStateOf("") }
    var description by remember { mutableStateOf("") }
    var totalCost by remember { mutableStateOf("") }
    var precedence by remember { mutableStateOf("0") }
    
    // Scheduling fields
    val dateFormat = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
    val currentDate = dateFormat.format(Date())
    var startDateText by remember { mutableStateOf(currentDate) }
    var endDateText by remember { mutableStateOf(currentDate) }
    var durationDays by remember { mutableStateOf("") }
    
    val currentTime = System.currentTimeMillis()

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Add Task") },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it },
                    label = { Text("Title *") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true
                )
                
                OutlinedTextField(
                    value = description,
                    onValueChange = { description = it },
                    label = { Text("Description") },
                    modifier = Modifier.fillMaxWidth(),
                    maxLines = 3
                )
                
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedTextField(
                        value = startDateText,
                        onValueChange = { startDateText = it },
                        label = { Text("Start Date (YYYY-MM-DD)") },
                        modifier = Modifier.weight(1f),
                        singleLine = true
                    )
                    OutlinedTextField(
                        value = endDateText,
                        onValueChange = { endDateText = it },
                        label = { Text("End Date (YYYY-MM-DD)") },
                        modifier = Modifier.weight(1f),
                        singleLine = true
                    )
                }
                
                OutlinedTextField(
                    value = durationDays,
                    onValueChange = { durationDays = it },
                    label = { Text("Duration (days)") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true
                )
                
                OutlinedTextField(
                    value = totalCost,
                    onValueChange = { totalCost = it },
                    label = { Text("Total Cost") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                    prefix = { Text("$") }
                )
                
                OutlinedTextField(
                    value = precedence,
                    onValueChange = { precedence = it },
                    label = { Text("Precedence (0, 1, 2, 3...)") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                    placeholder = { Text("e.g., 0, 1, 2") }
                )
            }
        },
        confirmButton = {
            TextButton(
                onClick = {
                    if (title.isNotBlank()) {
                        val startDateMillis = try {
                            dateFormat.parse(startDateText)?.time ?: currentTime
                        } catch (_: Exception) { currentTime }
                        val endDateMillis = try {
                            dateFormat.parse(endDateText)?.time ?: currentTime
                        } catch (_: Exception) { currentTime }
                        
                        // Calculate duration from dates if not provided
                        val calculatedDuration = durationDays.toIntOrNull() ?: run {
                            val daysDiff = (endDateMillis - startDateMillis) / (1000 * 60 * 60 * 24)
                            if (daysDiff > 0) daysDiff.toInt() else 1
                        }
                        
                        val task = Task(
                            projectId = projectId,
                            title = title,
                            description = description,
                            startDate = startDateMillis,
                            endDate = endDateMillis,
                            assignee = "", // Default empty
                            cost = totalCost.toDoubleOrNull() ?: 0.0,
                            status = "To-do", // Default status
                            durationDays = calculatedDuration,
                            costEstimate = totalCost.toDoubleOrNull() ?: 0.0,
                            predecessorIds = precedence.ifBlank { null }
                        )
                        onAdd(task)
                    }
                }
            ) {
                Text("Add")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel")
            }
        }
    )
}
