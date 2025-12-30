package com.example.minitodo.ui.theme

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

/**
 * Light Color Scheme based on Design System
 * Primary: Red (#EF4444) - Brand color
 * Secondary: Orange (#EA580C) - Priority 2
 * Tertiary: Blue (#2563EB) - Priority 3
 */
private val LightColorScheme = lightColorScheme(
    primary = Red500,
    onPrimary = Color.White,
    primaryContainer = Red50,
    onPrimaryContainer = Red600,
    
    secondary = Orange600,
    onSecondary = Color.White,
    secondaryContainer = Color(0xFFFFEDE5),
    onSecondaryContainer = Orange600,
    
    tertiary = Blue600,
    onTertiary = Color.White,
    tertiaryContainer = Color(0xFFEFF6FF),
    onTertiaryContainer = Blue600,
    
    error = Red600,
    onError = Color.White,
    errorContainer = Red50,
    onErrorContainer = Red600,
    
    background = Neutral50,
    onBackground = Neutral900,
    
    surface = Color.White,
    onSurface = Neutral900,
    surfaceVariant = Neutral100,
    onSurfaceVariant = Neutral700,
    
    outline = Neutral300,
    outlineVariant = Neutral200,
    
    scrim = Color.Black,
    inverseSurface = Neutral900,
    inverseOnSurface = Neutral50,
    inversePrimary = Red300,
    
    surfaceTint = Red500,
)

/**
 * Dark Color Scheme (Future implementation)
 * Currently uses Material 3 dark theme defaults with brand colors
 */
private val DarkColorScheme = darkColorScheme(
    primary = Red300,
    onPrimary = Red600,
    primaryContainer = Color(0xFF7F1D1D),
    onPrimaryContainer = Red300,
    
    secondary = Color(0xFFFFB380),
    onSecondary = Color(0xFF7C2D12),
    secondaryContainer = Color(0xFF7C2D12),
    onSecondaryContainer = Color(0xFFFFB380),
    
    tertiary = Color(0xFF93C5FD),
    onTertiary = Color(0xFF1E3A8A),
    tertiaryContainer = Color(0xFF1E3A8A),
    onTertiaryContainer = Color(0xFF93C5FD),
    
    error = Color(0xFFFFB4AB),
    onError = Color(0xFF690005),
    errorContainer = Color(0xFF93000A),
    onErrorContainer = Color(0xFFFFDAD6),
    
    background = DarkBackground,
    onBackground = DarkTextPrimary,
    
    surface = DarkSurface,
    onSurface = DarkTextPrimary,
    surfaceVariant = Color(0xFF2A2A2A),
    onSurfaceVariant = DarkTextSecondary,
    
    outline = DarkBorder,
    outlineVariant = Color(0xFF3A3A3A),
    
    scrim = Color.Black,
    inverseSurface = DarkTextPrimary,
    inverseOnSurface = DarkBackground,
    inversePrimary = Red600,
    
    surfaceTint = Red300,
)

@Composable
fun MiniTodoTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    // Dynamic color disabled to use custom brand colors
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
            val context = view.context
            if (context is Activity) {
                val window = context.window
                window.statusBarColor = colorScheme.primary.toArgb()
                WindowCompat.getInsetsController(window, view).isAppearanceLightStatusBars = !darkTheme
            }
        }
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}