package com.monic.app.feature.dashboard.domain.model

data class MonthlySummary(
    val totalPemasukan: Long,
    val totalPengeluaran: Long,
    val totalSaldo: Long,
    val yearMonth: String,
)
