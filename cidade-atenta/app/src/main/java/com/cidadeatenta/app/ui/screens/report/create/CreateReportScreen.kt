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
import androidx.compose.ui.platform.LocalContext
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.result.PickVisualMediaRequest
import androidx.core.content.FileProvider
import com.google.android.gms.maps.model.CameraPosition
import com.google.android.gms.maps.model.LatLng
import com.google.maps.android.compose.GoogleMap
import com.google.maps.android.compose.Marker
import com.google.maps.android.compose.MarkerState
import com.google.maps.android.compose.rememberCameraPositionState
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
    var selectedImageUri by remember { mutableStateOf<android.net.Uri?>(null) }
    val context = LocalContext.current

    var locationSelectionMode by remember { mutableStateOf("CURRENT") }
    var selectedLocation by remember { mutableStateOf(LatLng(-23.550520, -46.633308)) }

    var cameraUri by remember { mutableStateOf<android.net.Uri?>(null) }
    
    val cameraLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.TakePicture(),
        onResult = { success -> 
            if (success && cameraUri != null) {
                selectedImageUri = cameraUri
                com.cidadeatenta.app.data.api.MockCidadeAtentaApi.lastMockImageUri = cameraUri.toString()
            }
        }
    )

    val locationPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestMultiplePermissions()
    ) { permissions ->
        if (permissions[android.Manifest.permission.ACCESS_FINE_LOCATION] == true) {
            viewModel.fetchCurrentLocation(context) { latLng ->
                selectedLocation = latLng
            }
        }
    }

    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { isGranted ->
        if (isGranted && cameraUri != null) {
            cameraLauncher.launch(cameraUri!!)
        } else {
            // Mostrar erro de permissão (opcional)
        }
    }

    fun createCameraUri(): android.net.Uri {
        val file = java.io.File(context.cacheDir, "camera_photo_${System.currentTimeMillis()}.jpg")
        return FileProvider.getUriForFile(context, "com.cidadeatenta.app.fileprovider", file)
    }

    val photoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia(),
        onResult = { uri -> 
            selectedImageUri = uri 
            if (uri != null) {
                com.cidadeatenta.app.data.api.MockCidadeAtentaApi.lastMockImageUri = uri.toString()
            }
        }
    )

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
                    onClick = { 
                        val uri = createCameraUri()
                        cameraUri = uri
                        
                        // Check for Camera Permission
                        val permission = android.Manifest.permission.CAMERA
                        val isPermissionGranted = context.checkSelfPermission(permission) == android.content.pm.PackageManager.PERMISSION_GRANTED
                        
                        if (isPermissionGranted) {
                            cameraLauncher.launch(uri)
                        } else {
                            permissionLauncher.launch(permission)
                        }
                    },
                    selected = selectedImageUri != null && selectedImageUri == cameraUri
                )
                MockImageButton(
                    icon = Icons.Default.Image,
                    text = "Galeria",
                    onClick = { 
                        photoPickerLauncher.launch(
                            PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                        ) 
                    },
                    selected = selectedImageUri != null
                )
            }
            if (selectedImageUri != null) {
                Text(
                    text = "Imagem selecionada com sucesso!",
                    color = MaterialTheme.colorScheme.tertiary,
                    style = MaterialTheme.typography.bodyMedium
                )
            }

            Divider()

            // Location Section
            Text("Localização", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
            
            Row(modifier = Modifier.fillMaxWidth()) {
                FilterChip(
                    selected = locationSelectionMode == "CURRENT",
                    onClick = { 
                        locationSelectionMode = "CURRENT"
                        locationPermissionLauncher.launch(
                            arrayOf(
                                android.Manifest.permission.ACCESS_FINE_LOCATION,
                                android.Manifest.permission.ACCESS_COARSE_LOCATION
                            )
                        )
                    },
                    label = { Text("Local Atual (GPS)") },
                    modifier = Modifier.weight(1f).padding(end = 4.dp)
                )
                FilterChip(
                    selected = locationSelectionMode == "MAP",
                    onClick = { locationSelectionMode = "MAP" },
                    label = { Text("Pino no Mapa") },
                    modifier = Modifier.weight(1f).padding(start = 4.dp)
                )
            }
            
            if (locationSelectionMode == "MAP") {
                val cameraPositionState = rememberCameraPositionState {
                    position = CameraPosition.fromLatLngZoom(selectedLocation, 15f)
                }
                Box(modifier = Modifier.fillMaxWidth().height(200.dp).clip(RoundedCornerShape(8.dp))) {
                    GoogleMap(
                        modifier = Modifier.fillMaxSize(),
                        cameraPositionState = cameraPositionState,
                        onMapClick = { latLng -> selectedLocation = latLng }
                    ) {
                        Marker(state = MarkerState(position = selectedLocation))
                    }
                }
                Text("Toque no mapa para alterar a localização.", style = MaterialTheme.typography.bodySmall, color = Color.Gray)
            } else {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.LocationOn, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                    Spacer(modifier = Modifier.width(8.dp))
                    Column {
                        Text("Sua localização será coletada (Simulação)", fontWeight = FontWeight.Medium)
                        Text("Ponto ajustado pelo GPS de alta precisão", style = MaterialTheme.typography.bodySmall, color = Color.Gray)
                    }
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
                    viewModel.submitReport(
                        categoryId = selectedCategoryId, 
                        description = description, 
                        anonymous = isAnonymous, 
                        latitude = selectedLocation.latitude,
                        longitude = selectedLocation.longitude,
                        imageUri = selectedImageUri,
                        context = context
                    )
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
