package com.undip.siapschedule.ui.theme

import android.app.Activity
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat

private val LightColorScheme = lightColorScheme(
    primary = PrimaryLight,
    onPrimary = PrimaryForegroundLight,
    primaryContainer = AccentLight,
    onPrimaryContainer = AccentForegroundLight,
    secondary = SecondaryLight,
    onSecondary = SecondaryForegroundLight,
    secondaryContainer = MutedLight,
    onSecondaryContainer = MutedForegroundLight,
    tertiary = AccentLight,
    onTertiary = AccentForegroundLight,
    error = DestructiveLight,
    onError = PrimaryForegroundLight,
    background = BackgroundLight,
    onBackground = ForegroundLight,
    surface = CardLight,
    onSurface = CardForegroundLight,
    surfaceVariant = SecondaryLight,
    onSurfaceVariant = MutedForegroundLight,
    outline = BorderLight,
    outlineVariant = InputLight,
)

private val DarkColorScheme = darkColorScheme(
    primary = PrimaryDark,
    onPrimary = PrimaryForegroundDark,
    primaryContainer = AccentDark,
    onPrimaryContainer = AccentForegroundDark,
    secondary = SecondaryDark,
    onSecondary = SecondaryForegroundDark,
    secondaryContainer = MutedDark,
    onSecondaryContainer = MutedForegroundDark,
    tertiary = AccentDark,
    onTertiary = AccentForegroundDark,
    error = DestructiveDark,
    onError = BackgroundDark,
    background = BackgroundDark,
    onBackground = ForegroundDark,
    surface = CardDark,
    onSurface = CardForegroundDark,
    surfaceVariant = SecondaryDark,
    onSurfaceVariant = MutedForegroundDark,
    outline = BorderDark,
    outlineVariant = InputDark,
)

@Composable
fun SiapScheduleTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme

    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as Activity).window
            window.statusBarColor = colorScheme.background.toArgb()
            WindowCompat.getInsetsController(window, view).isAppearanceLightStatusBars = !darkTheme
        }
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}
