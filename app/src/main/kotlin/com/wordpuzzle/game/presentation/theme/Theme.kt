package com.wordpuzzle.game.presentation.theme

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

val PrimaryGreen = Color(0xFF2E7D32)
val PrimaryGreenLight = Color(0xFF4CAF50)
val SecondaryAmber = Color(0xFFFFA000)
val TertiaryBlue = Color(0xFF1565C0)
val SurfaceLight = Color(0xFFF1F8E9)
val SurfaceDark = Color(0xFF1B2010)

private val LightColorScheme = lightColorScheme(
    primary = PrimaryGreen,
    onPrimary = Color.White,
    primaryContainer = Color(0xFFA5D6A7),
    onPrimaryContainer = Color(0xFF1B5E20),
    secondary = SecondaryAmber,
    onSecondary = Color.Black,
    secondaryContainer = Color(0xFFFFE082),
    onSecondaryContainer = Color(0xFF6F4E00),
    tertiary = TertiaryBlue,
    onTertiary = Color.White,
    background = Color(0xFFF9FBE7),
    onBackground = Color(0xFF1C1C1E),
    surface = SurfaceLight,
    onSurface = Color(0xFF1C1C1E),
    surfaceVariant = Color(0xFFDCEDC8),
    error = Color(0xFFD32F2F),
    onError = Color.White
)

private val DarkColorScheme = darkColorScheme(
    primary = PrimaryGreenLight,
    onPrimary = Color(0xFF003A00),
    primaryContainer = Color(0xFF1B5E20),
    onPrimaryContainer = Color(0xFFA5D6A7),
    secondary = SecondaryAmber,
    onSecondary = Color(0xFF3E2800),
    secondaryContainer = Color(0xFF6F4E00),
    onSecondaryContainer = Color(0xFFFFE082),
    tertiary = Color(0xFF90CAF9),
    onTertiary = Color(0xFF003060),
    background = Color(0xFF121212),
    onBackground = Color(0xFFE8F5E9),
    surface = SurfaceDark,
    onSurface = Color(0xFFE8F5E9),
    surfaceVariant = Color(0xFF263238),
    error = Color(0xFFEF9A9A),
    onError = Color(0xFF601010)
)

@Composable
fun WordPuzzleTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    dynamicColor: Boolean = true,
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
            window.statusBarColor = colorScheme.primary.toArgb()
            WindowCompat.getInsetsController(window, view).isAppearanceLightStatusBars = !darkTheme
        }
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}
