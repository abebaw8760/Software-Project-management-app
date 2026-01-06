package com.example.spmmanager.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.spmmanager.data.entity.TeamMember
import com.example.spmmanager.data.repository.TeamMemberRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class TeamMemberViewModel(
    private val repository: TeamMemberRepository,
    private val projectId: Long
) : ViewModel() {
    val teamMembers: StateFlow<List<TeamMember>> = repository.getTeamMembersByProjectId(projectId)
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    fun insertTeamMember(teamMember: TeamMember) {
        viewModelScope.launch {
            repository.insertTeamMember(teamMember)
        }
    }

    fun updateTeamMember(teamMember: TeamMember) {
        viewModelScope.launch {
            repository.updateTeamMember(teamMember)
        }
    }

    fun deleteTeamMember(teamMember: TeamMember) {
        viewModelScope.launch {
            repository.deleteTeamMember(teamMember)
        }
    }
}

