package com.example.nexcashapplication.feature.statistics.domain.usecase

import com.example.nexcashapplication.core.common.toEndOfMonthMillis
import com.example.nexcashapplication.core.common.toStartOfMonthMillis
import com.example.nexcashapplication.core.domain.model.Budget
import com.example.nexcashapplication.core.domain.model.Category
import com.example.nexcashapplication.core.domain.model.TypeCategory
import com.example.nexcashapplication.feature.budgets.domain.model.RecurrenceType
import com.example.nexcashapplication.feature.budgets.domain.usecase.FakeBudgetRepository
import com.example.nexcashapplication.feature.category.presentation.main.FakeCategoryRepository
import com.example.nexcashapplication.feature.category.presentation.main.FakeTransactionRepository
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test
import java.time.YearMonth

class GetCategoryBudgetProgressUseCaseTest {

    private lateinit var budgetRepository: FakeBudgetRepository
    private lateinit var transactionRepository: FakeTransactionRepository
    private lateinit var categoryRepository: FakeCategoryRepository
    private lateinit var useCase: GetCategoryBudgetProgressUseCase

    private val bulanIni = YearMonth.now()
    private val monthStart = bulanIni.toStartOfMonthMillis()
    private val monthEnd = bulanIni.toEndOfMonthMillis()

    @BeforeEach
    fun setUp() {
        budgetRepository = FakeBudgetRepository()
        transactionRepository = FakeTransactionRepository()
        categoryRepository = FakeCategoryRepository()
        useCase = GetCategoryBudgetProgressUseCase(
            budgetRepository,
            transactionRepository,
            categoryRepository,
        )
    }

    @Test
    fun `mengurutkan kategori over budget di posisi pertama`() = runTest {
        val catMakan = Category("c1", null, "Makanan", TypeCategory.EXPENSE, "rest", "#FF0000")
        val catTransport = Category("c2", null, "Transport", TypeCategory.EXPENSE, "car", "#00FF00")
        categoryRepository.seed(catMakan, catTransport)

        // Budget: Makanan 500rb, Transport 1jt
        budgetRepository.seed(
            Budget("b1", "c1", bulanIni.atDay(1), bulanIni.atEndOfMonth(), 500_000, RecurrenceType.CUSTOM, false),
            Budget("b2", "c2", bulanIni.atDay(1), bulanIni.atEndOfMonth(), 1_000_000, RecurrenceType.CUSTOM, false),
        )

        // Pengeluaran: Makanan 700rb (OVER 200rb!), Transport 400rb (Aman)
        transactionRepository.seed(
            com.example.nexcashapplication.feature.transaction.domain.model.Transaction(
                id = "t1",
                title = "Makan",
                amount = 700_000,
                categoryId = "c1",
                description = null,
                dateTime = kotlin.time.Instant.fromEpochMilliseconds(monthStart + 1000),
                typeTransaction = TypeCategory.EXPENSE,
                accountId = "a1",
            ),
            com.example.nexcashapplication.feature.transaction.domain.model.Transaction(
                id = "t2",
                title = "Bensin",
                amount = 400_000,
                categoryId = "c2",
                description = null,
                dateTime = kotlin.time.Instant.fromEpochMilliseconds(monthStart + 2000),
                typeTransaction = TypeCategory.EXPENSE,
                accountId = "a1",
            ),
        )

        val result = useCase(monthStart, monthEnd).first()

        assertEquals(2, result.size)
        // Makanan harus di urutan pertama karena isOverBudget = true
        assertEquals("c1", result[0].categoryId)
        assertTrue(result[0].isOverBudget)
        assertEquals(700_000L, result[0].spentAmount)
        assertEquals(-200_000L, result[0].remainingAmount)
        assertEquals(140f, result[0].usedPercent)

        // Transport di urutan kedua
        assertEquals("c2", result[1].categoryId)
        assertFalse(result[1].isOverBudget)
        assertEquals(400_000L, result[1].spentAmount)
        assertEquals(600_000L, result[1].remainingAmount)
        assertEquals(40f, result[1].usedPercent)
    }

    @Test
    fun `kategori tanpa budget tidak masuk dalam hasil progress`() = runTest {
        val catMakan = Category("c1", null, "Makanan", TypeCategory.EXPENSE, "rest", "#FF0000")
        val catBelanja = Category("c3", null, "Belanja", TypeCategory.EXPENSE, "shop", "#0000FF")
        categoryRepository.seed(catMakan, catBelanja)

        // Hanya Makanan yang ada budget
        budgetRepository.seed(
            Budget("b1", "c1", bulanIni.atDay(1), bulanIni.atEndOfMonth(), 500_000, RecurrenceType.CUSTOM, false),
        )

        val result = useCase(monthStart, monthEnd).first()

        assertEquals(1, result.size)
        assertEquals("c1", result[0].categoryId)
    }
}
