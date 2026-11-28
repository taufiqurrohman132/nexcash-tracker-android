package com.monic.app.feature.settings.presentation.language

import com.monic.app.core.i18n.UiText

sealed interface LanguageSettingsEffect {
    data object NavigateBack : LanguageSettingsEffect

    /**
     * Bahasa sudah tersimpan ke DataStore dan [com.monic.app.core.i18n.AppLocale]
     * sudah diterapkan. Layar tinggal menutup diri dan me-recreate Activity supaya resources ikut.
     */
    data class Saved(val languageCode: String) : LanguageSettingsEffect
    data class ShowSnackbar(val message: UiText) : LanguageSettingsEffect
}