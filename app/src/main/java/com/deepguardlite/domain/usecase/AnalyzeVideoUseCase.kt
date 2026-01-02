package com.deepguardlite.domain.usecase

import android.net.Uri
import com.deepguardlite.domain.model.AnalysisResult
import com.deepguardlite.ml.DeepfakeDetector
import com.deepguardlite.ml.WatermarkVerifier
import com.deepguardlite.utils.VideoProcessor
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import javax.inject.Inject

class AnalyzeVideoUseCase @Inject constructor(
    private val deepfakeDetector: DeepfakeDetector,
    private val watermarkVerifier: WatermarkVerifier,
    private val videoProcessor: VideoProcessor
) {
    suspend operator fun invoke(videoUri: Uri): Result<AnalysisResult> = withContext(Dispatchers.IO) {
        try {
            val startTime = System.currentTimeMillis()
            
            // Extract frames from video
            val frames = videoProcessor.extractFrames(videoUri)
            
            // Analyze video for deepfakes
            val videoResult = deepfakeDetector.analyzeVideo(frames)
            
            // Verify watermark
            val watermarkResult = watermarkVerifier.verifyWatermark(videoUri)
            
            val analysisTime = System.currentTimeMillis() - startTime
            
            val overallScore = videoResult.authenticityScore
            
            Result.success(
                AnalysisResult(
                    videoResult = videoResult,
                    audioResult = null,
                    watermarkResult = watermarkResult,
                    overallScore = overallScore,
                    isAuthentic = overallScore >= 70f,
                    analysisTimeMs = analysisTime
                )
            )
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}
