package com.monic.app.feature.category.presentation.mapper

import com.monic.app.core.domain.model.Category
import com.monic.app.feature.category.presentation.addnew.constant.CategoryIcons
import com.monic.app.feature.category.presentation.main.model.CategoryItem
import com.monic.app.feature.common.extentions.toColor
import com.monic.app.feature.transaction.presentation.main.model.CategoryNameItemUiModel

fun Category.toCategoryItem(usedBudget: Long = 0L, budget: Long = 0L): CategoryItem {
    return CategoryItem(
        id = id, // lihat catatan soal id di bawah
        nama = name,
        tipe = type,
        icon = CategoryIcons.fromId(id = iconId),
        iconColor = color.toColor(),
        terpakai = usedBudget,
        budget = budget,
    )
}

fun List<Category>.toCategoryItemList(): List<CategoryItem> = map { it.toCategoryItem() }

fun Category.toCategoryNameItemUiModel() = CategoryNameItemUiModel(
    id = id,
    nameCategory = name,
)