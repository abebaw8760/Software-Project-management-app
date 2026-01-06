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
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.spmmanager.data.entity.Procurement
import com.example.spmmanager.ui.viewmodel.ProcurementViewModel
import com.example.spmmanager.ui.viewmodel.procurementViewModel

@Composable
fun ProcurementSection(
    projectId: Long,
    onNavigateToProcurementDetail: ((Long) -> Unit)? = null,
    procurementViewModel: ProcurementViewModel = procurementViewModel(projectId)
) {
    val procurements by procurementViewModel.procurements.collectAsState()
    var showAddDialog by remember { mutableStateOf(false) }
    var selectedProcurements by remember { mutableStateOf<Set<Long>>(emptySet()) }
    var showDeleteDialog by remember { mutableStateOf(false) }
    var procurementToUpdate by remember { mutableStateOf<Procurement?>(null) }
    
    val isSelectionMode = selectedProcurements.isNotEmpty()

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
                Text(
                    text = if (isSelectionMode) "Procurement (${selectedProcurements.size} selected)" else "Procurement",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold
                )
                Row {
                    if (isSelectionMode) {
                        IconButton(onClick = { showDeleteDialog = true }) {
                            Icon(Icons.Default.Delete, contentDescription = "Delete")
                        }
                        TextButton(onClick = { selectedProcurements = emptySet() }) {
                            Text("Cancel")
                        }
                    } else {
                        IconButton(onClick = { showAddDialog = true }) {
                            Icon(Icons.Default.Add, contentDescription = "Add Procurement")
                        }
                    }
                }
            }
            Spacer(modifier = Modifier.height(8.dp))
            if (procurements.isEmpty()) {
                Text(
                    text = "No procurement items",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            } else {
                procurements.forEach { procurement ->
                    val isSelected = selectedProcurements.contains(procurement.id)
                    ProcurementItem(
                        procurement = procurement,
                        isSelected = isSelected,
                        isSelectionMode = isSelectionMode,
                        onClick = {
                            if (isSelectionMode) {
                                selectedProcurements = if (isSelected) {
                                    selectedProcurements - procurement.id
                                } else {
                                    selectedProcurements + procurement.id
                                }
                            } else {
                                // Navigate to detail screen if callback provided
                                onNavigateToProcurementDetail?.invoke(procurement.id)
                            }
                        },
                        onLongClick = {
                            if (!isSelectionMode) {
                                selectedProcurements = setOf(procurement.id)
                            } else {
                                selectedProcurements = selectedProcurements + procurement.id
                            }
                        },
                        onUpdate = { procurementToUpdate = procurement }
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                }
            }
        }
    }

    if (showAddDialog) {
        AddProcurementDialog(
            projectId = projectId,
            onDismiss = { showAddDialog = false },
            onAdd = { procurement ->
                procurementViewModel.insertProcurement(procurement)
                showAddDialog = false
            }
        )
    }
    
    if (showDeleteDialog) {
        AlertDialog(
            onDismissRequest = { showDeleteDialog = false },
            title = { Text("Delete Procurement") },
            text = { Text("Are you sure you want to delete ${selectedProcurements.size} item(s)?") },
            confirmButton = {
                TextButton(
                    onClick = {
                        selectedProcurements.forEach { id ->
                            procurements.find { it.id == id }?.let { procurementViewModel.deleteProcurement(it) }
                        }
                        selectedProcurements = emptySet()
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
    
    procurementToUpdate?.let { procurement ->
        UpdateProcurementDialog(
            procurement = procurement,
            onDismiss = { procurementToUpdate = null },
            onUpdate = { updatedProcurement ->
                procurementViewModel.updateProcurement(updatedProcurement)
                procurementToUpdate = null
            }
        )
    }
}

@Composable
fun ProcurementItem(
    procurement: Procurement,
    isSelected: Boolean = false,
    isSelectionMode: Boolean = false,
    onClick: () -> Unit,
    onLongClick: () -> Unit,
    onUpdate: () -> Unit
) {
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
            modifier = Modifier.padding(12.dp)
        ) {
            Text(
                text = procurement.name,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
            Spacer(modifier = Modifier.height(4.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = "Qty: ${procurement.quantity}",
                    style = MaterialTheme.typography.bodySmall
                )
                Text(
                    text = "$${String.format("%.2f", procurement.cost)}",
                    style = MaterialTheme.typography.bodySmall,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.primary
                )
            }
            Text(
                text = "Vendor: ${procurement.vendor}",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Text(
                text = "Status: ${procurement.status}",
                style = MaterialTheme.typography.bodySmall
            )
            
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
fun UpdateProcurementDialog(
    procurement: Procurement,
    onDismiss: () -> Unit,
    onUpdate: (Procurement) -> Unit
) {
    var name by remember { mutableStateOf(procurement.name) }
    var quantity by remember { mutableStateOf(procurement.quantity.toString()) }
    var cost by remember { mutableStateOf(procurement.cost.toString()) }
    var vendor by remember { mutableStateOf(procurement.vendor) }
    var status by remember { mutableStateOf(procurement.status) }
    val statusOptions = listOf("Pending", "Ordered", "Received", "Cancelled")

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Update Procurement") },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(max = 400.dp)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("Item Name") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedTextField(
                        value = quantity,
                        onValueChange = { quantity = it },
                        label = { Text("Quantity") },
                        modifier = Modifier.weight(1f),
                        singleLine = true
                    )
                    OutlinedTextField(
                        value = cost,
                        onValueChange = { cost = it },
                        label = { Text("Cost") },
                        modifier = Modifier.weight(1f),
                        singleLine = true,
                        prefix = { Text("$") }
                    )
                }
                OutlinedTextField(
                    value = vendor,
                    onValueChange = { vendor = it },
                    label = { Text("Vendor") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true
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
                    if (name.isNotBlank()) {
                        onUpdate(
                            procurement.copy(
                                name = name,
                                quantity = quantity.toIntOrNull() ?: procurement.quantity,
                                cost = cost.toDoubleOrNull() ?: procurement.cost,
                                vendor = vendor,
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
fun AddProcurementDialog(
    projectId: Long,
    onDismiss: () -> Unit,
    onAdd: (Procurement) -> Unit
) {
    var name by remember { mutableStateOf("") }
    var quantity by remember { mutableStateOf("") }
    var cost by remember { mutableStateOf("") }
    var vendor by remember { mutableStateOf("") }
    var status by remember { mutableStateOf("Pending") }
    val statusOptions = listOf("Pending", "Ordered", "Received", "Cancelled")

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Add Procurement") },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(max = 400.dp)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("Item Name") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedTextField(
                        value = quantity,
                        onValueChange = { quantity = it },
                        label = { Text("Quantity") },
                        modifier = Modifier.weight(1f),
                        singleLine = true
                    )
                    OutlinedTextField(
                        value = cost,
                        onValueChange = { cost = it },
                        label = { Text("Cost") },
                        modifier = Modifier.weight(1f),
                        singleLine = true,
                        prefix = { Text("$") }
                    )
                }
                OutlinedTextField(
                    value = vendor,
                    onValueChange = { vendor = it },
                    label = { Text("Vendor") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true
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
                    if (name.isNotBlank()) {
                        val procurement = Procurement(
                            projectId = projectId,
                            name = name,
                            quantity = quantity.toIntOrNull() ?: 1,
                            cost = cost.toDoubleOrNull() ?: 0.0,
                            vendor = vendor,
                            status = status
                        )
                        onAdd(procurement)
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

