package com.example.nexcashapplication.feature.category.presentation.detail.model

import androidx.compose.ui.graphics.Color
import com.example.nexcashapplication.core.domain.model.TransactionItemUiModel
import com.example.nexcashapplication.feature.category.domain.model.WeeklyTrend
import com.example.nexcashapplication.feature.category.presentation.shared.model.CategoryUiItemModel

/**
 * Ringkasan anggaran **induk** untuk layar detail sub kategori (pola: sub ngikut induk).
 *
 * - [totalBudget] / [usedBudget]: budget induk + rollup seluruh keluarga.
 * - [thisUsedBudget]: terpakai sub ini pada periode induk → dasar hitung kontribusi.
 */
data class ParentBudgetUiModel(
    val id: String,
    val name: String,
    val totalBudget: Long,
    val usedBudget: Long,
    val thisUsedBudget: Long,
)

data class TrendSeriesUiModel(
    val id: String,
    val name: String,
    val data: List<Float>,
    val color: Color,
    val hasTransactions: Boolean = data.any { it > 0f },
)

data class TrendFilterOption(
    val id: String,
    val label: String,
)

const val TREND_FILTER_ALL = "ALL"
const val TREND_FILTER_TOTAL = "TOTAL"

data class DetailCategoryUiModel(
    val category: CategoryUiItemModel?,
    val subCategories: List<CategoryUiItemModel> = emptyList(),
    val weeklyData: List<Float> = emptyList(),
    val weeklyLabels: List<String> = emptyList(),
    val weeklyTrend: WeeklyTrend = WeeklyTrend(),
    val selectedTrendFilterId: String = TREND_FILTER_ALL,
    val recentTransactions: List<TransactionItemUiModel> = emptyList(),
    /** Null bila kategori bukan sub, belum termuat, atau induk gagal dimuat. */
    val parentInfo: ParentBudgetUiModel? = null,
) {
    /** Apakah kategori ini adalah induk yang memiliki sub-kategori. */
    val hasSubCategories: Boolean
        get() = category?.parentId == null && subCategories.isNotEmpty()

    /** Filter chips yang tersedia (hanya untuk kategori induk dengan sub-kategori). */
    val availableTrendFilters: List<TrendFilterOption>
        get() {
            if (!hasSubCategories || category == null) return emptyList()
            val list = mutableListOf(
                TrendFilterOption(id = TREND_FILTER_ALL, label = "Semua"),
                TrendFilterOption(id = TREND_FILTER_TOTAL, label = "Total"),
                TrendFilterOption(id = category.id, label = "${category.name} (Langsung)"),
            )
            subCategories.forEach { sub ->
                list.add(TrendFilterOption(id = sub.id, label = sub.name))
            }
            return list
        }
}
