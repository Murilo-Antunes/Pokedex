package com.naotendo.polkedex.navigation

import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.core.tween
import androidx.compose.runtime.Composable
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.naotendo.polkedex.data.ServiceLocator
import com.naotendo.polkedex.ui.detail.DetailScreen
import com.naotendo.polkedex.ui.detail.DetailViewModel
import com.naotendo.polkedex.ui.home.HomeScreen
import com.naotendo.polkedex.ui.home.HomeViewModel

private object Routes {
    const val HOME = "home"
    const val DETAIL_ARG = "id"
    const val DETAIL = "detail/{$DETAIL_ARG}"
    fun detail(id: Int) = "detail/$id"
}

@Composable
fun PolkedexNavHost() {
    val navController = rememberNavController()

    NavHost(
        navController = navController,
        startDestination = Routes.HOME,
        enterTransition = { fadeIn(tween(300)) + slideInHorizontally(tween(300)) { it / 6 } },
        exitTransition = { fadeOut(tween(200)) },
        popEnterTransition = { fadeIn(tween(300)) },
        popExitTransition = { fadeOut(tween(250)) + slideOutHorizontally(tween(250)) { it / 6 } },
    ) {
        composable(Routes.HOME) {
            val viewModel: HomeViewModel = viewModel(
                factory = viewModelFactory { initializer { HomeViewModel(ServiceLocator.repository) } }
            )
            HomeScreen(
                viewModel = viewModel,
                onPokemonClick = { id -> navController.navigate(Routes.detail(id)) },
            )
        }

        composable(
            route = Routes.DETAIL,
            arguments = listOf(navArgument(Routes.DETAIL_ARG) { type = NavType.IntType }),
        ) { entry ->
            val id = entry.arguments?.getInt(Routes.DETAIL_ARG) ?: return@composable
            val viewModel: DetailViewModel = viewModel(
                key = "detail-$id",
                factory = viewModelFactory { initializer { DetailViewModel(ServiceLocator.repository, id) } },
            )
            DetailScreen(
                viewModel = viewModel,
                onBack = { navController.popBackStack() },
                onPokemonClick = { evolutionId -> navController.navigate(Routes.detail(evolutionId)) },
            )
        }
    }
}
