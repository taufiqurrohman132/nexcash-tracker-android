package com.monic.app.feature.account.data.mapper

import com.monic.app.core.datasource.local.result.MonthlySummaryAccountResult
import com.monic.app.feature.account.domain.model.MonthlySummaryAccount

fun MonthlySummaryAccountResult.toDomain() = MonthlySummaryAccount(
    totalBalance = totalBalance,
    activeAccount = activeAccount,
    monthlyIncome = monthlyIncome,
    monthlyExpense = monthlyExpense,
)