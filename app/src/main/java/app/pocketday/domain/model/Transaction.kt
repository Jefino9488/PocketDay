package app.pocketday.domain.model

/**
 * Domain model for a financial transaction.
 */
data class Transaction(
    val id: Long = 0,
    val amount: Double,
    val description: String? = null,
    val category: TransactionCategory,
    val timestamp: Long,
    val confidence: TransactionConfidence,
    val bankSender: String? = null,
    val isDebit: Boolean = true
)

enum class TransactionCategory {
    BREAKFAST, LUNCH, SNACKS, BUFFER, OTHER
}

enum class TransactionConfidence {
    DETECTED_SMS,
    MANUAL_CONFIRMED,
    ESTIMATED
}
