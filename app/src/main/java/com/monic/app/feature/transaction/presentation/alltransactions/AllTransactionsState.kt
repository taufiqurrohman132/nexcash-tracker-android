package com.monic.app.feature.transaction.presentation.alltransactions

import com.monic.app.R
import com.monic.app.core.i18n.UiText
import com.monic.app.core.i18n.uiText
import com.monic.app.feature.transaction.presentation.main.model.TransactionUiGroupModel

/**
 * State halaman Semua Transaksi.
 * Sengaja generik — tidak ada field spesifik per filter; grouping per tanggal
 * mengikuti tab Transaksi utama (ADR-002).
 */
data class AllTransactionsState(
    val isLoading: Boolean = true,
    val title: UiText = uiText(R.string.tx_title_all),
    val groupedTransactions: List<TransactionUiGroupModel> = emptyList(),

    /** Id header grup (tanggal) yang sedang dilipat — sama seperti tab Transaksi. */
    val collapsedGroups: Set<String> = emptySet(),
    val error: UiText? = null,
)
