package com.monic.app.feature.account.presentation.main.mapper

import com.monic.app.feature.account.domain.model.AccountModel
import com.monic.app.feature.account.presentation.addedit.typeoption.mapper.toLabelRes
import com.monic.app.feature.account.presentation.addedit.typeoption.mapper.toUiItem
import com.monic.app.feature.account.presentation.main.model.AccountUiGroupModel
import com.monic.app.feature.account.presentation.main.model.AccountUiModel

fun AccountModel.toAccountUiModel() = AccountUiModel(
    id = id,
    name = name,
    provider = providerAccount,
    balance = currentBalance,
    iconUrl = "",
    type = accountType
)

fun List<AccountModel>.toAccountUiModelList(): List<AccountUiGroupModel> = groupBy {
    it.accountType
}.map { (type, accounts) ->
    AccountUiGroupModel(
        nameGroupRes = type.toLabelRes(),
        listAccount = accounts.sortedByDescending { it.lastUpdateAt }.map { it.toAccountUiModel() },
        iconGroup = type.toUiItem().icon
    )
}

