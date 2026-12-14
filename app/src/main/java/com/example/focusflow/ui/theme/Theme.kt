package com.example.focusflow.ui.theme

import android.app.Activity
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat

val Ink = Color(0xFF17201D)
val Paper = Color(0xFFF3F5EF)
val Lime = Color(0xFFD4FF5F)
val Blue = Color(0xFF2451FF)
val Coral = Color(0xFFFF6B4A)
val Mint = Color(0xFF12A67A)
val SoftLine = Color(0xFFE2E6DD)

private val LightColors = lightColorScheme(
    primary = Blue,
    onPrimary = Color.White,
    primaryContainer = Lime,
    onPrimaryContainer = Ink,
    secondary = Coral,
    onSecondary = Color.White,
    secondaryContainer = Color(0xFFFFDED5),
    onSecondaryContainer = Color(0xFF4A160B),
    tertiary = Mint,
    onTertiary = Color.White,
    tertiaryContainer = Color(0xFFD3F7EA),
    onTertiaryContainer = Color(0xFF063B2D),
    background = Paper,
    onBackground = Ink,
    surface = Color.White,
    onSurface = Ink,
    surfaceVariant = Color(0xFFE8EBE3),
    onSurfaceVariant = Color(0xFF4A554F),
    outline = Color(0xFF748077),
    outlineVariant = SoftLine
)

private val DarkColors = darkColorScheme(
    primary = Color(0xFF8FA8FF),
    onPrimary = Color(0xFF00164D),
    primaryContainer = Color(0xFF173B9D),
    onPrimaryContainer = Color(0xFFDCE3FF),
    secondary = Color(0xFFFFB4A1),
    onSecondary = Color(0xFF5A1A0B),
    secondaryContainer = Color(0xFF7A2E1B),
    onSecondaryContainer = Color(0xFFFFDED5),
    tertiary = Color(0xFF78DDBB),
    onTertiary = Color(0xFF00382A),
    tertiaryContainer = Color(0xFF00513D),
    onTertiaryContainer = Color(0xFF95FAD5),
    background = Color(0xFF0F1412),
    onBackground = Color(0xFFE8EEE9),
    surface = Color(0xFF1A211E),
    onSurface = Color(0xFFE8EEE9),
    surfaceVariant = Color(0xFF26302B),
    onSurfaceVariant = Color(0xFFBEC9C1),
    outline = Color(0xFF88938C),
    outlineVariant = Color(0xFF39423D)
)

@Composable
fun FocusFlowTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val colors = if (darkTheme) DarkColors else LightColors
    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as Activity).window
            window.statusBarColor = Color.Transparent.toArgb()
            window.navigationBarColor = Color.Transparent.toArgb()
            WindowCompat.getInsetsController(window, view).apply {
                isAppearanceLightStatusBars = !darkTheme
                isAppearanceLightNavigationBars = !darkTheme
            }
        }
    }

    MaterialTheme(
        colorScheme = colors,
        typography = MaterialTheme.typography,
        content = content
    )
}
