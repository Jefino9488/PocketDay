package app.pocketday.domain.repository

import app.pocketday.domain.model.MealSlot
import app.pocketday.domain.model.MealSlotType
import kotlinx.coroutines.flow.Flow

interface MealSlotRepository {
    fun getMealSlotsForDate(date: String): Flow<List<MealSlot>>
    suspend fun getOrCreateMealSlots(date: String, dailyBudget: Double): List<MealSlot>
    suspend fun updateSpent(date: String, slotType: MealSlotType, spent: Double)
    suspend fun markSkipped(date: String, slotType: MealSlotType, skipped: Boolean)
    suspend fun markConfirmed(date: String, slotType: MealSlotType, confirmed: Boolean)
    suspend fun getRemainingBudget(date: String): Double
}
