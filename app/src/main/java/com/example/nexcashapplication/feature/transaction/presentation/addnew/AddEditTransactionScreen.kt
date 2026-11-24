package com.example.nexcashapplication.feature.transaction.presentation.addnew

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.BoxWithConstraints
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
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.KeyboardArrowRight
import androidx.compose.material.icons.outlined.AccountBalanceWallet
import androidx.compose.material.icons.outlined.AddPhotoAlternate
import androidx.compose.material.icons.outlined.Category
import androidx.compose.material.icons.outlined.DateRange
import androidx.compose.material.icons.outlined.Notes
import androidx.compose.material.icons.outlined.Repeat
import androidx.compose.material.icons.outlined.Timer
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.platform.SoftwareKeyboardController
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.TextRange
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavHostController
import coil.compose.AsyncImage
import com.example.nexcashapplication.R
import com.example.nexcashapplication.core.common.AttachmentStorageHelper
import com.example.nexcashapplication.core.component.AppBackButton
import com.example.nexcashapplication.core.component.AppButton
import com.example.nexcashapplication.core.component.AppSnackbarHost
import com.example.nexcashapplication.core.component.FormField
import com.example.nexcashapplication.core.component.IconCircular
import com.example.nexcashapplication.core.currency.AppCurrencyHolder
import com.example.nexcashapplication.core.domain.model.TypeCategory
import com.example.nexcashapplication.core.i18n.resolve
import com.example.nexcashapplication.feature.common.components.AppDatePickerDialog
import com.example.nexcashapplication.feature.common.components.AppTimePickerDialog
import com.example.nexcashapplication.feature.common.transformation.ThousandSeparatorTransformation
import com.example.nexcashapplication.feature.common.utils.formatDate
import com.example.nexcashapplication.feature.common.utils.formatTime
import com.example.nexcashapplication.feature.common.utils.hour
import com.example.nexcashapplication.feature.common.utils.minute
import com.example.nexcashapplication.feature.common.utils.toDatePickerMillis
import com.example.nexcashapplication.feature.transaction.domain.model.RecurrenceFrequency
import com.example.nexcashapplication.feature.transaction.presentation.addnew.components.AccountBottomSheetContent
import com.example.nexcashapplication.feature.transaction.presentation.addnew.components.CategoryBottomSheetContent
import com.example.nexcashapplication.feature.transaction.presentation.addnew.model.ToggleOption
import com.example.nexcashapplication.ui.theme.NexCashApplicationTheme
import kotlinx.coroutines.launch

@Composable
fun AddEditTransactionScreen(
    modifier: Modifier = Modifier,
    viewModel: AddEditTransactionViewModel = hiltViewModel(),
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
                is AddEditTransactionEffect.NavigateBack -> {
                    // Navigate back
                    navController.popBackStack()
                }

                is AddEditTransactionEffect.ShowSnackbar -> {
                    snackbarHostState.showSnackbar(effect.message.resolve(context))
                }
            }
        }
    }
    AddEditTransactionContent(
        state = state,
        onEvent = viewModel::onEvent,
        snackbarHostState = snackbarHostState,
        modifier = modifier,
    )

}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddEditTransactionContent(
    state: AddEditTransactionState,
    onEvent: (AddEditTransactionEvent) -> Unit,
    modifier: Modifier,
    snackbarHostState: SnackbarHostState = remember { SnackbarHostState() },
) {
    val accent = MaterialTheme.colorScheme.primary

    // Satu sheetState per sheet: berbagi satu instance membuat sheet baru muncul
    // langsung `Expanded` (tanpa animasi masuk) karena state-nya masih dipakai
    // sheet sebelumnya. Tinggi konten tetap → skip partial supaya drag sedikit
    // tidak mengecup setengah tinggi.
    val categorySheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val accountSheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val sheetScope = rememberCoroutineScope()
    val context = LocalContext.current

    val photoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia(),
    ) { uri ->
        if (uri != null) {
            sheetScope.launch {
                val saved = AttachmentStorageHelper.saveAttachmentToInternalStorage(context, uri)
                if (saved != null) {
                    onEvent(
                        AddEditTransactionEvent.OnAttachmentSelected(
                            filePath = saved.filePath,
                            fileName = saved.fileName,
                        ),
                    )
                }
            }
        }
    }

    // Menutup lewat `hide()` dulu, baru state dibalik: sheet keluar dengan animasi
    // dan SheetState kembali `Hidden`, jadi buka berikutnya juga ikut animasi.
    val dismissCategorySheet: () -> Unit = {
        sheetScope.launch { categorySheetState.hide() }
                .invokeOnCompletion { cause ->
                    if (cause == null) onEvent(AddEditTransactionEvent.OnCategoryDismiss)
                }
    }
    val dismissAccountSheet: () -> Unit = {
        sheetScope.launch { accountSheetState.hide() }
                .invokeOnCompletion { cause ->
                    if (cause == null) onEvent(AddEditTransactionEvent.OnAccountDismiss)
                }
    }

    // dibungkus remember: daftar ini dihitung dari filter tipe, buang biar tidak
    // dibuat ulang tiap recomposition
    val parentCategories = remember(state.availableCategories) {
        state.availableCategories.map { it.categoriItem }.filter { it.tipe == state.type }
    }

    // --- alur cepat isi form: amount -> Nama -> sheet Category ---
    val amountFocus = remember { FocusRequester() }
    val nameFocus = remember { FocusRequester() }
    val keyboard: SoftwareKeyboardController? = LocalSoftwareKeyboardController.current
    val focusManager = LocalFocusManager.current

    // Auto-focus amount + buka keyboard hanya saat TAMBAH BARU. Saat edit
    // transaksi lama keyboard tidak muncul sendiri supaya tidak mengganggu.
    val isAddMode = state.transactionId == null
    LaunchedEffect(isAddMode) {
        if (isAddMode) {
            amountFocus.requestFocus()
            keyboard?.show()
        }
    }

    Scaffold(
        modifier = modifier,
        snackbarHost = { AppSnackbarHost(snackbarHostState) },
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        stringResource(R.string.tx_add_title),
                        fontWeight = FontWeight.SemiBold,
                    )
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.background,
                ),
                navigationIcon = {
                    AppBackButton(onClick = { onEvent(AddEditTransactionEvent.OnBackClick) })
                },
            )
        },
        bottomBar = {
            // STICKY — does not scroll with the content
            // imePadding: ikut terangkat saat keyboard muncul, jadi tidak tertimpa
            Surface(shadowElevation = 8.dp) {
                Box(modifier = Modifier.padding(16.dp)) {
                    // AppButton sudah fillMaxWidth + 52.dp + radius 16.dp,
                    // warna default PrimaryCyan sama dengan `accent` di layar ini
                    AppButton(
                        isEnabled = state.isValid && !state.isSaving,
                        // AppButton belum punya state simpan, jadi teksnya yang menandai proses
                        title = if (state.isSaving) {
                            stringResource(R.string.tx_saving)
                        } else {
                            stringResource(R.string.tx_save_transaction)
                        },
                        onClick = { onEvent(AddEditTransactionEvent.OnSaveClick) },
                    )
                }
            }
        },
    ) { innerPadding ->
        Column(
            modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 20.dp),
        ) {
            Spacer(Modifier.height(12.dp))

            // ---- Segmented toggle Expense / Income ----
            SegmentedTypeToggle(
                selected = state.type,
                options = listOf(
                    ToggleOption(
                        value = TypeCategory.EXPENSE,
                        label = stringResource(R.string.cat_type_expense),
                        selectedColor = MaterialTheme.colorScheme.error,
                    ),
                    ToggleOption(
                        value = TypeCategory.INCOME,
                        label = stringResource(R.string.cat_type_income),
                        selectedColor = MaterialTheme.colorScheme.primary,
                    ),
                ),
                onSelect = { onEvent(AddEditTransactionEvent.OnTypeChange(it)) },
            )

            Spacer(Modifier.height(16.dp))

            // ---- Amount (required field #1) ----
            AmountOutlinedTextField(
                rawAmount = state.amount.toString(),
                onAmountChange = {
                    onEvent(AddEditTransactionEvent.OnAmountChange(it))
                },
                // tombol Next di keyboard: lompat ke field Nama
                imeAction = ImeAction.Next,
                onImeAction = { nameFocus.requestFocus() },
                focusRequester = amountFocus,
                label = {
                    Text(
                        text = if (state.type == TypeCategory.EXPENSE) {
                            stringResource(R.string.tx_amount_out)
                        } else {
                            stringResource(R.string.tx_amount_in)
                        },
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                    )
                },
                prefix = {
                    Text(
                        // prefix dari settings Mata Uang (Rp 1.000 / $1,000)
                        text = AppCurrencyHolder.value.prefix,
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Medium,
                    )
                },
                textStyle = MaterialTheme.typography.headlineLarge.copy(
                    textAlign = TextAlign.Center,
                ),
            )


            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                Box(modifier = Modifier.weight(1f)) {
                    FormField(
                        title = stringResource(R.string.tx_date),
                    ) {
                        CompactSelector(
                            icon = Icons.Outlined.DateRange,
                            text = state.transactionAt.formatDate(),
                            isActive = state.showDatePicker,
                            onClick = { onEvent(AddEditTransactionEvent.OnDateClick) },
                        )
                    }
                }
                Box(modifier = Modifier.weight(1f)) {
                    FormField(
                        title = stringResource(R.string.tx_time),
                    ) {
                        CompactSelector(
                            icon = Icons.Outlined.Timer,
                            isActive = state.showTimePicker,
                            text = state.transactionAt.formatTime(),
                            onClick = { onEvent(AddEditTransactionEvent.OnTimeClick) },
                        )
                    }
                }
            }

            FormField(
                title = stringResource(R.string.tx_name),
            ) {
                OutlinedTextField(
                    value = state.nameTransaction,
                    onValueChange = { onEvent(AddEditTransactionEvent.OnNameTransactionChange(it)) },
                    modifier = Modifier
                            .fillMaxWidth()
                            .focusRequester(nameFocus),
                    shape = RoundedCornerShape(16.dp),
                    placeholder = { Text(stringResource(R.string.tx_name_placeholder)) },
                    singleLine = true,
                    // Next di sini: tutup keyboard lalu langsung buka sheet Category
                    keyboardOptions = KeyboardOptions(
                        keyboardType = KeyboardType.Text,
                        imeAction = ImeAction.Next,
                    ),
                    keyboardActions = KeyboardActions(
                        onNext = {
                            focusManager.clearFocus()
                            keyboard?.hide()
                            // jalur cepat: setelah kategori dipilih lanjut ke sheet Account
                            onEvent(AddEditTransactionEvent.OnCategoryClick(autoAdvance = true))
                        },
                    ),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = MaterialTheme.colorScheme.primary,
                        unfocusedBorderColor = MaterialTheme.colorScheme.outlineVariant,
                    ),

                    )
            }


            // ---- Category (required field #2) ----
            FormField(
                stringResource(R.string.tx_category),
            ) {
                SelectorRow(
                    icon = state.selectedCategory?.icon?.icon ?: Icons.Outlined.Category,
                    iconBg = state.selectedCategory?.iconColor?.copy(alpha = 0.2f) ?: Color(
                        0xFFDDF4FF,
                    ),
                    title = state.selectedCategory?.name
                        ?: stringResource(R.string.tx_select_category),
                    subtitle = stringResource(R.string.tx_select_category_hint),
                    onClick = { onEvent(AddEditTransactionEvent.OnCategoryClick()) },
                )
            }


            // ---- Funding Source / Account (required field #3) ----
            FormField(
                stringResource(R.string.tx_funding_source),
            ) {
                SelectorRow(
                    icon = Icons.Outlined.AccountBalanceWallet,
                    iconBg = state.selectedAccount?.provider?.color?.copy(alpha = 0.2f) ?: Color(
                        0xFFEDE7FF,
                    ),
                    title = state.selectedAccount?.name
                        ?: stringResource(R.string.tx_select_account),
                    subtitle = state.selectedAccount?.provider?.name
                        ?: stringResource(R.string.tx_select_account_hint),
                    onClick = { onEvent(AddEditTransactionEvent.OnAccountClick) },
                )
            }




            FormField(
                stringResource(R.string.tx_note),
            ) {
                OutlinedTextField(
                    value = state.note,
                    onValueChange = { onEvent(AddEditTransactionEvent.OnNoteChange(it)) },
                    placeholder = { Text(stringResource(R.string.tx_note_placeholder)) },
                    // Done: tutup keyboard, selesai mengisi
                    keyboardOptions = KeyboardOptions(
                        keyboardType = KeyboardType.Text,
                        imeAction = ImeAction.Done,
                    ),
                    keyboardActions = KeyboardActions(
                        onDone = { keyboard?.hide() },
                    ),
                    leadingIcon = {
                        Icon(
                            imageVector = Icons.Outlined.Notes,
                            contentDescription = null,
                        )
                    },
                    modifier = Modifier
                            .fillMaxWidth()
                            .height(100.dp),
                    shape = RoundedCornerShape(14.dp),
                )
            }


            FormField(
                stringResource(R.string.tx_attachment),
            ) {
                AttachmentBox(
                    fileName = state.attachmentName,
                    imagePath = state.attachmentPath,
                    onClick = {
                        photoPickerLauncher.launch(
                            PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly),
                        )
                    },
                    onRemove = {
                        onEvent(AddEditTransactionEvent.OnRemoveAttachmentClick)
                    },
                )
            }

            Spacer(Modifier.height(16.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        Icons.Outlined.Repeat,
                        contentDescription = null,
                        tint = accent,
                        modifier = Modifier.size(20.dp),
                    )
                    Spacer(Modifier.width(8.dp))
                    Text(
                        stringResource(R.string.tx_recurring),
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.Medium,
                    )
                }
                Switch(
                    checked = state.isRecurring,
                    onCheckedChange = { onEvent(AddEditTransactionEvent.OnRecurringChange(it)) },
                )
            }

            AnimatedVisibility(
                visible = state.isRecurring,
                enter = fadeIn() + expandVertically(),
                exit = fadeOut() + shrinkVertically(),
            ) {
                Column(
                    modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 12.dp),
                ) {
                    Text(
                        stringResource(R.string.tx_frequency),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        fontWeight = FontWeight.Medium,
                    )
                    Spacer(Modifier.height(8.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                    ) {
                        val frequencies = listOf(
                            RecurrenceFrequency.DAILY to stringResource(R.string.tx_freq_daily),
                            RecurrenceFrequency.WEEKLY to stringResource(R.string.tx_freq_weekly),
                            RecurrenceFrequency.MONTHLY to stringResource(R.string.tx_freq_monthly),
                            RecurrenceFrequency.YEARLY to stringResource(R.string.tx_freq_yearly),
                        )
                        frequencies.forEach { (freq, label) ->
                            val isSelected = state.recurrenceFrequency == freq
                            FilterChip(
                                shape = CircleShape,
                                selected = isSelected,
                                onClick = { onEvent(AddEditTransactionEvent.OnFrequencyChange(freq)) },
                                label = {
                                    Text(
                                        modifier = Modifier.fillMaxWidth(),
                                        textAlign = TextAlign.Center,
                                        text = label,
                                        style = MaterialTheme.typography.labelSmall,
                                        fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Normal,
                                    )
                                },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = MaterialTheme.colorScheme.primary.copy(
                                        alpha = 0.1f,
                                    ),
                                    selectedLabelColor = MaterialTheme.colorScheme.primary,
                                ),
                                border = FilterChipDefaults.filterChipBorder(
                                    borderWidth = 1.5.dp,
                                    selectedBorderWidth = 1.5.dp,
                                    enabled = true,
                                    selected = isSelected,
                                    selectedBorderColor = MaterialTheme.colorScheme.primary,
                                    borderColor = MaterialTheme.colorScheme.outlineVariant,
                                ),
                                modifier = Modifier.weight(1f),
                            )
                        }
                    }
                }
            }

            Spacer(Modifier.height(24.dp))
        }


        // dialog
        if (state.showDatePicker) {
            // DatePickerDialog
            AppDatePickerDialog(
                initialDateMillis = state.transactionAt.toDatePickerMillis(),
                onDateSelected = {
                    onEvent(AddEditTransactionEvent.OnDateChange(it))
                },
                onDismiss = {
                    onEvent(AddEditTransactionEvent.OnDateClick)
                },
            )
        }
        if (state.showTimePicker) {
            // TimePickerDialog
            AppTimePickerDialog(
                initialHour = state.transactionAt.hour(),
                initialMinute = state.transactionAt.minute(),
                onTimeSelected = { hour, minute ->
                    onEvent(AddEditTransactionEvent.OnTimeChange(hour, minute))
                },
                onDismiss = {
                    onEvent(AddEditTransactionEvent.OnTimeClick)
                },
            )
        }

        // sheet
        if (state.showCategoryBottomSheet) {
            ModalBottomSheet(
                onDismissRequest = dismissCategorySheet,
                sheetState = categorySheetState,
                containerColor = MaterialTheme.colorScheme.surface,
            ) {
                CategoryBottomSheetContent(
                    parentCategories = parentCategories,
                    subCategories = state.subCategories,
                    selectedParentId = state.selectedParentGroupId,
                    selectedSubId = state.selectedSubCategoryId,
                    isLoading = state.isCategoriesLoading,
                    onCategorySelected = { item ->
                        // Induk ber-sub menahan sheet: event langsung dikirim.
                        // Selainnya sheet menutup → tunggu animasi hide selesai dulu,
                        // supaya perpindahan ke sheet Account tidak terjadi dalam satu
                        // frame (sheet hilang mendadak, sheet baru muncul tanpa animasi).
                        if (state.keepsCategorySheetOpen(item.id)) {
                            onEvent(AddEditTransactionEvent.OnCategorySelected(item))
                        } else {
                            sheetScope.launch { categorySheetState.hide() }
                                    .invokeOnCompletion { cause ->
                                        if (cause == null) {
                                            onEvent(AddEditTransactionEvent.OnCategorySelected(item))
                                        }
                                    }
                        }
                    },
                    isSubCategorized = { categoryId ->
                        state.keepsCategorySheetOpen(categoryId)
                    },
                )
            }
        }

        if (state.showAccountBottomSheet) {
            ModalBottomSheet(
                onDismissRequest = dismissAccountSheet,
                sheetState = accountSheetState,
                containerColor = MaterialTheme.colorScheme.surface,
            ) {
                AccountBottomSheetContent(
                    accounts = state.availableAccounts,
                    selectedAccountId = state.selectedAccountId,
                    onAccountSelected = { account ->
                        // sama seperti kategori: animasi keluar dulu, baru state
                        sheetScope.launch { accountSheetState.hide() }
                                .invokeOnCompletion { cause ->
                                    if (cause == null) {
                                        onEvent(AddEditTransactionEvent.OnAccountSelected(account))
                                    }
                                }
                    },
                )
            }
        }
    }
}

/**
 * Segmented toggle control generik untuk tipe data [T] apa saja.
 */
@Composable
fun <T> SegmentedTypeToggle(
    selected: T,
    options: List<ToggleOption<T>>,
    onSelect: (T) -> Unit,
    modifier: Modifier = Modifier,
) {
    if (options.isEmpty()) return

    val inset = 2.dp
    val gap = 4.dp
    val count = options.size
    val selectedIndex = options.indexOfFirst { it.value == selected }.coerceAtLeast(0)

    BoxWithConstraints(
        modifier = modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(20.dp))
                .background(MaterialTheme.colorScheme.surfaceVariant),
    ) {
        val totalGaps = gap * (count - 1)
        val chipWidth = ((maxWidth - inset * 2f - totalGaps) / count).coerceAtLeast(0.dp)

        ToggleIndicator(
            trackWidth = maxWidth,
            chipWidth = chipWidth,
            inset = inset,
            gap = gap,
            selectedIndex = selectedIndex,
        )

        Row(
            modifier = Modifier
                    .fillMaxWidth()
                    .padding(inset),
            horizontalArrangement = Arrangement.spacedBy(gap),
        ) {
            options.forEach { option ->
                val isSelected = option.value == selected
                ToggleChip(
                    label = option.label,
                    icon = option.icon,
                    selected = isSelected,
                    selectedColor = option.selectedColor,
                    modifier = Modifier.weight(1f),
                    onClick = { onSelect(option.value) },
                )
            }
        }
    }
}


/**
 * Pil putih yang menandai pilihan aktif, digambar **di belakang** isi track.
 *
 * Dideklarasi sebelum [Row] chip supaya ditempatkan lebih dulu (urutan tempat =
 * urutan gambar), lebar/sisinya diatur dari satu nilai animasi
 * (`targetStart = inset + (chipWidth + gap) * selectedIndex`) sehingga pil
 * meluncur tanpa berubah lebar, dan tingginya ikut track lewat
 * `matchParentSize` — track ada di dalam `verticalScroll` sehingga tingginya
 * tidak bisa diturunkan dari constraint.
 */
@Composable
private fun BoxScope.ToggleIndicator(
    trackWidth: Dp,
    chipWidth: Dp,
    inset: Dp,
    gap: Dp,
    selectedIndex: Int,
) {
    val targetStart = inset + (chipWidth + gap) * selectedIndex

    val startPadding by animateDpAsState(
        targetValue = targetStart,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioLowBouncy,
            stiffness = Spring.StiffnessMediumLow,
        ),
        label = "typeToggleIndicator",
    )

    val safeStart = startPadding.coerceAtLeast(0.dp)
    val safeEnd = (trackWidth - chipWidth - startPadding).coerceAtLeast(0.dp)
    val safeTop = inset.coerceAtLeast(0.dp)
    val safeBottom = inset.coerceAtLeast(0.dp)

    Box(
        modifier = Modifier
                .matchParentSize()
                .padding(
                    start = safeStart,
                    end = safeEnd,
                    top = safeTop,
                    bottom = safeBottom,
                )
                .shadow(2.dp, RoundedCornerShape(16.dp))
                .background(MaterialTheme.colorScheme.surface, RoundedCornerShape(16.dp)),
    )
}

@Composable
fun ToggleChip(
    label: String,
    icon: ImageVector? = null,
    selected: Boolean,
    selectedColor: Color,
    modifier: Modifier = Modifier,
    onClick: () -> Unit,
) {
    val activeColor =
        if (selectedColor == Color.Unspecified) MaterialTheme.colorScheme.primary else selectedColor
    val inactiveColor = MaterialTheme.colorScheme.onSurfaceVariant
    // warna ikut memudar selama pil meluncur, bukan berubah mendadak
    val tint by animateColorAsState(
        targetValue = if (selected) activeColor else inactiveColor,
        label = "toggleChipTint",
    )

    Surface(
        modifier = modifier
                .clip(RoundedCornerShape(16.dp))
                // selectable, bukan clickable: pembaca layar mengumumkan "terpilih"
                .selectable(
                    selected = selected,
                    role = Role.Tab,
                    onClick = onClick,
                ),
        // background putih digambar pil di belakang, jadi chip tetap bening
        color = Color.Transparent,
    ) {
        Row(
            modifier = Modifier.padding(vertical = 12.dp),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            if (icon != null) {
                Icon(
                    icon,
                    contentDescription = null,
                    tint = tint,
                    modifier = Modifier.size(16.dp),
                )
                Spacer(Modifier.width(6.dp))
            }
            Text(
                label,
                color = tint,
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.SemiBold,
            )
        }
    }
}

@Composable
fun AmountOutlinedTextField(
    rawAmount: String,
    onAmountChange: (String) -> Unit,
    textStyle: TextStyle,
    label: @Composable (() -> Unit)? = null,
    prefix: @Composable (() -> Unit)? = null,
    modifier: Modifier = Modifier,
    // opsional supaya pemakai lain (AddEditBudgetScreen) tidak ikut berubah
    focusRequester: FocusRequester? = null,
    imeAction: ImeAction = ImeAction.Done,
    onImeAction: () -> Unit = {},
) {
    var amountField by remember {
        mutableStateOf(TextFieldValue(rawAmount, selection = TextRange(rawAmount.length)))
    }

    LaunchedEffect(rawAmount) {
        if (rawAmount != amountField.text) {
            amountField = TextFieldValue(rawAmount, selection = TextRange(rawAmount.length))
        }
    }

    OutlinedTextField(
        value = amountField,
        onValueChange = { new ->
            val digitsOnly = new.text.filter { it.isDigit() }
            if (digitsOnly.length > 12) return@OutlinedTextField

            val normalized = digitsOnly.trimStart('0').ifEmpty { "0" }

            amountField = TextFieldValue(
                text = normalized,
                selection = TextRange(normalized.length), // selalu ke akhir
            )
            onAmountChange(normalized)
        },
        modifier = modifier
                .fillMaxWidth()
                .then(
                    // focusRequester null -> tidak ditambahkan (pemakai lain)
                    if (focusRequester != null) Modifier.focusRequester(focusRequester) else Modifier,
                ),
        singleLine = true,
        shape = RoundedCornerShape(16.dp),
        keyboardOptions = KeyboardOptions(
            keyboardType = KeyboardType.Number,
            imeAction = imeAction,
        ),
        keyboardActions = KeyboardActions(
            onNext = { onImeAction() },
            onDone = { onImeAction() },
        ),
        visualTransformation = ThousandSeparatorTransformation(),
        textStyle = textStyle,
        label = label,
        prefix = prefix,
        colors = OutlinedTextFieldDefaults.colors(
            unfocusedBorderColor = MaterialTheme.colorScheme.outlineVariant,
            focusedBorderColor = MaterialTheme.colorScheme.primary,
        ),
    )
}

@Composable
private fun SelectorRow(
    icon: ImageVector,
    iconBg: Color,
    title: String,
    subtitle: String,
    onClick: () -> Unit,
) {
    Row(
        modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(16.dp))
                .border(
                    BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                    RoundedCornerShape(16.dp),
                )
                .clickable { onClick() }
                .padding(14.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {

        IconCircular(
            icon = icon,
            iconColor = MaterialTheme.colorScheme.primary,
            backgroundColor = iconBg,
            iconToCountainerRatio = 2,
        )
        Spacer(Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(title, style = MaterialTheme.typography.titleSmall)
            Text(
                subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        Icon(
            Icons.Default.KeyboardArrowRight,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}

@Composable
fun CompactSelector(
    modifier: Modifier = Modifier,
    icon: ImageVector? = null,
    label: String? = null,
    text: String,
    isActive: Boolean = false,   // kontrol manual, misal true saat dialog kebuka
    onClick: () -> Unit,
) {
    val borderColor =
        if (isActive) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant
    val boderWidth = if (isActive) 2.dp else 1.dp

    Column(
        modifier = modifier,
    ) {
        label?.let {
            Text(
                it,
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Spacer(Modifier.height(4.dp))
        }

        Row(
            modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .border(BorderStroke(boderWidth, borderColor), RoundedCornerShape(16.dp))
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null,
                    ) { onClick() }
                    .padding(horizontal = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            icon?.let {
                Icon(
                    icon,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp),
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Spacer(Modifier.width(8.dp))
            }
            Text(text)
        }
    }
}

@Composable
private fun AttachmentBox(
    fileName: String?,
    imagePath: String?,
    onClick: () -> Unit,
    onRemove: () -> Unit,
) {
    if (imagePath != null) {
        Row(
            modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(14.dp))
                    .border(
                        BorderStroke(1.5.dp, MaterialTheme.colorScheme.outlineVariant),
                        RoundedCornerShape(14.dp),
                    )
                    .clickable { onClick() }
                    .padding(12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(
                modifier = Modifier
                        .size(64.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(MaterialTheme.colorScheme.surfaceVariant),
                contentAlignment = Alignment.Center,
            ) {
                AsyncImage(
                    model = imagePath,
                    contentDescription = null,
                    modifier = Modifier.fillMaxSize(),
                    contentScale = ContentScale.Crop,
                )
            }

            Spacer(Modifier.width(12.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = fileName ?: stringResource(R.string.tx_attachment),
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.Medium,
                    maxLines = 1,
                )
                Spacer(Modifier.height(2.dp))
                Text(
                    text = stringResource(R.string.tx_change_attachment),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.primary,
                )
            }

            IconButton(onClick = onRemove) {
                Icon(
                    imageVector = Icons.Default.Close,
                    contentDescription = stringResource(R.string.tx_delete),
                    tint = MaterialTheme.colorScheme.error,
                )
            }
        }
    } else {
        Column(
            modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(14.dp))
                    .border(
                        BorderStroke(1.5.dp, MaterialTheme.colorScheme.outlineVariant),
                        RoundedCornerShape(14.dp),
                    ) // TODO: switch to a dashed border via Modifier.drawBehind + PathEffect for an exact match with the design
                    .clickable { onClick() }
                    .padding(vertical = 24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Box(
                modifier = Modifier
                        .size(48.dp)
                        .clip(CircleShape)
                        .background(MaterialTheme.colorScheme.surface)
                        .border(
                            BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                            CircleShape,
                        ),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    Icons.Outlined.AddPhotoAlternate,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            Spacer(Modifier.height(10.dp))
            Text(
                fileName ?: stringResource(R.string.tx_take_photo),
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.Medium,
            )
            Spacer(Modifier.height(4.dp))
            Text(
                stringResource(R.string.tx_attachment_hint),
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

@Preview(showBackground = true, heightDp = 1400)
@Composable
private fun AddTransactionPreview() {
    NexCashApplicationTheme {
        AddEditTransactionContent(
            state = AddEditTransactionState(isRecurring = true),
            onEvent = {},
            modifier = Modifier.fillMaxSize(),
        )
    }
}


