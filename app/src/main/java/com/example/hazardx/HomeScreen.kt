package com.example.hazardx

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavHostController
import com.example.hazardx.ui.theme.DeepCharcoal
import com.example.hazardx.ui.theme.DeepNavy
import com.example.hazardx.ui.theme.DustyMauve
import com.example.hazardx.ui.theme.PowderBlue
import com.example.hazardx.ui.theme.SlateBlue
import com.example.hazardx.ui.theme.SoftPink


@Composable
fun HomeScreen(navController: NavHostController) {

    // =========================================================
    // BACKGROUND GRADIENT
    // =========================================================

    val hazardGradient = Brush.verticalGradient(
        colorStops = arrayOf(
            0.00f to DeepNavy,
            0.20f to SlateBlue,
            0.40f to PowderBlue,
            0.58f to SoftPink,
            0.75f to DustyMauve,
            1.00f to DeepCharcoal
        )
    )

    // =========================================================
    // SCROLL STATE
    // =========================================================

    val scrollState = rememberScrollState()

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(hazardGradient)
    ) {

        // =====================================================
        // SCROLLABLE CONTENT
        // =====================================================

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(scrollState)
                .padding(
                    start = 20.dp,
                    end = 20.dp,
                    top = 22.dp,
                    bottom = 80.dp
                )
        ) {

            // =================================================
            // HEADER
            // =================================================

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {

                Column(
                    modifier = Modifier.weight(1f)
                ) {

                    Text(
                        text = "HazardX",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 1.5.sp,
                        color = Color.White.copy(alpha = 0.80f)
                    )

                    Text(
                        text = "Welcome back 👋",
                        fontSize = 25.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White,
                        modifier = Modifier.padding(top = 4.dp)
                    )

                    Text(
                        text = "AI-powered road safety at your fingertips",
                        fontSize = 12.sp,
                        color = Color.White.copy(alpha = 0.75f),
                        modifier = Modifier.padding(top = 4.dp)
                    )
                }

                // =================================================
                // HAZARDX PROFILE
                // =================================================

                Box(
                    modifier = Modifier
                        .size(44.dp)
                        .clip(CircleShape)
                        .background(
                            Color.White.copy(alpha = 0.12f)
                        )
                        .border(
                            width = 1.dp,
                            color = Color.White.copy(alpha = 0.25f),
                            shape = CircleShape
                        )
                        .clickable {
                            navController.navigate(Screen.Profile.route)
                        },
                    contentAlignment = Alignment.Center
                ) {

                    Text(
                        text = "HX",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = SoftPink
                    )
                }
            }


            Spacer(
                modifier = Modifier.height(22.dp)
            )


            // =================================================
            // LIVE DETECTION CARD
            // =================================================

            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(
                    containerColor = DeepNavy.copy(alpha = 0.94f)
                ),
                elevation = CardDefaults.cardElevation(
                    defaultElevation = 8.dp
                )
            ) {

                Column(
                    modifier = Modifier.padding(22.dp)
                ) {

                    Row(
                        verticalAlignment = Alignment.CenterVertically
                    ) {

                        // Detection icon
                        Box(
                            modifier = Modifier
                                .size(48.dp)
                                .clip(CircleShape)
                                .background(
                                    DustyMauve.copy(alpha = 0.28f)
                                ),
                            contentAlignment = Alignment.Center
                        ) {

                            Text(
                                text = "⌖",
                                fontSize = 27.sp,
                                color = SoftPink
                            )
                        }

                        Spacer(
                            modifier = Modifier.size(13.dp)
                        )

                        Column {

                            Text(
                                text = "Live Detection",
                                fontSize = 19.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color.White
                            )

                            Text(
                                text = "Detect road hazards in real time",
                                fontSize = 11.sp,
                                color = Color.White.copy(alpha = 0.70f),
                                modifier = Modifier.padding(top = 3.dp)
                            )
                        }
                    }

                    Spacer(
                        modifier = Modifier.height(20.dp)
                    )

                    Button(
                        onClick = {
                            navController.navigate(
                                Screen.LiveDetection.route
                            )
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(55.dp),
                        shape = RoundedCornerShape(15.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = SoftPink,
                            contentColor = DeepNavy
                        )
                    ) {

                        Text(
                            text = "START LIVE DETECTION  →",
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 0.7.sp
                        )
                    }
                }
            }


            Spacer(
                modifier = Modifier.height(22.dp)
            )


            // =================================================
            // QUICK ANALYSIS
            // =================================================

            Text(
                text = "Quick Analysis",
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold,
                color = DeepNavy,
                modifier = Modifier.padding(bottom = 10.dp)
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {

                QuickAnalysisCard(
                    modifier = Modifier.weight(1f),
                    icon = "▣",
                    title = "Image",
                    subtitle = "Analyze photo",
                    onClick = {
                        navController.navigate(
                            Screen.ImageAnalysis.route
                        )
                    }
                )

                QuickAnalysisCard(
                    modifier = Modifier.weight(1f),
                    icon = "▶",
                    title = "Video",
                    subtitle = "Analyze video",
                    onClick = {
                        navController.navigate(
                            Screen.VideoAnalysis.route
                        )
                    }
                )
            }


            Spacer(
                modifier = Modifier.height(22.dp)
            )


            // =================================================
            // TODAY'S ACTIVITY
            // =================================================

            Text(
                text = "Today's Activity",
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold,
                color = DeepNavy,
                modifier = Modifier.padding(bottom = 10.dp)
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(9.dp)
            ) {

                ActivityCard(
                    modifier = Modifier.weight(1f),
                    value = "0",
                    label = "Hazards"
                )

                ActivityCard(
                    modifier = Modifier.weight(1f),
                    value = "0",
                    label = "Trips"
                )

                ActivityCard(
                    modifier = Modifier.weight(1f),
                    value = "0 km",
                    label = "Distance"
                )
            }


            Spacer(
                modifier = Modifier.height(24.dp)
            )


            // =================================================
            // RECENT DETECTION HEADER
            // =================================================

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {

                Text(
                    text = "Recent Detection",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    color = DeepNavy
                )

                Text(
                    text = "View all →",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Medium,
                    color = DeepNavy.copy(alpha = 0.70f)
                )
            }


            Spacer(
                modifier = Modifier.height(10.dp)
            )


            // =================================================
            // EMPTY DETECTION CARD
            // =================================================

            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(
                    containerColor = SoftPink.copy(alpha = 0.94f)
                ),
                border = BorderStroke(
                    1.dp,
                    DeepNavy.copy(alpha = 0.15f)
                ),
                elevation = CardDefaults.cardElevation(
                    defaultElevation = 3.dp
                )
            ) {

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(20.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {

                    Box(
                        modifier = Modifier
                            .size(48.dp)
                            .clip(CircleShape)
                            .background(
                                DeepNavy.copy(alpha = 0.10f)
                            ),
                        contentAlignment = Alignment.Center
                    ) {

                        Text(
                            text = "✓",
                            fontSize = 22.sp,
                            fontWeight = FontWeight.Bold,
                            color = DeepNavy
                        )
                    }

                    Spacer(
                        modifier = Modifier.height(10.dp)
                    )

                    Text(
                        text = "No detections yet",
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        color = DeepNavy
                    )

                    Text(
                        text = "Start a live scan to detect road hazards.",
                        fontSize = 11.sp,
                        color = DeepCharcoal.copy(alpha = 0.70f),
                        textAlign = TextAlign.Center,
                        modifier = Modifier.padding(top = 4.dp)
                    )
                }
            }


            Spacer(
                modifier = Modifier.height(24.dp)
            )


            // =================================================
            // EXPLORE HAZARDX
            // =================================================

            Text(
                text = "Explore HazardX",
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold,
                color = DeepNavy,
                modifier = Modifier.padding(bottom = 10.dp)
            )


            // =================================================
            // HISTORY + ANALYTICS
            // =================================================

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {

                SmallNavigationButton(
                    modifier = Modifier.weight(1f),
                    text = "History",
                    icon = "◷",
                    onClick = {
                        navController.navigate(
                            Screen.History.route
                        )
                    }
                )

                SmallNavigationButton(
                    modifier = Modifier.weight(1f),
                    text = "Analytics",
                    icon = "▥",
                    onClick = {
                        navController.navigate(
                            Screen.Analytics.route
                        )
                    }
                )
            }


            Spacer(
                modifier = Modifier.height(8.dp)
            )


            // =================================================
            // MODEL INFO + SETTINGS
            // =================================================

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {

                SmallNavigationButton(
                    modifier = Modifier.weight(1f),
                    text = "Model Info",
                    icon = "◆",
                    onClick = {
                        navController.navigate(
                            Screen.ModelInfo.route
                        )
                    }
                )

                SmallNavigationButton(
                    modifier = Modifier.weight(1f),
                    text = "Settings",
                    icon = "⚙",
                    onClick = {
                        navController.navigate(
                            Screen.Settings.route
                        )
                    }
                )
            }


            Spacer(
                modifier = Modifier.height(28.dp)
            )


            // =================================================
            // FOOTER
            // =================================================

            Text(
                text = "SAFER ROADS  •  SMARTER TOMORROW",
                modifier = Modifier.fillMaxWidth(),
                textAlign = TextAlign.Center,
                fontSize = 9.sp,
                letterSpacing = 2.sp,
                color = Color.White.copy(alpha = 0.55f)
            )


            // Extra bottom space so the last content
            // can comfortably scroll above the system bar
            Spacer(
                modifier = Modifier.height(30.dp)
            )
        }
    }
}


// =============================================================
// QUICK ANALYSIS CARD
// =============================================================

@Composable
fun QuickAnalysisCard(
    modifier: Modifier,
    icon: String,
    title: String,
    subtitle: String,
    onClick: () -> Unit
) {

    OutlinedButton(
        onClick = onClick,
        modifier = modifier.height(110.dp),
        shape = RoundedCornerShape(18.dp),
        border = BorderStroke(
            1.dp,
            DeepNavy.copy(alpha = 0.18f)
        ),
        colors = ButtonDefaults.outlinedButtonColors(
            containerColor = SoftPink.copy(alpha = 0.94f),
            contentColor = DeepNavy
        )
    ) {

        Column(
            horizontalAlignment = Alignment.CenterHorizontally
        ) {

            Box(
                modifier = Modifier
                    .size(34.dp)
                    .clip(CircleShape)
                    .background(
                        DeepNavy.copy(alpha = 0.10f)
                    ),
                contentAlignment = Alignment.Center
            ) {

                Text(
                    text = icon,
                    fontSize = 16.sp,
                    color = DeepNavy
                )
            }

            Spacer(
                modifier = Modifier.height(6.dp)
            )

            Text(
                text = title,
                fontSize = 13.sp,
                fontWeight = FontWeight.Bold,
                color = DeepNavy
            )

            Text(
                text = subtitle,
                fontSize = 9.sp,
                color = DeepCharcoal.copy(alpha = 0.70f)
            )
        }
    }
}


// =============================================================
// ACTIVITY CARD
// =============================================================

@Composable
fun ActivityCard(
    modifier: Modifier,
    value: String,
    label: String
) {

    Card(
        modifier = modifier,
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = SoftPink.copy(alpha = 0.92f)
        ),
        border = BorderStroke(
            1.dp,
            DeepNavy.copy(alpha = 0.12f)
        ),
        elevation = CardDefaults.cardElevation(
            defaultElevation = 2.dp
        )
    ) {

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(
                    vertical = 12.dp,
                    horizontal = 4.dp
                ),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {

            Text(
                text = when (label) {
                    "Hazards" -> "⚠"
                    "Trips" -> "◉"
                    "Distance" -> "↗"
                    else -> "•"
                },
                fontSize = 15.sp,
                color = DeepNavy
            )

            Spacer(
                modifier = Modifier.height(3.dp)
            )

            Text(
                text = value,
                fontSize = 17.sp,
                fontWeight = FontWeight.Bold,
                color = DeepNavy
            )

            Text(
                text = label,
                fontSize = 9.sp,
                color = DeepCharcoal.copy(alpha = 0.70f)
            )
        }
    }
}


// =============================================================
// SMALL NAVIGATION BUTTON
// =============================================================

@Composable
fun SmallNavigationButton(
    modifier: Modifier,
    text: String,
    icon: String,
    onClick: () -> Unit
) {

    OutlinedButton(
        onClick = onClick,
        modifier = modifier.height(48.dp),
        shape = RoundedCornerShape(12.dp),
        border = BorderStroke(
            1.dp,
            DeepNavy.copy(alpha = 0.22f)
        ),
        colors = ButtonDefaults.outlinedButtonColors(
            containerColor = SoftPink.copy(alpha = 0.90f),
            contentColor = DeepNavy
        ),
        contentPadding = PaddingValues(
            horizontal = 12.dp,
            vertical = 8.dp
        )
    ) {

        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {

            Box(
                modifier = Modifier
                    .size(26.dp)
                    .clip(CircleShape)
                    .background(
                        DeepNavy.copy(alpha = 0.10f)
                    ),
                contentAlignment = Alignment.Center
            ) {

                Text(
                    text = icon,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    color = DeepNavy
                )
            }

            Spacer(
                modifier = Modifier.size(7.dp)
            )

            Text(
                text = text,
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                color = DeepNavy
            )
        }
    }
}