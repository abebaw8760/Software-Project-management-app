package com.example.spmmanager.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.spmmanager.data.entity.CommunicationLog
import com.example.spmmanager.data.repository.CommunicationLogRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class CommunicationLogViewModel(
    private val repository: CommunicationLogRepository,
    private val projectId: Long
) : ViewModel() {
    val communicationLogs: StateFlow<List<CommunicationLog>> = 
        repository.getCommunicationLogsByProjectId(projectId)
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(5000),
                initialValue = emptyList()
            )

    fun insertCommunicationLog(log: CommunicationLog) {
        viewModelScope.launch {
            repository.insertCommunicationLog(log)
        }
    }

    fun updateCommunicationLog(log: CommunicationLog) {
        viewModelScope.launch {
            repository.updateCommunicationLog(log)
        }
    }

    fun deleteCommunicationLog(log: CommunicationLog) {
        viewModelScope.launch {
            repository.deleteCommunicationLog(log)
        }
    }
}

