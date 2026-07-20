package com.lafryhi.videofactory.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

private val DarkColors = darkColorScheme(
    primary = Color(0xFF2B82FF),
    onPrimary = Color(0xFFFFFFFF),
    primaryContainer = Color(0xFF123B73),
    onPrimaryContainer = Color(0xFFEAF2FF),
    secondary = Color(0xFF6FB7FF),
    onSecondary = Color(0xFF04111F),
    secondaryContainer = Color(0xFF142D4A),
    onSecondaryContainer = Color(0xFFD8E9FF),
    tertiary = Color(0xFFFFA11A),
    onTertiary = Color(0xFF2A1300),
    tertiaryContainer = Color(0xFF4B2905),
    onTertiaryContainer = Color(0xFFFFE7C2),
    background = Color(0xFF050B18),
    onBackground = Color(0xFFF3F7FF),
    surface = Color(0xFF0B1528),
    onSurface = Color(0xFFF3F7FF),
    surfaceVariant = Color(0xFF13243D),
    onSurfaceVariant = Color(0xFFB2C3DD),
    outline = Color(0xFF2A4360),
    error = Color(0xFFFF6B7A),
    onError = Color(0xFFFFFFFF),
)

private val AppShapes = Shapes(
    extraSmall = RoundedCornerShape(10.dp),
    small = RoundedCornerShape(14.dp),
    medium = RoundedCornerShape(22.dp),
    large = RoundedCornerShape(28.dp),
    extraLarge = RoundedCornerShape(36.dp),
)

@Composable
fun LafryhiVideoFactoryTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = DarkColors,
        shapes = AppShapes,
        content = content,
    )
}
