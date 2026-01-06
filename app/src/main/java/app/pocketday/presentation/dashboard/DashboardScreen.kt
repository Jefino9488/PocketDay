package app.pocketday.presentation.dashboard

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import app.pocketday.domain.model.Transaction
import app.pocketday.presentation.theme.BreakfastColor
import app.pocketday.presentation.theme.BudgetOverColor
import app.pocketday.presentation.theme.BudgetSafeColor
import app.pocketday.presentation.theme.BudgetWarningColor
import app.pocketday.presentation.theme.BufferColor
import app.pocketday.presentation.theme.LunchColor
import app.pocketday.presentation.theme.SnacksColor
import app.pocketday.presentation.theme.SuccessGreen
import app.pocketday.util.CurrencyFormatter
import app.pocketday.util.DateUtils
import kotlinx.coroutines.delay
import top.yukonga.miuix.kmp.basic.Card
import top.yukonga.miuix.kmp.basic.CircularProgressIndicator
import top.yukonga.miuix.kmp.basic.FloatingActionButton
import top.yukonga.miuix.kmp.basic.Icon
import top.yukonga.miuix.kmp.basic.LinearProgressIndicator
import top.yukonga.miuix.kmp.basic.ProgressIndicatorDefaults
import top.yukonga.miuix.kmp.basic.PullToRefresh
import top.yukonga.miuix.kmp.basic.Scaffold
import top.yukonga.miuix.kmp.basic.SmallTitle
import top.yukonga.miuix.kmp.basic.Text
import top.yukonga.miuix.kmp.basic.TopAppBar
import top.yukonga.miuix.kmp.basic.rememberPullToRefreshState
import top.yukonga.miuix.kmp.theme.MiuixTheme

@Composable
fun DashboardScreen(
    onNavigateToTransactions: () -> Unit,
    onNavigateToAddTransaction: () -> Unit,
    onNavigateToSettings: () -> Unit,
    viewModel: DashboardViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsState()
    
    // Pull to refresh state
    var isRefreshing by rememberSaveable { mutableStateOf(false) }
    val pullToRefreshState = rememberPullToRefreshState()
    
    // Handle refresh
    LaunchedEffect(isRefreshing) {
        if (isRefreshing) {
            viewModel.loadDashboard()
            delay(500) // Minimum visible refresh time
            isRefreshing = false
        }
    }
    
    // Auto-refresh when screen is shown
    LaunchedEffect(Unit) {
        viewModel.loadDashboard()
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = "PocketDay",
                largeTitle = DateUtils.formatDisplayDate(DateUtils.todayString())
            )
        },
        floatingActionButton = {
            FloatingActionButton(onClick = onNavigateToAddTransaction) {
                Icon(
                    imageVector = Icons.Default.Add,
                    contentDescription = "Add Transaction"
                )
            }
        }
    ) { paddingValues ->
        if (uiState.isLoading && !isRefreshing) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator()
            }
        } else {
            PullToRefresh(
                isRefreshing = isRefreshing,
                onRefresh = { isRefreshing = true },
                pullToRefreshState = pullToRefreshState,
                modifier = Modifier.padding(paddingValues)
            ) {
                LazyColumn(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    item(key = "spacer_top") { Spacer(modifier = Modifier.height(8.dp)) }
                    
                    item(key = "budget_card") {
                        BudgetOverviewCard(
                            budget = uiState.budget?.totalBudget ?: 0.0,
                            spent = uiState.budget?.spent ?: 0.0,
                            remaining = (uiState.budget?.totalBudget ?: 0.0) - (uiState.budget?.spent ?: 0.0),
                            carriedForward = uiState.budget?.carriedForward ?: 0.0
                        )
                    }

                    if (uiState.totalSaved > 0) {
                        item(key = "savings_banner") {
                            SavingsBanner(totalSaved = uiState.totalSaved)
                        }
                    }

                    item(key = "meal_header") {
                        SmallTitle(text = "Today's Budget Split")
                    }

                    items(
                        items = uiState.mealSlots,
                        key = { it.type }
                    ) { mealSlot ->
                        MealSlotCard(mealSlot = mealSlot)
                    }

                    if (uiState.todayTransactions.isNotEmpty()) {
                        item(key = "transactions_header") {
                            SmallTitle(
                                text = "Recent Expenses",
                                modifier = Modifier.padding(top = 8.dp)
                            )
                        }

                        items(
                            items = uiState.todayTransactions.take(3),
                            key = { it.id }
                        ) { transaction ->
                            TransactionItem(transaction = transaction)
                        }
                    }

                    item(key = "spacer_bottom") { Spacer(modifier = Modifier.height(80.dp)) }
                }
            }
        }
    }
}

@Composable
private fun BudgetOverviewCard(
    budget: Double,
    spent: Double,
    remaining: Double,
    carriedForward: Double
) {
    val percentSpent = if (budget > 0) (spent / budget).toFloat() else 0f
    val animatedProgress by animateFloatAsState(
        targetValue = percentSpent.coerceIn(0f, 1f),
        label = "budget_progress"
    )
    
    val progressColor = when {
        percentSpent > 1f -> BudgetOverColor
        percentSpent > 0.8f -> BudgetWarningColor
        else -> BudgetSafeColor
    }

    Card(modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(20.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "Remaining Today",
                        color = MiuixTheme.colorScheme.onSurfaceVariantSummary
                    )
                    Text(
                        text = CurrencyFormatter.formatCompact(remaining),
                        style = MiuixTheme.textStyles.headline1,
                        color = if (remaining >= 0) MiuixTheme.colorScheme.onSurface 
                               else BudgetOverColor
                    )
                }
                Column(horizontalAlignment = Alignment.End) {
                    Text(
                        text = "of ${CurrencyFormatter.formatCompact(budget)}",
                        color = MiuixTheme.colorScheme.onSurfaceVariantSummary
                    )
                    Text(
                        text = "spent ${CurrencyFormatter.formatCompact(spent)}",
                        color = MiuixTheme.colorScheme.onSurfaceVariantSummary
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            LinearProgressIndicator(
                progress = animatedProgress,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(8.dp),
                colors = ProgressIndicatorDefaults.progressIndicatorColors(
                    foregroundColor = progressColor
                )
            )

            if (carriedForward > 0) {
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = "Includes ${CurrencyFormatter.formatCompact(carriedForward)} carried forward",
                    color = SuccessGreen
                )
            }
        }
    }
}

@Composable
private fun SavingsBanner(totalSaved: Double) {
    Card(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(text = "💰 Total Savings")
            Text(
                text = CurrencyFormatter.formatCompact(totalSaved),
                style = MiuixTheme.textStyles.headline2,
                color = SuccessGreen
            )
        }
    }
}

@Composable
private fun MealSlotCard(mealSlot: MealSlotUi) {
    val slotColor = when (mealSlot.type) {
        "BREAKFAST" -> BreakfastColor
        "LUNCH" -> LunchColor
        "SNACKS" -> SnacksColor
        else -> BufferColor
    }

    Card(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(text = mealSlot.displayName)
                Spacer(modifier = Modifier.height(4.dp))
                LinearProgressIndicator(
                    progress = mealSlot.percentUsed,
                    modifier = Modifier
                        .fillMaxWidth(0.7f)
                        .height(6.dp),
                    colors = ProgressIndicatorDefaults.progressIndicatorColors(
                        foregroundColor = slotColor
                    )
                )
            }
            Column(horizontalAlignment = Alignment.End) {
                Text(
                    text = CurrencyFormatter.formatCompact(mealSlot.remaining),
                    style = MiuixTheme.textStyles.headline2,
                    color = if (mealSlot.remaining >= 0) slotColor else BudgetOverColor
                )
                Text(
                    text = "of ${CurrencyFormatter.formatCompact(mealSlot.allocated)}",
                    color = MiuixTheme.colorScheme.onSurfaceVariantSummary
                )
            }
        }
    }
}

@Composable
private fun TransactionItem(transaction: Transaction) {
    Card(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text(
                    text = transaction.category.name.lowercase().replaceFirstChar { it.uppercase() }
                )
                Text(
                    text = DateUtils.formatTime(transaction.timestamp),
                    color = MiuixTheme.colorScheme.onSurfaceVariantSummary
                )
            }
            Text(
                text = "-${CurrencyFormatter.formatCompact(transaction.amount)}",
                style = MiuixTheme.textStyles.headline2,
                color = MiuixTheme.colorScheme.error
            )
        }
    }
}
