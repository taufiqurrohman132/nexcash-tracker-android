package com.monic.app.feature.account.presentation.addedit.form.model

import androidx.compose.ui.graphics.Color
import com.monic.app.feature.account.domain.model.TypeAccount

data class AccountProviderUiModel(
    val id: String,
    val name: String,
    val typeAccount: TypeAccount,
    val color: Color,
    val shortLabel: String
)
