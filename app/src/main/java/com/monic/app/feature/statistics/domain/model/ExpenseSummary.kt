package com.monic.app.feature.statistics.domain.model

data class ExpenseSummary(
    val total: Long,
    val percentChangeFromLastMonth: Float,
)
