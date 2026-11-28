package com.monic.app.feature.category.presentation.mapper

import com.monic.app.core.domain.model.Category
import com.monic.app.feature.category.presentation.addnew.constant.CategoryIcons
import com.monic.app.feature.category.presentation.shared.model.CategoryUiItemModel
import com.monic.app.feature.common.extentions.toColor


fun Category.toUiModel(totalBudget: Long = 0L, usedBudget: Long = 0L): CategoryUiItemModel =
    CategoryUiItemModel(
        id = id,
        parentId = parentId,
        name = name,
        icon = CategoryIcons.fromId(id = iconId),  // mapping enum -> resource
        typeCategory = type,
        color = color.toColor(),
        totalBudget = totalBudget,
        usedBudget = usedBudget,
    )