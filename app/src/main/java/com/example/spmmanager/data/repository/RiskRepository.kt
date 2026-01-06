package com.example.spmmanager.data.repository

import com.example.spmmanager.data.dao.RiskDao
import com.example.spmmanager.data.entity.Risk
import kotlinx.coroutines.flow.Flow

class RiskRepository(private val riskDao: RiskDao) {
    fun getRisksByProjectId(projectId: Long): Flow<List<Risk>> = 
        riskDao.getRisksByProjectId(projectId)

    suspend fun getRiskById(id: Long): Risk? = riskDao.getRiskById(id)

    suspend fun insertRisk(risk: Risk): Long = riskDao.insertRisk(risk)

    suspend fun updateRisk(risk: Risk) = riskDao.updateRisk(risk)

    suspend fun deleteRisk(risk: Risk) = riskDao.deleteRisk(risk)

    suspend fun deleteRiskById(id: Long) = riskDao.deleteRiskById(id)
}

