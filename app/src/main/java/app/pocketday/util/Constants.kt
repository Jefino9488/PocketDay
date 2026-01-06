package app.pocketday.util

/**
 * App-wide constants. No hardcoded values in UI.
 */
object BudgetDefaults {
    const val DEFAULT_DAILY_BUDGET = 300.0
    const val DEFAULT_WEEKEND_BUDGET = 400.0
    
    // Meal allocation percentages (must sum to 1.0)
    const val BREAKFAST_PERCENT = 0.20
    const val LUNCH_PERCENT = 0.35
    const val SNACKS_PERCENT = 0.25
    const val BUFFER_PERCENT = 0.20
}

object NotificationDefaults {
    const val MAX_DAILY_NOTIFICATIONS = 3
    const val COOLDOWN_HOURS = 2
    const val CHANNEL_ID = "pocketday_meals"
    const val CHANNEL_NAME = "Meal Check-ins"
}

object UIDefaults {
    const val ANIMATION_DURATION_MS = 300
    const val DEBOUNCE_DELAY_MS = 300L
}
