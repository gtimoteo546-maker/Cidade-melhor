package com.cidadeatenta.app.ui.screens.profile

import androidx.compose.animation.core.*
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.cidadeatenta.app.ui.components.FloatingBottomNavigation
import com.cidadeatenta.app.ui.theme.*
import com.cidadeatenta.app.utils.StatusUtils

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProfileScreen(
    viewModel: ProfileViewModel,
    onNavigateToMap: () -> Unit,
    onNavigateToReports: () -> Unit,
    onNavigateToCreateReport: () -> Unit,
    onNavigateToSettings: () -> Unit
) {
    val state by viewModel.state.collectAsState()

    // Pulse animation for verified badge
    val infiniteTransition = rememberInfiniteTransition(label = "profile")
    val pulseAlpha by infiniteTransition.animateFloat(
        initialValue = 0.6f, targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(1200), RepeatMode.Reverse),
        label = "pulse_alpha"
    )

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        "Cidade Atenta",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.ExtraBold,
                        color = Primary
                    )
                },
                navigationIcon = {
                    IconButton(onClick = {}) {
                        Icon(Icons.Default.Menu, null, tint = Primary)
                    }
                },
                actions = {
                    IconButton(onClick = onNavigateToSettings) {
                        Icon(Icons.Default.Settings, null, tint = OnSurfaceVariant)
                    }
                    Box(
                        modifier = Modifier
                            .size(40.dp)
                            .clip(CircleShape)
                            .background(SurfaceContainerHigh),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(Icons.Default.Person, null, tint = Primary, modifier = Modifier.size(22.dp))
                    }
                    Spacer(Modifier.width(12.dp))
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = Color.White.copy(alpha = 0.85f),
                    titleContentColor = Primary
                )
            )
        },
        bottomBar = {
            FloatingBottomNavigation(
                onNavigateToMap = onNavigateToMap,
                onNavigateToReports = onNavigateToReports,
                onNavigateToProfile = {},
                currentRoute = "profile"
            )
        },
        containerColor = Surface
    ) { innerPadding ->
        if (state.isLoading) {
            Box(Modifier.fillMaxSize().padding(innerPadding), contentAlignment = Alignment.Center) {
                CircularProgressIndicator(color = Primary)
            }
            return@Scaffold
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Spacer(Modifier.height(24.dp))

            // === Avatar with verification badge ===
            Box {
                Box(
                    modifier = Modifier
                        .size(112.dp)
                        .rotate(3f)
                        .clip(RoundedCornerShape(28.dp))
                        .background(Brush.linearGradient(listOf(Primary.copy(0.2f), PrimaryContainer.copy(0.2f))))
                        .border(4.dp, Color.White, RoundedCornerShape(28.dp)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(Icons.Default.Person, null, tint = Primary, modifier = Modifier.size(56.dp))
                }

                if (state.verified) {
                    Surface(
                        modifier = Modifier
                            .align(Alignment.BottomEnd)
                            .offset(x = 4.dp, y = 8.dp),
                        shape = RoundedCornerShape(50),
                        color = Tertiary,
                        shadowElevation = 4.dp
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(Icons.Default.Verified, null, tint = Color.White, modifier = Modifier.size(14.dp))
                            Spacer(Modifier.width(4.dp))
                            Text("Verified", style = MaterialTheme.typography.labelSmall, color = Color.White, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }

            Spacer(Modifier.height(16.dp))

            Text(state.name, style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.ExtraBold, color = OnSurface)
            Spacer(Modifier.height(4.dp))
            Text(
                "Morador Verificado desde ${state.memberSince} • v1.0.0",
                style = MaterialTheme.typography.bodySmall,
                color = OnSurfaceVariant
            )

            Spacer(Modifier.height(20.dp))

            // === Stats bar ===
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(24.dp),
                color = SurfaceContainerLow
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(20.dp),
                    horizontalArrangement = Arrangement.SpaceEvenly,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    StatItem(value = state.totalReports.toString(), label = "Reports", color = Primary)
                    Divider(modifier = Modifier.height(36.dp).width(1.dp), color = OutlineVariant.copy(0.4f))
                    StatItem(value = state.resolvedReports.toString(), label = "Resolved", color = Tertiary)
                    Divider(modifier = Modifier.height(36.dp).width(1.dp), color = OutlineVariant.copy(0.4f))
                    StatItem(value = state.impactScore.toString(), label = "Impact", color = Secondary)
                }
            }

            Spacer(Modifier.height(32.dp))

            // === History of Reports ===
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("Histórico de Ocorrências", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                Text(
                    "Ver tudo",
                    style = MaterialTheme.typography.labelMedium,
                    color = Primary,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.clickable(onClick = onNavigateToReports)
                )
            }

            Spacer(Modifier.height(16.dp))

            if (state.recentReports.isEmpty()) {
                // Placeholder cards matching the meu_perfil design
                repeat(3) { idx ->
                    ProfileReportCard(
                        title = listOf("Buraco na Via", "Poste sem Luz", "Lixo Acumulado")[idx],
                        address = listOf("Av. Paulista, 1500", "Rua Oscar Freire", "Parque Ibirapuera")[idx],
                        status = listOf("in_progress", "resolved", "submitted")[idx],
                        date = listOf("24 out 2023", "18 out 2023", "15 out 2023")[idx],
                        protocol = listOf("#8821", "#8754", "#8610")[idx]
                    )
                    Spacer(Modifier.height(16.dp))
                }
            } else {
                state.recentReports.take(5).forEach { report ->
                    ProfileReportCard(
                        title = report.category_name,
                        address = report.address ?: "Localização não disponível",
                        status = report.status,
                        date = report.created_at.take(10),
                        protocol = "#${report.protocol}"
                    )
                    Spacer(Modifier.height(16.dp))
                }
            }

            Spacer(Modifier.height(24.dp))

            // === Quick Actions ===
            Text("Ações Rápidas", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, modifier = Modifier.fillMaxWidth())
            Spacer(Modifier.height(16.dp))

            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                QuickActionCard(
                    icon = Icons.Default.AddAPhoto,
                    label = "Nova Ocorrência",
                    color = Primary,
                    bgColor = Primary.copy(0.06f),
                    modifier = Modifier.weight(1f),
                    onClick = onNavigateToCreateReport
                )
                QuickActionCard(
                    icon = Icons.Default.Email,
                    label = "Notícias",
                    color = OnSurface,
                    bgColor = SurfaceContainerLow,
                    modifier = Modifier.weight(1f),
                    onClick = {}
                )
            }

            Spacer(Modifier.height(24.dp))
        }
    }
}

@Composable
private fun StatItem(value: String, label: String, color: Color) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(value, style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.ExtraBold, color = color)
        Spacer(Modifier.height(2.dp))
        Text(label, style = MaterialTheme.typography.labelSmall, color = OnSurfaceVariant, fontWeight = FontWeight.Bold)
    }
}

@Composable
private fun ProfileReportCard(
    title: String,
    address: String,
    status: String,
    date: String,
    protocol: String
) {
    val statusLabel = StatusUtils.getLabel(status)
    val statusColor = StatusUtils.getColor(status)
    val statusBgMap = mapOf(
        "submitted" to ErrorContainer,
        "received" to SurfaceContainerHigh,
        "in_analysis" to StatusAnaliseBackground,
        "in_progress" to StatusReparoBackground,
        "resolved" to StatusResolvidoBackground
    )
    val statusBg = statusBgMap[status] ?: SurfaceContainerHigh
    val statusText = when (status) {
        "in_progress" -> Primary
        "resolved" -> Tertiary
        "submitted" -> Error
        else -> OnSurfaceVariant
    }

    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(28.dp),
        color = SurfaceContainerLowest,
        shadowElevation = 2.dp
    ) {
        Row(modifier = Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
            // Image placeholder
            Box(
                modifier = Modifier
                    .size(88.dp)
                    .clip(RoundedCornerShape(18.dp))
                    .background(Brush.linearGradient(listOf(Primary.copy(0.15f), PrimaryContainer.copy(0.08f)))),
                contentAlignment = Alignment.Center
            ) {
                Icon(Icons.Default.Image, null, tint = Primary.copy(0.5f), modifier = Modifier.size(32.dp))
            }

            Spacer(Modifier.width(16.dp))

            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.Top
                ) {
                    Text(title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
                    Spacer(Modifier.width(8.dp))
                    Surface(shape = RoundedCornerShape(8.dp), color = statusBg) {
                        Text(
                            statusLabel,
                            style = MaterialTheme.typography.labelSmall,
                            color = statusText,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                        )
                    }
                }
                Text(address, style = MaterialTheme.typography.bodySmall, color = OnSurfaceVariant, maxLines = 1)
                Text(
                    "$date • $protocol",
                    style = MaterialTheme.typography.labelSmall,
                    color = Outline,
                    fontWeight = FontWeight.Medium
                )
            }
        }
    }
}

@Composable
private fun QuickActionCard(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    label: String,
    color: Color,
    bgColor: Color,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Surface(
        modifier = modifier.clickable(onClick = onClick),
        shape = RoundedCornerShape(24.dp),
        color = bgColor,
        border = BorderStroke(1.dp, color.copy(0.1f))
    ) {
        Column(
            modifier = Modifier.padding(20.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .background(color),
                contentAlignment = Alignment.Center
            ) {
                Icon(icon, null, tint = Color.White, modifier = Modifier.size(24.dp))
            }
            Text(label, style = MaterialTheme.typography.labelLarge, color = color, fontWeight = FontWeight.Bold)
        }
    }
}
