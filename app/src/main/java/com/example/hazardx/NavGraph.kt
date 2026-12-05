package com.example.hazardx

import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable

@Composable
fun HazardXNavGraph(navController: NavHostController) {

    NavHost(
        navController = navController,
        startDestination = Screen.Splash.route
    ) {

        // =====================================================
        // SPLASH SCREEN
        // =====================================================

        composable(Screen.Splash.route) {
            SplashScreen(
                navController = navController
            )
        }

        // =====================================================
        // HOME SCREEN
        // =====================================================

        composable(Screen.Home.route) {
            HomeScreen(
                navController = navController
            )
        }

        // =====================================================
        // PROFILE SCREEN
        // =====================================================

        composable(Screen.Profile.route) {
            ProfileScreen(
                navController = navController
            )
        }

        // =====================================================
        // LIVE DETECTION
        // =====================================================

        composable(Screen.LiveDetection.route) {
            LiveDetectionScreen(
                navController = navController
            )
        }

        // =====================================================
        // IMAGE ANALYSIS
        // =====================================================

        composable(Screen.ImageAnalysis.route) {
            Text("Image Analysis Screen")
        }

        // =====================================================
        // VIDEO ANALYSIS
        // =====================================================

        composable(Screen.VideoAnalysis.route) {
            VideoAnalysisScreen(
                navController = navController
            )
        }

        // =====================================================
        // RESULT
        // =====================================================

        composable(Screen.Result.route) {
            Text("Result Screen")
        }

        // =====================================================
        // HISTORY
        // =====================================================

        composable(Screen.History.route) {
            HistoryScreen(
                navController = navController
            )
        }

        // =====================================================
        // ANALYTICS
        // =====================================================

        composable(Screen.Analytics.route) {
            Text("Analytics Screen")
        }

        // =====================================================
        // MODEL INFO
        // =====================================================

        composable(Screen.ModelInfo.route) {
            Text("Model Information Screen")
        }

        // =====================================================
        // SETTINGS
        // =====================================================

        composable(Screen.Settings.route) {
            SettingsScreen(navController = navController)
        }

        composable(Screen.SignIn.route) {
            SignInScreen(navController = navController)
        }
        composable(Screen.SignUp.route) {
            SignUpScreen(navController = navController)
        }
    }
}