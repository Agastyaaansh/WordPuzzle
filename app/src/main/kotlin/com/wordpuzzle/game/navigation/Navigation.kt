package com.wordpuzzle.game.navigation

import androidx.compose.animation.AnimatedContentTransitionScope
import androidx.compose.animation.core.tween
import androidx.compose.runtime.Composable
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.navArgument
import com.wordpuzzle.game.presentation.gameplay.GameplayScreen
import com.wordpuzzle.game.presentation.home.HomeScreen
import com.wordpuzzle.game.presentation.levelselect.LevelSelectScreen

sealed class Screen(val route: String) {
    object Home : Screen("home")
    object LevelSelect : Screen("level_select")
    object Gameplay : Screen("gameplay/{levelId}") {
        fun createRoute(levelId: Int) = "gameplay/$levelId"
    }
}

@Composable
fun WordPuzzleNavHost(navController: NavHostController) {
    NavHost(
        navController = navController,
        startDestination = Screen.Home.route
    ) {
        composable(
            route = Screen.Home.route,
            enterTransition = {
                slideIntoContainer(
                    AnimatedContentTransitionScope.SlideDirection.Right,
                    tween(300)
                )
            },
            exitTransition = {
                slideOutOfContainer(
                    AnimatedContentTransitionScope.SlideDirection.Left,
                    tween(300)
                )
            }
        ) {
            HomeScreen(
                onPlayClick = {
                    navController.navigate(Screen.LevelSelect.route) {
                        launchSingleTop = true
                    }
                },
                onLevelSelectClick = {
                    navController.navigate(Screen.LevelSelect.route) {
                        launchSingleTop = true
                    }
                }
            )
        }

        composable(
            route = Screen.LevelSelect.route,
            enterTransition = {
                slideIntoContainer(
                    AnimatedContentTransitionScope.SlideDirection.Left,
                    tween(300)
                )
            },
            exitTransition = {
                slideOutOfContainer(
                    AnimatedContentTransitionScope.SlideDirection.Left,
                    tween(300)
                )
            },
            popEnterTransition = {
                slideIntoContainer(
                    AnimatedContentTransitionScope.SlideDirection.Right,
                    tween(300)
                )
            },
            popExitTransition = {
                slideOutOfContainer(
                    AnimatedContentTransitionScope.SlideDirection.Right,
                    tween(300)
                )
            }
        ) {
            LevelSelectScreen(
                onLevelSelected = { levelId ->
                    navController.navigate(Screen.Gameplay.createRoute(levelId)) {
                        launchSingleTop = true
                    }
                },
                onBackClick = { navController.popBackStack() }
            )
        }

        composable(
            route = Screen.Gameplay.route,
            arguments = listOf(navArgument("levelId") { type = NavType.IntType }),
            enterTransition = {
                slideIntoContainer(
                    AnimatedContentTransitionScope.SlideDirection.Left,
                    tween(400)
                )
            },
            popExitTransition = {
                slideOutOfContainer(
                    AnimatedContentTransitionScope.SlideDirection.Right,
                    tween(400)
                )
            }
        ) { backStackEntry ->
            val levelId = backStackEntry.arguments?.getInt("levelId") ?: 1
            GameplayScreen(
                levelId = levelId,
                onExitToLevelSelect = {
                    navController.navigate(Screen.LevelSelect.route) {
                        popUpTo(Screen.LevelSelect.route) { inclusive = true }
                        launchSingleTop = true
                    }
                },
                onNextLevel = { nextLevelId ->
                    navController.navigate(Screen.Gameplay.createRoute(nextLevelId)) {
                        popUpTo(Screen.Gameplay.route) { inclusive = true }
                        launchSingleTop = true
                    }
                }
            )
        }
    }
}
