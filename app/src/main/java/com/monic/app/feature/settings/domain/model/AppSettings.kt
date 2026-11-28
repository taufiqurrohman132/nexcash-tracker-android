package com.monic.app.feature.settings.domain.model

import com.monic.app.core.domain.model.AppLanguage

data class AppSettings(
    val themeMode: AppThemeMode = AppThemeMode.SYSTEM,

    /**
     * Warna aksen terpilih sebagai hex (mis. `#003DFF`). String kosong = belum pernah
     * memilih, dan presentation-lah yang menerjemahkannya ke warna bawaan.
     */
    val color: String = "",
    val language: AppLanguage = AppLanguage.ENGLISH,
    val currency: String = com.monic.app.core.domain.model.AppCurrency.defaultCurrency().code,
    val notificationMasterEnabled: Boolean = true,
)
