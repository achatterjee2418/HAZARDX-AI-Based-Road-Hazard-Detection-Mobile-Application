package com.example.hazardx

import android.Manifest
import android.content.pm.PackageManager
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.navigation.NavHostController
import com.example.hazardx.ai.DetectionResult
import com.example.hazardx.ai.HazardDetector
import com.example.hazardx.ui.theme.DeepCharcoal
import com.example.hazardx.ui.theme.DeepNavy
import com.example.hazardx.ui.theme.DustyMauve
import com.example.hazardx.ui.theme.PowderBlue
import com.example.hazardx.ui.theme.SlateBlue
import com.example.hazardx.ui.theme.SoftPink
import java.util.Locale

@Composable
fun LiveDetectionScreen(navController: NavHostController) {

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

    val context = LocalContext.current

    var hasCameraPermission by remember {
        mutableStateOf(
            ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.CAMERA
            ) == PackageManager.PERMISSION_GRANTED
        )
    }

    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        hasCameraPermission = granted
    }

    var isDetecting by remember { mutableStateOf(false) }
    var modelReady by remember { mutableStateOf(false) }
    var modelError by remember { mutableStateOf<String?>(null) }
    var detections by remember {
        mutableStateOf<List<DetectionResult>>(emptyList())
    }

    // Collects this session's detections so they can be saved to History
    val recorder = remember { LiveSessionRecorder() }
    var savedNote by remember { mutableStateOf(false) }

    DisposableEffect(Unit) {
        onDispose {
            // Leaving the screen while scanning also saves the session
            recorder.finish(context)
            HazardDetector.close()
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(hazardGradient)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(20.dp)
        ) {

            // TOP BAR
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .clip(CircleShape)
                        .background(Color.White.copy(alpha = 0.15f))
                        .border(
                            1.dp,
                            Color.White.copy(alpha = 0.25f),
                            CircleShape
                        )
                        .clickable {
                            navController.popBackStack()
                        },
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "←",
                        fontSize = 18.sp,
                        color = Color.White
                    )
                }

                Spacer(modifier = Modifier.width(12.dp))

                Text(
                    text = "Live Detection",
                    fontSize = 19.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.White
                )
            }

            Spacer(modifier = Modifier.height(20.dp))

            // CAMERA PREVIEW + BOUNDING BOX OVERLAY
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .clip(RoundedCornerShape(24.dp))
                    .background(DeepNavy.copy(alpha = 0.85f))
                    .border(
                        1.dp,
                        Color.White.copy(alpha = 0.2f),
                        RoundedCornerShape(24.dp)
                    ),
                contentAlignment = Alignment.Center
            ) {
                if (hasCameraPermission) {

                    // Camera feed is drawn first.
                    CameraPreview(
                        modifier = Modifier.fillMaxSize(),
                        isDetecting = isDetecting,
                        onDetections = { results ->
                            detections = results
                            if (isDetecting) recorder.add(results)
                            modelReady = true
                            modelError = null
                        }
                    )

                    // Draw boxes and labels over the camera feed.
                    DetectionOverlay(
                        detections = detections,
                        modifier = Modifier.fillMaxSize()
                    )

                } else {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = "HazardX needs camera access\nto detect road hazards.",
                            fontSize = 13.sp,
                            textAlign = TextAlign.Center,
                            color = Color.White.copy(alpha = 0.7f)
                        )

                        Spacer(modifier = Modifier.height(16.dp))

                        Button(
                            onClick = {
                                permissionLauncher.launch(
                                    Manifest.permission.CAMERA
                                )
                            },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = SoftPink,
                                contentColor = DeepNavy
                            )
                        ) {
                            Text("Grant Camera Access", fontSize = 12.sp)
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // STATUS ROW
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                StatusChip(
                    label = when {
                        !hasCameraPermission -> "Camera: No access"
                        isDetecting && modelReady -> "Detecting"
                        isDetecting -> "Starting..."
                        else -> "Stopped"
                    }
                )

                StatusChip(
                    label = when {
                        modelError != null -> "Model error"
                        modelReady -> "Model: Connected"
                        else -> "Model: Ready to start"
                    }
                )
            }

            modelError?.let { error ->
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = error,
                    color = Color.White,
                    fontSize = 12.sp
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            // DETECTION RESULTS
            if (detections.isNotEmpty()) {
                Text(
                    text = "Detected hazards",
                    color = Color.White,
                    fontWeight = FontWeight.Bold,
                    fontSize = 15.sp
                )

                Spacer(modifier = Modifier.height(6.dp))

                detections.take(3).forEach { detection ->
                    Text(
                        text = "${detection.className.replace('_', ' ')} — ${
                            String.format(
                                Locale.US,
                                "%.0f%%",
                                detection.confidence * 100
                            )
                        } confidence",
                        color = Color.White,
                        fontSize = 13.sp
                    )
                }

                Spacer(modifier = Modifier.height(10.dp))

            } else if (isDetecting && modelReady) {
                Text(
                    text = "No supported hazards detected in the latest frame.",
                    color = Color.White.copy(alpha = 0.8f),
                    fontSize = 13.sp
                )

                Spacer(modifier = Modifier.height(10.dp))
            }

            if (savedNote) {
                Text(
                    text = "Session saved to History ✓",
                    color = Color.White,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Medium
                )

                Spacer(modifier = Modifier.height(10.dp))
            }

            // START / STOP BUTTON
            Button(
                onClick = {
                    if (!isDetecting) {
                        try {
                            HazardDetector.initialize(context)
                            modelReady = true
                            modelError = null
                            detections = emptyList()
                            savedNote = false
                            recorder.start()
                            isDetecting = true
                        } catch (e: Exception) {
                            modelReady = false
                            modelError =
                                "Could not load model: ${
                                    e.message ?: e.javaClass.simpleName
                                }"
                        }
                    } else {
                        savedNote = recorder.finish(context)
                        isDetecting = false
                        detections = emptyList()
                    }
                },
                enabled = hasCameraPermission,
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
                    text = if (isDetecting) {
                        "STOP DETECTION"
                    } else {
                        "START DETECTION"
                    },
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 0.7.sp
                )
            }
        }
    }
}

@Composable
fun StatusChip(label: String) {
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(10.dp))
            .background(Color.White.copy(alpha = 0.12f))
            .border(
                1.dp,
                Color.White.copy(alpha = 0.2f),
                RoundedCornerShape(10.dp)
            )
            .padding(horizontal = 14.dp, vertical = 8.dp)
    ) {
        Text(
            text = label,
            fontSize = 12.sp,
            fontWeight = FontWeight.Medium,
            color = Color.White.copy(alpha = 0.85f)
        )
    }
}