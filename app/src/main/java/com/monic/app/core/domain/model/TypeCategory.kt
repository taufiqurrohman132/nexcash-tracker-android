package com.monic.app.core.domain.model

import androidx.annotation.Keep
import androidx.annotation.StringRes
import com.monic.app.R
import kotlinx.serialization.Serializable

/**
 * Tipe kategori.
 *
 * [labelResId] adalah kunci string resource untuk teks tampilan — resolve di UI dengan
 * `stringResource(tipe.labelResId)`, jangan ubah jadi `String` (biar ikut bahasa aktif).
 * `name.lowercase()` tetap dipakai untuk keperluan persistensi/query, bukan tampilan.
 */
@Keep
@Serializable
enum class TypeCategory(@StringRes val labelResId: Int) {
    EXPENSE(R.string.cat_type_expense),
    INCOME(R.string.cat_type_income),
}
