package com.monic.app.feature.account.data.mapper

import com.monic.app.core.datasource.local.model.AccountEntity
import com.monic.app.feature.account.domain.model.AccountModel
import com.monic.app.feature.account.domain.model.TypeAccount
import com.monic.app.feature.account.presentation.addedit.form.catalog.ProviderCatalog
import java.util.UUID

fun AccountModel.toEntity() = AccountEntity(
    id = id ?: UUID.randomUUID().toString(),
    name = name,
    accountType = accountType.name.lowercase(),
    providerId = providerAccount?.id,
    currentBalance = currentBalance,
    isActive = isActive,
    deletedAt = deletedAt,
    lastUpdateAt = System.currentTimeMillis(),
)

fun AccountEntity.toDomain() = AccountModel(
    id = id,
    name = name,
    accountType = TypeAccount.valueOf(accountType.uppercase()),
    providerAccount = providerId?.let {
        ProviderCatalog.getById(it)
    },
    currentBalance = currentBalance,
    isActive = isActive,
    deletedAt = deletedAt,
    lastUpdateAt = lastUpdateAt,
)