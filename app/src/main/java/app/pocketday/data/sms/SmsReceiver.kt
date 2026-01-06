package app.pocketday.data.sms

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.provider.Telephony
import app.pocketday.data.local.db.dao.TransactionDao
import app.pocketday.data.local.db.entity.TransactionCategory
import app.pocketday.data.local.db.entity.TransactionConfidence
import app.pocketday.data.local.db.entity.TransactionEntity
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import javax.inject.Inject

@AndroidEntryPoint
class SmsReceiver : BroadcastReceiver() {

    @Inject
    lateinit var transactionDao: TransactionDao

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    override fun onReceive(context: Context?, intent: Intent?) {
        if (intent?.action != Telephony.Sms.Intents.SMS_RECEIVED_ACTION) {
            return
        }

        val messages = Telephony.Sms.Intents.getMessagesFromIntent(intent)
        
        for (smsMessage in messages) {
            val sender = smsMessage.displayOriginatingAddress ?: continue
            val body = smsMessage.messageBody ?: continue
            val timestamp = smsMessage.timestampMillis

            // Only process messages from known bank senders
            if (!BankPatterns.isBankSender(sender)) {
                continue
            }

            // Try to parse the SMS
            val result = BankPatterns.parse(body) ?: continue

            // Only process debits (expenses)
            if (!result.isDebit) {
                continue
            }

            val smsHash = BankPatterns.generateHash(sender, result.amount, timestamp)

            scope.launch {
                // Check for duplicates
                if (transactionDao.countBySmsHash(smsHash) > 0) {
                    return@launch
                }

                // Create transaction
                val transaction = TransactionEntity(
                    amount = result.amount,
                    description = "Auto-detected from ${result.bankName}",
                    category = guessCategory(),
                    timestamp = timestamp,
                    confidence = TransactionConfidence.DETECTED_SMS,
                    smsHash = smsHash,
                    bankSender = sender,
                    isDebit = true
                )

                transactionDao.insert(transaction)
            }
        }
    }

    /**
     * Guess the category based on time of day.
     * Users can correct this later.
     */
    private fun guessCategory(): String {
        val hour = java.util.Calendar.getInstance().get(java.util.Calendar.HOUR_OF_DAY)
        return when (hour) {
            in 6..10 -> TransactionCategory.BREAKFAST
            in 11..15 -> TransactionCategory.LUNCH
            in 16..20 -> TransactionCategory.SNACKS
            else -> TransactionCategory.OTHER
        }
    }
}
