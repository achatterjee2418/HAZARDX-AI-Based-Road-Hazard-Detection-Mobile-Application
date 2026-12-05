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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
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
import androidx.navigation.NavHostController
import com.example.hazardx.ui.theme.DeepCharcoal
import com.example.hazardx.ui.theme.DeepNavy
import com.example.hazardx.ui.theme.DustyMauve
import com.example.hazardx.ui.theme.PowderBlue
import com.example.hazardx.ui.theme.SlateBlue
import com.example.hazardx.ui.theme.SoftPink
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

private fun dayLabel(ms: Long): String {
    val dayFormat = SimpleDateFormat("yyyyMMdd", Locale.getDefault())
    val day = dayFormat.format(Date(ms))
    val today = dayFormat.format(Date())
    val yesterday = dayFormat.format(Date(System.currentTimeMillis() - 24L * 60 * 60 * 1000))
    return when (day) {
        today -> "Today"
        yesterday -> "Yesterday"
        else -> SimpleDateFormat("EEE, d MMM yyyy", Locale.getDefault()).format(Date(ms))
    }
}

private fun timeLabel(ms: Long): String =
    SimpleDateFormat("h:mm a", Locale.getDefault()).format(Date(ms))

private fun durationLabel(startMs: Long, endMs: Long): String {
    val seconds = ((endMs - startMs) / 1000).coerceAtLeast(0)
    return if (seconds < 60) "${seconds}s" else "${seconds / 60}m ${seconds % 60}s"
}

private fun prettyName(name: String): String =
    name.replace('_', ' ').replaceFirstChar { it.uppercase() }

@Composable
fun HistoryScreen(navController: NavHostController) {

    val context = LocalContext.current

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

    var entries by remember { mutableStateOf(HistoryStore.load(context)) }
    var showClearDialog by remember { mutableStateOf(false) }

    if (showClearDialog) {
        AlertDialog(
            onDismissRequest = { showClearDialog = false },
            title = { Text("Clear history?") },
            text = { Text("All saved live detection sessions will be deleted.") },
            confirmButton = {
                TextButton(onClick = {
                    HistoryStore.clear(context)
                    entries = emptyList()
                    showClearDialog = false
                }) { Text("Clear") }
            },
            dismissButton = {
                TextButton(onClick = { showClearDialog = false }) { Text("Cancel") }
            }
        )
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(hazardGradient)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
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
                        .border(1.dp, Color.White.copy(alpha = 0.25f), CircleShape)
                        .clickable { navController.popBackStack() },
                    contentAlignment = Alignment.Center
                ) {
                    Text(text = "←", fontSize = 18.sp, color = Color.White)
                }

                Spacer(modifier = Modifier.width(12.dp))

                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Detection History",
                        fontSize = 19.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                    Text(
                        text = "Live detection sessions",
                        fontSize = 11.sp,
                        color = Color.White.copy(alpha = 0.7f)
                    )
                }

                if (entries.isNotEmpty()) {
                    Text(
                        text = "Clear all",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = SoftPink,
                        modifier = Modifier.clickable { showClearDialog = true }
                    )
                }
            }

            Spacer(modifier = Modifier.height(22.dp))

            if (entries.isEmpty()) {

                // EMPTY STATE
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(18.dp))
                        .background(SoftPink.copy(alpha = 0.94f))
                        .padding(28.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = "No detection history yet.",
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        color = DeepNavy
                    )
                    Text(
                        text = "Start your first live detection.\nSessions where hazards are found are saved here.",
                        fontSize = 11.sp,
                        textAlign = TextAlign.Center,
                        color = DeepCharcoal.copy(alpha = 0.70f),
                        modifier = Modifier.padding(top = 6.dp)
                    )
                }

            } else {

                var lastDay = ""

                entries.forEach { entry ->
                    val day = dayLabel(entry.startMs)
                    if (day != lastDay) {
                        lastDay = day
                        Text(
                            text = day,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.White,
                            modifier = Modifier.padding(top = 6.dp, bottom = 8.dp)
                        )
                    }

                    HistoryCard(
                        entry = entry,
                        onDelete = {
                            HistoryStore.delete(context, entry.id)
                            entries = HistoryStore.load(context)
                        }
                    )

                    Spacer(modifier = Modifier.height(10.dp))
                }
            }

            Spacer(modifier = Modifier.height(24.dp))
        }
    }
}

@Composable
private fun HistoryCard(entry: HistoryEntry, onDelete: () -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(18.dp))
            .background(SoftPink.copy(alpha = 0.94f))
            .border(1.dp, DeepNavy.copy(alpha = 0.15f), RoundedCornerShape(18.dp))
            .padding(16.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "${entry.totalEvents} hazard${if (entry.totalEvents == 1) "" else "s"} detected",
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    color = DeepNavy
                )
                Text(
                    text = "${timeLabel(entry.startMs)}  •  ${durationLabel(entry.startMs, entry.endMs)}",
                    fontSize = 11.sp,
                    color = DeepCharcoal.copy(alpha = 0.70f),
                    modifier = Modifier.padding(top = 2.dp)
                )
            }

            Text(
                text = "✕",
                fontSize = 15.sp,
                color = DeepNavy.copy(alpha = 0.6f),
                modifier = Modifier
                    .clickable { onDelete() }
                    .padding(6.dp)
            )
        }

        Spacer(modifier = Modifier.height(8.dp))

        entry.hazards.forEach { hazard ->
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 2.dp),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = "${prettyName(hazard.className)}  ×${hazard.events}",
                    fontSize = 12.sp,
                    color = DeepNavy
                )
                Text(
                    text = "best ${(hazard.bestConfidence * 100).toInt()}%",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    color = DeepNavy
                )
            }
        }
    }
}