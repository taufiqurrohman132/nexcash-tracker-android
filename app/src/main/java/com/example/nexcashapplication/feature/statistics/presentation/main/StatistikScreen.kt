package com.example.nexcashapplication.feature.statistics.presentation.main

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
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
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.automirrored.filled.TrendingDown
import androidx.compose.material.icons.automirrored.filled.TrendingUp
import androidx.compose.material.icons.filled.AccountBalanceWallet
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.outlined.ShoppingBag
import androidx.compose.material.icons.outlined.TrendingUp
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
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
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalLocale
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
import com.example.nexcashapplication.core.component.AppEmptyState
import com.example.nexcashapplication.core.component.IconRounded
import com.example.nexcashapplication.core.component.MonthNavigator
import com.example.nexcashapplication.core.component.MonthPicker
import com.example.nexcashapplication.core.component.donutchart.DonutSlice
import com.example.nexcashapplication.core.component.donutchart.InteractiveDonutChart
import com.example.nexcashapplication.core.extension.formatCompact
import com.example.nexcashapplication.core.extension.formatCurrency
import com.example.nexcashapplication.core.extension.formatDecimal2
import com.example.nexcashapplication.core.i18n.asString
import com.example.nexcashapplication.core.navigations.Route
import com.example.nexcashapplication.feature.category.presentation.addnew.constant.CategoryIcons
import com.example.nexcashapplication.feature.common.extentions.toColor
import com.example.nexcashapplication.feature.statistics.presentation.main.model.AlokasiKategoriUi
import com.example.nexcashapplication.feature.statistics.presentation.main.model.CategoryBudgetProgressUi
import com.example.nexcashapplication.feature.transaction.presentation.addnew.SegmentedTypeToggle
import com.example.nexcashapplication.feature.transaction.presentation.addnew.model.ToggleOption
import com.example.nexcashapplication.ui.theme.NexCashApplicationTheme
import com.example.nexcashapplication.ui.theme.income
import com.example.nexcashapplication.ui.theme.warning
import java.time.YearMonth

@Composable
fun StatistikScreen(
    navController: NavHostController,
    viewModel: StatistikViewModel = hiltViewModel(),
) {
    val state by viewModel.state.collectAsStateWithLifecycle()

    LaunchedEffect(Unit) {
        viewModel.effect.collect { effect ->
            when (effect) {
                is StatistikEffect.NavigateToUbahAlokasi ->
                    navController.navigate(Route.BudgetRoute.EditMultiple)
            }
        }
    }

    StatistikContent(
        state = state,
        onEvent = viewModel::onEvent,
    )

}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun StatistikContent(
    state: StatistikState,
    onEvent: (StatistikEvent) -> Unit,
) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = stringResource(R.string.stat_title),
                        style = MaterialTheme.typography.headlineMedium,
                        fontWeight = FontWeight.Bold,
                    )
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.surface,
                ),
                actions = {
                    MonthNavigator(
                        modifier = Modifier.padding(end = 16.dp),
                        month = state.selectedMonth,
                        onMonthSelected = { onEvent(StatistikEvent.OnMonthSelected(it)) },
                        onOpenPicker = { onEvent(StatistikEvent.OnGantiBulanClick) },
                    )
                },
            )
        },
    ) { padding ->
        Column(
            modifier = Modifier
                    .padding(padding)
                    .padding(16.dp)
                    .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            // Gagal memuat: tampilkan pesan error di atas. Kartu lama (kalau ada)
            // tetap tampil di bawahnya supaya angka terakhir yang tervalid tidak hilang.
            state.error?.let { error ->
                Text(
                    text = error.asString(),
                    modifier = Modifier
                            .fillMaxWidth()
                            .padding(bottom = 4.dp),
                    textAlign = TextAlign.Center,
                    color = MaterialTheme.colorScheme.error,
                )
            }

            TotalPengeluaranCard(state.totalPengeluaran, state.pengeluaranTrendPercent)

            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                SummaryStatCard(
                    title = stringResource(R.string.stat_remaining_budget),
                    value = state.sisaAnggaran.formatCompact(),
                    badge = stringResource(state.statusAnggaran.labelResId),
                    icon = Icons.Outlined.ShoppingBag,
                    modifier = Modifier.weight(1f),
                )
                SummaryStatCard(
                    title = stringResource(R.string.stat_savings_rate_title),
                    value = String.format(
                        LocalLocale.current.platformLocale,
                        "%.1f%%",
                        state.tingkatTabungan,
                    ),
                    badge = String.format(
                        LocalLocale.current.platformLocale,
                        "%+.1f%%",
                        state.tabunganTrendPercent,
                    ),
                    icon = Icons.Outlined.TrendingUp,
                    modifier = Modifier.weight(1f),
                )
            }

            DistribusiTransaksiCard(
                total = state.totalAlokasi,
                items = state.alokasiDana,
                distribusiTipe = state.distribusiTipe,
                onTipeChange = { onEvent(StatistikEvent.OnDistribusiTipeChange(it)) },
            )

            EvaluasiAnggaranSection(
                items = state.categoryBudgets,
                onAturAnggaranClick = { onEvent(StatistikEvent.OnUbahAlokasiClick) },
            )

            TindakanCepatCard(onClick = { onEvent(StatistikEvent.OnUbahAlokasiClick) })

            MonthPicker(
                visible = state.showMonthPicker,
                currentMonth = state.selectedMonth.monthValue - 1,
                currentYear = state.selectedMonth.year,
                confirmButtonCLicked = { month, year ->
                    onEvent(StatistikEvent.OnMonthSelected(YearMonth.of(year, month + 1)))
                },
                cancelClicked = {
                    onEvent(StatistikEvent.OnMonthPickerDismiss)
                },
            )
        }
    }
}


@Preview(showBackground = true, name = "Navigasi bulan - di bulan berjalan")
@Composable
private fun MonthNavigatorPreview() {
    NexCashApplicationTheme {
        MonthNavigator(
            month = YearMonth.now(),
            onMonthSelected = {},
            onOpenPicker = {},
        )
    }
}

@Composable
fun DistribusiTransaksiCard(
    total: Long,
    items: List<AlokasiKategoriUi>,
    distribusiTipe: DistribusiTipe,
    onTipeChange: (DistribusiTipe) -> Unit,
) {
    Column(
        Modifier
                .shadow(
                    elevation = 4.dp,
                    shape = RoundedCornerShape(16.dp),
                    ambientColor = MaterialTheme.colorScheme.primary,
                    spotColor = MaterialTheme.colorScheme.primary,
                )
                .clip(RoundedCornerShape(16.dp))
                .background(MaterialTheme.colorScheme.surface)
                .padding(16.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(
                verticalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                Text(
                    stringResource(R.string.stat_distribution_title),
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                )
                val basis = if (distribusiTipe == DistribusiTipe.PENGELUARAN) {
                    stringResource(R.string.stat_tipe_expense)
                } else {
                    stringResource(R.string.stat_tipe_income)
                }
                Text(
                    text = "$basis: ${total.formatCurrency()}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }

        Spacer(Modifier.height(12.dp))

        SegmentedTypeToggle(
            selected = distribusiTipe,
            options = listOf(
                ToggleOption(
                    value = DistribusiTipe.PENGELUARAN,
                    label = stringResource(R.string.stat_tipe_expense),
                ),
                ToggleOption(
                    value = DistribusiTipe.PENDAPATAN,
                    label = stringResource(R.string.stat_tipe_income),
                ),
            ),
            onSelect = onTipeChange,
        )

        Spacer(Modifier.height(16.dp))

        val slices = remember(items, distribusiTipe) {
            items.map { item ->
                DonutSlice(
                    label = item.nama,
                    value = item.persentase,
                    color = item.colorHex.toColor(),
                )
            }
        }

        if (items.isEmpty()) {
            AppEmptyState(
                icon = Icons.Outlined.ShoppingBag,
                title = stringResource(R.string.stat_allocation_empty_title),
                description = stringResource(R.string.stat_allocation_empty_desc),
                isCompact = true,
            )
        } else {
            Column {
                InteractiveDonutChart(
                    slices = slices,
                    modifier = Modifier
                            .align(Alignment.CenterHorizontally)
                            .size(220.dp),
                )

                Spacer(Modifier.height(16.dp))

                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    val rows = remember(items, distribusiTipe) { items.chunked(2) }
                    rows.forEach { rowItems ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(16.dp),
                        ) {
                            rowItems.forEach { item ->
                                LegendItem(item, Modifier.weight(1f))
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun EvaluasiAnggaranSection(
    items: List<CategoryBudgetProgressUi>,
    onAturAnggaranClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
                .shadow(
                    elevation = 4.dp,
                    shape = RoundedCornerShape(16.dp),
                    ambientColor = MaterialTheme.colorScheme.primary,
                    spotColor = MaterialTheme.colorScheme.primary,
                )
                .clip(RoundedCornerShape(16.dp))
                .background(MaterialTheme.colorScheme.surface)
                .padding(16.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                Text(
                    text = stringResource(R.string.stat_budget_eval_title),
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                )
                Text(
                    text = stringResource(R.string.stat_budget_eval_desc),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }

        Spacer(Modifier.height(16.dp))

        if (items.isEmpty()) {
            AppEmptyState(
                icon = Icons.Default.AccountBalanceWallet,
                title = stringResource(R.string.stat_budget_empty_title),
                description = stringResource(R.string.stat_budget_empty_desc),
                isCompact = true,
            )
        } else {
            Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                items.forEach { item ->
                    CategoryBudgetProgressItem(item = item)
                }
            }
        }
    }
}

@Composable
private fun CategoryBudgetProgressItem(
    item: CategoryBudgetProgressUi,
    modifier: Modifier = Modifier,
) {
    val categoryIcon = remember(item.categoryIconId) {
        CategoryIcons.fromId(item.categoryIconId).icon
    }
    val categoryColor = remember(item.categoryColorHex) {
        item.categoryColorHex.toColor()
    }
    val progressColor = when {
        item.isOverBudget -> MaterialTheme.colorScheme.error
        item.usedPercent >= 80f -> MaterialTheme.colorScheme.warning
        else -> MaterialTheme.colorScheme.income
    }
    val statusText = when {
        item.isOverBudget -> stringResource(R.string.stat_status_over)
        item.usedPercent >= 80f -> stringResource(R.string.stat_status_warning)
        else -> stringResource(R.string.stat_status_safe)
    }

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                IconRounded(
                    imageVector = categoryIcon,
                    iconColor = categoryColor,
                    backgroundColor = categoryColor.copy(alpha = 0.15f),
                    size = 32.dp,
                )
                Text(
                    text = item.categoryName,
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
                )
            }

            Surface(
                color = progressColor.copy(alpha = 0.12f),
                shape = CircleShape,
            ) {
                Text(
                    text = statusText,
                    color = progressColor,
                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                )
            }
        }

        LinearProgressIndicator(
            progress = { (item.usedPercent / 100f).coerceIn(0f, 1f) },
            modifier = Modifier
                    .fillMaxWidth()
                    .height(6.dp)
                    .clip(RoundedCornerShape(3.dp)),
            color = progressColor,
            trackColor = MaterialTheme.colorScheme.surfaceVariant,
        )

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = "${stringResource(R.string.stat_spent_label)} ${item.spentAmount.formatCompact()} / ${item.budgetAmount.formatCompact()}",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f, fill = false),
            )
            Spacer(Modifier.width(8.dp))
            Text(
                text = if (item.isOverBudget) {
                    "${stringResource(R.string.stat_over_label)} ${(-item.remainingAmount).formatCompact()}"
                } else {
                    "${stringResource(R.string.stat_remaining_label)} ${item.remainingAmount.formatCompact()}"
                },
                style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Bold),
                color = if (item.isOverBudget) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
            )
        }
    }
}

@Composable
private fun LegendItem(item: AlokasiKategoriUi, modifier: Modifier = Modifier) {
    // parse warna hex tiap recomposition = buang-buang; warna ikut item saja
    val dotColor = remember(item.colorHex) { item.colorHex.toColor() }
    Row(
        modifier = modifier.height(IntrinsicSize.Min),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            Modifier
                    .fillMaxHeight()
                    .width(8.dp)
                    .background(dotColor, CircleShape),
        )
        Spacer(Modifier.width(6.dp))
        Column {
            // 1 baris + ellipsis: nama panjang jangan bikin sel jadi 2 baris

            Row {
                Text(
                    modifier = Modifier.weight(1f),
                    text = item.nama,
                    style = MaterialTheme.typography.bodySmall,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    item.persentase.formatDecimal2(),
                    style = MaterialTheme.typography.bodySmall,
                    color = dotColor,
                )
            }
            Text(
                text = item.nominal.formatCurrency(),
                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}


@Composable
fun TindakanCepatCard(onClick: () -> Unit) {
    Column {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                stringResource(R.string.stat_quick_actions),
                style = MaterialTheme.typography.titleMedium,
            )
            Text(
                text = stringResource(R.string.stat_help),
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.primary,
            )
        }

        Spacer(Modifier.height(12.dp))

        Surface(
            onClick = onClick,
            color = MaterialTheme.colorScheme.primary.copy(alpha = 0.1f),
            shape = RoundedCornerShape(16.dp),
            modifier = Modifier.fillMaxWidth(),
        ) {
            Row(
                modifier = Modifier
                        .padding(16.dp)
                        .fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Box(
                    modifier = Modifier
                            .size(40.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.2f)),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Edit,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(18.dp),
                    )
                }

                Spacer(Modifier.width(12.dp))

                Column(
                    verticalArrangement = Arrangement.spacedBy(4.dp),
                    modifier = Modifier.weight(1f),
                ) {
                    Text(
                        text = stringResource(R.string.stat_edit_allocation),
                        style = MaterialTheme.typography.titleSmall,
                    )
                    Text(
                        text = stringResource(R.string.stat_edit_allocation_desc),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }

                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                )
            }
        }
    }
}

@Composable
fun SummaryStatCard(
    title: String,
    value: String,
    badge: String,
    icon: ImageVector,
    modifier: Modifier,
) {
    Surface(
        modifier = modifier,
        color = MaterialTheme.colorScheme.surface,
        shape = RoundedCornerShape(16.dp),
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
                            .size(32.dp)
                            .clip(RoundedCornerShape(8.dp))
                            .background(MaterialTheme.colorScheme.surfaceVariant),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        icon,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp),
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                Text(
                    badge,
                    color = MaterialTheme.colorScheme.primary,
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.SemiBold,
                )
            }
            Spacer(Modifier.height(10.dp))
            Text(
                title,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Text(
                text = value,
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold,
            )
        }
    }
}

@Composable
fun TotalPengeluaranCard(totalPengeluaran: Long, deltaPercent: Float) {
    Surface(
        color = MaterialTheme.colorScheme.primary.copy(alpha = 0.1f),
        shape = RoundedCornerShape(20.dp),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(modifier = Modifier.padding(20.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Box(
                    modifier = Modifier
                            .size(40.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.2f)),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        Icons.Default.AccountBalanceWallet,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                    )
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    // tren pengeluaran: naik = error (merah), turun = income/hijau, datar = onSurfaceVariant
                    val trendColor = when {
                        deltaPercent > 0f -> Color.Green
                        deltaPercent < 0f -> Color.Red
                        else -> MaterialTheme.colorScheme.onSurfaceVariant
                    }
                    Icon(
                        if (deltaPercent >= 0f) {
                            Icons.AutoMirrored.Filled.TrendingUp
                        } else {
                            Icons.AutoMirrored.Filled.TrendingDown
                        },
                        contentDescription = null,
                        tint = trendColor,
                        modifier = Modifier.size(16.dp),
                    )
                    Spacer(Modifier.width(4.dp))
                    Text(
                        String.format(LocalLocale.current.platformLocale, "%+.1f%%", deltaPercent),
                        color = trendColor,
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.SemiBold,
                    )
                }
            }
            Spacer(Modifier.height(16.dp))
            Text(
                stringResource(R.string.stat_total_expense),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Text(
                text = totalPengeluaran.formatCurrency(),
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.Bold,
            )
        }
    }
}

private val dummyListAlokasi = listOf(
    AlokasiKategoriUi(
        kategoriId = "1",
        nama = "Makanan",
        persentase = 35f,
        nominal = 1_400_000,
        colorHex = "#FF6B6B",
    ),
    AlokasiKategoriUi(
        kategoriId = "2",
        nama = "Transportasi",
        persentase = 20f,
        nominal = 800_000,
        colorHex = "#4ECDC4",
    ),
    AlokasiKategoriUi(
        kategoriId = "3",
        nama = "Hiburan",
        persentase = 15f,
        nominal = 600_000,
        colorHex = "#FFD93D",
    ),
    AlokasiKategoriUi(
        kategoriId = "4",
        nama = "Tabungan",
        persentase = 30f,
        nominal = 1_200_000,
        colorHex = "#6BCB77",
    ),
)

@Preview(showBackground = true, name = "Statistik - Aman")
@Composable
fun StatistikContentPreview() {
    NexCashApplicationTheme {
        StatistikContent(
            state = StatistikState(
                isLoading = false,
                selectedMonth = YearMonth.now(),
                totalPengeluaran = 2_450_000,
                pengeluaranTrendPercent = -12.5f,
                sisaAnggaran = 1_550_000,
                statusAnggaran = BudgetStatus.AMAN,
                tingkatTabungan = 38.5f,
                tabunganTrendPercent = 5.2f,
                distribusiTipe = DistribusiTipe.PENGELUARAN,
                totalAlokasi = 4_000_000,
                alokasiDana = dummyListAlokasi,
                categoryBudgets = listOf(
                    CategoryBudgetProgressUi(
                        categoryId = "1",
                        categoryName = "Makanan",
                        categoryIconId = "restaurant",
                        categoryColorHex = "#FF6B6B",
                        budgetAmount = 1_500_000,
                        spentAmount = 850_000,
                        remainingAmount = 650_000,
                        usedPercent = 56.6f,
                        isOverBudget = false,
                    ),
                    CategoryBudgetProgressUi(
                        categoryId = "2",
                        categoryName = "Transportasi",
                        categoryIconId = "car",
                        categoryColorHex = "#4ECDC4",
                        budgetAmount = 1_000_000,
                        spentAmount = 900_000,
                        remainingAmount = 100_000,
                        usedPercent = 90f,
                        isOverBudget = false,
                    ),
                ),
            ),
            onEvent = {},
        )
    }
}

@Preview(showBackground = true, name = "Statistik - Over Budget")
@Composable
fun StatistikContentOverPreview() {
    NexCashApplicationTheme {
        StatistikContent(
            state = StatistikState(
                totalPengeluaran = 5_200_000,
                pengeluaranTrendPercent = 22.0f,
                sisaAnggaran = -1_200_000,
                statusAnggaran = BudgetStatus.OVER,
                tingkatTabungan = 8.0f,
                tabunganTrendPercent = -15.0f,
                distribusiTipe = DistribusiTipe.PENGELUARAN,
                totalAlokasi = 4_000_000,
                alokasiDana = listOf(
                    AlokasiKategoriUi("1", "Makanan", 50f, 2_600_000, "#FF6B6B"),
                    AlokasiKategoriUi("2", "Transportasi", 25f, 1_300_000, "#4ECDC4"),
                    AlokasiKategoriUi("3", "Hiburan", 25f, 1_300_000, "#FFD93D"),
                ),
            ),
            onEvent = {},
        )
    }
}

@Preview(showBackground = true, name = "Statistik - Loading")
@Composable
fun StatistikContentLoadingPreview() {
    NexCashApplicationTheme {
        StatistikContent(
            state = StatistikState(isLoading = true),
            onEvent = {},
        )
    }
}

@Preview(showBackground = true, name = "Atur Anggaran")
@Composable
private fun EvaluasiAnggaranSectionPreview() {
    NexCashApplicationTheme {
        EvaluasiAnggaranSection(
            items = listOf(
                CategoryBudgetProgressUi(
                    categoryId = "1",
                    categoryName = "Makanan",
                    categoryIconId = "restaurant",
                    categoryColorHex = "#FF6B6B",
                    budgetAmount = 1_500_000,
                    spentAmount = 1400_000,
                    remainingAmount = 1100_000,
                    usedPercent = 1.5f,
                    isOverBudget = false,
                ),
                CategoryBudgetProgressUi(
                    categoryId = "2",
                    categoryName = "Makanan",
                    categoryIconId = "restaurant",
                    categoryColorHex = "#FF6B6B",
                    budgetAmount = 1_500_000,
                    spentAmount = 1400_000,
                    remainingAmount = 1100_000,
                    usedPercent = 1.5f,
                    isOverBudget = false,
                ),
            ),
            onAturAnggaranClick = {},
        )
    }
}