package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp

private val PlayVibeColorScheme = darkColorScheme(
    primary = RoyalPurple,
    onPrimary = InkPrimary,
    primaryContainer = PurpleContainer,
    onPrimaryContainer = VioletGlow,
    secondary = ElectricCoral,
    onSecondary = InkPrimary,
    secondaryContainer = CoralContainer,
    onSecondaryContainer = CoralGlow,
    tertiary = RadiantGold,
    onTertiary = ObsidianNight,
    tertiaryContainer = GoldContainer,
    onTertiaryContainer = RadiantGold,
    background = ObsidianNight,
    onBackground = InkPrimary,
    surface = VelvetSurface,
    onSurface = InkPrimary,
    surfaceVariant = RaisedCard,
    onSurfaceVariant = InkSecondary,
    outline = GlassBorder,
    outlineVariant = MidnightPlum,
    error = DangerRed,
    onError = ObsidianNight
)

val PlayVibeShapes = Shapes(
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(18.dp),
    large = RoundedCornerShape(24.dp),
    extraLarge = RoundedCornerShape(30.dp)
)

@Composable
fun PlayVibeTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = PlayVibeColorScheme,
        typography = PlayVibeTypography,
        shapes = PlayVibeShapes,
        content = content
    )
}
