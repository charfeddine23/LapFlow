package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.remember
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

private val AquaLightColorScheme = lightColorScheme(
    primary = AquaCyan,
    onPrimary = Color.White,
    primaryContainer = AquaCyanContainer,
    onPrimaryContainer = AquaOnCyanContainer,
    secondary = AquaElectricBlue,
    onSecondary = Color.White,
    secondaryContainer = AquaBlueContainer,
    onSecondaryContainer = AquaTextPrimary,
    tertiary = AquaGold,
    onTertiary = Color.White,
    tertiaryContainer = AquaGoldContainer,
    onTertiaryContainer = AquaGold,
    background = AquaMidnight,
    onBackground = AquaTextPrimary,
    surface = AquaSurface,
    onSurface = AquaTextPrimary,
    surfaceVariant = AquaSurfaceElevated,
    onSurfaceVariant = AquaTextSecondary,
    surfaceContainerLowest = AquaSurface,
    surfaceContainerLow = AquaSurfaceElevated,
    surfaceContainer = AquaMidnight,
    surfaceContainerHigh = AquaSurfaceHigh,
    surfaceContainerHighest = AquaBorder,
    outline = AquaBorder,
    outlineVariant = GlassBorderSubtle,
    error = AquaCoral,
    onError = Color.White,
    errorContainer = AquaCoralContainer,
    onErrorContainer = AquaCoral
)

@Composable
fun AquaDeskTheme(
    content: @Composable () -> Unit
) {
    val adaptiveDimens = rememberAdaptiveDimens()
    val typography = rememberAquaTypography()
    val shapes = remember(adaptiveDimens.cardRadius, adaptiveDimens.heroRadius) {
        Shapes(
            extraSmall = RoundedCornerShape(6.dp),
            small = RoundedCornerShape(10.dp),
            medium = RoundedCornerShape(adaptiveDimens.cardRadius),
            large = RoundedCornerShape(adaptiveDimens.heroRadius),
            extraLarge = RoundedCornerShape(24.dp)
        )
    }

    CompositionLocalProvider(LocalAdaptiveDimens provides adaptiveDimens) {
        MaterialTheme(
            colorScheme = AquaLightColorScheme,
            typography = typography,
            shapes = shapes,
            content = content
        )
    }
}
