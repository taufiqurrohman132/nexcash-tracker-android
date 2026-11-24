package com.example.nexcashapplication.core.domain.repository

import com.example.nexcashapplication.feature.transaction.domain.model.RecurringTransaction
import kotlinx.coroutines.flow.Flow

interface RecurringTransactionRepository {
    suspend fun getDueRecurringTransactions(currentDate: Long): List<RecurringTransaction>
    suspend fun getById(id: String): RecurringTransaction?
    fun getAllRecurringTransactions(): Flow<List<RecurringTransaction>>
    suspend fun insert(recurring: RecurringTransaction)
    suspend fun update(recurring: RecurringTransaction)
    suspend fun deactivate(id: String)
    suspend fun delete(id: String)
}
