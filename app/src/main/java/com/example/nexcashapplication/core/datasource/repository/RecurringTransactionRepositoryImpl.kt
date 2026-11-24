package com.example.nexcashapplication.core.datasource.repository

import com.example.nexcashapplication.core.datasource.local.dao.RecurringTransactionDao
import com.example.nexcashapplication.core.datasource.local.model.RecurringTransactionEntity
import com.example.nexcashapplication.core.domain.model.TypeCategory
import com.example.nexcashapplication.core.domain.repository.RecurringTransactionRepository
import com.example.nexcashapplication.feature.transaction.domain.model.RecurrenceFrequency
import com.example.nexcashapplication.feature.transaction.domain.model.RecurringTransaction
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import java.util.UUID
import javax.inject.Inject

class RecurringTransactionRepositoryImpl @Inject constructor(
    private val dao: RecurringTransactionDao,
) : RecurringTransactionRepository {

    override suspend fun getDueRecurringTransactions(currentDate: Long): List<RecurringTransaction> {
        return dao.getDueRecurringTransactions(currentDate).map { it.toDomain() }
    }

    override suspend fun getById(id: String): RecurringTransaction? {
        return dao.getById(id)?.toDomain()
    }

    override fun getAllRecurringTransactions(): Flow<List<RecurringTransaction>> {
        return dao.getAllFlow().map { list -> list.map { it.toDomain() } }
    }

    override suspend fun insert(recurring: RecurringTransaction) {
        dao.insert(recurring.toEntity())
    }

    override suspend fun update(recurring: RecurringTransaction) {
        dao.update(recurring.toEntity())
    }

    override suspend fun deactivate(id: String) {
        dao.deactivate(id)
    }

    override suspend fun delete(id: String) {
        dao.delete(id)
    }

    private fun RecurringTransactionEntity.toDomain() = RecurringTransaction(
        id = id,
        accountId = accountId,
        categoryId = categoryId,
        type = TypeCategory.valueOf(type.uppercase()),
        title = title,
        amount = amount,
        description = description,
        frequency = RecurrenceFrequency.valueOf(frequency.uppercase()),
        startDate = startDate,
        endDate = endDate,
        nextDueDate = nextDueDate,
        lastGeneratedAt = lastGeneratedAt,
        isActive = isActive,
        createdAt = createdAt,
    )

    private fun RecurringTransaction.toEntity() = RecurringTransactionEntity(
        id = id ?: UUID.randomUUID().toString(),
        accountId = accountId,
        categoryId = categoryId,
        type = type.name.lowercase(),
        title = title,
        amount = amount,
        description = description,
        frequency = frequency.name,
        startDate = startDate,
        endDate = endDate,
        nextDueDate = nextDueDate,
        lastGeneratedAt = lastGeneratedAt,
        isActive = isActive,
        createdAt = createdAt,
    )
}
