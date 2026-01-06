package com.example.spmmanager.data.repository

import com.example.spmmanager.data.dao.CommunicationLogDao
import com.example.spmmanager.data.entity.CommunicationLog
import kotlinx.coroutines.flow.Flow

class CommunicationLogRepository(private val communicationLogDao: CommunicationLogDao) {
    fun getCommunicationLogsByProjectId(projectId: Long): Flow<List<CommunicationLog>> = 
        communicationLogDao.getCommunicationLogsByProjectId(projectId)

    suspend fun getCommunicationLogById(id: Long): CommunicationLog? = 
        communicationLogDao.getCommunicationLogById(id)

    suspend fun insertCommunicationLog(log: CommunicationLog): Long = 
        communicationLogDao.insertCommunicationLog(log)

    suspend fun updateCommunicationLog(log: CommunicationLog) = 
        communicationLogDao.updateCommunicationLog(log)

    suspend fun deleteCommunicationLog(log: CommunicationLog) = 
        communicationLogDao.deleteCommunicationLog(log)

    suspend fun deleteCommunicationLogById(id: Long) = 
        communicationLogDao.deleteCommunicationLogById(id)
}

