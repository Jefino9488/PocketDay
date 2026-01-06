package app.pocketday.data.local.db.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

/**
 * Represents a meal slot within a day's budget.
 * Each day is split into multiple meal slots (Breakfast, Lunch, Snacks, Buffer).
 */
@Entity(tableName = "meal_slots")
data class MealSlotEntity(
    @PrimaryKey(autoGenerate = true) 
    val id: Long = 0,
    
    /** Date in yyyy-MM-dd format */
    val date: String,
    
    /** Slot type: BREAKFAST, LUNCH, SNACKS, BUFFER */
    val slotType: String,
    
    /** Allocated budget for this meal slot */
    val allocatedAmount: Double,
    
    /** Amount spent in this slot */
    val spentAmount: Double = 0.0,
    
    /** User manually skipped this meal */
    val isSkipped: Boolean = false,
    
    /** Meal has been confirmed as eaten */
    val isConfirmed: Boolean = false
)

/** Meal slot types */
object MealSlotType {
    const val BREAKFAST = "BREAKFAST"
    const val LUNCH = "LUNCH"
    const val SNACKS = "SNACKS"
    const val BUFFER = "BUFFER"
}

/** Default meal allocations (percentage of daily budget) */
object MealAllocation {
    const val BREAKFAST_PERCENT = 0.20  // 20%
    const val LUNCH_PERCENT = 0.35      // 35%
    const val SNACKS_PERCENT = 0.25     // 25%
    const val BUFFER_PERCENT = 0.20     // 20%
}
