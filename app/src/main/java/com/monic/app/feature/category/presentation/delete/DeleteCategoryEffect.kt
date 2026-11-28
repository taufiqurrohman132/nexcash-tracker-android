package com.monic.app.feature.category.presentation.delete

import com.monic.app.core.i18n.UiText

sealed interface DeleteCategoryEffect {
    data object NavigateBack : DeleteCategoryEffect
    data class ShowError(val message: UiText) : DeleteCategoryEffect
    data object DeleteSuccess : DeleteCategoryEffect
}
