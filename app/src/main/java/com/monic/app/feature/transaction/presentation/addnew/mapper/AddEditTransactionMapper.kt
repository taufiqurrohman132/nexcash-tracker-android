package com.monic.app.feature.transaction.presentation.addnew.mapper

import com.monic.app.core.domain.model.Category
import com.monic.app.core.domain.model.CategoryAndSubcategory
import com.monic.app.feature.account.presentation.main.model.AccountUiModel
import com.monic.app.feature.category.presentation.addnew.constant.CategoryIcons
import com.monic.app.feature.common.extentions.toColor
import com.monic.app.feature.transaction.domain.model.TransactionWithDetails
import com.monic.app.feature.transaction.presentation.addnew.AddEditTransactionState
import com.monic.app.feature.transaction.presentation.addnew.model.TransactionCategoryAndSubModel
import com.monic.app.feature.transaction.presentation.addnew.model.TransactionCategoryItemModel

fun Category.toTransactionCategoryItemModel() = TransactionCategoryItemModel(
    id = id,
    name = name,
    tipe = type,
    icon = CategoryIcons.fromId(iconId),
    iconColor = color.toColor(),
)

fun CategoryAndSubcategory.toUIModel() = TransactionCategoryAndSubModel(
    categoriItem = category.toTransactionCategoryItemModel(),
    subCategoriesItem = subCategories.map { it.toTransactionCategoryItemModel() },
)

fun TransactionWithDetails.toAddEditTransactionState(
    allCategories: List<TransactionCategoryAndSubModel>,
    availableAccounts: List<AccountUiModel>,
) = AddEditTransactionState(
    transactionId = transaction.id,
    type = transaction.typeTransaction,
    amount = transaction.amount,
    nameTransaction = transaction.title,
    selectedCategoryId = transaction.categoryId,
    selectedAccountId = transaction.accountId,
    transactionAt = transaction.dateTime,
    note = transaction.description ?: "",
    allCategories = allCategories,
    availableAccounts = availableAccounts,
    attachmentPath = transaction.receiptUrl,
    attachmentName = transaction.receiptUrl?.substringAfterLast('/'),
    isRecurring = transaction.recurringId != null,
)