package com.example.dramaapp.ui.navigation

import androidx.compose.animation.AnimatedContentTransitionScope
import androidx.compose.animation.core.tween
import androidx.compose.runtime.Composable
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.navArgument
import com.example.dramaapp.ui.screen.video.VideoListScreen
import com.example.dramaapp.ui.screen.player.VideoPlayerScreen

@Composable
fun DramaNavGraph(
    navController: NavHostController
) {
    NavHost(
        navController = navController,
        startDestination = Screen.VideoList.route
    ) {
        composable(Screen.VideoList.route) {
            VideoListScreen(navController = navController)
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
    }
}
