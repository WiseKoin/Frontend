package com.wisekoin.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.gestures.snapping.rememberSnapFlingBehavior
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.wisekoin.R
import com.wisekoin.data.model.DebtRequest
import com.wisekoin.data.model.TransactionRequest
import com.wisekoin.data.model.WalletRequest
import com.wisekoin.ui.components.NetworkErrorBanner
import com.wisekoin.ui.components.LocalCurrencyCode
import com.wisekoin.ui.components.formatAmount
import com.wisekoin.ui.components.formatTransactionDate
import com.wisekoin.ui.theme.*
import com.wisekoin.util.MoneyFormatter
import com.wisekoin.viewmodel.AuthViewModel
import com.wisekoin.viewmodel.CategoryViewModel
import com.wisekoin.viewmodel.TransactionEntryViewModel
import kotlin.math.abs
import java.math.BigDecimal
import java.time.LocalDate
import java.time.LocalTime
import java.time.format.DateTimeFormatter

// -------------------------------------------------------------
// 1. Màn hình chính (Scaffold & State Management)
// -------------------------------------------------------------
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddTransactionScreen(
    initialType: String = "Expense",
    onClose: () -> Unit,
    onVoiceAdd: () -> Unit,
    onScanReceipt: () -> Unit,
    onConfirmSuccess: () -> Unit,
    onDebtCreated: (String) -> Unit,
    onProfileClick: () -> Unit,
    authViewModel: AuthViewModel,
    categoryViewModel: CategoryViewModel,
    transactionEntryViewModel: TransactionEntryViewModel
) {
    val currencyCode = LocalCurrencyCode.current
    var selectedType by rememberSaveable(initialType) {
        mutableStateOf(initialType.takeIf { it in listOf("Expense", "Income", "Lend", "Borrow") } ?: "Expense")
    }
    var amount by rememberSaveable { mutableStateOf("") }
    var category by rememberSaveable { mutableStateOf("") }
    var selectedCategoryId by rememberSaveable { mutableStateOf<Long?>(null) }
    var note by rememberSaveable { mutableStateOf("") }
    var formError by rememberSaveable { mutableStateOf<Int?>(null) }
    var serverError by rememberSaveable { mutableStateOf<String?>(null) }
    var showDiscardDialog by rememberSaveable { mutableStateOf(false) }

    var selectedWalletId by rememberSaveable { mutableStateOf<Long?>(null) }
    var selectedWalletName by rememberSaveable { mutableStateOf("") }
    var walletOptions by remember { mutableStateOf<List<Pair<Long, String>>>(emptyList()) }
    var showCreateWalletDialog by remember { mutableStateOf(false) }

    var selectedDateMillis by remember { mutableStateOf<Long?>(null) }
    var selectedHour by remember { mutableStateOf(LocalTime.now().hour) }
    var selectedMinute by remember { mutableStateOf(LocalTime.now().minute) }
    var showDatePicker by remember { mutableStateOf(false) }
    var showTimePicker by remember { mutableStateOf(false) }
    val datePickerState = rememberDatePickerState()

    var counterpartName by rememberSaveable { mutableStateOf("") }
    var debtDueDateMillis by rememberSaveable { mutableStateOf<Long?>(null) }
    var showDebtDueDatePicker by remember { mutableStateOf(false) }
    val debtDatePickerState = rememberDatePickerState()

    val authUiState by authViewModel.uiState.collectAsStateWithLifecycle()
    val isLoggedIn = authUiState.isLoggedIn
    val categoryUiState by categoryViewModel.uiState.collectAsStateWithLifecycle()
    val transactionEntryState by transactionEntryViewModel.uiState.collectAsStateWithLifecycle()

    LaunchedEffect(selectedType, isLoggedIn) {
        if (selectedType in listOf("Expense", "Income", "Lend", "Borrow")) {
            categoryViewModel.loadCategories(selectedType, isLoggedIn)
        }
    }

    LaunchedEffect(isLoggedIn) {
        if (isLoggedIn) transactionEntryViewModel.loadWallets()
    }

    LaunchedEffect(transactionEntryState.wallets) {
        walletOptions = transactionEntryState.wallets.map { it.id to it.name }
        if (selectedWalletId == null) {
            transactionEntryState.wallets.firstOrNull()?.let { wallet ->
                selectedWalletId = wallet.id
                selectedWalletName = wallet.name
            }
        }
    }

    val hasUnsavedInput = amount.isNotBlank() || note.isNotBlank() || counterpartName.isNotBlank()
    val requestClose = {
        if (hasUnsavedInput && !transactionEntryState.isSubmitting) showDiscardDialog = true else onClose()
    }
    // System back and the close button both confirm before throwing away typed input.
    BackHandler(enabled = hasUnsavedInput) { requestClose() }
    // Any edit clears the previous validation message.
    LaunchedEffect(amount, selectedWalletId, selectedCategoryId, counterpartName, selectedType) {
        formError = null
        serverError = null
    }

    if (showDiscardDialog) {
        AlertDialog(
            onDismissRequest = { showDiscardDialog = false },
            title = { Text(stringResource(R.string.discard_changes_title)) },
            text = { Text(stringResource(R.string.discard_changes_message)) },
            confirmButton = {
                TextButton(
                    onClick = {
                        showDiscardDialog = false
                        onClose()
                    },
                    colors = ButtonDefaults.textButtonColors(contentColor = MaterialTheme.colorScheme.error)
                ) { Text(stringResource(R.string.discard)) }
            },
            dismissButton = {
                TextButton(onClick = { showDiscardDialog = false }) {
                    Text(stringResource(R.string.keep_editing))
                }
            }
        )
    }

    Column(
        modifier = Modifier
            .background(color = CandyBg)
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(all = 16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        AmountSection(selectedType, { selectedType = it }, amount, { amount = it }, requestClose)
        MiddleDynamicSection(
            type = selectedType,
            selectedCategory = category,
            selectedCategoryId = selectedCategoryId,
            onCategorySelect = { name, id ->
                category = name
                selectedCategoryId = id
            },
            isLoggedIn = isLoggedIn,
            categoryUiState = categoryUiState,
            onCreateCategory = { name, icon ->
                categoryViewModel.createCategory(
                    name = name,
                    type = selectedType,
                    icon = icon,
                    isLoggedIn = isLoggedIn,
                    onSuccess = {},
                    onError = {}
                )
            },
            onUpdateCategory = { categoryToUpdate, name, icon, onSuccess ->
                categoryViewModel.updateCategory(categoryToUpdate, name, icon, onSuccess)
            },
            onDeleteCategory = { categoryToDelete, onSuccess ->
                categoryViewModel.deleteCategory(categoryToDelete.id, onSuccess)
            },
            counterpartName = counterpartName,
            onCounterpartNameChange = { counterpartName = it },
            debtDueDateMillis = debtDueDateMillis,
            onDebtDueDateChange = { debtDueDateMillis = it },
            showDebtDueDatePicker = showDebtDueDatePicker,
            onDebtDueDatePickerOpen = { showDebtDueDatePicker = true }
        )
        categoryUiState.errorMessage?.let { error ->
            NetworkErrorBanner(
                message = error,
                onRetry = { categoryViewModel.loadCategories(selectedType, isLoggedIn) }
            )
        }
        CommonTransactionFields(
            walletName = selectedWalletName.ifBlank {
                if (isLoggedIn && transactionEntryState.wallets.isEmpty()) {
                    stringResource(R.string.loading)
                } else {
                    stringResource(R.string.select_wallet)
                }
            },
            walletId = selectedWalletId,
            walletOptions = walletOptions,
            isLoggedIn = isLoggedIn,
            selectedDateMillis = selectedDateMillis,
            selectedHour = selectedHour,
            selectedMinute = selectedMinute,
            showDatePicker = showDatePicker,
            onDatePickerOpen = { showDatePicker = true },
            note = note,
            onNoteChange = { note = it },
            onWalletSelect = { id, name ->
                selectedWalletId = id
                selectedWalletName = name
            },
            onCreateWallet = {
                showCreateWalletDialog = true
            },
            isDebt = selectedType in listOf("Lend", "Borrow")
        )
        transactionEntryState.walletLoadError?.let { error ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(error, color = MaterialTheme.colorScheme.error, modifier = Modifier.weight(1f))
                TextButton(onClick = transactionEntryViewModel::loadWallets) {
                    Text(stringResource(R.string.retry))
                }
            }
        }
        if (showCreateWalletDialog && isLoggedIn) {
            CreateWalletDialog(
                transactionEntryViewModel = transactionEntryViewModel,
                onDismiss = { showCreateWalletDialog = false },
                onWalletCreated = { newWalletId, newWalletName ->
                    showCreateWalletDialog = false
                    selectedWalletId = newWalletId
                    selectedWalletName = newWalletName
                }
            )
        }
        if (showDatePicker) {
            DatePickerDialog(
                onDismissRequest = { showDatePicker = false },
                confirmButton = {
                    TextButton(onClick = {
                        selectedDateMillis = datePickerState.selectedDateMillis
                        showDatePicker = false
                        showTimePicker = true
                    }) {
                        Text(stringResource(R.string.ok))
                    }
                },
                dismissButton = {
                    TextButton(onClick = { showDatePicker = false }) {
                        Text(stringResource(R.string.cancel))
                    }
                }
            ) {
                DatePicker(state = datePickerState)
            }
        }
        if (showTimePicker) {
            CustomTimePickerDialog(
                initialHour = selectedHour,
                initialMinute = selectedMinute,
                onDismiss = { showTimePicker = false },
                onTimeSelected = { hour, minute ->
                    selectedHour = hour
                    selectedMinute = minute
                    showTimePicker = false
                }
            )
        }
        if (showDebtDueDatePicker) {
            DatePickerDialog(
                onDismissRequest = { showDebtDueDatePicker = false },
                confirmButton = {
                    TextButton(onClick = {
                        debtDueDateMillis = debtDatePickerState.selectedDateMillis
                        showDebtDueDatePicker = false
                    }) {
                        Text(stringResource(R.string.ok))
                    }
                },
                dismissButton = {
                    TextButton(onClick = { showDebtDueDatePicker = false }) {
                        Text(stringResource(R.string.cancel))
                    }
                }
            ) {
                DatePicker(state = debtDatePickerState)
            }
        }
        if (selectedType in listOf("Expense", "Income")) {
            QuickToolActions(onVoiceAdd, onScanReceipt)
        }
        val errorText = formError?.let { stringResource(it) } ?: serverError
        if (errorText != null) {
            FormErrorCard(errorText)
        }
        SaveTransactionButton(
            onClick = {
                if (!isLoggedIn) {
                    formError = R.string.add_tx_login_required
                } else if (amount.isBlank()) {
                    formError = R.string.add_tx_amount_required
                } else if (selectedType in listOf("Expense", "Income") && selectedWalletId == null) {
                    formError = R.string.add_tx_wallet_required
                } else if (selectedType in listOf("Expense", "Income") && selectedCategoryId == null) {
                    formError = R.string.add_tx_category_required
                } else if (selectedType !in listOf("Expense", "Income")) {
                    val parsedAmount = MoneyFormatter.parse(amount, currencyCode)
                    if (parsedAmount == null || parsedAmount <= BigDecimal.ZERO) {
                        formError = R.string.amount_invalid
                    } else if (counterpartName.isBlank()) {
                        formError = R.string.add_tx_counterparty_required
                    } else {
                        val debtType = if (selectedType == "Lend") "LEND" else "BORROW"
                        val dueDate = debtDueDateMillis?.let {
                            LocalDate.ofEpochDay(it / 86400000).toString()
                        }
                        transactionEntryViewModel.createDebt(
                            request = DebtRequest(
                                counterpartName = counterpartName.trim(),
                                type = debtType,
                                totalAmount = parsedAmount,
                                dueDate = dueDate,
                                note = if (note.isBlank()) null else note
                            ),
                            onSuccess = { onDebtCreated(debtType) },
                            onFailure = { message -> serverError = message }
                        )
                    }
                } else {
                    val parsedAmount = MoneyFormatter.parse(amount, currencyCode)
                    if (parsedAmount == null || parsedAmount <= BigDecimal.ZERO) {
                        formError = R.string.amount_invalid
                    } else {
                        val backendType = if (selectedType == "Income") "INCOME" else "EXPENSE"
                        transactionEntryViewModel.createTransaction(
                            request = TransactionRequest(
                                walletId = selectedWalletId!!,
                                categoryId = selectedCategoryId!!,
                                amount = parsedAmount,
                                type = backendType,
                                note = if (note.isBlank()) null else note,
                                transactionDate = formatTransactionDate(selectedDateMillis, selectedHour, selectedMinute)
                            ),
                            onSuccess = onConfirmSuccess,
                            onFailure = { message ->
                                if (message.contains("Insufficient", ignoreCase = true) ||
                                    message.contains("enough", ignoreCase = true)
                                ) {
                                    formError = R.string.add_tx_insufficient_balance
                                } else {
                                    serverError = message
                                }
                            }
                        )
                    }
                }
            },
            isSubmitting = transactionEntryState.isSubmitting
        )
        Spacer(Modifier.height(8.dp))
    }
}

// -------------------------------------------------------------
// 2. Cụm điều khiển loại giao dịch & Số tiền
// -------------------------------------------------------------

/** Inline form error announced to screen readers as soon as it appears. */
@Composable
internal fun FormErrorCard(message: String, modifier: Modifier = Modifier) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .clip(MaterialTheme.shapes.medium)
            .background(MaterialTheme.colorScheme.errorContainer)
            .semantics { liveRegion = LiveRegionMode.Polite }
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            Icons.Default.ErrorOutline,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.onErrorContainer,
            modifier = Modifier.size(20.dp)
        )
        Spacer(Modifier.width(10.dp))
        Text(
            message,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onErrorContainer
        )
    }
}
