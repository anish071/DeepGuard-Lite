package com.deepguardlite.ui.result

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.deepguardlite.data.db.ForensicReport
import com.deepguardlite.data.repository.ForensicRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

data class ResultUiState(
    val report: ForensicReport? = null,
    val isLoading: Boolean = true,
    val error: String? = null
)

@HiltViewModel
class ResultViewModel @Inject constructor(
    private val repository: ForensicRepository
) : ViewModel() {
    
    private val _uiState = MutableStateFlow(ResultUiState())
    val uiState: StateFlow<ResultUiState> = _uiState.asStateFlow()
    
    fun loadReport(reportId: Long) {
        viewModelScope.launch {
            try {
                val report = repository.getReportById(reportId)
                _uiState.value = ResultUiState(
                    report = report,
                    isLoading = false
                )
            } catch (e: Exception) {
                _uiState.value = ResultUiState(
                    isLoading = false,
                    error = e.message
                )
            }
        }
    }
}
