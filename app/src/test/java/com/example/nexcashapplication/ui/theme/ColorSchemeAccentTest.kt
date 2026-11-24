package com.example.nexcashapplication.ui.theme

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertNotEquals
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test

class ColorSchemeAccentTest {

    @Test
    fun `PrimaryCyan menggunakan palet bawaan tanpa modifikasi`() {
        val lightResult = LightColors.withAccentColor(PrimaryCyan, isDark = false)
        val darkResult = DarkColors.withAccentColor(PrimaryCyan, isDark = true)

        assertEquals(LightColors.primary, lightResult.primary)
        assertEquals(LightColors.primaryContainer, lightResult.primaryContainer)
        assertEquals(LightColors.onPrimaryContainer, lightResult.onPrimaryContainer)

        assertEquals(DarkColors.primary, darkResult.primary)
        assertEquals(DarkColors.primaryContainer, darkResult.primaryContainer)
        assertEquals(DarkColors.onPrimaryContainer, darkResult.onPrimaryContainer)
    }

    @Test
    fun `warna kustom mengubah primary dan primaryContainer di Light Mode`() {
        val customColor = Color(0xFF10B981) // Hijau emerald
        val result = LightColors.withAccentColor(customColor, isDark = false)

        assertEquals(customColor, result.primary)
        assertEquals(customColor, result.surfaceTint)
        assertNotEquals(LightColors.primaryContainer, result.primaryContainer)
        assertNotEquals(LightColors.onPrimaryContainer, result.onPrimaryContainer)
        assertNotEquals(LightColors.background, result.background)
    }

    @Test
    fun `warna terang menghasilkan onPrimary dan onPrimaryContainer yang gelap untuk kontras`() {
        val yellowAccent = Color.Yellow // Luminance tinggi (> 0.5)
        val result = LightColors.withAccentColor(yellowAccent, isDark = false)

        // onPrimary harus gelap (Color(0xFF111827)) agar terbaca di atas kuning
        assertEquals(Color(0xFF111827), result.onPrimary)
        assertEquals(Color(0xFF111827), result.onPrimaryContainer)
    }

    @Test
    fun `warna gelap menghasilkan onPrimary putih di Light Mode`() {
        val darkBlue = Color(0xFF001F54) // Luminance rendah (< 0.5)
        val result = LightColors.withAccentColor(darkBlue, isDark = false)

        assertEquals(Color.White, result.onPrimary)
        assertEquals(darkBlue, result.onPrimaryContainer)
    }

    @Test
    fun `warna kustom di Dark Mode menghasilkan container kontras gelap dan teks terang`() {
        val customColor = Color(0xFFE91E63) // Pink (luminance < 0.5)
        val result = DarkColors.withAccentColor(customColor, isDark = true)

        assertEquals(customColor, result.primary)
        assertTrue(
            result.primaryContainer.luminance() < 0.5f,
            "primaryContainer di dark mode harus gelap",
        )
        assertEquals(Color(0xFFE5E7EB), result.onPrimaryContainer)
        assertEquals(DarkColors.background, result.background)
    }
}
