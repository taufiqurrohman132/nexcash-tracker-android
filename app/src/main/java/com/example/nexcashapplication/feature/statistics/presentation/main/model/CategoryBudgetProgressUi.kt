package com.example.nexcashapplication.feature.statistics.presentation.main.model

/**
 * Model data UI untuk perbandingan Budget vs Realisasi Pengeluaran per kategori.
 */
data class CategoryBudgetProgressUi(
    val categoryId: String,
    val categoryName: String,
    val categoryIconId: String,
    val categoryColorHex: String,
    val budgetAmount: Long,
    val spentAmount: Long,
    val remainingAmount: Long,
    val usedPercent: Float,
    val isOverBudget: Boolean,
)
