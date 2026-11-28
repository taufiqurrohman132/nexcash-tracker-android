package com.monic.app.feature.category.domain.model

import com.monic.app.core.datasource.local.model.BudgetEntity
import com.monic.app.core.datasource.local.model.CategoryEntity

// Untuk rincian subkategori di detail anggaran
data class SubCategoryExpense(
    val category: CategoryEntity,
    val budget: BudgetEntity?,
    val spent: Long
)