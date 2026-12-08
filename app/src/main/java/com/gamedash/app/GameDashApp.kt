package com.gamedash.app

import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.gamedash.app.ui.detail.GameDetailScreen
import com.gamedash.app.ui.home.HomeScreen
import com.gamedash.app.ui.settings.SettingsScreen

private data class BarItem(val route: String, val label: String, val icon: ImageVector)

private const val ROUTE_HOME = "home"
private const val ROUTE_SETTINGS = "settings"
private const val ROUTE_GAME = "game/{pkg}"

@Composable
fun GameDashApp(vm: MainViewModel) {
    val nav = rememberNavController()
    val games by vm.games.collectAsStateWithLifecycle()
    val dynamicColor by vm.dynamicColor.collectAsStateWithLifecycle()
    val entry by nav.currentBackStackEntryAsState()
    val route = entry?.destination?.route

    val items = listOf(
        BarItem(ROUTE_HOME, "Beranda", Icons.Filled.Home),
        BarItem(ROUTE_SETTINGS, "Pengaturan", Icons.Filled.Settings),
    )

    Scaffold(
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        bottomBar = {
            if (items.any { it.route == route }) {
                NavigationBar {
                    items.forEach { item ->
                        NavigationBarItem(
                            selected = route == item.route,
                            onClick = {
                                nav.navigate(item.route) {
                                    popUpTo(ROUTE_HOME) { saveState = true }
                                    launchSingleTop = true
                                    restoreState = true
                                }
                            },
                            icon = { Icon(item.icon, contentDescription = null) },
                            label = { Text(item.label) },
                        )
                    }
                }
            }
        },
    ) { padding ->
        NavHost(
            navController = nav,
            startDestination = ROUTE_HOME,
            modifier = Modifier.padding(padding),
        ) {
            composable(ROUTE_HOME) {
                HomeScreen(games = games, onGameClick = { pkg -> nav.navigate("game/$pkg") })
            }
            composable(ROUTE_SETTINGS) {
                SettingsScreen(
                    dynamicColor = dynamicColor,
                    onDynamicColorChange = vm::setDynamicColor,
                )
            }
            composable(
                route = ROUTE_GAME,
                arguments = listOf(navArgument("pkg") { type = NavType.StringType }),
            ) { backStackEntry ->
                val pkg = backStackEntry.arguments?.getString("pkg")
                val game = games.firstOrNull { it.packageName == pkg }
                if (game != null) {
                    GameDetailScreen(
                        game = game,
                        onBack = { nav.popBackStack() },
                        onProfileChange = { vm.setProfile(game.packageName, it) },
                    )
                }
            }
        }
    }
}
