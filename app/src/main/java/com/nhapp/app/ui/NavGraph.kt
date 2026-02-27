package com.nhapp.app.ui

import androidx.compose.runtime.Composable
import androidx.navigation.NavController
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.navArgument
import com.nhapp.app.ui.screens.ChatDetailScreen
import com.nhapp.app.ui.screens.ChatListScreen
import com.nhapp.app.ui.screens.LoginScreen
import com.nhapp.app.ui.screens.ProfileScreen
import com.nhapp.app.ui.screens.SearchScreen

@Composable
fun NavGraph(navController: NavController) {
    NavHost(
        navController = navController as NavHostController,
        startDestination = "login"
    ) {
        composable("login") {
            LoginScreen(navController)
        }
        composable("chat_list") {
            ChatListScreen(navController)
        }
        composable(
            route = "chat/{chatId}",
            arguments = listOf(navArgument("chatId") { type = NavType.StringType })
        ) { backStackEntry ->
            val chatId = backStackEntry.arguments?.getString("chatId") ?: ""
            ChatDetailScreen(navController, chatId)
        }
        composable("profile") {
            ProfileScreen(navController)
        }
        composable("search") {
            SearchScreen(navController)
        }
    }
}
