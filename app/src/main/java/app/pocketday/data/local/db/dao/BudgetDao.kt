package app.pocketday.data.local.db.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import app.pocketday.data.local.db.entity.BudgetEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface BudgetDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(budget: BudgetEntity)

    @Update
    suspend fun update(budget: BudgetEntity)

    @Query("SELECT * FROM daily_budgets WHERE date = :date")
    suspend fun getByDate(date: String): BudgetEntity?

    @Query("SELECT * FROM daily_budgets WHERE date = :date")
    fun getByDateFlow(date: String): Flow<BudgetEntity?>

    @Query("SELECT * FROM daily_budgets ORDER BY date DESC LIMIT :limit")
    fun getRecentBudgetsFlow(limit: Int): Flow<List<BudgetEntity>>

    @Query("SELECT * FROM daily_budgets WHERE date BETWEEN :startDate AND :endDate ORDER BY date ASC")
    suspend fun getBudgetsInRange(startDate: String, endDate: String): List<BudgetEntity>

    @Query("SELECT SUM(saved) FROM daily_budgets WHERE date < :date")
    suspend fun getTotalSavedBefore(date: String): Double?

    @Query("SELECT saved FROM daily_budgets WHERE date = :date")
    suspend fun getSavedOnDate(date: String): Double?

    @Query("UPDATE daily_budgets SET spent = :spent WHERE date = :date")
    suspend fun updateSpent(date: String, spent: Double)

    @Query("UPDATE daily_budgets SET saved = :saved WHERE date = :date")
    suspend fun updateSaved(date: String, saved: Double)

    @Query("DELETE FROM daily_budgets WHERE date = :date")
    suspend fun deleteByDate(date: String)
}
