package com.example.nexcashapplication.feature.transaction.presentation.addnew

import com.example.nexcashapplication.core.domain.model.TypeCategory
import com.example.nexcashapplication.feature.account.presentation.main.model.AccountUiModel
import com.example.nexcashapplication.feature.transaction.presentation.addnew.model.TransactionCategoryItemModel

sealed interface AddEditTransactionEvent {

    data object OnBackClick : AddEditTransactionEvent

    data class OnTypeChange(
        val type: TypeCategory,
    ) : AddEditTransactionEvent


    /**
     * Buka/tutup sheet Category.
     *
     * @param autoAdvance kalau `true`, setelah kategori **selesai** dipilih (sheet
     * tertutup) sheet Account langsung dibuka otomatis — jalur cepat dari tombol
     * Next keyboard. Tap biasa / tutup pakai scrim = `false` jadi tidak lanjut.
     */
    data class OnCategoryClick(
        val autoAdvance: Boolean = false,
    ) : AddEditTransactionEvent
    data class OnCategorySelected(
        val category: TransactionCategoryItemModel,
    ) : AddEditTransactionEvent

    /**
     * Sheet Category ditutup tanpa memilih (scrim / drag-down).
     *
     * Sengaja terpisah dari [OnCategoryClick] yang toggle dari baris form:
     * dismiss selalu berarti "tutup", sekaligus membatalkan penanda alur cepat
     * supaya sheet Account tidak ikut kebuka.
     */
    data object OnCategoryDismiss : AddEditTransactionEvent

    data object OnAccountClick : AddEditTransactionEvent
    data class OnAccountSelected(
        val account: AccountUiModel,
    ) : AddEditTransactionEvent

    /** Sheet Account ditutup tanpa memilih (scrim / drag-down). */
    data object OnAccountDismiss : AddEditTransactionEvent

    data object OnDateClick : AddEditTransactionEvent
    data class OnDateChange(
        val date: Long,
    ) : AddEditTransactionEvent

    data object OnTimeClick : AddEditTransactionEvent

    /**
     * Bawa jam saja (bukan `Instant`): tanggalnya diambil dari state saat ini di
     * ViewModel, supaya memilih jam tidak mereset tanggal ke hari ini.
     */
    data class OnTimeChange(
        val hour: Int,
        val minute: Int,
    ) : AddEditTransactionEvent

    data class OnNoteChange(
        val note: String,
    ) : AddEditTransactionEvent

    data class OnNameTransactionChange(
        val name: String,
    ) : AddEditTransactionEvent

    data class OnAmountChange(
        val amount: String,
    ) : AddEditTransactionEvent

    data object OnAttachmentClick : AddEditTransactionEvent

    data class OnAttachmentSelected(
        val filePath: String,
        val fileName: String,
    ) : AddEditTransactionEvent

    data object OnRemoveAttachmentClick : AddEditTransactionEvent

    data class OnRecurringChange(
        val isRecurring: Boolean,
    ) : AddEditTransactionEvent

    data class OnFrequencyChange(
        val frequency: com.example.nexcashapplication.feature.transaction.domain.model.RecurrenceFrequency,
    ) : AddEditTransactionEvent

    data object OnSaveClick : AddEditTransactionEvent
}