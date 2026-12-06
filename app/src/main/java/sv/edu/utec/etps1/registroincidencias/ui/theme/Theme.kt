package sv.edu.utec.etps1.registroincidencias.ui.theme

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.graphics.Color

const val THEME_TRANSITION_DURATION_MS = 480

private val CyberElectricColorScheme = darkColorScheme(
    primary = ElectricCyan,
    onPrimary = DarkVoid,
    primaryContainer = DeepDiagonalBlue,
    onPrimaryContainer = PureFrostWhite,
    secondary = SkyBorder,
    onSecondary = DarkVoid,
    secondaryContainer = ElevatedSlate,
    onSecondaryContainer = ElectricCyan,
    background = ObsidianBlack,
    onBackground = PureFrostWhite,
    surface = GlassSlate,
    onSurface = PureFrostWhite,
    surfaceVariant = ElevatedSlate,
    onSurfaceVariant = MutedSlateText,
    outline = SubtleBorderDark,
    error = CyberErrorText,
    errorContainer = CyberErrorBg,
    onErrorContainer = CyberErrorText
)

private val CyberLightColorScheme = lightColorScheme(
    primary = DeepDiagonalBlue,
    onPrimary = Color.White,
    primaryContainer = Color(0xFFDBEAFE),
    onPrimaryContainer = Color(0xFF1E3A8A),
    secondary = Color(0xFF0284C7),
    onSecondary = Color.White,
    secondaryContainer = Color(0xFFE0F2FE),
    onSecondaryContainer = Color(0xFF0369A1),
    background = SoftAlabaster,
    onBackground = InkDarkText,
    surface = PureSurfaceLight,
    onSurface = InkDarkText,
    surfaceVariant = ElevatedLight,
    onSurfaceVariant = MutedLightText,
    outline = SubtleBorderLight,
    error = Color(0xFFDC2626),
    errorContainer = Color(0xFFFEE2E2),
    onErrorContainer = Color(0xFF991B1B)
)

@Composable
private fun animatedThemeColor(targetColor: Color, label: String): Color {
    val color by animateColorAsState(
        targetValue = targetColor,
        animationSpec = tween(
            durationMillis = THEME_TRANSITION_DURATION_MS,
            easing = FastOutSlowInEasing
        ),
        label = label
    )
    return color
}

@Composable
private fun animatedColorScheme(target: ColorScheme): ColorScheme {
    return target.copy(
        primary = animatedThemeColor(target.primary, "primary"),
        onPrimary = animatedThemeColor(target.onPrimary, "onPrimary"),
        primaryContainer = animatedThemeColor(target.primaryContainer, "primaryContainer"),
        onPrimaryContainer = animatedThemeColor(target.onPrimaryContainer, "onPrimaryContainer"),
        secondary = animatedThemeColor(target.secondary, "secondary"),
        onSecondary = animatedThemeColor(target.onSecondary, "onSecondary"),
        secondaryContainer = animatedThemeColor(target.secondaryContainer, "secondaryContainer"),
        onSecondaryContainer = animatedThemeColor(target.onSecondaryContainer, "onSecondaryContainer"),
        background = animatedThemeColor(target.background, "background"),
        onBackground = animatedThemeColor(target.onBackground, "onBackground"),
        surface = animatedThemeColor(target.surface, "surface"),
        onSurface = animatedThemeColor(target.onSurface, "onSurface"),
        surfaceVariant = animatedThemeColor(target.surfaceVariant, "surfaceVariant"),
        onSurfaceVariant = animatedThemeColor(target.onSurfaceVariant, "onSurfaceVariant"),
        outline = animatedThemeColor(target.outline, "outline"),
        error = animatedThemeColor(target.error, "error"),
        errorContainer = animatedThemeColor(target.errorContainer, "errorContainer"),
        onErrorContainer = animatedThemeColor(target.onErrorContainer, "onErrorContainer")
    )
}

@Composable
fun RegistroIncidenciasTheme(
    darkTheme: Boolean = true,
    content: @Composable () -> Unit
) {
    val targetScheme = if (darkTheme) CyberElectricColorScheme else CyberLightColorScheme
    val colorScheme = animatedColorScheme(targetScheme)

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}
