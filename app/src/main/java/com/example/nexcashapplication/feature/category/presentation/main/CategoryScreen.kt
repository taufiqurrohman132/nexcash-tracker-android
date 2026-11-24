package com.example.nexcashapplication.feature.category.presentation.main


// ===== Compose Foundation =====

// ===== Material Icons =====

// ===== Material3 =====

// ===== Compose Runtime & UI =====
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.PagerState
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.outlined.AccountBalanceWallet
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.PrimaryTabRow
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRowDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavHostController
import com.example.nexcashapplication.R
import com.example.nexcashapplication.core.component.AppBackButton
import com.example.nexcashapplication.core.component.AppEmptyState
import com.example.nexcashapplication.core.domain.model.TypeCategory
import com.example.nexcashapplication.core.extension.formatCompact
import com.example.nexcashapplication.core.extension.formatCurrency
import com.example.nexcashapplication.core.extension.smoothShadow
import com.example.nexcashapplication.core.i18n.asString
import com.example.nexcashapplication.core.navigations.Route.CategoryRoute.AddNew
import com.example.nexcashapplication.core.navigations.Route.CategoryRoute.Detail
import com.example.nexcashapplication.feature.category.presentation.addnew.constant.CategoryIcons
import com.example.nexcashapplication.feature.category.presentation.main.model.CategoryItem
import com.example.nexcashapplication.ui.theme.NexCashApplicationTheme
import kotlinx.coroutines.flow.distinctUntilChanged

// ============ DUMMY DATA ============
// (Removed as it is now provided by state)

@Composable
fun CategoryScreen(
    modifier: Modifier = Modifier,
    viewModel: CategoryViewModel = hiltViewModel(),
    navController: NavHostController,
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    LaunchedEffect(Unit) {
        viewModel.effect.collect { effect ->
            when (effect) {
                is CategoryEffect.NavigateToAddCategory -> navController.navigate(
                    AddNew(effect.categoryId, effect.parentId),
                )

                is CategoryEffect.NavigateToDetail -> navController.navigate(
                    Detail(effect.categoryId),
                )

                CategoryEffect.NavigateBack -> navController.popBackStack()
            }
        }
    }

    val tabList = remember { TypeCategory.entries }

    val pagerState = rememberPagerState(
        initialPage = tabList.indexOf(state.selectedTabCategory).coerceAtLeast(0),
        pageCount = { tabList.size },
    )


    // Pager -> State (kalau user swipe manual)
    LaunchedEffect(pagerState) {
        snapshotFlow { pagerState.currentPage }
                .distinctUntilChanged()
                .collect { page ->
                    if (page in tabList.indices) {
                        viewModel.onEvent(CategoryEvent.OnTabCategoryClick(tabList[page]))
                    }
                }
    }

    // State -> Pager (kalau klik tab)
    LaunchedEffect(state.selectedTabCategory) {
        val targetPage = tabList.indexOf(state.selectedTabCategory)
        if (targetPage != -1 && pagerState.currentPage != targetPage) {
            pagerState.animateScrollToPage(targetPage)
        }
    }

    CategoryContent(
        modifier = modifier,
        pagerState = pagerState,
        state = state,
        onEvent = viewModel::onEvent,
    )
}

// ============ CONTENT SCREEN ============
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CategoryContent(
    pagerState: PagerState,
    state: CategoryState,
    modifier: Modifier = Modifier,
    onEvent: (CategoryEvent) -> Unit = {},
) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = stringResource(R.string.cat_title),
                        fontWeight = FontWeight.SemiBold,
                    )
                },
                actions = {
                    IconButton(
                        modifier = Modifier.padding(end = 8.dp),
                        onClick = {
                            onEvent(CategoryEvent.OnAddKategoriClick)
                        },
                    ) {
                        Icon(
                            imageVector = Icons.Default.Add,
                            contentDescription = stringResource(R.string.cat_action_add),
                            tint = MaterialTheme.colorScheme.primary,
                        )
                    }
                },
                navigationIcon = {
                    AppBackButton(onClick = { onEvent(CategoryEvent.OnBackClicked) })
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.background,
                ),
            )
        },
        modifier = modifier,
    ) { padding ->
        Column(
            modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(padding)
                    .padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {

            Spacer(Modifier.height(4.dp))

            // Search bar
            CategorySearchBar(
                query = state.searchQuery,
                onQueryChange = { onEvent(CategoryEvent.OnSearchQueryChange(it)) },
            )

            // Gagal memuat daftar kategori: tampilkan pesan di tempat daftar,
            // bukan menyembunyikannya tanpa penjelasan (data lama tetap tampil di bawah).
            state.error?.let { error ->
                Text(
                    text = error.asString(),
                    modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 8.dp),
                    textAlign = TextAlign.Center,
                    color = MaterialTheme.colorScheme.error,
                )
            }

            // Budget summary card

            BudgetSummaryCard(
                totalBudget = state.totalAnggaran,
                remainingBudget = state.sisaAnggaran,
                selectedTab = state.selectedTabCategory,
                totalPemasukan = state.totalPemasukan,
            )

            CategoryPager(
                incomeList = state.incomeList,
                expanseList = state.expenseList,
                categorySearchList = state.categorySearchList,
                searchQuery = state.searchQuery,
                pagerState = pagerState,
                onTabCategoryClick = { type ->
                    onEvent(CategoryEvent.OnTabCategoryClick(type))
                },
                onCategoryClick = { id ->
                    onEvent(CategoryEvent.OnKategoriClick(id))
                },
                onAddCategoryClick = {
                    onEvent(CategoryEvent.OnAddKategoriClick)
                },
            )

            Spacer(Modifier.height(80.dp))
        }
    }
}

// ============ SEARCH BAR ============
@Composable
fun CategorySearchBar(
    query: String,
    onQueryChange: (String) -> Unit,
) {
    OutlinedTextField(
        value = query,
        onValueChange = onQueryChange,
        modifier = Modifier
                .fillMaxWidth()
                .height(50.dp),
        singleLine = true,
        placeholder = {
            Text(
                stringResource(R.string.cat_search_hint),
                style = MaterialTheme.typography.bodyMedium,
            )
        },
        leadingIcon = {
            Icon(
                imageVector = Icons.Default.Search,
                contentDescription = null,
            )
        },
        shape = RoundedCornerShape(50.dp),
        colors = OutlinedTextFieldDefaults.colors(
            focusedContainerColor = MaterialTheme.colorScheme.surface,
            unfocusedContainerColor = MaterialTheme.colorScheme.surface,
            disabledContainerColor = MaterialTheme.colorScheme.surfaceVariant,

            focusedBorderColor = MaterialTheme.colorScheme.primary,
            unfocusedBorderColor = Color.Transparent,
            disabledBorderColor = Color.Transparent,

            cursorColor = MaterialTheme.colorScheme.primary,
        ),
    )
}

// ============ BUDGET SUMMARY CARD ============
@Composable
fun BudgetSummaryCard(
    selectedTab: TypeCategory,
    totalBudget: Long,
    remainingBudget: Long,
    totalPemasukan: Long,  // dari incomeList
) {
    Row(
        modifier = Modifier
                .fillMaxWidth()
                .smoothShadow(
                    elevation = 10.dp,
                    shape = RoundedCornerShape(20.dp),
                    ambientColor = MaterialTheme.colorScheme.primary,
                    spotColor = MaterialTheme.colorScheme.primary,
                )
                .clip(RoundedCornerShape(16.dp))
                .background(MaterialTheme.colorScheme.surface)
                .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.1f))
                .padding(16.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            modifier = Modifier
                    .size(44.dp)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.15f)),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                imageVector = Icons.Outlined.AccountBalanceWallet,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(22.dp),
            )
        }
        Spacer(Modifier.width(12.dp))

        if (selectedTab == TypeCategory.EXPENSE) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    stringResource(R.string.cat_total_budget),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Text(
                    text = totalBudget.formatCurrency(),
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface,
                )
            }
            Column(horizontalAlignment = Alignment.End) {
                Text(
                    stringResource(R.string.cat_remaining_short),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Text(
                    text = (remainingBudget).formatCurrency(),
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface,
                )
            }
        } else {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    stringResource(R.string.cat_total_income_month),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Text(
                    text = totalPemasukan.formatCurrency(),
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface,
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CategoryPager(
    expanseList: List<CategoryItem>,
    incomeList: List<CategoryItem>,
    categorySearchList: List<CategoryItem>,
    searchQuery: String,
    pagerState: PagerState,
    onTabCategoryClick: (TypeCategory) -> Unit,
    onCategoryClick: (String) -> Unit,
    onAddCategoryClick: () -> Unit = {},
    modifier: Modifier = Modifier,
) {
    val tabs = TypeCategory.entries
    Column(modifier = modifier) {
        PrimaryTabRow(
            selectedTabIndex = pagerState.currentPage,
            containerColor = Color.Transparent,
            contentColor = MaterialTheme.colorScheme.primary,
            indicator = {
                TabRowDefaults.PrimaryIndicator(
                    modifier = Modifier.tabIndicatorOffset(
                        selectedTabIndex = pagerState.currentPage,
                        matchContentSize = false,
                    ),
                    width = Dp.Unspecified,
                    color = MaterialTheme.colorScheme.primary,
                )
            },

            ) {
            tabs.forEach { type ->
                Tab(
                    selected = tabs[pagerState.currentPage] == type,
                    onClick = { onTabCategoryClick(type) },
                    text = {
                        Text(
                            text = stringResource(type.labelResId),
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = if (tabs[pagerState.currentPage] == type) FontWeight.Bold else FontWeight.Medium,
                        )
                    },
                    selectedContentColor = MaterialTheme.colorScheme.primary,
                    unselectedContentColor = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }

        Spacer(Modifier.height(16.dp))

        HorizontalPager(
            state = pagerState,
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.Top,
        ) { pageIndex ->
            val normalList = when (pageIndex) {
                0 -> expanseList
                1 -> incomeList
                else -> emptyList()
            }

            val displayList = if (searchQuery.isNotBlank()) {
                categorySearchList  // lagi search -> pakai hasil search
            } else {
                normalList  // nggak search -> pakai data asli
            }

            CategoryGrid(
                list = displayList,
                searchQuery = searchQuery,
                onItemClick = { item -> onCategoryClick(item.id) },
                onAddCategoryClick = onAddCategoryClick,
            )
        }
    }
}

// ============ CATEGORY GRID (manual 2 columns, non-lazy, nested inside LazyColumn) ============
@Composable
fun CategoryGrid(
    list: List<CategoryItem>,
    searchQuery: String = "",
    onItemClick: (CategoryItem) -> Unit,
    onAddCategoryClick: () -> Unit = {},
) {
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        if (list.isEmpty()) {
            if (searchQuery.isNotBlank()) {
                AppEmptyState(
                    icon = Icons.Default.Search,
                    title = stringResource(R.string.cat_search_empty_title),
                    description = stringResource(R.string.cat_search_empty_desc, searchQuery),
                    isCompact = true,
                )
            } else {
                AppEmptyState(
                    icon = Icons.Outlined.AccountBalanceWallet,
                    title = stringResource(R.string.cat_empty_title),
                    description = stringResource(R.string.cat_empty_desc),
                    actionText = stringResource(R.string.cat_add_new_category),
                    onActionClick = onAddCategoryClick,
                )
            }
        }

        list.chunked(2).forEach { rowItems ->
            Row(
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.fillMaxWidth(),
            ) {
                rowItems.forEach { item ->
                    CategoryCard(
                        item = item,
                        modifier = Modifier.weight(1f),
                        onClick = { onItemClick(item) },
                    )
                }
                // keep layout aligned when the row has an odd number of items
                if (rowItems.size == 1) {
                    Spacer(modifier = Modifier.weight(1f))
                }
            }
        }
    }
}

// ============ CATEGORY CARD ============
@Composable
fun CategoryCard(
    item: CategoryItem,
    modifier: Modifier = Modifier,
    onClick: () -> Unit,
) {
    val isOverBudget = item.persentase > 100
    val progressColor =
        if (isOverBudget) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.primary
    val badgeBg =
        if (isOverBudget) MaterialTheme.colorScheme.errorContainer else MaterialTheme.colorScheme.surfaceVariant
    val badgeText =
        if (isOverBudget) MaterialTheme.colorScheme.onErrorContainer else MaterialTheme.colorScheme.onSurfaceVariant

    Column(
        modifier = modifier
                .smoothShadow(
                    elevation = 8.dp,
                    shape = RoundedCornerShape(16.dp),
                )
                .clip(RoundedCornerShape(16.dp))
                .background(MaterialTheme.colorScheme.surface)
                .clickable { onClick() }
                .padding(14.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.Top,
        ) {
            Box(
                modifier = Modifier
                        .size(40.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(item.iconColor.copy(alpha = 0.1f)),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = item.icon.icon,
                    contentDescription = item.nama,
                    tint = item.iconColor,
                    modifier = Modifier.size(20.dp),
                )
            }
            Box(
                modifier = Modifier
                        .clip(RoundedCornerShape(50))
                        .background(badgeBg)
                        .padding(horizontal = 8.dp, vertical = 3.dp),
            ) {
                Text(
                    text = stringResource(R.string.cat_percent_format, item.persentase),
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.SemiBold,
                    color = badgeText,
                )
            }
        }

        Spacer(Modifier.height(10.dp))
        Text(
            item.nama,
            style = MaterialTheme.typography.bodyMedium,
            fontWeight = FontWeight.SemiBold,
            color = MaterialTheme.colorScheme.onSurface,
        )
        Text(
            stringResource(item.tipe.labelResId),
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )

        Spacer(Modifier.height(8.dp))
        Row(
            verticalAlignment = Alignment.Bottom
        ) {
            Text(
                text = item.terpakai.formatCompact(),
                modifier = Modifier.weight(1f),
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.Bold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                color = MaterialTheme.colorScheme.onSurface
            )

            Text(
                text = stringResource(
                    R.string.cat_used_of_budget_format,
                    item.budget.formatCompact()
                ),
                modifier = Modifier.weight(1f),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        Spacer(Modifier.height(8.dp))
        LinearProgressIndicator(
            progress = { (item.persentase / 100f).coerceIn(0f, 1f) },
            modifier = Modifier
                    .fillMaxWidth()
                    .height(6.dp)
                    .clip(RoundedCornerShape(50)),
            color = progressColor,
            trackColor = MaterialTheme.colorScheme.surfaceVariant,
        )
    }
}

// ============ ADD CATEGORY BUTTON (dashed) ============
@Composable
fun AddCategoryButton(onClick: () -> Unit) {
    val outlineVariant = MaterialTheme.colorScheme.outlineVariant
    Box(
        modifier = Modifier
                .fillMaxWidth()
                .height(56.dp)
                .clip(RoundedCornerShape(16.dp))
                .drawBehind {
                    drawRoundRect(
                        color = outlineVariant,
                        style = Stroke(
                            width = 2.dp.toPx(),
                            pathEffect = PathEffect.dashPathEffect(floatArrayOf(10f, 8f), 0f),
                        ),
                        cornerRadius = CornerRadius(16.dp.toPx()),
                    )
                }
                .clickable { onClick() },
        contentAlignment = Alignment.Center,
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(
                imageVector = Icons.Default.Add,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(18.dp),
            )
            Spacer(Modifier.width(6.dp))
            Text(
                stringResource(R.string.cat_add_new_category),
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                style = MaterialTheme.typography.labelLarge,
            )
        }
    }
}


// ============ PREVIEW ============

private val dummyExpenseList = listOf(
    CategoryItem(
        id = "1L",
        nama = "Makan & Minum",
        tipe = TypeCategory.EXPENSE,
        icon = CategoryIcons.makanan[0], // "restaurant"
        iconColor = Color(0xFF29B6F6),
        terpakai = 850_000L,
        budget = 1_000_000L,
    ),
    CategoryItem(
        id = "2L",
        nama = "Transportasi",
        tipe = TypeCategory.EXPENSE,
        icon = CategoryIcons.transportasi[1], // "car"
        iconColor = Color(0xFF66BB6A),
        terpakai = 1_200_000L,
        budget = 1_000_000L, // over budget, buat test badge merah
    ),
    CategoryItem(
        id = "3L",
        nama = "Hiburan",
        tipe = TypeCategory.EXPENSE,
        icon = CategoryIcons.hiburan[0], // "movie"
        iconColor = Color(0xFFFFA726),
        terpakai = 200_000L,
        budget = 500_000L,
    ),
)

private val dummyIncomeList = listOf(
    CategoryItem(
        id = "4L",
        nama = "Gaji Bulanan",
        tipe = TypeCategory.INCOME,
        icon = CategoryIcons.lainnya[0], // "location" - ganti kalau ada icon income khusus
        iconColor = Color(0xFF29B6F6),
        terpakai = 4_500_000L,
        budget = 5_000_000L,
    ),
)

@OptIn(ExperimentalMaterial3Api::class)
@Preview(showBackground = true)
@Composable
private fun PreviewCategoryScreen() {
    val pagerState = rememberPagerState(
        initialPage = 0,
        pageCount = { TypeCategory.entries.size },
    )

    NexCashApplicationTheme {
        CategoryContent(
            pagerState = pagerState,
            state = CategoryState(
                isLoading = false,
                expenseList = dummyExpenseList,
                incomeList = dummyIncomeList,
                searchQuery = "",
                selectedTabCategory = TypeCategory.EXPENSE,
            ),
            onEvent = {}, // preview nggak butuh handle event beneran
        )
    }
}

@Preview(showBackground = true, name = "Empty State")
@Composable
private fun PreviewCategoryScreenEmpty() {
    val pagerState = rememberPagerState(
        initialPage = 0,
        pageCount = { TypeCategory.entries.size },
    )

    NexCashApplicationTheme {
        CategoryContent(
            pagerState = pagerState,
            state = CategoryState(
                isLoading = false,
                expenseList = emptyList(),
                incomeList = emptyList(),
            ),
            onEvent = {},
        )
    }
}
