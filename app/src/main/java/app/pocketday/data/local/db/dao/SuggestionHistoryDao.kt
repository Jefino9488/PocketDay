package app.pocketday.data.local.db.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import app.pocketday.data.local.db.entity.SuggestionHistoryEntity

@Dao
interface SuggestionHistoryDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(suggestion: SuggestionHistoryEntity): Long

    @Query("SELECT foodId FROM suggestion_history WHERE mealSlotType = :mealType ORDER BY shownAt DESC LIMIT :limit")
    suspend fun getRecentFoodIds(mealType: String, limit: Int): List<String>

    @Query("SELECT * FROM suggestion_history WHERE shownAt > :since ORDER BY shownAt DESC")
    suspend fun getSuggestionsSince(since: Long): List<SuggestionHistoryEntity>

    @Query("UPDATE suggestion_history SET wasInteracted = 1, wasAccepted = :accepted WHERE id = :id")
    suspend fun updateInteraction(id: Long, accepted: Boolean)

    @Query("DELETE FROM suggestion_history WHERE shownAt < :before")
    suspend fun deleteOlderThan(before: Long)

    @Query("SELECT COUNT(*) FROM suggestion_history WHERE foodId = :foodId AND shownAt > :since")
    suspend fun countRecentShowings(foodId: String, since: Long): Int
}
