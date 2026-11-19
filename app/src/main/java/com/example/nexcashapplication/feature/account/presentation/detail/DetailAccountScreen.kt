package com.example.nexcashapplication.feature.account.presentation.detail

import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountBalanceWallet
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ArrowDownward
import androidx.compose.material.icons.filled.ArrowUpward
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.Category
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Movie
import androidx.compose.material.icons.filled.Replay
import androidx.compose.material.icons.filled.Restaurant
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.material.icons.filled.Work
import androidx.compose.material3.AssistChip
import androidx.compose.material3.AssistChipDefaults
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHostState
import com.example.nexcashapplication.core.component.AppSnackbarHost
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavHostController
import com.example.nexcashapplication.R
import com.example.nexcashapplication.core.component.AppBackButton
import com.example.nexcashapplication.core.component.AppButton
import com.example.nexcashapplication.core.component.AppEmptyState
import com.example.nexcashapplication.core.component.FormField
import com.example.nexcashapplication.core.component.TransactionItem
import com.example.nexcashapplication.core.domain.model.TransactionItemUiModel
import com.example.nexcashapplication.core.extension.formatCurrency
import com.example.nexcashapplication.core.i18n.UiText
import com.example.nexcashapplication.core.i18n.asString
import com.example.nexcashapplication.core.i18n.resolve
import com.example.nexcashapplication.core.navigations.Route
import com.example.nexcashapplication.core.navigations.Route.AccountRoute.*
import com.example.nexcashapplication.core.navigations.Route.TransactionRoute.*
import com.example.nexcashapplication.feature.account.domain.model.TypeAccount
import com.example.nexcashapplication.feature.account.presentation.addedit.form.model.AccountProviderUiModel
import com.example.nexcashapplication.feature.account.presentation.main.mapper.labelResId
import com.example.nexcashapplication.feature.account.presentation.shared.component.DeleteAccountDialog
import com.example.nexcashapplication.core.domain.model.TypeCategory
import kotlinx.coroutines.flow.collectLatest

@Composable
fun DetailAccountScreen(
    viewModel: DetailAccountViewModel = hiltViewModel(),
    navController: NavHostController,
    modifier: Modifier = Modifier,
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }
    val context = LocalContext.current

    LaunchedEffect(Unit) {
        viewModel.effect.collectLatest { effect ->
            when (effect) {
                DetailAccountEffect.NavigateBack -> navController.popBackStack()
                DetailAccountEffect.NavigateBackAfterDelete -> {
                    navController.popBackStack()
                }

                is DetailAccountEffect.NavigateToAddTransaction -> {
                    navController.navigate(
                        Route.TransactionRoute.AddEdit(accountId = effect.assetId),
                    )
                }

                is DetailAccountEffect.NavigateToAllTransactions -> {
                    navController.navigate(
                        Route.TransactionRoute.All(accountId = effect.assetId),
                    )
                }
                is DetailAccountEffect.NavigateToAssetSettings -> TODO()
                is DetailAccountEffect.NavigateToEditAssetName -> navController.navigate(
                    AddEditInfo(accountId = effect.assetId),
                )

                is DetailAccountEffect.NavigateToTransactionDetail -> {
                    navController.navigate(
                        Route.TransactionRoute.Detail(effect.transactionId),
                    )
                }

                is DetailAccountEffect.ShowSnackbar -> {
                    snackbarHostState.showSnackbar(effect.message.resolve(context))
                }
                is DetailAccountEffect.ShowToast -> {
                    Toast.makeText(context, effect.message.resolve(context), Toast.LENGTH_SHORT).show()
                }
            }
        }
    }

    DetailAssetContent(
        state = state,
        onEvent = viewModel::onEvent,
        snackbarHostState = snackbarHostState,
    )

}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DetailAssetContent(
    state: DetailAccountState,
    onEvent: (DetailAccountEvent) -> Unit,
    snackbarHostState: SnackbarHostState,
    modifier: Modifier = Modifier,
) {
    Scaffold(
        snackbarHost = { AppSnackbarHost(snackbarHostState) },
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = state.assetName,
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.SemiBold,
                    )
                },
                navigationIcon = {
                    AppBackButton(onClick = { onEvent(DetailAccountEvent.OnBackClick) })
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.surface),
            )
        },

        ) { padding ->
        val errorMessage = state.errorMessage
        when {
            state.isLoading -> {
                Spacer(
                    Modifier
                            .fillMaxSize()
                            .padding(padding),
                )
            }

            // Gagal memuat detail akun: tampilkan pesan + coba lagi, bukan layar
            // dengan saldo Rp 0 yang menyesatkan.
            errorMessage != null -> {
                Column(
                    modifier = Modifier
                            .fillMaxSize()
                            .padding(padding)
                            .padding(horizontal = 20.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center,
                ) {
                    Text(
                        text = errorMessage.asString(),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.error,
                        textAlign = TextAlign.Center,
                    )
                    Spacer(Modifier.height(16.dp))
                    AppButton(
                        title = stringResource(R.string.acct_retry),
                        onClick = { onEvent(DetailAccountEvent.OnRetryLoad) },
                    )
                }
            }

            else -> {
                Column(
                    modifier = Modifier
                            .fillMaxSize()
                            .padding(padding)
                            .verticalScroll(rememberScrollState())
                            .padding(horizontal = 20.dp),
                ) {
                    Spacer(Modifier.height(16.dp))
                    BalanceCard(state)
                    Spacer(Modifier.height(16.dp))
                    MonthlyCashFlowCard(state)
                    Spacer(Modifier.height(16.dp))
                    AppButton(
                        title = stringResource(R.string.acct_transaction),
                        onClick = { onEvent(DetailAccountEvent.OnAddTransactionClick) },
                        modifier = Modifier.fillMaxWidth(),
                    )
                    Spacer(Modifier.height(20.dp))
                    FormField(
                        title = stringResource(R.string.acct_recent_transactions),
                        icon = Icons.Default.Replay,
                        actionText = if (state.recentTransactions.isNotEmpty()) stringResource(R.string.acct_see_all) else null,
                        onActionClick = { onEvent(DetailAccountEvent.OnLihatSemuaClick) },
                    ) {
                        RecentTransactionsSection(
                            transactions = state.filteredTransactions,
                            selectedFilter = state.selectedFilter,
                            onFilterChange = { onEvent(DetailAccountEvent.OnFilterChange(it)) },
                            onItemClick = { id ->
                                onEvent(DetailAccountEvent.OnTransactionClick(id))
                            },
                            onAddTransactionClick = {
                                onEvent(DetailAccountEvent.OnAddTransactionClick)
                            },
                        )
                    }
                    Spacer(Modifier.height(24.dp))
                    AssetSettingsSection(onEvent)
                    Spacer(Modifier.height(24.dp))
                }
            }


        }
        state.deleteDialogDesision?.let {
            DeleteAccountDialog(
                dialogDesision = it,
                onDismiss = { onEvent(DetailAccountEvent.OnDismissDeleteDialog) },
                onConfirm = { onEvent(DetailAccountEvent.OnConfirmDelete) },
            )
        }
//        if (state.showDeleteConfirmation) {
//            AlertDialog(
//                onDismissRequest = { onEvent(DetailAccountEvent.OnDismissDeleteDialog) },
//                title = { Text("Hapus Aset Ini?") },
//                text = { Text("Tindakan ini akan menghapus \"${state.assetName}\" beserta seluruh transaksi terkait. Tindakan ini tidak dapat dibatalkan.") },
//                confirmButton = {
//                    TextButton(
//                        onClick = { onEvent(DetailAccountEvent.OnConfirmDelete) },
//                    ) { Text("Hapus", color = MaterialTheme.colorScheme.error) }
//                },
//                dismissButton = {
//                    TextButton(onClick = { onEvent(DetailAccountEvent.OnDismissDeleteDialog) }) {
//                        Text("Batal")
//                    }
//                },
//            )
//        }
    }
}

@Composable
fun AssetSettingsSection(onEvent: (DetailAccountEvent) -> Unit) {
    Column {
        Text(
            stringResource(R.string.acct_asset_settings),
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Spacer(Modifier.height(8.dp))
        SettingsRow(
            icon = Icons.Default.Edit,
            label = stringResource(R.string.acct_edit_asset),
            tint = MaterialTheme.colorScheme.primary,
            background = MaterialTheme.colorScheme.primary.copy(alpha = 0.1f),
            onClick = { onEvent(DetailAccountEvent.OnEditAccountClick) },
        )
        Spacer(Modifier.height(10.dp))
        SettingsRow(
            icon = Icons.Default.DeleteOutline,
            label = stringResource(R.string.acct_delete_this_asset),
            tint = MaterialTheme.colorScheme.error,
            background = MaterialTheme.colorScheme.errorContainer,
            onClick = { onEvent(DetailAccountEvent.OnDeleteAccountClick) },
        )
    }
}


@Composable
private fun SettingsRow(
    icon: ImageVector,
    label: String,
    tint: Color,
    background: Color,
    onClick: () -> Unit,
) {
    Row(
        modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(14.dp))
                .background(background)
                .clickable(onClick = onClick)
                .padding(horizontal = 16.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(icon, contentDescription = null, tint = tint, modifier = Modifier.size(18.dp))
        Spacer(Modifier.width(10.dp))
        Text(label, color = tint, style = MaterialTheme.typography.labelLarge)
    }
}


@Composable
private fun RecentTransactionsSection(
    transactions: List<TransactionItemUiModel>,
    selectedFilter: AccountTransactionFilter,
    onFilterChange: (AccountTransactionFilter) -> Unit,
    onItemClick: (String?) -> Unit,
    onAddTransactionClick: () -> Unit,
) {

    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        modifier = Modifier
                .fillMaxWidth()
                .border(
                    width = 1.dp,
                    color = MaterialTheme.colorScheme.outlineVariant,
                    shape = RoundedCornerShape(16.dp),
                ),
    ) {
        Column {
            Row(
                modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                FilterChip(
                    selected = selectedFilter == AccountTransactionFilter.ALL,
                    onClick = { onFilterChange(AccountTransactionFilter.ALL) },
                    label = { Text(stringResource(R.string.acct_filter_all), style = MaterialTheme.typography.labelSmall) },
                )
                FilterChip(
                    selected = selectedFilter == AccountTransactionFilter.INCOME,
                    onClick = { onFilterChange(AccountTransactionFilter.INCOME) },
                    label = { Text(stringResource(R.string.acct_filter_income), style = MaterialTheme.typography.labelSmall) },
                )
                FilterChip(
                    selected = selectedFilter == AccountTransactionFilter.EXPENSE,
                    onClick = { onFilterChange(AccountTransactionFilter.EXPENSE) },
                    label = { Text(stringResource(R.string.acct_filter_expense), style = MaterialTheme.typography.labelSmall) },
                )
            }

            HorizontalDivider(
                color = MaterialTheme.colorScheme.outlineVariant,
            )

            if (transactions.isEmpty()) {
                AppEmptyState(
                    icon = Icons.Default.Replay,
                    title = stringResource(R.string.acct_recent_empty),
                    description = stringResource(R.string.acct_recent_empty_desc),
                    actionText = stringResource(R.string.acct_transaction),
                    onActionClick = onAddTransactionClick,
                    isCompact = true,
                )
            } else {
                transactions.take(6).forEachIndexed { index, transaction ->
                    TransactionItem(
                        transaction = transaction,
                        onClick = { id ->
                            onItemClick(id)
                        },
                    )

                    if (index != transactions.take(6).lastIndex) {
                        HorizontalDivider(
                            modifier = Modifier.padding(horizontal = 16.dp),
                            color = MaterialTheme.colorScheme.outlineVariant,
                        )
                    }
                }
            }
        }
    }

}

@Composable
fun MonthlyCashFlowCard(
    state: DetailAccountState,
    modifier: Modifier = Modifier,
) {
    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        modifier = modifier
                .fillMaxWidth()
                .border(
                    width = 1.dp,
                    color = MaterialTheme.colorScheme.outlineVariant,
                    shape = RoundedCornerShape(16.dp),
                ),
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
        ) {
            Text(
                text = stringResource(R.string.acct_cash_flow_title),
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface,
            )

            Spacer(Modifier.height(12.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                // Pemasukan
                Column(modifier = Modifier.weight(1f)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Default.ArrowDownward,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(16.dp),
                        )
                        Spacer(Modifier.width(4.dp))
                        Text(
                            text = stringResource(R.string.acct_monthly_income),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = "+ ${state.monthlyIncome.formatCurrency()}",
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary,
                    )
                }

                Spacer(Modifier.width(16.dp))

                // Pengeluaran
                Column(modifier = Modifier.weight(1f)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Default.ArrowUpward,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.error,
                            modifier = Modifier.size(16.dp),
                        )
                        Spacer(Modifier.width(4.dp))
                        Text(
                            text = stringResource(R.string.acct_monthly_expense),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = "- ${state.monthlyExpense.formatCurrency()}",
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.error,
                    )
                }
            }

            Spacer(Modifier.height(12.dp))
            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
            Spacer(Modifier.height(10.dp))

            // Net Flow
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = stringResource(R.string.acct_net_flow),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                val isSurplus = state.netFlow >= 0
                val netColor = if (isSurplus) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.error
                val statusText = if (isSurplus) stringResource(R.string.acct_net_flow_surplus) else stringResource(R.string.acct_net_flow_deficit)
                Text(
                    text = "${if (isSurplus) "+ " else ""}${state.netFlow.formatCurrency()} ($statusText)",
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.Bold,
                    color = netColor,
                )
            }
        }
    }
}

@Composable
private fun ActionButtons(onEvent: (DetailAccountEvent) -> Unit) {
    Button(
        onClick = { onEvent(DetailAccountEvent.OnAddTransactionClick) },
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        contentPadding = PaddingValues(14.dp),
        colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary, contentColor = MaterialTheme.colorScheme.onPrimary),
    ) {
        Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(18.dp))
        Spacer(Modifier.width(6.dp))
        Text(
            stringResource(R.string.acct_transaction),
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
        )
    }
}


@Composable
fun BalanceCard(
    state: DetailAccountState,
    modifier: Modifier = Modifier,
) {
    Card(
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.08f),
        ),
        modifier = modifier
                .fillMaxWidth()
                .border(
                    width = 1.dp,
                    color = MaterialTheme.colorScheme.primary.copy(alpha = 0.2f),
                    shape = RoundedCornerShape(20.dp),
                ),
    ) {
        Column(
            modifier = Modifier.padding(18.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    stringResource(R.string.acct_total_balance),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Box(
                    modifier = Modifier
                            .clip(RoundedCornerShape(50.dp))
                            .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.12f))
                            .padding(horizontal = 10.dp, vertical = 4.dp),
                ) {
                    Text(
                        stringResource(state.typeAccount.labelResId),
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.primary,
                    )
                }
            }
            Spacer(Modifier.height(8.dp))
            Text(
                text = state.balance.formatCurrency(),
                style = MaterialTheme.typography.headlineLarge,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface,
            )
            Spacer(Modifier.height(6.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                state.providers?.name?.let { providerName ->
                    Text(
                        text = providerName,
                        style = MaterialTheme.typography.bodySmall,
                        fontWeight = FontWeight.Medium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }

                if (state.totalTransactionsCount > 0) {
                    Text(
                        text = stringResource(R.string.acct_total_tx_count_format, state.totalTransactionsCount),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }

            if (state.assetSharePercent > 0f) {
                Spacer(Modifier.height(10.dp))
                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))
                Spacer(Modifier.height(8.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = "📊  " + stringResource(R.string.acct_asset_share_format, state.assetSharePercent),
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.primary,
                        fontWeight = FontWeight.SemiBold,
                    )
                }
            }
        }
    }
}

// AssetDetailScreenPreview.kt
val dummyTransactions = listOf(
    TransactionItemUiModel(
        id = "1",
        name = "Gaji Bulanan",
        time = "08:00",
        amount = 8_500_000,
        typeTransaction = TypeCategory.INCOME,
        category = "Gaji",
        account = "BCA",
        icon = Icons.Default.AccountBalanceWallet,
        iconColor = Color.Black,
    ),
    TransactionItemUiModel(
        id = "2",
        name = "Makan Siang",
        time = "12:30",
        amount = 35_000,
        typeTransaction = TypeCategory.INCOME,
        category = "Makanan & Minuman",
        account = "Cash",
        icon = Icons.Default.Restaurant,
        iconColor = Color.Black,
    ),
    TransactionItemUiModel(
        id = "3",
        name = "Langganan Netflix",
        time = "10:15",
        amount = 54_000,
        typeTransaction = TypeCategory.INCOME,
        category = "Hiburan",
        account = "Gopay",
        icon = Icons.Default.Movie,
        iconColor = Color.Black,
    ),
    TransactionItemUiModel(
        id = "4",
        name = "Bensin Motor",
        time = "07:45",
        amount = 25_000,
        typeTransaction = TypeCategory.INCOME,
        category = "Transportasi",
        account = "Cash",
        icon = Icons.Default.LocationOn,
        iconColor = Color.Black,
    ),
    TransactionItemUiModel(
        id = "5",
        name = "Freelance Project",
        time = "16:20",
        amount = 1_200_000,
        typeTransaction = TypeCategory.INCOME,
        category = "Freelance",
        account = "BCA",
        icon = Icons.Default.Work,
        iconColor = Color.Black,
    ),
    TransactionItemUiModel(
        id = "6",
        name = "Belanja Bulanan",
        time = "19:00",
        amount = 450_000,
        typeTransaction = TypeCategory.INCOME,
        category = "Belanja",
        account = "Gopay",
        icon = Icons.Default.ShoppingCart,
        iconColor = Color.Black,
    ),
    TransactionItemUiModel(
        id = "7",
        name = "Tagihan Listrik",
        time = "09:10",
        amount = 180_000,
        typeTransaction = TypeCategory.INCOME,
        category = "Tagihan",
        account = "BCA",
        icon = Icons.Default.Bolt,
        iconColor = Color.Black,
    ),
    TransactionItemUiModel(
        id = "8",
        name = "Transfer dari Teman",
        time = "14:05",
        amount = 200_000,
        typeTransaction = TypeCategory.INCOME,
        category = null,
        account = null,
        icon = Icons.Default.Category,
        iconColor = Color.Black,
    ),
)

private val dummyState = DetailAccountState(
    isLoading = false,
    assetName = "BCA Utama",
    typeAccount = TypeAccount.OTHER,
    balance = 12_450_000L,
    providers = AccountProviderUiModel("kd", "SEABANK", TypeAccount.DEBIT_CARD, Color.Red),
    recentTransactions = dummyTransactions,
    showDeleteConfirmation = false,
)

@Preview(showBackground = true)
@Composable
private fun AssetDetailContentPreview() {
    MaterialTheme {
        DetailAssetContent(
            state = dummyState,
            onEvent = {},
            snackbarHostState = remember { SnackbarHostState() },
        )
    }
}

@Preview(showBackground = true, name = "Loading State")
@Composable
private fun AssetDetailContentLoadingPreview() {
    MaterialTheme {
        DetailAssetContent(
            state = dummyState.copy(isLoading = true),
            onEvent = {},
            snackbarHostState = remember { SnackbarHostState() },
        )
    }
}

@Preview(showBackground = true, name = "Delete Confirmation")
@Composable
private fun AssetDetailContentDeleteDialogPreview() {
    MaterialTheme {
        DetailAssetContent(
            state = dummyState.copy(showDeleteConfirmation = true),
            onEvent = {},
            snackbarHostState = remember { SnackbarHostState() },
        )
    }
}

@Preview(showBackground = true, name = "Empty Transactions")
@Composable
private fun AssetDetailContentEmptyPreview() {
    MaterialTheme {
        DetailAssetContent(
            state = dummyState.copy(recentTransactions = emptyList()),
            onEvent = {},
            snackbarHostState = remember { SnackbarHostState() },
        )
    }
}