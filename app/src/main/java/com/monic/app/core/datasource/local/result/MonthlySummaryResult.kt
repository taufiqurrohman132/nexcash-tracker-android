package com.monic.app.core.datasource.local.result

data class MonthlySummaryResult (
    val totalPemasukan: Long,
    val totalPengeluaran: Long,
    val totalSaldo: Long
)