package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp

private val LightColorScheme = lightColorScheme(
    primary = EmeraldPrimary,
    onPrimary = EmeraldOnPrimary,
    primaryContainer = EmeraldPrimaryContainer,
    onPrimaryContainer = EmeraldOnPrimaryContainer,
    secondary = SaffronSecondary,
    onSecondary = SaffronOnSecondary,
    secondaryContainer = SaffronSecondaryContainer,
    onSecondaryContainer = SaffronOnSecondaryContainer,
    tertiary = LeafTertiary,
    onTertiary = LeafOnTertiary,
    tertiaryContainer = LeafTertiaryContainer,
    onTertiaryContainer = LeafOnTertiaryContainer,
    background = MarketBackground,
    onBackground = MarketOnBackground,
    surface = MarketSurface,
    onSurface = MarketOnSurface,
    surfaceVariant = MarketSurfaceVariant,
    onSurfaceVariant = MarketOnSurfaceVariant,
    outline = MarketOutline,
    outlineVariant = MarketOutlineVariant,
    error = ErrorRed
)

private val DarkColorScheme = darkColorScheme(
    primary = EmeraldDarkPrimary,
    onPrimary = EmeraldDarkOnPrimary,
    primaryContainer = EmeraldDarkPrimaryContainer,
    onPrimaryContainer = EmeraldDarkOnPrimaryContainer,
    secondary = SaffronDarkSecondary,
    onSecondary = SaffronDarkOnSecondary,
    secondaryContainer = SaffronDarkSecondaryContainer,
    onSecondaryContainer = SaffronDarkOnSecondaryContainer,
    tertiary = LeafTertiary,
    onTertiary = LeafOnTertiary,
    tertiaryContainer = LeafTertiaryContainer,
    onTertiaryContainer = LeafOnTertiaryContainer,
    background = MarketDarkBackground,
    onBackground = MarketDarkOnBackground,
    surface = MarketDarkSurface,
    onSurface = MarketDarkOnSurface,
    surfaceVariant = MarketDarkSurfaceVariant,
    onSurfaceVariant = MarketDarkOnSurfaceVariant,
    outline = MarketDarkOutline,
    outlineVariant = MarketDarkOutlineVariant,
    error = ErrorRed
)

val MarketShapes = Shapes(
    extraSmall = RoundedCornerShape(8.dp),
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(22.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

@Composable
fun DevSuperMarketTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit,
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme

    MaterialTheme(
        colorScheme = colorScheme,
        typography = AppTypography,
        shapes = MarketShapes,
        content = content
    )
}
