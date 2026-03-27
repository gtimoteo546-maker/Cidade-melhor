package com.cidadeatenta.app.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.cidadeatenta.app.ui.theme.*

// =========================================================
// PremiumButton — gradient full-width rounded pill
// =========================================================
@Composable
fun PremiumButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    containerColor: Color? = null,
    icon: ImageVector? = null
) {
    val gradient = Brush.linearGradient(colors = listOf(Primary, PrimaryContainer))

    Button(
        onClick = onClick,
        enabled = enabled,
        modifier = modifier
            .fillMaxWidth()
            .height(56.dp)
            .then(
                if (enabled && containerColor == null)
                    Modifier.background(gradient, RoundedCornerShape(50))
                else Modifier
            ),
        colors = ButtonDefaults.buttonColors(
            containerColor = containerColor ?: if (enabled) Color.Transparent else OnSurfaceVariant.copy(alpha = 0.2f),
            contentColor = Color.White,
            disabledContainerColor = SurfaceContainerHigh,
            disabledContentColor = OnSurfaceVariant
        ),
        shape = RoundedCornerShape(50),
        contentPadding = PaddingValues(horizontal = 24.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.Center) {
            if (icon != null) {
                Icon(icon, contentDescription = null, modifier = Modifier.size(20.dp))
                Spacer(modifier = Modifier.width(8.dp))
            }
            Text(text = text, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
        }
    }
}

// =========================================================
// PremiumCard — Tonal Layering card (surface_container_lowest)
// =========================================================
@Composable
fun PremiumCard(
    modifier: Modifier = Modifier,
    onClick: (() -> Unit)? = null,
    containerColor: Color = SurfaceContainerLowest,
    content: @Composable ColumnScope.() -> Unit
) {
    Surface(
        onClick = onClick ?: {},
        enabled = onClick != null,
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(28.dp),
        color = containerColor,
        shadowElevation = 2.dp,
        tonalElevation = 0.dp
    ) {
        Column(modifier = Modifier.padding(24.dp), content = content)
    }
}

// =========================================================
// PremiumTextField — No-line style, surface_container_high bg
// =========================================================
@Composable
fun PremiumTextField(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    modifier: Modifier = Modifier,
    singleLine: Boolean = true,
    minLines: Int = 1,
    placeholder: String? = null,
    leadingIcon: ImageVector? = null
) {
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        label = { Text(label, style = MaterialTheme.typography.labelLarge) },
        placeholder = placeholder?.let { { Text(it, color = OnSurfaceVariant.copy(alpha = 0.6f)) } },
        leadingIcon = leadingIcon?.let { { Icon(it, contentDescription = null, tint = OnSurfaceVariant) } },
        singleLine = singleLine,
        minLines = minLines,
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = OutlinedTextFieldDefaults.colors(
            unfocusedContainerColor = SurfaceContainerHigh,
            focusedContainerColor = SurfaceContainerLowest,
            unfocusedBorderColor = Color.Transparent,
            focusedBorderColor = Primary.copy(alpha = 0.3f),
            unfocusedLabelColor = OnSurfaceVariant,
            focusedLabelColor = Primary,
            cursorColor = Primary
        )
    )
}

// =========================================================
// GlassmorphicSurface — frosted glass card
// =========================================================
@Composable
fun GlassmorphicSurface(
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit
) {
    Surface(
        color = Color.White.copy(alpha = 0.75f),
        shape = RoundedCornerShape(24.dp),
        modifier = modifier.shadow(
            elevation = 12.dp,
            shape = RoundedCornerShape(24.dp),
            ambientColor = OnSurface.copy(alpha = 0.06f),
            spotColor = OnSurface.copy(alpha = 0.06f)
        ),
        border = androidx.compose.foundation.BorderStroke(1.dp, Color.White.copy(alpha = 0.3f))
    ) { content() }
}

// =========================================================
// NavigationItem — glassmorphic nav item
// =========================================================
@Composable
private fun NavItem(
    icon: ImageVector,
    label: String,
    isActive: Boolean,
    onClick: () -> Unit
) {
    val bgColor by animateColorAsState(
        targetValue = if (isActive) Primary.copy(alpha = 0.12f) else Color.Transparent,
        animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
        label = "nav_bg"
    )
    val textColor by animateColorAsState(
        targetValue = if (isActive) Primary else OnSurfaceVariant,
        label = "nav_text"
    )

    Column(
        modifier = Modifier
            .clip(RoundedCornerShape(16.dp))
            .background(bgColor)
            .clickable(
                indication = null,
                interactionSource = remember { MutableInteractionSource() },
                onClick = onClick
            )
            .padding(horizontal = 16.dp, vertical = 8.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Icon(
            imageVector = icon,
            contentDescription = label,
            tint = textColor,
            modifier = Modifier.size(24.dp)
        )
        Spacer(Modifier.height(2.dp))
        Text(
            text = label,
            color = textColor,
            style = MaterialTheme.typography.labelSmall.copy(
                fontSize = 10.sp,
                fontWeight = if (isActive) FontWeight.Bold else FontWeight.Medium
            )
        )
    }
}

// =========================================================
// FloatingBottomNavigation — 3-item glassmorphic nav (Map/Reports/Profile)
// =========================================================
@Composable
fun FloatingBottomNavigation(
    onNavigateToMap: () -> Unit,
    onNavigateToReports: () -> Unit,
    onNavigateToProfile: () -> Unit,
    currentRoute: String
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .windowInsetsPadding(WindowInsets.safeDrawing.only(WindowInsetsSides.Bottom))
    ) {
        Surface(
            modifier = Modifier.fillMaxWidth(),
            color = Color.White.copy(alpha = 0.80f),
            shadowElevation = 0.dp,
            border = androidx.compose.foundation.BorderStroke(
                width = 0.5.dp,
                color = OutlineVariant.copy(alpha = 0.3f)
            )
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 12.dp)
                    .navigationBarsPadding(),
                horizontalArrangement = Arrangement.SpaceAround,
                verticalAlignment = Alignment.CenterVertically
            ) {
                NavItem(
                    icon = Icons.Default.Map,
                    label = "Mapa",
                    isActive = currentRoute == "map",
                    onClick = onNavigateToMap
                )
                NavItem(
                    icon = Icons.Default.List,
                    label = "Reports",
                    isActive = currentRoute == "reports",
                    onClick = onNavigateToReports
                )
                NavItem(
                    icon = Icons.Default.Person,
                    label = "Perfil",
                    isActive = currentRoute == "profile",
                    onClick = onNavigateToProfile
                )
            }
        }
    }
}

// =========================================================
// GradientFAB — floating action button with gradient
// =========================================================
@Composable
fun GradientFAB(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    icon: ImageVector = Icons.Default.Add,
    contentDescription: String = "Nova Ocorrência"
) {
    Box(
        modifier = modifier
            .size(64.dp)
            .shadow(
                elevation = 12.dp,
                shape = CircleShape,
                spotColor = Primary.copy(alpha = 0.4f),
                ambientColor = Primary.copy(alpha = 0.2f)
            )
            .clip(CircleShape)
            .background(Brush.linearGradient(listOf(Primary, PrimaryContainer)))
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = icon,
            contentDescription = contentDescription,
            tint = Color.White,
            modifier = Modifier.size(28.dp)
        )
    }
}
