package com.cidadeatenta.app.ui.screens.auth

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.*
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.focus.FocusDirection
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.cidadeatenta.app.ui.theme.*

@Composable
fun LoginScreen(
    viewModel: LoginViewModel,
    onLoginSuccess: (isAdmin: Boolean) -> Unit
) {
    val uiState by viewModel.uiState.collectAsState()
    val focusManager = LocalFocusManager.current

    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var passwordVisible by remember { mutableStateOf(false) }
    var showRegister by remember { mutableStateOf(false) }
    var name by remember { mutableStateOf("") }

    // Background blob animation
    val infiniteTransition = rememberInfiniteTransition(label = "bg")
    val blobOffset by infiniteTransition.animateFloat(
        initialValue = 0f, targetValue = 20f,
        animationSpec = infiniteRepeatable(
            animation = tween(4000, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ), label = "blob"
    )

    LaunchedEffect(uiState) {
        if (uiState is LoginUiState.Success) {
            onLoginSuccess((uiState as LoginUiState.Success).isAdmin)
            viewModel.resetState()
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Background)
    ) {
        // Background decorative blobs
        Box(
            modifier = Modifier
                .size(300.dp)
                .offset(x = (-60).dp, y = (-60 + blobOffset).dp)
                .background(Primary.copy(alpha = 0.07f), shape = androidx.compose.foundation.shape.CircleShape)
                .blur(80.dp)
        )
        Box(
            modifier = Modifier
                .size(260.dp)
                .align(Alignment.BottomEnd)
                .offset(x = 60.dp, y = (60 - blobOffset).dp)
                .background(SecondaryContainer.copy(alpha = 0.07f), shape = androidx.compose.foundation.shape.CircleShape)
                .blur(80.dp)
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(24.dp)
                .imePadding(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Spacer(Modifier.height(40.dp))

            // === Brand Identity ===
            Box(
                modifier = Modifier
                    .size(72.dp)
                    .rotate(-3f)
                    .shadow(
                        elevation = 16.dp,
                        shape = RoundedCornerShape(20.dp),
                        spotColor = Primary.copy(alpha = 0.3f)
                    )
                    .clip(RoundedCornerShape(20.dp))
                    .background(Brush.linearGradient(listOf(Primary, PrimaryContainer))),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.LocationCity,
                    contentDescription = null,
                    tint = Color.White,
                    modifier = Modifier.size(36.dp)
                )
            }

            Spacer(Modifier.height(20.dp))

            Text(
                text = "Cidade Atenta",
                style = MaterialTheme.typography.headlineLarge,
                color = Primary,
                fontWeight = FontWeight.ExtraBold
            )
            Spacer(Modifier.height(4.dp))
            Text(
                text = "Sua voz ativa na construção de uma cidade melhor para todos.",
                style = MaterialTheme.typography.bodyMedium,
                color = OnSurfaceVariant,
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(horizontal = 32.dp)
            )

            Spacer(Modifier.height(32.dp))

            // === Main Card ===
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .shadow(
                        elevation = 24.dp,
                        shape = RoundedCornerShape(32.dp),
                        ambientColor = OnSurface.copy(alpha = 0.05f),
                        spotColor = OnSurface.copy(alpha = 0.05f)
                    ),
                shape = RoundedCornerShape(32.dp),
                color = SurfaceContainerLowest,
                border = androidx.compose.foundation.BorderStroke(1.dp, OutlineVariant.copy(alpha = 0.15f))
            ) {
                Column(modifier = Modifier.padding(28.dp)) {
                    // Name field (register only)
                    AnimatedVisibility(visible = showRegister) {
                        Column {
                            Text(
                                "Nome",
                                style = MaterialTheme.typography.labelMedium,
                                color = OnSurfaceVariant,
                                modifier = Modifier.padding(start = 4.dp, bottom = 6.dp)
                            )
                            OutlinedTextField(
                                value = name,
                                onValueChange = { name = it },
                                placeholder = { Text("Seu nome completo", color = OnSurfaceVariant.copy(0.6f)) },
                                leadingIcon = { Icon(Icons.Default.Person, null, tint = OnSurfaceVariant) },
                                singleLine = true,
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(16.dp),
                                colors = OutlinedTextFieldDefaults.colors(
                                    unfocusedContainerColor = SurfaceContainerHigh,
                                    focusedContainerColor = SurfaceContainerLowest,
                                    unfocusedBorderColor = Color.Transparent,
                                    focusedBorderColor = Primary.copy(0.3f),
                                    focusedLabelColor = Primary
                                ),
                                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Next),
                                keyboardActions = KeyboardActions(onNext = { focusManager.moveFocus(FocusDirection.Down) })
                            )
                            Spacer(Modifier.height(16.dp))
                        }
                    }

                    // Email
                    Text(
                        "Email",
                        style = MaterialTheme.typography.labelMedium,
                        color = OnSurfaceVariant,
                        modifier = Modifier.padding(start = 4.dp, bottom = 6.dp)
                    )
                    OutlinedTextField(
                        value = email,
                        onValueChange = { email = it },
                        placeholder = { Text("nome@exemplo.com", color = OnSurfaceVariant.copy(0.6f)) },
                        leadingIcon = { Icon(Icons.Default.Email, null, tint = OnSurfaceVariant) },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(16.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            unfocusedContainerColor = SurfaceContainerHigh,
                            focusedContainerColor = SurfaceContainerLowest,
                            unfocusedBorderColor = Color.Transparent,
                            focusedBorderColor = Primary.copy(0.3f)
                        ),
                        keyboardOptions = KeyboardOptions(
                            keyboardType = KeyboardType.Email,
                            imeAction = ImeAction.Next
                        ),
                        keyboardActions = KeyboardActions(onNext = { focusManager.moveFocus(FocusDirection.Down) })
                    )

                    Spacer(Modifier.height(16.dp))

                    // Password
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 4.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("Senha", style = MaterialTheme.typography.labelMedium, color = OnSurfaceVariant)
                        if (!showRegister) {
                            Text(
                                "Esqueceu?",
                                style = MaterialTheme.typography.labelMedium,
                                color = Primary,
                                fontWeight = FontWeight.SemiBold,
                                modifier = Modifier.clickable { }
                            )
                        }
                    }
                    Spacer(Modifier.height(6.dp))
                    OutlinedTextField(
                        value = password,
                        onValueChange = { password = it },
                        placeholder = { Text("••••••••", color = OnSurfaceVariant.copy(0.6f)) },
                        leadingIcon = { Icon(Icons.Default.Lock, null, tint = OnSurfaceVariant) },
                        trailingIcon = {
                            IconButton(onClick = { passwordVisible = !passwordVisible }) {
                                Icon(
                                    imageVector = if (passwordVisible) Icons.Default.Visibility else Icons.Default.VisibilityOff,
                                    contentDescription = null,
                                    tint = OnSurfaceVariant
                                )
                            }
                        },
                        visualTransformation = if (passwordVisible) VisualTransformation.None else PasswordVisualTransformation(),
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(16.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            unfocusedContainerColor = SurfaceContainerHigh,
                            focusedContainerColor = SurfaceContainerLowest,
                            unfocusedBorderColor = Color.Transparent,
                            focusedBorderColor = Primary.copy(0.3f)
                        ),
                        keyboardOptions = KeyboardOptions(
                            keyboardType = KeyboardType.Password,
                            imeAction = ImeAction.Done
                        ),
                        keyboardActions = KeyboardActions(onDone = {
                            focusManager.clearFocus()
                            if (showRegister) viewModel.register(name, email, password)
                            else viewModel.login(email, password)
                        })
                    )

                    Spacer(Modifier.height(8.dp))

                    // Error message
                    AnimatedVisibility(visible = uiState is LoginUiState.Error) {
                        Text(
                            text = (uiState as? LoginUiState.Error)?.message ?: "",
                            color = Error,
                            style = MaterialTheme.typography.bodySmall,
                            modifier = Modifier.padding(start = 4.dp, top = 4.dp)
                        )
                    }

                    Spacer(Modifier.height(20.dp))

                    // Login/Register button
                    val isLoading = uiState is LoginUiState.Loading
                    Button(
                        onClick = {
                            focusManager.clearFocus()
                            if (showRegister) viewModel.register(name, email, password)
                            else viewModel.login(email, password)
                        },
                        enabled = !isLoading,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(56.dp)
                            .background(
                                Brush.linearGradient(listOf(Primary, PrimaryContainer)),
                                RoundedCornerShape(50)
                            ),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Color.Transparent,
                            contentColor = Color.White,
                            disabledContainerColor = Color.Transparent
                        ),
                        shape = RoundedCornerShape(50),
                        contentPadding = PaddingValues(0.dp)
                    ) {
                        if (isLoading) {
                            CircularProgressIndicator(modifier = Modifier.size(22.dp), color = Color.White, strokeWidth = 2.dp)
                        } else {
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.Center) {
                                Text(
                                    if (showRegister) "Criar Conta" else "Entrar",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold
                                )
                                Spacer(Modifier.width(8.dp))
                                Icon(Icons.Default.ArrowForward, null, modifier = Modifier.size(20.dp))
                            }
                        }
                    }

                    Spacer(Modifier.height(24.dp))

                    // Divider
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Divider(modifier = Modifier.weight(1f), color = OutlineVariant.copy(0.4f))
                        Text(
                            "  ou  ",
                            style = MaterialTheme.typography.labelSmall,
                            color = Outline,
                            fontWeight = FontWeight.Bold
                        )
                        Divider(modifier = Modifier.weight(1f), color = OutlineVariant.copy(0.4f))
                    }

                    Spacer(Modifier.height(24.dp))

                    // Continue as guest
                    OutlinedButton(
                        onClick = { onLoginSuccess(false) },
                        modifier = Modifier.fillMaxWidth().height(50.dp),
                        shape = RoundedCornerShape(16.dp),
                        border = androidx.compose.foundation.BorderStroke(1.dp, OutlineVariant.copy(0.3f)),
                        colors = ButtonDefaults.outlinedButtonColors(containerColor = SurfaceContainerLow)
                    ) {
                        Icon(Icons.Default.Person, null, tint = OnSurface, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(8.dp))
                        Text("Continuar como visitante", style = MaterialTheme.typography.labelLarge, color = OnSurface)
                    }
                }
            }

            Spacer(Modifier.height(24.dp))

            // Toggle register/login
            Row(horizontalArrangement = Arrangement.Center, verticalAlignment = Alignment.CenterVertically) {
                Text(
                    if (showRegister) "Já tem uma conta?" else "Novo por aqui?",
                    style = MaterialTheme.typography.bodySmall,
                    color = OnSurfaceVariant
                )
                Spacer(Modifier.width(4.dp))
                Text(
                    if (showRegister) "Entrar" else "Criar conta",
                    style = MaterialTheme.typography.labelMedium,
                    color = Primary,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.clickable { showRegister = !showRegister; viewModel.resetState() }
                )
            }

            Spacer(Modifier.height(16.dp))

            // Footer links
            Row(horizontalArrangement = Arrangement.Center, verticalAlignment = Alignment.CenterVertically) {
                Text("Termos de Uso", style = MaterialTheme.typography.labelSmall, color = Outline, modifier = Modifier.clickable { })
                Spacer(Modifier.width(8.dp))
                Box(modifier = Modifier.size(4.dp).clip(androidx.compose.foundation.shape.CircleShape).background(OutlineVariant))
                Spacer(Modifier.width(8.dp))
                Text("Privacidade", style = MaterialTheme.typography.labelSmall, color = Outline, modifier = Modifier.clickable { })
            }

            Spacer(Modifier.height(32.dp))

            // Platform status badge
            Surface(
                shape = RoundedCornerShape(50),
                color = SurfaceContainerLowest,
                border = androidx.compose.foundation.BorderStroke(1.dp, OutlineVariant.copy(0.3f)),
                shadowElevation = 4.dp
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    // Pulse dot
                    val pulseAnim by rememberInfiniteTransition(label = "pulse").animateFloat(
                        initialValue = 0.5f, targetValue = 1f,
                        animationSpec = infiniteRepeatable(tween(900), RepeatMode.Reverse),
                        label = "pulse_alpha"
                    )
                    Box(
                        modifier = Modifier
                            .size(8.dp)
                            .clip(androidx.compose.foundation.shape.CircleShape)
                            .background(Tertiary.copy(alpha = pulseAnim))
                    )
                    Spacer(Modifier.width(8.dp))
                    Text(
                        "Portal Cidade Atenta — Sistema Operacional",
                        style = MaterialTheme.typography.labelSmall,
                        color = OnSurfaceVariant,
                        fontSize = 10.sp
                    )
                }
            }

            Spacer(Modifier.height(24.dp))
        }
    }
}
