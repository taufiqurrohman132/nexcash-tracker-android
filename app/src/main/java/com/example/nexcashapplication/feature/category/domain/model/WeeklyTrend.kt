package com.example.nexcashapplication.feature.category.domain.model

data class CategoryWeeklySeries(
    val categoryId: String,
    val name: String,
    val data: List<Float>,
    val hasTransactions: Boolean = data.any { it > 0f },
)

data class WeeklyTrend(
    val data: List<Float> = emptyList(),
    val labels: List<String> = emptyList(),
    val directParentSeries: CategoryWeeklySeries? = null,
    val subSeries: List<CategoryWeeklySeries> = emptyList(),
) {
    val totalData: List<Float> get() = data
}
