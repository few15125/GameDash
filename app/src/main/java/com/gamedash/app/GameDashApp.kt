package com.gamedash.app

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.gamedash.app.ui.components.FloatingNavBar
import com.gamedash.app.ui.components.FloatingNavBarDefaults
import com.gamedash.app.ui.components.FloatingNavItem
import com.gamedash.app.ui.detail.GameDetailScreen
import com.gamedash.app.ui.home.HomeScreen
import com.gamedash.app.ui.settings.SettingsScreen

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
        FloatingNavItem(ROUTE_HOME, "Beranda", Icons.Filled.Home, Icons.Outlined.Home),
        FloatingNavItem(ROUTE_SETTINGS, "Pengaturan", Icons.Filled.Settings, Icons.Outlined.Settings),
    )
    val barVisible = items.any { it.route == route }

    // Ruang bawah agar konten layar tidak tertutup bar melayang.
    val navBarInset = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()
    val contentBottomInset =
        FloatingNavBarDefaults.Height + FloatingNavBarDefaults.BottomMargin + navBarInset + 8.dp

    Box(
        Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
    ) {
        NavHost(
            navController = nav,
            startDestination = ROUTE_HOME,
            modifier = Modifier.fillMaxSize(),
        ) {
            composable(ROUTE_HOME) {
                HomeScreen(
                    games = games,
                    onGameClick = { pkg -> nav.navigate("game/$pkg") },
                    bottomInset = contentBottomInset,
                )
            }
            composable(ROUTE_SETTINGS) {
                SettingsScreen(
                    dynamicColor = dynamicColor,
                    onDynamicColorChange = vm::setDynamicColor,
                    bottomInset = contentBottomInset,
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

        AnimatedVisibility(
            visible = barVisible,
            modifier = Modifier.align(Alignment.BottomCenter),
            enter = slideInVertically { it } + fadeIn(),
            exit = slideOutVertically { it } + fadeOut(),
        ) {
            FloatingNavBar(
                items = items,
                selectedRoute = route,
                onItemClick = { item ->
                    nav.navigate(item.route) {
                        popUpTo(ROUTE_HOME) { saveState = true }
                        launchSingleTop = true
                        restoreState = true
                    }
                },
                modifier = Modifier
                    .navigationBarsPadding()
                    .padding(bottom = FloatingNavBarDefaults.BottomMargin),
            )
        }
    }
}
