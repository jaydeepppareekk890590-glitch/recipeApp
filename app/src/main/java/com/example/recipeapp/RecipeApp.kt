package com.example.recipeapp

import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.navArgument

@Composable
fun RecipeApp(navController: NavHostController, model: MainViewModel = viewModel()) {
    val state by model.state.collectAsState()
    NavHost(navController = navController, startDestination = screen.recipeScreen.route) {
        composable(screen.recipeScreen.route) {
            RecipeScreen(state, retry = model::reload) { category -> navController.navigate("category/${category.idCategory}") { launchSingleTop = true } }
        }
        composable(screen.DetailScreen.route, arguments = listOf(navArgument("id") { type = NavType.StringType })) { entry ->
            CategoryDetails(state.list.firstOrNull { it.idCategory == entry.arguments?.getString("id") }, state.loading, state.failed,
                back = { navController.navigateUp() }, retry = model::reload)
        }
    }
}
