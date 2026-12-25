package com.example.ui.theme

import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.Color

// macOS Sequoia / Sonoma Palette
val MacBlue = Color(0xFF0A84FF)
val MacBlueLight = Color(0xFF007AFF)
val MacIndigo = Color(0xFF5E5CE6)
val MacTeal = Color(0xFF64D2FF)
val MacGreen = Color(0xFF30D158)
val MacOrange = Color(0xFFFF9F0A)
val MacPink = Color(0xFFFF375F)
val MacPurple = Color(0xFFBF5AF2)
val MacYellow = Color(0xFFFFD60A)

// Window Traffic Light Controls
val TrafficRed = Color(0xFFFF5F57)
val TrafficRedBorder = Color(0xFFE0443E)
val TrafficYellow = Color(0xFFFEBC2E)
val TrafficYellowBorder = Color(0xFFDEA123)
val TrafficGreen = Color(0xFF28C840)
val TrafficGreenBorder = Color(0xFF1AAB29)

// Light Glass Palette
val LightSurface = Color(0xFFF6F7FB)
val LightSurfaceVariant = Color(0xFFE9ECF4)
val LightOnSurface = Color(0xFF12151E)
val LightOnSurfaceMuted = Color(0xFF5B6275)

// Dark Glass Palette
val DarkSurface = Color(0xFF141824)
val DarkSurfaceVariant = Color(0xFF1F2535)
val DarkOnSurface = Color(0xFFF5F7FC)
val DarkOnSurfaceMuted = Color(0xFFA7B0C6)

@Immutable
data class MacGlassColors(
    val isDark: Boolean,
    val menuBarSurface: Color,
    val menuBarBorder: Color,
    val menuBarText: Color,
    val dockSurface: Color,
    val dockBorder: Color,
    val windowSurface: Color,
    val windowHeaderSurface: Color,
    val windowSidebarSurface: Color,
    val windowBorder: Color,
    val windowShadow: Color,
    val popoverSurface: Color,
    val popoverBorder: Color,
    val widgetSurface: Color,
    val widgetBorder: Color,
    val tileSurface: Color,
    val tileActiveSurface: Color,
    val textPrimary: Color,
    val textSecondary: Color,
    val divider: Color,
    val accent: Color,
    val desktopLabelShadow: Color,
)

val DarkMacGlassColors = MacGlassColors(
    isDark = true,
    menuBarSurface = Color(0x9E101420),
    menuBarBorder = Color(0x28FFFFFF),
    menuBarText = Color(0xFFF5F7FC),
    dockSurface = Color(0x8A181D2B),
    dockBorder = Color(0x36FFFFFF),
    windowSurface = Color(0xEB1A1F2E),
    windowHeaderSurface = Color(0xF5212738),
    windowSidebarSurface = Color(0xCC141925),
    windowBorder = Color(0x30FFFFFF),
    windowShadow = Color(0x80000000),
    popoverSurface = Color(0xDF1B2030),
    popoverBorder = Color(0x36FFFFFF),
    widgetSurface = Color(0x80131927),
    widgetBorder = Color(0x30FFFFFF),
    tileSurface = Color(0x22FFFFFF),
    tileActiveSurface = Color(0xFF0A84FF),
    textPrimary = Color(0xFFF5F7FC),
    textSecondary = Color(0xFFAEB7CC),
    divider = Color(0x22FFFFFF),
    accent = MacBlue,
    desktopLabelShadow = Color(0xB8000000),
)

val LightMacGlassColors = MacGlassColors(
    isDark = false,
    menuBarSurface = Color(0xA6F7F8FC),
    menuBarBorder = Color(0x45FFFFFF),
    menuBarText = Color(0xFF141824),
    dockSurface = Color(0x99EEF1F8),
    dockBorder = Color(0xA0FFFFFF),
    windowSurface = Color(0xF2FFFFFF),
    windowHeaderSurface = Color(0xF7F1F3F8),
    windowSidebarSurface = Color(0xE8EAEFF7),
    windowBorder = Color(0x30000000),
    windowShadow = Color(0x42000000),
    popoverSurface = Color(0xE8F3F5FA),
    popoverBorder = Color(0x88FFFFFF),
    widgetSurface = Color(0x9EFFFFFF),
    widgetBorder = Color(0x99FFFFFF),
    tileSurface = Color(0x180F172A),
    tileActiveSurface = Color(0xFF007AFF),
    textPrimary = Color(0xFF131722),
    textSecondary = Color(0xFF565E72),
    divider = Color(0x18000000),
    accent = MacBlueLight,
    desktopLabelShadow = Color(0xA6000000),
)
