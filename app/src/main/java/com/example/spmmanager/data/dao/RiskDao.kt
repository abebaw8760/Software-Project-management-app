package com.example.spmmanager.data.dao

import androidx.room.*
import com.example.spmmanager.data.entity.Risk
import kotlinx.coroutines.flow.Flow

@Dao
interface RiskDao {
    @Query("SELECT * FROM risks WHERE projectId = :projectId ORDER BY (probability * impact) DESC")
    fun getRisksByProjectId(projectId: Long): Flow<List<Risk>>

    @Query("SELECT * FROM risks WHERE id = :id")
    suspend fun getRiskById(id: Long): Risk?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertRisk(risk: Risk): Long

    @Update
    suspend fun updateRisk(risk: Risk)

    @Delete
    suspend fun deleteRisk(risk: Risk)

    @Query("DELETE FROM risks WHERE id = :id")
    suspend fun deleteRiskById(id: Long)
}

