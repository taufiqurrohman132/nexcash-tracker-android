package com.monic.app.feature.transaction.data.worker

import android.content.Context
import androidx.hilt.work.HiltWorker
import androidx.work.CoroutineWorker
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.WorkerParameters
import com.monic.app.R
import com.monic.app.core.i18n.withAppLocale
import com.monic.app.core.notification.NotificationHelper
import com.monic.app.feature.transaction.domain.usecase.ProcessRecurringTransactionsUseCase
import dagger.assisted.Assisted
import dagger.assisted.AssistedInject
import java.util.concurrent.TimeUnit

@HiltWorker
class RecurringTransactionWorker @AssistedInject constructor(
    @Assisted appContext: Context,
    @Assisted params: WorkerParameters,
    private val processRecurringTransactions: ProcessRecurringTransactionsUseCase,
    private val notificationHelper: NotificationHelper,
) : CoroutineWorker(appContext, params) {

    override suspend fun doWork(): Result = runCatching {
        val generatedCount = processRecurringTransactions()

        if (generatedCount > 0 && notificationHelper.canPost()) {
            val localizedContext = applicationContext.withAppLocale()
            val title = localizedContext.getString(R.string.notif_recurring_tx_title)
            val body = localizedContext.getString(R.string.notif_recurring_tx_body, generatedCount)

            notificationHelper.post(
                id = NOTIFICATION_ID,
                channelId = NotificationHelper.CHANNEL_REMINDER,
                title = title,
                body = body,
                destination = NotificationHelper.DEST_NOTIFICATIONS,
            )
        }
        Result.success()
    }.fold(
        onSuccess = { it },
        onFailure = { Result.retry() },
    )

    companion object {
        const val UNIQUE_NAME = "periodic_recurring_transactions_worker"
        const val NOTIFICATION_ID = 88291

        fun schedule(context: Context) {
            val workRequest = PeriodicWorkRequestBuilder<RecurringTransactionWorker>(
                1, TimeUnit.DAYS,
            ).build()

            WorkManager.getInstance(context).enqueueUniquePeriodicWork(
                UNIQUE_NAME,
                ExistingPeriodicWorkPolicy.KEEP,
                workRequest,
            )
        }
    }
}
