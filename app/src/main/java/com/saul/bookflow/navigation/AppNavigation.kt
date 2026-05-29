package com.saul.bookflow.navigation

import androidx.compose.runtime.Composable
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.saul.bookflow.ui.screens.HomeScreen
import com.saul.bookflow.ui.viewmodel.BookViewModel


@Composable
fun AppNavigation() {

    val navController = rememberNavController()

    NavHost(
        navController = navController,
        startDestination = "home"
    ) {

        composable("home") {

            val viewModel: BookViewModel = hiltViewModel()

            HomeScreen(
                navController = navController
            )
        }
    }
}