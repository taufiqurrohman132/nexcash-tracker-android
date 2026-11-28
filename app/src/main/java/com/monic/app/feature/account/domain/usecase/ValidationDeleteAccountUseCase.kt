package com.monic.app.feature.account.domain.usecase

import com.monic.app.core.domain.repository.TransactionRepository
import com.monic.app.feature.account.domain.model.DeleteAccountDesision
import com.monic.app.feature.account.domain.repository.AccountRepository
import com.monic.app.feature.account.presentation.shared.resolveDeleteState
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import javax.inject.Inject

class ValidationDeleteAccountUseCase @Inject constructor(
    private val accountRepository: AccountRepository,
    private val transactionRepository: TransactionRepository,
) {
    operator fun invoke(accountId: String): Flow<DeleteAccountDesision> {
        return combine(
            accountRepository.getAccountById(accountId),
            transactionRepository.getCountTransactionsByAccount(accountId),
        ) { account, transactionCount ->
            account.resolveDeleteState(transactionCount)
        }
    }
}