package com.example.dramaapp.ui.navigation

import androidx.navigation.NavController

sealed class Screen(val route: String) {
    object VideoList : Screen("video_list")
    object VideoPlayer : Screen("video_player/{videoId}")
    object Login : Screen("login")
    object Register : Screen("register")
    object Recover : Screen("recover")
}

fun navigateToVideoPlayer(navController: NavController, videoId: Long) {
    navController.navigate("video_player/$videoId")
}
