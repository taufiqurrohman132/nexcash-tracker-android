package com.monic.app.feature.account.presentation.addedit.typeoption

import com.monic.app.core.i18n.UiText
import com.monic.app.feature.account.domain.model.TypeAccount

sealed interface AddEditTypeAccountEffect {
    data class NavigateToAddEditInfoAccount(val typeAccount: TypeAccount) : AddEditTypeAccountEffect
    data object NavigateBack : AddEditTypeAccountEffect
    data class ShowError(val message: UiText) : AddEditTypeAccountEffect
}