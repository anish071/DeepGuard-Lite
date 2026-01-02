package com.deepguardlite.data.db

import androidx.room.*
import kotlinx.coroutines.flow.Flow

@Dao
interface ForensicReportDao {
    @Query("SELECT * FROM forensic_reports ORDER BY timestamp DESC")
    fun getAllReports(): Flow<List<ForensicReport>>
    
    @Query("SELECT * FROM forensic_reports WHERE id = :reportId")
    suspend fun getReportById(reportId: Long): ForensicReport?
    
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertReport(report: ForensicReport): Long
    
    @Delete
    suspend fun deleteReport(report: ForensicReport)
    
    @Query("DELETE FROM forensic_reports")
    suspend fun deleteAllReports()
    
    @Query("SELECT * FROM forensic_reports WHERE mediaType = :type ORDER BY timestamp DESC")
    fun getReportsByType(type: MediaType): Flow<List<ForensicReport>>
}
