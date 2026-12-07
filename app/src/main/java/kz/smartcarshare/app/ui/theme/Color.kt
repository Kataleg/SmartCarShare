package kz.smartcarshare.app.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

val Navy900 = Color(0xFF0F172A)

val Navy800: Color
    @Composable
    get() = MaterialTheme.colorScheme.background

val Surface1: Color
    @Composable
    get() = MaterialTheme.colorScheme.surface

val Surface2: Color
    @Composable
    get() = MaterialTheme.colorScheme.surfaceVariant

val Surface3: Color
    @Composable
    get() = MaterialTheme.colorScheme.secondaryContainer

val Ice = Color(0xFF0284C7)
val ElectricIndigo = Color(0xFF4F46E5)
val Amber = Color(0xFFF59E0B)
val AmberGradientEnd = Color(0xFFD97706)

val TextHi: Color
    @Composable
    get() = MaterialTheme.colorScheme.onSurface

val TextMid: Color
    @Composable
    get() = MaterialTheme.colorScheme.onSurfaceVariant

val TextLow: Color
    @Composable
    get() = MaterialTheme.colorScheme.outlineVariant

val Success = Color(0xFF10B981)
val ErrorColor = Color(0xFFEF4444)

val BorderColor: Color
    @Composable
    get() = MaterialTheme.colorScheme.outline

val BorderLight: Color
    @Composable
    get() = MaterialTheme.colorScheme.outlineVariant

val AmberOnDark = Color(0xFFFFFFFF)
val GlassOverlay = Color(0x0C000000)
