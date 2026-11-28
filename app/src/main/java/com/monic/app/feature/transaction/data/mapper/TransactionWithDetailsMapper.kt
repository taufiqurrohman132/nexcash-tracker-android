package com.monic.app.feature.transaction.data.mapper

import com.monic.app.core.datasource.local.mapper.toDomain
import com.monic.app.core.datasource.local.model.TransactionWithDetailsEntity
import com.monic.app.feature.account.data.mapper.toDomain
import com.monic.app.feature.transaction.domain.model.TransactionWithDetails

fun TransactionWithDetailsEntity.toDomain() = TransactionWithDetails(
    transaction = transaction.toDomain(),
    category = category?.toDomain(),
    account = account?.toDomain(),
)