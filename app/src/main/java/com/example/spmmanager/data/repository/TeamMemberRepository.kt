package com.example.spmmanager.data.repository

import com.example.spmmanager.data.dao.TeamMemberDao
import com.example.spmmanager.data.entity.TeamMember
import kotlinx.coroutines.flow.Flow

class TeamMemberRepository(private val teamMemberDao: TeamMemberDao) {
    fun getTeamMembersByProjectId(projectId: Long): Flow<List<TeamMember>> = 
        teamMemberDao.getTeamMembersByProjectId(projectId)

    suspend fun getTeamMemberById(id: Long): TeamMember? = teamMemberDao.getTeamMemberById(id)

    suspend fun insertTeamMember(teamMember: TeamMember): Long = 
        teamMemberDao.insertTeamMember(teamMember)

    suspend fun updateTeamMember(teamMember: TeamMember) = 
        teamMemberDao.updateTeamMember(teamMember)

    suspend fun deleteTeamMember(teamMember: TeamMember) = 
        teamMemberDao.deleteTeamMember(teamMember)

    suspend fun deleteTeamMemberById(id: Long) = teamMemberDao.deleteTeamMemberById(id)
}

