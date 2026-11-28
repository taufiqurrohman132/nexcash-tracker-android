package com.monic.app.feature.category.presentation.mapper

import com.monic.app.feature.category.domain.model.CategoryName
import com.monic.app.feature.category.presentation.addnew.constant.CategoryIcons
import com.monic.app.feature.category.presentation.delete.model.CategoryDeleteItemUI
import com.monic.app.feature.common.extentions.toColor


fun CategoryName.toDeleteUiModel(): CategoryDeleteItemUI = CategoryDeleteItemUI(
    id = id,
    name = name,
    icon = CategoryIcons.fromId(id = icon),  // mapping enum -> resource
    iconColor = color.toColor(),
)

fun List<CategoryName>.toCategoryDeleteItemList(): List<CategoryDeleteItemUI> =
    map { it.toDeleteUiModel() }

