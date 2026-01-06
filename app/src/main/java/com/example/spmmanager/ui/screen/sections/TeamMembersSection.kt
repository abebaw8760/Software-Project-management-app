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
import com.example.spmmanager.data.entity.TeamMember
import com.example.spmmanager.ui.viewmodel.TeamMemberViewModel
import com.example.spmmanager.ui.viewmodel.teamMemberViewModel

@Composable
fun TeamMembersSection(
    projectId: Long,
    onNavigateToMemberDetail: ((Long) -> Unit)? = null,
    teamMemberViewModel: TeamMemberViewModel = teamMemberViewModel(projectId)
) {
    val teamMembers by teamMemberViewModel.teamMembers.collectAsState()
    var showAddDialog by remember { mutableStateOf(false) }
    var selectedMembers by remember { mutableStateOf<Set<Long>>(emptySet()) }
    var showDeleteDialog by remember { mutableStateOf(false) }
    var memberToUpdate by remember { mutableStateOf<TeamMember?>(null) }
    
    val isSelectionMode = selectedMembers.isNotEmpty()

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
                    text = if (isSelectionMode) "Team Members (${selectedMembers.size} selected)" else "Team Members",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold
                )
                Row {
                    if (isSelectionMode) {
                        IconButton(onClick = { showDeleteDialog = true }) {
                            Icon(Icons.Default.Delete, contentDescription = "Delete")
                        }
                        TextButton(onClick = { selectedMembers = emptySet() }) {
                            Text("Cancel")
                        }
                    } else {
                        IconButton(onClick = { showAddDialog = true }) {
                            Icon(Icons.Default.Add, contentDescription = "Add Team Member")
                        }
                    }
                }
            }
            Spacer(modifier = Modifier.height(8.dp))
            if (teamMembers.isEmpty()) {
                Text(
                    text = "No team members added",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            } else {
                teamMembers.forEach { member ->
                    val isSelected = selectedMembers.contains(member.id)
                    TeamMemberItem(
                        member = member,
                        isSelected = isSelected,
                        isSelectionMode = isSelectionMode,
                        onClick = {
                            if (isSelectionMode) {
                                selectedMembers = if (isSelected) {
                                    selectedMembers - member.id
                                } else {
                                    selectedMembers + member.id
                                }
                            } else {
                                // Navigate to detail screen if callback provided
                                onNavigateToMemberDetail?.invoke(member.id)
                            }
                        },
                        onLongClick = {
                            if (!isSelectionMode) {
                                selectedMembers = setOf(member.id)
                            } else {
                                selectedMembers = selectedMembers + member.id
                            }
                        },
                        onUpdate = { memberToUpdate = member }
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                }
            }
        }
    }

    if (showAddDialog) {
        AddTeamMemberDialog(
            projectId = projectId,
            onDismiss = { showAddDialog = false },
            onAdd = { member ->
                teamMemberViewModel.insertTeamMember(member)
                showAddDialog = false
            }
        )
    }
    
    if (showDeleteDialog) {
        AlertDialog(
            onDismissRequest = { showDeleteDialog = false },
            title = { Text("Delete Team Members") },
            text = { Text("Are you sure you want to delete ${selectedMembers.size} member(s)?") },
            confirmButton = {
                TextButton(
                    onClick = {
                        selectedMembers.forEach { id ->
                            teamMembers.find { it.id == id }?.let { teamMemberViewModel.deleteTeamMember(it) }
                        }
                        selectedMembers = emptySet()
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
    
    memberToUpdate?.let { member ->
        UpdateTeamMemberDialog(
            member = member,
            onDismiss = { memberToUpdate = null },
            onUpdate = { updatedMember ->
                teamMemberViewModel.updateTeamMember(updatedMember)
                memberToUpdate = null
            }
        )
    }
}

@Composable
fun TeamMemberItem(
    member: TeamMember,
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
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = member.name,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = member.role,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                if (member.email.isNotBlank()) {
                    Text(
                        text = member.email,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
            
            if (isSelected) {
                IconButton(onClick = onUpdate) {
                    Icon(Icons.Default.Edit, contentDescription = "Edit")
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun UpdateTeamMemberDialog(
    member: TeamMember,
    onDismiss: () -> Unit,
    onUpdate: (TeamMember) -> Unit
) {
    var name by remember { mutableStateOf(member.name) }
    var role by remember { mutableStateOf(member.role) }
    var email by remember { mutableStateOf(member.email) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Update Team Member") },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(max = 350.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("Name") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true
                )
                OutlinedTextField(
                    value = role,
                    onValueChange = { role = it },
                    label = { Text("Role") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true
                )
                OutlinedTextField(
                    value = email,
                    onValueChange = { email = it },
                    label = { Text("Email") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true
                )
            }
        },
        confirmButton = {
            TextButton(
                onClick = {
                    if (name.isNotBlank() && role.isNotBlank()) {
                        onUpdate(
                            member.copy(
                                name = name,
                                role = role,
                                email = email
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
fun AddTeamMemberDialog(
    projectId: Long,
    onDismiss: () -> Unit,
    onAdd: (TeamMember) -> Unit
) {
    var name by remember { mutableStateOf("") }
    var role by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Add Team Member") },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(max = 350.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("Name") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true
                )
                OutlinedTextField(
                    value = role,
                    onValueChange = { role = it },
                    label = { Text("Role") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true
                )
                OutlinedTextField(
                    value = email,
                    onValueChange = { email = it },
                    label = { Text("Email") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true
                )
            }
        },
        confirmButton = {
            TextButton(
                onClick = {
                    if (name.isNotBlank() && role.isNotBlank()) {
                        val member = TeamMember(
                            projectId = projectId,
                            name = name,
                            role = role,
                            email = email
                        )
                        onAdd(member)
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

