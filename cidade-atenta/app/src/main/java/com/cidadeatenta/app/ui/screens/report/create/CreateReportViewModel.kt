package com.cidadeatenta.app.ui.screens.report.create

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.cidadeatenta.app.data.model.Category
import com.cidadeatenta.app.data.model.Report
import com.cidadeatenta.app.data.repository.ReportRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

sealed class CreateReportState {
    object Idle : CreateReportState()
    object Loading : CreateReportState()
    data class Success(val report: Report) : CreateReportState()
    data class Error(val message: String) : CreateReportState()
}

class CreateReportViewModel(private val repository: ReportRepository) : ViewModel() {

    private val _categories = MutableStateFlow<List<Category>>(emptyList())
    val categories: StateFlow<List<Category>> = _categories

    private val _uiState = MutableStateFlow<CreateReportState>(CreateReportState.Idle)
    val uiState: StateFlow<CreateReportState> = _uiState

    init {
        loadCategories()
    }

    private fun loadCategories() {
        viewModelScope.launch {
            repository.getCategories().collect { result ->
                result.onSuccess { 
                    _categories.value = it 
                }
            }
        }
    }

    fun submitReport(
        categoryId: String,
        description: String,
        anonymous: Boolean,
        hasImage: Boolean // Mock for attached image
    ) {
        if (description.isBlank() || categoryId.isBlank()) {
            _uiState.value = CreateReportState.Error("Preencha todos os campos obrigatórios.")
            return
        }

        _uiState.value = CreateReportState.Loading
        viewModelScope.launch {
            // Mocking GPS Location
            val lat = -23.550520
            val lng = -46.633308
            val images = if (hasImage) listOf("https://dummyimage.com/600x400/000/fff&text=Evidencia") else emptyList()

            repository.createReport(
                categoryId = categoryId,
                description = description,
                latitude = lat,
                longitude = lng,
                address = "Rua automática do GPS, 123",
                anonymous = anonymous,
                imageUrls = images
            ).collect { result ->
                result.onSuccess { report ->
                    _uiState.value = CreateReportState.Success(report)
                }.onFailure {
                    _uiState.value = CreateReportState.Error("Falha ao enviar." )
                }
            }
        }
    }
}
