package com.example.carecircle.navigation

import android.net.Uri
import androidx.compose.runtime.Composable
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.carecircle.ui.auth.LoginScreen
import com.example.carecircle.ui.auth.SignUpScreen
import com.example.carecircle.ui.home.HomeScreen

@Composable
fun AppNavigation() {
    val nav = rememberNavController()

    NavHost(navController = nav, startDestination = "login") {
        composable("login") {
            LoginScreen(
                onLogin = { name -> nav.navigate("home/${Uri.encode(name)}") { popUpTo("login") { inclusive = true } } },
                onCreateAccount = { nav.navigate("signup") }
            )
        }
        composable("signup") {
            SignUpScreen(
                onSignUp = { name -> nav.navigate("home/${Uri.encode(name)}") { popUpTo("login") { inclusive = true } } },
                onBack = { nav.popBackStack() }
            )
        }
        composable(
            route = "home/{name}",
            arguments = listOf(navArgument("name") { type = NavType.StringType })
        ) { entry ->
            HomeScreen(
                userName = entry.arguments?.getString("name") ?: "there",
                onLogout = { nav.navigate("login") { popUpTo("home/{name}") { inclusive = true } } }
            )
        }
    }
}