package com.monic.app.feature.transaction.domain.usecase

import com.monic.app.core.domain.repository.TransactionRepository
import com.monic.app.feature.transaction.domain.model.Transaction
import jakarta.inject.Inject
import kotlinx.coroutines.flow.Flow

class GetTransactionsByMonthUseCase @Inject constructor(
    private val repository: TransactionRepository,
) {
    operator fun invoke(yearMonth: String): Flow<List<Transaction>> =
        repository.getObserverTransactionsByMonth(yearMonth)
}