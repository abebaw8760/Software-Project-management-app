package com.example.spmmanager.data.dao

import androidx.room.*
import com.example.spmmanager.data.entity.QualityChecklist
import kotlinx.coroutines.flow.Flow

@Dao
interface QualityChecklistDao {
    @Query("SELECT * FROM quality_checklists WHERE projectId = :projectId ORDER BY id ASC")
    fun getQualityChecklistByProjectId(projectId: Long): Flow<List<QualityChecklist>>

    @Query("SELECT * FROM quality_checklists WHERE id = :id")
    suspend fun getQualityChecklistItemById(id: Long): QualityChecklist?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertQualityChecklistItem(item: QualityChecklist): Long

    @Update
    suspend fun updateQualityChecklistItem(item: QualityChecklist)

    @Delete
    suspend fun deleteQualityChecklistItem(item: QualityChecklist)

    @Query("DELETE FROM quality_checklists WHERE id = :id")
    suspend fun deleteQualityChecklistItemById(id: Long)

    @Query("DELETE FROM quality_checklists WHERE projectId = :projectId")
    suspend fun deleteAllChecklistItemsForProject(projectId: Long)
}

