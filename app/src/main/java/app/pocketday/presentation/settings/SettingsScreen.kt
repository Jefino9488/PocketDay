package app.pocketday.presentation.settings

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import app.pocketday.presentation.theme.ThemePreferences
import app.pocketday.util.BudgetDefaults
import kotlinx.coroutines.launch
import top.yukonga.miuix.kmp.basic.Card
import top.yukonga.miuix.kmp.basic.Icon
import top.yukonga.miuix.kmp.basic.IconButton
import top.yukonga.miuix.kmp.basic.Scaffold
import top.yukonga.miuix.kmp.basic.SmallTitle
import top.yukonga.miuix.kmp.basic.SmallTopAppBar
import top.yukonga.miuix.kmp.basic.Text
import top.yukonga.miuix.kmp.basic.TextField
import top.yukonga.miuix.kmp.extra.SuperArrow
import top.yukonga.miuix.kmp.extra.SuperDropdown
import top.yukonga.miuix.kmp.extra.SuperSwitch
import top.yukonga.miuix.kmp.theme.ColorSchemeMode
import top.yukonga.miuix.kmp.theme.MiuixTheme

@Composable
fun SettingsScreen(
    onNavigateBack: () -> Unit,
    themePreferences: ThemePreferences? = null,
    currentThemeMode: ColorSchemeMode = ColorSchemeMode.System,
    viewModel: SettingsViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsState()
    val scope = rememberCoroutineScope()
    
    // Theme mode selection
    val themeModes = listOf("System", "Light", "Dark")
    var selectedThemeIndex by remember(currentThemeMode) { 
        mutableIntStateOf(
            when (currentThemeMode) {
                ColorSchemeMode.Light -> 1
                ColorSchemeMode.Dark -> 2
                else -> 0
            }
        ) 
    }

    Scaffold(
        topBar = {
            SmallTopAppBar(
                title = "Settings",
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                }
            )
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            // Appearance Section
            SmallTitle(
                text = "Appearance",
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
            )
            
            Card(modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp)) {
                SuperDropdown(
                    title = "Theme",
                    summary = "Choose light, dark, or system theme",
                    items = themeModes,
                    selectedIndex = selectedThemeIndex,
                    onSelectedIndexChange = { index ->
                        selectedThemeIndex = index
                        val mode = when (index) {
                            1 -> ColorSchemeMode.Light
                            2 -> ColorSchemeMode.Dark
                            else -> ColorSchemeMode.System
                        }
                        scope.launch {
                            themePreferences?.setThemeMode(mode)
                        }
                    }
                )
            }

            // Budget Section
            SmallTitle(
                text = "Budget",
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
            )
            
            Card(modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp)) {
                Column {
                    BudgetInputRow(
                        label = "Daily Budget (Weekdays)",
                        value = uiState.dailyBudget,
                        onValueChange = viewModel::updateDailyBudget
                    )
                    BudgetInputRow(
                        label = "Weekend Budget",
                        value = uiState.weekendBudget,
                        onValueChange = viewModel::updateWeekendBudget
                    )
                }
            }

            // Meal Slots Section
            SmallTitle(
                text = "Meal Slots",
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
            )
            
            Card(modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp)) {
                Column {
                    SuperSwitch(
                        title = "Breakfast",
                        summary = "${(BudgetDefaults.BREAKFAST_PERCENT * 100).toInt()}% of daily budget",
                        checked = uiState.breakfastEnabled,
                        onCheckedChange = { viewModel.updateMealEnabled("BREAKFAST", it) }
                    )
                    SuperSwitch(
                        title = "Lunch",
                        summary = "${(BudgetDefaults.LUNCH_PERCENT * 100).toInt()}% of daily budget",
                        checked = uiState.lunchEnabled,
                        onCheckedChange = { viewModel.updateMealEnabled("LUNCH", it) }
                    )
                    SuperSwitch(
                        title = "Snacks",
                        summary = "${(BudgetDefaults.SNACKS_PERCENT * 100).toInt()}% of daily budget",
                        checked = uiState.snacksEnabled,
                        onCheckedChange = { viewModel.updateMealEnabled("SNACKS", it) }
                    )
                    SuperSwitch(
                        title = "Buffer",
                        summary = "${(BudgetDefaults.BUFFER_PERCENT * 100).toInt()}% for unexpected expenses",
                        checked = uiState.bufferEnabled,
                        onCheckedChange = { viewModel.updateMealEnabled("BUFFER", it) }
                    )
                }
            }

            // Savings Section
            SmallTitle(
                text = "Savings",
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
            )
            
            Card(modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp)) {
                SuperSwitch(
                    title = "Carry Forward Savings",
                    summary = "Unspent money carries to next day",
                    checked = uiState.carryForwardEnabled,
                    onCheckedChange = viewModel::updateCarryForward
                )
            }

            // Notifications Section
            SmallTitle(
                text = "Notifications",
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
            )
            
            Card(modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp)) {
                SuperSwitch(
                    title = "Enable Notifications",
                    summary = "Meal check-ins and budget alerts",
                    checked = uiState.notificationsEnabled,
                    onCheckedChange = viewModel::updateNotifications
                )
            }

            // About Section
            SmallTitle(
                text = "About",
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
            )
            
            Card(modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp)) {
                SuperArrow(
                    title = "Version",
                    summary = "1.0.0",
                    onClick = { }
                )
            }

            Spacer(modifier = Modifier.height(32.dp))
        }
    }
}

@Composable
private fun BudgetInputRow(
    label: String,
    value: Double,
    onValueChange: (Double) -> Unit
) {
    var textValue by remember(value) { mutableStateOf(value.toLong().toString()) }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(16.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = label,
            modifier = Modifier.weight(1f)
        )
        TextField(
            value = textValue,
            onValueChange = { newValue ->
                if (newValue.isEmpty() || newValue.matches(Regex("^\\d+$"))) {
                    textValue = newValue
                    newValue.toDoubleOrNull()?.let { onValueChange(it) }
                }
            },
            modifier = Modifier.weight(0.5f),
            label = "₹",
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
        )
    }
}
