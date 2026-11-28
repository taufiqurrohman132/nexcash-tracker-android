package com.monic.app.feature.notification.presentation.edit

import android.Manifest
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.provider.Settings
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.ui.draw.clip
import com.monic.app.core.extension.smoothShadow
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.outlined.Category
import androidx.compose.material.icons.outlined.DirectionsCar
import androidx.compose.material.icons.outlined.Notifications
import androidx.compose.material.icons.outlined.Restaurant
import androidx.compose.material.icons.outlined.ShoppingBag
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavHostController
import com.monic.app.R
import com.monic.app.core.component.AppBackButton
import com.monic.app.core.component.AppEmptyState
import com.monic.app.core.domain.model.CategoryIcon
import com.monic.app.ui.theme.NexCashApplicationTheme

@Composable
fun NotificationEditScreen(
    navController: NavHostController,
    viewModel: NotificationSettingsViewModel = hiltViewModel(),
) {
    val context = LocalContext.current
    val state by viewModel.state.collectAsStateWithLifecycle()
    var showPermissionSettingsDialog by remember { mutableStateOf(false) }

    val permissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission(),
    ) { granted ->
        viewModel.onEvent(NotificationSettingsEvent.PermissionRequestResult(granted))
        if (!granted) {
            showPermissionSettingsDialog = true
        }
    }

    // Cek ulang tiap kembali dari layar pengaturan sistem
    LifecycleEventEffect(Lifecycle.Event.ON_RESUME) {
        viewModel.onEvent(
            NotificationSettingsEvent.PermissionChecked(context.hasNotificationPermission()),
        )
    }

    LaunchedEffect(viewModel) {
        viewModel.effect.collect { effect ->
            when (effect) {
                NotificationSettingsEffect.NavigateBack -> navController.popBackStack()
                NotificationSettingsEffect.RequestNotificationPermission ->
                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                        permissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                    }
            }
        }
    }

    if (showPermissionSettingsDialog) {
        AlertDialog(
            onDismissRequest = { showPermissionSettingsDialog = false },
            icon = {
                Icon(
                    imageVector = Icons.Outlined.Notifications,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                )
            },
            title = {
                Text(
                    text = stringResource(R.string.notif_permission_dialog_title),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                )
            },
            text = {
                Text(
                    text = stringResource(R.string.notif_permission_dialog_desc),
                    style = MaterialTheme.typography.bodyMedium,
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        showPermissionSettingsDialog = false
                        context.openNotificationSettings()
                    },
                ) {
                    Text(stringResource(R.string.notif_permission_dialog_action_settings))
                }
            },
            dismissButton = {
                TextButton(
                    onClick = { showPermissionSettingsDialog = false },
                ) {
                    Text(stringResource(R.string.notif_permission_dialog_action_cancel))
                }
            },
        )
    }

    NotificationSettingsContent(
        state = state,
        onEvent = viewModel::onEvent,
        onOpenSettings = { context.openNotificationSettings() },
    )
}

private fun Context.hasNotificationPermission(): Boolean =
    Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU ||
            ContextCompat.checkSelfPermission(this, Manifest.permission.POST_NOTIFICATIONS) ==
            PackageManager.PERMISSION_GRANTED

private fun Context.openNotificationSettings() {
    val intent = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
        Intent(Settings.ACTION_APP_NOTIFICATION_SETTINGS).apply {
            putExtra(Settings.EXTRA_APP_PACKAGE, packageName)
        }
    } else {
        Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS).apply {
            data = Uri.fromParts("package", packageName, null)
        }
    }
    try {
        startActivity(intent)
    } catch (_: Exception) {
        val fallbackIntent = Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS).apply {
            data = Uri.fromParts("package", packageName, null)
        }
        startActivity(fallbackIntent)
    }
}


@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NotificationSettingsContent(
    state: NotificationSettingsState,
    onEvent: (NotificationSettingsEvent) -> Unit,
    modifier: Modifier = Modifier,
    onOpenSettings: () -> Unit = {},
) {
    Scaffold(
        modifier = modifier,
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        stringResource(R.string.notif_settings_title),
                        fontWeight = FontWeight.SemiBold,
                    )
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.background,
                ),
                navigationIcon = {
                    AppBackButton(onClick = { onEvent(NotificationSettingsEvent.BackClicked) })
                },
            )
        },
    ) { padding ->
        LazyColumn(
            modifier = Modifier.fillMaxSize().padding(padding),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            item(key = "master") {
                MasterToggleCard(
                    checked = state.remindersActive,
                    showPermissionHint = !state.permissionGranted,
                    onToggle = { onEvent(NotificationSettingsEvent.MasterToggled(it)) },
                    onOpenSettings = onOpenSettings,
                )
            }
            item(key = "label") {
                Text(
                    stringResource(R.string.notif_active_budgets_label),
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(start = 4.dp, top = 4.dp),
                )
            }
            if (state.budgets.isEmpty()) {
                item(key = "empty_budgets") {
                    AppEmptyState(
                        icon = Icons.Outlined.Notifications,
                        title = stringResource(R.string.notif_no_budgets_title),
                        description = stringResource(R.string.notif_no_budgets_desc),
                        isCompact = true,
                    )
                }
            } else {
                items(state.budgets, key = { it.budgetId }) { budget ->
                    BudgetAlertCard(
                        item = budget,
                        controlsEnabled = state.remindersActive,
                        onToggle = {
                            onEvent(
                                NotificationSettingsEvent.BudgetToggled(
                                    budget.budgetId,
                                    it,
                                ),
                            )
                        },
                        onThreshold = { percent, selected ->
                            onEvent(
                                NotificationSettingsEvent.ThresholdToggled(
                                    budget.budgetId,
                                    percent,
                                    selected,
                                ),
                            )
                        },
                    )
                }
            }
            item(key = "footnote") {
                Text(
                    stringResource(R.string.notif_footnote),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(horizontal = 4.dp),
                )
            }
        }
    }
}

@Composable
private fun MasterToggleCard(
    checked: Boolean,
    showPermissionHint: Boolean,
    onToggle: (Boolean) -> Unit,
    onOpenSettings: () -> Unit,
) {
    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Row(
            Modifier
                .fillMaxWidth()
                .smoothShadow(elevation = 8.dp, shape = RoundedCornerShape(16.dp))
                .clip(RoundedCornerShape(16.dp))
                .background(MaterialTheme.colorScheme.surface)
                .padding(16.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            CategoryIconBox(Icons.Outlined.Notifications)
            Column(Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    stringResource(R.string.notif_enable_reminders),
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                )
                Text(
                    stringResource(R.string.notif_enable_reminders_desc),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            Switch(checked = checked, onCheckedChange = onToggle)
        }
        if (showPermissionHint) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 4.dp,),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Text(
                    stringResource(R.string.notif_permission_hint),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.error,
                    modifier = Modifier.weight(1f),
                )
                TextButton(
                    onClick = { onOpenSettings() },
                ) {
                    Text(
                        stringResource(R.string.notif_permission_dialog_action_settings),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.primary,
                        fontWeight = FontWeight.Bold,
                    )
                }
            }
        }
    }
}

@Composable
private fun BudgetAlertCard(
    item: BudgetAlertUi,
    controlsEnabled: Boolean,
    onToggle: (Boolean) -> Unit,
    onThreshold: (percent: Int, selected: Boolean) -> Unit,
) {
    Column(
        Modifier
            .fillMaxWidth()
            .smoothShadow(elevation = 8.dp, shape = RoundedCornerShape(16.dp))
            .clip(RoundedCornerShape(16.dp))
            .background(MaterialTheme.colorScheme.surface)
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
            Row(
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                CategoryIconBox(item.icon.icon)
                Text(item.name, Modifier.weight(1f), style = MaterialTheme.typography.titleSmall)
                val switchDescription = stringResource(R.string.notif_reminder_switch_desc_format, item.name)
                Switch(
                    checked = item.enabled,
                    onCheckedChange = onToggle,
                    enabled = controlsEnabled,
                    modifier = Modifier.semantics { contentDescription = switchDescription },
                )
            }
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    stringResource(R.string.notif_remind_at),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                AlertThreshold.all.forEach { percent ->
                    val selected = percent in item.thresholds
//                    val selectedColor = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
                    FilterChip(
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                            selectedLabelColor = MaterialTheme.colorScheme.primary,
                            selectedLeadingIconColor = MaterialTheme.colorScheme.primary
                        ),
                        border = FilterChipDefaults.filterChipBorder(
                            selectedBorderWidth = 1.dp,
                            selectedBorderColor = MaterialTheme.colorScheme.primary,
                            disabledSelectedBorderColor = MaterialTheme.colorScheme.onSurfaceVariant,
                            disabledBorderColor = MaterialTheme.colorScheme.onSurfaceVariant,
                            enabled = controlsEnabled && item.enabled,
                            selected = selected,
                        ),
                        shape = RoundedCornerShape(16.dp),
                        selected = selected,
                        onClick = { onThreshold(percent, !selected) },
                        enabled = controlsEnabled && item.enabled,
                        label = {
                            Text(stringResource(R.string.notif_threshold_percent_format, percent))
                        },
                        // centang = state tidak hanya bergantung warna
                        leadingIcon = if (selected) {
                            {
                                Icon(
                                    Icons.Filled.Check,
                                    null,
                                    Modifier.size(FilterChipDefaults.IconSize),
                                )
                            }
                        } else null,
                    )
                }
            }
        }
    }

@Composable
private fun CategoryIconBox(icon: ImageVector) {
    Box(
        Modifier
                .size(40.dp)
                .background(MaterialTheme.colorScheme.surfaceVariant, RoundedCornerShape(12.dp)),
        contentAlignment = Alignment.Center,
    ) {
        Icon(icon, contentDescription = null, modifier = Modifier.size(20.dp))
    }
}

// Domain simpan String, UI yang map ke ImageVector. Pakai mapper icon yang sudah ada kalau ada.
internal fun categoryIcon(key: String): ImageVector = when (key) {
    "food" -> Icons.Outlined.Restaurant
    "transport" -> Icons.Outlined.DirectionsCar
    "shopping" -> Icons.Outlined.ShoppingBag
    else -> Icons.Outlined.Category
}

@Preview(showBackground = true)
@Composable
private fun NotificationSettingsPreview() {
    NexCashApplicationTheme {
        NotificationSettingsContent(
            state = NotificationSettingsState(
                isLoading = false, masterEnabled = true,
                budgets = listOf(
                    BudgetAlertUi("1", "Makanan & Minuman", CategoryIcon("k", Icons.Default.Check), true, setOf(80, 100)),
                    BudgetAlertUi("2", "Transportasi", CategoryIcon("k", Icons.Default.Check), true, setOf(80)),
                    BudgetAlertUi("3", "Belanja Bulanan", CategoryIcon("k", Icons.Default.Check), false, setOf(80)),
                ),
                permissionGranted = false
            ),
            onEvent = {},
        )
    }
}