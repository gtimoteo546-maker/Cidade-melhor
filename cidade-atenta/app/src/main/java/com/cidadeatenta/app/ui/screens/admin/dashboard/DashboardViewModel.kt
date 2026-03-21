package com.cidadeatenta.app.ui.screens.admin.dashboard

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.cidadeatenta.app.data.repository.ReportRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

sealed class DashboardState {
    object Loading : DashboardState()
    data class Success(
        val total: Int,
        val byStatus: Map<String, Int>,
        val byCategory: Map<String, Int>,
        val totalResolved: Int,
        val totalPending: Int
    ) : DashboardState()
    data class Error(val message: String) : DashboardState()
}

class DashboardViewModel(
    private val repository: ReportRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow<DashboardState>(DashboardState.Loading)
    val uiState: StateFlow<DashboardState> = _uiState

    init {
        loadMetrics()
    }

    fun loadMetrics() {
        viewModelScope.launch {
            _uiState.value = DashboardState.Loading
            // Note: repository.getMetrics() doesn't exist yet, need to add it
            repository.getMetrics().collect { result ->
                result.onSuccess { metrics ->
                    _uiState.value = DashboardState.Success(
                        total = metrics.total,
                        byStatus = metrics.by_status,
                        byCategory = metrics.by_category,
                        totalResolved = metrics.total_resolved,
                        totalPending = metrics.total_pending
                    )
                }.onFailure {
                    _uiState.value = DashboardState.Error("Erro ao carregar métricas")
                }
            }
        }
    }
}
