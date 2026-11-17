package com.example.nexcashapplication.feature.statistics.presentation.main

import android.os.SystemClock
import android.util.Log
import androidx.lifecycle.viewModelScope
import com.example.nexcashapplication.R
import com.example.nexcashapplication.core.common.BaseViewModel
import com.example.nexcashapplication.core.common.toEndOfMonthMillis
import com.example.nexcashapplication.core.common.toStartOfMonthMillis
import com.example.nexcashapplication.core.domain.repository.BudgetRepository
import com.example.nexcashapplication.core.domain.repository.TransactionRepository
import com.example.nexcashapplication.core.i18n.toUiText
import com.example.nexcashapplication.feature.statistics.domain.model.BudgetHealth
import com.example.nexcashapplication.feature.statistics.domain.model.ExpenseSummary
import com.example.nexcashapplication.feature.statistics.domain.model.SavingsRate
import com.example.nexcashapplication.feature.statistics.domain.usecase.GetBudgetHealthUseCase
import com.example.nexcashapplication.feature.statistics.domain.usecase.GetCategoryAllocationUseCase
import com.example.nexcashapplication.feature.statistics.domain.usecase.GetCategoryBudgetProgressUseCase
import com.example.nexcashapplication.feature.statistics.domain.usecase.GetExpenseSummaryUseCase
import com.example.nexcashapplication.feature.statistics.domain.usecase.GetSavingsRateUseCase
import com.example.nexcashapplication.feature.statistics.presentation.main.model.CategoryBudgetProgressUi
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.flow.shareIn
import kotlinx.coroutines.launch
import java.time.YearMonth
import javax.inject.Inject

private const val TAG = "StatistikVm"

/**
 * Data terakhir yang tampil, disimpan lintas ViewModel.
 *
 * Sama seperti snapshot di TransactionViewModel: `saveState`/`restoreState`
 * di BottomNavBar membuat ViewModel baru tiap kembali ke tab ini, jadi tanpa
 * cache ini frame pertama selalu menampilkan kartu Rp 0 + donut kosong sambil
 * nunggu 8 query.
 */

/**
 * Statistik bulanan: distribusi transaksi (pengeluaran/pemasukan), total pengeluaran +
 * tren, sisa anggaran, dan tingkat tabungan. Semua data ikut [selectedPeriod]
 * & [distribusiTipe] lewat `flatMapLatest` — ganti bulan/tipe langsung reload.
 */
@OptIn(ExperimentalCoroutinesApi::class)
@HiltViewModel
class StatistikViewModel @Inject constructor(
    private val getCategoryAllocationUseCase: GetCategoryAllocationUseCase,
    private val getExpenseSummaryUseCase: GetExpenseSummaryUseCase,
    private val getSavingsRateUseCase: GetSavingsRateUseCase,
    private val getBudgetHealthUseCase: GetBudgetHealthUseCase,
    private val getCategoryBudgetProgressUseCase: GetCategoryBudgetProgressUseCase,
    private val budgetRepository: BudgetRepository,
    private val transactionRepository: TransactionRepository,
) : BaseViewModel<StatistikState, StatistikEvent, StatistikEffect>(
    StatistikState(),
) {
    private val selectedPeriod = MutableStateFlow(YearMonth.now())
    private val distribusiTipe = MutableStateFlow(DistribusiTipe.PENGELUARAN)

    private val budgets = selectedPeriod
            .flatMapLatest { ym ->
                budgetRepository.getBudgetsByMonth(
                    ym.toStartOfMonthMillis(),
                    ym.toEndOfMonthMillis(),
                )
            }
            .shareIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), replay = 1)

    private val expenseThisMonth = selectedPeriod
            .flatMapLatest { ym ->
                transactionRepository.getTotalExpenseByMonth(
                    ym.toStartOfMonthMillis(),
                    ym.toEndOfMonthMillis(),
                )
            }
            .shareIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), replay = 1)

    private val expenseByCategory = selectedPeriod
            .flatMapLatest { ym ->
                transactionRepository.getExpenseByCategoryByMonth(
                    ym.toStartOfMonthMillis(),
                    ym.toEndOfMonthMillis(),
                )
            }
            .shareIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), replay = 1)


    // Fase 0 (diagnostik): kapan VM dibuat & kapan data pertama sampai —
    // tag StatistikVm supaya bisa disaring: adb logcat -s StatistikVm
    private val createdAt = SystemClock.uptimeMillis()
    private var firstDataLogged = false

    init {
        Log.d(TAG, "VM dibuat ulang (bulan=${state.value.selectedMonth})")
        restoreSnapshot()
        observerStatistic()
    }

    /**
     * Suntik data lama biar frame pertama tidak kartu Rp 0 — dan sinkronkan
     * juga flow bulan/tipe supaya query pertama sudah memakai bulan yang
     * sama dengan yang tampil.
     */
    private fun restoreSnapshot() {
        val cached = lastSnapshot ?: return

        selectedPeriod.value = cached.selectedMonth
        distribusiTipe.value = cached.distribusiTipe
        updateState {
            cached.copy(isLoading = false)
        }
        Log.d(TAG, "snapshot dipakai → frame pertama langsung terisi")
    }

    override fun onEvent(event: StatistikEvent) {
        when (event) {
            is StatistikEvent.OnDistribusiTipeChange -> {
                distribusiTipe.value = event.tipe

                updateState {
                    it.copy(
                        distribusiTipe = event.tipe,
                    )
                }
            }

            StatistikEvent.OnGantiBulanClick -> {
                updateState {
                    it.copy(
                        showMonthPicker = true,
                    )
                }
            }

            is StatistikEvent.OnMonthSelected -> {
                selectedPeriod.value = event.month

                updateState {
                    it.copy(
                        selectedMonth = event.month,
                        showMonthPicker = false,
                        isLoading = true,
                    )
                }
            }

            StatistikEvent.OnUbahAlokasiClick -> {
                viewModelScope.launch {
                    sendEffect(StatistikEffect.NavigateToUbahAlokasi)
                }
            }

            StatistikEvent.OnMonthPickerDismiss -> {
                updateState {
                    it.copy(
                        showMonthPicker = false,
                    )
                }
            }
        }
    }


    private fun observerStatistic() {
        // Pipeline 1: data bulanan
        selectedPeriod
                .flatMapLatest { ym ->
                    val start = ym.toStartOfMonthMillis()
                    val end = ym.toEndOfMonthMillis()
                    combine(
                        getExpenseSummaryUseCase(ym, currentTotalFlow = expenseThisMonth),
                        getSavingsRateUseCase(ym),
                        getBudgetHealthUseCase(
                            ym,
                            budgetsFlow = budgets,
                            expenseFlow = expenseThisMonth,
                        ),
                        getCategoryBudgetProgressUseCase(start, end, budgets, expenseByCategory),
                    ) { expense, savings, budget, categoryBudgets ->
                        MonthStatistic(expense, savings, budget, categoryBudgets)
                    }
                }
                .flowOn(Dispatchers.Default)
                .onEach { data ->
                    updateState {
                        it.copy(
                            totalPengeluaran = data.expense.total,
                            pengeluaranTrendPercent = data.expense.percentChangeFromLastMonth,
                            tingkatTabungan = data.savings.rate,
                            tabunganTrendPercent = data.savings.trendPercent,
                            sisaAnggaran = if (data.budget.totalBudget > 0L) data.budget.sisa else 0L,
                            statusAnggaran = data.budget.toStatus(),
                            categoryBudgets = data.categoryBudgets,
                            isLoading = false,
                            error = null,
                        )
                    }
                    lastSnapshot = state.value
                }
                .catch { e ->
                    Log.e(TAG, "gagal memuat statistik", e)
                    updateState {
                        it.copy(
                            isLoading = false,
                            error = e.toUiText(R.string.stat_load_failed),
                        )
                    }
                }
                .launchIn(viewModelScope)

        // Pipeline 2: distribusi transaksi (bulan + tipe)
        combine(selectedPeriod, distribusiTipe) { ym, tipe ->
            ym to tipe
        }
                .flatMapLatest { (ym, tipe) ->
                    getCategoryAllocationUseCase(
                        ym.toStartOfMonthMillis(),
                        ym.toEndOfMonthMillis(),
                        tipe,
                    )
                }
                .flowOn(Dispatchers.Default)
                .onEach { alokasi ->
                    updateState {
                        it.copy(
                            alokasiDana = alokasi,
                            totalAlokasi = alokasi.sumOf { item -> item.nominal },
                            isLoading = false,
                            error = null,
                        )
                    }
                    lastSnapshot = state.value
                }
                .catch { e ->
                    Log.e(TAG, "gagal memuat alokasi", e)
                    updateState {
                        it.copy(
                            isLoading = false,
                            error = e.toUiText(R.string.stat_load_failed),
                        )
                    }
                }
                .launchIn(viewModelScope)
    }

    /**
     * OVER saat sisa < 0; WASPADA saat sisa tinggal < 20% total (terpakai > 80%);
     * bulan tanpa budget → AMAN netral supaya tidak menampilkan OVER palsu.
     */
    private fun BudgetHealth.toStatus(): BudgetStatus = when {
        totalBudget <= 0L -> BudgetStatus.AMAN
        sisa < 0L -> BudgetStatus.OVER
        usedPercent > 80f -> BudgetStatus.WASPADA
        else -> BudgetStatus.AMAN
    }

    companion object {
        /**
         * Data terakhir yang tampil, disimpan lintas ViewModel (statik di level
         * proses) — test wajib meresetnya antar test:
         * `StatistikViewModel.lastSnapshot = null`.
         */
        internal var lastSnapshot: StatistikState? = null

        /** Lihat `SharingStarted.WhileSubscribed` di [observeStatistics]. */
        private const val SHARE_TIMEOUT_MS = 1_000L
    }
}

private data class MonthStatistic(
    val expense: ExpenseSummary,
    val savings: SavingsRate,
    val budget: BudgetHealth,
    val categoryBudgets: List<CategoryBudgetProgressUi>,
)
