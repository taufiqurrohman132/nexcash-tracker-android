package com.monic.app.core.datasource.local.mapper

import com.monic.app.core.datasource.local.model.CategoryEntity
import com.monic.app.core.datasource.local.result.CategoryNameResult
import com.monic.app.core.domain.model.Category
import com.monic.app.core.domain.model.CategoryIcon
import com.monic.app.core.domain.model.TypeCategory
import com.monic.app.feature.category.domain.model.CategoryName
import com.monic.app.feature.category.presentation.addnew.constant.CategoryIcons
import com.monic.app.feature.category.presentation.addnew.model.BudgetPeriod
import java.util.UUID


fun CategoryEntity.toDomain() = Category(
    id = id,
    parentId = parentId,
    name = name,
    type = TypeCategory.valueOf(type.uppercase()),
    iconId = icon,
    color = color,
    note = note,
    isSystem = isSystem,
    deletedAt = deletedAt,
)

fun Category.toEntity() = CategoryEntity(
    id = id.ifBlank { UUID.randomUUID().toString() },
    parentId = parentId,
    name = name,
    type = type.name.lowercase(),
    icon = iconId,
    color = color,
    note = note,
    isSystem = isSystem,
    deletedAt = deletedAt,
)

val default: CategoryIcon = CategoryIcons.lainnya.last() // "more_horiz" sebagai fallback

fun CategoryNameResult.toDomain() = CategoryName(
    id = categoryId,
    name = name,
    icon = icon,
    color = color,
)
//
//// helper mapping icon key <-> ImageVector
//fun String.toIconVector(): CategoryIcon = CategoryIcons.allGroups
//        .flatMap { it.icons }
//        .find { it.id == this } ?: default
//
//fun ImageVector.toIconKey(): String = when (this) {
//    Icons.Default.ShoppingCart -> "makanan"
//    Icons.Default.LocationOn -> "transportasi"
//    Icons.Default.Star -> "belanja"
//    Icons.Default.Favorite -> "kesehatan"
//    Icons.Default.Warning -> "tagihan"
//    Icons.Default.PlayArrow -> "hiburan"
//    Icons.Default.Info -> "investasi"
//    else -> "lainnya"
//}

