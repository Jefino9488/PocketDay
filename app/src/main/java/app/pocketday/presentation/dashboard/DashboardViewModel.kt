package app.pocketday.presentation.dashboard

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import app.pocketday.data.local.datastore.UserPreferences
import app.pocketday.domain.model.Budget
import app.pocketday.domain.model.MealSlot
import app.pocketday.domain.model.Transaction
import app.pocketday.domain.repository.BudgetRepository
import app.pocketday.domain.repository.TransactionRepository
import app.pocketday.util.DateUtils
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import javax.inject.Inject

data class DashboardUiState(
    val isLoading: Boolean = true,
    val budget: Budget? = null,
    val todayTransactions: List<Transaction> = emptyList(),
    val mealSlots: List<MealSlotUi> = emptyList(),
    val totalSaved: Double = 0.0,
    val error: String? = null
)

data class MealSlotUi(
    val type: String,
    val displayName: String,
    val allocated: Double,
    val spent: Double,
    val remaining: Double,
    val isSkipped: Boolean,
    val percentUsed: Float
)

@HiltViewModel
class DashboardViewModel @Inject constructor(
    private val budgetRepository: BudgetRepository,
    private val transactionRepository: TransactionRepository,
    private val userPreferences: UserPreferences
) : ViewModel() {

    private val _uiState = MutableStateFlow(DashboardUiState())
    val uiState: StateFlow<DashboardUiState> = _uiState.asStateFlow()

    init {
        loadDashboard()
    }

    fun loadDashboard() {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true, error = null)
            
            try {
                val today = DateUtils.todayString()
                
                // Get or create today's budget
                val budget = budgetRepository.getOrCreateBudget(today)
                
                // Get today's transactions
                val transactions = transactionRepository.getTransactionsForDate(today)
                
                // Calculate total spent
                val totalSpent = transactions.filter { it.isDebit }.sumOf { it.amount }
                
                // Update budget with actual spent
                budgetRepository.updateSpent(today, totalSpent)
                
                // Get total savings
                val totalSaved = budgetRepository.getTotalSavedBefore(today)
                
                // Create meal slot UI data
                val dailyBudget = userPreferences.dailyBudget.first()
                val mealSlots = createMealSlots(dailyBudget, transactions)
                
                _uiState.value = DashboardUiState(
                    isLoading = false,
                    budget = budget.copy(spent = totalSpent),
                    todayTransactions = transactions,
                    mealSlots = mealSlots,
                    totalSaved = totalSaved
                )
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(
                    isLoading = false,
                    error = e.message ?: "Unknown error"
                )
            }
        }
    }

    private suspend fun createMealSlots(
        dailyBudget: Double,
        transactions: List<Transaction>
    ): List<MealSlotUi> {
        val breakfastAlloc = dailyBudget * 0.20
        val lunchAlloc = dailyBudget * 0.35
        val snacksAlloc = dailyBudget * 0.25
        val bufferAlloc = dailyBudget * 0.20

        val breakfastSpent = transactions
            .filter { it.category.name == "BREAKFAST" && it.isDebit }
            .sumOf { it.amount }
        val lunchSpent = transactions
            .filter { it.category.name == "LUNCH" && it.isDebit }
            .sumOf { it.amount }
        val snacksSpent = transactions
            .filter { it.category.name == "SNACKS" && it.isDebit }
            .sumOf { it.amount }
        val bufferSpent = transactions
            .filter { it.category.name == "BUFFER" || it.category.name == "OTHER" }
            .filter { it.isDebit }
            .sumOf { it.amount }

        return listOf(
            MealSlotUi(
                type = "BREAKFAST",
                displayName = "Breakfast",
                allocated = breakfastAlloc,
                spent = breakfastSpent,
                remaining = breakfastAlloc - breakfastSpent,
                isSkipped = false,
                percentUsed = (breakfastSpent / breakfastAlloc).toFloat().coerceIn(0f, 1f)
            ),
            MealSlotUi(
                type = "LUNCH",
                displayName = "Lunch",
                allocated = lunchAlloc,
                spent = lunchSpent,
                remaining = lunchAlloc - lunchSpent,
                isSkipped = false,
                percentUsed = (lunchSpent / lunchAlloc).toFloat().coerceIn(0f, 1f)
            ),
            MealSlotUi(
                type = "SNACKS",
                displayName = "Snacks",
                allocated = snacksAlloc,
                spent = snacksSpent,
                remaining = snacksAlloc - snacksSpent,
                isSkipped = false,
                percentUsed = (snacksSpent / snacksAlloc).toFloat().coerceIn(0f, 1f)
            ),
            MealSlotUi(
                type = "BUFFER",
                displayName = "Buffer",
                allocated = bufferAlloc,
                spent = bufferSpent,
                remaining = bufferAlloc - bufferSpent,
                isSkipped = false,
                percentUsed = (bufferSpent / bufferAlloc).toFloat().coerceIn(0f, 1f)
            )
        )
    }
}
