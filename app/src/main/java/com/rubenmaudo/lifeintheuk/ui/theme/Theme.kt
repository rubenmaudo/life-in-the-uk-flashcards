package com.rubenmaudo.lifeintheuk.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import com.rubenmaudo.lifeintheuk.model.ThemeMode

@Immutable
data class AppExtendedColors(
    val isDark: Boolean,
    val pageBackground: Color,
    val cardSurface: Color,
    val cardBorder: Color,
    val optionSurface: Color,
    val optionBorder: Color,
    val optionBottomShadow: Color,
    val primaryAccent: Color,
    val onPrimaryAccent: Color,
    val success: Color,
    val successContainer: Color,
    val error: Color,
    val errorContainer: Color,
    val favorite: Color,
    val favoriteContainer: Color,
    val textPrimary: Color,
    val textSecondary: Color,
    val chipBackground: Color,
    val progressTrack: Color
)

// Option 2: Gamified Study (Light Mode)
val LightExtendedColors = AppExtendedColors(
    isDark = false,
    pageBackground = Color(0xFFF6F8FC),
    cardSurface = Color(0xFFFFFFFF),
    cardBorder = Color(0xFFE2E8F0),
    optionSurface = Color(0xFFFFFFFF),
    optionBorder = Color(0xFFCBD5E1),
    optionBottomShadow = Color(0xFFCBD5E1),
    primaryAccent = Color(0xFF1D4ED8),
    onPrimaryAccent = Color(0xFFFFFFFF),
    success = Color(0xFF10B981),
    successContainer = Color(0xFFECFDF5),
    error = Color(0xFFEF4444),
    errorContainer = Color(0xFFFEF2F2),
    favorite = Color(0xFFF59E0B),
    favoriteContainer = Color(0xFFFFFBEB),
    textPrimary = Color(0xFF0F172A),
    textSecondary = Color(0xFF64748B),
    chipBackground = Color(0xFFEFF6FF),
    progressTrack = Color(0xFFE2E8F0)
)

// Option 3: Night Focus (OLED Dark Mode)
val DarkExtendedColors = AppExtendedColors(
    isDark = true,
    pageBackground = Color(0xFF0B1120),
    cardSurface = Color(0xFF162032),
    cardBorder = Color(0xFF253349),
    optionSurface = Color(0xFF1C293F),
    optionBorder = Color(0xFF2D3F59),
    optionBottomShadow = Color(0xFF090E1A),
    primaryAccent = Color(0xFF38BDF8),
    onPrimaryAccent = Color(0xFF082F49),
    success = Color(0xFF34D399),
    successContainer = Color(0xFF064E3B),
    error = Color(0xFFFB7185),
    errorContainer = Color(0xFF4C0519),
    favorite = Color(0xFFFBBF24),
    favoriteContainer = Color(0xFF451A03),
    textPrimary = Color(0xFFF1F5F9),
    textSecondary = Color(0xFF94A3B8),
    chipBackground = Color(0xFF1E3A5F),
    progressTrack = Color(0xFF1E293B)
)

val LocalAppColors = staticCompositionLocalOf { LightExtendedColors }

private val LightMaterialColors = lightColorScheme(
    primary = LightExtendedColors.primaryAccent,
    onPrimary = LightExtendedColors.onPrimaryAccent,
    background = LightExtendedColors.pageBackground,
    onBackground = LightExtendedColors.textPrimary,
    surface = LightExtendedColors.cardSurface,
    onSurface = LightExtendedColors.textPrimary,
    surfaceVariant = Color(0xFFF1F5F9),
    onSurfaceVariant = LightExtendedColors.textSecondary,
    outline = LightExtendedColors.cardBorder,
    error = LightExtendedColors.error
)

private val DarkMaterialColors = darkColorScheme(
    primary = DarkExtendedColors.primaryAccent,
    onPrimary = DarkExtendedColors.onPrimaryAccent,
    background = DarkExtendedColors.pageBackground,
    onBackground = DarkExtendedColors.textPrimary,
    surface = DarkExtendedColors.cardSurface,
    onSurface = DarkExtendedColors.textPrimary,
    surfaceVariant = Color(0xFF1E293B),
    onSurfaceVariant = DarkExtendedColors.textSecondary,
    outline = DarkExtendedColors.cardBorder,
    error = DarkExtendedColors.error
)

@Composable
fun LifeInTheUKTheme(
    themeMode: ThemeMode,
    content: @Composable () -> Unit
) {
    val useDark = when (themeMode) {
        ThemeMode.DARK -> true
        ThemeMode.LIGHT -> false
        ThemeMode.SYSTEM -> isSystemInDarkTheme()
    }
    val extended = if (useDark) DarkExtendedColors else LightExtendedColors
    val colorScheme = if (useDark) DarkMaterialColors else LightMaterialColors

    CompositionLocalProvider(LocalAppColors provides extended) {
        MaterialTheme(
            colorScheme = colorScheme,
            content = content
        )
    }
}
