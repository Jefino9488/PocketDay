package app.pocketday.util

import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

object DateUtils {
    private val dateFormat = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
    private val displayFormat = SimpleDateFormat("EEE, MMM d", Locale.getDefault())
    private val timeFormat = SimpleDateFormat("h:mm a", Locale.getDefault())
    
    fun todayString(): String = dateFormat.format(Date())
    
    fun formatDate(timestamp: Long): String = dateFormat.format(Date(timestamp))
    
    fun formatDisplayDate(date: String): String {
        return try {
            val parsed = dateFormat.parse(date)
            parsed?.let { displayFormat.format(it) } ?: date
        } catch (e: Exception) {
            date
        }
    }
    
    fun formatTime(timestamp: Long): String = timeFormat.format(Date(timestamp))
    
    fun getDayOfWeek(date: String): Int {
        return try {
            val parsed = dateFormat.parse(date)
            val calendar = Calendar.getInstance()
            calendar.time = parsed ?: Date()
            calendar.get(Calendar.DAY_OF_WEEK)
        } catch (e: Exception) {
            Calendar.MONDAY
        }
    }
    
    fun isWeekend(date: String): Boolean {
        val dayOfWeek = getDayOfWeek(date)
        return dayOfWeek == Calendar.SATURDAY || dayOfWeek == Calendar.SUNDAY
    }
    
    fun yesterdayString(): String {
        val calendar = Calendar.getInstance()
        calendar.add(Calendar.DAY_OF_YEAR, -1)
        return dateFormat.format(calendar.time)
    }
    
    fun startOfDay(timestamp: Long): Long {
        val calendar = Calendar.getInstance()
        calendar.timeInMillis = timestamp
        calendar.set(Calendar.HOUR_OF_DAY, 0)
        calendar.set(Calendar.MINUTE, 0)
        calendar.set(Calendar.SECOND, 0)
        calendar.set(Calendar.MILLISECOND, 0)
        return calendar.timeInMillis
    }
    
    fun endOfDay(timestamp: Long): Long {
        val calendar = Calendar.getInstance()
        calendar.timeInMillis = timestamp
        calendar.set(Calendar.HOUR_OF_DAY, 23)
        calendar.set(Calendar.MINUTE, 59)
        calendar.set(Calendar.SECOND, 59)
        calendar.set(Calendar.MILLISECOND, 999)
        return calendar.timeInMillis
    }
    
    fun getCurrentHour(): Int {
        return Calendar.getInstance().get(Calendar.HOUR_OF_DAY)
    }
}
