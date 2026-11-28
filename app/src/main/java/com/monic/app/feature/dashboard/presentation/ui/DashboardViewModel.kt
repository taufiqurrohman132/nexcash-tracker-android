package com.monic.app.feature.dashboard.presentation.ui

import android.os.SystemClock
import android.util.Log
import androidx.lifecycle.viewModelScope
import com.monic.app.R
import com.monic.app.core.common.BaseViewModel
import com.monic.app.core.common.toEndOfMonthMillis
import com.monic.app.core.common.toStartOfMonthMillis
import com.monic.app.core.domain.model.TransactionItemUiModel
import com.monic.app.core.domain.repository.BudgetRepository
import com.monic.app.core.domain.repository.TransactionRepository
import com.monic.app.core.i18n.toUiText
import com.monic.app.feature.account.domain.repository.AccountRepository
import com.monic.app.feature.dashboard.presentation.event.DashboardEvent
import com.monic.app.feature.dashboard.presentation.state.DashboardState
import com.monic.app.feature.transaction.presentation.main.mapper.toItemUiModel
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.launch
import java.time.YearMonth
import javax.inject.Inject

private const val TAG = "HomeVm"

/**
 * Data terakhir yang tampil, disimpan lintas ViewModel — pindah tab memakai
 * `saveState`/`restoreState` (BottomNavBar) sehingga ViewModel dibuat ulang tiap
 * kembali ke Home. Tanpa cache ini frame pertama selalu kartu transaksi kosong.
 *
 * `internal` supaya test bisa mereset cache antar test (variabelnya statis,
 * kalau tidak direset, test berikutnya langsung kebagian data test sebelumnya).
 */
internal data class DashboardSnapshot(
    val totalBalance: Long = 0L,
    val income: Long = 0L,
    val expense: Long = 0L,
    val remainingBudget: Long = 0L,
    val budgetUsedPercentage: Float = 0f,
    val transactions: List<TransactionItemUiModel> = emptyList(),
)

private data class DashboardLoadedData(
    val totalBalance: Long,
    val income: Long,
    val expense: Long,
    val remainingBudget: Long,
    val budgetUsedPercentage: Float,
    val transactions: List<TransactionItemUiModel>,
)

/**
 * ViewModel dashboard.
 *
 * - Menghubungkan 4 sumber data Room secara reaktif: total saldo akun, ringkasan bulanan (pemasukan & pengeluaran),
 *   sisa anggaran (budget limit dikurangi pengeluaran), dan transaksi terakhir (maks [RECENT_LIMIT]).
 * - Semua event punya penanganan — `TODO()` di sini berarti crash begitu tombol ditekan.
 * - Semua effect punya tujuan di [DashboardScreen]; `when` di sana sengaja dibuat
 *   tanpa `else` supaya efek baru yang lupa dipetakan gagal compile.
 */
@HiltViewModel
class DashboardViewModel @Inject constructor(
    private val transactionRepository: TransactionRepository,
    private val accountRepository: AccountRepository,
    private val budgetRepository: BudgetRepository,
) : BaseViewModel<DashboardState, DashboardEvent, DashboardEffect>(
    DashboardState(),
) {

    /** Collector data dashboard — dibatalkan saat reload agar tidak dobel. */
    private var dashboardDataJob: Job? = null

    // Fase 0 (diagnostik): kapan VM dibuat & kapan data pertama sampai —
    // adb logcat -s HomeVm
    private val createdAt = SystemClock.uptimeMillis()
    private var firstDataLogged = false

    init {
        Log.d(TAG, "VM dibuat ulang")
        restoreSnapshot()
        loadData()
    }

    /** Suntik data lama biar frame pertama tidak kartu kosong. */
    private fun restoreSnapshot() {
        val cached = lastSnapshot ?: return

        updateState {
            it.copy(
                totalBalance = cached.totalBalance,
                income = cached.income,
                expense = cached.expense,
                remainingBudget = cached.remainingBudget,
                budgetUsedPercentage = cached.budgetUsedPercentage,
                transactions = cached.transactions,
                // data kosong → tetap tampilkan indikator sampai emisi pertama
                isLoading = cached.transactions.isEmpty(),
            )
        }
        Log.d(TAG, "snapshot dipakai → frame pertama langsung terisi")
    }

    override fun onEvent(event: DashboardEvent) {
        when (event) {
            DashboardEvent.OnAddTransactionClick ->
                navigate(DashboardEffect.NavigateToAddTransaction)

            DashboardEvent.OnKategoriClick -> navigate(DashboardEffect.NavigateToCategories)
            DashboardEvent.OnLihatDetailBudgetClick ->
                navigate(DashboardEffect.NavigateToBudgetDetail)

            DashboardEvent.OnNotificationClick -> navigate(DashboardEffect.NavigateToNotifications)
            DashboardEvent.OnProfileClick -> navigate(DashboardEffect.NavigateToProfile)
            DashboardEvent.OnSemuaTransaksiClick ->
                navigate(DashboardEffect.NavigateToAllTransactions)

            DashboardEvent.OnStatistikClick -> navigate(DashboardEffect.NavigateToStatistics)
            DashboardEvent.OnTambahAkunClick -> navigate(DashboardEffect.NavigateToAddAccount)

            DashboardEvent.OnToggleBalanceVisibility -> updateState {
                it.copy(isBalanceVisible = !it.isBalanceVisible)
            }

            is DashboardEvent.OnTransactionClick -> navigate(
                DashboardEffect.NavigateToTransactionDetail(
                    transactionId = event.transactionId,
                ),
            )
        }
    }

    private fun loadData() {
        dashboardDataJob?.cancel()
        // reload ditandai lewat isLoading (indikator hanya muncul kalau daftar
        // kosong, jadi data lama tidak berkedip) — sekaligus jadi penanda buat
        // test bahwa emisi berikutnya benar-benar sudah sampai
        updateState { it.copy(isLoading = true) }

        val currentMonth = YearMonth.now()
        val monthStart = currentMonth.toStartOfMonthMillis()
        val monthEnd = currentMonth.toEndOfMonthMillis()
        val currentMonthStr = currentMonth.toString()

        dashboardDataJob = combine(
            accountRepository.getTotalBalance(),
            transactionRepository.getMonthlySummary(currentMonthStr),
            budgetRepository.getTotalBudgetLimit(monthStart, monthEnd),
            transactionRepository.getRecentTransactions(limit = RECENT_LIMIT),
        ) { totalBalance, monthlySummary, totalBudget, recentTransactions ->
            val remainingBudget = (totalBudget - monthlySummary.totalPengeluaran).coerceAtLeast(0L)
            val budgetProgress = if (totalBudget > 0L) {
                (monthlySummary.totalPengeluaran.toFloat() / totalBudget).coerceIn(0f, 1f)
            } else 0f

            DashboardLoadedData(
                totalBalance = totalBalance,
                income = monthlySummary.totalPemasukan,
                expense = monthlySummary.totalPengeluaran,
                remainingBudget = remainingBudget,
                budgetUsedPercentage = budgetProgress,
                transactions = recentTransactions.map { it.toItemUiModel() },
            )
        }
        .flowOn(Dispatchers.Default)
        .onEach { data ->
            if (!firstDataLogged) {
                firstDataLogged = true
                Log.d(
                    TAG,
                    "data pertama (${data.transactions.size} baris) setelah " +
                            "${SystemClock.uptimeMillis() - createdAt} ms",
                )
            }

            updateState { dashboardState ->
                dashboardState.copy(
                    totalBalance = data.totalBalance,
                    income = data.income,
                    expense = data.expense,
                    remainingBudget = data.remainingBudget,
                    budgetUsedPercentage = data.budgetUsedPercentage,
                    transactions = data.transactions,
                    isLoading = false,
                    error = null,
                )
            }
            lastSnapshot = DashboardSnapshot(
                totalBalance = data.totalBalance,
                income = data.income,
                expense = data.expense,
                remainingBudget = data.remainingBudget,
                budgetUsedPercentage = data.budgetUsedPercentage,
                transactions = data.transactions,
            )
        }
        // Wajib: tanpa catch kegagalan Room bocor ke viewModelScope dan crash.
        // Gagal baca menghentikan indikator dan mengisi error; data lama (snapshot)
        // tidak dibuang supaya layar tetap menampilkan kartu terakhir yang tervalid.
        .catch { e ->
            Log.e(TAG, "gagal memuat data dashboard", e)
            updateState { it.copy(isLoading = false, error = e.toUiText(R.string.tx_load_failed)) }
        }
        .launchIn(viewModelScope)
    }

    private fun navigate(effect: DashboardEffect) {
        viewModelScope.launch {
            sendEffect(effect)
        }
    }

    companion object {
        private const val RECENT_LIMIT = 5

        /** Lihat [DashboardSnapshot] — statis, jadi harus di-reset di antar test. */
        internal var lastSnapshot: DashboardSnapshot? = null
    }
}
