package com.campusone.app.ui.theme

import android.app.Activity
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat

private val LightColorScheme = lightColorScheme(
    primary = CampusOnePrimary,
    onPrimary = CampusOneOnPrimary,
    secondary = CampusOneSecondary,
    onSecondary = CampusOneOnSecondary,
    tertiary = CampusOneAccent,
    onTertiary = CampusOneOnAccent,
    background = CampusOneBackground,
    onBackground = CampusOneOnBackground,
    surface = CampusOneSurface,
    onSurface = CampusOneOnSurface,
    error = CampusOneError,
    onError = CampusOneOnError,
    outline = CampusOneDivider
)

private val DarkColorScheme = darkColorScheme(
    primary = CampusOnePrimaryDark,
    onPrimary = CampusOneOnPrimaryDark,
    secondary = CampusOneSurfaceDark,
    onSecondary = CampusOneOnSurfaceDark,
    tertiary = CampusOneAccent, // Might need adjustment for dark mode later
    onTertiary = CampusOneOnAccent,
    background = CampusOneBackgroundDark,
    onBackground = CampusOneOnBackgroundDark,
    surface = CampusOneSurfaceDark,
    onSurface = CampusOneOnSurfaceDark,
    error = CampusOneError,
    onError = CampusOneOnError,
    outline = CampusOneTextSecondary
)

@Composable
fun CampusOneAppTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme

    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as Activity).window
            window.statusBarColor = colorScheme.primary.toArgb()
            WindowCompat.getInsetsController(window, view).isAppearanceLightStatusBars = darkTheme
        }
    }

    CompositionLocalProvider(
        LocalSpacing provides CampusOneSpacing()
    ) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = Typography,
            shapes = Shapes,
            content = content
        )
    }
}

object CampusOneTheme {
    val spacing: CampusOneSpacing
        @Composable
        @ReadOnlyComposable
        get() = LocalSpacing.current
}
