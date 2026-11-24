package com.example.nexcashapplication.ui.theme

import android.app.Activity
import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat

/**
 * Tema aplikasi.
 *
 * Warna dasar diambil dari token statis `md_theme_*` (lihat `ui/theme/Color.kt` dan
 * `ColorScheme.kt`), lalu disesuaikan dengan [accentColor] yang dipilih pengguna.
 *
 * [darkTheme] dipasok pemanggil, bukan diambil dari `isSystemInDarkTheme()` di sini,
 * karena preferensi pengguna (Terang / Gelap / Ikuti Sistem) harus ikut diperhitungkan
 * — `MainActivity` yang menggabungkan keduanya.
 */
@Composable
fun NexCashApplicationTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    accentColor: Color = PrimaryCyan,
    // Dynamic color is available on Android 12+
    dynamicColor: Boolean = false,
    content: @Composable () -> Unit,
) {
    val baseScheme = when {
        dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
            val context = LocalContext.current
            if (darkTheme) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
        }

        darkTheme -> DarkColors
        else -> LightColors
    }

    val colorScheme = baseScheme.withAccentColor(accentColor = accentColor, isDark = darkTheme)

    // Pengaturan dinamis warna ikon Status Bar & Navigation Bar
    val view = LocalView.current
    if (!view.isInEditMode){
        SideEffect {
            val window = (view.context as? Activity)?.window ?: return@SideEffect
            val insetsController = WindowCompat.getInsetsController(window, view)
            // isAppearanceLightStatusBars = true -> Ikon Hitam/Gelap (untuk background Terang)
            // isAppearanceLightStatusBars = false -> Ikon Putih/Terang (untuk background Gelap)
            insetsController.apply {
                isAppearanceLightStatusBars = !darkTheme
                isAppearanceLightNavigationBars = !darkTheme
            }
        }
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content,
    )
}
