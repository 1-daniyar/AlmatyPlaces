package com.example.almatyplaces.presentation.navigation

import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.almatyplaces.presentation.detail.DetailRoute
import com.example.almatyplaces.presentation.edit.EditPlaceRoute
import com.example.almatyplaces.presentation.favorites.FavoritesRoute
import com.example.almatyplaces.presentation.list.ListRoute
import com.example.almatyplaces.presentation.login.LoginRoute
import com.example.almatyplaces.presentation.settings.SettingsRoute

private const val SLIDE_DIVISOR = 4

/** The one NavHost of the single-Activity app. It only wires screens together. */
@Composable
fun AppNavigation(
    startDestination: String,
    onDestinationChanged: (String?) -> Unit
) {
    val navController = rememberNavController()

    val backStackEntry by navController.currentBackStackEntryAsState()
    LaunchedEffect(backStackEntry) { onDestinationChanged(backStackEntry?.destination?.route) }

    NavHost(
        navController = navController,
        startDestination = startDestination,
        enterTransition = { slideInHorizontally(initialOffsetX = { it / SLIDE_DIVISOR }) + fadeIn() },
        exitTransition = { fadeOut() },
        popEnterTransition = { fadeIn() },
        popExitTransition = { slideOutHorizontally(targetOffsetX = { it / SLIDE_DIVISOR }) + fadeOut() }
    ) {
        composable(Routes.LOGIN) {
            LoginRoute(
                onSignedIn = {
                    navController.navigate(Routes.LIST) {
                        popUpTo(Routes.LOGIN) { inclusive = true }
                    }
                }
            )
        }
        composable(Routes.LIST) {
            ListRoute(
                onPlaceClick = { navController.navigate(Routes.detail(it)) },
                onFavoritesClick = { navController.navigate(Routes.FAVORITES) },
                onSettingsClick = { navController.navigate(Routes.SETTINGS) },
                onAddClick = { navController.navigate(Routes.edit()) },
                onSignedOut = {
                    navController.navigate(Routes.LOGIN) {
                        popUpTo(navController.graph.id) { inclusive = true }
                    }
                }
            )
        }
        composable(
            route = Routes.DETAIL,
            arguments = listOf(navArgument(Routes.ARG_PLACE_ID) { type = NavType.IntType })
        ) { entry ->
            val placeId = entry.arguments?.getInt(Routes.ARG_PLACE_ID) ?: Routes.NEW_PLACE_ID
            DetailRoute(
                placeId = placeId,
                onBack = { navController.popBackStack() },
                onEdit = { navController.navigate(Routes.edit(placeId)) }
            )
        }
        composable(Routes.FAVORITES) {
            FavoritesRoute(
                onPlaceClick = { navController.navigate(Routes.detail(it)) },
                onBack = { navController.popBackStack() }
            )
        }
        composable(
            route = Routes.EDIT,
            arguments = listOf(
                navArgument(Routes.ARG_PLACE_ID) {
                    type = NavType.IntType
                    defaultValue = Routes.NEW_PLACE_ID
                }
            )
        ) { entry ->
            EditPlaceRoute(
                placeId = entry.arguments?.getInt(Routes.ARG_PLACE_ID) ?: Routes.NEW_PLACE_ID,
                onDone = { navController.popBackStack() },
                onBack = { navController.popBackStack() }
            )
        }
        composable(Routes.SETTINGS) {
            SettingsRoute(onBack = { navController.popBackStack() })
        }
    }
}
