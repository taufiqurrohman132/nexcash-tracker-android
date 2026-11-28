package com.monic.app.core.datasource.local.mapper

import com.monic.app.core.datasource.local.model.CategoryAndSubcategoryEntity
import com.monic.app.core.domain.model.CategoryAndSubcategory

fun CategoryAndSubcategoryEntity.toDomain() = CategoryAndSubcategory(
    category = category.toDomain(),
    subCategories = subCategories.map { it.toDomain() },
)
