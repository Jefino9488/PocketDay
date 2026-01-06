package app.pocketday.data.local.db.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

/**
 * Represents a financial transaction (expense or income).
 * 
 * @property confidence Indicates how the transaction was recorded:
 *   - DETECTED_SMS: Automatically parsed from bank SMS
 *   - MANUAL_CONFIRMED: Manually entered by user
 *   - ESTIMATED: System-generated estimate
 */
@Entity(tableName = "transactions")
data class TransactionEntity(
    @PrimaryKey(autoGenerate = true) 
    val id: Long = 0,
    
    val amount: Double,
    val description: String? = null,
    
    /** Category: BREAKFAST, LUNCH, SNACKS, BUFFER, OTHER */
    val category: String,
    
    val timestamp: Long,
    
    /** Confidence level: DETECTED_SMS, MANUAL_CONFIRMED, ESTIMATED */
    val confidence: String,
    
    /** Hash for SMS deduplication (sender + amount + timestamp) */
    val smsHash: String? = null,
    
    /** Bank sender ID if detected from SMS */
    val bankSender: String? = null,
    
    /** True for debits (expenses), false for credits */
    val isDebit: Boolean = true
)

/** Transaction confidence levels */
object TransactionConfidence {
    const val DETECTED_SMS = "DETECTED_SMS"
    const val MANUAL_CONFIRMED = "MANUAL_CONFIRMED"
    const val ESTIMATED = "ESTIMATED"
}

/** Transaction categories */
object TransactionCategory {
    const val BREAKFAST = "BREAKFAST"
    const val LUNCH = "LUNCH"
    const val SNACKS = "SNACKS"
    const val BUFFER = "BUFFER"
    const val OTHER = "OTHER"
}
