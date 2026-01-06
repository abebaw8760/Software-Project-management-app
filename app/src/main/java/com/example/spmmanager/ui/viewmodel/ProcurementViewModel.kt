package com.example.spmmanager.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.spmmanager.data.entity.Procurement
import com.example.spmmanager.data.repository.ProcurementRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class ProcurementViewModel(
    private val repository: ProcurementRepository,
    private val projectId: Long
) : ViewModel() {
    val procurements: StateFlow<List<Procurement>> = repository.getProcurementsByProjectId(projectId)
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    fun insertProcurement(procurement: Procurement) {
        viewModelScope.launch {
            repository.insertProcurement(procurement)
        }
    }

    fun updateProcurement(procurement: Procurement) {
        viewModelScope.launch {
            repository.updateProcurement(procurement)
        }
    }

    fun deleteProcurement(procurement: Procurement) {
        viewModelScope.launch {
            repository.deleteProcurement(procurement)
        }
    }
}

