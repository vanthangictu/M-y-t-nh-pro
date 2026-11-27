package com.example.calculator

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val LightColors = lightColorScheme(
    primary = Color(0xFF0099E5),
    onPrimary = Color.White,
    primaryContainer = Color(0xFFD6EEFB),
    onPrimaryContainer = Color(0xFF003550),
    background = Color(0xFFF2F4F7),
    surface = Color.White,
    onSurface = Color(0xFF1B1F24),
    surfaceVariant = Color(0xFFEEF1F5),
    onSurfaceVariant = Color(0xFF5F6B76),
    outline = Color(0xFFCBD2DB),
    error = Color(0xFFC62828)
)

private val DarkColors = darkColorScheme(
    primary = Color(0xFF0B7CC0),
    onPrimary = Color.White,
    primaryContainer = Color(0xFF004C6E),
    onPrimaryContainer = Color(0xFFCBE6FF),
    background = Color(0xFF101418),
    surface = Color(0xFF1A1F24),
    onSurface = Color(0xFFE3E7EC),
    surfaceVariant = Color(0xFF252B31),
    onSurfaceVariant = Color(0xFFA7B0BA),
    outline = Color(0xFF3A424B),
    error = Color(0xFFFF8A80)
)

@Composable
fun AppTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = if (isSystemInDarkTheme()) DarkColors else LightColors,
        content = content
    )
}
