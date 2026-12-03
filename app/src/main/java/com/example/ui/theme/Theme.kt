package com.example.ui.theme

import android.content.Context
import android.provider.Settings
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.remember
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp

private val PressingLightColorScheme = lightColorScheme(
    primary = RoyalBlue,
    onPrimary = Color.White,
    primaryContainer = RoyalBlueContainer,
    onPrimaryContainer = MidnightNavy,
    secondary = TurquoiseTealAccessible,
    onSecondary = Color.White,
    secondaryContainer = TurquoiseContainer,
    onSecondaryContainer = MidnightNavy,
    tertiary = MidnightNavy,
    onTertiary = Color.White,
    background = LightBackground,
    onBackground = TextPrimary,
    surface = LightSurface,
    onSurface = TextPrimary,
    surfaceVariant = LightSurfaceVariant,
    onSurfaceVariant = TextSecondary,
    surfaceContainerLowest = Color(0xFFFFFFFF),
    surfaceContainerLow = Color(0xFFFDFEFF),
    surfaceContainer = Color(0xFFFFFFFF),
    surfaceContainerHigh = Color(0xFFF8FAFC),
    surfaceContainerHighest = Color(0xFFFFFFFF),
    outline = OutlineLight,
    outlineVariant = Color(0xFFE2E8F0),
    error = ErrorRedAccessible,
    onError = Color.White,
    errorContainer = ErrorContainerLight,
    onErrorContainer = ErrorRedAccessible
)

private val PressingDarkColorScheme = darkColorScheme(
    primary = DarkPrimary,
    onPrimary = MidnightNavy,
    primaryContainer = MidnightNavyLight,
    onPrimaryContainer = Color.White,
    secondary = DarkSecondary,
    onSecondary = MidnightNavy,
    secondaryContainer = Color(0xFF115E59),
    onSecondaryContainer = Color.White,
    tertiary = RoyalBlueContainer,
    onTertiary = MidnightNavy,
    background = DarkBackground,
    onBackground = DarkTextPrimary,
    surface = DarkSurface,
    onSurface = DarkTextPrimary,
    surfaceVariant = DarkSurfaceVariant,
    onSurfaceVariant = DarkTextSecondary,
    surfaceContainerLowest = Color(0xFF07111C),
    surfaceContainerLow = Color(0xFF0E2338),
    surfaceContainer = DarkSurface,
    surfaceContainerHigh = Color(0xFF153452),
    surfaceContainerHighest = Color(0xFF183A5A),
    outline = DarkOutline,
    outlineVariant = Color(0xFF243B53),
    error = DarkError,
    onError = Color(0xFF450A0A),
    errorContainer = Color(0xFF7F1D1D),
    onErrorContainer = Color(0xFFFEE2E2)
)

val PressingShapes = Shapes(
    small = RoundedCornerShape(8.dp),
    medium = RoundedCornerShape(12.dp),
    large = RoundedCornerShape(16.dp),
    extraLarge = RoundedCornerShape(24.dp)
)

val LocalReducedMotion = staticCompositionLocalOf { false }

fun Context.isSystemReducedMotion(): Boolean = try {
    val scale = Settings.Global.getFloat(
        contentResolver,
        Settings.Global.ANIMATOR_DURATION_SCALE,
        1f
    )
    scale == 0f
} catch (_: Exception) {
    false
}

@Composable
fun pressingAnimDurationMs(defaultMs: Int = 180): Int {
    val reduced = LocalReducedMotion.current
    return if (reduced) 0 else defaultMs.coerceIn(150, 250)
}

@Composable
fun PressingProTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    reducedMotionOverride: Boolean? = null,
    content: @Composable () -> Unit
) {
    val context = LocalContext.current
    val systemReduced = remember(context) { context.isSystemReducedMotion() }
    val reducedMotion = reducedMotionOverride ?: systemReduced
    val colorScheme = if (darkTheme) PressingDarkColorScheme else PressingLightColorScheme

    CompositionLocalProvider(LocalReducedMotion provides reducedMotion) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = PressingTypography,
            shapes = PressingShapes,
            content = content
        )
    }
}
