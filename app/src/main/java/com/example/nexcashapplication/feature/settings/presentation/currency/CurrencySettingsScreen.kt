package com.example.nexcashapplication.feature.settings.presentation.currency

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material3.ExperimentalMaterial3Api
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
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavHostController
import com.example.nexcashapplication.R
import com.example.nexcashapplication.core.component.AppButton
import com.example.nexcashapplication.core.component.AppEmptyState
import com.example.nexcashapplication.core.component.AppSearchBar
import com.example.nexcashapplication.core.i18n.resolve
import com.example.nexcashapplication.feature.settings.presentation.component.LanguageItem
import com.example.nexcashapplication.feature.settings.presentation.currency.model.CurrencyItemUiModel
import com.example.nexcashapplication.ui.theme.NexCashApplicationTheme

@Composable
fun CurrencySettingsScreen(
    viewModel: CurrencySettingsViewModel = hiltViewModel(),
    navController: NavHostController,
    modifier: Modifier = Modifier,
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(Unit) {
        viewModel.effect.collect { effect ->
            when (effect) {
                CurrencySettingsEffect.NavigateBack -> navController.popBackStack()

                is CurrencySettingsEffect.ShowSnackbar -> {
                    // resolve(context), bukan asString(): kita di dalam LaunchedEffect
                    // (bukan konteks komposisi), jadi composable tidak boleh dipanggil.
                    snackbarHostState.showSnackbar(effect.message.resolve(context))
                }
            }
        }
    }

    CurrencySettingsContent(
        state = state,
        onEvent = viewModel::onEvent,
        snackbarHostState = snackbarHostState,
        modifier = modifier,
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CurrencySettingsContent(
    state: CurrencySettingsState,
    onEvent: (CurrencySettingsEvent) -> Unit,
    modifier: Modifier = Modifier,
    snackbarHostState: SnackbarHostState = remember { SnackbarHostState() },
) {
    Scaffold(
        modifier = modifier,
        snackbarHost = { AppSnackbarHost(snackbarHostState) },
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = stringResource(R.string.settings_title),
                        style = MaterialTheme.typography.headlineMedium,
                        fontWeight = FontWeight.Bold,
                    )
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.surface,
                ),
                navigationIcon = {
                    IconButton(onClick = { onEvent(CurrencySettingsEvent.OnBackClick) }) {
                        Icon(
                            Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = stringResource(R.string.settings_back),
                        )
                    }
                },
            )
        },
        bottomBar = {
            AppButton(
                title = stringResource(R.string.settings_save),
                onClick = { onEvent(CurrencySettingsEvent.OnSaveClick) },
                modifier = Modifier.padding(16.dp),
                isEnabled = state.hasChange,
            )
        },
    ) { padding ->
        Column(
            modifier = Modifier
                    .padding(padding)
                    .padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            AppSearchBar(
                searchQuery = state.searchQuery,
                onSearchQueryChange = {
                    onEvent(CurrencySettingsEvent.OnSearchQueryChange(it))
                },
                placeholder = stringResource(R.string.settings_search_currency),
                onSearchClear = {
                    onEvent(CurrencySettingsEvent.OnSearchClear)
                },
            )


            LazyColumn(
                verticalArrangement = Arrangement.spacedBy(2.dp)
            ){
                if (state.listCurrency.isEmpty()) {
                    item {
                        AppEmptyState(
                            icon = Icons.Outlined.Info,
                            title = stringResource(R.string.settings_search_currency_empty),
                            isCompact = true,
                        )
                    }
                } else {
                    items(
                        state.listCurrency,
                        key = { it.id },
                    ) {
                        LanguageItem(
                            iconText = it.id,
                            title = stringResource(it.nameRes),
                            subtitle = it.symbol,
                            onClick = {
                                onEvent(CurrencySettingsEvent.OnItemClick(it.id))
                            },
                            isSelectable = it.id == state.selectedCurrencyId,
                        )
                    }
                }

                item {
                    Spacer(Modifier.height(16.dp))
                    InformationCard()
                }
            }



        }
    }
}

@Composable
private fun InformationCard(modifier: Modifier = Modifier) {
    Row(
        modifier = modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(16.dp))
                .border(
                    1.dp,
                    MaterialTheme.colorScheme.outlineVariant,
                    RoundedCornerShape(16.dp),
                )
                .background(MaterialTheme.colorScheme.surface)
                .padding(16.dp),
    ) {
        Icon(
            imageVector = Icons.Outlined.Info,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.primary,
        )

        Text(
            text = stringResource(R.string.settings_currency_info),
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(start = 16.dp),
        )

    }
}

@Preview
@Composable
private fun CurrencySettingsContentPreview() {
    NexCashApplicationTheme {
        CurrencySettingsContent(
            state = CurrencySettingsState(
                listCurrency = listOf(
                    CurrencyItemUiModel(
                        id = "IDR",
                        name = "Rupiah Indonesia",
                        symbol = "Rp",
                        nameRes = R.string.settings_currency_idr,
                    ),
                    CurrencyItemUiModel(
                        id = "USD",
                        name = "Dolar Amerika Serikat",
                        symbol = "$",
                        nameRes = R.string.settings_currency_usd,
                    ),
                ),
            ),
            onEvent = {},
        )
    }
}
