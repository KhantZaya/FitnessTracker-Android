package com.example.fitnesstracker.core.ui.theme

import android.app.Activity
import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat

object FitTrackerColors {
    val Primary = Color(0xFF00C853)
    val PrimaryDark = Color(0xFF00A843)
    val PrimaryLight = Color(0xFF69F0AE)
    val Secondary = Color(0xFF1E1E1E)
    val Surface = Color(0xFFF5F5F5)
    val SurfaceDark = Color(0xFF2A2A2A)
    val CardBackground = Color.White
    val TextPrimary = Color(0xFF1A1A1A)
    val TextSecondary = Color(0xFF757575)
    val TextOnDark = Color.White
    val Orange = Color(0xFFFF9800)
    val Blue = Color(0xFF2196F3)
    val Purple = Color(0xFF9C27B0)
    val Red = Color(0xFFE53935)
    val ProgressBackground = Color(0xFFE8F5E9)
}

private val LightColorScheme = lightColorScheme(
    primary = FitTrackerColors.Primary,
    onPrimary = Color.White,
    primaryContainer = FitTrackerColors.ProgressBackground,
    onPrimaryContainer = FitTrackerColors.PrimaryDark,
    secondary = FitTrackerColors.Blue,
    onSecondary = Color.White,
    secondaryContainer = Color(0xFFE3F2FD),
    onSecondaryContainer = Color(0xFF1565C0),
    tertiary = FitTrackerColors.Orange,
    onTertiary = Color.White,
    background = FitTrackerColors.Surface,
    onBackground = FitTrackerColors.TextPrimary,
    surface = FitTrackerColors.CardBackground,
    onSurface = FitTrackerColors.TextPrimary,
    surfaceVariant = Color(0xFFEEEEEE),
    onSurfaceVariant = FitTrackerColors.TextSecondary,
    error = FitTrackerColors.Red,
    onError = Color.White
)

private val DarkColorScheme = darkColorScheme(
    primary = FitTrackerColors.Primary,
    onPrimary = Color.Black,
    primaryContainer = Color(0xFF003D00),
    onPrimaryContainer = FitTrackerColors.PrimaryLight,
    secondary = Color(0xFF64B5F6),
    onSecondary = Color.Black,
    secondaryContainer = Color(0xFF1565C0),
    onSecondaryContainer = Color(0xFFBBDEFB),
    tertiary = Color(0xFFFFB74D),
    onTertiary = Color.Black,
    background = FitTrackerColors.Secondary,
    onBackground = FitTrackerColors.TextOnDark,
    surface = FitTrackerColors.SurfaceDark,
    onSurface = FitTrackerColors.TextOnDark,
    surfaceVariant = Color(0xFF3A3A3A),
    onSurfaceVariant = Color(0xFFB0B0B0),
    error = Color(0xFFCF6679),
    onError = Color.Black
)

@Composable
fun FitnessTrackerTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    dynamicColor: Boolean = false,
    content: @Composable () -> Unit
) {
    val colorScheme = when {
        dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
            val context = LocalContext.current
            if (darkTheme) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
        }
        darkTheme -> DarkColorScheme
        else -> LightColorScheme
    }

    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as Activity).window
            window.statusBarColor = if (darkTheme) FitTrackerColors.Secondary.toArgb() else Color.White.toArgb()
            WindowCompat.getInsetsController(window, view).isAppearanceLightStatusBars = !darkTheme
        }
    }

    MaterialTheme(
        colorScheme = colorScheme,
        content = content
    )
}
