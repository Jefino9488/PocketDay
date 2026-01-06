package app.pocketday.data.local.db.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import app.pocketday.data.local.db.entity.MealSlotEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface MealSlotDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(mealSlot: MealSlotEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(mealSlots: List<MealSlotEntity>)

    @Update
    suspend fun update(mealSlot: MealSlotEntity)

    @Query("SELECT * FROM meal_slots WHERE date = :date ORDER BY id ASC")
    fun getByDateFlow(date: String): Flow<List<MealSlotEntity>>

    @Query("SELECT * FROM meal_slots WHERE date = :date ORDER BY id ASC")
    suspend fun getByDate(date: String): List<MealSlotEntity>

    @Query("SELECT * FROM meal_slots WHERE date = :date AND slotType = :slotType")
    suspend fun getByDateAndType(date: String, slotType: String): MealSlotEntity?

    @Query("UPDATE meal_slots SET spentAmount = :spent WHERE date = :date AND slotType = :slotType")
    suspend fun updateSpent(date: String, slotType: String, spent: Double)

    @Query("UPDATE meal_slots SET isSkipped = :skipped WHERE date = :date AND slotType = :slotType")
    suspend fun updateSkipped(date: String, slotType: String, skipped: Boolean)

    @Query("UPDATE meal_slots SET isConfirmed = :confirmed WHERE date = :date AND slotType = :slotType")
    suspend fun updateConfirmed(date: String, slotType: String, confirmed: Boolean)

    @Query("SELECT SUM(allocatedAmount - spentAmount) FROM meal_slots WHERE date = :date AND isSkipped = 0")
    suspend fun getRemainingBudget(date: String): Double?

    @Query("DELETE FROM meal_slots WHERE date = :date")
    suspend fun deleteByDate(date: String)
}
