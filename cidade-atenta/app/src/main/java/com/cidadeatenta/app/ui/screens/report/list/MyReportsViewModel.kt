package com.cidadeatenta.app.ui.screens.report.list

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.cidadeatenta.app.data.model.Report
import com.cidadeatenta.app.data.repository.ReportRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

sealed class MyReportsState {
    object Loading : MyReportsState()
    data class Success(val reports: List<Report>) : MyReportsState()
    data class Error(val message: String) : MyReportsState()
}

class MyReportsViewModel(private val repository: ReportRepository) : ViewModel() {

    private val _uiState = MutableStateFlow<MyReportsState>(MyReportsState.Loading)
    val uiState: StateFlow<MyReportsState> = _uiState

    init {
        loadReports()
    }

    private fun loadReports() {
        viewModelScope.launch {
            _uiState.value = MyReportsState.Loading
            repository.getMyReports().collect { result ->
                result.onSuccess { reports ->
                    _uiState.value = MyReportsState.Success(reports)
                }.onFailure {
                    _uiState.value = MyReportsState.Error("Erro ao carregar ocorrências.")
                }
            }
        }
    }
}
