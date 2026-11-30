
package com.mhyddnn.mubarokappmobile.ui.theme

import androidx.compose.ui.graphics.Color

// ============================================================================
// DEEP OCEAN - LIGHT THEME
// ============================================================================

val md_primary = Color(0xFF082F49)
val md_onPrimary = Color(0xFFFFFFFF)
val md_primaryContainer = Color(0xFF082F49)
val md_onPrimaryContainer = Color(0xFFFFFFFF)

val md_secondary = Color(0xFF0369A1)
val md_onSecondary = Color(0xFFFFFFFF)
val md_secondaryContainer = Color(0xFFE0F2FE)
val md_onSecondaryContainer = Color(0xFF082F49)

val md_tertiary = Color(0xFF0F766E)
val md_onTertiary = Color(0xFFFFFFFF)
val md_tertiaryContainer = Color(0xFFCCFBF1)
val md_onTertiaryContainer = Color(0xFF134E4A)

val md_error = Color(0xFFB91C1C)
val md_onError = Color(0xFFFFFFFF)
val md_errorContainer = Color(0xFFFEE2E2)
val md_onErrorContainer = Color(0xFF7F1D1D)

val md_background = Color(0xFFF8FAFC)
val md_onBackground = Color(0xFF0F172A)

val md_surface = Color(0xFFFFFFFF)
val md_onSurface = Color(0xFF0F172A)

val md_surfaceVariant = Color(0xFFEAF1F6)
val md_onSurfaceVariant = Color(0xFF334155)

val md_outline = Color(0xFF64748B)
val md_outlineVariant = Color(0xFFCBD5E1)

val md_inversePrimary = Color(0xFF7DD3FC)

// ============================================================================
// DEEP OCEAN - DARK THEME
// ============================================================================

val md_primary_dark = Color(0xFF7DD3FC)
val md_onPrimary_dark = Color(0xFF082F49)
val md_primaryContainer_dark = Color(0xFF164E63)
val md_onPrimaryContainer_dark = Color(0xFFE0F2FE)

val md_secondary_dark = Color(0xFF38BDF8)
val md_onSecondary_dark = Color(0xFF082F49)
val md_secondaryContainer_dark = Color(0xFF164E63)
val md_onSecondaryContainer_dark = Color(0xFFE0F2FE)

val md_tertiary_dark = Color(0xFF5EEAD4)
val md_onTertiary_dark = Color(0xFF134E4A)
val md_tertiaryContainer_dark = Color(0xFF115E59)
val md_onTertiaryContainer_dark = Color(0xFFCCFBF1)

val md_error_dark = Color(0xFFFCA5A5)
val md_onError_dark = Color(0xFF7F1D1D)
val md_errorContainer_dark = Color(0xFF991B1B)
val md_onErrorContainer_dark = Color(0xFFFEE2E2)

val md_background_dark = Color(0xFF071A2B)
val md_onBackground_dark = Color(0xFFE2E8F0)

val md_surface_dark = Color(0xFF0B2238)
val md_onSurface_dark = Color(0xFFF1F5F9)

val md_surfaceVariant_dark = Color(0xFF18354D)
val md_onSurfaceVariant_dark = Color(0xFFCBD5E1)

val md_outline_dark = Color(0xFF94A3B8)
val md_outlineVariant_dark = Color(0xFF334E68)

val md_inversePrimary_dark = Color(0xFF0369A1)

// ============================================================================
// APP COLORS
// ============================================================================

data class AppColors(
    val primary: Color,
    val onPrimary: Color,
    val primaryContainer: Color,
    val onPrimaryContainer: Color,
    val background: Color,
    val onBackground: Color,
    val surface: Color,
    val onSurface: Color,
    val onSurfaceVariant: Color,
    val outline: Color,
    val outlineVariant: Color,
    val error: Color,
    val onError: Color,
    val scrim: Color,
)

val LightAppColors = AppColors(
    primary = md_primary,
    onPrimary = md_onPrimary,
    primaryContainer = md_primaryContainer,
    onPrimaryContainer = md_onPrimaryContainer,
    background = md_background,
    onBackground = md_onBackground,
    surface = md_surface,
    onSurface = md_onSurface,
    onSurfaceVariant = md_onSurfaceVariant,
    outline = md_outline,
    outlineVariant = md_outlineVariant,
    error = md_error,
    onError = md_onError,
    scrim = Color.Black,
)

val DarkAppColors = AppColors(
    primary = md_primary_dark,
    onPrimary = md_onPrimary_dark,
    primaryContainer = md_primaryContainer_dark,
    onPrimaryContainer = md_onPrimaryContainer_dark,
    background = md_background_dark,
    onBackground = md_onBackground_dark,
    surface = md_surface_dark,
    onSurface = md_onSurface_dark,
    onSurfaceVariant = md_onSurfaceVariant_dark,
    outline = md_outline_dark,
    outlineVariant = md_outlineVariant_dark,
    error = md_error_dark,
    onError = md_onError_dark,
    scrim = Color.Black,
)

// ============================================================================
// STATUS COLORS
// ============================================================================

data class StatusToneColors(
    val container: Color,
    val content: Color,
)

data class StatusPalette(
    val neutral: StatusToneColors,
    val info: StatusToneColors,
    val success: StatusToneColors,
    val warning: StatusToneColors,
    val danger: StatusToneColors,
)

val LightStatusPalette = StatusPalette(
    neutral = StatusToneColors(
        Color(0xFFE2E8F0),
        Color(0xFF334155),
    ),
    info = StatusToneColors(
        Color(0xFFDBEAFE),
        Color(0xFF1E40AF),
    ),
    success = StatusToneColors(
        Color(0xFFD1FAE5),
        Color(0xFF065F46),
    ),
    warning = StatusToneColors(
        Color(0xFFFEF3C7),
        Color(0xFF92400E),
    ),
    danger = StatusToneColors(
        Color(0xFFFEE2E2),
        Color(0xFF991B1B),
    ),
)

val DarkStatusPalette = StatusPalette(
    neutral = StatusToneColors(
        Color(0xFF334155),
        Color(0xFFE2E8F0),
    ),
    info = StatusToneColors(
        Color(0xFF1E3A8A),
        Color(0xFFBFDBFE),
    ),
    success = StatusToneColors(
        Color(0xFF064E3B),
        Color(0xFFA7F3D0),
    ),
    warning = StatusToneColors(
        Color(0xFF78350F),
        Color(0xFFFDE68A),
    ),
    danger = StatusToneColors(
        Color(0xFF7F1D1D),
        Color(0xFFFECACA),
    ),
)
