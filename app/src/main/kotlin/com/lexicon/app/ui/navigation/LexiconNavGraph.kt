package com.lexicon.app.ui.navigation

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import com.lexicon.app.data.repository.LexiconRepository
import com.lexicon.app.ui.screens.home.HomeScreen
import com.lexicon.app.ui.screens.points.PointsScreen
import com.lexicon.app.ui.screens.wordbank.WordBankScreen

sealed class Screen(val route: String) {
    object Home     : Screen("home")
    object WordBank : Screen("wordbank")
    object Points   : Screen("points")
}

@Composable
fun LexiconNavGraph(
    navController: NavHostController,
    repository: LexiconRepository,
    modifier: Modifier = Modifier
) {
    NavHost(
        navController = navController,
        startDestination = Screen.Home.route,
        modifier = modifier
    ) {
        composable(Screen.Home.route) {
            HomeScreen(repository = repository, navController = navController)
        }
        composable(Screen.WordBank.route) {
            WordBankScreen(repository = repository, navController = navController)
        }
        composable(Screen.Points.route) {
            PointsScreen(repository = repository, navController = navController)
        }
    }
}
