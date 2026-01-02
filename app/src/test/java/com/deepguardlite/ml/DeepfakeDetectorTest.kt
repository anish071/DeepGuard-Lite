package com.deepguardlite.ml

import android.content.Context
import android.graphics.Bitmap
import kotlinx.coroutines.runBlocking
import org.junit.Before
import org.junit.Test
import org.mockito.Mock
import org.mockito.MockitoAnnotations
import org.junit.Assert.*

class DeepfakeDetectorTest {
    
    @Mock
    private lateinit var context: Context
    
    private lateinit var detector: DeepfakeDetector
    
    @Before
    fun setup() {
        MockitoAnnotations.openMocks(this)
        detector = DeepfakeDetector(context)
    }
    
    @Test
    fun `analyzeVideo returns valid result`() = runBlocking {
        val mockFrames = listOf(
            Bitmap.createBitmap(224, 224, Bitmap.Config.ARGB_8888),
            Bitmap.createBitmap(224, 224, Bitmap.Config.ARGB_8888)
        )
        
        val result = detector.analyzeVideo(mockFrames)
        
        assertNotNull(result)
        assertTrue(result.authenticityScore in 0f..100f)
        assertEquals(2, result.totalFramesAnalyzed)
    }
    
    @Test
    fun `analyzeVideo with empty frames returns zero analyzed`() = runBlocking {
        val result = detector.analyzeVideo(emptyList())
        
        assertEquals(0, result.totalFramesAnalyzed)
    }
}
