package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

private val LightColors = lightColorScheme(
    primary = EmeraldPrimary,
    onPrimary = Color.White,
    primaryContainer = MintContainer,
    onPrimaryContainer = OnMintContainer,
    secondary = TealSecondary,
    onSecondary = Color.White,
    secondaryContainer = Color(0xFFD9F2EA),
    onSecondaryContainer = EmeraldPrimary,
    tertiary = GoldAccent,
    onTertiary = EmeraldDeep,
    tertiaryContainer = AmberContainer,
    onTertiaryContainer = OnAmberContainer,
    error = CoralError,
    onError = Color.White,
    errorContainer = CoralContainer,
    onErrorContainer = OnCoralContainer,
    background = MistBackground,
    onBackground = InkPrimary,
    surface = PureSurface,
    onSurface = InkPrimary,
    surfaceVariant = SurfaceSubtle,
    onSurfaceVariant = InkSecondary,
    outline = SurfaceBorder,
    outlineVariant = Color(0xFFE1ECE8)
)

private val DarkColors = darkColorScheme(
    primary = MintHighlight,
    onPrimary = EmeraldDeep,
    primaryContainer = EmeraldMid,
    onPrimaryContainer = MintContainer,
    secondary = TealSecondary,
    onSecondary = Color.White,
    secondaryContainer = ForestSurfaceHigh,
    onSecondaryContainer = LightInk,
    tertiary = GoldAccent,
    onTertiary = EmeraldDeep,
    tertiaryContainer = Color(0xFF4A3706),
    onTertiaryContainer = AmberContainer,
    error = Color(0xFFFF6B76),
    onError = Color(0xFF49040B),
    errorContainer = Color(0xFF5D131B),
    onErrorContainer = CoralContainer,
    background = ForestBackground,
    onBackground = LightInk,
    surface = ForestSurface,
    onSurface = LightInk,
    surfaceVariant = ForestSurfaceHigh,
    onSurfaceVariant = MutedLightInk,
    outline = ForestBorder,
    outlineVariant = Color(0xFF1A3A34)
)

val SapuShapes = Shapes(
    extraSmall = RoundedCornerShape(6.dp),
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(22.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

@Composable
fun SapuNagekeoTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) DarkColors else LightColors
    MaterialTheme(
        colorScheme = colorScheme,
        typography = SapuTypography,
        shapes = SapuShapes,
        content = content
    )
}
