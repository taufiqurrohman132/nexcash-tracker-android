package com.monic.app.feature.transaction.presentation.detail.mapper

import com.monic.app.R
import com.monic.app.core.extension.formatCurrency
import com.monic.app.core.i18n.uiText
import com.monic.app.feature.account.presentation.main.mapper.toAccountUiModel
import com.monic.app.feature.category.presentation.mapper.toUiModel
import com.monic.app.feature.transaction.domain.model.TransactionWithDetails
import com.monic.app.core.domain.model.TypeCategory
import com.monic.app.feature.transaction.presentation.detail.model.AttachmentUiModel
import com.monic.app.feature.transaction.presentation.detail.model.DetailTransactionUiModel
import com.monic.app.feature.transaction.presentation.detail.state.DeleteTransactionDialogUiState


fun TransactionWithDetails.toDetailTransactionUiModel(): DetailTransactionUiModel {
    return DetailTransactionUiModel(
        transactionId = transaction.id,
        name = transaction.title,
        amount = transaction.amount,
        type = transaction.typeTransaction,
        dateTime = transaction.dateTime,
        category = category?.toUiModel(),   // asumsi ada mapper ini; ganti kalau udah UI model
//        status = transaction.status,        // asumsi ada field status di domain; sesuaikan
        account = account?.toAccountUiModel(),      // sama, asumsi ada mapper
        note = transaction.description,
        attachment = transaction.receiptUrl?.let { url ->
            val fileName = url.substringAfterLast('/')
            val file = java.io.File(url)
            val sizeLabel = if (file.exists()) {
                val kb = file.length() / 1024
                if (kb > 1024) String.format(java.util.Locale.US, "%.1f MB", kb / 1024f) else "$kb KB"
            } else ""
            AttachmentUiModel(
                fileName = fileName,
                fileSizeLabel = sizeLabel,
                thumbnailUri = url,
            )
        },
    )
}

// dialog
fun DetailTransactionUiModel.toDeleteDialogUiState(): DeleteTransactionDialogUiState {
    val accountName = account?.name ?: ""
    val formattedAmount = amount.formatCurrency()
    return DeleteTransactionDialogUiState(
        title = name,
        formattedAmount = formattedAmount,
        // label tipe: kunci resource (bukan `type.name` mentah) — di-resolve di Composable
        typeLabelRes = type.labelResId,
        accountName = accountName,
        balanceEffectText = if (type == TypeCategory.EXPENSE) {
            uiText(R.string.tx_balance_effect_expense, accountName, formattedAmount)
        } else {
            uiText(R.string.tx_balance_effect_income, accountName, formattedAmount)
        },
    )
}
