package com.grameenlight.ui

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AdminPanelSettings
import androidx.compose.material.icons.filled.Analytics
import androidx.compose.material.icons.filled.Dashboard
import androidx.compose.material.icons.filled.Map
import androidx.compose.material.icons.filled.Report
import androidx.compose.material.icons.filled.Timeline
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.navigation.NavType
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.navArgument
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.grameenlight.ui.admin.AdminScreen
import com.grameenlight.ui.analytics.AnalyticsScreen
import com.grameenlight.ui.auth.AuthScreen
import com.grameenlight.ui.dashboard.DashboardScreen
import com.grameenlight.ui.map.PoleMapScreen
import com.grameenlight.ui.reports.QuickReportScreen
import com.grameenlight.ui.splash.SplashScreen
import com.grameenlight.ui.theme.GrameenLightTheme
import com.grameenlight.ui.tracker.RepairTrackerScreen

object Routes {
    const val Splash = "splash"
    const val Auth = "auth"
    const val Dashboard = "dashboard"
    const val Map = "map"
    const val Report = "report"
    const val Tracker = "tracker"
    const val Analytics = "analytics"
    const val Admin = "admin"
}

private fun getBottomItems(isAdmin: Boolean) =
    if (isAdmin) {
        listOf(
            Routes.Dashboard to Icons.Default.Dashboard,
            Routes.Map to Icons.Default.Map,
            Routes.Analytics to Icons.Default.Analytics,
            Routes.Admin to Icons.Default.AdminPanelSettings
        )
    } else {
        listOf(
            Routes.Dashboard to Icons.Default.Dashboard,
            Routes.Map to Icons.Default.Map,
            Routes.Report to Icons.Default.Report,
            Routes.Tracker to Icons.Default.Timeline,
            Routes.Analytics to Icons.Default.Analytics
        )
    }

@Composable
fun GrameenLightAppRoot() {
    val navController = rememberNavController()
    var darkTheme by remember { mutableStateOf(false) }
    val entry by navController.currentBackStackEntryAsState()
    val isAdmin = AuthSession.isAdmin

    val bottomItems = getBottomItems(isAdmin)
    val current = entry?.destination
    val showBottom = current?.route in bottomItems.map { it.first }

    GrameenLightTheme(darkTheme = darkTheme) {
        Scaffold(
            bottomBar = {
                if (showBottom) {
                    NavigationBar {
                        bottomItems.forEach { (route, icon) ->
                            val selected = current?.hierarchy?.any { it.route == route } == true
                            NavigationBarItem(
                                selected = selected,
                                onClick = {
                                    navController.navigate(route) {
                                        popUpTo(navController.graph.findStartDestination().id) { saveState = true }
                                        launchSingleTop = true
                                        restoreState = true
                                    }
                                },
                                icon = { Icon(icon, contentDescription = route) },
                                label = { Text(route.replaceFirstChar { it.uppercase() }) }
                            )
                        }
                    }
                }
            }
        ) { padding ->
            NavHost(navController, startDestination = Routes.Splash, modifier = Modifier) {
                composable(Routes.Splash) {
                    SplashScreen { navController.navigate(Routes.Auth) { popUpTo(Routes.Splash) { inclusive = true } } }
                }
                composable(Routes.Auth) {
                    AuthScreen(
                        onAuthenticated = {
                            navController.navigate(Routes.Dashboard)
                        }
                    )
                }
                composable(Routes.Dashboard) { DashboardScreen(padding, darkTheme, { darkTheme = it }) }
                composable(Routes.Map) {
                    PoleMapScreen(
                        padding = padding,
                        onReportPole = { poleId ->
                            navController.navigate("${Routes.Report}?poleId=$poleId")
                        }
                    )
                }
                composable(
                    route = "${Routes.Report}?poleId={poleId}",
                    arguments = listOf(navArgument("poleId") {
                        type = NavType.StringType
                        nullable = true
                        defaultValue = null
                    })
                ) {
                    QuickReportScreen(padding, it.arguments?.getString("poleId"))
                }
                composable(Routes.Report) { QuickReportScreen(padding, null) }
                composable(Routes.Tracker) { RepairTrackerScreen(padding) }
                composable(Routes.Analytics) { AnalyticsScreen(padding) }
                composable(Routes.Admin) { AdminScreen(padding) }
            }
        }
    }
}
