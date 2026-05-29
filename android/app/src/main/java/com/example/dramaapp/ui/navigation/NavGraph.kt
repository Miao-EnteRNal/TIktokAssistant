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
import com.example.dramaapp.ui.screen.seriesdetail.SeriesDetailScreen
import com.example.dramaapp.ui.screen.videodetail.VideoDetailScreen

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
            arguments = listOf(
                navArgument("videoId") { type = NavType.LongType },
                navArgument("videoTitle") { type = NavType.StringType },
                navArgument("videoUrl") { type = NavType.StringType },
                navArgument("startPosition") { type = NavType.LongType; defaultValue = 0L }
            )
        ) { backStackEntry ->
            val videoId = backStackEntry.arguments?.getLong("videoId") ?: return@composable
            val videoTitle = backStackEntry.arguments?.getString("videoTitle")?.let {
                java.net.URLDecoder.decode(it, "UTF-8")
            } ?: "视频播放"
            val videoUrl = backStackEntry.arguments?.getString("videoUrl")?.let {
                java.net.URLDecoder.decode(it, "UTF-8")
            } ?: return@composable
            val startPosition = backStackEntry.arguments?.getLong("startPosition") ?: 0L

            FullPlayerScreen(
                videoId = videoId,
                videoTitle = videoTitle,
                videoUrl = videoUrl,
                startPosition = startPosition,
                onBack = { navController.popBackStack() }
            )
        }

        composable(
            route = Screen.SeriesDetail.route,
            arguments = listOf(navArgument("seriesId") { type = NavType.LongType })
        ) { backStackEntry ->
            val seriesId = backStackEntry.arguments?.getLong("seriesId") ?: return@composable
            SeriesDetailScreen(navController = navController, seriesId = seriesId)
        }

        composable(
            route = Screen.VideoDetail.route,
            arguments = listOf(
                navArgument("videoId") { type = NavType.LongType },
                navArgument("seriesId") { type = NavType.LongType }
            )
        ) { backStackEntry ->
            val videoId = backStackEntry.arguments?.getLong("videoId") ?: return@composable
            val seriesId = backStackEntry.arguments?.getLong("seriesId") ?: return@composable
            VideoDetailScreen(navController = navController, videoId = videoId, seriesId = seriesId)
        }

        composable(Screen.Profile.route) {
            ProfileScreen(navController = navController)
        }
    }
}