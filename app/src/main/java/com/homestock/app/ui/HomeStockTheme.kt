package com.homestock.app.ui

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val HomeStockColors = darkColorScheme(
    primary = Color(0xFF35D07F),
    onPrimary = Color(0xFF062014),
    secondary = Color(0xFF9FE6BF),
    onSecondary = Color(0xFF092417),
    tertiary = Color(0xFFD8B56D),
    background = Color(0xFF0B0F0E),
    onBackground = Color(0xFFF2F7F4),
    surface = Color(0xFF141A18),
    onSurface = Color(0xFFF2F7F4),
    surfaceVariant = Color(0xFF202925),
    onSurfaceVariant = Color(0xFFB7C5BD),
    error = Color(0xFFFF7777)
)

@Composable
fun HomeStockTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = HomeStockColors,
        content = content
    )
}
