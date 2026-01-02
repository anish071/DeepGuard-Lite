package com.deepguardlite.ui.analysis

import android.content.Context
import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.deepguardlite.domain.usecase.AnalyzeAudioUseCase
import com.deepguardlite.domain.usecase.AnalyzeVideoUseCase
import com.deepguardlite.domain.usecase.SaveReportUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

data class AnalysisUiState(
    val isAnalyzing: Boolean = false,
    val progress: Float = 0f,
    val statusMessage: String = "",
    val error: String? = null,
    val reportId: Long? = null
)

@HiltViewModel
class AnalysisViewModel @Inject constructor(
    private val analyzeVideoUseCase: AnalyzeVideoUseCase,
    private val analyzeAudioUseCase: AnalyzeAudioUseCase,
    private val saveReportUseCase: SaveReportUseCase
) : ViewModel() {
    
    private val _uiState = MutableStateFlow(AnalysisUiState())
    val uiState: StateFlow<AnalysisUiState> = _uiState.asStateFlow()
    
    fun analyzeVideo(uri: Uri, context: Context) {
        viewModelScope.launch {
            _uiState.value = AnalysisUiState(
                isAnalyzing = true,
                progress = 0.1f,
                statusMessage = "Extracting frames..."
            )
            
            try {
                _uiState.value = _uiState.value.copy(
                    progress = 0.3f,
                    statusMessage = "Analyzing video for deepfakes..."
                )
                
                val result = analyzeVideoUseCase(uri)
                
                result.onSuccess { analysisResult ->
                    _uiState.value = _uiState.value.copy(
                        progress = 0.8f,
                        statusMessage = "Saving report..."
                    )
                    
                    val fileName = getFileName(uri, context)
                    val filePath = uri.path ?: ""
                    
                    saveReportUseCase(fileName, filePath, analysisResult)
                        .onSuccess { reportId ->
                            _uiState.value = AnalysisUiState(reportId = reportId)
                        }
                        .onFailure { error ->
                            _uiState.value = AnalysisUiState(
                                error = "Failed to save report: ${error.message}"
                            )
                        }
                }.onFailure { error ->
                    _uiState.value = AnalysisUiState(
                        error = "Analysis failed: ${error.message}"
                    )
                }
            } catch (e: Exception) {
                _uiState.value = AnalysisUiState(
                    error = "Unexpected error: ${e.message}"
                )
            }
        }
    }
    
    fun analyzeAudio(uri: Uri, context: Context) {
        viewModelScope.launch {
            _uiState.value = AnalysisUiState(
                isAnalyzing = true,
                progress = 0.1f,
                statusMessage = "Processing audio..."
            )
            
            try {
                _uiState.value = _uiState.value.copy(
                    progress = 0.4f,
                    statusMessage = "Analyzing for voice cloning..."
                )
                
                val result = analyzeAudioUseCase(uri)
                
                result.onSuccess { analysisResult ->
                    _uiState.value = _uiState.value.copy(
                        progress = 0.8f,
                        statusMessage = "Saving report..."
                    )
                    
                    val fileName = getFileName(uri, context)
                    val filePath = uri.path ?: ""
                    
                    saveReportUseCase(fileName, filePath, analysisResult)
                        .onSuccess { reportId ->
                            _uiState.value = AnalysisUiState(reportId = reportId)
                        }
                        .onFailure { error ->
                            _uiState.value = AnalysisUiState(
                                error = "Failed to save report: ${error.message}"
                            )
                        }
                }.onFailure { error ->
                    _uiState.value = AnalysisUiState(
                        error = "Analysis failed: ${error.message}"
                    )
                }
            } catch (e: Exception) {
                _uiState.value = AnalysisUiState(
                    error = "Unexpected error: ${e.message}"
                )
            }
        }
    }
    
    fun clearError() {
        _uiState.value = AnalysisUiState()
    }
    
    private fun getFileName(uri: Uri, context: Context): String {
        return try {
            context.contentResolver.query(uri, null, null, null, null)?.use { cursor ->
                val nameIndex = cursor.getColumnIndex(android.provider.OpenableColumns.DISPLAY_NAME)
                cursor.moveToFirst()
                cursor.getString(nameIndex)
            } ?: "Unknown"
        } catch (e: Exception) {
            "Unknown"
        }
    }
}
