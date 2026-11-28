package com.monic.app.feature.transaction.domain.model

import com.monic.app.core.domain.model.Category
import com.monic.app.feature.account.domain.model.AccountModel

data class TransactionWithDetails(
    val transaction: Transaction,
    val account: AccountModel? = null,
    val category: Category? = null,
) {

}
