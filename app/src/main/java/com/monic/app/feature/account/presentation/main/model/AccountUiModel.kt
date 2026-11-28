package com.monic.app.feature.account.presentation.main.model

import androidx.compose.runtime.Immutable
import com.monic.app.feature.account.domain.model.TypeAccount
import com.monic.app.feature.account.presentation.addedit.form.model.AccountProviderUiModel


@Immutable
data class AccountUiModel(
    val id: String? = null,
    val name: String,
    val provider: AccountProviderUiModel?,
    val type: TypeAccount = TypeAccount.OTHER,
    val balance: Long,
    val iconUrl: String? = null,
)