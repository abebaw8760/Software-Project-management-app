package com.example.spmmanager.data.repository

import com.example.spmmanager.data.dao.ProcurementDao
import com.example.spmmanager.data.entity.Procurement
import kotlinx.coroutines.flow.Flow

class ProcurementRepository(private val procurementDao: ProcurementDao) {
    fun getProcurementsByProjectId(projectId: Long): Flow<List<Procurement>> = 
        procurementDao.getProcurementsByProjectId(projectId)

    suspend fun getProcurementById(id: Long): Procurement? = procurementDao.getProcurementById(id)

    suspend fun insertProcurement(procurement: Procurement): Long = 
        procurementDao.insertProcurement(procurement)

    suspend fun updateProcurement(procurement: Procurement) = 
        procurementDao.updateProcurement(procurement)

    suspend fun deleteProcurement(procurement: Procurement) = 
        procurementDao.deleteProcurement(procurement)

    suspend fun deleteProcurementById(id: Long) = procurementDao.deleteProcurementById(id)
}

