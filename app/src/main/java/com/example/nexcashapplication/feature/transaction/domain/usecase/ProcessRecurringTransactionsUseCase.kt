package com.example.nexcashapplication.feature.transaction.domain.usecase

import androidx.room.withTransaction
import com.example.nexcashapplication.core.datasource.local.dao.AccountDao
import com.example.nexcashapplication.core.datasource.local.dao.RecurringTransactionDao
import com.example.nexcashapplication.core.datasource.local.dao.TransactionDao
import com.example.nexcashapplication.core.datasource.local.database.NexCashDatabase
import com.example.nexcashapplication.core.datasource.local.model.TransactionEntity
import com.example.nexcashapplication.feature.transaction.domain.model.RecurrenceFrequency
import java.time.Instant
import java.time.ZoneId
import java.util.UUID
import javax.inject.Inject

class ProcessRecurringTransactionsUseCase @Inject constructor(
    private val db: NexCashDatabase,
    private val recurringTransactionDao: RecurringTransactionDao,
    private val transactionDao: TransactionDao,
    private val accountDao: AccountDao,
) {
    suspend operator fun invoke(now: Long = System.currentTimeMillis()): Int {
        val dueTemplates = recurringTransactionDao.getDueRecurringTransactions(now)
        if (dueTemplates.isEmpty()) return 0

        var totalGenerated = 0

        for (template in dueTemplates) {
            db.withTransaction {
                var currentDueDate = template.nextDueDate
                var generatedForTemplate = 0
                var active = template.isActive
                val frequency = runCatching {
                    RecurrenceFrequency.valueOf(template.frequency.uppercase())
                }.getOrDefault(RecurrenceFrequency.MONTHLY)

                while (currentDueDate <= now && generatedForTemplate < MAX_CYCLES_PER_RUN) {
                    val entity = TransactionEntity(
                        id = UUID.randomUUID().toString(),
                        accountId = template.accountId,
                        categoryId = template.categoryId,
                        type = template.type,
                        title = template.title,
                        amount = template.amount,
                        description = template.description,
                        source = "recurring",
                        receiptUrl = null,
                        transactionDate = currentDueDate,
                        deletedAt = null,
                        recurringId = template.id,
                    )

                    val isIncome = template.type.equals("income", ignoreCase = true)
                    val delta = if (isIncome) template.amount else -template.amount
                    accountDao.adjustBalance(template.accountId, delta)
                    transactionDao.insertTransaction(entity)

                    totalGenerated++
                    generatedForTemplate++

                    currentDueDate = calculateNextDueDate(currentDueDate, frequency)
                    if (template.endDate != null && currentDueDate > template.endDate) {
                        active = false
                        break
                    }
                }

                recurringTransactionDao.update(
                    template.copy(
                        nextDueDate = currentDueDate,
                        lastGeneratedAt = now,
                        isActive = active,
                    ),
                )
            }
        }

        return totalGenerated
    }

    companion object {
        const val MAX_CYCLES_PER_RUN = 24

        fun calculateNextDueDate(
            currentMillis: Long,
            frequency: RecurrenceFrequency,
            zoneId: ZoneId = ZoneId.systemDefault(),
        ): Long {
            val zdt = Instant.ofEpochMilli(currentMillis).atZone(zoneId)
            val nextZdt = when (frequency) {
                RecurrenceFrequency.DAILY -> zdt.plusDays(1)
                RecurrenceFrequency.WEEKLY -> zdt.plusWeeks(1)
                RecurrenceFrequency.MONTHLY -> zdt.plusMonths(1)
                RecurrenceFrequency.YEARLY -> zdt.plusYears(1)
            }
            return nextZdt.toInstant().toEpochMilli()
        }
    }
}
