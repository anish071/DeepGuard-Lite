package com.deepguardlite.domain.usecase

import com.deepguardlite.data.db.ForensicReport
import com.deepguardlite.data.db.MediaType
import com.deepguardlite.data.repository.ForensicRepository
import com.deepguardlite.domain.model.AnalysisResult
import com.deepguardlite.utils.FileHashGenerator
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONObject
import javax.inject.Inject

class SaveReportUseCase @Inject constructor(
    private val repository: ForensicRepository,
    private val hashGenerator: FileHashGenerator
) {
    suspend operator fun invoke(
        fileName: String,
        filePath: String,
        result: AnalysisResult
    ): Result<Long> = withContext(Dispatchers.IO) {
        try {
            val fileHash = hashGenerator.generateSHA256(filePath)
            val mediaType = when {
                result.videoResult != null && result.audioResult != null -> MediaType.BOTH
                result.videoResult != null -> MediaType.VIDEO
                else -> MediaType.AUDIO
            }
            
            val reportJson = buildReportJson(result)
            
            val report = ForensicReport(
                fileName = fileName,
                filePath = filePath,
                fileHash = fileHash,
                mediaType = mediaType,
                timestamp = System.currentTimeMillis(),
                videoAuthenticityScore = result.videoResult?.authenticityScore,
                audioAuthenticityScore = result.audioResult?.authenticityScore,
                watermarkVerified = result.watermarkResult?.verified,
                watermarkMessage = result.watermarkResult?.message,
                manipulatedFrames = result.videoResult?.manipulatedFrames?.joinToString(",") { 
                    "${it.frameNumber}:${it.timestamp}" 
                },
                analysisTimeMs = result.analysisTimeMs,
                reportJson = reportJson
            )
            
            val reportId = repository.saveReport(report)
            Result.success(reportId)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
    
    private fun buildReportJson(result: AnalysisResult): String {
        return JSONObject().apply {
            put("overallScore", result.overallScore)
            put("isAuthentic", result.isAuthentic)
            put("analysisTimeMs", result.analysisTimeMs)
            result.videoResult?.let { video ->
                put("videoResult", JSONObject().apply {
                    put("authenticityScore", video.authenticityScore)
                    put("isAuthentic", video.isAuthentic)
                    put("confidence", video.confidence)
                    put("totalFramesAnalyzed", video.totalFramesAnalyzed)
                })
            }
            result.audioResult?.let { audio ->
                put("audioResult", JSONObject().apply {
                    put("authenticityScore", audio.authenticityScore)
                    put("isAuthentic", audio.isAuthentic)
                    put("confidence", audio.confidence)
                    put("label", audio.label.name)
                })
            }
            result.watermarkResult?.let { watermark ->
                put("watermarkResult", JSONObject().apply {
                    put("verified", watermark.verified)
                    put("message", watermark.message)
                    watermark.confidence?.let { put("confidence", it) }
                })
            }
        }.toString()
    }
}
