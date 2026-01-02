package com.deepguardlite.domain.model

data class AnalysisResult(
    val videoResult: VideoAnalysisResult?,
    val audioResult: AudioAnalysisResult?,
    val watermarkResult: WatermarkResult?,
    val overallScore: Float,
    val isAuthentic: Boolean,
    val analysisTimeMs: Long
)

data class VideoAnalysisResult(
    val authenticityScore: Float,
    val isAuthentic: Boolean,
    val manipulatedFrames: List<ManipulatedFrame>,
    val totalFramesAnalyzed: Int,
    val confidence: Float
)

data class AudioAnalysisResult(
    val authenticityScore: Float,
    val isAuthentic: Boolean,
    val confidence: Float,
    val label: AudioLabel
)

enum class AudioLabel {
    AUTHENTIC, MANIPULATED, UNCERTAIN
}

data class ManipulatedFrame(
    val frameNumber: Int,
    val timestamp: Float,
    val confidence: Float
)

data class WatermarkResult(
    val verified: Boolean,
    val message: String,
    val confidence: Float?
)
