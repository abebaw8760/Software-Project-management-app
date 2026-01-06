package com.example.spmmanager.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.spmmanager.data.entity.QualityChecklist
import com.example.spmmanager.data.repository.QualityChecklistRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class QualityChecklistViewModel(
    private val repository: QualityChecklistRepository,
    private val projectId: Long
) : ViewModel() {
    val qualityChecklist: StateFlow<List<QualityChecklist>> = 
        repository.getQualityChecklistByProjectId(projectId)
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(5000),
                initialValue = emptyList()
            )

    fun insertQualityChecklistItem(item: QualityChecklist) {
        viewModelScope.launch {
            repository.insertQualityChecklistItem(item)
        }
    }

    fun updateQualityChecklistItem(item: QualityChecklist) {
        viewModelScope.launch {
            repository.updateQualityChecklistItem(item)
        }
    }

    fun deleteQualityChecklistItem(item: QualityChecklist) {
        viewModelScope.launch {
            repository.deleteQualityChecklistItem(item)
        }
    }
}

