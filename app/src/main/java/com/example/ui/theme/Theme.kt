package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

@Immutable
data class FleckyColors(
    val voidBlack: Color = VoidBlack,
    val cardBg: Color = SurfaceObsidian,
    val cardElevated: Color = SurfaceElevated,
    val terminalBg: Color = SurfaceTerminal,
    val pillBg: Color = SurfacePillDark,
    val border: Color = BorderViolet,
    val borderBright: Color = BorderVioletBright,
    val electricPurple: Color = ElectricPurple,
    val deepPurple: Color = DeepPurple,
    val softLavender: Color = SoftLavender,
    val glowPurple: Color = GlowPurple,
    val farmingPillBg: Color = FarmingPillBg,
    val textPrimary: Color = PureWhite,
    val textSecondary: Color = MutedLavender,
    val textDim: Color = DimLavender,
    val stopSurface: Color = RoseStopSurface,
    val stopText: Color = RoseStopText,
    val stopBorder: Color = RoseStopBorder,
    val emeraldOnline: Color = EmeraldOnline,
    val emeraldSurface: Color = EmeraldSurface,
    val amberWarning: Color = AmberWarning,
    val amberSurface: Color = AmberSurface,
)

val LocalFleckyColors = staticCompositionLocalOf { FleckyColors() }

private val FleckyDarkColorScheme = darkColorScheme(
    primary = ElectricPurple,
    onPrimary = PureWhite,
    primaryContainer = DeepPurple,
    onPrimaryContainer = PureWhite,
    secondary = SoftLavender,
    onSecondary = VoidBlack,
    secondaryContainer = SurfacePillDark,
    onSecondaryContainer = PureWhite,
    tertiary = EmeraldOnline,
    onTertiary = VoidBlack,
    background = VoidBlack,
    onBackground = PureWhite,
    surface = SurfaceObsidian,
    onSurface = PureWhite,
    surfaceVariant = SurfaceElevated,
    onSurfaceVariant = MutedLavender,
    outline = BorderViolet,
    outlineVariant = BorderVioletBright,
    error = RoseStopText,
    onError = VoidBlack,
    errorContainer = RoseStopSurface,
    onErrorContainer = RoseStopText,
)

val FleckyShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(22.dp),
    extraLarge = RoundedCornerShape(28.dp),
)

@Composable
fun FleckyBotTheme(
    content: @Composable () -> Unit,
) {
    val fleckyColors = FleckyColors()
    CompositionLocalProvider(LocalFleckyColors provides fleckyColors) {
        MaterialTheme(
            colorScheme = FleckyDarkColorScheme,
            typography = FleckyTypography,
            shapes = FleckyShapes,
            content = content,
        )
    }
}

object FleckyTheme {
    val colors: FleckyColors
        @Composable get() = LocalFleckyColors.current
}
