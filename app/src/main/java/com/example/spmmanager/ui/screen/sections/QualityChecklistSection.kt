package com.example.spmmanager.ui.screen.sections

import androidx.compose.foundation.border
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.spmmanager.data.entity.QualityChecklist
import com.example.spmmanager.ui.viewmodel.QualityChecklistViewModel
import com.example.spmmanager.ui.viewmodel.qualityChecklistViewModel

@Composable
fun QualityChecklistSection(
    projectId: Long,
    qualityChecklistViewModel: QualityChecklistViewModel = qualityChecklistViewModel(projectId)
) {
    val checklistItems by qualityChecklistViewModel.qualityChecklist.collectAsState()
    var showAddDialog by remember { mutableStateOf(false) }
    var selectedItems by remember { mutableStateOf<Set<Long>>(emptySet()) }
    var showDeleteDialog by remember { mutableStateOf(false) }
    
    val isSelectionMode = selectedItems.isNotEmpty()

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
                    text = if (isSelectionMode) "Quality Checklist (${selectedItems.size} selected)" else "Quality Checklist",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold
                )
                Row {
                    if (isSelectionMode) {
                        IconButton(onClick = { showDeleteDialog = true }) {
                            Icon(Icons.Default.Delete, contentDescription = "Delete")
                        }
                        TextButton(onClick = { selectedItems = emptySet() }) {
                            Text("Cancel")
                        }
                    } else {
                        IconButton(onClick = { showAddDialog = true }) {
                            Icon(Icons.Default.Add, contentDescription = "Add Checklist Item")
                        }
                    }
                }
            }
            Spacer(modifier = Modifier.height(8.dp))
            if (checklistItems.isEmpty()) {
                Text(
                    text = "No checklist items",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            } else {
                checklistItems.forEach { item ->
                    val isSelected = selectedItems.contains(item.id)
                    QualityChecklistItem(
                        item = item,
                        isSelected = isSelected,
                        isSelectionMode = isSelectionMode,
                        onCheckedChange = { checked ->
                            qualityChecklistViewModel.updateQualityChecklistItem(
                                item.copy(isChecked = checked)
                            )
                        },
                        onClick = {
                            if (isSelectionMode) {
                                selectedItems = if (isSelected) {
                                    selectedItems - item.id
                                } else {
                                    selectedItems + item.id
                                }
                            }
                        },
                        onLongClick = {
                            if (!isSelectionMode) {
                                selectedItems = setOf(item.id)
                            } else {
                                selectedItems = selectedItems + item.id
                            }
                        }
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                }
            }
        }
    }

    if (showAddDialog) {
        AddQualityChecklistItemDialog(
            projectId = projectId,
            onDismiss = { showAddDialog = false },
            onAdd = { item ->
                qualityChecklistViewModel.insertQualityChecklistItem(item)
                showAddDialog = false
            }
        )
    }
    
    if (showDeleteDialog) {
        AlertDialog(
            onDismissRequest = { showDeleteDialog = false },
            title = { Text("Delete Checklist Items") },
            text = { Text("Are you sure you want to delete ${selectedItems.size} item(s)?") },
            confirmButton = {
                TextButton(
                    onClick = {
                        selectedItems.forEach { id ->
                            checklistItems.find { it.id == id }?.let { qualityChecklistViewModel.deleteQualityChecklistItem(it) }
                        }
                        selectedItems = emptySet()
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
}

@Composable
fun QualityChecklistItem(
    item: QualityChecklist,
    isSelected: Boolean = false,
    isSelectionMode: Boolean = false,
    onCheckedChange: (Boolean) -> Unit,
    onClick: () -> Unit,
    onLongClick: () -> Unit
) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .then(
                if (isSelected) {
                    Modifier.border(2.dp, MaterialTheme.colorScheme.primary, RoundedCornerShape(8.dp))
                } else {
                    Modifier
                }
            ),
        shape = RoundedCornerShape(8.dp),
        color = if (isSelected) {
            MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.2f)
        } else {
            MaterialTheme.colorScheme.surface
        }
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .combinedClickable(
                    onClick = {
                        if (isSelectionMode) {
                            onClick()
                        }
                    },
                    onLongClick = onLongClick
                )
                .padding(4.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Checkbox(
                checked = item.isChecked,
                onCheckedChange = onCheckedChange,
                enabled = !isSelectionMode
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = item.item,
                style = MaterialTheme.typography.bodyMedium,
                modifier = Modifier.weight(1f)
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddQualityChecklistItemDialog(
    projectId: Long,
    onDismiss: () -> Unit,
    onAdd: (QualityChecklist) -> Unit
) {
    var itemText by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Add Checklist Item") },
        text = {
            OutlinedTextField(
                value = itemText,
                onValueChange = { itemText = it },
                label = { Text("Item") },
                modifier = Modifier.fillMaxWidth()
            )
        },
        confirmButton = {
            TextButton(
                onClick = {
                    if (itemText.isNotBlank()) {
                        val item = QualityChecklist(
                            projectId = projectId,
                            item = itemText,
                            isChecked = false
                        )
                        onAdd(item)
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

