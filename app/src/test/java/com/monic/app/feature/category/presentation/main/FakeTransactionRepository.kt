package com.monic.app.feature.category.presentation.main

import com.monic.app.core.datasource.local.model.TransactionEntity
import com.monic.app.core.datasource.local.result.CategoryExpenseResult
import com.monic.app.core.domain.repository.TransactionRepository
import com.monic.app.feature.dashboard.domain.model.MonthlySummary
import com.monic.app.feature.transaction.domain.model.Transaction
import com.monic.app.feature.transaction.domain.model.TransactionWithDetails
import com.monic.app.core.domain.model.TypeCategory
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import java.time.Instant
import java.time.ZoneId
import java.util.Locale

/**
 * In-memory [TransactionRepository] untuk unit test (fitur kategori, dashboard
 * & statistik).
 *
 * Flow reaktif:
 * - [getTransactionsForCategories] dari [seed] (dipakai CategoryViewModel),
 * - [getRecentTransactions] & [getRecentTransactionsByCategory] dari
 *   [seedWithDetails] (urut terbaru, hormati `limit`; `limit < 0` = tanpa batas
 *   seperti SQL-nya),
 * - [getUsedAmountByCategory] dari [seed] (EXPENSE dalam window periode),
 * - [getMonthlySummary], [getTotalExpenseByMonth] & [getExpenseByCategoryByMonth]
 *   dari [seed] (dipakai use case statistik: tren, tingkat tabungan, alokasi).
 *
 * Metode lain sengaja melempar — bila suatu saat dipanggil test akan gagal jelas,
 * bukan diam-diam return data palsu.
 */
class FakeTransactionRepository : TransactionRepository {

    private val transactions = MutableStateFlow<List<Transaction>>(emptyList())
    private val withDetails = MutableStateFlow<List<TransactionWithDetails>>(emptyList())

    /** Simulasikan error query untuk pengujian ketahanan ViewModel. */
    var shouldFailGetRecentTransactions: Boolean = false

    val monthlySummaryFlow = MutableStateFlow<MonthlySummary?>(null)

    fun seedMonthlySummary(summary: MonthlySummary) {
        monthlySummaryFlow.value = summary
    }

    fun seed(vararg rows: Transaction) {
        transactions.value = transactions.value + rows
    }

    /** Seed transaksi + relasi akun/kategori (untuk daftar "transaksi terakhir"). */
    fun seedWithDetails(vararg rows: TransactionWithDetails) {
        withDetails.value = withDetails.value + rows
    }

    override fun getTransactionsForCategories(categoryIds: List<String>): Flow<List<Transaction>> =
        transactions.map { list -> list.filter { it.categoryId in categoryIds } }

    override fun getRecentTransactions(limit: Int): Flow<List<TransactionWithDetails>> =
        if (shouldFailGetRecentTransactions) {
            flow { throw RuntimeException("Database error") }
        } else {
            withDetails.map { list ->
                list.sortedByDescending { it.transaction.dateTime }
                    .let { rows -> if (limit < 0) rows else rows.take(limit) }
            }
        }

    override fun getRecentTransactionsByCategory(
        limit: Int,
        categoryId: String,
    ): Flow<List<TransactionWithDetails>> =
        withDetails.map { list ->
            list.filter { it.transaction.categoryId == categoryId }
                    .sortedByDescending { it.transaction.dateTime }
                    .let { rows -> if (limit < 0) rows else rows.take(limit) }
        }

    override fun getUsedAmountByCategory(
        categoryId: String,
        periodStart: Long,
        periodEnd: Long,
    ): Flow<Long> =
        transactions.map { list ->
            list.filter {
                it.categoryId == categoryId &&
                        it.typeTransaction == TypeCategory.EXPENSE &&
                        it.dateTime.toEpochMilliseconds() in periodStart..periodEnd
            }.sumOf { it.amount }
        }

    /**
     * Batch per kategori — meniru SQL `GROUP BY category_id` tanpa filter tipe
     * (sama dengan query Room-nya; tipe sudah tergantung tipenya kategori).
     * Kategori tanpa transaksi pada window tidak muncul, seperti SQL aslinya.
     */
    override fun getUsedAmountsForCategories(
        categoryIds: List<String>,
        periodStart: Long,
        periodEnd: Long,
    ): Flow<List<CategoryExpenseResult>> =
        transactions.map { list ->
            list.filter {
                it.categoryId != null &&
                        it.categoryId in categoryIds &&
                        it.dateTime.toEpochMilliseconds() in periodStart..periodEnd
            }
                    .groupBy { it.categoryId }
                    .map { (categoryId, rows) ->
                        CategoryExpenseResult(
                            categoryId = categoryId.orEmpty(),
                            total = rows.sumOf { it.amount },
                        )
                    }
        }

    override fun getMonthlySummary(yearMonth: String): Flow<MonthlySummary> =
        combine(monthlySummaryFlow, transactions) { custom, list ->
            if (custom != null) {
                custom
            } else {
                val rows = list.filter { it.dateTime.toEpochMilliseconds().toYearMonthString() == yearMonth }
                val pemasukan = rows.filter { it.typeTransaction == TypeCategory.INCOME }.sumOf { it.amount }
                val pengeluaran = rows.filter { it.typeTransaction == TypeCategory.EXPENSE }.sumOf { it.amount }
                MonthlySummary(
                    totalPemasukan = pemasukan,
                    totalPengeluaran = pengeluaran,
                    totalSaldo = pemasukan - pengeluaran,
                    yearMonth = yearMonth,
                )
            }
        }

    override fun getObserverTransactionsByMonth(yearMonth: String): Flow<List<Transaction>> =
        unused()

    override fun getObserverTransactionsWithDetailsByMonth(
        yearMonth: String,
        categoryFilter: String?,
    ): Flow<List<TransactionWithDetails>> = unused()

    override fun getTotalExpenseByMonth(startOfMonth: Long, endOfMonth: Long): Flow<Long> =
        transactions.map { list ->
            list.filter { it.isExpenseBetween(startOfMonth, endOfMonth) }.sumOf { it.amount }
        }

    override fun getExpenseByCategoryByMonth(
        startOfMonth: Long,
        endOfMonth: Long,
    ): Flow<Map<String, Long>> =
        transactions.map { list ->
            list.filter { it.isExpenseBetween(startOfMonth, endOfMonth) }
                    .groupBy { it.categoryId }
                    .mapNotNull { (categoryId, rows) ->
                        categoryId?.let { it to rows.sumOf { row -> row.amount } }
                    }
                    .toMap()
        }

    override fun getIncomeByCategoryByMonth(
        startOfMonth: Long,
        endOfMonth: Long,
    ): Flow<Map<String, Long>> =
        transactions.map { list ->
            list.filter { it.isIncomeBetween(startOfMonth, endOfMonth) }
                    .groupBy { it.categoryId }
                    .mapNotNull { (categoryId, rows) ->
                        categoryId?.let { it to rows.sumOf { row -> row.amount } }
                    }
                    .toMap()
        }

    override fun getAllTransactionsWithDetails(): Flow<List<TransactionWithDetails>> = unused()

    override fun getTransactionsByAccount(accountId: String): Flow<List<TransactionWithDetails>> =
        unused()

    override fun getTransactionsWithDetailsByCategoryIds(
        categoryIds: List<String>,
    ): Flow<List<TransactionWithDetails>> = unused()

    override fun getAllTransactions(): Flow<List<Transaction>> = unused()

    override fun getTransactionById(id: String): Flow<Transaction> = unused()

    override fun getTransactionWithDetailsById(id: String): Flow<TransactionWithDetails?> =
        unused()

    override fun getCountTransactionsByAccount(accountId: String): Flow<Int> = unused()

    override suspend fun countTransactionsInRange(start: Long, end: Long): Int =
        transactions.value.count { it.dateTime.toEpochMilliseconds() in start..end }

    override suspend fun getTransactionByIdOnce(id: String): TransactionEntity = unused()

    override fun searchTransactions(query: String): Flow<List<TransactionWithDetails>> =
        unused()

    override suspend fun insertTransaction(transaction: Transaction): Unit = unused()

    override suspend fun updateTransaction(transaction: Transaction): Unit = unused()

    override suspend fun deleteTransaction(transactionId: String): Unit = unused()

    private fun Transaction.isExpenseBetween(startOfMonth: Long, endOfMonth: Long): Boolean =
        typeTransaction == TypeCategory.EXPENSE &&
                dateTime.toEpochMilliseconds() in startOfMonth..endOfMonth

    private fun Transaction.isIncomeBetween(startOfMonth: Long, endOfMonth: Long): Boolean =
        typeTransaction == TypeCategory.INCOME &&
                dateTime.toEpochMilliseconds() in startOfMonth..endOfMonth

    /** "yyyy-MM" ala SQL `strftime`, zona sistem — sama dengan pemanggilnya. */
    private fun Long.toYearMonthString(): String {
        val date = Instant.ofEpochMilli(this).atZone(ZoneId.systemDefault()).toLocalDate()
        return String.format(Locale.ROOT, "%04d-%02d", date.year, date.monthValue)
    }

    private fun unused(): Nothing =
        throw UnsupportedOperationException("Tidak dipakai di unit test fitur kategori")
}
