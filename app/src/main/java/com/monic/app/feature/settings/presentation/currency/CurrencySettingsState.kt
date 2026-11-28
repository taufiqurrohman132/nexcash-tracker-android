package com.monic.app.feature.settings.presentation.currency

import com.monic.app.core.domain.model.AppCurrency
import com.monic.app.core.i18n.UiText
import com.monic.app.feature.settings.presentation.currency.model.CurrencyItemUiModel

data class CurrencySettingsState(
    val isLoading: Boolean = false,
    val searchQuery: String = "",
    val listCurrency: List<CurrencyItemUiModel> = emptyList(),
    val selectedCurrencyId: String = AppCurrency.defaultCurrency().code,
    val initialSelectedCurrencyId: String = AppCurrency.defaultCurrency().code,
    /** Gagal memuat daftar mata uang; null = tidak ada error. */
    val error: UiText? = null,
) {
    val hasChange: Boolean = selectedCurrencyId != initialSelectedCurrencyId
}
