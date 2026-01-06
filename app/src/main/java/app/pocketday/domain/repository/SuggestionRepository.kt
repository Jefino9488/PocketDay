package app.pocketday.domain.repository

import app.pocketday.domain.model.FoodSuggestion
import app.pocketday.domain.model.MealSlotType

interface SuggestionRepository {
    suspend fun getSuggestion(mealType: MealSlotType, budget: Double): FoodSuggestion?
    suspend fun markSuggestionShown(foodId: String, mealType: MealSlotType)
    suspend fun markSuggestionAccepted(suggestionId: Long, accepted: Boolean)
    fun getAllFoods(): List<FoodSuggestion>
}
