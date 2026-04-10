package com.sharemusic.app.ui

import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.List
import androidx.compose.material.icons.filled.Person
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
import androidx.compose.ui.platform.LocalContext
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.sharemusic.app.shareMusicApp
import com.sharemusic.app.ui.screens.HomeScreen
import com.sharemusic.app.ui.screens.LoginScreen
import com.sharemusic.app.ui.screens.MyListScreen
import com.sharemusic.app.ui.screens.ProfileScreen
import com.sharemusic.app.ui.screens.SettingsScreen

object Routes {
    const val Home = "home"
    const val MyList = "mylist"
    const val Profile = "profile"
    const val Settings = "settings"
    const val Login = "login"
}

private data class Tab(val route: String, val label: String, val icon: ImageVector)

private val tabs = listOf(
    Tab(Routes.Home, "首页", Icons.Default.Home),
    Tab(Routes.MyList, "我的歌单", Icons.Default.List),
    Tab(Routes.Profile, "我的", Icons.Default.Person),
    Tab(Routes.Settings, "设置", Icons.Default.Settings),
)

@Composable
fun ShareMusicApp() {
    val navController = rememberNavController()
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val current = navBackStackEntry?.destination
    val showBar = current?.route != Routes.Login

    Scaffold(
        bottomBar = {
            if (!showBar) return@Scaffold
            NavigationBar {
                tabs.forEach { tab ->
                    val selected = current?.hierarchy?.any { it.route == tab.route } == true
                    NavigationBarItem(
                        selected = selected,
                        onClick = {
                            navController.navigate(tab.route) {
                                popUpTo(navController.graph.findStartDestination().id) {
                                    saveState = true
                                }
                                launchSingleTop = true
                                restoreState = true
                            }
                        },
                        icon = { Icon(tab.icon, contentDescription = tab.label) },
                        label = { Text(tab.label) },
                    )
                }
            }
        },
    ) { padding ->
        val ctx = LocalContext.current
        val app = ctx.shareMusicApp()
        NavHost(
            navController = navController,
            startDestination = Routes.Home,
            modifier = Modifier.padding(padding),
        ) {
            composable(Routes.Home) {
                HomeScreen(
                    app = app,
                    onNeedLogin = { navController.navigate(Routes.Login) },
                )
            }
            composable(Routes.MyList) {
                MyListScreen(
                    app = app,
                    onNeedLogin = { navController.navigate(Routes.Login) },
                )
            }
            composable(Routes.Profile) {
                ProfileScreen(
                    app = app,
                    onNeedLogin = { navController.navigate(Routes.Login) },
                )
            }
            composable(Routes.Settings) {
                SettingsScreen(app = app)
            }
            composable(Routes.Login) {
                LoginScreen(
                    app = app,
                    onDone = { navController.popBackStack() },
                )
            }
        }
    }
}
