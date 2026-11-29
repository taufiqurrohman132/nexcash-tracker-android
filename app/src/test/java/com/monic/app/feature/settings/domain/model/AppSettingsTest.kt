package com.monic.app.feature.settings.domain.model

import com.monic.app.core.domain.model.AppLanguage
import com.monic.app.ui.theme.md_theme_light_primary
import com.monic.app.ui.theme.toHex
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Test

class AppSettingsTest {

    @Test
    fun `default values sesuai kontrak domain`() {
        val settings = AppSettings()

        assertEquals(AppThemeMode.LIGHT, settings.themeMode)
        assertEquals(md_theme_light_primary.toHex(), settings.color)
        assertEquals(AppLanguage.ENGLISH, settings.language)
        assertEquals(com.monic.app.core.domain.model.AppCurrency.defaultCurrency().code, settings.currency)
        assertFalse(settings.notificationMasterEnabled)
    }

    @Test
    fun `copy mengupdate nilai dengan benar`() {
        val original = AppSettings()
        val updated = original.copy(
            themeMode = AppThemeMode.DARK,
            color = "#123456",
            language = AppLanguage.ENGLISH,
            currency = "USD",
            notificationMasterEnabled = true,
        )

        assertEquals(AppThemeMode.DARK, updated.themeMode)
        assertEquals("#123456", updated.color)
        assertEquals(AppLanguage.ENGLISH, updated.language)
        assertEquals("USD", updated.currency)
        assertEquals(true, updated.notificationMasterEnabled)
    }
}
