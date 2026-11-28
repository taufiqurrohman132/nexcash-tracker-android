package com.monic.app.feature.transaction.domain.usecase

import com.monic.app.core.domain.repository.TransactionRepository
import com.monic.app.feature.dashboard.domain.model.MonthlySummary
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class GetMonthlySummaryUseCase @Inject constructor(
    private val repository: TransactionRepository,
) {
    operator fun invoke(yearMonth: String): Flow<MonthlySummary> =
        repository.getMonthlySummary(yearMonth)
}