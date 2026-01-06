package com.example.spmmanager.data.repository

import com.example.spmmanager.data.dao.QualityChecklistDao
import com.example.spmmanager.data.entity.QualityChecklist
import kotlinx.coroutines.flow.Flow

class QualityChecklistRepository(private val qualityChecklistDao: QualityChecklistDao) {
    fun getQualityChecklistByProjectId(projectId: Long): Flow<List<QualityChecklist>> = 
        qualityChecklistDao.getQualityChecklistByProjectId(projectId)

    suspend fun getQualityChecklistItemById(id: Long): QualityChecklist? = 
        qualityChecklistDao.getQualityChecklistItemById(id)

    suspend fun insertQualityChecklistItem(item: QualityChecklist): Long = 
        qualityChecklistDao.insertQualityChecklistItem(item)

    suspend fun updateQualityChecklistItem(item: QualityChecklist) = 
        qualityChecklistDao.updateQualityChecklistItem(item)

    suspend fun deleteQualityChecklistItem(item: QualityChecklist) = 
        qualityChecklistDao.deleteQualityChecklistItem(item)

    suspend fun deleteQualityChecklistItemById(id: Long) = 
        qualityChecklistDao.deleteQualityChecklistItemById(id)
}

