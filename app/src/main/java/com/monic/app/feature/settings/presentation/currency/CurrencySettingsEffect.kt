package com.monic.app.feature.settings.presentation.currency

import com.monic.app.core.i18n.UiText

/**
 * Layar Mata Uang tidak punya tujuan navigasi selain kembali, jadi tidak ada
 * [NavigateTo] seperti di layar Settings/Language. Menghapusnya sekaligus
 * menghapus enam cabang `TODO()` yang dulunya menunggu di screen.
 */
sealed interface CurrencySettingsEffect {
    data object NavigateBack : CurrencySettingsEffect

    data class ShowSnackbar(val message: UiText) : CurrencySettingsEffect
}
