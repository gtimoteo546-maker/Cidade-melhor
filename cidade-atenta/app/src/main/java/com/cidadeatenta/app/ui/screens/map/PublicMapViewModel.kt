package com.cidadeatenta.app.ui.screens.map

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.cidadeatenta.app.data.model.Report
import com.cidadeatenta.app.data.repository.ReportRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

sealed class PublicMapState {
    object Loading : PublicMapState()
    data class Success(val reports: List<com.cidadeatenta.app.data.model.PublicMapReport>) : PublicMapState()
    data class Error(val message: String) : PublicMapState()
}

class PublicMapViewModel(private val repository: ReportRepository) : ViewModel() {

    private val _uiState = MutableStateFlow<PublicMapState>(PublicMapState.Loading)
    val uiState: StateFlow<PublicMapState> = _uiState

    init {
        loadMapData()
    }

    private fun loadMapData() {
        viewModelScope.launch {
            repository.getPublicMapReports().collect { result ->
                result.onSuccess { reports ->
                    _uiState.value = PublicMapState.Success(reports)
                }.onFailure {
                    _uiState.value = PublicMapState.Error("Falha ao carregar mapa.")
                }
            }
        }
    }
}
