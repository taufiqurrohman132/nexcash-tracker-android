package com.example.nexcashapplication.feature.transaction.presentation.detail

import android.content.Intent
import androidx.annotation.StringRes
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.Label
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.outlined.AccountBalanceWallet
import androidx.compose.material.icons.outlined.DateRange
import androidx.compose.material.icons.outlined.NoteAlt
import androidx.compose.material.icons.outlined.Receipt
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHostState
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
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLocale
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavHostController
import coil.compose.AsyncImage
import com.example.nexcashapplication.R
import com.example.nexcashapplication.core.component.AppBackButton
import com.example.nexcashapplication.core.component.AppSnackbarHost
import com.example.nexcashapplication.core.component.IconCircular
import com.example.nexcashapplication.core.component.IconRounded
import com.example.nexcashapplication.core.domain.model.TypeCategory
import com.example.nexcashapplication.core.extension.formatCurrency
import com.example.nexcashapplication.core.extension.rememberSingleClick
import com.example.nexcashapplication.core.i18n.resolve
import com.example.nexcashapplication.core.navigations.Route
import com.example.nexcashapplication.feature.common.extentions.toAmountColor
import com.example.nexcashapplication.feature.common.utils.formatDate
import com.example.nexcashapplication.feature.common.utils.formatTime
import com.example.nexcashapplication.feature.transaction.presentation.detail.components.AttachmentPhotoPreview
import com.example.nexcashapplication.feature.transaction.presentation.detail.components.DeleteTransactionDialog
import com.example.nexcashapplication.feature.transaction.presentation.detail.model.AttachmentUiModel
import com.example.nexcashapplication.feature.transaction.presentation.detail.model.DetailTransactionUiModel
import com.example.nexcashapplication.ui.theme.NexCashApplicationTheme
import java.time.ZoneId
import java.time.format.TextStyle
import kotlin.time.Clock

@Composable
fun DetailTransactionScreen(
    modifier: Modifier = Modifier,
    viewModel: DetailTransactionViewModel = hiltViewModel(),
    navController: NavHostController,
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }
    val context = LocalContext.current

    LaunchedEffect(Unit) {
        // `collect`, bukan collectLatest: showSnackbar itu suspend, collectLatest
        // bisa membatalkannya di tengah jalan kalau effect berikutnya datang.
        viewModel.effect.collect { effect ->
            when (effect) {
                DetailTransactionEffect.NavigateBack -> {
                    navController.popBackStack()
                }

                is DetailTransactionEffect.NavigateToEdit -> {
                    navController.navigate(
                        Route.TransactionRoute.AddEdit(effect.transactionId),
                    )
                }

                is DetailTransactionEffect.ShareTransaction -> {
                    // Bagikan lewat share sheet bawaan Android; aplikasi lain yang
                    // menangani teks (WA, Gmail, dst.). Label tiap baris di-resolve
                    // di sini (bukan composable) supaya ikut bahasa aktif.
                    val shareText = effect.lines.joinToString(separator = "\n") { line ->
                        line.resolve(context)
                    }
                    val sendIntent = Intent(Intent.ACTION_SEND).apply {
                        type = "text/plain"
                        putExtra(Intent.EXTRA_TEXT, shareText)
                    }
                    val chooser = Intent.createChooser(
                        sendIntent,
                        context.getString(R.string.tx_share_chooser),
                    )
                    runCatching { context.startActivity(chooser) }
                            .onFailure {
                                snackbarHostState.showSnackbar(
                                    context.getString(R.string.tx_no_share_app),
                                )
                            }
                }

                is DetailTransactionEffect.ShowSnackbar -> {
                    snackbarHostState.showSnackbar(effect.message.resolve(context))
                }
            }
        }
    }

    DetailTransactionContent(
        state = state,
        onEvent = viewModel::onEvent,
        snackbarHostState = snackbarHostState,
        modifier = modifier,
    )

}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DetailTransactionContent(
    state: DetailTransactionState,
    onEvent: (DetailTransactionEvent) -> Unit,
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
                        text = stringResource(R.string.tx_detail_title),
                        fontWeight = FontWeight.SemiBold,
                    )
                },
                navigationIcon = {
                    AppBackButton(onClick = { onEvent(DetailTransactionEvent.OnBackClick) })
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.background),
            )
        },
    ) { padding ->
        Column(
            modifier = Modifier
                    .padding(padding)
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 16.dp),
        ) {
            val transaction = state.transaction

            if (transaction == null) {
                // belum termuat: tampilkan indikator/pesan, bukan baris aksi
                // + ID TRANSAKSI yang isinya masih kosong
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center,
                ) {
                    if (state.isLoading) {
                        CircularProgressIndicator()
                    } else {
                        Text(
                            text = stringResource(R.string.tx_not_found),
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
            } else {
                HeaderContent(
                    titleName = transaction.name,
                    amount = transaction.amount,
                    amountColor = transaction.type.toAmountColor(),
                    // ikon & warna ngikut kategori transaksi, bukan gambar tetap
                    iconColor = transaction.category?.color ?: MaterialTheme.colorScheme.onSurface,
                    icon = transaction.category?.icon?.icon ?: Icons.Outlined.Receipt,
                    categoryName = transaction.category?.name ?: "",
                    modifier = Modifier.fillMaxWidth(),
                )

                DetailContent(
                    date = transaction.dateTime.formatDate(),
                    time = transaction.dateTime.formatTime(),
                    categoryName = transaction.category?.name
                        ?: stringResource(R.string.tx_unknown_category),
                    accountName = transaction.account?.name
                        ?: stringResource(R.string.tx_unknown_account),
                    catatan = transaction.note ?: "",
                    accountLabelRes = transaction.accountLabelRes,
                )

                if (transaction.attachment != null) {
                    Spacer(Modifier.height(24.dp))

                    Text(
                        text = stringResource(R.string.tx_attachment),
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.SemiBold,
                    )

                    Spacer(Modifier.height(10.dp))

                    Row(
                        modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(14.dp))
                                .border(
                                    1.dp,
                                    MaterialTheme.colorScheme.outlineVariant,
                                    RoundedCornerShape(14.dp),
                                )
                                .clickable(onClick = { onEvent(DetailTransactionEvent.OnAttachmentClick) })
                                .padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Box(
                            modifier = Modifier
                                    .size(76.dp)
                                    .clip(RoundedCornerShape(14.dp))
                                    .background(MaterialTheme.colorScheme.surfaceVariant),
                            contentAlignment = Alignment.Center,
                        ) {
                            if (transaction.attachment.thumbnailUri != null) {
                                AsyncImage(
                                    model = transaction.attachment.thumbnailUri,
                                    contentDescription = null,
                                    modifier = Modifier
                                            .fillMaxSize()
                                            .clip(RoundedCornerShape(10.dp)),
                                    contentScale = ContentScale.Crop,
                                )
                            } else {
                                Icon(
                                    Icons.Default.Description,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                        }

                        Spacer(Modifier.width(12.dp))

                        Column {
                            Text(
                                text = transaction.attachment.fileName,
                                style = MaterialTheme.typography.bodyMedium,
                                fontWeight = FontWeight.Medium,
                            )
                            Text(
                                text = transaction.attachment.fileSizeLabel,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                            Text(
                                text = stringResource(R.string.tx_view_fullscreen),
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.primary,
                                fontWeight = FontWeight.Medium,
                            )
                        }
                    }
                }

                Spacer(Modifier.height(24.dp))

                // Action buttons
                Row(
                    modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(20.dp))
                            .border(
                                1.dp,
                                MaterialTheme.colorScheme.outlineVariant,
                                RoundedCornerShape(20.dp),
                            )
                            .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f))
                            .padding(vertical = 14.dp),
                    horizontalArrangement = Arrangement.SpaceEvenly,
                ) {
                    ActionButton(
                        icon = Icons.Default.Edit,
                        label = stringResource(R.string.tx_action_edit),
                        onClick = { onEvent(DetailTransactionEvent.OnEditClick) },
                    )
                    ActionButton(
                        icon = Icons.Default.ContentCopy,
                        label = stringResource(R.string.tx_action_duplicate),
                        onClick = { onEvent(DetailTransactionEvent.OnDuplicateClick) },
                    )
                    ActionButton(
                        icon = Icons.Default.Share,
                        label = stringResource(R.string.tx_action_share),
                        onClick = { onEvent(DetailTransactionEvent.OnShareClick) },
                    )
                    ActionButton(
                        icon = Icons.Default.Delete,
                        label = stringResource(R.string.tx_action_delete),
                        onClick = { onEvent(DetailTransactionEvent.OnDeleteClick) },
                        iconTint = MaterialTheme.colorScheme.error,
                        labelColor = MaterialTheme.colorScheme.error,
                        backgroundColor = MaterialTheme.colorScheme.errorContainer,
                    )
                }

                Spacer(Modifier.height(20.dp))


            }

        }

        if (state.deleteDialogState != null) {
            DeleteTransactionDialog(
                deleteDialogUiState = state.deleteDialogState,
                onConfirm = { onEvent(DetailTransactionEvent.OnDeleteConfirm) },
                onDismiss = { onEvent(DetailTransactionEvent.OnDismissDeleteDialog) },
            )
        }

        if (state.showAttachmentPreview) {
            Dialog(
                onDismissRequest = { onEvent(DetailTransactionEvent.OnAttachmentCloseClick) },
                properties = DialogProperties(usePlatformDefaultWidth = false),
            ) {
                state.transaction?.attachment?.thumbnailUri?.let {
                    AttachmentPhotoPreview(
                        onCloseClicked = { onEvent(DetailTransactionEvent.OnAttachmentCloseClick) },
                        photoUri = it,
                    )
                }
            }
        }
    }
}

@Composable
private fun ActionButton(
    icon: ImageVector,
    label: String,
    onClick: () -> Unit,
    iconTint: Color = MaterialTheme.colorScheme.onSurface,
    labelColor: Color = MaterialTheme.colorScheme.onSurface,
    backgroundColor: Color = MaterialTheme.colorScheme.surface,
) {
    val guardedClick = rememberSingleClick(onClick = onClick)
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier
                .clip(RoundedCornerShape(14.dp))
                .clickable(onClick = guardedClick)
                .padding(horizontal = 12.dp, vertical = 6.dp),
    ) {
        IconRounded(
            imageVector = icon,
            iconColor = iconTint,
            backgroundColor = backgroundColor,
            size = 44.dp,
        )

        Spacer(Modifier.height(6.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            fontWeight = FontWeight.Medium,
            color = labelColor,
        )
    }
}

@Composable
fun DetailContent(
    modifier: Modifier = Modifier,
    date: String,
    time: String,
    categoryName: String,
    accountName: String,
    catatan: String,
    @StringRes accountLabelRes: Int,
) {
    // Zona waktu mengikuti locale perangkat (bukan teks "WIB" hardcode)
    val zoneLabel = ZoneId.systemDefault()
            .getDisplayName(TextStyle.SHORT, LocalLocale.current.platformLocale)

    Column(
        modifier = modifier,
    ) {
        DetailContentRow(
            icon = Icons.Outlined.DateRange,
            label = stringResource(R.string.tx_date_time),
            value = stringResource(R.string.tx_date_time_value, date, time, zoneLabel),
        )
        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
        DetailContentRow(
            icon = Icons.AutoMirrored.Outlined.Label,
            label = stringResource(R.string.tx_category),
            value = categoryName,
        )
        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
        DetailContentRow(
            icon = Icons.Outlined.AccountBalanceWallet,
            label = stringResource(accountLabelRes),
            value = accountName,
        )
        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
        DetailContentRow(
            icon = Icons.Outlined.NoteAlt,
            label = stringResource(R.string.tx_note),
            value = catatan,
        )

    }
}

@Composable
fun DetailContentRow(
    icon: ImageVector,
    label: String,
    value: String,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier.padding(12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(24.dp),
    ) {
        Icon(
            imageVector = icon,
            tint = MaterialTheme.colorScheme.onSurfaceVariant,
            contentDescription = null,
        )
        Column(
            verticalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Text(
                text = if (value.isBlank()) "-" else value,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurface,
                fontWeight = FontWeight.SemiBold,
            )
        }
    }
}

@Composable
fun HeaderContent(
    titleName: String,
    amount: Long,
    amountColor: Color,
    iconColor: Color,
    icon: ImageVector,
    categoryName: String,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
                .padding(24.dp)
                .fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        IconCircular(
            icon = icon,
            iconColor = iconColor,
            backgroundColor = iconColor.copy(alpha = 0.1f),
            iconSize = 68.dp,
            iconToCountainerRatio = 2,
        )
        Spacer(Modifier.height(16.dp))
        Text(
            // tanpa kategori jangan sisakan "Nama - " menggantung
            text = if (categoryName.isEmpty()) titleName else "$titleName - $categoryName",
            style = MaterialTheme.typography.bodyMedium,
        )
        Text(
            text = amount.formatCurrency(),
            style = MaterialTheme.typography.headlineLarge,
            color = amountColor,
            fontWeight = FontWeight.Bold,
        )


    }
}


@Preview
@Composable
private fun DetailTransactionScreenPreview() {
    NexCashApplicationTheme {
        DetailTransactionContent(
            state = DetailTransactionState(
                transaction = DetailTransactionUiModel(
                    name = "Gojek - Transportasi",
                    amount = 100000,
                    attachment = AttachmentUiModel(
                        fileName = "Resi_Gojek_141023.jpg",
                        fileSizeLabel = "Image • 245 KB",
                        thumbnailUri = null,
                    ),
                    transactionId = "",
                    type = TypeCategory.EXPENSE,
                    dateTime = Clock.System.now(),
                    category = null,
                    account = null,
                    note = "",
                ),
            ),
            onEvent = {},
            modifier = Modifier.fillMaxSize(),
        )
    }
}