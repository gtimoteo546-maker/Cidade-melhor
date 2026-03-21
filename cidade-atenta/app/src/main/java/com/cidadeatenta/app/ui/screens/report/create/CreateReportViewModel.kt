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

    fun fetchCurrentLocation(context: android.content.Context, onLocationFetched: (com.google.android.gms.maps.model.LatLng) -> Unit) {
        val fusedLocationClient = com.google.android.gms.location.LocationServices.getFusedLocationProviderClient(context)
        try {
            fusedLocationClient.lastLocation.addOnSuccessListener { location ->
                location?.let {
                    onLocationFetched(com.google.android.gms.maps.model.LatLng(it.latitude, it.longitude))
                }
            }
        } catch (e: SecurityException) {
            // Permission not granted
        }
    }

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
        latitude: Double,
        longitude: Double,
        imageUri: android.net.Uri?,
        context: android.content.Context
    ) {
        if (categoryId.isBlank()) {
            _uiState.value = CreateReportState.Error("A categoria é obrigatória.")
            return
        }

        _uiState.value = CreateReportState.Loading
        viewModelScope.launch {
            val uriList = if (imageUri != null) listOf(imageUri) else emptyList()

            repository.createReport(
                categoryId = categoryId,
                description = description,
                latitude = latitude,
                longitude = longitude,
                address = "Localização capturada via GPS",
                anonymous = anonymous,
                imageUris = uriList,
                context = context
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
