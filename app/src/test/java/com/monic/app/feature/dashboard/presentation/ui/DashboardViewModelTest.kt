package com.monic.app.feature.dashboard.presentation.ui

import com.monic.app.awaitSettled
import com.monic.app.core.domain.model.TransactionItemUiModel
import com.monic.app.core.domain.model.TypeCategory
import com.monic.app.core.i18n.UiText
import com.monic.app.feature.account.domain.model.AccountModel
import com.monic.app.feature.account.domain.model.TypeAccount
import com.monic.app.feature.budgets.domain.usecase.FakeBudgetRepository
import com.monic.app.feature.category.presentation.main.FakeTransactionRepository
import com.monic.app.feature.dashboard.domain.model.MonthlySummary
import com.monic.app.feature.dashboard.presentation.event.DashboardEvent
import com.monic.app.feature.transaction.domain.model.Transaction
import com.monic.app.feature.transaction.domain.model.TransactionWithDetails
import com.monic.app.feature.transaction.domain.usecase.FakeAccountRepository
import com.monic.app.feature.transaction.presentation.main.mapper.toItemUiModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.TestDispatcher
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import com.monic.app.TrackedViewModels
import org.junit.jupiter.api.AfterEach
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertNotNull
import org.junit.jupiter.api.Assertions.assertNull
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test
import java.time.YearMonth
import kotlin.time.Clock
import kotlin.time.Instant

/**
 * Unit test [DashboardViewModel]:
 * - load "transaksi terakhir" tanpa filter kategori (`getRecentTransactions`)
 *   dibatasi limit; regresi lama: dipanggil lewat `getRecentTransactionsByCategory`
 *   dengan `""` → WHERE category_id = '' tidak pernah cocok → daftar selalu kosong
 * - toggle visibilitas saldo
 * - SEMUA event navigasi mengirim effect — regresi lama: `TODO()` = crash saat ditekan
 *
 * Dispatcher: Dispatchers.Main diganti StandardTestDispatcher; semua coroutine
 * ViewModel berjalan di scheduler virtual yang sama.
 */
@OptIn(ExperimentalCoroutinesApi::class)
class DashboardViewModelTest {

    private lateinit var testDispatcher: TestDispatcher
    private lateinit var transactionRepository: FakeTransactionRepository
    private lateinit var accountRepository: FakeAccountRepository
    private lateinit var budgetRepository: FakeBudgetRepository

    @BeforeEach
    fun setUp() {
        testDispatcher = StandardTestDispatcher()
        Dispatchers.setMain(testDispatcher)
        transactionRepository = FakeTransactionRepository()
        accountRepository = FakeAccountRepository()
        budgetRepository = FakeBudgetRepository()
        // cache lintas ViewModel bersifat statis — kalau tidak di-reset, test
        // ini langsung kebagian data test sebelumnya
        DashboardViewModel.lastSnapshot = null
    }

    @AfterEach
    fun tearDown() {
        testDispatcher.scheduler.advanceUntilIdle()
        TrackedViewModels.cancelAndDrain()
        Dispatchers.resetMain()
        DashboardViewModel.lastSnapshot = null
    }

    // ── Load ─────────────────────────────────────────────────────────────

    @Test
    fun `transaksi terakhir - semua kategori ikut, urut terbaru, dibatasi limit 5`() =
        runTest(testDispatcher) {
            // 6 transaksi berselang-seling antar kategori (c1 & c2)
            for (hour in 1..6) {
                transactionRepository.seedWithDetails(
                    withDetails(
                        id = "t$hour",
                        catId = if (hour % 2 == 1) "c1" else "c2",
                        hoursAgo = hour.toLong(),
                    ),
                )
            }

            val vm = TrackedViewModels.track(createViewModel())
            // hasil mapping sampai lewat Dispatchers.Default → tunggu state mengendap
            awaitSettled(state = { vm.state.value }, isLoading = { it.isLoading })

            // Kategori c2 ikut terbaca → membuktikan daftar tanpa filter kategori;
            // kode lama memakai ByCategory("") sehingga daftar ini selalu kosong
            val ids = vm.state.value.transactions.map { it.id }
            assertEquals(listOf("t1", "t2", "t3", "t4", "t5"), ids)
        }

    @Test
    fun `transaksi terakhir - tanpa data daftar kosong tanpa crash`() = runTest(testDispatcher) {
        val vm = TrackedViewModels.track(createViewModel())
        awaitSettled(state = { vm.state.value }, isLoading = { it.isLoading })

        assertTrue(vm.state.value.transactions.isEmpty())
        assertNull(vm.state.value.error)
    }

    @Test
    fun `transaksi terakhir - error saat query mengubah state error dan mematikan loading`() =
        runTest(testDispatcher) {
            transactionRepository.shouldFailGetRecentTransactions = true

            val vm = TrackedViewModels.track(createViewModel())
            awaitSettled(state = { vm.state.value }, isLoading = { it.isLoading })

            assertFalse(vm.state.value.isLoading)
            assertNotNull(vm.state.value.error)
            val error = vm.state.value.error
            assertTrue(
                error is UiText.Raw && error.value.contains("Database error"),
                "Pesan error teknis terbawa: $error",
            )
        }

    @Test
    fun `transaksi terakhir - error query tidak menghapus transaksi lama dari snapshot`() =
        runTest(testDispatcher) {
            val cachedItems = listOf(
                withDetails(id = "cached-1", catId = "c1", hoursAgo = 1).toItemUiModel(),
            )
            DashboardViewModel.lastSnapshot = DashboardSnapshot(transactions = cachedItems)
            transactionRepository.shouldFailGetRecentTransactions = true

            val vm = TrackedViewModels.track(createViewModel())
            awaitSettled(state = { vm.state.value }, isLoading = { it.isLoading })

            assertFalse(vm.state.value.isLoading)
            assertNotNull(vm.state.value.error)
            assertEquals(cachedItems, vm.state.value.transactions)
        }

    // ── Snapshot Cache ───────────────────────────────────────────────────

    @Test
    fun `snapshot - memulihkan transaksi terakhir dari cache saat ViewModel diinisialisasi`() =
        runTest(testDispatcher) {
            val cachedItems = listOf(
                withDetails(id = "cached-99", catId = "c1", hoursAgo = 2).toItemUiModel(),
            )
            DashboardViewModel.lastSnapshot = DashboardSnapshot(transactions = cachedItems)

            val vm = TrackedViewModels.track(createViewModel())

            // State langsung berisi transaksi dari snapshot sebelum repository mengembalikan emisi baru
            assertEquals(cachedItems, vm.state.value.transactions)
        }

    @Test
    fun `snapshot - diperbarui otomatis setelah data transaksi berhasil dimuat`() =
        runTest(testDispatcher) {
            transactionRepository.seedWithDetails(
                withDetails(id = "tx-1", catId = "c1", hoursAgo = 1),
            )

            val vm = TrackedViewModels.track(createViewModel())
            awaitSettled(state = { vm.state.value }, isLoading = { it.isLoading })

            assertEquals(1, DashboardViewModel.lastSnapshot?.transactions?.size)
            assertEquals("tx-1", DashboardViewModel.lastSnapshot?.transactions?.first()?.id)
        }

    // ── State ────────────────────────────────────────────────────────────

    @Test
    fun `OnToggleBalanceVisibility - membalik visibilitas saldo`() = runTest(testDispatcher) {
        val vm = TrackedViewModels.track(createViewModel())
        advanceUntilIdle()

        val awal = vm.state.value.isBalanceVisible
        vm.onEvent(DashboardEvent.OnToggleBalanceVisibility)
        assertFalse(vm.state.value.isBalanceVisible == awal)
        vm.onEvent(DashboardEvent.OnToggleBalanceVisibility)
        assertEquals(awal, vm.state.value.isBalanceVisible)
    }

    // ── Event → effect (regresi TODO crash) ──────────────────────────────

    @Test
    fun `semua event navigasi - mengirim effect yang sesuai, tidak TODO crash`() =
        runTest(testDispatcher) {
            val vm = TrackedViewModels.track(createViewModel())
            val effects = collectEffects(vm)
            advanceUntilIdle()

            vm.onEvent(DashboardEvent.OnNotificationClick)
            vm.onEvent(DashboardEvent.OnProfileClick)
            vm.onEvent(DashboardEvent.OnKategoriClick)
            vm.onEvent(DashboardEvent.OnTambahAkunClick)
            vm.onEvent(DashboardEvent.OnStatistikClick)
            vm.onEvent(DashboardEvent.OnSemuaTransaksiClick)
            vm.onEvent(DashboardEvent.OnAddTransactionClick)
            vm.onEvent(DashboardEvent.OnLihatDetailBudgetClick)
            vm.onEvent(DashboardEvent.OnTransactionClick("tx-9"))
            advanceUntilIdle()

            assertEquals(
                listOf<DashboardEffect>(
                    DashboardEffect.NavigateToNotifications,
                    DashboardEffect.NavigateToProfile,
                    DashboardEffect.NavigateToCategories,
                    DashboardEffect.NavigateToAddAccount,
                    DashboardEffect.NavigateToStatistics,
                    DashboardEffect.NavigateToAllTransactions,
                    DashboardEffect.NavigateToAddTransaction,
                    DashboardEffect.NavigateToBudgetDetail,
                    DashboardEffect.NavigateToTransactionDetail("tx-9"),
                ),
                effects,
            )
        }

    @Test
    fun `dashboard data - memuat total saldo dari accountRepository secara reaktif`() =
        runTest(testDispatcher) {
            accountRepository.seed(
                AccountModel(id = "a1", name = "BCA", currentBalance = 1_500_000L, accountType = TypeAccount.BANK, lastUpdateAt = 0L),
                AccountModel(id = "a2", name = "Dompet", currentBalance = 500_000L, accountType = TypeAccount.CASH, lastUpdateAt = 0L),
            )

            val vm = TrackedViewModels.track(createViewModel())
            awaitSettled(state = { vm.state.value }, isLoading = { it.isLoading })

            assertEquals(2_000_000L, vm.state.value.totalBalance)
        }

    @Test
    fun `dashboard data - memuat pemasukan dan pengeluaran bulan ini dari transactionRepository`() =
        runTest(testDispatcher) {
            val currentMonth = YearMonth.now().toString()
            transactionRepository.seedMonthlySummary(
                MonthlySummary(
                    totalPemasukan = 7_000_000L,
                    totalPengeluaran = 3_000_000L,
                    totalSaldo = 4_000_000L,
                    yearMonth = currentMonth,
                ),
            )

            val vm = TrackedViewModels.track(createViewModel())
            awaitSettled(state = { vm.state.value }, isLoading = { it.isLoading })

            assertEquals(7_000_000L, vm.state.value.income)
            assertEquals(3_000_000L, vm.state.value.expense)
        }

    @Test
    fun `dashboard data - menghitung sisa anggaran dan persentase budget secara akurat`() =
        runTest(testDispatcher) {
            budgetRepository.totalBudgetLimitFlow.value = 5_000_000L
            val currentMonth = YearMonth.now().toString()
            transactionRepository.seedMonthlySummary(
                MonthlySummary(
                    totalPemasukan = 10_000_000L,
                    totalPengeluaran = 2_000_000L,
                    totalSaldo = 8_000_000L,
                    yearMonth = currentMonth,
                ),
            )

            val vm = TrackedViewModels.track(createViewModel())
            awaitSettled(state = { vm.state.value }, isLoading = { it.isLoading })

            assertEquals(3_000_000L, vm.state.value.remainingBudget)
            assertEquals(0.40f, vm.state.value.budgetUsedPercentage, 0.001f)
        }

    // ── Helpers ──────────────────────────────────────────────────────────

    /** Kumpulkan semua effect selama test berjalan (collector di background scope). */
    private fun kotlinx.coroutines.test.TestScope.collectEffects(
        vm: DashboardViewModel,
    ): MutableList<DashboardEffect> {
        val effects = mutableListOf<DashboardEffect>()
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) {
            vm.effect.collect { effects += it }
        }
        return effects
    }

    private fun createViewModel() = DashboardViewModel(
        transactionRepository = transactionRepository,
        accountRepository = accountRepository,
        budgetRepository = budgetRepository,
    )

    private fun withDetails(id: String, catId: String, hoursAgo: Long) =
        TransactionWithDetails(
            transaction = Transaction(
                id = id,
                title = "tx-$id",
                amount = 25_000,
                categoryId = catId,
                description = null,
                dateTime = Instant.fromEpochMilliseconds(
                    Clock.System.now().toEpochMilliseconds() - hoursAgo * 60 * 60 * 1000,
                ),
                typeTransaction = TypeCategory.EXPENSE,
                accountId = "acc1",
            ),
        )
}
