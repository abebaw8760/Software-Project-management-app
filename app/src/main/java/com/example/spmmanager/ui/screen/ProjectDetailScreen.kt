package com.example.spmmanager.ui.screen

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.spmmanager.ui.viewmodel.ProjectViewModel
import com.example.spmmanager.ui.viewmodel.projectViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProjectDetailScreen(
    projectId: Long,
    onNavigateBack: () -> Unit,
    onNavigateToTaskList: () -> Unit = {},
    onNavigateToRiskList: () -> Unit = {},
    onNavigateToProcurementList: () -> Unit = {},
    onNavigateToTeamMemberList: () -> Unit = {},
    onNavigateToCommunicationLogList: () -> Unit = {},
    onNavigateToQualityChecklistList: () -> Unit = {},
    projectViewModel: ProjectViewModel = projectViewModel()
) {
    val projects by projectViewModel.allProjects.collectAsState()
    val project = projects.find { it.id == projectId }

    if (project == null) {
        Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.Center
        ) {
            Text("Project not found")
        }
        return
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { 
                    Text(
                        project.title,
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
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Section Cards
            SectionCard(
                title = "Tasks",
                icon = Icons.Default.List,
                description = "Manage project tasks",
                onClick = onNavigateToTaskList
            )
            
            SectionCard(
                title = "Risks",
                icon = Icons.Default.Warning,
                description = "Track project risks",
                onClick = onNavigateToRiskList
            )
            
            SectionCard(
                title = "Procurement",
                icon = Icons.Default.ShoppingCart,
                description = "Procurement items",
                onClick = onNavigateToProcurementList
            )
            
            SectionCard(
                title = "Team Members",
                icon = Icons.Default.Person,
                description = "Manage team members",
                onClick = onNavigateToTeamMemberList
            )
            
            SectionCard(
                title = "Communication Log",
                icon = Icons.Default.Email,
                description = "Project communications",
                onClick = onNavigateToCommunicationLogList
            )
            
            SectionCard(
                title = "Quality Checklist",
                icon = Icons.Default.CheckCircle,
                description = "Quality assurance",
                onClick = onNavigateToQualityChecklistList
            )
        }
    }
}

@Composable
fun SectionCard(
    title: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    description: String,
    onClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(16.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(20.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Surface(
                modifier = Modifier.size(48.dp),
                shape = RoundedCornerShape(12.dp),
                color = MaterialTheme.colorScheme.primaryContainer
            ) {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = icon,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onPrimaryContainer
                    )
                }
            }
            Spacer(modifier = Modifier.width(16.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = description,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Icon(
                imageVector = Icons.Default.ArrowForward,
                contentDescription = "Navigate",
                tint = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

