package com.example.spmmanager.data.dao

import androidx.room.*
import com.example.spmmanager.data.entity.TeamMember
import kotlinx.coroutines.flow.Flow

@Dao
interface TeamMemberDao {
    @Query("SELECT * FROM team_members WHERE projectId = :projectId ORDER BY name ASC")
    fun getTeamMembersByProjectId(projectId: Long): Flow<List<TeamMember>>

    @Query("SELECT * FROM team_members WHERE id = :id")
    suspend fun getTeamMemberById(id: Long): TeamMember?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTeamMember(teamMember: TeamMember): Long

    @Update
    suspend fun updateTeamMember(teamMember: TeamMember)

    @Delete
    suspend fun deleteTeamMember(teamMember: TeamMember)

    @Query("DELETE FROM team_members WHERE id = :id")
    suspend fun deleteTeamMemberById(id: Long)
}

