package com.monic.app

import android.app.Application
import android.app.LocaleManager
import android.os.Build
import android.util.Log
import androidx.hilt.work.HiltWorkerFactory
import androidx.work.Configuration
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import com.monic.app.core.currency.AppCurrencyHolder
import com.monic.app.core.domain.model.AppLanguage
import com.monic.app.core.i18n.AppLocale
import com.monic.app.core.notification.NotificationHelper
import com.monic.app.feature.budgets.domain.usecase.EnsureUpToDateBudgetsUseCase
import com.monic.app.feature.notification.data.DailyReminderWorker
import com.monic.app.feature.notification.presentation.main.SystemAlertNotifier
import com.monic.app.feature.settings.domain.repository.SettingsRepository
import com.monic.app.feature.transaction.data.worker.RecurringTransactionWorker
import com.monic.app.feature.transaction.domain.usecase.ProcessRecurringTransactionsUseCase
import dagger.hilt.android.HiltAndroidApp
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlinx.coroutines.runBlocking
import java.time.Duration
import java.time.ZonedDateTime
import java.util.concurrent.TimeUnit
import javax.inject.Inject

@HiltAndroidApp
class MyApps : Application(), Configuration.Provider {

    /** Dibutuhkan WorkManager untuk membangun worker bertanda @HiltWorker. */
    @Inject
    lateinit var workerFactory: HiltWorkerFactory

    @Inject
    lateinit var ensureUpToDateBudgets: EnsureUpToDateBudgetsUseCase

    @Inject
    lateinit var processRecurringTransactions: ProcessRecurringTransactionsUseCase

    @Inject
    lateinit var notificationHelper: NotificationHelper

    @Inject
    lateinit var systemAlertNotifier: SystemAlertNotifier

    @Inject
    lateinit var settingsRepository: SettingsRepository

    private val applicationScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    /**
     * Menggantikan initializer bawaan WorkManager (dimatikan di AndroidManifest). Dibaca saat
     * pertama kali `WorkManager.getInstance()` dipanggil — yaitu setelah injeksi Hilt di bawah,
     * jadi [workerFactory] sudah terisi.
     */
    override val workManagerConfiguration: Configuration
        get() = Configuration.Builder()
                .setWorkerFactory(workerFactory)
                .build()

    override fun onCreate() {
        super.onCreate() // injeksi field @Inject selesai di sini

        // Bahasa harus sudah benar SEBELUM Activity/Worker mana pun membuat teks
        // (nama channel notifikasi, judul reminder, format tanggal & angka, dst.).
        applyInitialLocale()

        // Mata uang tampilan mengikuti pengaturan; blocking sekali lalu reaktif.
        applyInitialCurrency()

        // Wajib sebelum notify() apa pun; aman dipanggil berulang.
        notificationHelper.ensureChannels()

        // Lazy generation: generate periode anggaran berikutnya saat aplikasi dibuka.
        // Flow Room akan re-emit begitu baris baru masuk, jadi UI ikut tersinkron.
        applicationScope.launch {
            runCatching { ensureUpToDateBudgets() }
                    .onFailure { Log.e(TAG, "Gagal generate periode anggaran", it) }
            runCatching { processRecurringTransactions() }
                    .onFailure { Log.e(TAG, "Gagal memproses transaksi berulang", it) }
        }

        // Alert budget: reaktif terhadap transaksi, tanpa WorkManager — lihat kelasnya.
        systemAlertNotifier.start(applicationScope)

        scheduleDailyReminder()
        RecurringTransactionWorker.schedule(this)
    }

    /**
     * Terapkan bahasa aplikasi sejak awal proses.
     *
     * Membaca DataStore secara blocking (sekali per start, file-nya kecil) karena locale harus
     * terpasang sebelum [MainActivity] ter-attach — kalau async, layar pertama bisa kedip bahasa
     * lama. Di API 33+, pilihan bahasa per-aplikasi dari System Settings menang atas DataStore
     * supaya keduanya tidak pernah bentrok; kalau berbeda, DataStore ikut disinkronkan.
     */
    private fun applyInitialLocale() {
        val stored =
            runCatching { runBlocking { settingsRepository.settings.first() }.language.code }
                    .onFailure { Log.e(TAG, "Gagal membaca bahasa tersimpan", it) }
                    .getOrNull() ?: AppLanguage.ENGLISH.code

        val system = systemLanguageCode()
        val code = system ?: stored

        if (AppLanguage.entries.none { it.code == code }) {
            AppLocale.apply(AppLanguage.ENGLISH.code)
            return
        }
        AppLocale.apply(code)

        if (system != null && system != stored) {
            applicationScope.launch {
                runCatching { settingsRepository.updateLanguage(code) }
            }
        }
    }

    /**
     * Mata uang tampilan mengikuti pengaturan — blocking sekali (pola [applyInitialLocale])
     * supaya frame pertama sudah memakai simbol yang benar, lalu collect Flow agar perubahan
     * dari layar pengaturan Mata Uang langsung terlihat tanpa perlu Activity recreate.
     */
    private fun applyInitialCurrency() {
        runCatching {
            AppCurrencyHolder.set(runBlocking { settingsRepository.settings.first() }.currency)
        }.onFailure { Log.e(TAG, "Gagal membaca mata uang tersimpan", it) }

        applicationScope.launch(Dispatchers.Main.immediate) {
            settingsRepository.settings.collect { AppCurrencyHolder.set(it.currency) }
        }
    }

    /** Bahasa per-aplikasi yang diatur di System Settings — null kalau belum pernah diatur. */
    private fun systemLanguageCode(): String? {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU) return null
        val locales =
            runCatching { getSystemService(LocaleManager::class.java)?.applicationLocales }
                    .getOrNull() ?: return null
        return if (locales.isEmpty) null else locales[0].language
    }

    /**
     * Pengingat "belum ada transaksi hari ini" sekitar pukul 21.00.
     *
     * `KEEP` membuat penjadwalan ini idempotent — dipanggil tiap start aplikasi, tetapi work
     * yang sudah ada tidak diganti (jadwalnya jangan di-reset tiap kali app dibuka).
     */
    private fun scheduleDailyReminder() {
        val request = PeriodicWorkRequestBuilder<DailyReminderWorker>(1, TimeUnit.DAYS)
                .setInitialDelay(millisUntilNext(DAILY_REMINDER_HOUR), TimeUnit.MILLISECONDS)
                .build()

        val workManager = WorkManager.getInstance(this)
        // Nama berversi jam: ganti DAILY_REMINDER_HOUR → jadwal lama dibatalkan, jadwal baru dibuat.
        workManager.cancelUniqueWork(DailyReminderWorker.UNIQUE_NAME)
        for (h in 0..23) {
            if (h != DAILY_REMINDER_HOUR) workManager.cancelUniqueWork("${DailyReminderWorker.UNIQUE_NAME}_h$h")
        }
        workManager.enqueueUniquePeriodicWork(
            "${DailyReminderWorker.UNIQUE_NAME}_h$DAILY_REMINDER_HOUR",
            ExistingPeriodicWorkPolicy.KEEP,
            request,
        )
    }

    /**
     * Jarak menuju [hour] berikutnya — initial delay untuk penjadwalan di atas.
     * Sudah lewat jamnya → hitung ke hari berikutnya.
     */
    private fun millisUntilNext(
        hour: Int,
        now: ZonedDateTime = ZonedDateTime.now(),
    ): Long {
        var next = now.toLocalDate().atTime(hour, 0).atZone(now.zone)
        if (!next.isAfter(now)) next = next.plusDays(1)
        return Duration.between(now, next).toMillis()
    }

    private companion object {
        const val TAG = "MyApps"

        /** Jam pengingat — perkiraan, bukan jam eksak (WorkManager bukan alarm). */
        const val DAILY_REMINDER_HOUR = 21
    }
}
