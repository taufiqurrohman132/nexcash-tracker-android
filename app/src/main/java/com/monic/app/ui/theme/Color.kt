package com.monic.app.ui.theme

import androidx.compose.ui.graphics.Color

// ===============================
// Primary / Brand
// ===============================
val SecondaryIndigoPurple = Color(0xFF7C6FE0)
val PrimaryBlue = Color(0xFF003DFF)
val PrimaryBlueDisable = Color(0xFF809EFF)
val SecondaryDeepPurple = Color(0xFF001147)

val LightBlue = Color(0xFFEBEFFF)
val LightPurpleLavender = Color(0xFFE8E6F7)

/** Alias untuk kompatibilitas */
val PrimaryCyan = PrimaryBlue
val PrimaryCyanDisable = PrimaryBlueDisable
val LightCyan = LightBlue

// ===============================
// Semantic Colors
// ===============================
val SuccessGreen = Color(0xFF29E700)
val DangerRed = Color(0xFFEF4444)
val WarningAmber = Color(0xFFF59E0B)
val InfoCyan = Color(0xFF00C9E0)

// ===============================
// Neutral / Gray Scale
// ===============================
val BackgroundLight = Color(0xFFF4F6F9)
val SurfaceWhite = Color(0xFFFFFFFF)
val BorderGray = Color(0xFFE5E7EB)

val TextPrimary = Color(0xFF111827)
val TextSecondary = Color(0xFF6B7280)
val TextTertiary = Color(0xFF9CA3AF)

// ===============================
// Category Accent Colors
// ===============================
val AccentCyan = Color(0xFF00C9E0)
val AccentBlue = Color(0xFF3B82F6)
val AccentTealGreen = Color(0xFF10B981)
val AccentYelalow = Color(0xFFF59E0B)
val AccentCoral = Color(0xFFF97316)

// ===============================
// Theme Accent Colors (ThemeColorSheet)
// ===============================
val AccentEmerald = Color(0xFF059669)
val AccentViolet = Color(0xFF7C3AED)
val AccentSunsetCoral = Color(0xFFEA580C)
val AccentTeal = Color(0xFF0D9488)
val AccentAmber = Color(0xFFD97706)
val AccentRose = Color(0xFFE11D48)
val AccentIndigo = Color(0xFF4F46E5)

// Primary
val md_theme_light_primary = Color(0xFF003DFF)
val md_theme_light_onPrimary = Color(0xFFFFFFFF)
val md_theme_light_primaryContainer = Color(0xFFE5EBFF)
val md_theme_light_onPrimaryContainer = Color(0xFF001147)

// Secondary (dituakan sedikit supaya kontras)
val md_theme_light_secondary = Color(0xFF6A5CD6)
val md_theme_light_onSecondary = Color(0xFFFFFFFF)
val md_theme_light_secondaryContainer = Color(0xFFE8E6F7)
val md_theme_light_onSecondaryContainer = Color(0xFF1E1650)

// Tertiary (cyan, pakai sebagai fill, bukan teks/ikon di atas putih)
val md_theme_light_tertiary = Color(0xFF00C9E0)
val md_theme_light_onTertiary = Color(0xFF001F24)
val md_theme_light_tertiaryContainer = Color(0xFFD0F6FB)
val md_theme_light_onTertiaryContainer = Color(0xFF001F24)

// Error (dituakan supaya kontras dengan teks putih)
val md_theme_light_error = Color(0xFFDC2626)
val md_theme_light_onError = Color(0xFFFFFFFF)
val md_theme_light_errorContainer = Color(0xFFFDE2E2)
val md_theme_light_onErrorContainer = Color(0xFF7F1D1D)

// Background & Surface
val md_theme_light_background = Color(0xFFF4F6F9)
val md_theme_light_onBackground = Color(0xFF111827)
val md_theme_light_surface = Color(0xFFFFFFFF)
val md_theme_light_onSurface = Color(0xFF111827)
val md_theme_light_surfaceVariant = Color(0xFFF3F4F6)
val md_theme_light_onSurfaceVariant = Color(0xFF4B5563)

// Outline (outline dinaikkan kontrasnya untuk border text field)
val md_theme_light_outline = Color(0xFF6B7280)
val md_theme_light_outlineVariant = Color(0xFFE5E7EB)

// Inverse
val md_theme_light_inverseOnSurface = Color(0xFFF9FAFB)
val md_theme_light_inverseSurface = Color(0xFF1F2937)
val md_theme_light_inversePrimary = Color(0xFF8AA4FF)

// Lainnya
val md_theme_light_surfaceTint = Color(0xFF003DFF)
val md_theme_light_scrim = Color(0xFF000000)

// Tidak masuk ColorScheme, dipakai manual di Modifier.shadow()
val md_theme_light_shadow = Color(0xFF000000)

// Surface container (baru)
val md_theme_light_surfaceDim = Color(0xFFD9DCE3)
val md_theme_light_surfaceBright = Color(0xFFFFFFFF)
val md_theme_light_surfaceContainerLowest = Color(0xFFFFFFFF)
val md_theme_light_surfaceContainerLow = Color(0xFFF8FAFC)
val md_theme_light_surfaceContainer = Color(0xFFF3F4F6)
val md_theme_light_surfaceContainerHigh = Color(0xFFE9ECF1)
val md_theme_light_surfaceContainerHighest = Color(0xFFE5E7EB)


// DARK ==========================
// Primary
val md_theme_dark_primary = Color(0xFF8AA4FF)
val md_theme_dark_onPrimary = Color(0xFF001147)
val md_theme_dark_primaryContainer = Color(0xFF14275E)
val md_theme_dark_onPrimaryContainer = Color(0xFFDDE4FF)

// Secondary
val md_theme_dark_secondary = Color(0xFFB4ABF2)
val md_theme_dark_onSecondary = Color(0xFF2A2068)
val md_theme_dark_secondaryContainer = Color(0xFF433A8F)
val md_theme_dark_onSecondaryContainer = Color(0xFFE8E6F7)

// Tertiary
val md_theme_dark_tertiary = Color(0xFF4DDCEE)
val md_theme_dark_onTertiary = Color(0xFF00363D)
val md_theme_dark_tertiaryContainer = Color(0xFF004F58)
val md_theme_dark_onTertiaryContainer = Color(0xFFB2F0F7)

// Error
val md_theme_dark_error = Color(0xFFFFB4AB)
val md_theme_dark_onError = Color(0xFF690005)
val md_theme_dark_errorContainer = Color(0xFF93000A)
val md_theme_dark_onErrorContainer = Color(0xFFFFDAD6)

// Background & Surface
val md_theme_dark_background = Color(0xFF0A0F1A)
val md_theme_dark_surface = Color(0xFF141C2B)
val md_theme_dark_onBackground = Color(0xFFF9FAFB)
val md_theme_dark_onSurface = Color(0xFFF9FAFB)
val md_theme_dark_surfaceVariant = Color(0xFF1F2937)
val md_theme_dark_onSurfaceVariant = Color(0xFF9CA3AF)

// Outline
val md_theme_dark_outline = Color(0xFF6B7280)
val md_theme_dark_outlineVariant = Color(0xFF374151)

// Inverse
val md_theme_dark_inverseOnSurface = Color(0xFF111827)
val md_theme_dark_inverseSurface = Color(0xFFF3F4F6)
val md_theme_dark_inversePrimary = Color(0xFF003DFF)

// Lainnya
val md_theme_dark_surfaceTint = Color(0xFF8AA4FF)
val md_theme_dark_scrim = Color(0xFF000000)
val md_theme_dark_shadow = Color(0xFF000000)

// Surface container (baru)
val md_theme_dark_surfaceDim = Color(0xFF0B111C)
val md_theme_dark_surfaceBright = Color(0xFF374151)
val md_theme_dark_surfaceContainerLowest = Color(0xFF0B0F19)
val md_theme_dark_surfaceContainerLow = Color(0xFF151D2C)
val md_theme_dark_surfaceContainer = Color(0xFF1F2937)
val md_theme_dark_surfaceContainerHigh = Color(0xFF283344)
val md_theme_dark_surfaceContainerHighest = Color(0xFF374151)

// Success & Warning (dark, lebih terang di atas background gelap)
val md_theme_dark_success = Color(0xFF86EFAC)
val md_theme_dark_onSuccess = Color(0xFF052E16)
val md_theme_dark_successContainer = Color(0xFF14532D)
val md_theme_dark_onSuccessContainer = Color(0xFFDCFCE7)

val md_theme_dark_warning = Color(0xFFFCD34D)
val md_theme_dark_onWarning = Color(0xFF451A03)
val md_theme_dark_warningContainer = Color(0xFF78350F)
val md_theme_dark_onWarningContainer = Color(0xFFFEF3C7)
val seed = Color(0xFF003DFF)
