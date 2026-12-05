package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.remember
import androidx.compose.ui.unit.dp

private val AquaDarkColorScheme = darkColorScheme(
    primary = AquaCyan,
    onPrimary = AquaMidnight,
    primaryContainer = AquaCyanContainer,
    onPrimaryContainer = AquaOnCyanContainer,
    secondary = AquaElectricBlue,
    onSecondary = AquaMidnight,
    secondaryContainer = AquaBlueContainer,
    onSecondaryContainer = AquaTextPrimary,
    tertiary = AquaGold,
    onTertiary = AquaMidnight,
    tertiaryContainer = AquaGoldContainer,
    onTertiaryContainer = AquaGold,
    background = AquaMidnight,
    onBackground = AquaTextPrimary,
    surface = AquaSurface,
    onSurface = AquaTextPrimary,
    surfaceVariant = AquaSurfaceElevated,
    onSurfaceVariant = AquaTextSecondary,
    surfaceContainerLowest = AquaMidnight,
    surfaceContainerLow = AquaSurface,
    surfaceContainer = AquaSurfaceElevated,
    surfaceContainerHigh = AquaSurfaceHigh,
    surfaceContainerHighest = AquaBorder,
    outline = AquaBorder,
    outlineVariant = AquaBorder.copy(alpha = 0.6f),
    error = AquaCoral,
    onError = AquaTextPrimary,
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
            small = RoundedCornerShape(8.dp),
            medium = RoundedCornerShape(adaptiveDimens.cardRadius),
            large = RoundedCornerShape(adaptiveDimens.heroRadius),
            extraLarge = RoundedCornerShape(24.dp)
        )
    }

    CompositionLocalProvider(LocalAdaptiveDimens provides adaptiveDimens) {
        MaterialTheme(
            colorScheme = AquaDarkColorScheme,
            typography = typography,
            shapes = shapes,
            content = content
        )
    }
}
