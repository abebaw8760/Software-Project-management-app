package com.example.spmmanager.data.dao

import androidx.room.*
import com.example.spmmanager.data.entity.CommunicationLog
import kotlinx.coroutines.flow.Flow

@Dao
interface CommunicationLogDao {
    @Query("SELECT * FROM communication_logs WHERE projectId = :projectId ORDER BY timestamp DESC")
    fun getCommunicationLogsByProjectId(projectId: Long): Flow<List<CommunicationLog>>

    @Query("SELECT * FROM communication_logs WHERE id = :id")
    suspend fun getCommunicationLogById(id: Long): CommunicationLog?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCommunicationLog(log: CommunicationLog): Long

    @Update
    suspend fun updateCommunicationLog(log: CommunicationLog)

    @Delete
    suspend fun deleteCommunicationLog(log: CommunicationLog)

    @Query("DELETE FROM communication_logs WHERE id = :id")
    suspend fun deleteCommunicationLogById(id: Long)
}

