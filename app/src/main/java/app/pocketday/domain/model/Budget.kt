package app.pocketday.domain.model

/**
 * Domain model for daily budget.
 */
data class Budget(
    val date: String,
    val totalBudget: Double,
    val spent: Double,
    val saved: Double,
    val carriedForward: Double,
    val baseBudget: Double,
    val remaining: Double = totalBudget - spent
)
