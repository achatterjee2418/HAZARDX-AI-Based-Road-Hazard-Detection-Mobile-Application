package com.example.hazardx

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.navigation.NavHostController
import kotlinx.coroutines.delay

@Composable
fun SplashScreen(
    navController: NavHostController
) {

    // =========================================================
    // MOVE TO HOME SCREEN AFTER 3 SECONDS
    // =========================================================

    LaunchedEffect(Unit) {
        delay(3000)

        navController.navigate(Screen.SignIn.route) {
            popUpTo(Screen.Splash.route) {
                inclusive = true
            }
        }
    }

    // =========================================================
    // SPLASH SCREEN
    // =========================================================

    Box(
        modifier = Modifier.fillMaxSize()
    ) {

        // =====================================================
        // ROAD HAZARD BACKGROUND IMAGE
        // =====================================================

        Image(
            painter = painterResource(
                id = R.drawable.hazardx_road_background
            ),
            contentDescription = "HazardX road hazard background",
            modifier = Modifier.fillMaxSize(),
            contentScale = ContentScale.Crop
        )

        // =====================================================
        // HAZARDX GRADIENT OVERLAY
        // =====================================================

        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        colorStops = arrayOf(

                            // Deep Navy
                            0.00f to Color(0xFF0E1B48).copy(
                                alpha = 0.65f
                            ),

                            // Slate Blue
                            0.20f to Color(0xFF27425D).copy(
                                alpha = 0.35f
                            ),

                            // Powder Blue
                            0.40f to Color(0xFF87A7D0).copy(
                                alpha = 0.18f
                            ),

                            // Soft Pink
                            0.58f to Color(0xFFE2CAD8).copy(
                                alpha = 0.15f
                            ),

                            // Dusty Mauve
                            0.75f to Color(0xFFC18DB4).copy(
                                alpha = 0.25f
                            ),

                            // Deep Charcoal
                            1.00f to Color(0xFF0E1F2F).copy(
                                alpha = 0.65f
                            )
                        )
                    )
                )
        )
    }
}