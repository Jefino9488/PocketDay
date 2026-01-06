package app.pocketday.data.local.db.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

/**
 * Tracks food suggestions shown to the user to avoid repetition.
 */
@Entity(tableName = "suggestion_history")
data class SuggestionHistoryEntity(
    @PrimaryKey(autoGenerate = true) 
    val id: Long = 0,
    
    /** Food item ID from the static database */
    val foodId: String,
    
    /** When the suggestion was shown */
    val shownAt: Long,
    
    /** Meal slot type when shown */
    val mealSlotType: String,
    
    /** Whether user interacted with this suggestion */
    val wasInteracted: Boolean = false,
    
    /** Whether user accepted the suggestion */
    val wasAccepted: Boolean = false
)
