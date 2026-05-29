package com.saul.bookflow.ui.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.saul.bookflow.ui.screens.AddBookScreen
import com.saul.bookflow.ui.screens.FinishedBooksScreen
import com.saul.bookflow.ui.screens.FinishedDetailScreen
import com.saul.bookflow.ui.screens.FriendsScreen
import com.saul.bookflow.ui.screens.HomeScreen
import com.saul.bookflow.ui.screens.LibraryScreen
import com.saul.bookflow.ui.screens.ProfileScreen
import com.saul.bookflow.ui.screens.ReadingDetailScreen

@Composable
fun NavGraph() {

    val navController = rememberNavController()

    NavHost(
        navController = navController,
        startDestination = "home"
    ) {

        composable("home") {
            HomeScreen(navController)
        }

        composable("add") {
            AddBookScreen(navController)
        }

        composable("finished") {
            FinishedBooksScreen(navController)
        }

        composable("friends") {
            FriendsScreen(navController)
        }

        composable("profile") {
            ProfileScreen(navController)
        }

        composable("library") {
            LibraryScreen(navController)
        }

        composable(
            route = "finished_detail/{bookId}",
            arguments = listOf(
                navArgument("bookId") {
                    type = NavType.IntType
                }
            )
        ) { backStackEntry ->

            val bookId =
                backStackEntry.arguments?.getInt("bookId") ?: -1

            FinishedDetailScreen(
                navController = navController,
                bookId = bookId
            )
        }

        composable(
            route = "reading_detail/{bookId}",
            arguments = listOf(
                navArgument("bookId") {
                    type = NavType.IntType
                }
            )
        ) { backStackEntry ->

            val bookId =
                backStackEntry.arguments?.getInt("bookId") ?: -1

            ReadingDetailScreen(
                navController = navController,
                bookId = bookId
            )
        }
    }
}