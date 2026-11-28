package com.monic.app.feature.transaction.presentation.main.model

import com.monic.app.core.domain.model.TransactionItemUiModel

data class TransactionUiGroupModel(
    val header: TransactionHeaderUiModel,
    val listTransaction: List<TransactionItemUiModel>,
)

