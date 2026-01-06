package app.pocketday.data.local.db.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

/**
 * Represents the daily budget for a specific date.
 * Tracks total budget, spending, savings, and carry-forward amounts.
 */
@Entity(tableName = "daily_budgets")
data class BudgetEntity(
    /** Date in yyyy-MM-dd format */
    @PrimaryKey 
    val date: String,
    
    /** Total budget for the day (base + carried forward) */
    val totalBudget: Double,
    
    /** Amount spent so far */
    val spent: Double = 0.0,
    
    /** Amount saved (totalBudget - spent, calculated at end of day) */
    val saved: Double = 0.0,
    
    /** Amount carried forward from previous day(s) */
    val carriedForward: Double = 0.0,
    
    /** Base daily budget (before carry-forward) */
    val baseBudget: Double,
    
    /** Day of week (1=Sunday, 7=Saturday) for custom rules */
    val dayOfWeek: Int
)
