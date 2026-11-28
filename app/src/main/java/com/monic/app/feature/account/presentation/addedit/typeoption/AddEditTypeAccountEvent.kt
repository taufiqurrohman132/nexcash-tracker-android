package com.monic.app.feature.account.presentation.addedit.typeoption

import com.monic.app.feature.account.domain.model.TypeAccount

sealed interface AddEditTypeAccountEvent {
    data object OnNextClick : AddEditTypeAccountEvent
    data object OnBackClick : AddEditTypeAccountEvent
    data class OnTypeAccountSelected(val typeAccount: TypeAccount) : AddEditTypeAccountEvent
}