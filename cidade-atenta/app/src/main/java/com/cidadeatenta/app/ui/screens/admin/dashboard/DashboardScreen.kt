package com.cidadeatenta.app.ui.screens.admin.dashboard

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Analytics
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.zIndex
import com.cidadeatenta.app.ui.components.*
import com.cidadeatenta.app.ui.screens.report.list.StatusBadge
import com.cidadeatenta.app.ui.theme.PrimaryColor
import com.cidadeatenta.app.ui.theme.SecondaryColor
import com.cidadeatenta.app.ui.theme.BackgroundColor
import androidx.compose.ui.draw.shadow

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DashboardScreen(
    viewModel: DashboardViewModel,
    onNavigateBack: () -> Unit,
    onNavigateToHome: () -> Unit,
    onNavigateToReports: () -> Unit,
    onNavigateToCreate: () -> Unit,
    onNavigateToProfile: () -> Unit
) {
    val uiState by viewModel.uiState.collectAsState()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { 
                    Column {
                        Text("Painel Admin", style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold), color = PrimaryColor)
                        Text("Gestão de Ocorrências", style = MaterialTheme.typography.labelSmall, color = SecondaryColor)
                    }
                },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Voltar", tint = PrimaryColor)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = BackgroundColor)
            )
        },
        bottomBar = {
            FloatingBottomNavigation(
                onNavigateToHome = onNavigateToHome,
                onNavigateToReports = onNavigateToReports,
                onNavigateToCreate = onNavigateToCreate,
                onNavigateToAdmin = {},
                onNavigateToProfile = onNavigateToProfile,
                currentRoute = "admin"
            )
        }
    ) { padding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .background(BackgroundColor)
        ) {
            when (val state = uiState) {
                is DashboardState.Loading -> {
                    CircularProgressIndicator(modifier = Modifier.align(Alignment.Center))
                }
                is DashboardState.Error -> {
                    Text(
                        text = state.message,
                        color = MaterialTheme.colorScheme.error,
                        modifier = Modifier.align(Alignment.Center)
                    )
                }
                is DashboardState.Success -> {
                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(bottom = 100.dp, start = 24.dp, end = 24.dp, top = 16.dp),
                        verticalArrangement = Arrangement.spacedBy(24.dp)
                    ) {
                        // Métricas
                        item {
                            Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                                Text("Visão Geral", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = PrimaryColor)
                                
                                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                                    AdminMetricCard(
                                        label = "Pendentes",
                                        value = state.totalPending.toString(),
                                        color = Color(0xFFFACC15), // Yellow
                                        modifier = Modifier.weight(1f)
                                    )
                                    AdminMetricCard(
                                        label = "Em Análise",
                                        value = (state.total - state.totalPending - state.totalResolved).toString(),
                                        color = Color(0xFF60A5FA), // Blue
                                        modifier = Modifier.weight(1f)
                                    )
                                }
                                
                                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                                    AdminMetricCard(
                                        label = "Resolvidos",
                                        value = state.totalResolved.toString(),
                                        color = Color(0xFF4ADE80), // Green
                                        modifier = Modifier.weight(1f)
                                    )
                                    AdminMetricCard(
                                        label = "Total",
                                        value = state.total.toString(),
                                        color = PrimaryColor,
                                        modifier = Modifier.weight(1f)
                                    )
                                }
                            }
                        }

                        // Lista de Ocorrências Recentes
                        item {
                            Text("Ocorrências Recentes", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = PrimaryColor)
                        }

                        // Aqui poderíamos listar as ocorrências filtradas para o admin
                        // Por simplicidade visual, usaremos a estrutura de cards já definida
                        items(5) { index ->
                            // Placeholder de ocorrência para admin
                            Surface(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 4.dp)
                                    .shadow(2.dp, RoundedCornerShape(24.dp)),
                                color = Color.White,
                                shape = RoundedCornerShape(24.dp)
                            ) {
                                Row(
                                    modifier = Modifier.padding(16.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(60.dp)
                                            .clip(RoundedCornerShape(16.dp))
                                            .background(Color.LightGray.copy(alpha = 0.3f)),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(Icons.Default.Analytics, contentDescription = null, tint = PrimaryColor)
                                    }
                                    
                                    Spacer(modifier = Modifier.width(16.dp))
                                    
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text("Ocorrência #${1000 + index}", fontWeight = FontWeight.Bold, color = PrimaryColor)
                                        Text("Rua das Flores, 123", style = MaterialTheme.typography.labelSmall, color = SecondaryColor)
                                    }
                                    
                                    com.cidadeatenta.app.ui.screens.report.list.StatusBadgeItem(
                                        status = if (index % 2 == 0) "PENDENTE" else "RESOLVIDO",
                                        color = if (index % 2 == 0) Color(0xFFFACC15) else Color(0xFF4ADE80)
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun AdminMetricCard(
    label: String,
    value: String,
    color: Color,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier.height(100.dp),
        shape = RoundedCornerShape(24.dp),
        color = color.copy(alpha = 0.1f),
        border = androidx.compose.foundation.BorderStroke(1.dp, color.copy(alpha = 0.2f))
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.Center
        ) {
            Text(text = value, style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Black, color = color)
            Text(text = label, style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold, color = color)
        }
    }
}
