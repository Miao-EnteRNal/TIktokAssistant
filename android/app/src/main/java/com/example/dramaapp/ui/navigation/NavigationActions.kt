package com.example.dramaapp.ui.navigation

import androidx.navigation.NavController

sealed class Screen(val route: String) {
    object VideoList : Screen("video_list")
    object VideoPlayer : Screen("video_player/{videoId}")
    object FullPlayer : Screen("full_player/{videoId}")
    object SeriesDetail : Screen("series_detail/{seriesId}")
    object VideoDetail : Screen("video_detail/{videoId}/{seriesId}")
    object Login : Screen("login")
    object Register : Screen("register")
    object Recover : Screen("recover")
    object Profile : Screen("profile")
}

fun navigateToVideoPlayer(navController: NavController, videoId: Long) {
    navController.navigate("video_player/$videoId")
}

fun navigateToFullPlayer(navController: NavController, videoId: Long) {
    navController.navigate("full_player/$videoId")
}

fun navigateToSeriesDetail(navController: NavController, seriesId: Long) {
    navController.navigate("series_detail/$seriesId")
}

fun navigateToVideoDetail(navController: NavController, videoId: Long, seriesId: Long) {
    navController.navigate("video_detail/$videoId/$seriesId")
}

fun navigateToProfile(navController: NavController) {
    navController.navigate(Screen.Profile.route)
}