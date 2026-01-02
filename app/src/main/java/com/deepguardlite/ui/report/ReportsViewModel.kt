package com.deepguardlite.ui.report

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.deepguardlite.data.db.ForensicReport
import com.deepguardlite.data.repository.ForensicRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class ReportsViewModel @Inject constructor(
    private val repository: ForensicRepository
) : ViewModel() {
    
    val reports: StateFlow<List<ForensicReport>> = repository.getAllReports()
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )
    
    fun deleteReport(report: ForensicReport) {
        viewModelScope.launch {
            repository.deleteReport(report)
        }
    }
    
    fun deleteAllReports() {
        viewModelScope.launch {
            repository.deleteAllReports()
        }
    }
}
