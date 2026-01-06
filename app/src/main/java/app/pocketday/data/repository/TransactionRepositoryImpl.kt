package app.pocketday.data.repository

import app.pocketday.data.local.db.dao.TransactionDao
import app.pocketday.data.local.db.entity.TransactionCategory as EntityCategory
import app.pocketday.data.local.db.entity.TransactionConfidence as EntityConfidence
import app.pocketday.data.local.db.entity.TransactionEntity
import app.pocketday.domain.model.Transaction
import app.pocketday.domain.model.TransactionCategory
import app.pocketday.domain.model.TransactionConfidence
import app.pocketday.domain.repository.TransactionRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class TransactionRepositoryImpl @Inject constructor(
    private val transactionDao: TransactionDao
) : TransactionRepository {

    override fun getAllTransactions(): Flow<List<Transaction>> {
        return transactionDao.getAllFlow().map { entities ->
            entities.map { it.toDomain() }
        }
    }

    override fun getTransactionsByDate(date: String): Flow<List<Transaction>> {
        return transactionDao.getByDateFlow(date).map { entities ->
            entities.map { it.toDomain() }
        }
    }

    override suspend fun getTransactionsForDate(date: String): List<Transaction> {
        return transactionDao.getByDate(date).map { it.toDomain() }
    }

    override suspend fun addTransaction(transaction: Transaction): Long {
        return transactionDao.insert(transaction.toEntity())
    }

    override suspend fun updateTransaction(transaction: Transaction) {
        transactionDao.update(transaction.toEntity())
    }

    override suspend fun deleteTransaction(id: Long) {
        transactionDao.deleteById(id)
    }

    override suspend fun getTotalSpentOnDate(date: String): Double {
        return transactionDao.getTotalSpentOnDate(date) ?: 0.0
    }

    override suspend fun getSpentByCategoryOnDate(category: TransactionCategory, date: String): Double {
        return transactionDao.getSpentByCategoryOnDate(category.name, date) ?: 0.0
    }

    override suspend fun isDuplicate(smsHash: String): Boolean {
        return transactionDao.countBySmsHash(smsHash) > 0
    }

    private fun TransactionEntity.toDomain(): Transaction {
        return Transaction(
            id = id,
            amount = amount,
            description = description,
            category = TransactionCategory.valueOf(category),
            timestamp = timestamp,
            confidence = TransactionConfidence.valueOf(confidence),
            bankSender = bankSender,
            isDebit = isDebit
        )
    }

    private fun Transaction.toEntity(): TransactionEntity {
        return TransactionEntity(
            id = id,
            amount = amount,
            description = description,
            category = category.name,
            timestamp = timestamp,
            confidence = confidence.name,
            smsHash = null,
            bankSender = bankSender,
            isDebit = isDebit
        )
    }
}
