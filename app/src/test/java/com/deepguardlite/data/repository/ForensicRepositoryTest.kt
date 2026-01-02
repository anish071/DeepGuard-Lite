package com.deepguardlite.data.repository

import com.deepguardlite.data.db.ForensicReport
import com.deepguardlite.data.db.ForensicReportDao
import com.deepguardlite.data.db.MediaType
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.runBlocking
import org.junit.Before
import org.junit.Test
import org.mockito.Mock
import org.mockito.Mockito.*
import org.mockito.MockitoAnnotations
import org.junit.Assert.*

class ForensicRepositoryTest {
    
    @Mock
    private lateinit var dao: ForensicReportDao
    
    private lateinit var repository: ForensicRepository
    
    @Before
    fun setup() {
        MockitoAnnotations.openMocks(this)
        repository = ForensicRepository(dao)
    }
    
    @Test
    fun `getAllReports returns flow of reports`() = runBlocking {
        val mockReports = listOf(
            ForensicReport(
                id = 1,
                fileName = "test.mp4",
                filePath = "/path/test.mp4",
                fileHash = "hash123",
                mediaType = MediaType.VIDEO,
                timestamp = System.currentTimeMillis(),
                videoAuthenticityScore = 85f,
                audioAuthenticityScore = null,
                watermarkVerified = true,
                watermarkMessage = "Verified",
                manipulatedFrames = null,
                analysisTimeMs = 1000,
                reportJson = "{}"
            )
        )
        
        `when`(dao.getAllReports()).thenReturn(flowOf(mockReports))
        
        val result = repository.getAllReports().first()
        
        assertEquals(1, result.size)
        assertEquals("test.mp4", result[0].fileName)
    }
    
    @Test
    fun `saveReport calls dao insert`() = runBlocking {
        val report = ForensicReport(
            fileName = "test.mp4",
            filePath = "/path/test.mp4",
            fileHash = "hash123",
            mediaType = MediaType.VIDEO,
            timestamp = System.currentTimeMillis(),
            videoAuthenticityScore = 85f,
            audioAuthenticityScore = null,
            watermarkVerified = true,
            watermarkMessage = "Verified",
            manipulatedFrames = null,
            analysisTimeMs = 1000,
            reportJson = "{}"
        )
        
        `when`(dao.insertReport(report)).thenReturn(1L)
        
        val reportId = repository.saveReport(report)
        
        assertEquals(1L, reportId)
        verify(dao).insertReport(report)
    }
}
