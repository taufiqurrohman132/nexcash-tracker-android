package com.monic.app.core.datasource.local.mapper

import com.monic.app.core.datasource.local.result.MonthlySummaryResult
import com.monic.app.feature.dashboard.domain.model.MonthlySummary

fun MonthlySummaryResult.toDomain(yearMonth: String): MonthlySummary {
    return MonthlySummary(
        totalPemasukan = this.totalPemasukan,
        totalPengeluaran = this.totalPengeluaran,
        totalSaldo = this.totalSaldo,
        yearMonth = yearMonth,
    )
}