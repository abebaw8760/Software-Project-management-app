package com.example.spmmanager.data.dao

import androidx.room.*
import com.example.spmmanager.data.entity.Procurement
import kotlinx.coroutines.flow.Flow

@Dao
interface ProcurementDao {
    @Query("SELECT * FROM procurements WHERE projectId = :projectId ORDER BY name ASC")
    fun getProcurementsByProjectId(projectId: Long): Flow<List<Procurement>>

    @Query("SELECT * FROM procurements WHERE id = :id")
    suspend fun getProcurementById(id: Long): Procurement?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertProcurement(procurement: Procurement): Long

    @Update
    suspend fun updateProcurement(procurement: Procurement)

    @Delete
    suspend fun deleteProcurement(procurement: Procurement)

    @Query("DELETE FROM procurements WHERE id = :id")
    suspend fun deleteProcurementById(id: Long)
}

