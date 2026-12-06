package com.wisekoin.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.TrendingUp
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.Savings
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.wisekoin.R
import com.wisekoin.data.model.GoalResponseDto
import com.wisekoin.ui.components.LocalCurrencyCode
import com.wisekoin.ui.theme.*
import com.wisekoin.util.MoneyFormatter
import com.wisekoin.viewmodel.GoalViewModel
import java.math.BigDecimal
import java.math.RoundingMode

@Composable
fun SavingsGoalsScreen(
    goalViewModel: GoalViewModel,
    onAddNewGoal: () -> Unit,
    onGoalClick: (Long) -> Unit
) {
    val currencyCode = LocalCurrencyCode.current
    val uiState by goalViewModel.uiState.collectAsStateWithLifecycle()
    var goalPendingDeletion by remember { mutableStateOf<GoalResponseDto?>(null) }

    LaunchedEffect(Unit) {
        goalViewModel.loadGoals()
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(CandyBg)
            .padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(20.dp)
    ) {
        item {
            Text(stringResource(R.string.savings_goals), fontSize = 28.sp, fontWeight = FontWeight.Black, color = TextDark)
            Text(stringResource(R.string.savings_goals_subtitle), fontSize = 14.sp, color = TextLight)
        }

        // Total Saved Banner
        item {
            TotalSavedBanner(totalSaved = goalViewModel.totalSaved)
        }

        // Action header
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    stringResource(R.string.active_goals),
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    color = TextDark
                )
                Button(
                    onClick = onAddNewGoal,
                    shape = RoundedCornerShape(50),
                    colors = ButtonDefaults.buttonColors(containerColor = PrimaryRed)
                ) {
                    Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(4.dp))
                    Text(stringResource(R.string.add_goal), fontWeight = FontWeight.Bold, color = OnAccent)
                }
            }
        }

        // Loading State
        if (uiState.isLoading) {
            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 40.dp),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator(color = PrimaryRed)
                }
            }
        }

        // Error State
        if (uiState.errorMessage != null) {
            item {
                ErrorBanner(message = uiState.errorMessage!!, onRetry = { goalViewModel.loadGoals() })
            }
        }

        // Empty State
        if (!uiState.isLoading && uiState.errorMessage == null && goalViewModel.activeGoals.isEmpty()) {
            item {
                EmptyGoalsBanner(onAddNewGoal = onAddNewGoal)
            }
        }

        // Goals List
        items(goalViewModel.activeGoals, key = { it.id }) { goal ->
            SwipeableGoalItem(
                goal = goal,
                onClick = { onGoalClick(goal.id) },
                onDelete = { goalPendingDeletion = goal }
            )
        }

        item {
            Spacer(modifier = Modifier.height(16.dp))
        }
    }

    goalPendingDeletion?.let { goal ->
        AlertDialog(
            onDismissRequest = {
                if (uiState.deletingGoalId == null) goalPendingDeletion = null
            },
            title = { Text(stringResource(com.wisekoin.R.string.delete_goal)) },
            text = {
                Text(
                    stringResource(
                        com.wisekoin.R.string.delete_goal_confirmation,
                        goal.name,
                        goal.currentAmount.formatSavingsCurrency(currencyCode)
                    )
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        goalViewModel.deleteGoal(goal.id) { goalPendingDeletion = null }
                    },
                    enabled = uiState.deletingGoalId == null,
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error)
                ) {
                    if (uiState.deletingGoalId == goal.id) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(18.dp),
                            color = OnAccent,
                            strokeWidth = 2.dp
                        )
                    } else {
                        Text(stringResource(com.wisekoin.R.string.delete))
                    }
                }
            },
            dismissButton = {
                TextButton(
                    onClick = { goalPendingDeletion = null },
                    enabled = uiState.deletingGoalId == null
                ) {
                    Text(stringResource(com.wisekoin.R.string.cancel))
                }
            }
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun SwipeableGoalItem(
    goal: GoalResponseDto,
    onClick: () -> Unit,
    onDelete: () -> Unit
) {
    val swipeState = rememberSwipeToDismissBoxState(
        confirmValueChange = { value ->
            if (value == SwipeToDismissBoxValue.StartToEnd) {
                onDelete()
            }
            value == SwipeToDismissBoxValue.Settled
        }
    )
    SwipeToDismissBox(
        state = swipeState,
        enableDismissFromStartToEnd = true,
        enableDismissFromEndToStart = false,
        backgroundContent = {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .clip(RoundedCornerShape(24.dp))
                    .background(MaterialTheme.colorScheme.error)
                    .padding(horizontal = 14.dp),
                contentAlignment = Alignment.CenterStart
            ) {
                IconButton(onClick = onDelete, modifier = Modifier.size(48.dp)) {
                    Icon(
                        Icons.Default.Delete,
                        contentDescription = stringResource(com.wisekoin.R.string.delete_goal),
                        tint = MaterialTheme.colorScheme.onError
                    )
                }
            }
        }
    ) {
        GoalCardItem(goal = goal, onClick = onClick)
    }
}

@Composable
private fun TotalSavedBanner(totalSaved: BigDecimal) {
    val currencyCode = LocalCurrencyCode.current
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .neomorphicBox(cornerRadius = 32.dp),
        shape = RoundedCornerShape(32.dp),
        colors = CardDefaults.cardColors(containerColor = WiseKoinTheme.heroContainer)
    ) {
        Column(modifier = Modifier.padding(24.dp)) {
            Text(stringResource(R.string.total_amount_saved).uppercase(), color = WiseKoinTheme.onHero.copy(alpha = 0.8f), fontSize = 12.sp, fontWeight = FontWeight.Bold)
            Text(
                totalSaved.formatSavingsCurrency(currencyCode),
                color = WiseKoinTheme.onHero,
                fontSize = 32.sp,
                fontWeight = FontWeight.Black
            )
            Spacer(Modifier.height(8.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.AutoMirrored.Filled.TrendingUp, contentDescription = null, tint = WiseKoinTheme.onHero)
                Spacer(Modifier.width(6.dp))
                Text(stringResource(R.string.across_savings_goals), color = WiseKoinTheme.onHero, fontSize = 13.sp, fontWeight = FontWeight.Bold)
            }
        }
    }
}

@Composable
private fun ErrorBanner(message: String, onRetry: () -> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.errorContainer)
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(stringResource(R.string.goals_load_failed), fontSize = 14.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onErrorContainer)
            Text(message, fontSize = 12.sp, color = MaterialTheme.colorScheme.onErrorContainer)
            Spacer(Modifier.height(8.dp))
            TextButton(onClick = onRetry) {
                Text(stringResource(R.string.retry), fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onErrorContainer)
            }
        }
    }
}

@Composable
private fun EmptyGoalsBanner(onAddNewGoal: () -> Unit) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .neomorphicBox(cornerRadius = 24.dp),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = CardSurface)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(32.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Box(
                modifier = Modifier
                    .size(64.dp)
                    .clip(CircleShape)
                    .background(MintDark.copy(alpha = 0.3f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    Icons.Outlined.Savings,
                    contentDescription = null,
                    tint = MintDark,
                    modifier = Modifier.size(30.dp)
                )
            }
            Spacer(Modifier.height(16.dp))
            Text(stringResource(R.string.no_savings_goals), fontSize = 16.sp, fontWeight = FontWeight.Bold, color = TextDark)
            Spacer(Modifier.height(4.dp))
            Text(
                stringResource(R.string.no_savings_goals_subtitle),
                fontSize = 13.sp,
                color = TextLight,
                textAlign = androidx.compose.ui.text.style.TextAlign.Center
            )
            Spacer(Modifier.height(16.dp))
            Button(
                onClick = onAddNewGoal,
                shape = RoundedCornerShape(50),
                colors = ButtonDefaults.buttonColors(containerColor = PrimaryRed)
            ) {
                Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(4.dp))
                Text(stringResource(R.string.create_goal), fontWeight = FontWeight.Bold, color = OnAccent)
            }
        }
    }
}

@Composable
fun GoalCardItem(
    goal: GoalResponseDto,
    onClick: () -> Unit
) {
    val currencyCode = LocalCurrencyCode.current
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .neomorphicBox(cornerRadius = 24.dp)
            .clickable(role = Role.Button) { onClick() },
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = CardSurface)
    ) {
        Column(modifier = Modifier.padding(20.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    modifier = Modifier.weight(1f),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(12.dp)
                            .clip(CircleShape)
                            .background(goal.goalColor())
                    )
                    Spacer(Modifier.width(8.dp))
                    Text(
                        text = goal.name,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        color = TextDark,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f)
                    )
                }
                Text(
                    text = goal.deadlineText(),
                    fontSize = 12.sp,
                    color = TextLight,
                    fontWeight = FontWeight.Medium,
                    maxLines = 2,
                    textAlign = TextAlign.End,
                    modifier = Modifier
                        .widthIn(min = 88.dp)
                        .padding(start = 12.dp)
                )
            }

            Spacer(Modifier.height(12.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    "${goal.currentAmount.formatCompactCurrency()} / " +
                        "${goal.targetAmount.formatCompactCurrency()} $currencyCode",
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    color = TextDark
                )
                Text(
                    "${goal.progressPercent.stripTrailingZeros().toInt()}%",
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Black,
                    color = PrimaryRed
                )
            }

            Spacer(Modifier.height(8.dp))

            LinearProgressIndicator(
                progress = { goal.progressPercent.toFloat() / 100f },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(10.dp)
                    .clip(RoundedCornerShape(5.dp)),
                color = goal.goalColor(),
                trackColor = MaterialTheme.colorScheme.surfaceContainerHighest
            )
        }
    }
}

@Composable
private fun GoalResponseDto.goalColor(): Color {
    return when ((id % 3).toInt()) {
        0 -> WiseKoinTheme.palette.savings
        1 -> MaterialTheme.colorScheme.primary
        else -> MaterialTheme.colorScheme.secondary
    }
}

@Composable
fun GoalResponseDto.deadlineText(): String {
    val d = deadline ?: return stringResource(R.string.goal_no_deadline)
    return try {
        val date = java.time.LocalDate.parse(d)
        date.format(
            java.time.format.DateTimeFormatter.ofPattern("LLLL yyyy", java.util.Locale.getDefault())
        ).replaceFirstChar { it.titlecase(java.util.Locale.getDefault()) }
    } catch (e: java.time.format.DateTimeParseException) {
        d
    }
}

fun BigDecimal.formatCompactCurrency(): String {
    return when {
        this >= BigDecimal(1_000_000_000L) -> {
            val value = this.divide(BigDecimal(1_000_000_000L), 1, RoundingMode.HALF_UP)
            "${value.stripTrailingZeros().toPlainString()}B"
        }
        this >= BigDecimal(1_000_000L) -> {
            val value = this.divide(BigDecimal(1_000_000L), 1, RoundingMode.HALF_UP)
            "${value.stripTrailingZeros().toPlainString()}M"
        }
        this >= BigDecimal(1000) -> {
            val value = this.divide(BigDecimal(1000), 1, RoundingMode.HALF_UP)
            "${value.stripTrailingZeros().toPlainString()}K"
        }
        else -> this.stripTrailingZeros().toPlainString()
    }
}

fun BigDecimal.formatSavingsCurrency(currencyCode: String): String {
    return MoneyFormatter.format(this, currencyCode)
}
