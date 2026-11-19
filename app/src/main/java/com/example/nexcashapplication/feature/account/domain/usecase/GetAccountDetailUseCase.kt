package com.example.nexcashapplication.feature.account.domain.usecase

import com.example.nexcashapplication.core.common.toEndOfMonthMillis
import com.example.nexcashapplication.core.common.toStartOfMonthMillis
import com.example.nexcashapplication.core.domain.model.TypeCategory
import com.example.nexcashapplication.core.domain.repository.TransactionRepository
import com.example.nexcashapplication.feature.account.domain.model.AccountModel
import com.example.nexcashapplication.feature.account.domain.repository.AccountRepository
import com.example.nexcashapplication.feature.transaction.domain.model.TransactionWithDetails
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import java.time.YearMonth
import javax.inject.Inject

class GetAccountDetailUseCase @Inject constructor(
    private val accountRepository: AccountRepository,
    private val transactionRepository: TransactionRepository,
) {
    operator fun invoke(accountId: String): Flow<AccountDetailData> {
        val asset = accountRepository.getAccountById(accountId)

        val transactionsFlow = transactionRepository.getTransactionsByAccount(accountId)
        val totalBalanceFlow = accountRepository.getTotalBalance()

        return combine(
            asset,
            transactionsFlow,
            totalBalanceFlow,
        ) { account, allTransactions, totalBalance ->
            val now = YearMonth.now()
            val monthStart = now.toStartOfMonthMillis()
            val monthEnd = now.toEndOfMonthMillis()

            val currentMonthTxs = allTransactions.filter {
                it.transaction.dateTime.toEpochMilliseconds() in monthStart..monthEnd
            }

            val monthlyIncome = currentMonthTxs
                .filter { it.transaction.typeTransaction == TypeCategory.INCOME }
                .sumOf { it.transaction.amount }

            val monthlyExpense = currentMonthTxs
                .filter { it.transaction.typeTransaction == TypeCategory.EXPENSE }
                .sumOf { it.transaction.amount }

            val netFlow = monthlyIncome - monthlyExpense

            val assetSharePercent = if (totalBalance > 0 && account.currentBalance > 0) {
                ((account.currentBalance.toDouble() / totalBalance.toDouble()) * 100.0).toFloat().coerceIn(0f, 100f)
            } else {
                0f
            }

            AccountDetailData(
                account = account,
                allTransactions = allTransactions,
                recentTransactions = allTransactions.take(RECENT_LIMIT),
                monthlyIncome = monthlyIncome,
                monthlyExpense = monthlyExpense,
                netFlow = netFlow,
                assetSharePercent = assetSharePercent,
                totalTransactionsCount = allTransactions.size,
            )
        }
    }

    companion object {
        const val RECENT_LIMIT = 6
    }
}

data class AccountDetailData(
    val account: AccountModel,
    val allTransactions: List<TransactionWithDetails> = emptyList(),
    val recentTransactions: List<TransactionWithDetails> = emptyList(),
    val monthlyIncome: Long = 0L,
    val monthlyExpense: Long = 0L,
    val netFlow: Long = 0L,
    val assetSharePercent: Float = 0f,
    val totalTransactionsCount: Int = 0,
)
