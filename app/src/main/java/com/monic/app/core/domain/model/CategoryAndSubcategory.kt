package com.monic.app.core.domain.model

data class CategoryAndSubcategory(
    val category: Category,
    val subCategories: List<Category>,
)
