package com.wisekoin.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.outlined.AccountBalance
import androidx.compose.material.icons.outlined.AccountBalanceWallet
import androidx.compose.material.icons.outlined.CreditCard
import androidx.compose.material.icons.outlined.Payments
import androidx.compose.material.icons.outlined.PhoneAndroid
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.draw.clip
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.wisekoin.R
import com.wisekoin.data.model.WalletResponseDto
import com.wisekoin.ui.components.*
import com.wisekoin.ui.theme.*
import com.wisekoin.util.TransactionTime
import com.wisekoin.viewmodel.WalletViewModel
import java.math.BigDecimal

@Composable
fun OverviewScreen(
    userName: String = "Guest",
    isLoggedIn: Boolean = false,
    walletViewModel: WalletViewModel,
    onNavigateToAddTransaction: () -> Unit,
    onSeeAllTransactions: () -> Unit,
    onNotificationsClick: () -> Unit = {},
    onProfileClick: () -> Unit = {},
    onLoginRequired: () -> Unit = onProfileClick
) {
    val currencyCode = LocalCurrencyCode.current
    val state by walletViewModel.uiState.collectAsStateWithLifecycle()
    var showCreateWalletDialog by rememberSaveable { mutableStateOf(false) }
    var selectedWallet by remember { mutableStateOf<WalletResponseDto?>(null) }
    var selectedTransaction by remember { mutableStateOf<Transaction?>(null) }

    LaunchedEffect(isLoggedIn) {
        if (isLoggedIn) {
            walletViewModel.refreshAll()
        }
    }

    val displayBalance = if (isLoggedIn)
        state.totalBalance.formatCurrency(currencyCode)
    else BigDecimal.ZERO.formatCurrency(currencyCode)

    val displayIncome = if (isLoggedIn)
        state.currentMonthIncome.formatCurrency(currencyCode)
    else BigDecimal.ZERO.formatCurrency(currencyCode)

    val displayExpense = if (isLoggedIn)
        state.currentMonthExpense.formatCurrency(currencyCode)
    else BigDecimal.ZERO.formatCurrency(currencyCode)

    val transferLabel = stringResource(R.string.transfer)
    val savingsGoalLabel = stringResource(R.string.savings_goal)
    val displayTransactions = if (isLoggedIn) {
        state.recentTransactions.map { tx ->
            val categoryLabel = tx.category?.name
                ?: tx.goal?.let { savingsGoalLabel }
                ?: transferLabel
            val isExpense = tx.type != "INCOME"
            Transaction(
                id = tx.id.toString(),
                title = tx.note ?: tx.goal?.name ?: categoryLabel,
                category = categoryLabel,
                amount = if (isExpense) {
                    "-${tx.amount.formatCurrencyValue(currencyCode)} $currencyCode"
                } else {
                    "+${tx.amount.formatCurrencyValue(currencyCode)} $currencyCode"
                },
                isExpense = isExpense,
                time = TransactionTime.formatDisplayDate(tx.transactionDate),
                iconBgColor = if (isExpense) PeachDark else MintDark,
                rawAmount = tx.amount,
                note = tx.note,
                editable = tx.category != null && tx.goal == null && tx.debt == null && tx.type in setOf("INCOME", "EXPENSE"),
                walletName = tx.wallet.name
            )
        }
    } else emptyList()

    Scaffold(
        containerColor = CandyBg,
        topBar = {
            Column(
                modifier = Modifier.padding(horizontal = 20.dp, vertical = 12.dp)
            ) {
                AppTopBar(
                    onNotificationClick = onNotificationsClick,
                    onProfileClick = onProfileClick,
                )
            }
        }
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding),
            contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 4.dp, bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(20.dp)
        ) {
            item {
                Column {
                    Text(
                        text = if (isLoggedIn) {
                            stringResource(R.string.welcome_back)
                        } else {
                            stringResource(R.string.hello)
                        },
                        style = MaterialTheme.typography.bodyMedium,
                        color = TextLight
                    )
                    Text(
                        text = if (isLoggedIn) userName else stringResource(R.string.guest),
                        style = MaterialTheme.typography.headlineSmall,
                        color = TextDark,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            state.error?.let { message ->
                item {
                    NetworkErrorBanner(message = message, onRetry = walletViewModel::refreshAll)
                }
            }

            item {
                TotalBalanceCard(
                    balance = displayBalance,
                    income = displayIncome,
                    expense = displayExpense
                )
            }

            item {
                Button(
                    onClick = onNavigateToAddTransaction,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(56.dp),
                    shape = MaterialTheme.shapes.large
                ) {
                    Icon(Icons.Default.Add, contentDescription = null)
                    Spacer(Modifier.width(8.dp))
                    Text(
                        stringResource(R.string.add_transaction),
                        style = MaterialTheme.typography.titleMedium
                    )
                }
            }

            item {
                WalletOverviewSection(
                    wallets = if (isLoggedIn) state.wallets else emptyList(),
                    isLoading = isLoggedIn && state.isLoading,
                    isLoggedIn = isLoggedIn,
                    onAddWallet = {
                        if (isLoggedIn) showCreateWalletDialog = true else onLoginRequired()
                    },
                    onWalletClick = { selectedWallet = it }
                )
            }

            item {
                CashFlowCard(stats = if (isLoggedIn) state.monthlyStats else emptyList())
            }

            item {
                RecentTransactionsSection(
                    transactions = displayTransactions,
                    onSeeAll = onSeeAllTransactions,
                    onTransactionClick = { selectedTransaction = it }
                )
            }
        }
    }

    if (showCreateWalletDialog) {
        OverviewCreateWalletDialog(
            isSubmitting = state.isCreatingWallet,
            submissionFailed = state.walletCreationFailed,
            onDismiss = {
                walletViewModel.clearWalletCreationError()
                showCreateWalletDialog = false
            },
            onCreate = { name, type, balance ->
                walletViewModel.createWallet(name, type, balance) {
                    showCreateWalletDialog = false
                }
            }
        )
    }

    selectedTransaction?.let { transaction ->
        TransactionDetailsSheet(
            transaction = transaction,
            walletName = transaction.walletName,
            isSaving = state.mutatingTransactionId == transaction.id.toLongOrNull(),
            errorMessage = state.transactionMutationError,
            onDismiss = {
                walletViewModel.clearTransactionMutationError()
                selectedTransaction = null
            },
            onSave = { amount, note ->
                walletViewModel.updateTransaction(transaction.id.toLong(), amount, note) {
                    selectedTransaction = null
                }
            },
            onDelete = {
                walletViewModel.deleteTransaction(transaction.id.toLong()) {
                    selectedTransaction = null
                }
            }
        )
    }

    selectedWallet?.let { wallet ->
        WalletDetailsDialog(
            wallet = wallet,
            isDeleting = state.deletingWalletId == wallet.id,
            errorMessage = state.walletMutationError,
            onDismiss = {
                walletViewModel.clearWalletMutationError()
                selectedWallet = null
            },
            onDelete = {
                walletViewModel.deleteWallet(wallet.id) { selectedWallet = null }
            }
        )
    }
}

@Composable
private fun WalletOverviewSection(
    wallets: List<WalletResponseDto>,
    isLoading: Boolean,
    isLoggedIn: Boolean,
    onAddWallet: () -> Unit,
    onWalletClick: (WalletResponseDto) -> Unit
) {
    val currencyCode = LocalCurrencyCode.current
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = stringResource(R.string.wallets_title),
                modifier = Modifier
                    .weight(1f)
                    .semantics { heading() },
                style = MaterialTheme.typography.titleLarge,
                color = TextDark
            )
            Spacer(Modifier.width(12.dp))
            FilledTonalButton(
                onClick = onAddWallet,
                modifier = Modifier.heightIn(min = 48.dp),
                contentPadding = PaddingValues(start = 12.dp, end = 16.dp)
            ) {
                Icon(
                    Icons.Default.Add,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(Modifier.width(6.dp))
                Text(stringResource(R.string.add_wallet))
            }
        }
        when {
            isLoading && wallets.isEmpty() -> Box(
                modifier = Modifier.fillMaxWidth().height(92.dp),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator(modifier = Modifier.size(24.dp))
            }
            wallets.isEmpty() -> WiseKoinCard(
                modifier = Modifier.fillMaxWidth(),
                onClick = onAddWallet
            ) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(40.dp)
                            .clip(MaterialTheme.shapes.small)
                            .background(MaterialTheme.colorScheme.primaryContainer),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            Icons.Outlined.AccountBalanceWallet,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onPrimaryContainer
                        )
                    }
                    Spacer(Modifier.width(14.dp))
                    Text(
                        text = if (isLoggedIn) {
                            stringResource(R.string.wallets_empty)
                        } else {
                            stringResource(R.string.wallets_guest_prompt)
                        },
                        style = MaterialTheme.typography.bodyMedium,
                        color = TextLight,
                        modifier = Modifier.weight(1f)
                    )
                }
            }
            else -> LazyRow(
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                contentPadding = PaddingValues(vertical = 2.dp)
            ) {
                items(wallets, key = { it.id }) { wallet ->
                    WiseKoinCard(
                        modifier = Modifier.width(200.dp),
                        onClick = { onWalletClick(wallet) }
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Box(
                                    modifier = Modifier
                                        .size(36.dp)
                                        .clip(MaterialTheme.shapes.small)
                                        .background(MaterialTheme.colorScheme.primaryContainer),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        walletTypeIcon(wallet.type),
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.onPrimaryContainer,
                                        modifier = Modifier.size(20.dp)
                                    )
                                }
                                Spacer(Modifier.width(10.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        wallet.name,
                                        style = MaterialTheme.typography.titleSmall,
                                        color = TextDark,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Text(
                                        stringResource(walletTypeLabel(wallet.type)),
                                        style = MaterialTheme.typography.bodySmall,
                                        color = TextLight,
                                        maxLines = 1
                                    )
                                }
                            }
                            Text(
                                wallet.balance.formatCurrency(currencyCode),
                                style = MaterialTheme.typography.titleLarge,
                                color = TextDark,
                                maxLines = 2
                            )
                        }
                    }
                }
            }
        }
    }
}

private fun walletTypeIcon(type: String) = when (type) {
    "BANK" -> Icons.Outlined.AccountBalance
    "E_WALLET" -> Icons.Outlined.PhoneAndroid
    "CREDIT_CARD" -> Icons.Outlined.CreditCard
    else -> Icons.Outlined.Payments
}

@Composable
private fun WalletDetailsDialog(
    wallet: WalletResponseDto,
    isDeleting: Boolean,
    errorMessage: String?,
    onDismiss: () -> Unit,
    onDelete: () -> Unit
) {
    val currencyCode = LocalCurrencyCode.current
    var confirmDelete by rememberSaveable(wallet.id) { mutableStateOf(false) }
    AlertDialog(
        onDismissRequest = { if (!isDeleting) onDismiss() },
        title = { Text(stringResource(R.string.wallet_details), fontWeight = FontWeight.Bold) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text(wallet.name, style = MaterialTheme.typography.titleLarge, color = TextDark)
                Text(
                    wallet.balance.formatCurrency(currencyCode),
                    style = MaterialTheme.typography.headlineSmall
                )
                Text(stringResource(walletTypeLabel(wallet.type)), color = TextLight)
                errorMessage?.let {
                    Text(it, color = MaterialTheme.colorScheme.error, fontSize = 12.sp)
                }
                if (confirmDelete) {
                    Text(
                        stringResource(R.string.delete_wallet_confirmation, wallet.name),
                        color = MaterialTheme.colorScheme.error,
                        style = MaterialTheme.typography.bodyMedium
                    )
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (confirmDelete) onDelete() else confirmDelete = true
                },
                enabled = !isDeleting,
                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error)
            ) {
                if (isDeleting) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(18.dp),
                        color = OnAccent,
                        strokeWidth = 2.dp
                    )
                } else {
                    Icon(Icons.Default.Delete, contentDescription = null)
                    Spacer(Modifier.width(6.dp))
                    Text(stringResource(R.string.delete_wallet))
                }
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss, enabled = !isDeleting) {
                Text(stringResource(R.string.cancel))
            }
        }
    )
}

@Composable
private fun OverviewCreateWalletDialog(
    isSubmitting: Boolean,
    submissionFailed: Boolean,
    onDismiss: () -> Unit,
    onCreate: (String, String, BigDecimal) -> Unit
) {
    val currencyCode = LocalCurrencyCode.current
    var name by rememberSaveable { mutableStateOf("") }
    var selectedType by rememberSaveable { mutableStateOf("CASH") }
    var initialBalance by rememberSaveable { mutableStateOf("") }
    var validationError by rememberSaveable { mutableStateOf<Int?>(null) }
    val walletTypes = listOf("CASH", "BANK", "E_WALLET", "CREDIT_CARD")

    AlertDialog(
        onDismissRequest = { if (!isSubmitting) onDismiss() },
        title = { Text(stringResource(R.string.create_wallet_title), fontWeight = FontWeight.Bold) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                OutlinedTextField(
                    value = name,
                    onValueChange = {
                        name = it
                        validationError = null
                    },
                    label = { Text(stringResource(R.string.wallet_name)) },
                    singleLine = true,
                    enabled = !isSubmitting,
                    isError = validationError == R.string.wallet_name_required,
                    modifier = Modifier.fillMaxWidth()
                )
                Text(
                    stringResource(R.string.wallet_type),
                    style = MaterialTheme.typography.labelMedium,
                    color = TextLight
                )
                walletTypes.chunked(2).forEach { rowTypes ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        rowTypes.forEach { type ->
                            val selected = selectedType == type
                            Button(
                                onClick = { selectedType = type },
                                enabled = !isSubmitting,
                                modifier = Modifier
                                    .weight(1f)
                                    .heightIn(min = 48.dp)
                                    .semantics { this.selected = selected },
                                shape = RoundedCornerShape(12.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = if (selected) {
                                        MaterialTheme.colorScheme.primary
                                    } else {
                                        MaterialTheme.colorScheme.surfaceContainerHighest
                                    },
                                    contentColor = if (selected) {
                                        MaterialTheme.colorScheme.onPrimary
                                    } else {
                                        MaterialTheme.colorScheme.onSurface
                                    }
                                ),
                                contentPadding = PaddingValues(horizontal = 6.dp)
                            ) {
                                Text(
                                    stringResource(walletTypeLabel(type)),
                                    fontSize = 13.sp,
                                    textAlign = TextAlign.Center,
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }
                }
                OutlinedTextField(
                    value = initialBalance,
                    onValueChange = {
                        initialBalance = formatAmount(it, currencyCode)
                        validationError = null
                    },
                    label = { Text(stringResource(R.string.initial_balance_vnd, currencyCode)) },
                    singleLine = true,
                    enabled = !isSubmitting,
                    isError = validationError == R.string.invalid_initial_balance,
                    keyboardOptions = KeyboardOptions(
                        keyboardType = if (
                            com.wisekoin.util.MoneyFormatter.currencyScale(currencyCode) == 0
                        ) {
                            KeyboardType.Number
                        } else {
                            KeyboardType.Decimal
                        }
                    ),
                    modifier = Modifier.fillMaxWidth()
                )
                validationError?.let {
                    Text(stringResource(it), color = MaterialTheme.colorScheme.error, fontSize = 12.sp)
                }
                if (submissionFailed) {
                    Text(
                        stringResource(R.string.wallet_creation_failed),
                        color = MaterialTheme.colorScheme.error,
                        fontSize = 12.sp
                    )
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val balance = com.wisekoin.util.MoneyFormatter.parse(
                        initialBalance,
                        currencyCode
                    )
                        ?: BigDecimal.ZERO.takeIf { initialBalance.isBlank() }
                    when {
                        name.isBlank() -> validationError = R.string.wallet_name_required
                        balance == null || balance < BigDecimal.ZERO ->
                            validationError = R.string.invalid_initial_balance
                        else -> onCreate(name.trim(), selectedType, balance)
                    }
                },
                enabled = !isSubmitting,
                colors = ButtonDefaults.buttonColors(containerColor = PrimaryRed)
            ) {
                if (isSubmitting) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(18.dp),
                        color = OnAccent,
                        strokeWidth = 2.dp
                    )
                } else {
                    Text(stringResource(R.string.create))
                }
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss, enabled = !isSubmitting) {
                Text(stringResource(R.string.cancel))
            }
        }
    )
}

private fun walletTypeLabel(type: String): Int = when (type) {
    "BANK" -> R.string.wallet_type_bank
    "E_WALLET" -> R.string.wallet_type_e_wallet
    "CREDIT_CARD" -> R.string.wallet_type_credit_card
    else -> R.string.wallet_type_cash
}
