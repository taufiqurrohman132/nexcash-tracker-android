package com.monic.app.feature.settings.presentation.main

import android.content.Intent
import android.net.Uri
import android.util.Log
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.outlined.Category
import androidx.compose.material.icons.outlined.CurrencyExchange
import androidx.compose.material.icons.outlined.HelpOutline
import androidx.compose.material.icons.outlined.Language
import androidx.compose.material.icons.outlined.Notifications
import androidx.compose.material.icons.outlined.Palette
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavHostController
import com.monic.app.R
import com.monic.app.core.component.AppButton
import com.monic.app.core.component.AppSnackbarHost
import com.monic.app.core.component.FormField
import com.monic.app.core.component.IconCircular
import com.monic.app.core.domain.model.AppCurrency
import com.monic.app.core.domain.model.AppLanguage
import com.monic.app.core.extension.smoothShadow
import com.monic.app.core.i18n.resolve
import com.monic.app.core.navigations.Route
import com.monic.app.feature.settings.presentation.language.model.nameResId
import com.monic.app.feature.settings.presentation.main.component.ThemeColorSheet
import com.monic.app.feature.settings.presentation.main.model.SettingsDestinations
import com.monic.app.feature.settings.presentation.main.model.SettingsDestinations.BAHASA
import com.monic.app.feature.settings.presentation.main.model.SettingsDestinations.MATA_UANG
import com.monic.app.feature.settings.presentation.main.model.SettingsDestinations.NOTIFIKASI
import com.monic.app.feature.settings.presentation.main.model.SettingsDestinations.PUSAT_BANTUAN
import com.monic.app.feature.settings.presentation.main.model.SettingsDestinations.TEMA_WARNA
import com.monic.app.ui.theme.NexCashApplicationTheme

@Composable
fun SettingsScreen(
    viewModel: SettingsViewModel = hiltViewModel(),
    navController: NavHostController,
    modifier: Modifier = Modifier,
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val snackbarHostState = remember { SnackbarHostState() }
    var showHelpCenterSheet by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        viewModel.effect.collect { effect ->
            when (effect) {
                is SettingsEffect.NavigateTo -> {
                    Log.d(TAG, "SettingsScreen: effect ${effect.destination}")
                    when (effect.destination) {
                        // Tema & Warna tidak pindah layar: sheet-nya dibuka dan
                        // ditutup lewat state.showThemeColorSheet di ViewModel.
                        TEMA_WARNA -> {
                        }

                        NOTIFIKASI -> {
                            // layar edit notifikasi MVI; SettingsRoute.Notifikasi
                            // body-nya masih kosong di NavigationStack
                            navController.navigate(
                                Route.NotificationRoute.Edit,
                            )
                        }

                        PUSAT_BANTUAN -> {
                            showHelpCenterSheet = true
                        }

                        BAHASA -> {
                            navController.navigate(
                                Route.SettingsRoute.Bahasa,
                            )
                        }

                        MATA_UANG -> {
                            navController.navigate(
                                Route.SettingsRoute.MataUang,
                            )
                        }

                        SettingsDestinations.KATEGORI -> {
                            navController.navigate(
                                Route.CategoryRoute.Main,
                            )
                        }
                    }
                }

                // Efek ini belum pernah dikirim, tapi handlernya diisi penuh (bukan
                // TODO() yang siap melempar NotImplementedError) dan Scaffold sudah
                // dipasangi SnackbarHost supaya siap dipakai kapan pun.
                is SettingsEffect.ShowSnackbar -> {
                    // resolve(context), bukan asString(): kita di dalam LaunchedEffect
                    // (bukan konteks komposisi), jadi composable tidak boleh dipanggil.
                    snackbarHostState.showSnackbar(effect.message.resolve(context))
                }
            }
        }
    }

    SettingsContent(
        state = state,
        onEvent = viewModel::onEvent,
        snackbarHostState = snackbarHostState,
        showHelpCenterSheet = showHelpCenterSheet,
        onDismissHelpCenter = { showHelpCenterSheet = false },
        modifier = modifier,
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsContent(
    state: SettingsState,
    onEvent: (SettingsEvent) -> Unit,
    modifier: Modifier = Modifier,
    snackbarHostState: SnackbarHostState = remember { SnackbarHostState() },
    showHelpCenterSheet: Boolean = false,
    onDismissHelpCenter: () -> Unit = {},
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
                    containerColor = MaterialTheme.colorScheme.background,
                ),
            )
        },
    ) { padding ->
        val sheetState = rememberModalBottomSheetState()

        Column(
            modifier = Modifier
                    .padding(padding)
                    .padding(horizontal = 16.dp)
                    .verticalScroll(rememberScrollState()),
        ) {
            FormField(
                title = stringResource(R.string.settings_section_preferences),
                textColor = MaterialTheme.colorScheme.onSurfaceVariant,
            ) {
                Column(
                    modifier = Modifier
                            .fillMaxWidth()
                            .smoothShadow(elevation = 10.dp, shape = RoundedCornerShape(16.dp))
                            .clip(RoundedCornerShape(16.dp))
                            .background(MaterialTheme.colorScheme.surface),
                ) {

                    SettingsItem(
                        icon = Icons.Outlined.Language,
                        title = stringResource(R.string.settings_language),
                        subtitle = stringResource(AppLanguage.fromCode(state.language).nameResId),
                        onClick = {
                            onEvent(SettingsEvent.OnMenuItemClick(SettingsDestinations.BAHASA))
                        },
                    )
                    HorizontalDivider(
                        modifier = Modifier.padding(horizontal = 16.dp),
                        color = MaterialTheme.colorScheme.outlineVariant,
                    )
                    val currency = AppCurrency.fromCode(state.currency)
                    SettingsItem(
                        icon = Icons.Outlined.CurrencyExchange,
                        title = stringResource(R.string.settings_currency),
                        subtitle = stringResource(
                            R.string.settings_currency_format,
                            stringResource(currency.displayNameRes),
                            currency.code,
                        ),
                        onClick = {
                            onEvent(SettingsEvent.OnMenuItemClick(SettingsDestinations.MATA_UANG))
                        },
                    )
                    HorizontalDivider(
                        modifier = Modifier.padding(horizontal = 16.dp),
                        color = MaterialTheme.colorScheme.outlineVariant,
                    )
                    SettingsItem(
                        icon = Icons.Outlined.Palette,
                        title = stringResource(R.string.settings_theme_color),
                        onClick = {
                            onEvent(SettingsEvent.OnMenuItemClick(SettingsDestinations.TEMA_WARNA))
                        },
                        content = {
                            Box(
                                modifier = Modifier
                                        .width(36.dp)
                                        .height(18.dp)
                                        .background(
                                            state.color,
                                            shape = RoundedCornerShape(8.dp),
                                        ),
                            )
                        },
                    )
                    HorizontalDivider(
                        modifier = Modifier.padding(horizontal = 16.dp),
                        color = MaterialTheme.colorScheme.outlineVariant,
                    )
                    SettingsItem(
                        icon = Icons.Outlined.Notifications,
                        title = stringResource(R.string.settings_notifications),
                        subtitle = stringResource(R.string.settings_notification_summary),
                        onClick = {
                            onEvent(SettingsEvent.OnMenuItemClick(SettingsDestinations.NOTIFIKASI))
                        },
                    )
                }
            }

            FormField(
                title = stringResource(R.string.settings_section_manage_data),
                textColor = MaterialTheme.colorScheme.onSurfaceVariant,

                ) {
                Column(
                    modifier = Modifier
                            .fillMaxWidth()
                            .smoothShadow(elevation = 10.dp, shape = RoundedCornerShape(16.dp))
                            .clip(RoundedCornerShape(16.dp))
                            .background(MaterialTheme.colorScheme.surface),
                ) {
                    SettingsItem(
                        icon = Icons.Outlined.Category,
                        title = stringResource(R.string.settings_category),
                        onClick = {
                            onEvent(SettingsEvent.OnMenuItemClick(SettingsDestinations.KATEGORI))
                        },

                        )
                }
            }

            FormField(
                title = stringResource(R.string.settings_section_support),
                textColor = MaterialTheme.colorScheme.onSurfaceVariant,
            ) {
                Column(
                    modifier = Modifier
                            .fillMaxWidth()
                            .smoothShadow(elevation = 10.dp, shape = RoundedCornerShape(16.dp))
                            .clip(RoundedCornerShape(16.dp))
                            .background(MaterialTheme.colorScheme.surface),
                ) {
                    SettingsItem(
                        icon = Icons.Outlined.HelpOutline,
                        title = stringResource(R.string.settings_help_center),
                        subtitle = stringResource(R.string.settings_help_center_subtitle),
                        onClick = {
                            onEvent(SettingsEvent.OnMenuItemClick(SettingsDestinations.PUSAT_BANTUAN))
                        },
                    )
                }
            }

            val context = LocalContext.current
            val displayVersion = remember(context, state.appVersion) {
                if (state.appVersion.isNotBlank()) {
                    state.appVersion
                } else {
                    runCatching {
                        if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.TIRAMISU) {
                            context.packageManager.getPackageInfo(
                                context.packageName,
                                android.content.pm.PackageManager.PackageInfoFlags.of(0),
                            ).versionName
                        } else {
                            @Suppress("DEPRECATION")
                            context.packageManager.getPackageInfo(
                                context.packageName,
                                0,
                            ).versionName
                        }
                    }.getOrNull() ?: "1.0"
                }
            }

            Text(
                text = stringResource(R.string.settings_app_version_format, displayVersion),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center,
                modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 24.dp),
            )
        }



        if (state.showThemeColorSheet) {
            ModalBottomSheet(
                onDismissRequest = {
                    onEvent(SettingsEvent.OnThemeSheetDismiss)
                },
                sheetState = sheetState,
                containerColor = MaterialTheme.colorScheme.surface,
            ) {
                ThemeColorSheet(
                    onThemeClick = { mode ->
                        onEvent(SettingsEvent.OnThemeSelected(mode))
                    },
                    onColorClick = { color ->
                        onEvent(SettingsEvent.OnColorSelected(color))
                    },
                    themeMode = state.themeMode,
                    initialColorSelected = state.color,
                )
            }
        }

        if (showHelpCenterSheet) {
            HelpCenterBottomSheet(
                onDismiss = onDismissHelpCenter,
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun HelpCenterBottomSheet(
    onDismiss: () -> Unit,
) {
    val context = LocalContext.current
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        containerColor = MaterialTheme.colorScheme.surface,
    ) {
        Column(
            modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 24.dp)
                    .padding(bottom = 32.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            Text(
                text = stringResource(R.string.settings_help_dialog_title),
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
            )

            // FAQ 1: Keamanan & Offline
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                    text = stringResource(R.string.settings_help_faq_offline_q),
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.primary,
                )
                Text(
                    text = stringResource(R.string.settings_help_faq_offline_a),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }

            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

            // FAQ 2: Anggaran
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                    text = stringResource(R.string.settings_help_faq_budget_q),
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.primary,
                )
                Text(
                    text = stringResource(R.string.settings_help_faq_budget_a),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }

            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

            AppButton(
                title = stringResource(R.string.settings_help_contact_support),
                onClick = {
                    val intent = Intent(Intent.ACTION_SENDTO).apply {
                        data = Uri.parse("mailto:monicapp.support@gmail.com")
                        putExtra(Intent.EXTRA_SUBJECT, "Monic Feedback / Support")
                    }
                    runCatching { context.startActivity(intent) }
                },
                modifier = Modifier.fillMaxWidth(),
            )
        }
    }
}

@Composable
fun SettingsItem(
    icon: ImageVector,
    title: String,
    subtitle: String? = null,
    onClick: () -> Unit,
    content: @Composable (() -> Unit)? = null,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier
                .fillMaxWidth()
                .heightIn(min = 64.dp)
                .clip(RoundedCornerShape(16.dp))
                .clickable(onClick = onClick)
                .padding(horizontal = 16.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        IconCircular(
            icon = icon,
            iconToCountainerRatio = 2,
            backgroundColor = MaterialTheme.colorScheme.surfaceVariant,
        )

        Spacer(Modifier.width(16.dp))

        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.Center,
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            if (subtitle != null) {
                Spacer(Modifier.height(2.dp))
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }

        Spacer(Modifier.width(8.dp))

        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            content?.invoke()

            Icon(
                imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}


@Preview
@Composable
private fun SettingsContentPreview() {
    NexCashApplicationTheme {
        SettingsContent(
            state = SettingsState(

            ),
            onEvent = {},
        )
    }
}

private val TAG = "SettingsScreen"