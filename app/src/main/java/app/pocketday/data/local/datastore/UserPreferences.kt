package app.pocketday.data.local.datastore

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.doublePreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "user_preferences")

@Singleton
class UserPreferences @Inject constructor(
    @ApplicationContext private val context: Context
) {
    companion object {
        private val DAILY_BUDGET = doublePreferencesKey("daily_budget")
        private val WEEKEND_BUDGET = doublePreferencesKey("weekend_budget")
        private val BREAKFAST_ENABLED = booleanPreferencesKey("breakfast_enabled")
        private val LUNCH_ENABLED = booleanPreferencesKey("lunch_enabled")
        private val SNACKS_ENABLED = booleanPreferencesKey("snacks_enabled")
        private val BUFFER_ENABLED = booleanPreferencesKey("buffer_enabled")
        private val CARRY_FORWARD_ENABLED = booleanPreferencesKey("carry_forward_enabled")
        private val NOTIFICATIONS_ENABLED = booleanPreferencesKey("notifications_enabled")
        private val MAX_DAILY_NOTIFICATIONS = intPreferencesKey("max_daily_notifications")
        private val ONBOARDING_COMPLETED = booleanPreferencesKey("onboarding_completed")
        
        // Default values
        const val DEFAULT_DAILY_BUDGET = 300.0
        const val DEFAULT_WEEKEND_BUDGET = 400.0
        const val DEFAULT_MAX_NOTIFICATIONS = 3
    }

    val dailyBudget: Flow<Double> = context.dataStore.data.map { prefs ->
        prefs[DAILY_BUDGET] ?: DEFAULT_DAILY_BUDGET
    }

    val weekendBudget: Flow<Double> = context.dataStore.data.map { prefs ->
        prefs[WEEKEND_BUDGET] ?: DEFAULT_WEEKEND_BUDGET
    }

    val breakfastEnabled: Flow<Boolean> = context.dataStore.data.map { prefs ->
        prefs[BREAKFAST_ENABLED] ?: true
    }

    val lunchEnabled: Flow<Boolean> = context.dataStore.data.map { prefs ->
        prefs[LUNCH_ENABLED] ?: true
    }

    val snacksEnabled: Flow<Boolean> = context.dataStore.data.map { prefs ->
        prefs[SNACKS_ENABLED] ?: true
    }

    val bufferEnabled: Flow<Boolean> = context.dataStore.data.map { prefs ->
        prefs[BUFFER_ENABLED] ?: true
    }

    val carryForwardEnabled: Flow<Boolean> = context.dataStore.data.map { prefs ->
        prefs[CARRY_FORWARD_ENABLED] ?: true
    }

    val notificationsEnabled: Flow<Boolean> = context.dataStore.data.map { prefs ->
        prefs[NOTIFICATIONS_ENABLED] ?: true
    }

    val maxDailyNotifications: Flow<Int> = context.dataStore.data.map { prefs ->
        prefs[MAX_DAILY_NOTIFICATIONS] ?: DEFAULT_MAX_NOTIFICATIONS
    }

    val onboardingCompleted: Flow<Boolean> = context.dataStore.data.map { prefs ->
        prefs[ONBOARDING_COMPLETED] ?: false
    }

    suspend fun setDailyBudget(budget: Double) {
        context.dataStore.edit { prefs ->
            prefs[DAILY_BUDGET] = budget
        }
    }

    suspend fun setWeekendBudget(budget: Double) {
        context.dataStore.edit { prefs ->
            prefs[WEEKEND_BUDGET] = budget
        }
    }

    suspend fun setMealEnabled(meal: String, enabled: Boolean) {
        context.dataStore.edit { prefs ->
            when (meal) {
                "BREAKFAST" -> prefs[BREAKFAST_ENABLED] = enabled
                "LUNCH" -> prefs[LUNCH_ENABLED] = enabled
                "SNACKS" -> prefs[SNACKS_ENABLED] = enabled
                "BUFFER" -> prefs[BUFFER_ENABLED] = enabled
            }
        }
    }

    suspend fun setCarryForwardEnabled(enabled: Boolean) {
        context.dataStore.edit { prefs ->
            prefs[CARRY_FORWARD_ENABLED] = enabled
        }
    }

    suspend fun setNotificationsEnabled(enabled: Boolean) {
        context.dataStore.edit { prefs ->
            prefs[NOTIFICATIONS_ENABLED] = enabled
        }
    }

    suspend fun setOnboardingCompleted(completed: Boolean) {
        context.dataStore.edit { prefs ->
            prefs[ONBOARDING_COMPLETED] = completed
        }
    }
}
