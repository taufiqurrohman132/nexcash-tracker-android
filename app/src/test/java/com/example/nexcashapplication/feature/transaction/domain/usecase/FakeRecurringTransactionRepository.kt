package com.example.nexcashapplication.feature.transaction.domain.usecase

import com.example.nexcashapplication.core.domain.repository.RecurringTransactionRepository
import com.example.nexcashapplication.feature.transaction.domain.model.RecurringTransaction
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow

class FakeRecurringTransactionRepository : RecurringTransactionRepository {
    val items = mutableListOf<RecurringTransaction>()
    private val _flow = MutableStateFlow<List<RecurringTransaction>>(emptyList())

    override suspend fun getDueRecurringTransactions(currentDate: Long): List<RecurringTransaction> {
        return items.filter { it.isActive && it.nextDueDate <= currentDate }
    }

    override suspend fun getById(id: String): RecurringTransaction? {
        return items.find { it.id == id }
    }

    override fun getAllRecurringTransactions(): Flow<List<RecurringTransaction>> {
        return _flow.asStateFlow()
    }

    override suspend fun insert(recurring: RecurringTransaction) {
        items.removeAll { it.id == recurring.id }
        items.add(recurring)
        _flow.value = items.toList()
    }

    override suspend fun update(recurring: RecurringTransaction) {
        val index = items.indexOfFirst { it.id == recurring.id }
        if (index != -1) {
            items[index] = recurring
            _flow.value = items.toList()
        }
    }

    override suspend fun deactivate(id: String) {
        val index = items.indexOfFirst { it.id == id }
        if (index != -1) {
            items[index] = items[index].copy(isActive = false)
            _flow.value = items.toList()
        }
    }

    override suspend fun delete(id: String) {
        items.removeAll { it.id == id }
        _flow.value = items.toList()
    }
}
