package com.example.nexcashapplication.ui.theme

import androidx.compose.material3.ColorScheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.compositeOver
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.graphics.toArgb
import java.util.Locale

// ============================================================================
// Hex ↔ Color
//
// DataStore menyimpan warna sebagai hex `#RRGGBB` (lihat AppSettings.color) — bukan
// `Color` — karena `Color` adalah tipe Compose yang tidak layak menyeberangi lapisan
// domain/data. Konversinya terpusat di sini supaya tidak ada layar yang menulis
// formatnya sendiri-sendiri.
// ============================================================================

/** Warna bawaan aplikasi — dipakai ketika pengguna belum pernah memilih warna. */
private val DefaultAccent = PrimaryCyan

/** `Color` → `#RRGGBB`. Semua warna di palet app ini opaque, jadi alpha aman dibuang. */
fun Color.toHex(): String =
    String.format(Locale.US, "#%06X", toArgb() and 0xFFFFFF)

/**
 * Hex → [Color]. String kosong (belum pernah memilih) atau tidak terbaca
 * (file DataStore versi lama / korup) → jatuh ke warna bawaan, bukan crash.
 */
fun String.toComposeColor(): Color {
    val hex = removePrefix("#")
    if (hex.length != 6 && hex.length != 8) return DefaultAccent
    val value = hex.toLongOrNull(16) ?: return DefaultAccent
    val argb = if (hex.length == 6) (0xFF000000L or value) else value
    return Color(argb)
}

// ============================================================================
// Color scheme
//
// Nilai warna ada di Color.kt (md_theme_*). Netral dan semantik sengaja tidak
// diturunkan dari warna pilihan user supaya teks tetap terbaca.
// ============================================================================

val LightColors = lightColorScheme(
    primary = md_theme_light_primary,
    onPrimary = md_theme_light_onPrimary,
    primaryContainer = md_theme_light_primaryContainer,
    onPrimaryContainer = md_theme_light_onPrimaryContainer,
    secondary = md_theme_light_secondary,
    onSecondary = md_theme_light_onSecondary,
    secondaryContainer = md_theme_light_secondaryContainer,
    onSecondaryContainer = md_theme_light_onSecondaryContainer,
    tertiary = md_theme_light_tertiary,
    onTertiary = md_theme_light_onTertiary,
    tertiaryContainer = md_theme_light_tertiaryContainer,
    onTertiaryContainer = md_theme_light_onTertiaryContainer,
    error = md_theme_light_error,
    onError = md_theme_light_onError,
    errorContainer = md_theme_light_errorContainer,
    onErrorContainer = md_theme_light_onErrorContainer,
    background = md_theme_light_background,
    onBackground = md_theme_light_onBackground,
    surface = md_theme_light_surface,
    onSurface = md_theme_light_onSurface,
    surfaceVariant = md_theme_light_surfaceVariant,
    onSurfaceVariant = md_theme_light_onSurfaceVariant,
    outline = md_theme_light_outline,
    outlineVariant = md_theme_light_outlineVariant,
    inverseOnSurface = md_theme_light_inverseOnSurface,
    inverseSurface = md_theme_light_inverseSurface,
    inversePrimary = md_theme_light_inversePrimary,
    surfaceTint = md_theme_light_surfaceTint,
    scrim = md_theme_light_scrim,
    surfaceDim = md_theme_light_surfaceDim,
    surfaceBright = md_theme_light_surfaceBright,
    surfaceContainerLowest = md_theme_light_surfaceContainerLowest,
    surfaceContainerLow = md_theme_light_surfaceContainerLow,
    surfaceContainer = md_theme_light_surfaceContainer,
    surfaceContainerHigh = md_theme_light_surfaceContainerHigh,
    surfaceContainerHighest = md_theme_light_surfaceContainerHighest,
)


val DarkColors = darkColorScheme(
    // Solid colors: sama dengan light
    primary = md_theme_light_primary,
    onPrimary = md_theme_light_onPrimary,
    secondary = md_theme_light_secondary,
    onSecondary = md_theme_light_onSecondary,
    tertiary = md_theme_light_tertiary,
    onTertiary = md_theme_light_onTertiary,
    error = md_theme_light_error,
    onError = md_theme_light_onError,

    // Container: tetap versi dark
    primaryContainer = md_theme_dark_primaryContainer,
    onPrimaryContainer = md_theme_dark_onPrimaryContainer,
    secondaryContainer = md_theme_dark_secondaryContainer,
    onSecondaryContainer = md_theme_dark_onSecondaryContainer,
    tertiaryContainer = md_theme_dark_tertiaryContainer,
    onTertiaryContainer = md_theme_dark_onTertiaryContainer,
    errorContainer = md_theme_dark_errorContainer,
    onErrorContainer = md_theme_dark_onErrorContainer,

    // Surface dan lainnya: tetap versi dark (sama seperti sebelumnya)
    background = md_theme_dark_background,
    onBackground = md_theme_dark_onBackground,
    surface = md_theme_dark_surface,
    onSurface = md_theme_dark_onSurface,
    surfaceVariant = md_theme_dark_surfaceVariant,
    onSurfaceVariant = md_theme_dark_onSurfaceVariant,
    outline = md_theme_dark_outline,
    outlineVariant = md_theme_dark_outlineVariant,
    inverseOnSurface = md_theme_dark_inverseOnSurface,
    inverseSurface = md_theme_dark_inverseSurface,
    inversePrimary = md_theme_dark_inversePrimary,
    surfaceTint = md_theme_light_primary,
    scrim = md_theme_dark_scrim,
    surfaceDim = md_theme_dark_surfaceDim,
    surfaceBright = md_theme_dark_surfaceBright,
    surfaceContainerLowest = md_theme_dark_surfaceContainerLowest,
    surfaceContainerLow = md_theme_dark_surfaceContainerLow,
    surfaceContainer = md_theme_dark_surfaceContainer,
    surfaceContainerHigh = md_theme_dark_surfaceContainerHigh,
    surfaceContainerHighest = md_theme_dark_surfaceContainerHighest,
)

// Netral tema gelap — netral terang (`BackgroundLight`/`SurfaceWhite`) akan membuat
// halaman putih menyilaukan di atas latar gelap.
private val DarkBackground = Color(0xFF111827)
private val DarkOnBackground = Color(0xFFF9FAFB)
private val DarkOutline = Color(0xFF374151)

// ============================================================================
// Semantic Color Extensions
//
// Material 3 menyediakan `error` untuk expense/peringatan bahaya, tetapi tidak
// memiliki slot standar untuk income/success dan warning. Properti ekstensi ini
// menyesuaikan kontras secara otomatis berdasarkan luminance surface (Dark/Light).
// ============================================================================

val ColorScheme.income: Color
    get() = if (surface.luminance() < 0.5f) Color(0xFF4ACE00) else Color(0xFF44AF01)

val ColorScheme.incomeContainer: Color
    get() = if (surface.luminance() < 0.5f) Color(0xFF064E3B) else Color(0xFFDCFCE7)

val ColorScheme.warning: Color
    get() = if (surface.luminance() < 0.5f) Color(0xFFFBBF24) else Color(0xFFD97706)

val ColorScheme.warningContainer: Color
    get() = if (surface.luminance() < 0.5f) Color(0xFF78350F) else Color(0xFFFEF3C7)

/**
 * Menghasilkan [ColorScheme] baru dengan menimpa warna aksen utama
 * (`primary`, `onPrimary`, `primaryContainer`, `onPrimaryContainer`)
 * serta background adaptif (Dynamic Tinting) sesuai dengan [accentColor] yang dipilih pengguna.
 */
fun ColorScheme.withAccentColor(accentColor: Color, isDark: Boolean): ColorScheme {
    if (accentColor == PrimaryCyan) return this

    val isBright = accentColor.luminance() > 0.5f

    return if (!isDark) {
        val container = accentColor.copy(alpha = 0.12f).compositeOver(Color.White)
        val onContainer = if (isBright) Color(0xFF111827) else accentColor
        val onPrimary = if (isBright) Color(0xFF111827) else Color.White
        // Material 3 Dynamic Tint: membaurkan 3% warna aksen di atas putih untuk background yang harmonis
        val dynamicBackground = accentColor.copy(alpha = 0.03f).compositeOver(Color.White)

        this.copy(
            primary = accentColor,
            onPrimary = onPrimary,
            primaryContainer = container,
            onPrimaryContainer = onContainer,
            surfaceTint = accentColor,
            background = dynamicBackground,
        )
    } else {
        val container = accentColor.copy(alpha = 0.25f).compositeOver(DarkBackground)
        val onContainer = if (!isBright) Color(0xFFE5E7EB) else accentColor
        val onPrimary = if (isBright) Color(0xFF111827) else Color.White

        this.copy(
            primary = accentColor,
            onPrimary = onPrimary,
            primaryContainer = container,
            onPrimaryContainer = onContainer,
            surfaceTint = accentColor,
        )
    }
}


