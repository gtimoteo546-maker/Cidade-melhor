package com.cidadeatenta.app.ui.screens.report.detail

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.material.icons.filled.AddAPhoto
import androidx.compose.ui.platform.LocalContext
import androidx.core.content.FileProvider
import coil.compose.AsyncImage
import com.cidadeatenta.app.ui.screens.report.list.StatusBadge
import com.cidadeatenta.app.data.model.ReportStatus
import java.io.File

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ReportDetailScreen(
    id: String,
    viewModel: ReportDetailViewModel,
    onNavigateBack: () -> Unit
) {
    LaunchedEffect(id) {
        viewModel.loadReport(id)
    }

    val uiState by viewModel.uiState.collectAsState()
    val context = LocalContext.current
    val scrollState = rememberScrollState()

    var cameraUri by androidx.compose.runtime.remember { androidx.compose.runtime.mutableStateOf<android.net.Uri?>(null) }
    
    val cameraLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.TakePicture(),
        onResult = { success -> 
            if (success && cameraUri != null) {
                viewModel.addResolutionImage(id, cameraUri!!, context)
            }
        }
    )

    fun createCameraUri(): android.net.Uri {
        val file = File(context.cacheDir, "res_photo_${System.currentTimeMillis()}.jpg")
        return FileProvider.getUriForFile(context, "com.cidadeatenta.app.fileprovider", file)
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Detalhes da Ocorrência", fontWeight = FontWeight.Bold) },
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
        Box(modifier = Modifier.fillMaxSize().padding(padding)) {
            when (val state = uiState) {
                is ReportDetailState.Loading -> {
                    CircularProgressIndicator(modifier = Modifier.align(Alignment.Center))
                }
                is ReportDetailState.Error -> {
                    Text(
                        text = state.message,
                        color = MaterialTheme.colorScheme.error,
                        modifier = Modifier.align(Alignment.Center)
                    )
                }
                is ReportDetailState.Success -> {
                    val report = state.report
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .verticalScroll(rememberScrollState())
                    ) {
                        if (report.image_urls.isNotEmpty()) {
                            AsyncImage(
                                model = report.image_urls.first(),
                                contentDescription = "Foto da ocorrência",
                                contentScale = ContentScale.Crop,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(250.dp)
                            )
                        } else {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(250.dp)
                                    .background(Color.LightGray),
                                contentAlignment = Alignment.Center
                            ) {
                                Text("Sem imagem vinculada")
                            }
                        }

                        Column(modifier = Modifier.padding(16.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = report.category_name,
                                    style = MaterialTheme.typography.headlineSmall,
                                    fontWeight = FontWeight.Bold
                                )
                                StatusBadge(status = report.status)
                            }

                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                text = "Protocolo: ${report.protocol}",
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.primary,
                                fontWeight = FontWeight.SemiBold
                            )

                            Spacer(modifier = Modifier.height(16.dp))
                            Text("Descrição", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                            Text(
                                text = report.description.ifBlank { "Nenhuma descrição informada." },
                                style = MaterialTheme.typography.bodyLarge,
                                modifier = Modifier.padding(top = 4.dp)
                            )

                            Spacer(modifier = Modifier.height(16.dp))
                            Text("Endereço", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                            Text(
                                text = report.address ?: "Localização via GPS",
                                style = MaterialTheme.typography.bodyLarge,
                                modifier = Modifier.padding(top = 4.dp)
                            )
                            Text(
                                text = "Lat: ${report.latitude}, Lng: ${report.longitude}",
                                style = MaterialTheme.typography.bodySmall,
                                color = Color.Gray
                            )

                            Spacer(modifier = Modifier.height(24.dp))
                            Divider()
                            Spacer(modifier = Modifier.height(16.dp))

                            if (report.resolution_image_urls.isNotEmpty()) {
                                Text("Foto da Resolução", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                                Spacer(modifier = Modifier.height(8.dp))
                                AsyncImage(
                                    model = report.resolution_image_urls.first(),
                                    contentDescription = "Foto da resolução",
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(200.dp)
                                        .clip(RoundedCornerShape(12.dp))
                                )
                                Spacer(modifier = Modifier.height(16.dp))
                            }

                            Text("Histórico da Solicitação", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                            Spacer(modifier = Modifier.height(16.dp))

                            report.status_history.forEach { history ->
                                Row(
                                    modifier = Modifier.fillMaxWidth().padding(bottom = 16.dp),
                                    verticalAlignment = Alignment.Top
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(12.dp)
                                            .clip(CircleShape)
                                            .background(MaterialTheme.colorScheme.primary)
                                            .align(Alignment.CenterVertically)
                                    )
                                    Spacer(modifier = Modifier.width(16.dp))
                                    Column {
                                        Text(text = history.label, fontWeight = FontWeight.Bold)
                                        history.note?.let {
                                            Text(text = it, style = MaterialTheme.typography.bodyMedium, color = Color.DarkGray)
                                        }
                                        Text(
                                            text = history.changed_at,
                                            style = MaterialTheme.typography.labelSmall,
                                            color = Color.Gray
                                        )
                                    }
                                }
                            }

                            // --- Operator Actions (MVP Admin Flow) ---
                            Spacer(modifier = Modifier.height(24.dp))
                            Divider()
                            Spacer(modifier = Modifier.height(16.dp))
                            
                            Text("Ações de Operador (Gestão)", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.secondary)
                            Spacer(modifier = Modifier.height(12.dp))
                            
                            val status = report.status
                            if (status == com.cidadeatenta.app.data.model.ReportStatus.SUBMITTED) {
                                Button(
                                    onClick = { viewModel.updateStatus(report.id, com.cidadeatenta.app.data.model.ReportStatus.RECEIVED, "Ocorrência recebida pela central.") },
                                    modifier = Modifier.fillMaxWidth(),
                                    shape = RoundedCornerShape(12.dp)
                                ) {
                                    Text("Confirmar Recebimento")
                                }
                            }
                            
                            if (status == com.cidadeatenta.app.data.model.ReportStatus.RECEIVED) {
                                Button(
                                    onClick = { viewModel.updateStatus(report.id, com.cidadeatenta.app.data.model.ReportStatus.IN_ANALYSIS, "Iniciada análise técnica da viabilidade.") },
                                    modifier = Modifier.fillMaxWidth(),
                                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFFF9800)),
                                    shape = RoundedCornerShape(12.dp)
                                ) {
                                    Text("Iniciar Análise Técnica")
                                }
                            }

                            if (status == com.cidadeatenta.app.data.model.ReportStatus.IN_ANALYSIS) {
                                Button(
                                    onClick = { viewModel.updateStatus(report.id, com.cidadeatenta.app.data.model.ReportStatus.IN_PROGRESS, "Equipe técnica designada para o local.") },
                                    modifier = Modifier.fillMaxWidth(),
                                    shape = RoundedCornerShape(12.dp)
                                ) {
                                    Text("Iniciar Reparo / Ação")
                                }
                            }

                            if (status == com.cidadeatenta.app.data.model.ReportStatus.IN_PROGRESS) {
                                Button(
                                    onClick = { viewModel.updateStatus(report.id, com.cidadeatenta.app.data.model.ReportStatus.RESOLVED, "Ocorrência resolvida e concluída.") },
                                    modifier = Modifier.fillMaxWidth(),
                                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.tertiary),
                                    shape = RoundedCornerShape(12.dp)
                                ) {
                                    Text("Concluir e Resolver")
                                }
                            }

                            if (status == com.cidadeatenta.app.data.model.ReportStatus.IN_PROGRESS || status == com.cidadeatenta.app.data.model.ReportStatus.RESOLVED) {
                                OutlinedButton(
                                    onClick = { 
                                        val uri = createCameraUri()
                                        cameraUri = uri
                                        cameraLauncher.launch(uri)
                                    },
                                    modifier = Modifier.fillMaxWidth().padding(top = 8.dp),
                                    colors = ButtonDefaults.outlinedButtonColors(contentColor = MaterialTheme.colorScheme.secondary)
                                ) {
                                    Icon(Icons.Default.AddAPhoto, contentDescription = null)
                                    Spacer(Modifier.width(8.dp))
                                    Text("Anexar Foto de Resolução")
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
