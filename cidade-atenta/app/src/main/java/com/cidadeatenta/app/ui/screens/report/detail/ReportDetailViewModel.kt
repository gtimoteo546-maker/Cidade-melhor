package com.cidadeatenta.app.ui.screens.report.detail

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.cidadeatenta.app.data.model.Report
import com.cidadeatenta.app.data.repository.ReportRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

sealed class ReportDetailState {
    object Loading : ReportDetailState()
    data class Success(val report: Report) : ReportDetailState()
    data class Error(val message: String) : ReportDetailState()
}

class ReportDetailViewModel(
    private val repository: ReportRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow<ReportDetailState>(ReportDetailState.Loading)
    val uiState: StateFlow<ReportDetailState> = _uiState

    fun loadReport(id: String) {
        viewModelScope.launch {
            _uiState.value = ReportDetailState.Loading
            repository.getReportDetails(id).collect { result ->
                result.onSuccess { report ->
                    _uiState.value = ReportDetailState.Success(report)
                }.onFailure {
                    _uiState.value = ReportDetailState.Error("Não foi possível carregar os detalhes.")
                }
            }
        }
    }

    fun updateStatus(id: String, newStatus: String, note: String) {
        viewModelScope.launch {
            repository.updateReportStatus(id, newStatus, note).collect { result ->
                result.onSuccess { report ->
                    _uiState.value = ReportDetailState.Success(report)
                }.onFailure {
                    // Fallback para o estado atual se falhar
                }
            }
        }
    }

    fun addResolutionImage(id: String, uri: android.net.Uri, context: android.content.Context) {
        viewModelScope.launch {
            repository.addResolutionImage(id, uri, context).collect { result ->
                result.onSuccess { report ->
                    _uiState.value = ReportDetailState.Success(report)
                }.onFailure {
                    // Tratar erro
                }
            }
        }
    }
}
