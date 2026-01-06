package app.pocketday

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.automirrored.filled.List
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.core.content.ContextCompat
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import app.pocketday.presentation.navigation.NavGraph
import app.pocketday.presentation.navigation.Screen
import app.pocketday.presentation.theme.ThemePreferences
import dagger.hilt.android.AndroidEntryPoint
import top.yukonga.miuix.kmp.basic.NavigationBar
import top.yukonga.miuix.kmp.basic.NavigationItem
import top.yukonga.miuix.kmp.basic.Scaffold
import top.yukonga.miuix.kmp.theme.ColorSchemeMode
import top.yukonga.miuix.kmp.theme.MiuixTheme
import top.yukonga.miuix.kmp.theme.ThemeController

@AndroidEntryPoint
class MainActivity : ComponentActivity() {

    private val requestPermissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) { /* Handle permission results */ }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        requestRequiredPermissions()
        
        setContent {
            PocketDayAppContent()
        }
    }

    private fun requestRequiredPermissions() {
        val permissions = mutableListOf<String>()

        if (ContextCompat.checkSelfPermission(this, Manifest.permission.RECEIVE_SMS) 
            != PackageManager.PERMISSION_GRANTED) {
            permissions.add(Manifest.permission.RECEIVE_SMS)
        }
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.READ_SMS) 
            != PackageManager.PERMISSION_GRANTED) {
            permissions.add(Manifest.permission.READ_SMS)
        }

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            if (ContextCompat.checkSelfPermission(this, Manifest.permission.POST_NOTIFICATIONS) 
                != PackageManager.PERMISSION_GRANTED) {
                permissions.add(Manifest.permission.POST_NOTIFICATIONS)
            }
        }

        if (permissions.isNotEmpty()) {
            requestPermissionLauncher.launch(permissions.toTypedArray())
        }
    }
}

@Composable

private fun PocketDayAppContent() {
    val context = LocalContext.current
    val themePreferences = remember { ThemePreferences(context) }
    val savedThemeMode by themePreferences.themeMode.collectAsState(initial = ColorSchemeMode.System)
    
    // Create ThemeController with saved mode
    val themeController = remember { ThemeController(savedThemeMode) }
    
    MiuixTheme(controller = themeController) {
        PocketDayRoot(
            themeController = themeController,
            themePreferences = themePreferences,
            currentMode = savedThemeMode
        )
    }
}

private data class NavItemData(
    val label: String,
    val icon: ImageVector,
    val route: String
)

@Composable
private fun PocketDayRoot(
    themeController: ThemeController,
    themePreferences: ThemePreferences,
    currentMode: ColorSchemeMode
) {
    val navController = rememberNavController()
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route

    val navItemsData = remember {
        listOf(
            NavItemData("Home", Icons.Filled.Home, Screen.Dashboard.route),
            NavItemData("History", Icons.AutoMirrored.Filled.List, Screen.Transactions.route),
            NavItemData("Settings", Icons.Filled.Settings, Screen.Settings.route)
        )
    }

    val miuixNavItems = remember(navItemsData) {
        navItemsData.map { NavigationItem(it.label, it.icon) }
    }

    val selectedIndex = remember(currentRoute) {
        navItemsData.indexOfFirst { it.route == currentRoute }.coerceAtLeast(0)
    }

    val showBottomBar = currentRoute != Screen.AddTransaction.route

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        bottomBar = {
            if (showBottomBar) {
                NavigationBar(
                    items = miuixNavItems,
                    selected = selectedIndex,
                    onClick = { index ->
                        val route = navItemsData[index].route
                        navController.navigate(route) {
                            popUpTo(navController.graph.findStartDestination().id) {
                                saveState = true
                            }
                            launchSingleTop = true
                            restoreState = true
                        }
                    }
                )
            }
        }
    ) { innerPadding ->
        NavGraph(
            navController = navController,
            modifier = Modifier.padding(innerPadding),
            themePreferences = themePreferences,
            currentThemeMode = currentMode
        )
    }
}