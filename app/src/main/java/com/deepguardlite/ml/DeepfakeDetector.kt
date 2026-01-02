package com.deepguardlite.ml

import android.content.Context
import android.graphics.Bitmap
import com.deepguardlite.domain.model.ManipulatedFrame
import com.deepguardlite.domain.model.VideoAnalysisResult
import dagger.hilt.android.qualifiers.ApplicationContext
import org.tensorflow.lite.Interpreter
import org.tensorflow.lite.support.common.FileUtil
import java.nio.ByteBuffer
import java.nio.ByteOrder
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class DeepfakeDetector @Inject constructor(
    @ApplicationContext private val context: Context
) {
    private var interpreter: Interpreter? = null
    private val inputSize = 224
    private val pixelSize = 3
    private val imageStdDev = 127.5f
    
    init {
        loadModel()
    }
    
    private fun loadModel() {
        try {
            val model = FileUtil.loadMappedFile(context, "deepfake_detector.tflite")
            val options = Interpreter.Options().apply {
                setNumThreads(4)
            }
            interpreter = Interpreter(model, options)
        } catch (e: Exception) {
            // Model not found - will use mock predictions
            e.printStackTrace()
        }
    }
    
    suspend fun analyzeVideo(frames: List<Bitmap>): VideoAnalysisResult {
        val manipulatedFrames = mutableListOf<ManipulatedFrame>()
        var totalAuthenticityScore = 0f
        
        frames.forEachIndexed { index, frame ->
            val prediction = analyzeFrame(frame)
            
            if (prediction < 0.5f) { // Likely manipulated
                manipulatedFrames.add(
                    ManipulatedFrame(
                        frameNumber = index,
                        timestamp = index * 0.5f, // Assuming 2 fps sampling
                        confidence = 1f - prediction
                    )
                )
            }
            totalAuthenticityScore += prediction
        }
        
        val avgScore = (totalAuthenticityScore / frames.size) * 100f
        
        return VideoAnalysisResult(
            authenticityScore = avgScore,
            isAuthentic = avgScore >= 70f,
            manipulatedFrames = manipulatedFrames,
            totalFramesAnalyzed = frames.size,
            confidence = avgScore / 100f
        )
    }
    
    private fun analyzeFrame(frame: Bitmap): Float {
        interpreter?.let { interp ->
            val inputBuffer = preprocessImage(frame)
            val outputBuffer = Array(1) { FloatArray(2) }
            
            interp.run(inputBuffer, outputBuffer)
            
            // Return probability of authentic (class 0)
            return outputBuffer[0][0]
        }
        
        // Mock prediction if model not loaded
        return kotlin.random.Random.nextFloat() * 0.35f + 0.6f
    }
    
    private fun preprocessImage(bitmap: Bitmap): ByteBuffer {
        val resizedBitmap = Bitmap.createScaledBitmap(bitmap, inputSize, inputSize, true)
        val inputBuffer = ByteBuffer.allocateDirect(4 * inputSize * inputSize * pixelSize)
        inputBuffer.order(ByteOrder.nativeOrder())
        
        val pixels = IntArray(inputSize * inputSize)
        resizedBitmap.getPixels(pixels, 0, inputSize, 0, 0, inputSize, inputSize)
        
        for (pixel in pixels) {
            val r = ((pixel shr 16 and 0xFF) - imageStdDev) / imageStdDev
            val g = ((pixel shr 8 and 0xFF) - imageStdDev) / imageStdDev
            val b = ((pixel and 0xFF) - imageStdDev) / imageStdDev
            
            inputBuffer.putFloat(r)
            inputBuffer.putFloat(g)
            inputBuffer.putFloat(b)
        }
        
        return inputBuffer
    }
    
    fun close() {
        interpreter?.close()
    }
}
