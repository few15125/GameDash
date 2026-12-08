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
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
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
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.gamedash.app.ui.components.FloatingNavBar
import com.gamedash.app.ui.components.FloatingNavBarDefaults
import com.gamedash.app.ui.components.FloatingNavItem
import com.gamedash.app.ui.home.HomeScreen
import com.gamedash.app.ui.settings.SettingsScreen

private const val ROUTE_HOME = "home"
private const val ROUTE_SETTINGS = "settings"

@Composable
fun GameDashApp(vm: MainViewModel) {
    val nav = rememberNavController()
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
    val swipeThreshold = with(LocalDensity.current) {
        80.dp.toPx()
    }

    Box(
        Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
    ) {
        NavHost(
            navController = nav,
            startDestination = ROUTE_HOME,
            modifier = Modifier
    .fillMaxSize()
    .pointerInput(route) {
        var totalDrag = 0f

        detectHorizontalDragGestures(
            onHorizontalDrag = { _, dragAmount ->
                totalDrag += dragAmount
            },
            onDragEnd = {
                when {
                    totalDrag < -swipeThreshold &&
                        route == ROUTE_HOME -> {
                        nav.navigate(ROUTE_SETTINGS) {
                            launchSingleTop = true
                        }
                    }

                    totalDrag > swipeThreshold &&
                        route == ROUTE_SETTINGS -> {
                        nav.popBackStack()
                    }
                }

                totalDrag = 0f
            },
            onDragCancel = {
                totalDrag = 0f
            }
        )
    },
        ) {
            composable(ROUTE_HOME) {
                HomeScreen(
                    bottomInset = contentBottomInset
                )
            }
            composable(ROUTE_SETTINGS) {
                SettingsScreen(
                    dynamicColor = dynamicColor,
                    onDynamicColorChange = vm::setDynamicColor,
                    bottomInset = contentBottomInset,
                )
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
