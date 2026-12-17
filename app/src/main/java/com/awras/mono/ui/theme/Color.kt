package com.awras.mono.ui.theme

import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.ui.graphics.Color

// =====================================================
// MONOCHROMATIC COLOR SYSTEM
// Neutral foundation + 2 accent colors
// =====================================================

data class AppColors(
    // Backgrounds
    val background: Color,
    val backgroundSecondary: Color,
    val backgroundTertiary: Color,

    // Surfaces
    val surface: Color,
    val surfaceSecondary: Color,
    val surfaceTertiary: Color,
    val surfaceElevated: Color,
    val surfaceSunken: Color,

    // Text
    val textPrimary: Color,
    val textSecondary: Color,
    val textTertiary: Color,
    val textDisabled: Color,
    val textInverse: Color,

    // Icons
    val iconPrimary: Color,
    val iconSecondary: Color,
    val iconTertiary: Color,

    // Borders & Dividers
    val border: Color,
    val borderSubtle: Color,
    val borderStrong: Color,
    val borderFocused: Color,

    // Interactive
    val primary: Color,
    val onPrimary: Color,
    val primaryHover: Color,
    val primaryPressed: Color,

    val secondary: Color,
    val onSecondary: Color,

    val disabled: Color,
    val onDisabled: Color,

    val focusRing: Color,
    val selection: Color,
    val onSelection: Color,

    // Overlays
    val scrim: Color,
    val hoverOverlay: Color,
    val pressedOverlay: Color,

    // ACCENT 01 — VIBRANT ORANGE
    val accentPrimary: Color,
    val accentPrimaryContainer: Color,
    val onAccentPrimary: Color,

    // ACCENT 02 — REFINED TEAL
    val accentSecondary: Color,
    val accentSecondaryContainer: Color,
    val onAccentSecondary: Color,
)

// =====================================================
// LIGHT THEME
// =====================================================

val LightColors = AppColors(

    // Backgrounds
    background = Color(0xFFFFFFFF),
    backgroundSecondary = Color(0xFFFAFAFA),
    backgroundTertiary = Color(0xFFF7F7F7),

    // Surfaces (closer to background)
    surface = Color(0xFFFAFAFA),
    surfaceSecondary = Color(0xFFF5F5F5),
    surfaceTertiary = Color(0xFFEEEEEE),
    surfaceElevated = Color(0xFFFFFFFF),
    surfaceSunken = Color(0xFFF0F0F0),

    // Text
    textPrimary = Color(0xFF171717),
    textSecondary = Color(0xFF737373),
    textTertiary = Color(0xFFA3A3A3),
    textDisabled = Color(0xFFBDBDBD),
    textInverse = Color(0xFFFFFFFF),

    // Icons
    iconPrimary = Color(0xFF262626),
    iconSecondary = Color(0xFF737373),
    iconTertiary = Color(0xFFA3A3A3),

    // Borders & Dividers
    border = Color(0xFFEBEBEB),
    borderSubtle = Color(0xFFF0F0F0),
    borderStrong = Color(0xFFD4D4D4),
    borderFocused = Color(0xFF262626),

    // Interactive
    primary = Color(0xFF171717),
    onPrimary = Color(0xFFFFFFFF),
    primaryHover = Color(0xFF262626),
    primaryPressed = Color(0xFF404040),

    secondary = Color(0xFFF2F2F2),
    onSecondary = Color(0xFF171717),

    disabled = Color(0xFFEEEEEE),
    onDisabled = Color(0xFFA3A3A3),

    focusRing = Color(0xFF525252),
    selection = Color(0xFFFFEAD5),
    onSelection = Color(0xFFC2410C),

    // Overlays
    scrim = Color(0xFF000000),
    hoverOverlay = Color(0x08000000),
    pressedOverlay = Color(0x12000000),

    // Accent 01 — Vibrant Orange (From Home Screen User Name Gradient)
    accentPrimary = Color(0xFFFF9900),
    accentPrimaryContainer = Color(0xFFFFF7ED),
    onAccentPrimary = Color(0xFFFFFFFF),

    // Accent 02 — Teal
    accentSecondary = Color(0xFF0D9488),
    accentSecondaryContainer = Color(0xFFF0FDFA),
    onAccentSecondary = Color(0xFFFFFFFF),
)

// =====================================================
// DARK THEME
// =====================================================

val DarkColors = AppColors(

    // Backgrounds
    background = Color(0xFF0C0C0C),
    backgroundSecondary = Color(0xFF101012),
    backgroundTertiary = Color(0xFF141416),

    // Surfaces (closer to background for seamless blend)
    surface = Color(0xFF121214),
    surfaceSecondary = Color(0xFF161618),
    surfaceTertiary = Color(0xFF1B1B1E),
    surfaceElevated = Color(0xFF1F1F22),
    surfaceSunken = Color(0xFF080808),

    // Text
    textPrimary = Color(0xFFF0F0EF),
    textSecondary = Color(0xFFA0A0A0),
    textTertiary = Color(0xFF777777),
    textDisabled = Color(0xFF525252),
    textInverse = Color(0xFF171717),

    // Icons
    iconPrimary = Color(0xFFF0F0EF),
    iconSecondary = Color(0xFFA0A0A0),
    iconTertiary = Color(0xFF777777),

    // Borders & Dividers
    border = Color(0xFF222225),
    borderSubtle = Color(0xFF1A1A1D),
    borderStrong = Color(0xFF3A3A3E),
    borderFocused = Color(0xFFA3A3A3),

    // Interactive
    primary = Color(0xFFFDFDFD),
    onPrimary = Color(0xFF171717),
    primaryHover = Color(0xFFE5E5E5),
    primaryPressed = Color(0xFFD4D4D4),

    secondary = Color(0xFF161618),
    onSecondary = Color(0xFFF0F0EF),

    disabled = Color(0xFF161618),
    onDisabled = Color(0xFF777777),

    focusRing = Color(0xFFA3A3A3),
    selection = Color(0xFF451A03),
    onSelection = Color(0xFFFFD8A8),

    // Overlays
    scrim = Color(0xFF000000),
    hoverOverlay = Color(0x0AFFFFFF),
    pressedOverlay = Color(0x14FFFFFF),

    // Accent 01 — Vibrant Orange (From Home Screen User Name Gradient)
    accentPrimary = Color(0xFFFF9900),
    accentPrimaryContainer = Color(0xFF2A1500),
    onAccentPrimary = Color(0xFF0C0C0C),

    // Accent 02 — Teal
    accentSecondary = Color(0xFF2DD4BF),
    accentSecondaryContainer = Color(0xFF12302D),
    onAccentSecondary = Color(0xFF0C0C0C),
)

// Legacy / Signal compatibility aliases
val SignalGreen = Color(0xFF10A37F)
val SignalGreenPulse = Color(0xFF00FF66)
val SignalOrange = DarkColors.accentPrimary
val SignalError = Color(0xFFFF453A)

// Material 3 Color Schemes derived from AppColors
val DatumDarkColorScheme = darkColorScheme(
    background = DarkColors.background,
    surface = DarkColors.surface,
    surfaceVariant = DarkColors.surfaceSecondary,
    onSurfaceVariant = DarkColors.textPrimary,
    secondaryContainer = DarkColors.surfaceTertiary,
    onSecondaryContainer = DarkColors.textPrimary,
    onBackground = DarkColors.textPrimary,
    onSurface = DarkColors.textPrimary,
    outline = DarkColors.border,
    primary = DarkColors.primary,
    onPrimary = DarkColors.onPrimary,
    secondary = DarkColors.secondary,
    onSecondary = DarkColors.onSecondary,
    tertiary = DarkColors.textTertiary,
    primaryContainer = DarkColors.accentPrimary,
    onPrimaryContainer = DarkColors.onAccentPrimary,
    scrim = DarkColors.scrim,
)

val DatumLightColorScheme = lightColorScheme(
    background = LightColors.background,
    surface = LightColors.surface,
    surfaceVariant = LightColors.surfaceSecondary,
    onSurfaceVariant = LightColors.textPrimary,
    secondaryContainer = LightColors.surfaceTertiary,
    onSecondaryContainer = LightColors.textPrimary,
    onBackground = LightColors.textPrimary,
    onSurface = LightColors.textPrimary,
    outline = LightColors.border,
    primary = LightColors.primary,
    onPrimary = LightColors.onPrimary,
    secondary = LightColors.secondary,
    onSecondary = LightColors.onSecondary,
    tertiary = LightColors.textTertiary,
    primaryContainer = LightColors.accentPrimary,
    onPrimaryContainer = LightColors.onAccentPrimary,
    scrim = LightColors.scrim,
)
