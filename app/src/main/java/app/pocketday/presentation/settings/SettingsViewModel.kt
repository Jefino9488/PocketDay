package app.pocketday.presentation.settings

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import app.pocketday.data.local.datastore.UserPreferences
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import javax.inject.Inject

data class SettingsUiState(
    val dailyBudget: Double = 300.0,
    val weekendBudget: Double = 400.0,
    val breakfastEnabled: Boolean = true,
    val lunchEnabled: Boolean = true,
    val snacksEnabled: Boolean = true,
    val bufferEnabled: Boolean = true,
    val carryForwardEnabled: Boolean = true,
    val notificationsEnabled: Boolean = true,
    val isLoading: Boolean = true
)

@HiltViewModel
class SettingsViewModel @Inject constructor(
    private val userPreferences: UserPreferences
) : ViewModel() {

    private val _uiState = MutableStateFlow(SettingsUiState())
    val uiState: StateFlow<SettingsUiState> = _uiState.asStateFlow()

    init {
        loadSettings()
    }

    private fun loadSettings() {
        viewModelScope.launch {
            _uiState.value = SettingsUiState(
                dailyBudget = userPreferences.dailyBudget.first(),
                weekendBudget = userPreferences.weekendBudget.first(),
                breakfastEnabled = userPreferences.breakfastEnabled.first(),
                lunchEnabled = userPreferences.lunchEnabled.first(),
                snacksEnabled = userPreferences.snacksEnabled.first(),
                bufferEnabled = userPreferences.bufferEnabled.first(),
                carryForwardEnabled = userPreferences.carryForwardEnabled.first(),
                notificationsEnabled = userPreferences.notificationsEnabled.first(),
                isLoading = false
            )
        }
    }

    fun updateDailyBudget(budget: Double) {
        viewModelScope.launch {
            userPreferences.setDailyBudget(budget)
            _uiState.value = _uiState.value.copy(dailyBudget = budget)
        }
    }

    fun updateWeekendBudget(budget: Double) {
        viewModelScope.launch {
            userPreferences.setWeekendBudget(budget)
            _uiState.value = _uiState.value.copy(weekendBudget = budget)
        }
    }

    fun updateMealEnabled(meal: String, enabled: Boolean) {
        viewModelScope.launch {
            userPreferences.setMealEnabled(meal, enabled)
            _uiState.value = when (meal) {
                "BREAKFAST" -> _uiState.value.copy(breakfastEnabled = enabled)
                "LUNCH" -> _uiState.value.copy(lunchEnabled = enabled)
                "SNACKS" -> _uiState.value.copy(snacksEnabled = enabled)
                "BUFFER" -> _uiState.value.copy(bufferEnabled = enabled)
                else -> _uiState.value
            }
        }
    }

    fun updateCarryForward(enabled: Boolean) {
        viewModelScope.launch {
            userPreferences.setCarryForwardEnabled(enabled)
            _uiState.value = _uiState.value.copy(carryForwardEnabled = enabled)
        }
    }

    fun updateNotifications(enabled: Boolean) {
        viewModelScope.launch {
            userPreferences.setNotificationsEnabled(enabled)
            _uiState.value = _uiState.value.copy(notificationsEnabled = enabled)
        }
    }
}
