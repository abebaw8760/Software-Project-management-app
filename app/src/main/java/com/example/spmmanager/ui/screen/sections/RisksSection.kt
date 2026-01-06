package com.example.spmmanager.ui.screen.sections

import androidx.compose.foundation.border
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.spmmanager.ui.theme.*
import com.example.spmmanager.data.entity.Risk
import com.example.spmmanager.ui.viewmodel.RiskViewModel
import com.example.spmmanager.ui.viewmodel.riskViewModel

@Composable
fun RisksSection(
    projectId: Long,
    onNavigateToRiskDetail: ((Long) -> Unit)? = null,
    riskViewModel: RiskViewModel = riskViewModel(projectId)
) {
    val risks by riskViewModel.risks.collectAsState()
    var showAddDialog by remember { mutableStateOf(false) }
    var selectedRisks by remember { mutableStateOf<Set<Long>>(emptySet()) }
    var showDeleteDialog by remember { mutableStateOf(false) }
    var riskToUpdate by remember { mutableStateOf<Risk?>(null) }
    
    val isSelectionMode = selectedRisks.isNotEmpty()

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 8.dp),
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
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        Icons.Default.Warning,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.error,
                        modifier = Modifier.size(24.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = if (isSelectionMode) "Risks (${selectedRisks.size} selected)" else "Risks",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold
                    )
                }
                Row {
                    if (isSelectionMode) {
                        IconButton(onClick = { showDeleteDialog = true }) {
                            Icon(Icons.Default.Delete, contentDescription = "Delete")
                        }
                        TextButton(onClick = { selectedRisks = emptySet() }) {
                            Text("Cancel")
                        }
                    } else {
                        FilledIconButton(
                            onClick = { showAddDialog = true },
                            colors = IconButtonDefaults.filledIconButtonColors(
                                containerColor = MaterialTheme.colorScheme.error
                            )
                        ) {
                            Icon(Icons.Default.Add, contentDescription = "Add Risk")
                        }
                    }
                }
            }
            Spacer(modifier = Modifier.height(12.dp))
            if (risks.isEmpty()) {
                Text(
                    text = "No risks identified yet",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(vertical = 8.dp)
                )
            } else {
                risks.forEach { risk ->
                    val isSelected = selectedRisks.contains(risk.id)
                    RiskItem(
                        risk = risk,
                        isSelected = isSelected,
                        isSelectionMode = isSelectionMode,
                        onClick = {
                            if (isSelectionMode) {
                                // Toggle selection when in selection mode
                                selectedRisks = if (isSelected) {
                                    selectedRisks - risk.id
                                } else {
                                    selectedRisks + risk.id
                                }
                            } else {
                                // Navigate to detail screen if callback provided
                                onNavigateToRiskDetail?.invoke(risk.id)
                            }
                        },
                        onLongClick = {
                            // Enter selection mode and select this item
                            if (!isSelectionMode) {
                                selectedRisks = setOf(risk.id)
                            } else {
                                selectedRisks = selectedRisks + risk.id
                            }
                        },
                        onUpdate = { riskToUpdate = risk }
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                }
            }
        }
    }

    if (showAddDialog) {
        AddRiskDialog(
            projectId = projectId,
            onDismiss = { showAddDialog = false },
            onAdd = { risk ->
                riskViewModel.insertRisk(risk)
                showAddDialog = false
            }
        )
    }
    
    if (showDeleteDialog) {
        AlertDialog(
            onDismissRequest = { showDeleteDialog = false },
            title = { Text("Delete Risks") },
            text = { Text("Are you sure you want to delete ${selectedRisks.size} risk(s)?") },
            confirmButton = {
                TextButton(
                    onClick = {
                        selectedRisks.forEach { id ->
                            risks.find { it.id == id }?.let { riskViewModel.deleteRisk(it) }
                        }
                        selectedRisks = emptySet()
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
    
    riskToUpdate?.let { risk ->
        UpdateRiskDialog(
            risk = risk,
            onDismiss = { riskToUpdate = null },
            onUpdate = { updatedRisk ->
                riskViewModel.updateRisk(updatedRisk)
                riskToUpdate = null
            }
        )
    }
}

@Composable
fun RiskItem(
    risk: Risk,
    isSelected: Boolean = false,
    isSelectionMode: Boolean = false,
    onClick: () -> Unit,
    onLongClick: () -> Unit,
    onUpdate: () -> Unit
) {
    val riskScore = (risk.probability + risk.impact) / 2
    val riskColor = when {
        riskScore >= 70 -> RiskHigh
        riskScore >= 40 -> RiskMedium
        else -> RiskLow
    }
    
    val statusColor = when (risk.status.lowercase()) {
        "open" -> RiskHigh
        "mitigated" -> RiskMedium
        "closed" -> RiskLow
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
                    Modifier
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
        Column(
            modifier = Modifier
                .padding(16.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                Text(
                    text = risk.title,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.weight(1f)
                )
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = riskColor.copy(alpha = 0.15f)
                ) {
                    Text(
                        text = "Score: $riskScore",
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = riskColor,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }
            }
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = risk.mitigation,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(modifier = Modifier.height(12.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "Probability",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Text(
                        text = "${risk.probability}%",
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.SemiBold
                    )
                }
                Column {
                    Text(
                        text = "Impact",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Text(
                        text = "${risk.impact}%",
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.SemiBold
                    )
                }
                Spacer(modifier = Modifier.weight(1f))
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = statusColor.copy(alpha = 0.15f)
                ) {
                    Text(
                        text = risk.status,
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.SemiBold,
                        color = statusColor,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }
            }
            
            if (isSelected) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 8.dp),
                    horizontalArrangement = Arrangement.End
                ) {
                    IconButton(onClick = onUpdate) {
                        Icon(Icons.Default.Edit, contentDescription = "Edit")
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun UpdateRiskDialog(
    risk: Risk,
    onDismiss: () -> Unit,
    onUpdate: (Risk) -> Unit
) {
    var title by remember { mutableStateOf(risk.title) }
    var probability by remember { mutableStateOf(risk.probability.toString()) }
    var impact by remember { mutableStateOf(risk.impact.toString()) }
    var mitigation by remember { mutableStateOf(risk.mitigation) }
    var status by remember { mutableStateOf(risk.status) }
    val statusOptions = listOf("Open", "Mitigated", "Closed")

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Update Risk") },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it },
                    label = { Text("Title") },
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = probability,
                    onValueChange = { probability = it },
                    label = { Text("Probability (0-100)") },
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = impact,
                    onValueChange = { impact = it },
                    label = { Text("Impact (0-100)") },
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = mitigation,
                    onValueChange = { mitigation = it },
                    label = { Text("Mitigation") },
                    modifier = Modifier.fillMaxWidth(),
                    maxLines = 3
                )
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
            }
        },
        confirmButton = {
            TextButton(
                onClick = {
                    if (title.isNotBlank()) {
                        onUpdate(
                            risk.copy(
                                title = title,
                                probability = probability.toIntOrNull() ?: risk.probability,
                                impact = impact.toIntOrNull() ?: risk.impact,
                                mitigation = mitigation,
                                status = status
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
fun AddRiskDialog(
    projectId: Long,
    onDismiss: () -> Unit,
    onAdd: (Risk) -> Unit
) {
    var title by remember { mutableStateOf("") }
    var probability by remember { mutableStateOf("") }
    var impact by remember { mutableStateOf("") }
    var mitigation by remember { mutableStateOf("") }
    var status by remember { mutableStateOf("Open") }
    val statusOptions = listOf("Open", "Mitigated", "Closed")

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Add Risk") },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it },
                    label = { Text("Title") },
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = probability,
                    onValueChange = { probability = it },
                    label = { Text("Probability (0-100)") },
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = impact,
                    onValueChange = { impact = it },
                    label = { Text("Impact (0-100)") },
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = mitigation,
                    onValueChange = { mitigation = it },
                    label = { Text("Mitigation") },
                    modifier = Modifier.fillMaxWidth(),
                    maxLines = 3
                )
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
            }
        },
        confirmButton = {
            TextButton(
                onClick = {
                    if (title.isNotBlank()) {
                        val risk = Risk(
                            projectId = projectId,
                            title = title,
                            probability = probability.toIntOrNull() ?: 0,
                            impact = impact.toIntOrNull() ?: 0,
                            mitigation = mitigation,
                            status = status
                        )
                        onAdd(risk)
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
