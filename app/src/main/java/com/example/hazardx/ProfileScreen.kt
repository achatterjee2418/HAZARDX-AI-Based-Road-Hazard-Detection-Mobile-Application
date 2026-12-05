package com.example.hazardx

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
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
fun ProfileScreen(
    navController: NavHostController
) {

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


    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(hazardGradient)
    ) {

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(
                    start = 20.dp,
                    end = 20.dp,
                    top = 22.dp,
                    bottom = 30.dp
                )
        ) {

            // =================================================
            // TOP BAR
            // =================================================

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {

                // Back button
                Button(
                    onClick = {
                        navController.popBackStack()
                    },
                    modifier = Modifier.size(44.dp),
                    shape = CircleShape,
                    contentPadding = androidx.compose.foundation.layout.PaddingValues(0.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color.White.copy(alpha = 0.12f),
                        contentColor = Color.White
                    )
                ) {

                    Text(
                        text = "‹",
                        fontSize = 30.sp,
                        fontWeight = FontWeight.Light
                    )
                }


                Spacer(
                    modifier = Modifier.size(14.dp)
                )


                Text(
                    text = "Profile",
                    fontSize = 21.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.White
                )
            }


            Spacer(
                modifier = Modifier.height(28.dp)
            )


            // =================================================
            // PROFILE AVATAR
            // =================================================

            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {

                Box(
                    modifier = Modifier
                        .size(88.dp)
                        .clip(CircleShape)
                        .background(
                            DeepNavy.copy(alpha = 0.92f)
                        )
                        .border(
                            width = 2.dp,
                            color = SoftPink.copy(alpha = 0.75f),
                            shape = CircleShape
                        ),
                    contentAlignment = Alignment.Center
                ) {

                    Text(
                        text = UserSession.initials,
                        fontSize = 25.sp,
                        fontWeight = FontWeight.Bold,
                        color = SoftPink
                    )
                }


                Spacer(
                    modifier = Modifier.height(12.dp)
                )


                Text(
                    text = "HazardX User",
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.White
                )


                Text(
                    text = "AI-powered road safety",
                    fontSize = 12.sp,
                    color = Color.White.copy(alpha = 0.70f),
                    modifier = Modifier.padding(top = 4.dp)
                )
            }


            Spacer(
                modifier = Modifier.height(28.dp)
            )


            // =================================================
            // ACTIVITY SUMMARY
            // =================================================

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {

                ProfileStatCard(
                    modifier = Modifier.weight(1f),
                    value = "0",
                    label = "Detections"
                )

                ProfileStatCard(
                    modifier = Modifier.weight(1f),
                    value = "0",
                    label = "Potholes"
                )

                ProfileStatCard(
                    modifier = Modifier.weight(1f),
                    value = "0",
                    label = "Trips"
                )
            }


            Spacer(
                modifier = Modifier.height(28.dp)
            )


            // =================================================
            // PROFILE OPTIONS
            // =================================================

            ProfileOption(
                icon = "⚙",
                title = "Settings",
                subtitle = "Manage app preferences",
                onClick = {
                    navController.navigate(
                        Screen.Settings.route
                    )
                }
            )


            Spacer(
                modifier = Modifier.height(10.dp)
            )


            ProfileOption(
                icon = "◷",
                title = "Detection History",
                subtitle = "View your previous detections",
                onClick = {
                    navController.navigate(
                        Screen.History.route
                    )
                }
            )


            Spacer(
                modifier = Modifier.height(10.dp)
            )


            ProfileOption(
                icon = "◆",
                title = "Model Information",
                subtitle = "View HazardX detection model",
                onClick = {
                    navController.navigate(
                        Screen.ModelInfo.route
                    )
                }
            )


            Spacer(
                modifier = Modifier.height(10.dp)
            )


            ProfileOption(
                icon = "ⓘ",
                title = "About HazardX",
                subtitle = "About the application",
                onClick = {
                    // About screen can be added later
                }
            )


            Spacer(
                modifier = Modifier.weight(1f)
            )


            // =================================================
            // FOOTER
            // =================================================

            Text(
                text = "SAFER ROADS  •  SMARTER TOMORROW",
                modifier = Modifier.fillMaxWidth(),
                textAlign = androidx.compose.ui.text.style.TextAlign.Center,
                fontSize = 9.sp,
                letterSpacing = 2.sp,
                color = Color.White.copy(alpha = 0.55f)
            )
        }
    }
}


// =============================================================
// PROFILE STAT CARD
// =============================================================

@Composable
fun ProfileStatCard(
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
                    vertical = 14.dp,
                    horizontal = 4.dp
                ),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {

            Text(
                text = value,
                fontSize = 19.sp,
                fontWeight = FontWeight.Bold,
                color = DeepNavy
            )


            Spacer(
                modifier = Modifier.height(3.dp)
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
// PROFILE OPTION
// =============================================================

@Composable
fun ProfileOption(
    icon: String,
    title: String,
    subtitle: String,
    onClick: () -> Unit
) {

    Button(
        onClick = onClick,
        modifier = Modifier
            .fillMaxWidth()
            .height(70.dp),
        shape = RoundedCornerShape(17.dp),
        colors = ButtonDefaults.buttonColors(
            containerColor = SoftPink.copy(alpha = 0.94f),
            contentColor = DeepNavy
        ),
        contentPadding = androidx.compose.foundation.layout.PaddingValues(
            horizontal = 16.dp
        )
    ) {

        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {

            // Icon
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(CircleShape)
                    .background(
                        DeepNavy.copy(alpha = 0.10f)
                    ),
                contentAlignment = Alignment.Center
            ) {

                Text(
                    text = icon,
                    fontSize = 17.sp,
                    color = DeepNavy
                )
            }


            Spacer(
                modifier = Modifier.size(13.dp)
            )


            // Text
            Column(
                modifier = Modifier.weight(1f)
            ) {

                Text(
                    text = title,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    color = DeepNavy
                )


                Text(
                    text = subtitle,
                    fontSize = 10.sp,
                    color = DeepCharcoal.copy(alpha = 0.65f),
                    modifier = Modifier.padding(top = 2.dp)
                )
            }


            // Arrow
            Text(
                text = "›",
                fontSize = 24.sp,
                color = DeepNavy.copy(alpha = 0.60f)
            )
        }
    }
}