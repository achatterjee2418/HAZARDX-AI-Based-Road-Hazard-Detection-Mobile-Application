package com.example.hazardx

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavHostController
import com.example.hazardx.ui.theme.DeepNavy
import com.example.hazardx.ui.theme.SoftPink
import kotlin.math.roundToInt

@Composable
fun SettingsScreen(navController: NavHostController) {

    AuthBackground {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(20.dp)
        ) {

            // TOP BAR
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .clip(CircleShape)
                        .background(Color.White.copy(alpha = 0.15f))
                        .border(1.dp, Color.White.copy(alpha = 0.25f), CircleShape)
                        .clickable { navController.popBackStack() },
                    contentAlignment = Alignment.Center
                ) {
                    Text("←", fontSize = 18.sp, color = Color.White)
                }
                Spacer(Modifier.size(12.dp))
                Column {
                    Text(
                        "Settings",
                        fontSize = 19.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                    Text(
                        "Manage app preferences",
                        fontSize = 11.sp,
                        color = Color.White.copy(alpha = 0.7f)
                    )
                }
            }

            Spacer(Modifier.height(24.dp))

            // DETECTION
            SectionTitle("Detection")
            SettingsCard {
                Text(
                    "Confidence threshold: ${(AppPreferences.confidenceThreshold * 100).roundToInt()}%",
                    fontSize = 13.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = DeepNavy
                )
                Text(
                    "Detections below this score are hidden",
                    fontSize = 10.sp,
                    color = DeepNavy.copy(alpha = 0.7f)
                )
                Slider(
                    value = AppPreferences.confidenceThreshold,
                    onValueChange = { AppPreferences.confidenceThreshold = it },
                    valueRange = 0.1f..0.9f,
                    colors = SliderDefaults.colors(
                        thumbColor = DeepNavy,
                        activeTrackColor = DeepNavy,
                        inactiveTrackColor = DeepNavy.copy(alpha = 0.2f)
                    )
                )
                SwitchRow("Show bounding boxes", AppPreferences.showBoundingBoxes) {
                    AppPreferences.showBoundingBoxes = it
                }
                SwitchRow("Show labels", AppPreferences.showLabels) {
                    AppPreferences.showLabels = it
                }
                SwitchRow("Show confidence", AppPreferences.showConfidence) {
                    AppPreferences.showConfidence = it
                }
            }

            Spacer(Modifier.height(20.dp))

            // GENERAL
            SectionTitle("General")
            SettingsCard {
                SwitchRow("Save detection results", AppPreferences.saveResults) {
                    AppPreferences.saveResults = it
                }
                SwitchRow("Haptic feedback", AppPreferences.hapticFeedback) {
                    AppPreferences.hapticFeedback = it
                }
            }

            Spacer(Modifier.height(20.dp))

            // ABOUT
            SectionTitle("About")
            SettingsCard {
                Text(
                    "HazardX",
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    color = DeepNavy
                )
                Text(
                    "Version 1.0.0",
                    fontSize = 11.sp,
                    color = DeepNavy.copy(alpha = 0.7f)
                )
            }

            Spacer(Modifier.height(30.dp))
        }
    }
}

@Composable
private fun SectionTitle(text: String) {
    Text(
        text,
        fontSize = 15.sp,
        fontWeight = FontWeight.Bold,
        color = Color.White,
        modifier = Modifier.padding(bottom = 10.dp)
    )
}

@Composable
private fun SettingsCard(content: @Composable () -> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = SoftPink.copy(alpha = 0.94f))
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            content()
        }
    }
}

@Composable
private fun SwitchRow(label: String, checked: Boolean, onChange: (Boolean) -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(label, fontSize = 13.sp, color = DeepNavy)
        Switch(
            checked = checked,
            onCheckedChange = onChange,
            colors = SwitchDefaults.colors(
                checkedThumbColor = SoftPink,
                checkedTrackColor = DeepNavy,
                uncheckedThumbColor = DeepNavy.copy(alpha = 0.6f),
                uncheckedTrackColor = DeepNavy.copy(alpha = 0.15f)
            )
        )
    }
}