package com.cidadeatenta.app.ui.theme

import androidx.compose.ui.graphics.Color

// =========================================================
// Design System: "The Civic Pulse" — Urban Pulse
// Paleta Material You completa baseada nas telas de referência
// =========================================================

// Primary (Trust & Action) — Azul institucional
val Primary = Color(0xFF005BBF)
val PrimaryContainer = Color(0xFF1A73E8)
val OnPrimary = Color(0xFFFFFFFF)
val OnPrimaryContainer = Color(0xFFFFFFFF)
val PrimaryFixed = Color(0xFFD8E2FF)
val PrimaryFixedDim = Color(0xFFADC7FF)
val InversePrimary = Color(0xFFADC7FF)

// Secondary (Attention) — Âmbar dourado
val Secondary = Color(0xFF805600)
val SecondaryContainer = Color(0xFFFDAF0A)
val OnSecondary = Color(0xFFFFFFFF)
val OnSecondaryContainer = Color(0xFF694600)

// Tertiary (Success/Resolved) — Verde calmo
val Tertiary = Color(0xFF006B4C)
val TertiaryContainer = Color(0xFF008761)
val OnTertiary = Color(0xFFFFFFFF)
val OnTertiaryContainer = Color(0xFFFFFFFF)

// Error
val Error = Color(0xFFBA1A1A)
val ErrorContainer = Color(0xFFFFDAD6)
val OnError = Color(0xFFFFFFFF)
val OnErrorContainer = Color(0xFF93000A)

// Surface Hierarchy (Tonal Layering)
val Surface = Color(0xFFF7F9FF)
val SurfaceBright = Color(0xFFF7F9FF)
val SurfaceContainerLowest = Color(0xFFFFFFFF)
val SurfaceContainerLow = Color(0xFFF1F4FA)
val SurfaceContainer = Color(0xFFEBEEF4)
val SurfaceContainerHigh = Color(0xFFE5E8EE)
val SurfaceContainerHighest = Color(0xFFDFE3E8)
val SurfaceDim = Color(0xFFD7DAE0)
val SurfaceVariant = Color(0xFFDFE3E8)
val InverseSurface = Color(0xFF2D3135)
val InverseOnSurface = Color(0xFFEEF1F7)

// On Colors
val OnSurface = Color(0xFF181C20)
val OnSurfaceVariant = Color(0xFF414754)
val OnBackground = Color(0xFF181C20)

// Background
val Background = Color(0xFFF7F9FF)

// Outline
val Outline = Color(0xFF727785)
val OutlineVariant = Color(0xFFC1C6D6)

// =========================================================
// Aliases para compatibilidade com o código existente
// =========================================================
val PrimaryColor = Primary
val SecondaryColor = OnSurfaceVariant
val BackgroundColor = Background
val SurfaceColor = SurfaceContainerLowest

// Status Colors (usados pelos badges)
val StatusPendenteBackground = ErrorContainer
val StatusPendenteText = Error
val StatusResolvidoBackground = Color(0xFFD7FFE8)
val StatusResolvidoText = Tertiary
val StatusAnaliseBackground = Color(0xFFFFF4DA)
val StatusAnaliseText = Secondary
val StatusReparoBackground = PrimaryFixed
val StatusReparoText = Primary

// Gradient
val PrimaryGradient = listOf(Primary, PrimaryContainer)
