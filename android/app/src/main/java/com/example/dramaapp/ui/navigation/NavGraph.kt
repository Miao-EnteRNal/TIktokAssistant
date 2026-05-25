package com.example.dramaapp.ui.navigation

import androidx.compose.animation.AnimatedContentTransitionScope
import androidx.compose.animation.core.tween
import androidx.compose.runtime.Composable
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.navArgument
import com.example.dramaapp.ui.screen.home.HomeScreen
import com.example.dramaapp.ui.screen.player.VideoPlayerScreen
import com.example.dramaapp.ui.screen.player.FullPlayerScreen
import com.example.dramaapp.ui.screen.auth.LoginScreen
import com.example.dramaapp.ui.screen.auth.RegisterScreen
import com.example.dramaapp.ui.screen.auth.RecoverScreen
import com.example.dramaapp.ui.screen.profile.ProfileScreen

@Composable
fun DramaNavGraph(
    navController: NavHostController
) {
    NavHost(
        navController = navController,
        startDestination = Screen.Login.route
    ) {
        composable(Screen.Login.route) {
            LoginScreen(navController = navController)
        }

        composable(Screen.Register.route) {
            RegisterScreen(navController = navController)
        }

        composable(Screen.Recover.route) {
            RecoverScreen(navController = navController)
        }

        composable(Screen.VideoList.route) {
            HomeScreen(navController = navController)
        }

        composable(
            route = Screen.VideoPlayer.route,
            arguments = listOf(
                navArgument("videoId") { type = NavType.LongType }
            )
        ) { backStackEntry ->
            val videoId = backStackEntry.arguments?.getLong("videoId") ?: return@composable
            VideoPlayerScreen(videoId = videoId)
        }

        composable(
            route = Screen.FullPlayer.route,
            arguments = listOf(navArgument("videoId") { type = NavType.LongType })
        ) { backStackEntry ->
            val videoId = backStackEntry.arguments?.getLong("videoId") ?: return@composable
            FullPlayerScreen(
                videoId = videoId,
                videoTitle = "视频播放",
                onBack = { navController.popBackStack() }
            )
        }

        composable(Screen.Profile.route) {
            ProfileScreen(navController = navController)
        }
    }
}
