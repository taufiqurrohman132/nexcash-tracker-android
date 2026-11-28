package com.monic.app.feature.category.presentation.detail

import com.monic.app.core.ui.UiState
import com.monic.app.feature.category.presentation.detail.model.DetailCategoryUiModel

data class DetailCategoryState(
    val dataState: UiState<DetailCategoryUiModel> = UiState.Loading,
    val isTransactionsLoadingMore: Boolean = false,
    val canLoadMoreTransactions: Boolean = true,
)