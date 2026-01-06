package app.pocketday.data.sms

/**
 * Bank SMS parsing patterns for major Indian banks and UPI apps.
 * Each pattern extracts the transaction amount and determines if it's a debit.
 */
object BankPatterns {
    
    data class ParseResult(
        val amount: Double,
        val isDebit: Boolean,
        val bankName: String
    )

    // Bank sender IDs to listen for
    val BANK_SENDERS = setOf(
        // SBI
        "SBIINB", "SBIPSG", "SBIUPI", "ATMSBI", "SBMSBI",
        // HDFC
        "HDFCBK", "HDFCBN", "CBSHDC",
        // ICICI
        "ICICIB", "ICICBK", "ICICIT",
        // Axis
        "AXISBK", "AXISCO",
        // Kotak
        "KOTAKB", "KOTAK",
        // PNB
        "PNBSMS",
        // Canara
        "CANBNK",
        // UPI Apps
        "PYTM", "GPAYTM", "PAYTM", "PHONPE", "GPAY", "BHIM",
        // Generic
        "UPISMS"
    )

    // Regex patterns for different banks
    private val patterns = listOf(
        // Generic UPI debit: "Rs.150.00 debited"
        Pattern(
            regex = Regex("""(?:Rs\.?|INR)\s*(\d+(?:[,\d]*)?(?:\.\d{1,2})?)\s*(?:has been\s+)?debited""", RegexOption.IGNORE_CASE),
            isDebit = true,
            bank = "UPI"
        ),
        // Generic UPI credit: "Rs.150.00 credited"
        Pattern(
            regex = Regex("""(?:Rs\.?|INR)\s*(\d+(?:[,\d]*)?(?:\.\d{1,2})?)\s*(?:has been\s+)?credited""", RegexOption.IGNORE_CASE),
            isDebit = false,
            bank = "UPI"
        ),
        // SBI: "Your A/c X1234 Debited Rs.150.00"
        Pattern(
            regex = Regex("""A/c\s+\w+\s+Debited\s+(?:Rs\.?|INR)\s*(\d+(?:[,\d]*)?(?:\.\d{1,2})?)""", RegexOption.IGNORE_CASE),
            isDebit = true,
            bank = "SBI"
        ),
        // HDFC: "Rs 150.00 debited from a/c **1234"
        Pattern(
            regex = Regex("""(?:Rs\.?|INR)\s*(\d+(?:[,\d]*)?(?:\.\d{1,2})?)\s+debited\s+from""", RegexOption.IGNORE_CASE),
            isDebit = true,
            bank = "HDFC"
        ),
        // ICICI: "Acct XX1234 debited with Rs.150"
        Pattern(
            regex = Regex("""Acct\s+\w+\s+debited\s+with\s+(?:Rs\.?|INR)\s*(\d+(?:[,\d]*)?(?:\.\d{1,2})?)""", RegexOption.IGNORE_CASE),
            isDebit = true,
            bank = "ICICI"
        ),
        // Paytm/PhonePe: "Paid Rs.150 to"
        Pattern(
            regex = Regex("""Paid\s+(?:Rs\.?|INR)\s*(\d+(?:[,\d]*)?(?:\.\d{1,2})?)\s+to""", RegexOption.IGNORE_CASE),
            isDebit = true,
            bank = "UPI"
        ),
        // Google Pay: "Sent Rs.150"
        Pattern(
            regex = Regex("""Sent\s+(?:Rs\.?|INR)\s*(\d+(?:[,\d]*)?(?:\.\d{1,2})?)""", RegexOption.IGNORE_CASE),
            isDebit = true,
            bank = "GPay"
        ),
        // Received payment: "Received Rs.150"
        Pattern(
            regex = Regex("""Received\s+(?:Rs\.?|INR)\s*(\d+(?:[,\d]*)?(?:\.\d{1,2})?)""", RegexOption.IGNORE_CASE),
            isDebit = false,
            bank = "UPI"
        ),
        // ATM withdrawal: "ATM WDL Rs.500"
        Pattern(
            regex = Regex("""ATM\s+(?:WDL|withdrawal)\s+(?:Rs\.?|INR)\s*(\d+(?:[,\d]*)?(?:\.\d{1,2})?)""", RegexOption.IGNORE_CASE),
            isDebit = true,
            bank = "ATM"
        ),
        // POS transaction: "POS txn Rs.150"
        Pattern(
            regex = Regex("""POS\s+(?:txn|transaction)\s+(?:Rs\.?|INR)\s*(\d+(?:[,\d]*)?(?:\.\d{1,2})?)""", RegexOption.IGNORE_CASE),
            isDebit = true,
            bank = "POS"
        )
    )

    private data class Pattern(
        val regex: Regex,
        val isDebit: Boolean,
        val bank: String
    )

    /**
     * Parse an SMS body to extract transaction details.
     * Returns null if no transaction pattern is found.
     */
    fun parse(smsBody: String): ParseResult? {
        for (pattern in patterns) {
            val match = pattern.regex.find(smsBody)
            if (match != null) {
                val amountStr = match.groupValues[1]
                    .replace(",", "")
                    .trim()
                
                val amount = amountStr.toDoubleOrNull()
                if (amount != null && amount > 0) {
                    return ParseResult(
                        amount = amount,
                        isDebit = pattern.isDebit,
                        bankName = pattern.bank
                    )
                }
            }
        }
        return null
    }

    /**
     * Check if an SMS sender is a known bank/UPI sender.
     */
    fun isBankSender(sender: String): Boolean {
        val upperSender = sender.uppercase()
        return BANK_SENDERS.any { upperSender.contains(it) }
    }

    /**
     * Generate a hash for deduplication.
     */
    fun generateHash(sender: String, amount: Double, timestamp: Long): String {
        // Round timestamp to nearest minute to handle slight timing differences
        val roundedTime = (timestamp / 60000) * 60000
        return "$sender|$amount|$roundedTime".hashCode().toString()
    }
}
