package app.pocketday.data.local.db.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import app.pocketday.data.local.db.entity.TransactionEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface TransactionDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(transaction: TransactionEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(transactions: List<TransactionEntity>)

    @Update
    suspend fun update(transaction: TransactionEntity)

    @Query("SELECT * FROM transactions WHERE id = :id")
    suspend fun getById(id: Long): TransactionEntity?

    @Query("SELECT * FROM transactions ORDER BY timestamp DESC")
    fun getAllFlow(): Flow<List<TransactionEntity>>

    @Query("SELECT * FROM transactions WHERE date(timestamp/1000, 'unixepoch', 'localtime') = :date ORDER BY timestamp DESC")
    fun getByDateFlow(date: String): Flow<List<TransactionEntity>>

    @Query("SELECT * FROM transactions WHERE date(timestamp/1000, 'unixepoch', 'localtime') = :date")
    suspend fun getByDate(date: String): List<TransactionEntity>

    @Query("SELECT * FROM transactions WHERE category = :category ORDER BY timestamp DESC")
    fun getByCategoryFlow(category: String): Flow<List<TransactionEntity>>

    @Query("SELECT SUM(amount) FROM transactions WHERE isDebit = 1 AND date(timestamp/1000, 'unixepoch', 'localtime') = :date")
    suspend fun getTotalSpentOnDate(date: String): Double?

    @Query("SELECT SUM(amount) FROM transactions WHERE isDebit = 1 AND category = :category AND date(timestamp/1000, 'unixepoch', 'localtime') = :date")
    suspend fun getSpentByCategoryOnDate(category: String, date: String): Double?

    @Query("SELECT COUNT(*) FROM transactions WHERE smsHash = :hash")
    suspend fun countBySmsHash(hash: String): Int

    @Query("DELETE FROM transactions WHERE id = :id")
    suspend fun deleteById(id: Long)

    @Query("DELETE FROM transactions")
    suspend fun deleteAll()
}
