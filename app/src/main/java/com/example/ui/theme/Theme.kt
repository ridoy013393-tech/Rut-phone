package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

@Immutable
data class StatusColors(
    val safe: Color,
    val safeContainer: Color,
    val onSafeContainer: Color,
    val warning: Color,
    val warningContainer: Color,
    val onWarningContainer: Color,
    val command: Color,
    val commandContainer: Color,
    val onCommandContainer: Color,
)

private val DarkStatusColors = StatusColors(
    safe = EmeraldPrimary,
    safeContainer = EmeraldContainer,
    onSafeContainer = EmeraldOnContainer,
    warning = AmberTertiary,
    warningContainer = AmberContainer,
    onWarningContainer = AmberOnContainer,
    command = CyanSecondary,
    commandContainer = CyanContainer,
    onCommandContainer = CyanOnContainer,
)

private val LightStatusColors = StatusColors(
    safe = EmeraldDeep,
    safeContainer = EmeraldLightContainer,
    onSafeContainer = EmeraldLightOnContainer,
    warning = AmberDeep,
    warningContainer = AmberLightContainer,
    onWarningContainer = AmberLightOnContainer,
    command = CyanDeep,
    commandContainer = CyanLightContainer,
    onCommandContainer = CyanLightOnContainer,
)

val LocalStatusColors = staticCompositionLocalOf { DarkStatusColors }

private val DarkColorScheme = darkColorScheme(
    primary = EmeraldPrimary,
    onPrimary = EmeraldOnPrimary,
    primaryContainer = EmeraldContainer,
    onPrimaryContainer = EmeraldOnContainer,
    secondary = CyanSecondary,
    onSecondary = CyanOnSecondary,
    secondaryContainer = CyanContainer,
    onSecondaryContainer = CyanOnContainer,
    tertiary = AmberTertiary,
    onTertiary = AmberOnTertiary,
    tertiaryContainer = AmberContainer,
    onTertiaryContainer = AmberOnContainer,
    error = CoralError,
    onError = CoralOnError,
    errorContainer = CoralContainer,
    onErrorContainer = CoralOnContainer,
    background = ObsidianBg,
    onBackground = InkLight,
    surface = ObsidianBg,
    onSurface = InkLight,
    surfaceVariant = SlateSurfaceHigh,
    onSurfaceVariant = InkLightMuted,
    surfaceContainerLowest = ObsidianBg,
    surfaceContainerLow = SlateSurface,
    surfaceContainer = SlateSurface,
    surfaceContainerHigh = SlateSurfaceHigh,
    surfaceContainerHighest = SlateSurfaceHighest,
    outline = SlateOutline,
    outlineVariant = SlateOutlineVariant,
)

private val LightColorScheme = lightColorScheme(
    primary = EmeraldDeep,
    onPrimary = Color.White,
    primaryContainer = EmeraldLightContainer,
    onPrimaryContainer = EmeraldLightOnContainer,
    secondary = CyanDeep,
    onSecondary = Color.White,
    secondaryContainer = CyanLightContainer,
    onSecondaryContainer = CyanLightOnContainer,
    tertiary = AmberDeep,
    onTertiary = Color.White,
    tertiaryContainer = AmberLightContainer,
    onTertiaryContainer = AmberLightOnContainer,
    error = CoralDeep,
    onError = Color.White,
    errorContainer = CoralLightContainer,
    onErrorContainer = CoralLightOnContainer,
    background = AlabasterBg,
    onBackground = InkDark,
    surface = AlabasterBg,
    onSurface = InkDark,
    surfaceVariant = MistSurfaceHigh,
    onSurfaceVariant = InkDarkMuted,
    surfaceContainerLowest = PureWhiteSurface,
    surfaceContainerLow = PureWhiteSurface,
    surfaceContainer = PureWhiteSurface,
    surfaceContainerHigh = MistSurfaceHigh,
    surfaceContainerHighest = MistSurfaceHighest,
    outline = MistOutline,
    outlineVariant = MistOutlineVariant,
)

val RootGuruShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(22.dp),
    extraLarge = RoundedCornerShape(28.dp),
)

@Composable
fun RootGuruTheme(
    darkTheme: Boolean = true,
    content: @Composable () -> Unit,
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme
    val statusColors = if (darkTheme) DarkStatusColors else LightStatusColors

    CompositionLocalProvider(LocalStatusColors provides statusColors) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = AppTypography,
            shapes = RootGuruShapes,
            content = content,
        )
    }
}
