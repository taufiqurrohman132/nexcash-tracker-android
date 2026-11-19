package com.example.nexcashapplication.feature.account.presentation.detail

import androidx.compose.runtime.Immutable
import com.example.nexcashapplication.core.domain.model.TransactionItemUiModel
import com.example.nexcashapplication.core.domain.model.TypeCategory
import com.example.nexcashapplication.core.i18n.UiText
import com.example.nexcashapplication.feature.account.domain.model.DeleteAccountDesision
import com.example.nexcashapplication.feature.account.domain.model.TypeAccount
import com.example.nexcashapplication.feature.account.presentation.addedit.form.model.AccountProviderUiModel

enum class AccountTransactionFilter {
    ALL, INCOME, EXPENSE
}

@Immutable
data class DetailAccountState(
    val assetId: String? = null,
    val isLoading: Boolean = false,
    val assetName: String = "",
    val typeAccount: TypeAccount = TypeAccount.OTHER,
    val providers: AccountProviderUiModel? = null,
    val balance: Long = 0L,
    val allTransactions: List<TransactionItemUiModel> = emptyList(),
    val recentTransactions: List<TransactionItemUiModel> = emptyList(),
    val selectedFilter: AccountTransactionFilter = AccountTransactionFilter.ALL,

    // Metrik Arus Kas & Portofolio
    val monthlyIncome: Long = 0L,
    val monthlyExpense: Long = 0L,
    val netFlow: Long = 0L,
    val assetSharePercent: Float = 0f,
    val totalTransactionsCount: Int = 0,

    val showDeleteConfirmation: Boolean = false,
    val deleteDialogDesision: DeleteAccountDesision? = null,
    /** Gagal memuat detail akun; null = tidak ada error. */
    val errorMessage: UiText? = null,
) {
    val filteredTransactions: List<TransactionItemUiModel>
        get() = when (selectedFilter) {
            AccountTransactionFilter.ALL -> recentTransactions
            AccountTransactionFilter.INCOME -> allTransactions.filter { it.typeTransaction == TypeCategory.INCOME }.take(6)
            AccountTransactionFilter.EXPENSE -> allTransactions.filter { it.typeTransaction == TypeCategory.EXPENSE }.take(6)
        }
}
