package com.deepguardlite.domain.usecase

import android.net.Uri
import com.deepguardlite.domain.model.AnalysisResult
import com.deepguardlite.ml.VoiceCloneDetector
import com.deepguardlite.utils.AudioProcessor
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import javax.inject.Inject

class AnalyzeAudioUseCase @Inject constructor(
    private val voiceCloneDetector: VoiceCloneDetector,
    private val audioProcessor: AudioProcessor
) {
    suspend operator fun invoke(audioUri: Uri): Result<AnalysisResult> = withContext(Dispatchers.IO) {
        try {
            val startTime = System.currentTimeMillis()
            
            // Preprocess audio
            val processedAudio = audioProcessor.preprocessAudio(audioUri)
            
            // Analyze audio for voice cloning
            val audioResult = voiceCloneDetector.analyzeAudio(processedAudio)
            
            val analysisTime = System.currentTimeMillis() - startTime
            
            Result.success(
                AnalysisResult(
                    videoResult = null,
                    audioResult = audioResult,
                    watermarkResult = null,
                    overallScore = audioResult.authenticityScore,
                    isAuthentic = audioResult.isAuthentic,
                    analysisTimeMs = analysisTime
                )
            )
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}
