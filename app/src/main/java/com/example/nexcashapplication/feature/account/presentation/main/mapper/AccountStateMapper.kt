package com.example.nexcashapplication.feature.account.presentation.main.mapper

import com.example.nexcashapplication.feature.account.domain.model.AccountModel
import com.example.nexcashapplication.feature.account.presentation.addedit.typeoption.mapper.toLabelRes
import com.example.nexcashapplication.feature.account.presentation.addedit.typeoption.mapper.toUiItem
import com.example.nexcashapplication.feature.account.presentation.main.model.AccountUiGroupModel
import com.example.nexcashapplication.feature.account.presentation.main.model.AccountUiModel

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

