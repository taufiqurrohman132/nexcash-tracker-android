package com.monic.app.feature.dashboard.presentation.state

import com.monic.app.core.domain.model.TransactionItemUiModel
import com.monic.app.core.i18n.UiText

data class DashboardState(
    val userName: String = "",
    val totalBalance: Long = 0L,
    val income: Long = 0L,
    val expense: Long = 0L,
    val remainingBudget: Long = 0L,
    val budgetUsedPercentage: Float = 0f,
    val transactions: List<TransactionItemUiModel> = emptyList(),
    // true sampai data pertama masuk — frame pertama tanpa
    // cache menampilkan indikator, bukan kartu kosong
    val isLoading: Boolean = true,
    val isBalanceVisible: Boolean = true,
    /** Gagal memuat data; null = tidak ada error. */
    val error: UiText? = null,
)
//
//data class TransactionUi(
//    val id: Int,
//    val title: String,
//    val amount: Long,
//    val category: String,
//    val date: String,
//    val isIncome: Boolean
//)