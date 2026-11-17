package com.example.nexcashapplication.feature.statistics.presentation.main

import java.time.YearMonth

sealed interface StatistikEvent {
    data object OnGantiBulanClick : StatistikEvent
    data class OnMonthSelected(val month: YearMonth) : StatistikEvent
    data class OnDistribusiTipeChange(val tipe: DistribusiTipe) : StatistikEvent
    data object OnUbahAlokasiClick : StatistikEvent
    data object OnMonthPickerDismiss : StatistikEvent
}
