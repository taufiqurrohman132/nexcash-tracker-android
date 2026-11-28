package com.monic.app.feature.statistics.presentation.main

sealed interface StatistikEffect {
    data object NavigateToUbahAlokasi : StatistikEffect
}
