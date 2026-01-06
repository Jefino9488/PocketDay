package app.pocketday.domain.model

/**
 * Domain model for a food suggestion.
 */
data class FoodSuggestion(
    val id: String,
    val name: String,
    val avgCost: Double,
    val type: String, // breakfast, lunch, snacks
    val tags: List<String> = emptyList()
)
