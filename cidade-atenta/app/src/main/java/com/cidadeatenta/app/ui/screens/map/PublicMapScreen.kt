package com.cidadeatenta.app.ui.screens.map

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.List
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.zIndex
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.GridView
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.ui.graphics.vector.ImageVector
import com.cidadeatenta.app.ui.components.FloatingBottomNavigation
import com.cidadeatenta.app.ui.components.GlassmorphicSurface
import com.cidadeatenta.app.ui.components.PremiumButton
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
    onNavigateToCreate: () -> Unit,
    onNavigateToMyReports: () -> Unit,
    onNavigateToAdmin: () -> Unit
) {
    val uiState by viewModel.uiState.collectAsState()

    val cameraPositionState = rememberCameraPositionState {
        position = CameraPosition.fromLatLngZoom(LatLng(-23.5505, -46.6333), 12f)
    }

    var selectedReport by remember { mutableStateOf<com.cidadeatenta.app.data.model.PublicMapReport?>(null) }
    val sheetState = rememberModalBottomSheetState()
    var showSheet by remember { mutableStateOf(false) }

    Scaffold { padding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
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
                        uiSettings = MapUiSettings(zoomControlsEnabled = false)
                    ) {
                        reports.forEach { report ->
                            val position = LatLng(report.latitude, report.longitude)
                            Marker(
                                state = MarkerState(position = position),
                                title = report.category_name,
                                snippet = "Clique para mais detalhes",
                                icon = com.google.android.gms.maps.model.BitmapDescriptorFactory.defaultMarker(com.google.android.gms.maps.model.BitmapDescriptorFactory.HUE_RED),
                                onClick = {
                                    selectedReport = report
                                    showSheet = true
                                    true
                                }
                            )
                        }
                    }

                    // Logo Flutuante (Editorial)
                    Text(
                        text = "Cidade\nAtenta",
                        style = MaterialTheme.typography.displayLarge.copy(
                            fontSize = 40.sp,
                            lineHeight = 44.sp
                        ),
                        color = MaterialTheme.colorScheme.primary.copy(alpha = 0.8f),
                        modifier = Modifier
                            .padding(top = 48.dp, start = 24.dp)
                            .align(Alignment.TopStart)
                    )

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

                    // Barra Flutuante de Navegação (Screenshot 5)
                    Box(
                        modifier = Modifier
                            .align(Alignment.BottomCenter)
                    ) {
                        FloatingBottomNavigation(
                            onNavigateToHome = {},
                            onNavigateToReports = onNavigateToMyReports,
                            onNavigateToCreate = onNavigateToCreate,
                            onNavigateToAdmin = onNavigateToAdmin,
                            onNavigateToProfile = {},
                            currentRoute = "home"
                        )
                    }

                    // Card de Detalhe Selecionado (Screenshot 5)
                    if (selectedReport != null && showSheet) {
                        Box(
                            modifier = Modifier
                                .align(Alignment.BottomCenter)
                                .padding(bottom = 110.dp, start = 16.dp, end = 16.dp)
                        ) {
                            IncidentOverlayCard(
                                report = selectedReport!!,
                                onDismiss = { showSheet = false }
                            )
                        }
                    }
 }
                }
            }
        }
    }
}

// NavigationItem e IncidentOverlayCard movidos ou mantidos localmente se necessário

@Composable
fun IncidentOverlayCard(
    report: com.cidadeatenta.app.data.model.PublicMapReport,
    onDismiss: () -> Unit
) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .shadow(12.dp, RoundedCornerShape(32.dp)),
        shape = RoundedCornerShape(32.dp),
        color = Color.White
    ) {
        Column(modifier = Modifier.padding(24.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(48.dp)
                            .background(Color(0xFFFFEAEA), RoundedCornerShape(12.dp)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            Icons.Default.Warning,
                            contentDescription = null,
                            tint = Color(0xFFFF5252),
                            modifier = Modifier.size(24.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Column {
                        Text(
                            "INCIDENTE #${report.id.takeLast(3)}",
                            style = MaterialTheme.typography.labelSmall,
                            color = com.cidadeatenta.app.ui.theme.SecondaryColor
                        )
                        Text(
                            report.category_name,
                            style = MaterialTheme.typography.titleLarge
                        )
                    }
                }
                
                Surface(
                    color = com.cidadeatenta.app.ui.theme.StatusPendenteBackground,
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Text(
                        "PENDENTE",
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                        style = MaterialTheme.typography.labelSmall,
                        color = com.cidadeatenta.app.ui.theme.StatusPendenteText
                    )
                }
            }
            
            Spacer(modifier = Modifier.height(20.dp))
            
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    Icons.Default.LocationOn,
                    contentDescription = null,
                    tint = com.cidadeatenta.app.ui.theme.PrimaryColor,
                    modifier = Modifier.size(20.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    "Endereço Simulado", // PublicMapReport não tem address no modelo atual, vou usar um placeholder ou simular
                    style = MaterialTheme.typography.bodyLarge.copy(color = Color.Black)
                )
            }
            
            Spacer(modifier = Modifier.height(16.dp))
            
            Row(modifier = Modifier.fillMaxWidth()) {
                InfoBlock(label = "REPORTADO EM", value = "Hoje, 09:42", modifier = Modifier.weight(1f))
                InfoBlock(label = "IMPACTO", value = "Alto Tráfego", valueColor = Color(0xFFFF5252), modifier = Modifier.weight(1f))
            }
            
            Spacer(modifier = Modifier.height(24.dp))
            
            Button(
                onClick = { /* Navegar para detalhes */ },
                modifier = Modifier.fillMaxWidth().height(56.dp),
                shape = RoundedCornerShape(16.dp),
                colors = ButtonDefaults.buttonColors(containerColor = com.cidadeatenta.app.ui.theme.PrimaryColor)
            ) {
                Text("Visualizar Detalhes", style = MaterialTheme.typography.titleMedium, color = Color.White)
            }
        }
    }
}

@Composable
fun InfoBlock(label: String, value: String, valueColor: Color = Color.Black, modifier: Modifier = Modifier) {
    Column(modifier = modifier) {
        Text(label, style = MaterialTheme.typography.labelSmall, color = com.cidadeatenta.app.ui.theme.SecondaryColor)
        Text(value, style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.Bold), color = valueColor)
    }
}
