package com.example.carecircle.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.carecircle.ui.auth.LoginScreen
import com.example.carecircle.ui.auth.SignUpScreen
import com.example.carecircle.ui.home.HomeScreen
import com.example.carecircle.ui.profile.ProfileScreen
import com.example.carecircle.ui.schedule.ScheduleScreen
import com.google.firebase.auth.FirebaseAuth

@Composable
fun AppNavigation() {
    val nav = rememberNavController()
    val auth = FirebaseAuth.getInstance()

    // Firebase keeps the user signed in between app launches
    val start = if (auth.currentUser != null) "home" else "login"

    NavHost(navController = nav, startDestination = start) {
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
                onLogout = {
                    auth.signOut()
                    nav.navigate("login") { popUpTo("home") { inclusive = true } }
                },
                onSchedule = { nav.navigate("schedule") },
                onProfile = { nav.navigate("profile") }
            )
        }
        composable("schedule") {
            ScheduleScreen(
                onBack = { nav.popBackStack() },
                onScheduled = { nav.popBackStack() }
            )
        }
        composable("profile") {
            ProfileScreen(onBack = { nav.popBackStack() })
        }
    }
}