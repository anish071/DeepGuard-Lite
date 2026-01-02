package com.deepguardlite.data.repository

import com.deepguardlite.data.db.ForensicReport
import com.deepguardlite.data.db.ForensicReportDao
import com.deepguardlite.data.db.MediaType
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class ForensicRepository @Inject constructor(
    private val reportDao: ForensicReportDao
) {
    fun getAllReports(): Flow<List<ForensicReport>> = reportDao.getAllReports()
    
    suspend fun getReportById(id: Long): ForensicReport? = reportDao.getReportById(id)
    
    suspend fun saveReport(report: ForensicReport): Long = reportDao.insertReport(report)
    
    suspend fun deleteReport(report: ForensicReport) = reportDao.deleteReport(report)
    
    suspend fun deleteAllReports() = reportDao.deleteAllReports()
    
    fun getReportsByType(type: MediaType): Flow<List<ForensicReport>> = 
        reportDao.getReportsByType(type)
}
