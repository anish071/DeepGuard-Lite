package com.deepguardlite.utils

import android.content.Context
import android.media.MediaExtractor
import android.media.MediaFormat
import android.net.Uri
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject
import javax.inject.Singleton
import kotlin.math.sqrt

@Singleton
class AudioProcessor @Inject constructor(
    @ApplicationContext private val context: Context
) {
    
    suspend fun preprocessAudio(audioUri: Uri): FloatArray {
        // This is a simplified implementation
        // In production, you would:
        // 1. Decode audio to PCM
        // 2. Resample to target rate (16kHz)
        // 3. Apply noise reduction
        // 4. Extract MFCC or other features
        // 5. Normalize features
        
        return try {
            val extractor = MediaExtractor()
            extractor.setDataSource(context, audioUri, null)
            
            val format = extractor.getTrackFormat(0)
            val sampleRate = format.getInteger(MediaFormat.KEY_SAMPLE_RATE)
            
            // Mock feature extraction - return normalized features
            val features = FloatArray(128) { (it.toFloat() / 128f) }
            
            extractor.release()
            features
        } catch (e: Exception) {
            e.printStackTrace()
            // Return mock features on error
            FloatArray(128) { (it.toFloat() / 128f) }
        }
    }
    
    private fun normalizeFeatures(features: FloatArray): FloatArray {
        val mean = features.average().toFloat()
        val variance = features.map { (it - mean) * (it - mean) }.average().toFloat()
        val stdDev = sqrt(variance)
        
        return features.map { (it - mean) / (stdDev + 1e-8f) }.toFloatArray()
    }
}
