package com.cidadeatenta.app.ui.screens.map

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.google.android.gms.maps.model.CameraPosition
import com.google.android.gms.maps.model.LatLng
import com.google.maps.android.compose.*
import androidx.compose.runtime.*
import coil.compose.AsyncImage
import com.cidadeatenta.app.data.model.Report

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PublicMapScreen(
    viewModel: PublicMapViewModel,
    onNavigateBack: () -> Unit
) {
    val uiState by viewModel.uiState.collectAsState()

    // Câmera padrão definida aproximadamente no centro do Brasil
    val cameraPositionState = rememberCameraPositionState {
        position = CameraPosition.fromLatLngZoom(LatLng(-23.5505, -46.6333), 12f) // Exemplo: São Paulo
    }

    var selectedReport by remember { mutableStateOf<com.cidadeatenta.app.data.model.PublicMapReport?>(null) }
    val sheetState = rememberModalBottomSheetState()
    var showSheet by remember { mutableStateOf(false) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Mapa de Ocorrências", fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Voltar")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                    titleContentColor = MaterialTheme.colorScheme.onPrimary,
                    navigationIconContentColor = MaterialTheme.colorScheme.onPrimary
                )
            )
        }
    ) { padding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
        ) {
            when (val state = uiState) {
                is PublicMapState.Loading -> {
                    CircularProgressIndicator(modifier = Modifier.align(Alignment.Center))
                }
                is PublicMapState.Error -> {
                    Text(
                        text = state.message,
                        color = MaterialTheme.colorScheme.error,
                        modifier = Modifier.align(Alignment.Center)
                    )
                }
                is PublicMapState.Success -> {
                    val reports = state.reports

                    GoogleMap(
                        modifier = Modifier.fillMaxSize(),
                        cameraPositionState = cameraPositionState,
                        uiSettings = MapUiSettings(zoomControlsEnabled = true)
                    ) {
                        reports.forEach { report ->
                            val position = LatLng(report.latitude, report.longitude)
                            Marker(
                                state = MarkerState(position = position),
                                title = report.category_name,
                                snippet = "Clique para mais detalhes",
                                onClick = {
                                    selectedReport = report
                                    showSheet = true
                                    true
                                }
                            )
                        }
                    }

                    if (showSheet && selectedReport != null) {
                        ModalBottomSheet(
                            onDismissRequest = { showSheet = false },
                            sheetState = sheetState
                        ) {
                            val report = selectedReport!!
                            ReportDetailContent(
                                categoryName = report.category_name,
                                authorName = report.author_name,
                                description = report.description,
                                imageUrls = report.image_urls,
                                createdAt = report.created_at
                            )
                        }
                    }

                    // Card sobreposto com informações
                    Card(
                        modifier = Modifier
                            .align(Alignment.BottomCenter)
                            .padding(16.dp)
                            .fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.9f))
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Text("Visão Geral", fontWeight = FontWeight.Bold)
                            Text("${reports.size} ocorrência(s) registrada(s) na plataforma.")
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun ReportDetailContent(
    categoryName: String,
    authorName: String?,
    description: String,
    imageUrls: List<String>,
    createdAt: String
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(16.dp)
            .padding(bottom = 32.dp)
    ) {
        Text(
            text = categoryName,
            style = MaterialTheme.typography.headlineSmall,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.primary
        )
        
        Spacer(modifier = Modifier.height(8.dp))
        
        val author = authorName ?: "Cidadão Anônimo"
        Text(
            text = "Enviado por: $author",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.secondary
        )
        
        Text(
            text = "Data: ${createdAt.take(10)}",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        
        Spacer(modifier = Modifier.height(16.dp))
        
        if (description.isNotBlank()) {
            Text(
                text = "Descrição:",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold
            )
            Text(
                text = description,
                style = MaterialTheme.typography.bodyLarge
            )
            Spacer(modifier = Modifier.height(16.dp))
        }
        
        if (imageUrls.isNotEmpty()) {
            Text(
                text = "Foto da Ocorrência:",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold
            )
            Spacer(modifier = Modifier.height(8.dp))
            AsyncImage(
                model = imageUrls.first(),
                contentDescription = "Foto da ocorrência",
                modifier = Modifier
                    .fillMaxWidth()
                    .height(200.dp)
                    .padding(vertical = 4.dp),
                contentScale = androidx.compose.ui.layout.ContentScale.Crop
            )
        }
    }
}
