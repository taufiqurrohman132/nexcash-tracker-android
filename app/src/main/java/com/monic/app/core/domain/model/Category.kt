package com.monic.app.core.domain.model

import com.monic.app.feature.category.presentation.addnew.model.BudgetPeriod

data class Category(
    val id: String = "",
    val parentId: String? = null,
    val name: String,
    val type: TypeCategory,
    val iconId: String,
    val color: String,
    val note: String = "",
    val isSystem: Boolean = false,
    val deletedAt: Long? = null,
)