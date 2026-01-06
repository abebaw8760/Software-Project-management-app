package com.example.spmmanager.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.spmmanager.data.entity.Risk
import com.example.spmmanager.data.repository.RiskRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class RiskViewModel(
    private val repository: RiskRepository,
    private val projectId: Long
) : ViewModel() {
    val risks: StateFlow<List<Risk>> = repository.getRisksByProjectId(projectId)
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    private val _uiState = MutableStateFlow<RiskUiState>(RiskUiState())
    val uiState: StateFlow<RiskUiState> = _uiState.asStateFlow()

    fun insertRisk(risk: Risk) {
        viewModelScope.launch {
            repository.insertRisk(risk)
        }
    }

    fun updateRisk(risk: Risk) {
        viewModelScope.launch {
            repository.updateRisk(risk)
        }
    }

    fun deleteRisk(risk: Risk) {
        viewModelScope.launch {
            repository.deleteRisk(risk)
        }
    }
}

data class RiskUiState(
    val selectedRisk: Risk? = null
)

