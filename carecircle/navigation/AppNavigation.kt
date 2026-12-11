package com.example.carecircle.navigation

import com.example.carecircle.ui.splash.SplashScreen
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.BarChart
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.carecircle.ui.auth.LoginScreen
import com.example.carecircle.ui.auth.SignUpScreen
import com.example.carecircle.ui.home.HomeScreen
import com.example.carecircle.ui.profile.ProfileScreen
import com.example.carecircle.ui.reports.ReportsScreen
import com.example.carecircle.ui.schedule.ScheduleScreen
import com.example.carecircle.ui.settings.SettingsScreen
import com.example.carecircle.ui.theme.CareBg
import com.example.carecircle.ui.theme.CareLavender
import com.example.carecircle.ui.theme.CarePurple
import com.google.firebase.auth.FirebaseAuth

private data class TabItem(val route: String, val label: String, val icon: ImageVector)

private val tabItems = listOf(
    TabItem("home", "Home", Icons.Default.Home),
    TabItem("schedule", "Schedule", Icons.Default.DateRange),
    TabItem("reports", "Reports", Icons.Default.BarChart),
    TabItem("settings", "Settings", Icons.Default.Settings)
)

@Composable
fun AppNavigation() {
    val nav = rememberNavController()
    val auth = FirebaseAuth.getInstance()

    // Firebase keeps the user signed in between app launches
    val afterSplash = if (auth.currentUser != null) "home" else "login"
    val start = "splash"

    val backStackEntry by nav.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route
    val showBottomBar = tabItems.any { it.route == currentRoute }

    fun goTab(route: String) {
        nav.navigate(route) {
            popUpTo("home") { saveState = true }
            launchSingleTop = true
            restoreState = true
        }
    }

    val logout = {
        auth.signOut()
        nav.navigate("login") { popUpTo("home") { inclusive = true } }
        Unit
    }

    Scaffold(
        containerColor = CareBg,
        bottomBar = {
            if (showBottomBar) {
                NavigationBar(containerColor = Color.White) {
                    tabItems.forEach { tab ->
                        NavigationBarItem(
                            selected = currentRoute == tab.route,
                            onClick = { goTab(tab.route) },
                            icon = { Icon(tab.icon, tab.label) },
                            label = { Text(tab.label) },
                            colors = NavigationBarItemDefaults.colors(
                                selectedIconColor = CarePurple,
                                selectedTextColor = CarePurple,
                                indicatorColor = CareLavender
                            )
                        )
                    }
                }
            }
        }
    ) { inner ->
        NavHost(
            navController = nav,
            startDestination = start,
            modifier = Modifier.padding(inner).consumeWindowInsets(inner)
        ) {
            composable("splash") {
                SplashScreen(
                    onFinished = {
                        nav.navigate(afterSplash) { popUpTo("splash") { inclusive = true } }
                    }
                )
            }
            composable("login") {
                LoginScreen(
                    onLoginSuccess = { nav.navigate("home") { popUpTo("login") { inclusive = true } } },
                    onCreateAccount = { nav.navigate("signup") }
                )
            }
            composable("signup") {
                SignUpScreen(
                    onSignUpSuccess = { nav.navigate("home") { popUpTo("login") { inclusive = true } } },
                    onBack = { nav.popBackStack() }
                )
            }
            composable("home") {
                val user = auth.currentUser
                val firstName = user?.displayName?.takeIf { it.isNotBlank() }?.substringBefore(" ")
                    ?: user?.email?.substringBefore("@")
                    ?: "there"
                HomeScreen(
                    userName = firstName,
                    onLogout = logout,
                    onSchedule = { goTab("schedule") },
                    onProfile = { nav.navigate("profile") },
                    onReports = { goTab("reports") }
                )
            }
            composable("schedule") {
                ScheduleScreen(
                    onBack = { goTab("home") },
                    onScheduled = { goTab("home") }
                )
            }
            composable("reports") {
                ReportsScreen(onBack = { goTab("home") })
            }
            composable("settings") {
                SettingsScreen(
                    onBack = { goTab("home") },
                    onLogout = logout
                )
            }
            composable("profile") {
                ProfileScreen(
                    onBack = { nav.popBackStack() },
                    onJoined = { nav.navigate("home") { popUpTo("home") { inclusive = true } } }
                )
            }
        }
    }
}