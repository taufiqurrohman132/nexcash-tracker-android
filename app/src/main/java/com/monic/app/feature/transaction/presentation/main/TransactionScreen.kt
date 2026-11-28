package com.monic.app.feature.transaction.presentation.main

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountBalanceWallet
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AttachMoney
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.Directions
import androidx.compose.material.icons.filled.Fastfood
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.LocalHospital
import androidx.compose.material.icons.filled.Movie
import androidx.compose.material.icons.filled.Receipt
import androidx.compose.material.icons.filled.ShoppingBag
import androidx.compose.material.icons.filled.Today
import androidx.compose.material.icons.outlined.AccountBalanceWallet
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavHostController
import com.monic.app.R
import com.monic.app.core.component.AppEmptyState
import com.monic.app.core.component.IconCircular
import com.monic.app.core.component.MonthNavigator
import com.monic.app.core.component.MonthPicker
import com.monic.app.core.component.TransactionItem
import com.monic.app.core.domain.model.TransactionItemUiModel
import com.monic.app.core.domain.model.TypeCategory
import com.monic.app.core.extension.formatCompact
import com.monic.app.core.extension.formatCurrency
import com.monic.app.core.extension.rememberSingleClick
import com.monic.app.core.extension.smoothShadow
import com.monic.app.core.i18n.asString
import com.monic.app.core.navigations.Route
import com.monic.app.feature.transaction.presentation.main.model.CategoryNameItemUiModel
import com.monic.app.feature.transaction.presentation.main.model.TransactionHeaderUiModel
import com.monic.app.feature.transaction.presentation.main.model.TransactionUiGroupModel
import com.monic.app.ui.theme.NexCashApplicationTheme
import com.monic.app.ui.theme.income
import com.monic.app.ui.theme.warning
import java.time.YearMonth
import kotlin.math.abs

/** Durasi (ms) animasi fade in/out saat item transaksi muncul atau di-collapse. */
const val FADE_ANIMATION_DURATION = 180

/** Durasi (ms) animasi pergeseran pelan saat item lain ditambah/dihapus. */
const val PLACEMENT_ANIMATION_DURATION = 220

@Composable
fun TransactionScreen(
    modifier: Modifier = Modifier,
    viewModel: TransactionViewModel = hiltViewModel(),
    navController: NavHostController,
) {
    val state by viewModel.state.collectAsStateWithLifecycle()

    LaunchedEffect(Unit) {
        viewModel.effect.collect { event ->
            when (event) {
                is TransactionEffect.NavigateToAddTransaction -> navController.navigate(
                    Route.TransactionRoute.AddEdit(),
                )

                is TransactionEffect.NavigateToDetail -> navController.navigate(
                    Route.TransactionRoute.Detail(event.transactionId),
                )

                is TransactionEffect.ShowSnackbar -> {

                }
            }
        }
    }

    TransactionContent(
        state = state,
        onEvent = viewModel::onEvent,
        modifier = modifier,
    )

}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TransactionContent(
    state: TransactionState,
    onEvent: (TransactionEvent) -> Unit,
    modifier: Modifier = Modifier,
) {
    Scaffold(
        topBar = {
            TopAppBar(
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.background,
                ),
                title = {

                    Text(
                        text = stringResource(R.string.tx_title),
                        style = MaterialTheme.typography.headlineMedium,
                        fontWeight = FontWeight.Bold,
                    )
                },
                actions = {
                    MonthNavigator(
                        modifier = Modifier.padding(end = 16.dp),
                        month = state.selectedMonth,
                        onMonthSelected = { onEvent(TransactionEvent.OnMonthSelected(it)) },
                        onOpenPicker = { onEvent(TransactionEvent.OnOpenMonthPicker) },
                    )
                },
            )
        },
        floatingActionButton = {
            val onAddClick = rememberSingleClick { onEvent(TransactionEvent.OnAddTransactionClick) }
            FloatingActionButton(
                onClick = onAddClick,
                containerColor = MaterialTheme.colorScheme.primary,
                contentColor = MaterialTheme.colorScheme.onPrimary,
                shape = CircleShape,
            ) {
                Icon(Icons.Default.Add, contentDescription = null)
            }
        },
    ) { padding ->
        Column(
            modifier = Modifier
                    .padding(padding)
                    .fillMaxWidth(),
        ) {
            OutlinedTextField(
                value = state.searchQuery,
                onValueChange = { onEvent(TransactionEvent.OnSearchQueryChange(it)) },
                placeholder = {
                    Text(
                        text = stringResource(R.string.tx_search_hint),
                        style = MaterialTheme.typography.bodyMedium,
                    )
                },
                leadingIcon = {
                    Icon(Icons.Outlined.Search, contentDescription = null)
                },
                trailingIcon = {
                    if (state.searchQuery.isNotEmpty()) {
                        IconButton(
                            modifier = Modifier.padding(horizontal = 4.dp),
                            onClick = {
                                onEvent(TransactionEvent.OnSearchClear)
                            },
                        ) {
                            Icon(Icons.Default.Clear, contentDescription = null)
                        }
                    }
                },
                modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 8.dp)
                        .height(50.dp),
                shape = RoundedCornerShape(50.dp),
                singleLine = true,
                colors = TextFieldDefaults.colors(
                    focusedIndicatorColor = MaterialTheme.colorScheme.primary,
                    unfocusedIndicatorColor = MaterialTheme.colorScheme.outlineVariant,
                    unfocusedContainerColor = MaterialTheme.colorScheme.surface,
                    focusedContainerColor = MaterialTheme.colorScheme.surface,
                ),
            )

            val allLabel = stringResource(R.string.semua) // ← ambil di sini dulu
            LazyRow(
                contentPadding = PaddingValues(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                items(
                    items = buildList {
                        add(
                            CategoryNameItemUiModel(
                                id = null,
                                nameCategory = allLabel,
                            ),
                        )
                        addAll(state.categoryList)
                    },
                    key = { it?.id ?: null.hashCode() },
                ) { category ->
                    FilterChip(
                        selected = state.selectedCategoryId == category?.id,
                        onClick = { onEvent(TransactionEvent.OnCategorySelected(categoryId = category?.id)) },
                        label = { Text(category?.nameCategory ?: "") },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedLabelColor = MaterialTheme.colorScheme.onPrimary,
                            selectedContainerColor = MaterialTheme.colorScheme.primary,
                            containerColor = MaterialTheme.colorScheme.surface,
                        ),
                        shape = RoundedCornerShape(50.dp),
                    )
                }
            }

            LazyColumn(
                modifier = modifier
                        .fillMaxWidth(),
                contentPadding = PaddingValues(bottom = 88.dp),
                verticalArrangement = Arrangement.spacedBy(0.dp),
            ) {
                if (state.searchQuery.isNotBlank()) {
                    if (state.trasactionsSearchList.isEmpty()) {
                        item(key = "empty_search") {
                            AppEmptyState(
                                icon = Icons.Outlined.Search,
                                title = stringResource(R.string.tx_not_found),
                                isCompact = true,
                            )
                        }
                    } else {
                        itemsIndexed(
                            state.trasactionsSearchList,
                            key = { _, item -> item.id ?: item.hashCode() },
                        ) { index, item ->
                            val isFirst = index == 0
                            val isLast = index == state.trasactionsSearchList.lastIndex
                            val shape = when {
                                isFirst && isLast -> RoundedCornerShape(16.dp)
                                isFirst -> RoundedCornerShape(topStart = 16.dp, topEnd = 16.dp)
                                isLast -> RoundedCornerShape(bottomStart = 16.dp, bottomEnd = 16.dp)
                                else -> RectangleShape
                            }

                            Column(
                                modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 16.dp)
                                        .padding(
                                            top = if (isFirst) 6.dp else 0.dp,
                                            bottom = if (isLast) 10.dp else 0.dp,
                                        )
                                        .clip(shape)
                                        .background(MaterialTheme.colorScheme.surface),
                            ) {
                                TransactionItem(
                                    transaction = item,
                                    onClick = { onEvent(TransactionEvent.OnTransactionClick(item.id)) },
                                )
                                if (!isLast) {
                                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                                }
                            }
                        }
                    }
                } else {
                    // sumary card
                    item(key = "summary_card") {
                        Row(
                            modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 16.dp, vertical = 8.dp),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            SummaryCard(
                                title = stringResource(R.string.tx_today),
                                amount = state.todayTotal,
                                modifier = Modifier.weight(1f),
                                icon = Icons.Default.Today,
                                iconColor = MaterialTheme.colorScheme.error,
                            )
                            SummaryCard(
                                title = stringResource(R.string.tx_this_week),
                                amount = state.weekTotal,
                                modifier = Modifier.weight(1f),
                                icon = Icons.Default.CalendarMonth,
                                iconColor = MaterialTheme.colorScheme.warning,
                            )
                            SummaryCard(
                                title = stringResource(R.string.tx_remaining_budget),
                                amount = state.remainingBudget,
                                modifier = Modifier.weight(1f),
                                icon = Icons.Default.AccountBalanceWallet,
                                iconColor = MaterialTheme.colorScheme.income,
                            )
                        }
                    }

                    if (state.groupedTransactions.isEmpty()) {
                        item(key = "loading_or_empty") {
                            val errorMessage = state.errorMessage
                            when {
                                state.isLoading -> {
                                    // data belum sampai: area kosong dulu, jangan
                                    // buru-buru bilang "tidak ada transaksi"
                                    Spacer(
                                        modifier = Modifier
                                                .fillMaxWidth()
                                                .height(96.dp),
                                    )
                                }

                                // Gagal memuat & tidak ada data lama: tampilkan pesan
                                // error, bukan empty screen "tidak ada transaksi" yang menyesatkan.
                                errorMessage != null -> {
                                    Text(
                                        text = errorMessage.asString(),
                                        modifier = Modifier
                                                .fillMaxWidth()
                                                .padding(vertical = 24.dp),
                                        textAlign = TextAlign.Center,
                                        color = MaterialTheme.colorScheme.error,
                                    )
                                }

                                else -> {
                                    AppEmptyState(
                                        icon = Icons.Outlined.AccountBalanceWallet,
                                        title = stringResource(R.string.tx_empty_title),
                                        description = stringResource(R.string.tx_empty_description),
                                        actionText = stringResource(R.string.tx_empty_action),
                                        onActionClick = {
                                            onEvent(TransactionEvent.OnAddTransactionClick)
                                        },
                                    )
                                }
                            }
                        }
                    } else {
                        state.groupedTransactions.forEach { uiGroupModel ->
                            val isExpanded =
                                !state.collapsGroups.contains(uiGroupModel.header.title)
                            val hasItems = isExpanded && uiGroupModel.listTransaction.isNotEmpty()
                            val headerShape = if (hasItems) {
                                RoundedCornerShape(topStart = 16.dp, topEnd = 16.dp)
                            } else {
                                RoundedCornerShape(16.dp)
                            }

                            stickyHeader(key = uiGroupModel.header.id) {
                                TransactionGroupHeader(
                                    label = uiGroupModel.header.title,
                                    count = uiGroupModel.listTransaction.size,
                                    total = uiGroupModel.header.totalAmount,
                                    isExpanded = isExpanded,
                                    onToggle = {
                                        onEvent(
                                            TransactionEvent.OnGroupToggle(
                                                uiGroupModel.header.title,
                                            ),
                                        )
                                    },
                                    shape = headerShape,
                                    modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(horizontal = 16.dp)
                                            .padding(
                                                top = 10.dp,
                                                bottom = if (hasItems) 0.dp else 4.dp,
                                            )
                                            .smoothShadow(),
                                )
                            }

                            if (isExpanded) {
                                itemsIndexed(
                                    uiGroupModel.listTransaction,
                                    key = { _, item -> item.id ?: item.hashCode() },
                                ) { index, item ->
                                    val isLast = index == uiGroupModel.listTransaction.lastIndex
                                    val itemShape = if (isLast) {
                                        RoundedCornerShape(bottomStart = 16.dp, bottomEnd = 16.dp)
                                    } else {
                                        RectangleShape
                                    }

                                    Column(
                                        modifier = Modifier
                                                .fillMaxWidth()
                                                .padding(horizontal = 16.dp)
                                                .padding(bottom = if (isLast) 10.dp else 0.dp)
                                                .smoothShadow()
                                                .clip(itemShape)
                                                .background(MaterialTheme.colorScheme.surface)
                                                .animateItem(
                                                    fadeInSpec = tween(FADE_ANIMATION_DURATION),
                                                    placementSpec = tween(
                                                        PLACEMENT_ANIMATION_DURATION,
                                                    ),
                                                    fadeOutSpec = tween(FADE_ANIMATION_DURATION),
                                                ),
                                    ) {
                                        TransactionItem(
                                            transaction = item,
                                            onClick = {
                                                onEvent(
                                                    TransactionEvent.OnTransactionClick(
                                                        item.id,
                                                    ),
                                                )
                                            },
                                        )
                                        if (!isLast) {
                                            HorizontalDivider(
                                                modifier = Modifier.padding(
                                                    horizontal = 16.dp,
                                                ),
                                                color = MaterialTheme.colorScheme.outlineVariant,
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }

            MonthPicker(
                visible = state.showMonthPicker,
                currentMonth = state.selectedMonth.monthValue - 1,
                currentYear = state.selectedMonth.year,
                confirmButtonCLicked = { month, year ->
                    onEvent(TransactionEvent.OnMonthSelected(YearMonth.of(year, month + 1)))
                },
                cancelClicked = {
                    onEvent(TransactionEvent.OnMonthPickerDismiss)
                },
            )
        }
    }
}

@Composable
fun TransactionGroupHeader(
    label: String,
    count: Int,
    total: Long,
    isExpanded: Boolean,
    onToggle: () -> Unit,
    modifier: Modifier = Modifier,
    shape: Shape = RoundedCornerShape(16.dp),
) {
    val rotationState by animateFloatAsState(targetValue = if (isExpanded) 180f else 0f)

    Column(
        modifier = modifier
                .clip(shape)
                .background(MaterialTheme.colorScheme.surface),
    ) {
        Row(
            modifier = Modifier
                    .fillMaxWidth()
                    .clickable { onToggle() }
                    .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.SemiBold,
            )

            Spacer(modifier = Modifier.width(12.dp))

            Box(
                modifier = Modifier
                        .background(
                            color = MaterialTheme.colorScheme.surfaceVariant,
                            shape = RoundedCornerShape(50.dp),
                        )
                        .padding(horizontal = 8.dp, vertical = 2.dp),
            ) {
                Text(
                    text = "$count",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            Spacer(Modifier.weight(1f))

            val isPositive = total >= 0
            Text(
                text = stringResource(
                    R.string.tx_group_net_format,
                    if (isPositive) "+" else "-",
                    abs(total).formatCurrency(),
                ),
                color = if (isPositive) MaterialTheme.colorScheme.income else Color.Red,
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.SemiBold,
            )

            Icon(
                imageVector = Icons.Default.KeyboardArrowDown,
                modifier = Modifier
                        .padding(start = 4.dp)
                        .rotate(rotationState),
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                contentDescription = null,
            )
        }
        if (isExpanded) {
            HorizontalDivider(
                modifier = Modifier.padding(horizontal = 16.dp),
                color = MaterialTheme.colorScheme.outlineVariant,
            )
        }
    }
}

@Composable
fun SummaryCard(
    title: String,
    amount: Long,
    modifier: Modifier,
    icon: ImageVector,
    iconColor: Color,
) {
    Column(
        modifier = modifier
                .smoothShadow(elevation = 8.dp, shape = RoundedCornerShape(16.dp))
                .clip(RoundedCornerShape(16.dp))
                .background(MaterialTheme.colorScheme.surface)
                .padding(10.dp),
    ) {
        IconCircular(
            icon = icon,
            iconColor = iconColor,
            backgroundColor = iconColor.copy(alpha = 0.1f),
            iconSize = 26.dp,
            iconToCountainerRatio = 2,
        )
        Text(
            modifier = Modifier.padding(vertical = 4.dp),
            text = title,
            maxLines = 1,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            style = MaterialTheme.typography.bodySmall,
        )
        Text(
            text = amount.formatCompact(),
            style = MaterialTheme.typography.titleSmall,
            maxLines = 1,
            softWrap = false,
            fontWeight = FontWeight.SemiBold,
        )
    }
}

val categoryList: List<CategoryNameItemUiModel> = listOf(
    CategoryNameItemUiModel(
        id = "Semua",
        nameCategory = "Semua",
    ),
    CategoryNameItemUiModel(
        id = "Makanan & Minuman",
        nameCategory = "Makanan & Minuman",
    ),
    CategoryNameItemUiModel(
        id = "Transportasi",
        nameCategory = "Transportasi",
    ),
    CategoryNameItemUiModel(
        id = "Belanja",
        nameCategory = "Belanja",
    ),
    CategoryNameItemUiModel(
        id = "Tagihan",
        nameCategory = "Tagihan",
    ),

    )


val groupedTransactions: List<TransactionUiGroupModel> = listOf(
    TransactionUiGroupModel(
        header = TransactionHeaderUiModel(
            id = "group_1",
            title = "Hari Ini, 17 Agustus 2026",
            time = "1755388800000L", // epoch millis untuk 17 Agu 2026
            totalAmount = 4_250_000L, // net (income - expense) grup ini
            isExpanded = true,
        ),
        listTransaction = listOf(
            TransactionItemUiModel(
                id = "trx_1",
                name = "Gaji Bulanan",
                time = "08:00",
                amount = 5_000_000L,
                typeTransaction = TypeCategory.INCOME,
                category = "Gaji",
                account = "Bank BCA",
                icon = Icons.Default.AttachMoney,
                iconColor = Color(0xFF003DFF),
            ),
            TransactionItemUiModel(
                id = "trx_2",
                name = "Makan Siang Warteg",
                time = "12:30",
                amount = 25_000L,
                typeTransaction = TypeCategory.INCOME,
                category = "Makanan & Minuman",
                account = "Cash",
                icon = Icons.Default.Fastfood,
                iconColor = Color(0xFF003DFF),

                ),
            TransactionItemUiModel(
                id = "trx_3",
                name = "Bensin Motor",
                time = "14:15",
                amount = 50_000L,
                typeTransaction = TypeCategory.INCOME,
                category = "Transportasi",
                account = "Cash",
                icon = Icons.Default.Directions,
                iconColor = Color(0xFF003DFF),

                ),
            TransactionItemUiModel(
                id = "trx_4",
                name = "Beli Baju",
                time = "16:45",
                amount = 275_000L,
                typeTransaction = TypeCategory.INCOME,
                category = "Belanja",
                account = "Bank BCA",
                icon = Icons.Default.ShoppingBag,
                iconColor = Color(0xFF003DFF),

                ),
            TransactionItemUiModel(
                id = "trx_5",
                name = "Tagihan Listrik",
                time = "19:00",
                amount = 400_000L,
                typeTransaction = TypeCategory.INCOME,
                category = "Tagihan",
                account = "Bank BCA",
                icon = Icons.Default.Receipt,
                iconColor = Color(0xFF003DFF),

                ),
        ),
    ),
    TransactionUiGroupModel(
        header = TransactionHeaderUiModel(
            id = "group_2",
            title = "Kemarin, 16 Agustus 2026",
            time = "1755302400000L", // epoch millis untuk 16 Agu 2026
            totalAmount = -180_000L,
            isExpanded = false,
        ),
        listTransaction = listOf(
            TransactionItemUiModel(
                id = "trx_6",
                name = "Nonton Bioskop",
                time = "20:00",
                amount = 100_000L,
                typeTransaction = TypeCategory.INCOME,
                category = "Hiburan",
                account = "Cash",
                icon = Icons.Default.Movie,
                iconColor = Color(0xFF003DFF),

                ),
            TransactionItemUiModel(
                id = "trx_7",
                name = "Beli Obat",
                time = "10:20",
                amount = 80_000L,
                typeTransaction = TypeCategory.INCOME,
                category = "Kesehatan",
                account = "Cash",
                icon = Icons.Default.LocalHospital,
                iconColor = Color(0xFF003DFF),

                ),
        ),
    ),
)

@Preview
@Composable
private fun TransactionScreenPreview() {
    NexCashApplicationTheme {
        TransactionContent(
            state = TransactionState(
                searchQuery = "",
                categoryList = categoryList,
                selectedCategoryId = "Semua",
                groupedTransactions = groupedTransactions,
                collapsGroups = setOf(groupedTransactions[0].header.title),
            ),
            onEvent = {},
        )
    }
}
