package com.homestock.app.ui

import android.app.Activity
import android.content.Context
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import androidx.core.view.WindowCompat

data class HomeStockPalette(
    val paper: Color,
    val surface: Color,
    val ink: Color,
    val secondaryText: Color,
    val stock: Color,
    val onStock: Color,
    val warning: Color,
    val danger: Color,
    val onDanger: Color,
    val divider: Color,
    val selectedNav: Color,
    val darkTheme: Boolean
)

val LocalHomeStockPalette = staticCompositionLocalOf {
    lightPalette()
}

fun lightPalette() = HomeStockPalette(
    paper = Color(0xFFF6F3EC),
    surface = Color(0xFFFFFCF7),
    ink = Color(0xFF1C1915),
    secondaryText = Color(0xFF5C564E),
    stock = Color(0xFF2F6B4F),
    onStock = Color(0xFFFFFFFF),
    warning = Color(0xFF8A5A12),
    danger = Color(0xFF9C2F2F),
    onDanger = Color(0xFFFFFFFF),
    divider = Color(0xFF5C564E),
    selectedNav = Color(0xFFD7E6DC),
    darkTheme = false
)

fun darkPalette() = HomeStockPalette(
    paper = Color(0xFF161410),
    surface = Color(0xFF221F1A),
    ink = Color(0xFFF6F3EC),
    secondaryText = Color(0xFFC9D2CB),
    stock = Color(0xFF7DCAA0),
    onStock = Color(0xFF161410),
    warning = Color(0xFFE0B15A),
    danger = Color(0xFFE08A84),
    onDanger = Color(0xFF161410),
    divider = Color(0xFFC9D2CB),
    selectedNav = Color(0xFF2C3A32),
    darkTheme = true
)

private val LightColors = lightColorScheme(
    primary = Color(0xFF2F6B4F),
    onPrimary = Color(0xFFFFFFFF),
    secondary = Color(0xFF2F6B4F),
    onSecondary = Color(0xFFFFFFFF),
    background = Color(0xFFF6F3EC),
    onBackground = Color(0xFF1C1915),
    surface = Color(0xFFFFFCF7),
    onSurface = Color(0xFF1C1915),
    surfaceVariant = Color(0xFFEFEAE0),
    onSurfaceVariant = Color(0xFF5C564E),
    outline = Color(0xFF5C564E),
    error = Color(0xFF9C2F2F),
    onError = Color(0xFFFFFFFF)
)

private val DarkColors = darkColorScheme(
    primary = Color(0xFF7DCAA0),
    onPrimary = Color(0xFF161410),
    secondary = Color(0xFF7DCAA0),
    onSecondary = Color(0xFF161410),
    background = Color(0xFF161410),
    onBackground = Color(0xFFF6F3EC),
    surface = Color(0xFF221F1A),
    onSurface = Color(0xFFF6F3EC),
    surfaceVariant = Color(0xFF2A261F),
    onSurfaceVariant = Color(0xFFC9D2CB),
    outline = Color(0xFFC9D2CB),
    error = Color(0xFFE08A84),
    onError = Color(0xFF161410)
)

fun resolveHomeStockFontFamily(context: Context): FontFamily {
    val regular = context.resources.getIdentifier("vazirmatn_regular", "font", context.packageName)
    val medium = context.resources.getIdentifier("vazirmatn_medium", "font", context.packageName)
    val semibold = context.resources.getIdentifier("vazirmatn_semibold", "font", context.packageName)
    val bold = context.resources.getIdentifier("vazirmatn_bold", "font", context.packageName)
    if (regular == 0) return FontFamily.SansSerif
    val fonts = buildList {
        add(Font(regular, FontWeight.Normal))
        if (medium != 0) add(Font(medium, FontWeight.Medium))
        if (semibold != 0) add(Font(semibold, FontWeight.SemiBold))
        if (bold != 0) add(Font(bold, FontWeight.Bold))
    }
    return FontFamily(fonts)
}

private fun homeStockTypography(family: FontFamily) = Typography(
    displaySmall = TextStyle(
        fontFamily = family,
        fontWeight = FontWeight.SemiBold,
        fontSize = 28.sp,
        lineHeight = 36.sp,
        letterSpacing = 0.sp
    ),
    headlineSmall = TextStyle(
        fontFamily = family,
        fontWeight = FontWeight.SemiBold,
        fontSize = 22.sp,
        lineHeight = 30.sp,
        letterSpacing = 0.sp
    ),
    titleLarge = TextStyle(
        fontFamily = family,
        fontWeight = FontWeight.SemiBold,
        fontSize = 20.sp,
        lineHeight = 28.sp,
        letterSpacing = 0.sp
    ),
    titleMedium = TextStyle(
        fontFamily = family,
        fontWeight = FontWeight.Medium,
        fontSize = 16.sp,
        lineHeight = 24.sp,
        letterSpacing = 0.sp
    ),
    bodyLarge = TextStyle(
        fontFamily = family,
        fontWeight = FontWeight.Normal,
        fontSize = 16.sp,
        lineHeight = 24.sp,
        letterSpacing = 0.sp
    ),
    bodyMedium = TextStyle(
        fontFamily = family,
        fontWeight = FontWeight.Normal,
        fontSize = 16.sp,
        lineHeight = 24.sp,
        letterSpacing = 0.sp
    ),
    bodySmall = TextStyle(
        fontFamily = family,
        fontWeight = FontWeight.Normal,
        fontSize = 14.sp,
        lineHeight = 20.sp,
        letterSpacing = 0.sp
    ),
    labelLarge = TextStyle(
        fontFamily = family,
        fontWeight = FontWeight.Medium,
        fontSize = 16.sp,
        lineHeight = 22.sp,
        letterSpacing = 0.sp
    ),
    labelMedium = TextStyle(
        fontFamily = family,
        fontWeight = FontWeight.Medium,
        fontSize = 14.sp,
        lineHeight = 20.sp,
        letterSpacing = 0.sp
    ),
    labelSmall = TextStyle(
        fontFamily = family,
        fontWeight = FontWeight.Medium,
        fontSize = 14.sp,
        lineHeight = 20.sp,
        letterSpacing = 0.sp
    )
)

@Composable
fun HomeStockTheme(
    darkTheme: Boolean,
    content: @Composable () -> Unit
) {
    val context = LocalContext.current
    val family = resolveHomeStockFontFamily(context)
    val palette = if (darkTheme) darkPalette() else lightPalette()
    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as Activity).window
            WindowCompat.getInsetsController(window, view).apply {
                isAppearanceLightStatusBars = !darkTheme
                isAppearanceLightNavigationBars = !darkTheme
            }
        }
    }
    CompositionLocalProvider(LocalHomeStockPalette provides palette) {
        MaterialTheme(
            colorScheme = if (darkTheme) DarkColors else LightColors,
            typography = homeStockTypography(family),
            content = content
        )
    }
}
