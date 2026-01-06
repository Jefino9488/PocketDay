package app.pocketday.domain.model

/**
 * Domain model for a meal slot within a day's budget.
 */
data class MealSlot(
    val id: Long = 0,
    val date: String,
    val type: MealSlotType,
    val allocatedAmount: Double,
    val spentAmount: Double = 0.0,
    val isSkipped: Boolean = false,
    val isConfirmed: Boolean = false,
    val remainingAmount: Double = allocatedAmount - spentAmount
)

enum class MealSlotType {
    BREAKFAST, LUNCH, SNACKS, BUFFER
}
