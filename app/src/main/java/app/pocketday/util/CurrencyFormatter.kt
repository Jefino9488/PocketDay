package app.pocketday.util

import java.text.NumberFormat
import java.util.Locale

object CurrencyFormatter {
    private val indianFormat = NumberFormat.getCurrencyInstance(Locale("en", "IN"))
    
    /**
     * Format amount as Indian Rupees.
     * Example: 150.5 -> "₹150.50"
     */
    fun format(amount: Double): String {
        return indianFormat.format(amount)
    }
    
    /**
     * Format amount without decimal places if it's a whole number.
     * Example: 150.0 -> "₹150", 150.50 -> "₹150.50"
     */
    fun formatCompact(amount: Double): String {
        return if (amount == amount.toLong().toDouble()) {
            "₹${amount.toLong()}"
        } else {
            format(amount)
        }
    }
    
    /**
     * Format as positive/negative with sign.
     * Example: -50.0 -> "-₹50", 50.0 -> "+₹50"
     */
    fun formatWithSign(amount: Double): String {
        val prefix = if (amount >= 0) "+" else ""
        return "$prefix${formatCompact(amount)}"
    }
}
