package com.monic.app.feature.account.presentation.addedit.form

import com.monic.app.core.i18n.UiText

sealed interface AddEditInfoAccountEffect {
    data object NavigateBack : AddEditInfoAccountEffect
    data object NavigateToProviderList : AddEditInfoAccountEffect
    data object AssetSavedNavigateMain : AddEditInfoAccountEffect
    data class ShowError(val message: UiText) : AddEditInfoAccountEffect
}
