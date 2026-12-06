package com.wisekoin.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.TrendingDown
import androidx.compose.material.icons.automirrored.filled.TrendingUp
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.AccountBalanceWallet
import androidx.compose.material.icons.outlined.Handshake
import androidx.compose.material.icons.outlined.Notifications
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Payments
import androidx.compose.material.icons.outlined.PieChart
import androidx.compose.material.icons.outlined.Savings
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.remember
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.wisekoin.R
import com.wisekoin.data.model.MonthlyStatsDto
import com.wisekoin.ui.theme.*
import com.wisekoin.util.MoneyFormatter
import java.math.BigDecimal
import java.math.RoundingMode
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.format.TextStyle
import java.util.Locale

data class Transaction(
    val id: String,
    val title: String,
    val category: String,
    val amount: String,
    val isExpense: Boolean,
    val time: String,
    val iconBgColor: Color,
    /** Raw values for editing; only plain income/expense entries are editable. */
    val rawAmount: BigDecimal? = null,
    val note: String? = null,
    val editable: Boolean = false,
    val walletName: String = ""
)

data class DailyExpense(
    val day: Int,
    val expense: BigDecimal,
    val income: BigDecimal = BigDecimal.ZERO
)

data class WeeklyExpense(
    val dayOfWeek: Int,
    val expense: BigDecimal,
    val income: BigDecimal = BigDecimal.ZERO
)

val LocalCurrencyCode = staticCompositionLocalOf {
    MoneyFormatter.DEFAULT_CURRENCY_CODE
}

fun BigDecimal.formatCurrency(currencyCode: String): String {
    return MoneyFormatter.format(this, currencyCode)
}

fun Long.formatCurrency(currencyCode: String): String =
    BigDecimal.valueOf(this).formatCurrency(currencyCode)

fun BigDecimal.formatCurrencyValue(currencyCode: String): String = MoneyFormatter.format(
    amount = this,
    currencyCode = currencyCode,
    includeCurrencyCode = false
)

fun formatAmount(
    raw: String,
    currencyCode: String = MoneyFormatter.DEFAULT_CURRENCY_CODE
): String {
    return MoneyFormatter.formatInput(raw, currencyCode)
}

fun formatTransactionDate(dateMillis: Long?, hour: Int, minute: Int): String {
    val base = if (dateMillis != null) {
        LocalDate.ofEpochDay(dateMillis / 86400000)
    } else {
        LocalDate.now()
    }
    return base.atTime(hour, minute, 0)
        .format(java.time.format.DateTimeFormatter.ISO_LOCAL_DATE_TIME)
}

@Composable
fun WiseKoinTopBar(
    userName: String = "Guest",
    onNotificationClick: () -> Unit = {},
    onProfileClick: () -> Unit = {},
    onBackClick: (() -> Unit)? = null
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 12.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically
        ) {
            if (onBackClick != null) {
                IconButton(onClick = onBackClick) {
                    Icon(
                        Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = stringResource(R.string.back),
                        tint = TextDark
                    )
                }
                Spacer(modifier = Modifier.width(4.dp))
            }
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .clip(CircleShape)
                    .clickable(role = Role.Button) { onProfileClick() }
            ) {
                Box(
                    modifier = Modifier
                        .size(44.dp)
                        .clip(CircleShape)
                        .background(PrimaryRed),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        Icons.Default.Person,
                        contentDescription = stringResource(R.string.user_avatar),
                        tint = OnAccent
                    )
                }
                Spacer(modifier = Modifier.width(12.dp))
                Column {
                    Text(
                        text = if (userName == stringResource(R.string.guest)) {
                            stringResource(R.string.hello)
                        } else {
                            stringResource(R.string.welcome_back)
                        },
                        fontSize = 12.sp,
                        color = TextLight,
                        fontWeight = FontWeight.Medium
                    )
                    Text(
                        text = userName,
                        fontSize = 18.sp,
                        color = TextDark,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }

        Box(
            modifier = Modifier
                .size(48.dp)
                .neomorphicBox(cornerRadius = 22.dp)
                .clip(CircleShape)
                .background(CandyBg)
                .clickable(role = Role.Button) { onNotificationClick() },
            contentAlignment = Alignment.Center
        ) {
            Icon(
                Icons.Default.Notifications,
                contentDescription = stringResource(R.string.notifications),
                tint = TextDark
            )
        }
    }
}

// Top bar: brand mark on the left, notifications and profile on the right.
@Composable
fun AppTopBar(
    onNotificationClick: () -> Unit = {},
    onProfileClick: () -> Unit = {}
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                modifier = Modifier
                    .size(36.dp)
                    .clip(RoundedCornerShape(11.dp))
                    .background(MaterialTheme.colorScheme.primary),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Outlined.Savings,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onPrimary,
                    modifier = Modifier.size(20.dp)
                )
            }
            Spacer(modifier = Modifier.width(10.dp))
            Text(
                text = stringResource(R.string.app_name),
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.ExtraBold,
                color = MaterialTheme.colorScheme.onBackground
            )
        }

        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            FilledTonalIconButton(
                onClick = onNotificationClick,
                colors = IconButtonDefaults.filledTonalIconButtonColors(
                    containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
                    contentColor = MaterialTheme.colorScheme.onSurface
                ),
                modifier = Modifier.size(48.dp)
            ) {
                Icon(
                    imageVector = Icons.Outlined.Notifications,
                    contentDescription = stringResource(R.string.notifications),
                    modifier = Modifier.size(22.dp)
                )
            }
            FilledTonalIconButton(
                onClick = onProfileClick,
                colors = IconButtonDefaults.filledTonalIconButtonColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer,
                    contentColor = MaterialTheme.colorScheme.onPrimaryContainer
                ),
                modifier = Modifier.size(48.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.Person,
                    contentDescription = stringResource(R.string.profile),
                    modifier = Modifier.size(24.dp)
                )
            }
        }
    }
}


@Composable
fun TotalBalanceCard(
    balance: String = "24,500,000 VND",
    income: String = "15.2M",
    expense: String = "8.4M"
) {
    val palette = WiseKoinTheme.palette
    val heroColor = if (palette.isDark) {
        MaterialTheme.colorScheme.primaryContainer
    } else {
        MaterialTheme.colorScheme.primary
    }
    val onHero = if (palette.isDark) {
        MaterialTheme.colorScheme.onPrimaryContainer
    } else {
        MaterialTheme.colorScheme.onPrimary
    }
    val heroGradient = androidx.compose.ui.graphics.Brush.linearGradient(
        listOf(heroColor, lerp(heroColor, Color.Black, if (palette.isDark) 0.25f else 0.28f))
    )
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(MaterialTheme.shapes.extraLarge)
            .background(heroGradient)
            .semantics(mergeDescendants = true) {}
    ) {
        CompositionLocalProvider(LocalContentColor provides onHero) {
        Column(modifier = Modifier.padding(horizontal = 22.dp, vertical = 22.dp)) {
            Text(
                text = stringResource(R.string.total_balance),
                style = MaterialTheme.typography.labelLarge,
                color = onHero.copy(alpha = 0.8f)
            )
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = balance,
                style = MaterialTheme.typography.headlineLarge,
                fontSize = if (balance.length > 18) 26.sp else 32.sp,
                lineHeight = 40.sp,
                maxLines = 1,
                softWrap = false,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(modifier = Modifier.height(18.dp))

            BoxWithConstraints(Modifier.fillMaxWidth()) {
                val stackStatistics = maxWidth < 260.dp || LocalDensity.current.fontScale >= 1.3f
                if (stackStatistics) {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        BalanceStatistic(
                            label = stringResource(R.string.income),
                            amount = income,
                            isIncome = true,
                            onHero = onHero,
                            modifier = Modifier.fillMaxWidth()
                        )
                        BalanceStatistic(
                            label = stringResource(R.string.expense),
                            amount = expense,
                            isIncome = false,
                            onHero = onHero,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                } else {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        BalanceStatistic(
                            label = stringResource(R.string.income),
                            amount = income,
                            isIncome = true,
                            onHero = onHero,
                            modifier = Modifier.weight(1f)
                        )
                        BalanceStatistic(
                            label = stringResource(R.string.expense),
                            amount = expense,
                            isIncome = false,
                            onHero = onHero,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }
        }
    }
}
}

@Composable
fun NetworkErrorBanner(message: String, onRetry: () -> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.errorContainer,
            contentColor = MaterialTheme.colorScheme.onErrorContainer
        ),
        shape = MaterialTheme.shapes.medium
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(start = 16.dp, end = 4.dp, top = 6.dp, bottom = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Icon(Icons.Default.ErrorOutline, contentDescription = null, modifier = Modifier.size(20.dp))
            Text(
                text = message,
                style = MaterialTheme.typography.bodyMedium,
                modifier = Modifier.weight(1f)
            )
            TextButton(
                onClick = onRetry,
                colors = ButtonDefaults.textButtonColors(
                    contentColor = MaterialTheme.colorScheme.onErrorContainer
                )
            ) {
                Text(stringResource(R.string.retry))
            }
        }
    }
}

@Composable
private fun BalanceStatistic(
    label: String,
    amount: String,
    isIncome: Boolean,
    onHero: Color,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .clip(MaterialTheme.shapes.medium)
            .background(onHero.copy(alpha = 0.12f))
            .padding(horizontal = 12.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(32.dp)
                .clip(CircleShape)
                .background(onHero.copy(alpha = 0.16f)),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = if (isIncome) {
                    Icons.Default.ArrowDownward
                } else {
                    Icons.Default.ArrowUpward
                },
                contentDescription = null,
                tint = onHero,
                modifier = Modifier.size(18.dp)
            )
        }
        Spacer(modifier = Modifier.width(10.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(label, style = MaterialTheme.typography.labelMedium, color = onHero.copy(alpha = 0.8f))
            Text(
                text = amount,
                style = MaterialTheme.typography.titleSmall,
                color = onHero,
                maxLines = 2,
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}

private data class ChartBarItem(
    val label: String,
    val income: BigDecimal,
    val expense: BigDecimal
)

@Composable
fun CashFlowCard(
    stats: List<MonthlyStatsDto> = emptyList(),
    dailyData: List<DailyExpense> = emptyList(),
    weeklyData: List<WeeklyExpense> = emptyList(),
    periodLabel: String = "This Year",
    groupStatsByYear: Boolean = false
) {
    val isMonthly = stats.isNotEmpty() && !groupStatsByYear
    val isDaily = dailyData.isNotEmpty()
    val isWeekly = weeklyData.isNotEmpty()

    // 1. Chuẩn hóa tất cả các nguồn dữ liệu về một danh sách ChartBarItem thống nhất
    val chartItems = remember(stats, dailyData, weeklyData, periodLabel) {
        when {
            isWeekly -> {
                val weekDays = DayOfWeek.entries.map {
                    it.getDisplayName(TextStyle.SHORT, Locale.getDefault())
                }
                (1..7).map { dow ->
                    val exp = weeklyData.find { it.dayOfWeek == dow }?.expense ?: BigDecimal.ZERO
                    val income = weeklyData.find { it.dayOfWeek == dow }?.income ?: BigDecimal.ZERO
                    ChartBarItem(weekDays[dow - 1], income, exp)
                }
            }
            isDaily -> {
                val daysInMonth = LocalDate.now().lengthOfMonth()
                (1..daysInMonth).map { d ->
                    val exp = dailyData.find { it.day == d }?.expense ?: BigDecimal.ZERO
                    val income = dailyData.find { it.day == d }?.income ?: BigDecimal.ZERO
                    ChartBarItem("%02d".format(d), income, exp)
                }
            }
            isMonthly -> {
                stats.map { stat ->
                    ChartBarItem(
                        label = stat.month.takeIf { it in 1..12 }?.toString().orEmpty(),
                        income = stat.totalIncome ?: BigDecimal.ZERO,
                        expense = stat.totalExpense ?: BigDecimal.ZERO
                    )
                }
            }
            groupStatsByYear -> {
                val yearGrouped = stats.groupBy { it.year }
                yearGrouped.keys.sorted().map { year ->
                    val totalIncome = yearGrouped[year]
                        ?.mapNotNull { it.totalIncome }
                        ?.fold(BigDecimal.ZERO, BigDecimal::add) ?: BigDecimal.ZERO
                    val totalExpense = yearGrouped[year]
                        ?.mapNotNull { it.totalExpense }
                        ?.fold(BigDecimal.ZERO, BigDecimal::add) ?: BigDecimal.ZERO
                    ChartBarItem(year.toString(), totalIncome, totalExpense)
                }
            }
            else -> {
                (1..12).map { month ->
                    ChartBarItem(month.toString(), BigDecimal.ZERO, BigDecimal.ZERO)
                }
            }
        }
    }

    val maxAmount = chartItems.maxOfOrNull { maxOf(it.income, it.expense) } ?: BigDecimal.ONE

    val hasData = maxAmount > BigDecimal.ZERO
    val incomeColor = WiseKoinTheme.palette.income
    val expenseColor = WiseKoinTheme.palette.expense
    WiseKoinCard(modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(20.dp)) {
            // Header
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = stringResource(R.string.cash_flow),
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    color = TextDark
                )
                Text(
                    text = periodLabel,
                    fontSize = 12.sp,
                    color = TextLight,
                    fontWeight = FontWeight.Bold
                )
            }

            Spacer(modifier = Modifier.height(10.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.End,
                verticalAlignment = Alignment.CenterVertically
            ) {
                CashFlowLegend(color = incomeColor, label = stringResource(R.string.income))
                Spacer(Modifier.width(14.dp))
                CashFlowLegend(color = expenseColor, label = stringResource(R.string.expense))
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Bar Chart Area
            val rowModifier = if (isDaily) {
                // Với tháng 30-31 ngày, cho phép cuộn ngang để không bị méo/tràn
                Modifier
                    .fillMaxWidth()
                    .height(120.dp)
                    .horizontalScroll(rememberScrollState())
            } else {
                Modifier
                    .fillMaxWidth()
                    .height(120.dp)
            }

            if (!hasData) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(120.dp)
                        .clip(MaterialTheme.shapes.medium)
                        .background(MaterialTheme.colorScheme.surfaceContainer),
                    contentAlignment = Alignment.Center
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.padding(horizontal = 16.dp)
                    ) {
                        Icon(
                            Icons.Outlined.PieChart,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(Modifier.width(8.dp))
                        Text(
                            stringResource(R.string.cash_flow_empty),
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            } else Row(
                modifier = rowModifier,
                horizontalArrangement = if (isDaily) Arrangement.spacedBy(10.dp) else Arrangement.SpaceEvenly,
                verticalAlignment = Alignment.Bottom
            ) {
                chartItems.forEach { item ->
                    val incomeRatio = chartHeightRatio(item.income, maxAmount)
                    val expenseRatio = chartHeightRatio(item.expense, maxAmount)

                    val itemModifier = if (isDaily) {
                        Modifier.fillMaxHeight().width(32.dp)
                    } else {
                        Modifier.fillMaxHeight().weight(1f)
                    }
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = itemModifier
                    ) {
                        Row(
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(3.dp, Alignment.CenterHorizontally),
                            verticalAlignment = Alignment.Bottom
                        ) {
                            CashFlowBar(incomeRatio, incomeColor)
                            CashFlowBar(expenseRatio, expenseColor)
                        }

                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = item.label,
                            fontSize = 10.sp,
                            color = TextLight,
                            fontWeight = FontWeight.Medium,
                            maxLines = 1,
                            softWrap = false,
                            overflow = TextOverflow.Clip,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun CashFlowLegend(color: Color, label: String) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Box(Modifier.size(9.dp).clip(CircleShape).background(color))
        Spacer(Modifier.width(5.dp))
        Text(label, fontSize = 11.sp, color = TextLight, fontWeight = FontWeight.Medium)
    }
}

@Composable
private fun RowScope.CashFlowBar(heightRatio: Float, color: Color) {
    Box(
        modifier = Modifier
            .width(8.dp)
            .fillMaxHeight(heightRatio.coerceAtLeast(0.02f))
            .clip(RoundedCornerShape(8.dp))
            .background(if (heightRatio > 0f) color else Color.Transparent)
    )
}

private fun chartHeightRatio(amount: BigDecimal, maxAmount: BigDecimal): Float =
    if (maxAmount > BigDecimal.ZERO) {
        amount.divide(maxAmount, 4, RoundingMode.HALF_UP).toFloat().coerceIn(0f, 1f)
    } else {
        0f
    }

@Composable
fun RecentTransactionsSection(
    transactions: List<Transaction>,
    onSeeAll: () -> Unit,
    onTransactionClick: ((Transaction) -> Unit)? = null
) {
    Column {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = stringResource(R.string.recent_transactions),
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.onBackground,
                modifier = Modifier.semantics { heading() }
            )
            if (transactions.isNotEmpty()) {
                TextButton(onClick = onSeeAll) {
                    Text(stringResource(R.string.see_all))
                }
            }
        }
        Spacer(modifier = Modifier.height(8.dp))

        if (transactions.isEmpty()) {
            EmptyStateCard(
                icon = Icons.Default.ReceiptLong,
                title = stringResource(R.string.recent_transactions_empty),
                message = stringResource(R.string.recent_transactions_empty_subtitle)
            )
        } else {
            WiseKoinCard(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(vertical = 6.dp)) {
                    transactions.forEachIndexed { index, transaction ->
                        TransactionListRow(
                            transaction,
                            onClick = onTransactionClick?.takeIf { transaction.editable }
                                ?.let { handler -> { handler(transaction) } }
                        )
                        if (index < transactions.lastIndex) {
                            HorizontalDivider(
                                modifier = Modifier.padding(start = 72.dp, end = 16.dp),
                                color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f)
                            )
                        }
                    }
                }
            }
        }
    }
}

/** Standalone transaction card used by full transaction lists. */
@Composable
fun TransactionRowItem(transaction: Transaction, onClick: (() -> Unit)? = null) {
    WiseKoinCard(modifier = Modifier.fillMaxWidth()) {
        TransactionListRow(transaction, onClick = onClick?.takeIf { transaction.editable })
    }
}

/**
 * One transaction line. The amount is never truncated: the title and subtitle give up
 * space first so the figure a user is looking for stays fully readable at large text sizes.
 */
@Composable
fun TransactionListRow(transaction: Transaction, onClick: (() -> Unit)? = null) {
    val palette = WiseKoinTheme.palette
    val accent = if (transaction.isExpense) palette.expense else palette.income
    val container = if (transaction.isExpense) palette.expenseContainer else palette.incomeContainer
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .then(
                if (onClick != null) {
                    Modifier.clickable(role = Role.Button, onClick = onClick)
                } else {
                    Modifier.semantics(mergeDescendants = true) {}
                }
            )
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(42.dp)
                .clip(MaterialTheme.shapes.small)
                .background(container),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                if (transaction.isExpense) Icons.Default.ArrowUpward else Icons.Default.ArrowDownward,
                contentDescription = null,
                tint = accent,
                modifier = Modifier.size(20.dp)
            )
        }
        Spacer(modifier = Modifier.width(14.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                transaction.title,
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            val subtitle = if (transaction.category.equals(transaction.title, ignoreCase = true)) {
                transaction.time
            } else {
                "${transaction.category} \u2022 ${transaction.time}"
            }
            Text(
                subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
        Spacer(modifier = Modifier.width(12.dp))
        Text(
            transaction.amount,
            style = MaterialTheme.typography.titleSmall,
            color = if (transaction.isExpense) MaterialTheme.colorScheme.onSurface else accent,
            maxLines = 1,
            softWrap = false,
            textAlign = TextAlign.End
        )
    }
}

/** Raised card surface shared by every screen. */
@Composable
fun WiseKoinCard(
    modifier: Modifier = Modifier,
    onClick: (() -> Unit)? = null,
    content: @Composable ColumnScope.() -> Unit
) {
    val palette = WiseKoinTheme.palette
    val shape = MaterialTheme.shapes.large
    val border = if (palette.isDark) {
        androidx.compose.foundation.BorderStroke(1.dp, palette.cardBorder)
    } else {
        null
    }
    val elevation = CardDefaults.cardElevation(defaultElevation = if (palette.isDark) 0.dp else 1.dp)
    val colors = CardDefaults.cardColors(
        containerColor = palette.card,
        contentColor = MaterialTheme.colorScheme.onSurface
    )
    if (onClick != null) {
        Card(onClick = onClick, modifier = modifier, shape = shape, colors = colors, elevation = elevation, border = border, content = content)
    } else {
        Card(modifier = modifier, shape = shape, colors = colors, elevation = elevation, border = border, content = content)
    }
}

/** Friendly empty state with an icon, a title, a short explanation, and an optional action. */
@Composable
fun EmptyStateCard(
    icon: ImageVector,
    title: String,
    message: String,
    modifier: Modifier = Modifier,
    actionLabel: String? = null,
    onAction: (() -> Unit)? = null
) {
    WiseKoinCard(modifier = modifier.fillMaxWidth()) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 24.dp, vertical = 28.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Box(
                modifier = Modifier
                    .size(56.dp)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.primaryContainer),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    icon,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onPrimaryContainer,
                    modifier = Modifier.size(26.dp)
                )
            }
            Spacer(Modifier.height(14.dp))
            Text(
                title,
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface,
                textAlign = TextAlign.Center
            )
            Spacer(Modifier.height(4.dp))
            Text(
                message,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center
            )
            if (actionLabel != null && onAction != null) {
                Spacer(Modifier.height(16.dp))
                Button(onClick = onAction) {
                    Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text(actionLabel)
                }
            }
        }
    }
}

// -------------------------------------------------------------
// Bottom navigation: Material 3 NavigationBar with selection semantics,
// a pill indicator, and automatic gesture-navigation insets.
// -------------------------------------------------------------
private data class NavigationTabItem(
    val route: String,
    val label: String,
    val icon: ImageVector,
    val selectedIcon: ImageVector
)

@Suppress("UNUSED_PARAMETER")
@Composable
fun WiseKoinBottomBar(
    currentRoute: String,
    onNavigate: (String) -> Unit,
    showFab: Boolean = false
) {
    val items = listOf(
        NavigationTabItem("overview", stringResource(R.string.overview), Icons.Outlined.Home, Icons.Filled.Home),
        NavigationTabItem("expenses", stringResource(R.string.expenses), Icons.Outlined.Payments, Icons.Filled.Payments),
        NavigationTabItem("savings", stringResource(R.string.savings), Icons.Outlined.Savings, Icons.Filled.Savings),
        NavigationTabItem("debt", stringResource(R.string.debt), Icons.Outlined.Handshake, Icons.Filled.Handshake)
    )
    NavigationBar(
        containerColor = MaterialTheme.colorScheme.surfaceContainer,
        tonalElevation = 0.dp
    ) {
        items.forEach { item ->
            val selected = currentRoute.equals(item.route, ignoreCase = true)
            NavigationBarItem(
                selected = selected,
                onClick = { if (!selected) onNavigate(item.route) },
                icon = {
                    Icon(
                        imageVector = if (selected) item.selectedIcon else item.icon,
                        contentDescription = null
                    )
                },
                label = {
                    Text(
                        item.label,
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = if (selected) FontWeight.Bold else FontWeight.SemiBold,
                        maxLines = 1
                    )
                },
                colors = NavigationBarItemDefaults.colors(
                    selectedIconColor = MaterialTheme.colorScheme.onPrimaryContainer,
                    selectedTextColor = MaterialTheme.colorScheme.onSurface,
                    indicatorColor = MaterialTheme.colorScheme.primaryContainer,
                    unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                    unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant
                )
            )
        }
    }
}
