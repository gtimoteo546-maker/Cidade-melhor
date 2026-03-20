package com.cidadeatenta.app.ui.screens.report.create

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.Image
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.cidadeatenta.app.ui.components.CidaButton
import com.cidadeatenta.app.ui.components.CidaTextField

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CreateReportScreen(
    viewModel: CreateReportViewModel,
    onNavigateBack: () -> Unit,
    onReportSuccess: (String) -> Unit
) {
    val categories by viewModel.categories.collectAsState()
    val uiState by viewModel.uiState.collectAsState()

    var selectedCategoryId by remember { mutableStateOf("") }
    var description by remember { mutableStateOf("") }
    var isAnonymous by remember { mutableStateOf(false) }
    var hasMockImage by remember { mutableStateOf(false) }

    LaunchedEffect(uiState) {
        if (uiState is CreateReportState.Success) {
            onReportSuccess((uiState as CreateReportState.Success).report.protocol)
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Nova Ocorrência", fontWeight = FontWeight.Bold) },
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
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            
            // Image Attachment Section (Mock)
            Text("Evidência (Foto)", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                MockImageButton(
                    icon = Icons.Default.CameraAlt,
                    text = "Tirar Foto",
                    onClick = { hasMockImage = true },
                    selected = hasMockImage
                )
                MockImageButton(
                    icon = Icons.Default.Image,
                    text = "Galeria",
                    onClick = { hasMockImage = true },
                    selected = hasMockImage
                )
            }
            if (hasMockImage) {
                Text(
                    text = "Imagem adicionada com sucesso!",
                    color = MaterialTheme.colorScheme.tertiary,
                    style = MaterialTheme.typography.bodyMedium
                )
            }

            Divider()

            // Location Section (Mock)
            Text("Localização", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Default.LocationOn, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                Spacer(modifier = Modifier.width(8.dp))
                Column {
                    Text("Rua automática do GPS, 123", fontWeight = FontWeight.Medium)
                    Text("Ponto ajustado pelo GPS de alta precisão", style = MaterialTheme.typography.bodySmall, color = Color.Gray)
                }
            }

            Divider()

            // Details Section
            Text("Detalhes", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
            
            // Category Dropdown Mock (Using Buttons for simplicity in MVP)
            Text("Categoria do Problema:")
            var expandedCategory by remember { mutableStateOf(false) }
            
            ExposedDropdownMenuBox(
                expanded = expandedCategory,
                onExpandedChange = { expandedCategory = !expandedCategory }
            ) {
                OutlinedTextField(
                    value = categories.find { it.id == selectedCategoryId }?.name ?: "Selecione...",
                    onValueChange = {},
                    readOnly = true,
                    trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expandedCategory) },
                    modifier = Modifier.menuAnchor().fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp)
                )
                ExposedDropdownMenu(
                    expanded = expandedCategory,
                    onDismissRequest = { expandedCategory = false }
                ) {
                    categories.forEach { category ->
                        DropdownMenuItem(
                            text = { Text(category.name) },
                            onClick = {
                                selectedCategoryId = category.id
                                expandedCategory = false
                            }
                        )
                    }
                }
            }

            CidaTextField(
                value = description,
                onValueChange = { description = it },
                label = "Descrição (opcional)",
                placeholder = "Detalhe o problema...",
                singleLine = false,
                minLines = 3
            )

            Row(verticalAlignment = Alignment.CenterVertically) {
                Checkbox(checked = isAnonymous, onCheckedChange = { isAnonymous = it })
                Text("Denúncia Anônima")
            }

            Spacer(modifier = Modifier.weight(1f))

            if (uiState is CreateReportState.Error) {
                Text(
                    text = (uiState as CreateReportState.Error).message,
                    color = MaterialTheme.colorScheme.error,
                    modifier = Modifier.padding(bottom = 8.dp)
                )
            }

            CidaButton(
                text = if (uiState is CreateReportState.Loading) "Enviando..." else "Enviar Ocorrência",
                onClick = {
                    viewModel.submitReport(selectedCategoryId, description, isAnonymous, hasMockImage)
                },
                enabled = uiState !is CreateReportState.Loading
            )
        }
    }
}

@Composable
fun RowScope.MockImageButton(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    text: String,
    onClick: () -> Unit,
    selected: Boolean
) {
    val bgColor = if (selected) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceVariant
    val contentColor = if (selected) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onSurfaceVariant
    
    Box(
        modifier = Modifier
            .weight(1f)
            .height(80.dp)
            .clip(RoundedCornerShape(8.dp))
            .background(bgColor)
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Icon(icon, contentDescription = null, tint = contentColor)
            Spacer(modifier = Modifier.height(4.dp))
            Text(text, color = contentColor, style = MaterialTheme.typography.labelMedium)
        }
    }
}
