package com.example.nexcashapplication.core.datasource.local.result

data class DailyCategoryTotalResult(
    val dayOfWeek: Int, // 0=Minggu, 1=Sen, dst
    val categoryId: String,
    val total: Long,
)
