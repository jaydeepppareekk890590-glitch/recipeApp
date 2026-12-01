package com.example.recipeapp.ui.theme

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

private val LightColors = lightColorScheme(
    primary = Color(0xFF9B4C32), onPrimary = Color.White,
    primaryContainer = Color(0xFFFFDBCB), onPrimaryContainer = Color(0xFF3A180D),
    background = Color(0xFFFFF9F3), onBackground = Color(0xFF30251F),
    surface = Color(0xFFFFF9F3), onSurface = Color(0xFF30251F),
    surfaceVariant = Color(0xFFF3E8DF), onSurfaceVariant = Color(0xFF71635A), outline = Color(0xFF8D7C71)
)
private val DarkColors = darkColorScheme(
    primary = Color(0xFFFFB698), onPrimary = Color(0xFF502410),
    primaryContainer = Color(0xFF693721), onPrimaryContainer = Color(0xFFFFDBCB),
    background = Color(0xFF201A17), onBackground = Color(0xFFF2E6DD),
    surface = Color(0xFF201A17), onSurface = Color(0xFFF2E6DD),
    surfaceVariant = Color(0xFF3B3029), onSurfaceVariant = Color(0xFFD6C5B8), outline = Color(0xFFAA9586)
)

@Composable
fun RecipeAppTheme(darkTheme: Boolean = isSystemInDarkTheme(), content: @Composable () -> Unit) {
    val colors = if (darkTheme) DarkColors else LightColors
    val view = LocalView.current
    if (!view.isInEditMode) SideEffect {
        (view.context as? Activity)?.window?.let { window ->
            window.statusBarColor = colors.background.toArgb()
            window.navigationBarColor = colors.background.toArgb()
            WindowCompat.getInsetsController(window, view).isAppearanceLightStatusBars = !darkTheme
            WindowCompat.getInsetsController(window, view).isAppearanceLightNavigationBars = !darkTheme
        }
    }
    MaterialTheme(colorScheme = colors, typography = Typography, content = content)
}
