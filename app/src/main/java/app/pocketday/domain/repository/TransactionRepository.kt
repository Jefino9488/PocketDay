package app.pocketday.domain.repository

import app.pocketday.domain.model.Transaction
import app.pocketday.domain.model.TransactionCategory
import kotlinx.coroutines.flow.Flow

interface TransactionRepository {
    fun getAllTransactions(): Flow<List<Transaction>>
    fun getTransactionsByDate(date: String): Flow<List<Transaction>>
    suspend fun getTransactionsForDate(date: String): List<Transaction>
    suspend fun addTransaction(transaction: Transaction): Long
    suspend fun updateTransaction(transaction: Transaction)
    suspend fun deleteTransaction(id: Long)
    suspend fun getTotalSpentOnDate(date: String): Double
    suspend fun getSpentByCategoryOnDate(category: TransactionCategory, date: String): Double
    suspend fun isDuplicate(smsHash: String): Boolean
}
