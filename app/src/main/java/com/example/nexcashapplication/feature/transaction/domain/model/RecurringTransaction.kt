package com.example.nexcashapplication.feature.transaction.domain.model

import com.example.nexcashapplication.core.domain.model.TypeCategory

data class RecurringTransaction(
    val id: String? = null,
    val accountId: String,
    val categoryId: String,
    val type: TypeCategory,
    val title: String,
    val amount: Long,
    val description: String? = null,
    val frequency: RecurrenceFrequency,
    val startDate: Long,
    val endDate: Long? = null,
    val nextDueDate: Long,
    val lastGeneratedAt: Long? = null,
    val isActive: Boolean = true,
    val createdAt: Long = System.currentTimeMillis(),
)
