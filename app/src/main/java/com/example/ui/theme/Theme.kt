package com.example.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import com.example.model.MonetPalette
import com.example.model.SystemFont

@Composable
fun DayDreamOSTheme(
    monetPalette: MonetPalette = MonetPalette.DREAM_LAVENDER,
    pitchBlack: Boolean = false,
    darkTheme: Boolean = true,
    systemFont: SystemFont = SystemFont.OUTFIT,
    content: @Composable () -> Unit
) {
    val bg = if (pitchBlack) PitchBlack else DayDreamDarkBg
    val surface = if (pitchBlack) PitchBlackSurface else DayDreamSurface
    val surfaceVar = if (pitchBlack) PitchBlackCard else DayDreamSurfaceVariant

    val darkScheme = darkColorScheme(
        primary = monetPalette.primary,
        secondary = monetPalette.secondary,
        tertiary = monetPalette.accent,
        background = bg,
        surface = surface,
        surfaceVariant = surfaceVar,
        onPrimary = Color.White,
        onSecondary = Color.White,
        onTertiary = Color.White,
        onBackground = DayDreamTextPrimary,
        onSurface = DayDreamTextPrimary,
        onSurfaceVariant = DayDreamTextSecondary,
        outline = surfaceVar
    )

    val lightScheme = lightColorScheme(
        primary = monetPalette.primary,
        secondary = monetPalette.secondary,
        tertiary = monetPalette.accent,
        background = Color(0xFFF8F7FC),
        surface = Color(0xFFFFFFFF),
        surfaceVariant = Color(0xFFECEAF4),
        onPrimary = Color.White,
        onSecondary = Color.White,
        onTertiary = Color.White,
        onBackground = Color(0xFF1D1B26),
        onSurface = Color(0xFF1D1B26),
        onSurfaceVariant = Color(0xFF565363),
        outline = Color(0xFFD4D0E3)
    )

    val colorScheme = if (darkTheme) darkScheme else lightScheme
    val typography = getAppTypography(systemFont)

    MaterialTheme(
        colorScheme = colorScheme,
        typography = typography,
        content = content
    )
}
