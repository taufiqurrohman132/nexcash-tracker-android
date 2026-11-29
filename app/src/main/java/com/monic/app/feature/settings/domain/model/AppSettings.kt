package com.monic.app.feature.settings.domain.model

import com.monic.app.core.domain.model.AppLanguage
import com.monic.app.ui.theme.md_theme_light_primary
import com.monic.app.ui.theme.toHex

data class AppSettings(
    val themeMode: AppThemeMode = AppThemeMode.LIGHT,

    /**
     * Warna aksen terpilih sebagai hex (mis. `#003DFF`). String kosong = belum pernah
     * memilih, dan presentation-lah yang menerjemahkannya ke warna bawaan.
     */
    val color: String = md_theme_light_primary.toHex(),
    val language: AppLanguage = AppLanguage.ENGLISH,
    val currency: String = com.monic.app.core.domain.model.AppCurrency.defaultCurrency().code,
    val notificationMasterEnabled: Boolean = false,
)
