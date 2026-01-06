package com.example.spmmanager.ui.screen

import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.spmmanager.ui.screen.sections.ProcurementSection
import com.example.spmmanager.ui.viewmodel.ProcurementViewModel
import com.example.spmmanager.ui.viewmodel.procurementViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProcurementListScreen(
    projectId: Long,
    onNavigateBack: () -> Unit,
    procurementViewModel: ProcurementViewModel = procurementViewModel(projectId)
) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        "Procurement",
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
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
        ) {
            ProcurementSection(
                projectId = projectId,
                onNavigateToProcurementDetail = null
            )
        }
    }
}

