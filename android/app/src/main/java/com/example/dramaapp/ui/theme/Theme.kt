package com.example.dramaapp.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val AppleLightColorScheme = lightColorScheme(
    primary = AppleBlue,
    secondary = AppleBlueDark,
    tertiary = AppleBlue,
    background = AppleBackground,
    surface = AppleCardBackground,
    onPrimary = Color.White,
    onSecondary = Color.White,
    onTertiary = Color.White,
    onBackground = AppleTextPrimary,
    onSurface = AppleTextPrimary,
    error = AppleRed,
    onError = Color.White
)

@Composable
fun DramaAppTheme(
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = AppleLightColorScheme,
        typography = AppTypography,
        content = content
    )
}
