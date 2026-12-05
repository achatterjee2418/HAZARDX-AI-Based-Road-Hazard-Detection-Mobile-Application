package com.example.hazardx

sealed class Screen(val route: String) {

    object Splash : Screen("splash")

    object Home : Screen("home")

    object Profile : Screen("profile")

    object LiveDetection : Screen("live_detection")

    object ImageAnalysis : Screen("image_analysis")

    object VideoAnalysis : Screen("video_analysis")

    object Result : Screen("result")

    object History : Screen("history")

    object Analytics : Screen("analytics")

    object ModelInfo : Screen("model_info")

    object Settings : Screen("settings")

    object SignIn : Screen("sign_in")
    object SignUp : Screen("sign_up")
}