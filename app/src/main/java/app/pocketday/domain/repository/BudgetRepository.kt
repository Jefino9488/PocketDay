package app.pocketday.domain.repository

import app.pocketday.domain.model.Budget
import kotlinx.coroutines.flow.Flow

interface BudgetRepository {
    fun getBudgetForDate(date: String): Flow<Budget?>
    suspend fun getOrCreateBudget(date: String): Budget
    suspend fun updateSpent(date: String, spent: Double)
    suspend fun updateSaved(date: String, saved: Double)
    suspend fun getTotalSavedBefore(date: String): Double
    fun getRecentBudgets(limit: Int): Flow<List<Budget>>
}
