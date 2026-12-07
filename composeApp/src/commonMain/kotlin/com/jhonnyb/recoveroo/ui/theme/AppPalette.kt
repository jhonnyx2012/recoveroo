package com.jhonnyb.recoveroo.ui.theme

import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color

@Immutable
data class AppPalette(
    val isDark: Boolean,
    val canvas: Color,
    val surface: Color,
    val surfaceVariant: Color,
    val border: Color,
    val primary: Color,
    val primarySoft: Color,
    val onPrimary: Color,
    val secondary: Color,
    val secondarySoft: Color,
    val textPrimary: Color,
    val textMuted: Color,
    val textHint: Color,
    val figureBody: Color,
    val figureBack: Color,
    val figureOutline: Color,
    val figureShadow: Color,
    val matFill: Color,
)

val LightAppPalette = AppPalette(
    isDark = false,
    canvas = Color(0xFFECEFED),
    surface = Color(0xFFE1E8E5),
    surfaceVariant = Color(0xFFD5DFDC),
    border = Color(0xFFC2D0CC),
    primary = Color(0xFF1F5B5E),
    primarySoft = Color(0xFFCEE6E6),
    onPrimary = Color(0xFFFFFFFF),
    secondary = Color(0xFFB85D3B),
    secondarySoft = Color(0xFFF4DCD2),
    textPrimary = Color(0xFF141E1F),
    textMuted = Color(0xFF3E4F50),
    textHint = Color(0xFF687A7C),
    figureBody = Color(0xFF8A9696),
    figureBack = Color(0xFFB2BCBC),
    figureOutline = Color(0xFF738080),
    figureShadow = Color(0x1A1C2526),
    matFill = Color(0x471F5B5E),
)

val DarkAppPalette = AppPalette(
    isDark = true,
    canvas = Color(0xFF232E30),
    surface = Color(0xFF2F3C3F),
    surfaceVariant = Color(0xFF3B4A4D),
    border = Color(0xFF4B5D60),
    primary = Color(0xFF86CFD1),
    primarySoft = Color(0xFF264346),
    onPrimary = Color(0xFF101D1E),
    secondary = Color(0xFFF0AC90),
    secondarySoft = Color(0xFF4A372F),
    textPrimary = Color(0xFFF5F8F7),
    textMuted = Color(0xFFB7C7C8),
    textHint = Color(0xFF7C8F91),
    figureBody = Color(0xFFCFD7D7),
    figureBack = Color(0xFF869494),
    figureOutline = Color(0xFF556666),
    figureShadow = Color(0x38121A1B),
    matFill = Color(0x5786CFD1),
)

val LocalAppPalette = staticCompositionLocalOf { LightAppPalette }
