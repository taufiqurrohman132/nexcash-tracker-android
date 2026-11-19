package com.example.nexcashapplication.feature.category.presentation.detail;

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountBalanceWallet
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.Category
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.LocalGasStation
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.Movie
import androidx.compose.material.icons.filled.Replay
import androidx.compose.material.icons.filled.Restaurant
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.material.icons.filled.Work
import androidx.compose.material.icons.outlined.Description
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.outlined.Notifications
import androidx.compose.material.icons.outlined.ShowChart
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavHostController
import com.example.nexcashapplication.R
import com.example.nexcashapplication.core.component.AppBackButton
import com.example.nexcashapplication.core.component.AppEmptyState
import com.example.nexcashapplication.core.component.AppSnackbarHost
import com.example.nexcashapplication.core.component.FormField
import com.example.nexcashapplication.core.component.TransactionItem
import com.example.nexcashapplication.core.domain.model.TransactionItemUiModel
import com.example.nexcashapplication.core.domain.model.TypeCategory
import com.example.nexcashapplication.core.extension.formatCompact
import com.example.nexcashapplication.core.extension.formatCurrency
import com.example.nexcashapplication.core.extension.rememberSingleClick
import com.example.nexcashapplication.core.i18n.resolve
import com.example.nexcashapplication.core.navigations.Route
import com.example.nexcashapplication.core.navigations.Route.CategoryRoute.AddNew
import com.example.nexcashapplication.core.navigations.Route.CategoryRoute.Delete
import com.example.nexcashapplication.core.ui.dataOrNull
import com.example.nexcashapplication.feature.category.presentation.addnew.constant.CategoryIcons
import com.example.nexcashapplication.feature.category.presentation.detail.model.DetailCategoryUiModel
import com.example.nexcashapplication.feature.category.presentation.detail.model.ParentBudgetUiModel
import com.example.nexcashapplication.feature.category.presentation.detail.model.TREND_FILTER_ALL
import com.example.nexcashapplication.feature.category.presentation.detail.model.TREND_FILTER_TOTAL
import com.example.nexcashapplication.feature.category.presentation.detail.model.TrendFilterOption
import com.example.nexcashapplication.feature.category.presentation.shared.model.CategoryUiItemModel
import com.example.nexcashapplication.ui.theme.NexCashApplicationTheme
import com.patrykandpatrick.vico.compose.cartesian.CartesianChartHost
import com.patrykandpatrick.vico.compose.cartesian.axis.HorizontalAxis
import com.patrykandpatrick.vico.compose.cartesian.axis.VerticalAxis
import com.patrykandpatrick.vico.compose.cartesian.axis.rememberAxisGuidelineComponent
import com.patrykandpatrick.vico.compose.cartesian.data.CartesianChartModelProducer
import com.patrykandpatrick.vico.compose.cartesian.data.CartesianLayerRangeProvider
import com.patrykandpatrick.vico.compose.cartesian.data.CartesianValueFormatter
import com.patrykandpatrick.vico.compose.cartesian.data.lineSeries
import com.patrykandpatrick.vico.compose.cartesian.layer.LineCartesianLayer
import com.patrykandpatrick.vico.compose.cartesian.layer.rememberLine
import com.patrykandpatrick.vico.compose.cartesian.layer.rememberLineCartesianLayer
import com.patrykandpatrick.vico.compose.cartesian.marker.DefaultCartesianMarker
import com.patrykandpatrick.vico.compose.cartesian.marker.LineCartesianLayerMarkerTarget
import com.patrykandpatrick.vico.compose.cartesian.marker.rememberDefaultCartesianMarker
import com.patrykandpatrick.vico.compose.cartesian.rememberCartesianChart
import com.patrykandpatrick.vico.compose.common.Fill
import com.patrykandpatrick.vico.compose.common.Insets
import com.patrykandpatrick.vico.compose.common.component.ShapeComponent
import com.patrykandpatrick.vico.compose.common.component.rememberLineComponent
import com.patrykandpatrick.vico.compose.common.component.rememberShapeComponent
import com.patrykandpatrick.vico.compose.common.component.rememberTextComponent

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
        icon = Icons.Default.LocalGasStation,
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

@Composable
fun DetailCategoryScreen(
    viewModel: DetailCategoryViewModel = hiltViewModel(),
    modifier: Modifier = Modifier,
    navController: NavHostController,
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }
    val context = LocalContext.current

    LaunchedEffect(Unit) {
        viewModel.effect.collect { effect ->
            when (effect) {
                DetailCategoryEffect.NavigateBack -> navController.popBackStack()
                is DetailCategoryEffect.NavigateToAddSubCategory -> navController.navigate(
                    AddNew(parentId = effect.parentId),
                )

                is DetailCategoryEffect.NavigateToAddTransaction -> {
                    navController.navigate(Route.TransactionRoute.AddEdit)
                }

                is DetailCategoryEffect.NavigateToAllSubCategories -> {
                    navController.navigate(
                        Route.CategoryRoute.SubCategoryList(
                            effect.categoryId,
                            effect.categoryName,
                        ),
                    )
                }

                is DetailCategoryEffect.NavigateToAllTransactions -> {
                    navController.navigate(
                        Route.TransactionRoute.All(categoryId = effect.categoryId),
                    )
                }

                is DetailCategoryEffect.NavigateToEditCategory -> navController.navigate(
                    AddNew(effect.categoryId),
                )

                is DetailCategoryEffect.NavigateToSubCategoryDetail -> navController.navigate(
                    Route.CategoryRoute.Detail(effect.subCategoryId),
                )

                is DetailCategoryEffect.NavigateToSubCategoryManagement -> {
                    // Navigate to management
                }

                is DetailCategoryEffect.NavigateToTransactionDetail -> navController.navigate(
                    Route.TransactionRoute.Detail(effect.transactionId),
                )

                DetailCategoryEffect.ShowMenuBottomSheet -> {
                    // Show sheet
                }

                is DetailCategoryEffect.ShowSnackbar -> {
                    snackbarHostState.showSnackbar(effect.message.resolve(context))
                }

                is DetailCategoryEffect.NavigateToDeleteCategory -> navController.navigate(
                    Delete(
                        categoryId = effect.categoryId,
                        typeCategory = effect.typeCategory,
                    ),
                )

                is DetailCategoryEffect.NavigateToEditBudget -> {
                    navController.navigate(
                        Route.BudgetRoute.AddEdit(categoryId = effect.categoryId),
                    )
                }
            }
        }
    }

    DetailCategoryContent(
        state = state.dataState.dataOrNull ?: DetailCategoryUiModel(null),
        onEvent = viewModel::onEvent,
        snackbarHostState = snackbarHostState,
    )

}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DetailCategoryContent(
    state: DetailCategoryUiModel,
    onEvent: (DetailCategoryEvent) -> Unit,
    snackbarHostState: SnackbarHostState? = null,
    modifier: Modifier = Modifier,
) {
    var showActionMenu by remember { mutableStateOf(false) }

    // Pola "sub ngikut induk": sub tanpa budget sendiri memakai kartu anggaran induk;
    // sub yang sudah punya budget sendiri (data lama) tetap tampil apa adanya.
    val isSubCategory = state.category?.parentId != null
    val hasOwnBudget = (state.category?.totalBudget ?: 0L) > 0L

    // Anggaran hanya untuk kategori pengeluaran: pemasukan tidak punya "sisa/terpakai"
    // (penjagaan simpan ada di SaveBudgetUseCase).
    val isIncomeCategory = state.category?.typeCategory == TypeCategory.INCOME

    // Preview cukup panggil tanpa snackbar host — null = buat sendiri di sini.
    val hostState = snackbarHostState ?: remember { SnackbarHostState() }

    Scaffold(
        snackbarHost = { AppSnackbarHost(hostState) },
        topBar = {
            TopAppBar(
                title = {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        state.category?.icon?.icon?.let {
                            Icon(
                                imageVector = it,
                                contentDescription = null,
                                tint = state.category.color,
                                modifier = Modifier
                                        .padding(end = 8.dp)
                                        .size(20.dp),
                            )
                        }
                        Text(
                            text = state.category?.name
                                ?: stringResource(R.string.cat_detail_title),
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.SemiBold,
                        )
                    }
                },
                navigationIcon = {
                    AppBackButton(onClick = { onEvent(DetailCategoryEvent.OnBackClick) })
                },
                actions = {
                    IconButton(
                        modifier = Modifier.padding(horizontal = 8.dp),
                        onClick = { showActionMenu = true },
                    ) {
                        Icon(
                            Icons.Default.MoreVert,
                            contentDescription = stringResource(R.string.cat_menu_desc),
                        )
                    }

                    DropdownMenu(
                        expanded = showActionMenu,
                        onDismissRequest = { showActionMenu = false },
                        shape = RoundedCornerShape(16.dp),
                        containerColor = MaterialTheme.colorScheme.surface,
                    ) {
                        DropdownMenuItem(
                            text = { Text(stringResource(R.string.cat_edit_category)) },
                            leadingIcon = {
                                Icon(Icons.Default.Edit, contentDescription = null)
                            },
                            onClick = {
                                showActionMenu = false
                                onEvent(DetailCategoryEvent.OnEditClick)
                            },
                        )
                        DropdownMenuItem(
                            text = { Text(stringResource(R.string.cat_delete_category)) },
                            leadingIcon = {
                                Icon(Icons.Default.Delete, contentDescription = null)
                            },
                            onClick = {
                                showActionMenu = false
                                onEvent(DetailCategoryEvent.OnDeleteClick)
                            },
                        )
                    }
                },
            )
        },
        floatingActionButton = {
            if (state.category?.parentId == null) {
                val onAddClick =
                    rememberSingleClick { onEvent(DetailCategoryEvent.OnAddSubCategoryClick) }
                ExtendedFloatingActionButton(
                    shape = CircleShape,
                    onClick = onAddClick,
                    containerColor = MaterialTheme.colorScheme.primary,
                    icon = {
                        Icon(
                            imageVector = Icons.Default.Add,
                            tint = MaterialTheme.colorScheme.onPrimary,
                            contentDescription = null, // udah ada text di sebelahnya
                        )
                    },
                    text = {
                        Text(
                            text = stringResource(R.string.cat_fab_subcategory),
                            color = MaterialTheme.colorScheme.onPrimary,
                        )
                    },
                )
            }
        },
    ) { padding ->
        Column(
            modifier = Modifier
                    .fillMaxSize()
                    .padding(padding)
                    .padding(horizontal = 16.dp)
                    .verticalScroll(rememberScrollState()),
//            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            Spacer(Modifier.height(4.dp)) // pengganti contentPadding top

            if (!isIncomeCategory) {
                if (isSubCategory && !hasOwnBudget) {
                    // Sub ngikut induk: kartu ini menampilkan budget induk + kontribusi sub.
                    SubCategoryBudgetCard(parentInfo = state.parentInfo)
                } else {
                    BudgetSummaryCard(
                        totalBudget = state.category?.totalBudget?.formatCurrency() ?: "0",
                        used = state.category?.usedBudget?.formatCurrency() ?: "0",
                        remaining = state.category?.remainingBudget?.formatCurrency() ?: "0",
                        usedPersentage = state.category?.usedPercentage ?: 0,
                    )
                }
                Spacer(Modifier.height(16.dp))
            }

            QuickActionsRow(
                // Edit Budget hanya untuk kategori pengeluaran & induk
                // (atau sub ber-budget lama yang masih bisa diedit)
                showEditBudget = !isIncomeCategory && (!isSubCategory || hasOwnBudget),
                onEditBudgetClick = { onEvent(DetailCategoryEvent.OnEditBudgetClick) },
                onSetNotificationClick = { onEvent(DetailCategoryEvent.OnSetNotificationClick) },
                onAddNoteClick = { onEvent(DetailCategoryEvent.OnAddNoteClick) },
            )


            FormField(
                title = if (state.category?.typeCategory == TypeCategory.INCOME) {
                    stringResource(R.string.cat_income_trend)
                } else {
                    stringResource(R.string.cat_expense_trend)
                },
                actionText = stringResource(R.string.cat_last_7_days),
                onActionClick = { },
            ) {
                if (state.hasSubCategories && state.availableTrendFilters.isNotEmpty()) {
                    TrendFilterChips(
                        options = state.availableTrendFilters,
                        selectedId = state.selectedTrendFilterId,
                        onSelect = { onEvent(DetailCategoryEvent.OnTrendFilterSelected(it)) },
                        modifier = Modifier.padding(bottom = 8.dp),
                    )
                }
                WeeklyTrendChart(
                    state = state,
                )
            }

            if (state.category?.parentId == null && state.subCategories.isNotEmpty()) {
                FormField(
                    title = stringResource(R.string.cat_subcategory_section),
                    actionText = stringResource(R.string.cat_see_all),
                    onActionClick = { onEvent(DetailCategoryEvent.OnSeeAllSubCategoryClick) },
                ) {
                    SubcategoryGrid(
                        subcategories = state.subCategories,
                        parentTotalBudget = state.category?.totalBudget ?: 0L,
                        parentName = state.category?.name ?: "",
                        onSubcategoryClick = { id ->
                            onEvent(
                                DetailCategoryEvent.OnSubCategoryClick(
                                    id,
                                ),
                            )
                        },
                    )
                }
            }

            FormField(
                title = stringResource(R.string.cat_recent_transactions),
                icon = Icons.Default.Replay,
                actionText = if (state.recentTransactions.isNotEmpty()) stringResource(R.string.cat_see_all) else null,
                onActionClick = { onEvent(DetailCategoryEvent.OnLoadMoreTransactionsClick) },
            )

            TransactionListCard(
                transactions = state.recentTransactions,
                onItemClick = { id -> onEvent(DetailCategoryEvent.OnTransactionClick(id)) },
            )

            Spacer(Modifier.height(68.dp)) // pengganti contentPadding bottom
        }
    }
}


@Composable
fun TransactionListCard(
    transactions: List<TransactionItemUiModel>,
    onItemClick: (String) -> Unit,
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
    ) {
        if (transactions.isEmpty()) {
            AppEmptyState(
                icon = Icons.Default.Replay,
                title = stringResource(R.string.cat_no_transactions),
                description = stringResource(R.string.cat_recent_empty_desc),
                isCompact = true,
            )
        } else {
            Column(modifier = Modifier.padding(vertical = 4.dp)) {
                transactions.forEachIndexed { index, transactionUi ->
                    TransactionItem(
                        transaction = transactionUi,
                        onClick = { onItemClick(transactionUi.id ?: "") },
                    )
                    if (index < transactions.lastIndex) {
                        HorizontalDivider(
                            modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 16.dp),
                            color = MaterialTheme.colorScheme.outlineVariant,
                            thickness = 1.dp,
                        )
                    }
                }
            }
        }
    }
}

/**
 * Grid 2 kolom kartu sub kategori.
 *
 * [parentTotalBudget] & [parentName] dipakai kartu yang **belum** punya budget sendiri
 * untuk menampilkan kontribusinya ke budget induk ("n% dari budget Transportasi").
 */
@Composable
fun SubcategoryGrid(
    subcategories: List<CategoryUiItemModel>,
    parentTotalBudget: Long,
    parentName: String,
    onSubcategoryClick: (String) -> Unit,
) {
    val rows = subcategories.chunked(2)
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        rows.forEach { rowItems ->
            Row(
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.fillMaxWidth(),
            ) {
                rowItems.forEach { item ->
                    SubcategoryCard(
                        subcategory = item,
                        parentTotalBudget = parentTotalBudget,
                        parentName = parentName,
                        modifier = Modifier.weight(1f),
                        onClick = { onSubcategoryClick(item.id) },
                    )
                }
                if (rowItems.size == 1) {
                    Spacer(modifier = Modifier.weight(1f))
                }
            }
        }
    }
}

/**
 * Kartu sub kategori — mengikuti pola budget **hybrid**:
 *
 * - **punya budget sendiri** → badge "% terpakai", nominal budget, progress miliknya;
 * - **tanpa budget sendiri** → nominal *terpakai* + caption "n% dari budget {induk}"
 *   (kontribusi terhadap budget induk); progress mengikuti kontribusi;
 * - **belum ada transaksi & tanpa budget** → empty state netral ("Belum ada transaksi"),
 *   bukan angka `0% / Rp 0` yang menyesatkan.
 */
@Composable
fun SubcategoryCard(
    subcategory: CategoryUiItemModel,
    parentTotalBudget: Long,
    parentName: String,
    modifier: Modifier = Modifier,
    onClick: () -> Unit,
) {
    val hasBudget = subcategory.totalBudget > 0L
    val isEmpty = !hasBudget && subcategory.usedBudget == 0L

    // Kontribusi terpakai sub ke budget induk — hanya relevan bila induk punya budget.
    val contribution = if (parentTotalBudget > 0L) {
        ((subcategory.usedBudget.toFloat() / parentTotalBudget) * 100).toInt().coerceIn(0, 100)
    } else 0

    val progress = when {
        hasBudget -> subcategory.usedPercentage.coerceIn(0, 100)
        parentTotalBudget > 0L -> contribution
        else -> 0
    }

    val badgeText = when {
        hasBudget -> stringResource(R.string.cat_percent_format, subcategory.usedPercentage)
        !isEmpty && parentTotalBudget > 0L -> stringResource(
            R.string.cat_percent_format,
            contribution,
        )

        else -> null
    }

    Card(
        onClick = onClick,
        modifier = modifier,
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Box(
                    modifier = Modifier
                            .size(36.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.1f)),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        subcategory.icon.icon,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(18.dp),
                    )
                }

                if (badgeText != null) {
                    Text(
                        text = badgeText,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                }
            }

            Spacer(Modifier.height(10.dp))
            Text(
                text = subcategory.name,
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.SemiBold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )

            when {
                hasBudget -> Text(
                    text = subcategory.totalBudget.formatCurrency(),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )

                isEmpty -> Text(
                    text = stringResource(R.string.cat_no_transactions),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )

                else -> {
                    Text(
                        text = stringResource(
                            R.string.cat_used_amount_format,
                            subcategory.usedBudget.formatCurrency(),
                        ),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    if (parentTotalBudget > 0L && parentName.isNotBlank()) {
                        Text(
                            text = stringResource(
                                R.string.cat_percent_of_budget_format,
                                contribution,
                                parentName,
                            ),
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
            }

            if (!isEmpty) {
                Spacer(Modifier.height(8.dp))
                LinearProgressIndicator(
                    progress = { progress / 100f },
                    modifier = Modifier
                            .fillMaxWidth()
                            .height(4.dp)
                            .clip(RoundedCornerShape(50)),
                    color = MaterialTheme.colorScheme.primary,
                    trackColor = MaterialTheme.colorScheme.surfaceVariant,
                )
            }
        }
    }
}

/**
 * Kartu anggaran untuk layar **sub kategori** — pola "sub ngikut induk":
 *
 * - [parentInfo] null → induk belum termuat: tidak tampil apa-apa
 *   (bukan angka `Rp 0` palsu);
 * - budget induk 0 → empty-state "Budget {nama} belum diatur";
 * - selain itu → budget induk, terpakai sub ini, badge kontribusi, dan sisa induk.
 */
@Composable
fun SubCategoryBudgetCard(
    parentInfo: ParentBudgetUiModel?,
    modifier: Modifier = Modifier,
) {
    if (parentInfo == null) return

    val hasBudget = parentInfo.totalBudget > 0L
    val contribution = if (hasBudget) {
        ((parentInfo.thisUsedBudget.toFloat() / parentInfo.totalBudget) * 100)
                .toInt()
                .coerceIn(0, 100)
    } else 0
    val remainingInduk = parentInfo.totalBudget - parentInfo.usedBudget

    Box(
        modifier = modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(20.dp))
                .background(
                    Brush.linearGradient(
                        colors = listOf(
                            MaterialTheme.colorScheme.primary,
                            MaterialTheme.colorScheme.secondary,
                        ),
                    ),
                )
                .padding(20.dp),
    ) {
        Column {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = stringResource(R.string.cat_budget_title_format, parentInfo.name),
                    style = MaterialTheme.typography.bodySmall,
                    color = Color.White,
                    letterSpacing = 0.5.sp,
                )
                if (hasBudget) {
                    Box(
                        modifier = Modifier
                                .clip(RoundedCornerShape(50))
                                .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.5f))
                                .padding(horizontal = 12.dp, vertical = 4.dp),
                    ) {
                        Text(
                            text = stringResource(
                                R.string.cat_contribution_percent_format,
                                contribution,
                            ),
                            color = Color.White,
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.SemiBold,
                        )
                    }
                }
            }

            Spacer(Modifier.height(8.dp))

            if (!hasBudget) {
                Text(
                    text = stringResource(R.string.cat_budget_not_set_format, parentInfo.name),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = Color.White,
                )
                Spacer(Modifier.height(4.dp))
                Text(
                    text = stringResource(
                        R.string.cat_budget_follows_parent_format,
                        parentInfo.name,
                    ),
                    style = MaterialTheme.typography.bodySmall,
                    color = Color.White.copy(alpha = 0.8f),
                )
            } else {
                Text(
                    text = parentInfo.totalBudget.formatCurrency(),
                    style = MaterialTheme.typography.headlineMedium,
                    fontWeight = FontWeight.Bold,
                    color = Color.White,
                )
                Spacer(Modifier.height(12.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Row {
                        Text(
                            text = stringResource(R.string.cat_used_label),
                            style = MaterialTheme.typography.bodySmall,
                            color = Color.White.copy(alpha = 0.8f),
                        )
                        Text(
                            text = parentInfo.thisUsedBudget.formatCurrency(),
                            style = MaterialTheme.typography.bodySmall,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.onPrimary,
                        )
                    }

                    Row {
                        Text(
                            text = stringResource(R.string.cat_parent_remaining_label),
                            style = MaterialTheme.typography.bodySmall,
                            color = Color.White.copy(alpha = 0.8f),
                        )
                        Text(
                            text = remainingInduk.formatCurrency(),
                            style = MaterialTheme.typography.bodySmall,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.onPrimary,
                        )
                    }
                }
                Spacer(Modifier.height(8.dp))
                LinearProgressIndicator(
                    progress = { contribution / 100f },
                    modifier = Modifier
                            .fillMaxWidth()
                            .height(6.dp)
                            .clip(RoundedCornerShape(50)),
                    color = Color.White,
                    trackColor = Color.White.copy(alpha = 0.3f),
                )
            }
        }
    }
}

@Composable
fun BudgetSummaryCard(totalBudget: String, used: String, remaining: String, usedPersentage: Int) {
    Box(
        modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(20.dp))
                .background(
                    Brush.linearGradient(
                        colors = listOf(
                            MaterialTheme.colorScheme.primary,
                            MaterialTheme.colorScheme.secondary,
                        ),

                        ),
                )
                .padding(20.dp),
    ) {
        Column {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = stringResource(R.string.cat_total_budget),
                    style = MaterialTheme.typography.bodySmall,
                    color = Color.White,
                    letterSpacing = 0.5.sp,
                )
                Box(
                    modifier = Modifier
                            .clip(RoundedCornerShape(50))
                            .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.5f))
                            .padding(horizontal = 12.dp, vertical = 4.dp),
                ) {
                    Text(
                        text = stringResource(R.string.cat_used_percent_format, usedPersentage),
                        color = Color.White,
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.SemiBold,
                    )
                }
            }

            Spacer(Modifier.height(8.dp))

            Text(
                text = totalBudget,
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.Bold,
                color = Color.White,
            )
            Spacer(Modifier.height(12.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Row {
                    Text(
                        text = stringResource(R.string.cat_used_label),
                        style = MaterialTheme.typography.bodySmall,
                        color = Color.White.copy(alpha = 0.8f),
                    )
                    Text(
                        text = used,
                        style = MaterialTheme.typography.bodySmall,
                        fontWeight = FontWeight.SemiBold,
                        color = Color.White,
                    )
                }

                Row {
                    Text(
                        text = stringResource(R.string.cat_remaining_label),
                        style = MaterialTheme.typography.bodySmall,
                        color = Color.White.copy(alpha = 0.8f),
                    )
                    Text(
                        text = remaining,
                        style = MaterialTheme.typography.bodySmall,
                        fontWeight = FontWeight.SemiBold,
                        color = Color.White,
                    )
                }


            }
            Spacer(modifier = Modifier.height(8.dp))

            LinearProgressIndicator(
                progress = { (usedPersentage / 100f).coerceIn(0f, 1f) },
                modifier = Modifier
                        .fillMaxWidth()
                        .height(6.dp)
                        .clip(RoundedCornerShape(50)),
                color = Color.White,
                trackColor = Color.White.copy(alpha = 0.3f),
            )
        }
    }
}

// Remove the unused dummyTransactions list from here if it's already defined or redundant.
// It seems it was used for the preview. I will keep it but remove the duplicate if any.
// Actually, it's defined at the top of the file.

// Also clean up DetailCategoryTopBar if it's truly not used.
// DetailCategoryContent uses TopAppBar.

private val RangeProvider = CartesianLayerRangeProvider.auto()
private val CurrencyFormatter = CartesianValueFormatter { _, value, _ ->
    value.toLong().formatCompact()
}

/**
 * Formatter label marker (muncul saat titik grafik disentuh).
 *
 * Menampilkan nama hari + nominal harian. Nominal diambil dari nilai **Y**
 * pada [LineCartesianLayerMarkerTarget.points] — [CartesianMarker.Target]
 * sendiri hanya menyediakan `x` dan koordinat piksel, sehingga memakai `target.x`
 * (seperti sebelumnya) akan menampilkan indeks hari 0..6, bukan rupiah.
 */
@Composable
private fun rememberMarkerValueFormatter(
    labels: List<String>,
    lineNames: List<String> = emptyList(),
): DefaultCartesianMarker.ValueFormatter {
    val markerSeparator = stringResource(R.string.cat_chart_marker_separator)
    return remember(labels, lineNames, markerSeparator) {
        DefaultCartesianMarker.ValueFormatter { _, targets ->
            val firstTarget = targets.firstOrNull() ?: return@ValueFormatter ""
            val dayLabel = labels.getOrNull(firstTarget.x.toInt()) ?: ""
            val values = targets.mapIndexedNotNull { index, target ->
                val amount = (target as? LineCartesianLayerMarkerTarget)
                        ?.points
                        ?.firstOrNull()
                        ?.entry
                        ?.y
                        ?.toLong() ?: return@mapIndexedNotNull null
                val name = lineNames.getOrNull(index)
                val formatted = amount.formatCompact()
                if (name != null && lineNames.size > 1) "$name: $formatted" else formatted
            }
            if (values.isEmpty()) "" else "$dayLabel $markerSeparator " + values.joinToString(" | ")
        }
    }
}

data class ChartLineData(
    val id: String,
    val name: String,
    val data: List<Float>,
    val color: Color,
    val showArea: Boolean = false,
)

private val MultiLinePalette = listOf(
    Color(0xFF2563EB), // Blue
    Color(0xFF10B981), // Emerald
    Color(0xFFF59E0B), // Amber
    Color(0xFFEC4899), // Pink
    Color(0xFF8B5CF6), // Purple
    Color(0xFF06B6D4), // Cyan
    Color(0xFFEF4444), // Red
    Color(0xFF14B8A6), // Teal
)

@Composable
fun TrendFilterChips(
    options: List<TrendFilterOption>,
    selectedId: String,
    onSelect: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        options.forEach { option ->
            val isSelected = option.id == selectedId
            FilterChip(
                selected = isSelected,
                onClick = { onSelect(option.id) },
                label = {
                    Text(
                        text = option.label,
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Normal,
                    )
                },
                colors = FilterChipDefaults.filterChipColors(
                    selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                    selectedLabelColor = MaterialTheme.colorScheme.onPrimaryContainer,
                ),
                shape = RoundedCornerShape(20.dp),
            )
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun TrendChartLegend(
    lines: List<ChartLineData>,
    modifier: Modifier = Modifier,
) {
    FlowRow(
        modifier = modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 6.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        lines.forEach { line ->
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                Box(
                    modifier = Modifier
                            .size(8.dp)
                            .clip(CircleShape)
                            .background(line.color),
                )
                Text(
                    text = line.name,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
    }
}

@Composable
private fun computeTrendLines(
    state: DetailCategoryUiModel,
): List<ChartLineData> {
    val category = state.category
    val trend = state.weeklyTrend
    val parentColor = category?.color ?: MaterialTheme.colorScheme.primary

    return remember(
        state.weeklyTrend,
        state.selectedTrendFilterId,
        state.category,
        state.subCategories,
    ) {
        when (state.selectedTrendFilterId) {
            TREND_FILTER_ALL -> {
                if (!state.hasSubCategories) {
                    listOf(
                        ChartLineData(
                            id = category?.id ?: "",
                            name = category?.name ?: "",
                            data = trend.data,
                            color = parentColor,
                            showArea = true,
                        ),
                    )
                } else {
                    val list = mutableListOf<ChartLineData>()
                    val directData = trend.directParentSeries?.data ?: emptyList()
                    if (directData.any { it > 0f }) {
                        list.add(
                            ChartLineData(
                                id = category?.id ?: "",
                                name = "${category?.name ?: ""} (Langsung)",
                                data = directData,
                                color = parentColor,
                                showArea = false,
                            ),
                        )
                    }

                    trend.subSeries.forEachIndexed { index, sub ->
                        if (sub.hasTransactions) {
                            val subUi = state.subCategories.find { it.id == sub.categoryId }
                            val color = subUi?.color?.takeIf { it != parentColor }
                                ?: MultiLinePalette[index % MultiLinePalette.size]
                            list.add(
                                ChartLineData(
                                    id = sub.categoryId,
                                    name = sub.name,
                                    data = sub.data,
                                    color = color,
                                    showArea = false,
                                ),
                            )
                        }
                    }

                    if (list.isEmpty()) {
                        listOf(
                            ChartLineData(
                                id = "EMPTY",
                                name = category?.name ?: "",
                                data = trend.data,
                                color = parentColor,
                                showArea = true,
                            ),
                        )
                    } else list
                }
            }

            TREND_FILTER_TOTAL -> {
                listOf(
                    ChartLineData(
                        id = TREND_FILTER_TOTAL,
                        name = "Total",
                        data = trend.data,
                        color = parentColor,
                        showArea = true,
                    ),
                )
            }

            category?.id -> {
                listOf(
                    ChartLineData(
                        id = category.id,
                        name = "${category.name} (Langsung)",
                        data = trend.directParentSeries?.data ?: emptyList(),
                        color = parentColor,
                        showArea = true,
                    ),
                )
            }

            else -> {
                val sub = trend.subSeries.find { it.categoryId == state.selectedTrendFilterId }
                val subUi = state.subCategories.find { it.id == state.selectedTrendFilterId }
                val color = subUi?.color ?: MultiLinePalette[0]
                if (sub != null) {
                    listOf(
                        ChartLineData(
                            id = sub.categoryId,
                            name = sub.name,
                            data = sub.data,
                            color = color,
                            showArea = true,
                        ),
                    )
                } else {
                    listOf(
                        ChartLineData(
                            id = "DEFAULT",
                            name = category?.name ?: "",
                            data = trend.data,
                            color = parentColor,
                            showArea = true,
                        ),
                    )
                }
            }
        }
    }
}

@Composable
fun WeeklyTrendChart(
    state: DetailCategoryUiModel,
    modifier: Modifier = Modifier,
) {
    val lines = computeTrendLines(state = state)
    val hasData = lines.any { line -> line.data.any { it > 0f } }

    Card(
        modifier = modifier
                .fillMaxWidth()
                .height(if (lines.size > 1) 250.dp else 220.dp),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
    ) {
        if (!hasData || state.weeklyLabels.isEmpty()) {
            WeeklyTrendEmptyState(modifier = Modifier.fillMaxSize())
        } else {
            Column(modifier = Modifier.fillMaxSize()) {
                Box(modifier = Modifier.weight(1f)) {
                    WeeklyTrendChartContent(lines = lines, labels = state.weeklyLabels)
                }
                if (lines.size > 1) {
                    TrendChartLegend(lines = lines)
                }
            }
        }
    }
}

@Composable
fun WeeklyTrendChart(
    data: List<Float>,
    labels: List<String>,
    modifier: Modifier = Modifier,
) {
    val defaultLine = listOf(
        ChartLineData(
            id = "DEFAULT",
            name = "",
            data = data,
            color = MaterialTheme.colorScheme.primary,
            showArea = true,
        ),
    )
    val hasData = data.any { it > 0f }

    Card(
        modifier = modifier
                .fillMaxWidth()
                .height(220.dp),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
    ) {
        if (!hasData || labels.isEmpty()) {
            WeeklyTrendEmptyState(modifier = Modifier.fillMaxSize())
        } else {
            WeeklyTrendChartContent(lines = defaultLine, labels = labels)
        }
    }
}

@Composable
private fun WeeklyTrendEmptyState(modifier: Modifier = Modifier) {
    Box(modifier = modifier.padding(16.dp), contentAlignment = Alignment.Center) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Icon(
                imageVector = Icons.Outlined.ShowChart,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(32.dp),
            )
            Spacer(Modifier.height(8.dp))
            Text(
                text = stringResource(R.string.cat_no_weekly_data),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

@Composable
private fun WeeklyTrendChartContent(
    lines: List<ChartLineData>,
    labels: List<String>,
) {
    val modelProducer = remember { CartesianChartModelProducer() }

    val bottomAxisFormatter = remember(labels) {
        CartesianValueFormatter { _, value, _ ->
            labels.getOrElse(value.toInt()) { labels.lastOrNull() ?: "?" }
        }
    }

    LaunchedEffect(lines) {
        modelProducer.runTransaction {
            lineSeries {
                lines.forEach { line ->
                    series(x = line.data.indices.toList(), y = line.data)
                }
            }
        }
    }

    val chartLines = lines.map { line ->
        LineCartesianLayer.rememberLine(
            fill = LineCartesianLayer.LineFill.single(Fill(line.color)),
            stroke = LineCartesianLayer.LineStroke.Continuous(
                thickness = if (line.showArea) 2.dp else 1.dp,
            ),
            areaFill = if (line.showArea) {
                LineCartesianLayer.AreaFill.single(
                    Fill(
                        Brush.verticalGradient(
                            listOf(line.color.copy(alpha = 0.4f), Color.Transparent),
                        ),
                    ),
                )
            } else null,
            interpolator = LineCartesianLayer.Interpolator.catmullRom(),
        )
    }

    val lineNames = remember(lines) { lines.map { it.name } }

    CartesianChartHost(
        modifier = Modifier
                .fillMaxWidth()
                .fillMaxHeight()
                .padding(8.dp),
        chart = rememberCartesianChart(
            rememberLineCartesianLayer(
                lineProvider = LineCartesianLayer.LineProvider.series(chartLines),
                rangeProvider = RangeProvider,
            ),
            startAxis = VerticalAxis.rememberStart(
                label = rememberTextComponent(
                    style = MaterialTheme.typography.bodySmall.copy(color = MaterialTheme.colorScheme.onSurfaceVariant),
                ),
                guideline = rememberAxisGuidelineComponent(fill = Fill(color = MaterialTheme.colorScheme.outlineVariant)),
                valueFormatter = CurrencyFormatter,
            ),
            bottomAxis = HorizontalAxis.rememberBottom(
                label = rememberTextComponent(
                    style = MaterialTheme.typography.bodySmall.copy(color = MaterialTheme.colorScheme.onSurfaceVariant),
                ),
                guideline = rememberAxisGuidelineComponent(fill = Fill(color = MaterialTheme.colorScheme.outlineVariant)),
                valueFormatter = bottomAxisFormatter,
            ),
            marker = rememberDefaultCartesianMarker(
                label = rememberTextComponent(
                    style = MaterialTheme.typography.labelMedium.copy(
                        color = Color.White,
                        fontWeight = FontWeight.SemiBold,
                    ),
                    background = rememberShapeComponent(
                        fill = Fill(
                            lines.firstOrNull()?.color ?: MaterialTheme.colorScheme.primary,
                        ),
                        shape = RoundedCornerShape(6.dp),
                    ),
                    padding = Insets(all = 6.dp),
                ),
                valueFormatter = rememberMarkerValueFormatter(labels, lineNames),
                labelPosition = DefaultCartesianMarker.LabelPosition.AroundPoint,
                indicator = { color -> ShapeComponent(fill = Fill(color), shape = CircleShape) },
                indicatorSize = 10.dp,
                guideline = rememberLineComponent(
                    fill = Fill(color = MaterialTheme.colorScheme.outlineVariant),
                    thickness = 1.dp,
                ),
            ),
        ),
        modelProducer = modelProducer,
    )
}

@Composable
fun QuickActionsRow(
    showEditBudget: Boolean = true,
    onEditBudgetClick: () -> Unit,
    onSetNotificationClick: () -> Unit,
    onAddNoteClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        // Disembunyikan untuk sub kategori tanpa budget sendiri — sub ngikut induk,
        // jadi tidak ada yang bisa di-set di layar ini.
        if (showEditBudget) {
            QuickActionItem(
                icon = Icons.Outlined.Edit,
                label = stringResource(R.string.cat_edit_budget_action),
                onClick = onEditBudgetClick,
                modifier = Modifier.weight(1f),
            )
        }
        QuickActionItem(
            icon = Icons.Outlined.Notifications,
            label = stringResource(R.string.cat_set_notification_action),
            onClick = onSetNotificationClick,
            modifier = Modifier.weight(1f),
        )
        QuickActionItem(
            icon = Icons.Outlined.Description,
            label = stringResource(R.string.cat_add_note_action),
            onClick = onAddNoteClick,
            modifier = Modifier.weight(1f),
        )
    }
}

@Composable
private fun QuickActionItem(
    icon: ImageVector,
    label: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Card(
        onClick = onClick,
        modifier = modifier,
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
    ) {
        Column(
            modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 16.dp, horizontal = 8.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Icon(
                imageVector = icon,
                contentDescription = label,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(22.dp),
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurface,
                textAlign = TextAlign.Center,
                maxLines = 1,
            )
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun DetailCategoryContentPreview() {
    NexCashApplicationTheme {
        DetailCategoryContent(
            state = DetailCategoryUiModel(
                category = CategoryUiItemModel(
                    id = "1",
                    name = "Transportasi",
                    icon = CategoryIcons.fromId("5"), // sesuaikan dgn tipe icon kamu
                    totalBudget = 1_500_000,
                    usedBudget = 1_050_000,
                    typeCategory = TypeCategory.EXPENSE,
                    color = MaterialTheme.colorScheme.primary,
                ),

                subCategories = listOf(
                    CategoryUiItemModel(
                        id = "sub1",
                        name = "Bensin",
                        icon = CategoryIcons.fromId("5"),
                        totalBudget = 450_000,
                        usedBudget = 270_000,
                        typeCategory = TypeCategory.EXPENSE,
                        color = MaterialTheme.colorScheme.primary,

                        ),
                    CategoryUiItemModel(
                        id = "sub2",
                        name = "Parkir",
                        icon = CategoryIcons.fromId("5"),
                        totalBudget = 120_000,
                        usedBudget = 48_000,
                        typeCategory = TypeCategory.EXPENSE,
                        color = MaterialTheme.colorScheme.primary,

                        ),
                    CategoryUiItemModel(
                        id = "sub3",
                        name = "Ojek Online",
                        icon = CategoryIcons.fromId("5"),
                        totalBudget = 380_000,
                        usedBudget = 323_000,
                        typeCategory = TypeCategory.EXPENSE,
                        color = MaterialTheme.colorScheme.primary,

                        ),
                    CategoryUiItemModel(
                        id = "sub4",
                        name = "Tol & Tiket",
                        icon = CategoryIcons.fromId("5"),
                        totalBudget = 100_000,
                        usedBudget = 25_000,
                        typeCategory = TypeCategory.EXPENSE,
                        color = MaterialTheme.colorScheme.primary,

                        ),
                ),
                weeklyData = listOf(150_000f, 85_000f, 0f, 240_000f, 310_000f, 95_000f, 175_000f),
                weeklyLabels = listOf("Sen", "Sel", "Rab", "Kam", "Jum", "Sab", "Min"),
                recentTransactions = dummyTransactions,
            ),
            onEvent = {},
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun SubCategoryBudgetCardPreview() {
    NexCashApplicationTheme {
        Column(
            modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            // Sub dengan induk ber-budget → tampil budget induk + kontribusi
            SubCategoryBudgetCard(
                parentInfo = ParentBudgetUiModel(
                    id = "c1",
                    name = "Transportasi",
                    totalBudget = 1_500_000L,
                    usedBudget = 1_150_000L,
                    thisUsedBudget = 450_000L,
                ),
            )
            // Induk belum punya budget → empty-state, bukan Rp 0 palsu
            SubCategoryBudgetCard(
                parentInfo = ParentBudgetUiModel(
                    id = "c2",
                    name = "Tagihan",
                    totalBudget = 0L,
                    usedBudget = 0L,
                    thisUsedBudget = 0L,
                ),
            )
        }
    }
}