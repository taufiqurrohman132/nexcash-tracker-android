package com.monic.app.feature.account.presentation.addedit.typeoption

import androidx.compose.runtime.Immutable
import com.monic.app.core.i18n.UiText
import com.monic.app.feature.account.domain.model.TypeAccount
import com.monic.app.feature.account.presentation.addedit.typeoption.model.TypeAccountItem

@Immutable
data class AddEditTypeAccountState(
    val isLoading: Boolean = false,
    val typeAccountSelected: TypeAccount? = null,
    val isNextEnabled: Boolean = false,
    val listTypeAccounts: List<TypeAccountItem> = emptyList(),
    /** Gagal memuat daftar tipe akun; null = tidak ada error. */
    val error: UiText? = null,
)