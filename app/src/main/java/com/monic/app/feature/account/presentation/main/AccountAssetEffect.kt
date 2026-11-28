package com.monic.app.feature.account.presentation.main

import com.monic.app.core.i18n.UiText

sealed interface AccountAssetEffect {
    data object NavigateToAddAccount : AccountAssetEffect
    data class NavigateToAccountDetail(val accountId: String?) : AccountAssetEffect
    data class ShowError(val message: UiText) : AccountAssetEffect
}
