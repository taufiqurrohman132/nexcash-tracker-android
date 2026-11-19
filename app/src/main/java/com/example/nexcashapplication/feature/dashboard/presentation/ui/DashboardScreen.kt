package com.example.nexcashapplication.feature.dashboard.presentation.ui

import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.Card
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavHostController
import com.example.nexcashapplication.R
import com.example.nexcashapplication.core.component.FormField
import com.example.nexcashapplication.core.component.TransactionItem
import com.example.nexcashapplication.core.extension.rememberSingleClick
import com.example.nexcashapplication.core.i18n.asString
import com.example.nexcashapplication.core.navigations.Route
import com.example.nexcashapplication.feature.dashboard.presentation.event.DashboardEvent
import com.example.nexcashapplication.feature.dashboard.presentation.state.DashboardState
import com.example.nexcashapplication.feature.dashboard.presentation.ui.components.BalanceCard
import com.example.nexcashapplication.feature.dashboard.presentation.ui.components.BudgetCard
import com.example.nexcashapplication.feature.dashboard.presentation.ui.components.HeaderSection
import com.example.nexcashapplication.feature.dashboard.presentation.ui.components.QuickActionSection
import com.example.nexcashapplication.ui.theme.NexCashApplicationTheme

@Composable
fun DashboardScreen(
    navController: NavHostController,
    modifier: Modifier = Modifier,
    viewModel: DashboardViewModel = hiltViewModel(),
) {
    val state by viewModel.state.collectAsStateWithLifecycle()

    LaunchedEffect(Unit) {
        viewModel.effect.collect { effect ->
            when (effect) {
                DashboardEffect.NavigateToBudgetDetail ->
                    navController.navigate(Route.BudgetRoute.EditMultiple)

                is DashboardEffect.NavigateToTransactionDetail -> {
                    navController.navigate(Route.TransactionRoute.Detail(effect.transactionId))

                }

                DashboardEffect.NavigateToAllTransactions -> {
                    navController.navigate(Route.TransactionRoute.Main) {
                        popUpTo(navController.graph.findStartDestination().id) {
                            saveState = true
                        }
                        restoreState = true
                        launchSingleTop = true
                    }
                }


                DashboardEffect.NavigateToAddTransaction ->
                    navController.navigate(Route.TransactionRoute.AddEdit())

                DashboardEffect.NavigateToNotifications ->
                    navController.navigate(Route.NotificationRoute.Main)

                DashboardEffect.NavigateToProfile ->
                    navController.navigate(Route.SettingsRoute.EditProfile)

                DashboardEffect.NavigateToCategories ->
                    navController.navigate(Route.CategoryRoute.Main)

                DashboardEffect.NavigateToAddAccount ->
                    navController.navigate(Route.AccountRoute.AddEditTypeAccount)

                DashboardEffect.NavigateToStatistics -> {
                    navController.navigate(Route.StatisticRoute.Main) {
                        popUpTo(navController.graph.findStartDestination().id) {
                            saveState = true
                        }
                        restoreState = true
                        launchSingleTop = true
                    }
                }

                // Snackbar host belum ada di layar ini; effect belum dipakai VM.
                is DashboardEffect.ShowError -> Unit
            }
        }
    }

    DashboardContent(
        state = state,
        onEvent = viewModel::onEvent,
        modifier = modifier,
    )
}

@Preview
@Composable
fun DashboardScreenPreview() {
    NexCashApplicationTheme {
        DashboardContent(
            state = DashboardState(),
            onEvent = { event -> },
        )
    }
}

@Composable
fun DashboardContent(
    state: DashboardState,
    onEvent: (DashboardEvent) -> Unit,
    modifier: Modifier = Modifier,
) {

    Scaffold(
        floatingActionButton = {
            val onAddClick = rememberSingleClick { onEvent(DashboardEvent.OnAddTransactionClick) }
            FloatingActionButton(
                containerColor = MaterialTheme.colorScheme.primary,
                contentColor = MaterialTheme.colorScheme.onPrimary,
                onClick = onAddClick,
            ) {
                Icon(
                    imageVector = Icons.Default.Add,
                    contentDescription = null,
                )
            }
        },

        ) { padding ->


        Column(
            modifier = modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(padding),
        ) {

            HeaderSection(
                userName = state.userName,
                onClickNotification = {
                    onEvent(DashboardEvent.OnNotificationClick)
                },
            )

            BalanceCard(
                totalBalance = state.totalBalance,
                income = state.income,
                expense = state.expense,
                isVisible = state.isBalanceVisible,
                onEyeClick = {
                    onEvent(DashboardEvent.OnToggleBalanceVisibility)
                },
            )

            QuickActionSection(
                modifier = Modifier.padding(vertical = 16.dp),
                onKategoriClick = { onEvent(DashboardEvent.OnKategoriClick) },
                onTambahAkunClick = { onEvent(DashboardEvent.OnTambahAkunClick) },
                onStatistikClick = { onEvent(DashboardEvent.OnStatistikClick) },
            )

            BudgetCard(
                remainingBudget = state.remainingBudget,
                progress = state.budgetUsedPercentage,
                onDetailClick = { onEvent(DashboardEvent.OnLihatDetailBudgetClick) },
            )

            FormField(
                title = stringResource(R.string.dash_recent_transactions),
                actionText = stringResource(R.string.semua),
                onActionClick = { onEvent(DashboardEvent.OnSemuaTransaksiClick) },
                modifier = Modifier.padding(horizontal = 16.dp),
            ) {
                Card(
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp)
                            .border(
                                width = 1.dp,
                                color = MaterialTheme.colorScheme.outlineVariant,
                                shape = RoundedCornerShape(16.dp),
                            ),
                ) {
                    if (state.isLoading && state.transactions.isEmpty()) {
                        // frame pertama tanpa cache: area kosong, bukan kartu
                        // "Belum ada transaksi" yang muncul sebelum data sampai
                        Spacer(
                            modifier = Modifier
                                    .fillMaxWidth()
                                    .height(120.dp),
                        )
                    } else if (state.error != null && state.transactions.isEmpty()) {
                        // Gagal memuat & tidak ada data lama: tampilkan pesan error,
                        // bukan "Belum ada transaksi" yang menyesatkan.
                        Text(
                            text = state.error.asString(),
                            style = MaterialTheme.typography.bodyMedium,
                            modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 24.dp),
                            textAlign = TextAlign.Center,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    } else if (state.transactions.isEmpty()) {
                        Text(
                            text = stringResource(R.string.dash_no_transactions),
                            style = MaterialTheme.typography.bodyMedium,
                            modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 24.dp),
                            textAlign = TextAlign.Center,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    } else {
                        // DAO sudah LIMIT 5 → take(5) di sini cuma buang-buang;
                        // lastIndex dihitung sekali, bukan dua kali per baris
                        state.transactions.forEachIndexed { index, transaction ->
                            TransactionItem(
                                transaction = transaction,
                                onClick = {
                                    // id bisa null (data mapper) → event hanya dikirim bila ada
                                    transaction.id?.let { id ->
                                        onEvent(DashboardEvent.OnTransactionClick(id))
                                    }
                                },
                            )

                            if (index != state.transactions.lastIndex) {
                                HorizontalDivider(
                                    color = MaterialTheme.colorScheme.outlineVariant,
                                    modifier = Modifier.padding(horizontal = 16.dp),
                                )
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(20.dp))
        }
    }
}