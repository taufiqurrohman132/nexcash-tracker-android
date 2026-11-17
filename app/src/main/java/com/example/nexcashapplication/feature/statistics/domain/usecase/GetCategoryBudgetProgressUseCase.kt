package com.example.nexcashapplication.feature.statistics.domain.usecase

import com.example.nexcashapplication.core.domain.model.Budget
import com.example.nexcashapplication.core.domain.model.Category
import com.example.nexcashapplication.core.domain.repository.BudgetRepository
import com.example.nexcashapplication.core.domain.repository.CategoryRepository
import com.example.nexcashapplication.core.domain.repository.TransactionRepository
import com.example.nexcashapplication.feature.statistics.presentation.main.model.CategoryBudgetProgressUi
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flowOn
import javax.inject.Inject

/**
 * Menggabungkan anggaran kategori dengan pengeluaran aktual per kategori untuk
 * menghasilkan metrik pelacakan budget per kategori (Budget vs Realisasi).
 */
class GetCategoryBudgetProgressUseCase @Inject constructor(
    private val budgetRepository: BudgetRepository,
    private val transactionRepository: TransactionRepository,
    private val categoryRepository: CategoryRepository,
) {
    operator fun invoke(
        monthStart: Long,
        monthEnd: Long,
        budgetsFlow: Flow<List<Budget>> = budgetRepository.getBudgetsByMonth(monthStart, monthEnd),
        expenseByCategoryFlow: Flow<Map<String, Long>> = transactionRepository.getExpenseByCategoryByMonth(
            monthStart,
            monthEnd,
        ),
    ): Flow<List<CategoryBudgetProgressUi>> {
        return combine(
            budgetsFlow,
            expenseByCategoryFlow,
            categoryRepository.getAllCategory(),
        ) { budgets, rawExpenses, categories ->
            val alive = categories.filterNotNull()
            val rolledExpenses = rollupToRoot(rawExpenses, alive)
            val parentOf = alive.associate { it.id to it.parentId }

            fun rootOf(id: String): String {
                var current = id
                val guard = mutableSetOf<String>()
                while (true) {
                    val parent = parentOf[current] ?: return current
                    if (parent == current || parent !in parentOf || !guard.add(current)) return current
                    current = parent
                }
            }

            // Gabungkan anggaran jika terdapat anggaran pada subkategori
            val rolledBudgets = mutableMapOf<String, Long>()
            budgets.forEach { budget ->
                val root = rootOf(budget.categoryId)
                rolledBudgets[root] = (rolledBudgets[root] ?: 0L) + budget.amount
            }

            rolledBudgets.mapNotNull { (rootId, budgetAmount) ->
                if (budgetAmount <= 0L) return@mapNotNull null
                val category = alive.find { it.id == rootId } ?: return@mapNotNull null
                val spent = rolledExpenses[rootId] ?: 0L
                val remaining = budgetAmount - spent
                val usedPercent = spent * 100f / budgetAmount

                CategoryBudgetProgressUi(
                    categoryId = category.id,
                    categoryName = category.name,
                    categoryIconId = category.iconId,
                    categoryColorHex = category.color,
                    budgetAmount = budgetAmount,
                    spentAmount = spent,
                    remainingAmount = remaining,
                    usedPercent = usedPercent,
                    isOverBudget = spent > budgetAmount,
                )
            }.sortedWith(
                compareByDescending<CategoryBudgetProgressUi> { it.isOverBudget }
                    .thenByDescending { it.usedPercent },
            )
        }.flowOn(Dispatchers.Default)
    }

    private fun rollupToRoot(
        amounts: Map<String, Long>,
        categories: List<Category>,
    ): Map<String, Long> {
        if (amounts.isEmpty()) return amounts
        val parentOf = categories.associate { it.id to it.parentId }
        fun rootOf(id: String): String {
            var current = id
            val guard = mutableSetOf<String>()
            while (true) {
                val parent = parentOf[current] ?: return current
                if (parent == current || parent !in parentOf || !guard.add(current)) return current
                current = parent
            }
        }
        val rolled = mutableMapOf<String, Long>()
        amounts.forEach { (categoryId, amount) ->
            val root = rootOf(categoryId)
            rolled[root] = (rolled[root] ?: 0L) + amount
        }
        return rolled
    }
}
