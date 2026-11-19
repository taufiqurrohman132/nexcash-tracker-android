package com.example.nexcashapplication.core.datasource.repository

import android.util.Log
import androidx.room.withTransaction
import com.example.nexcashapplication.core.datasource.local.dao.CategoryDao
import com.example.nexcashapplication.core.datasource.local.dao.TransactionDao
import com.example.nexcashapplication.core.datasource.local.database.NexCashDatabase
import com.example.nexcashapplication.core.datasource.local.mapper.toDomain
import com.example.nexcashapplication.core.datasource.local.mapper.toEntity
import com.example.nexcashapplication.core.domain.model.Category
import com.example.nexcashapplication.core.domain.model.CategoryAndSubcategory
import com.example.nexcashapplication.core.domain.repository.CategoryRepository
import com.example.nexcashapplication.feature.category.domain.model.CategoryDeleteResolution
import com.example.nexcashapplication.feature.category.domain.model.CategoryName
import com.example.nexcashapplication.feature.category.domain.model.CategoryWeeklySeries
import com.example.nexcashapplication.feature.category.domain.model.WeeklyTrend
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.map
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.ZoneId
import java.time.format.TextStyle
import java.util.Locale
import javax.inject.Inject

class CategoryRepositoryImpl @Inject constructor(
    private val categoryDao: CategoryDao,
    private val transactionDao: TransactionDao,
    private val db: NexCashDatabase,
) : CategoryRepository {
    override fun getCategoryById(id: String): Flow<Category?> {
        return categoryDao.getCategoryById(id).map { it?.toDomain() }
                .flowOn(Dispatchers.Default)
    }

    override fun getAllCategory(): Flow<List<Category?>> =
        // mapping entity → domain di luar main thread: dipakai banyak layar
        // (transaksi, statistik) yang semuanya jalan pas transisi navigasi
        categoryDao.getAllCategories()
                .map { list -> list.map { it?.toDomain() } }
                .flowOn(Dispatchers.Default)

    override fun searchCategories(
        query: String,
        type: String,
    ): Flow<List<Category>> {
        return categoryDao.searchCategories(
            query = query,
            type = type,
        ).map { list ->
            list.map { it.toDomain() }
        }.flowOn(Dispatchers.Default)
    }

    override fun getExpenseCategories(): Flow<List<Category>> =
        categoryDao.getExpenseCategories()
                .map { list -> list.map { it.toDomain() } }
                .flowOn(Dispatchers.Default)

    override fun getIncomeCategories(): Flow<List<Category>> =
        categoryDao.getIncomeCategories()
                .map { list -> list.map { it.toDomain() } }
                .flowOn(Dispatchers.Default)

    override fun getSubCategories(parentId: String): Flow<List<Category>> =
        categoryDao.getSubCategories(parentId).map { list ->
            Log.d("getSubCategories", "loadDetailCategory: list = $list")

            list.map { it.toDomain() }
        }.flowOn(Dispatchers.Default)

    override suspend fun getParentCategories(): List<Category> {
        return categoryDao.getParentCategories().map { list -> list.toDomain() }
    }

    override suspend fun getParentCategoriesNameByType(type: String): List<CategoryName> {
        return categoryDao.getParentCategoriesNameByType(type).map { list -> list.toDomain() }
    }

    override suspend fun getCategoriesAndSubCategories(): List<CategoryAndSubcategory> {
        return categoryDao.getCategoriesAndSubCategories().map { list -> list.toDomain() }
    }

    override fun getWeeklyTrend(
        typeTransaction: String?,
        categoryId: String?,
        parentName: String?,
        subCategories: List<Category>,
    ): Flow<WeeklyTrend> {
        val zone = ZoneId.systemDefault()
        val today = LocalDate.now(zone)
        // Jendela 7 hari yang benar: H-6 s/d hari ini (inklusif).
        val startDate = today.minusDays(6)

        val startDateMillis = startDate.atStartOfDay(zone).toInstant().toEpochMilli()
        // Batas akhir = akhir hari ini (−1 ms) supaya transaksi tengah malam besok tidak ikut.
        val endDateMillis = today.plusDays(1).atStartOfDay(zone).toInstant().toEpochMilli() - 1

        // Nama hari singkat mengikuti bahasa aplikasi (dulu hardcoded "Min","Sen",...).
        // Index tetap 0 = Minggu karena dipakai sebagai dayOfWeek.value % 7 di bawah.
        val dayNames = Array(7) { index ->
            val day = if (index == 0) DayOfWeek.SUNDAY else DayOfWeek.of(index)
            day.getDisplayName(TextStyle.SHORT, Locale.getDefault())
        }
        val dates = List(7) { startDate.plusDays(it.toLong()) }

        if (categoryId != null && subCategories.isNotEmpty() && typeTransaction != null) {
            val allCategoryIds = listOf(categoryId) + subCategories.map { it.id }
            return transactionDao.getWeeklyTrendByCategories(
                startDate = startDateMillis,
                endDate = endDateMillis,
                type = typeTransaction,
                categoryIds = allCategoryIds,
            ).map { resultList ->
                val byCategoryAndDay = resultList.groupBy { it.categoryId }
                    .mapValues { (_, list) -> list.associateBy { it.dayOfWeek } }

                val directParentData = dates.map { date ->
                    val dow = date.dayOfWeek.value % 7
                    byCategoryAndDay[categoryId]?.get(dow)?.total?.toFloat() ?: 0f
                }

                val subSeries = subCategories.map { sub ->
                    val data = dates.map { date ->
                        val dow = date.dayOfWeek.value % 7
                        byCategoryAndDay[sub.id]?.get(dow)?.total?.toFloat() ?: 0f
                    }
                    CategoryWeeklySeries(
                        categoryId = sub.id,
                        name = sub.name,
                        data = data,
                    )
                }

                // Total harian = akumulasi seluruh keluarga (transaksi langsung induk + seluruh sub)
                val totalData = dates.map { date ->
                    val dow = date.dayOfWeek.value % 7
                    resultList.filter { it.dayOfWeek == dow }.sumOf { it.total }.toFloat()
                }

                WeeklyTrend(
                    data = totalData,
                    labels = dates.map { date -> dayNames[date.dayOfWeek.value % 7] },
                    directParentSeries = CategoryWeeklySeries(
                        categoryId = categoryId,
                        name = parentName ?: "",
                        data = directParentData,
                    ),
                    subSeries = subSeries,
                )
            }.flowOn(Dispatchers.Default)
        }

        return transactionDao.getWeeklyTrend(
            startDate = startDateMillis,
            endDate = endDateMillis,
            type = typeTransaction,
            categoryId = categoryId,
        ).map { result ->
            val dataMap = result.associateBy { it.dayOfWeek }
            val data = dates.map { date ->
                val dow = date.dayOfWeek.value % 7
                dataMap[dow]?.total?.toFloat() ?: 0f
            }

            WeeklyTrend(
                labels = dates.map { date -> dayNames[date.dayOfWeek.value % 7] },
                data = data,
                directParentSeries = categoryId?.let {
                    CategoryWeeklySeries(
                        categoryId = it,
                        name = parentName ?: "",
                        data = data,
                    )
                },
                subSeries = emptyList(),
            )
        }.flowOn(Dispatchers.Default)
    }

    override suspend fun insertCategory(category: Category) {
        categoryDao.insertCategory(category.toEntity())
    }

    override suspend fun updateCategory(category: Category) {
        categoryDao.updateCategory(category.toEntity())
    }

    override suspend fun deleteCategory(
        categoryId: String,
        resolution: CategoryDeleteResolution,
    ) {
        db.withTransaction {
            when (resolution) {
                CategoryDeleteResolution.DeleteAllTransactions ->
                    categoryDao.deleteTransactionByCategory(categoryId)

                is CategoryDeleteResolution.MoveToCategory ->
                    categoryDao.reassignTransactions(categoryId, resolution.targetCategoryId)

                CategoryDeleteResolution.Uncategorize ->
                    categoryDao.uncategorizeTransactions(categoryId)
            }
            categoryDao.deleteCategoryRow(categoryId)
        }
    }

    override suspend fun countByName(
        name: String,
        type: String,
        parentId: String?,
    ): Int {
        return categoryDao.countByName(
            name = name,
            type = type,
            parentId = parentId,
        )
    }

    override suspend fun countTransactionsByCategory(categoryId: String): Int {
        return categoryDao.countTransactionsByCategory(
            categoryId,
        )
    }

    override suspend fun countSubCategories(categoryId: String): Int {
        return categoryDao.countSubCategories(
            categoryId,
        )
    }
}