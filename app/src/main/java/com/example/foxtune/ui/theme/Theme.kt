package com.example.foxtune.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val FoxTuneColorScheme =
    darkColorScheme(
        primary = FoxOrange,
        onPrimary = Color.Black,
        background = AmoledBlack,
        onBackground = TextPrimary,
        surface = SurfaceDark,
        onSurface = TextPrimary,
        surfaceVariant = SurfaceElevated,
        onSurfaceVariant = TextSecondary,
        error = ErrorDestructive,
        onError = TextPrimary,
    )

@Composable
fun FoxTuneTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = FoxTuneColorScheme,
        typography = Typography,
        content = content,
    )
}
