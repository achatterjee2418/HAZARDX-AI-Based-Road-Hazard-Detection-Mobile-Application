package com.example.hazardx

import android.content.Context
import android.graphics.Bitmap
import android.media.MediaMetadataRetriever
import android.net.Uri
import android.provider.OpenableColumns
import android.widget.MediaController
import android.widget.VideoView
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.navigation.NavHostController
import com.example.hazardx.ai.DetectionResult
import com.example.hazardx.ai.HazardDetector
import com.example.hazardx.ai.Postprocessor
import com.example.hazardx.ui.theme.DeepCharcoal
import com.example.hazardx.ui.theme.DeepNavy
import com.example.hazardx.ui.theme.DustyMauve
import com.example.hazardx.ui.theme.PowderBlue
import com.example.hazardx.ui.theme.SlateBlue
import com.example.hazardx.ui.theme.SoftPink
import kotlinx.coroutines.Deferred
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.async
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.util.Locale
import kotlin.math.max
import kotlin.math.min
import kotlin.math.roundToInt

// =============================================================
// SETTINGS FOR VIDEO ANALYSIS
// =============================================================

// Frames are shrunk to this size (longest side) before detection to save memory.
private const val MAX_FRAME_SIDE = 640

// Safety limit so a very long video does not run for ages.
private const val MAX_FRAMES = 400

// =============================================================
// SMALL DATA HOLDERS
// =============================================================

private data class VideoInfo(
    val name: String,
    val sizeBytes: Long,
    val durationMs: Long,
    val width: Int,
    val height: Int
)

private data class FrameHit(
    val timeMs: Long,
    val detections: List<DetectionResult>
)

private data class VideoSummary(
    val framesAnalyzed: Int,
    val hits: List<FrameHit>,
    val countByClass: Map<String, Int>,
    val bestByClass: Map<String, Float>
)

// =============================================================
// HELPERS
// =============================================================

private fun formatTime(ms: Long): String {
    val totalSeconds = ms / 1000
    return String.format(Locale.US, "%d:%02d", totalSeconds / 60, totalSeconds % 60)
}

private fun formatSize(bytes: Long): String {
    if (bytes <= 0) return "—"
    val mb = bytes / (1024.0 * 1024.0)
    return String.format(Locale.US, "%.1f MB", mb)
}

private fun readVideoInfo(context: Context, uri: Uri): VideoInfo? {
    val retriever = MediaMetadataRetriever()
    return try {
        retriever.setDataSource(context, uri)

        val duration = retriever
            .extractMetadata(MediaMetadataRetriever.METADATA_KEY_DURATION)
            ?.toLongOrNull() ?: 0L
        var width = retriever
            .extractMetadata(MediaMetadataRetriever.METADATA_KEY_VIDEO_WIDTH)
            ?.toIntOrNull() ?: 0
        var height = retriever
            .extractMetadata(MediaMetadataRetriever.METADATA_KEY_VIDEO_HEIGHT)
            ?.toIntOrNull() ?: 0
        val rotation = retriever
            .extractMetadata(MediaMetadataRetriever.METADATA_KEY_VIDEO_ROTATION)
            ?.toIntOrNull() ?: 0

        if (rotation == 90 || rotation == 270) {
            val temp = width
            width = height
            height = temp
        }

        var name = "Selected video"
        var size = 0L
        context.contentResolver.query(uri, null, null, null, null)?.use { cursor ->
            val nameIndex = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME)
            val sizeIndex = cursor.getColumnIndex(OpenableColumns.SIZE)
            if (cursor.moveToFirst()) {
                if (nameIndex >= 0) name = cursor.getString(nameIndex) ?: name
                if (sizeIndex >= 0) size = cursor.getLong(sizeIndex)
            }
        }

        if (duration <= 0L) null else VideoInfo(name, size, duration, width, height)
    } catch (e: Exception) {
        null
    } finally {
        try {
            retriever.release()
        } catch (_: Exception) {
        }
    }
}

private fun grabFrame(retriever: MediaMetadataRetriever, timeMs: Long): Bitmap? {
    val original = retriever.getFrameAtTime(
        timeMs * 1000L,
        MediaMetadataRetriever.OPTION_CLOSEST_SYNC
    ) ?: return null

    val longest = max(original.width, original.height)
    if (longest <= MAX_FRAME_SIDE) return original

    val factor = MAX_FRAME_SIDE.toFloat() / longest
    val scaled = Bitmap.createScaledBitmap(
        original,
        (original.width * factor).roundToInt(),
        (original.height * factor).roundToInt(),
        true
    )
    if (scaled !== original) original.recycle()
    return scaled
}

// -------------------------------------------------------------
// FALSE-ALARM FILTERING (applied AFTER the model, model is untouched)
// -------------------------------------------------------------

// Minimum confidence per hazard for video results. The model is noisy on
// heavy_vehicle / debris / cement_mixer, so those need a higher score.
private val VIDEO_MIN_CONFIDENCE = mapOf(
    "heavy_vehicle" to 0.60f,
    "debris" to 0.55f,
    "cement_mixer" to 0.70f,
    "animals" to 0.50f,
    "open_manhole" to 0.50f,
    "fallen_tree" to 0.40f,
    "sinkhole" to 0.40f,
    "pothole" to 0.25f
)

// Boxes smaller than this share of the frame are ignored (tiny noise boxes).
private const val MIN_BOX_AREA_FRACTION = 0.002f

private fun boxArea(d: DetectionResult): Float =
    max(0f, d.right - d.left) * max(0f, d.bottom - d.top)

private fun intersectionArea(a: DetectionResult, b: DetectionResult): Float {
    val w = min(a.right, b.right) - max(a.left, b.left)
    val h = min(a.bottom, b.bottom) - max(a.top, b.top)
    return if (w <= 0f || h <= 0f) 0f else w * h
}

private fun iou(a: DetectionResult, b: DetectionResult): Float {
    val inter = intersectionArea(a, b)
    val union = boxArea(a) + boxArea(b) - inter
    return if (union <= 0f) 0f else inter / union
}

// Two boxes "claim the same object" if they overlap a lot, or if the
// smaller one sits mostly inside the bigger one.
private fun sameObject(a: DetectionResult, b: DetectionResult): Boolean {
    val inter = intersectionArea(a, b)
    if (inter <= 0f) return false
    val smaller = min(boxArea(a), boxArea(b))
    return iou(a, b) > 0.40f || (smaller > 0f && inter / smaller > 0.70f)
}

private fun refineFrame(
    detections: List<DetectionResult>,
    strict: Boolean
): List<DetectionResult> {
    val bump = if (strict) 0.10f else 0f

    val candidates = detections
        .filter { d ->
            val frameArea = d.frameWidth.toFloat() * d.frameHeight
            val required = (VIDEO_MIN_CONFIDENCE[d.className] ?: 0.40f) + bump
            d.confidence >= required &&
                    frameArea > 0f &&
                    boxArea(d) / frameArea >= MIN_BOX_AREA_FRACTION
        }
        .sortedByDescending { it.confidence }

    // One object = one label: if different classes overlap, keep only the
    // most confident one (fixes "heavy vehicle + debris + cement mixer"
    // all on the same spot).
    val kept = mutableListOf<DetectionResult>()
    for (d in candidates) {
        val clashes = kept.any { it.classId != d.classId && sameObject(it, d) }
        if (!clashes) kept.add(d)
    }
    return kept
}

// Tiny fingerprint of a frame, used to skip frames that are identical to
// the previous one (keyframe extraction can return the same frame twice).
private fun frameSignature(bitmap: Bitmap): IntArray {
    val points = 8
    return IntArray(points * points) { i ->
        val x = ((i % points) + 0.5f) / points * bitmap.width
        val y = ((i / points) + 0.5f) / points * bitmap.height
        bitmap.getPixel(
            x.toInt().coerceIn(0, bitmap.width - 1),
            y.toInt().coerceIn(0, bitmap.height - 1)
        )
    }
}

/**
 * Walks through the video, takes one frame every [stepMs], and runs the
 * existing HazardX model on each one. The model code itself is not changed:
 * this only calls HazardDetector -> InferenceEngine.run -> Postprocessor.process,
 * the same chain the live camera uses.
 *
 * Speed-ups: keyframe-only extraction, 640px frames, duplicate frames
 * skipped, and the next frame is decoded while the current one is analysed.
 */
private suspend fun analyzeVideo(
    context: Context,
    uri: Uri,
    durationMs: Long,
    stepMs: Long,
    strict: Boolean,
    onProgress: (done: Int, total: Int) -> Unit
): VideoSummary = withContext(Dispatchers.Default) {

    val engine = HazardDetector.initialize(context)
    val retriever = MediaMetadataRetriever()

    try {
        retriever.setDataSource(context, uri)

        val times = generateSequence(0L) { it + stepMs }
            .takeWhile { it < durationMs }
            .take(MAX_FRAMES)
            .toList()

        val perFrame = mutableListOf<FrameHit>()   // includes frames with nothing found
        var lastSignature: IntArray? = null

        coroutineScope {
            var pending: Deferred<Bitmap?>? = times.firstOrNull()?.let { first ->
                async(Dispatchers.IO) { grabFrame(retriever, first) }
            }

            for (index in times.indices) {
                ensureActive()

                val timeMs = times[index]
                val frame = pending?.await()

                // Start decoding the next frame while this one is analysed
                pending = if (index + 1 < times.size) {
                    val nextTime = times[index + 1]
                    async(Dispatchers.IO) { grabFrame(retriever, nextTime) }
                } else null

                if (frame != null) {
                    try {
                        val signature = frameSignature(frame)
                        val duplicate = lastSignature?.contentEquals(signature) == true

                        if (!duplicate) {
                            lastSignature = signature
                            val detections = engine.run(frame).use { result ->
                                Postprocessor.process(
                                    result = result,
                                    frameWidth = frame.width,
                                    frameHeight = frame.height,
                                    rotationDegrees = 0,
                                    timestamp = timeMs
                                )
                            }
                            perFrame.add(FrameHit(timeMs, detections))
                        }
                    } finally {
                        if (!frame.isRecycled) frame.recycle()
                    }
                }

                onProgress(index + 1, times.size)
            }
        }

        // 1) remove weak / tiny / conflicting detections
        val refined = perFrame.map { FrameHit(it.timeMs, refineFrame(it.detections, strict)) }

        // 2) strict mode: a hazard must also show up in a neighbouring
        //    analysed frame, which removes one-frame flickers
        val confirmed = if (strict) {
            refined.mapIndexed { i, hit ->
                val neighbours = listOfNotNull(refined.getOrNull(i - 1), refined.getOrNull(i + 1))
                FrameHit(
                    hit.timeMs,
                    hit.detections.filter { d ->
                        neighbours.any { n ->
                            n.detections.any { o -> o.classId == d.classId && iou(o, d) > 0.20f }
                        }
                    }
                )
            }
        } else refined

        val hits = confirmed.filter { it.detections.isNotEmpty() }
        val all = hits.flatMap { it.detections }

        VideoSummary(
            framesAnalyzed = perFrame.size,
            hits = hits,
            countByClass = all.groupingBy { it.className }.eachCount(),
            bestByClass = all.groupBy { it.className }
                .mapValues { entry -> entry.value.maxOf { it.confidence } }
        )
    } finally {
        try {
            retriever.release()
        } catch (_: Exception) {
        }
        HazardDetector.close()
    }
}

// =============================================================
// SCREEN
// =============================================================

@Composable
fun VideoAnalysisScreen(navController: NavHostController) {

    val context = LocalContext.current
    val scope = rememberCoroutineScope()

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

    var videoUri by remember { mutableStateOf<Uri?>(null) }
    var info by remember { mutableStateOf<VideoInfo?>(null) }
    var stepMs by remember { mutableStateOf(1000L) }
    var strict by remember { mutableStateOf(false) }

    var isAnalyzing by remember { mutableStateOf(false) }
    var progressDone by remember { mutableIntStateOf(0) }
    var progressTotal by remember { mutableIntStateOf(0) }
    var progressFraction by remember { mutableFloatStateOf(0f) }

    var summary by remember { mutableStateOf<VideoSummary?>(null) }
    var errorMessage by remember { mutableStateOf<String?>(null) }

    var selectedHit by remember { mutableIntStateOf(0) }
    var frameBitmap by remember { mutableStateOf<Bitmap?>(null) }

    var analysisJob by remember { mutableStateOf<Job?>(null) }

    // Gallery video picker (no storage permission needed)
    val pickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            videoUri = uri
            info = null
            summary = null
            errorMessage = null
            selectedHit = 0
            frameBitmap = null
        }
    }

    fun openPicker() {
        pickerLauncher.launch(
            PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.VideoOnly)
        )
    }

    // Read duration / size / resolution when a video is chosen
    LaunchedEffect(videoUri) {
        val uri = videoUri ?: return@LaunchedEffect
        val loaded = withContext(Dispatchers.IO) { readVideoInfo(context, uri) }
        if (loaded == null) {
            errorMessage = "Unable to process this file. Please select another video."
            videoUri = null
        } else {
            info = loaded
        }
    }

    // Load the frame for the detection moment the user selected
    LaunchedEffect(summary, selectedHit) {
        val result = summary
        val uri = videoUri
        if (result == null || uri == null || result.hits.isEmpty()) {
            frameBitmap = null
            return@LaunchedEffect
        }
        val hit = result.hits.getOrNull(selectedHit) ?: return@LaunchedEffect
        frameBitmap = withContext(Dispatchers.IO) {
            val retriever = MediaMetadataRetriever()
            try {
                retriever.setDataSource(context, uri)
                grabFrame(retriever, hit.timeMs)
            } catch (e: Exception) {
                null
            } finally {
                try {
                    retriever.release()
                } catch (_: Exception) {
                }
            }
        }
    }

    fun startAnalysis() {
        val uri = videoUri ?: return
        val details = info ?: return

        summary = null
        errorMessage = null
        selectedHit = 0
        frameBitmap = null
        progressDone = 0
        progressTotal = 0
        progressFraction = 0f
        isAnalyzing = true

        analysisJob = scope.launch {
            try {
                summary = analyzeVideo(
                    context = context,
                    uri = uri,
                    durationMs = details.durationMs,
                    stepMs = stepMs,
                    strict = strict
                ) { done, total ->
                    progressDone = done
                    progressTotal = total
                    progressFraction = if (total > 0) done.toFloat() / total else 0f
                }
            } catch (e: kotlinx.coroutines.CancellationException) {
                throw e
            } catch (e: Exception) {
                errorMessage =
                    "Detection service unavailable. Please try again.\n(${e.message ?: e.javaClass.simpleName})"
            } finally {
                isAnalyzing = false
            }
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
                .verticalScroll(rememberScrollState())
                .padding(20.dp)
        ) {

            // =================================================
            // TOP BAR
            // =================================================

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
                        .clickable {
                            analysisJob?.cancel()
                            navController.popBackStack()
                        },
                    contentAlignment = Alignment.Center
                ) {
                    Text(text = "←", fontSize = 18.sp, color = Color.White)
                }

                Spacer(modifier = Modifier.width(12.dp))

                Text(
                    text = "Video Analysis",
                    fontSize = 19.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.White
                )
            }

            Spacer(modifier = Modifier.height(20.dp))

            // =================================================
            // STEP 1: NO VIDEO YET
            // =================================================

            if (videoUri == null) {

                VideoCard {
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Box(
                            modifier = Modifier
                                .size(56.dp)
                                .clip(CircleShape)
                                .background(DeepNavy.copy(alpha = 0.10f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(text = "▶", fontSize = 22.sp, color = DeepNavy)
                        }

                        Spacer(modifier = Modifier.height(12.dp))

                        Text(
                            text = "Choose a video from your gallery",
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold,
                            color = DeepNavy
                        )

                        Text(
                            text = "HazardX will scan it frame by frame and list every road hazard it finds.",
                            fontSize = 11.sp,
                            textAlign = TextAlign.Center,
                            color = DeepCharcoal.copy(alpha = 0.70f),
                            modifier = Modifier.padding(top = 4.dp)
                        )

                        Spacer(modifier = Modifier.height(16.dp))

                        PrimaryAction(text = "SELECT VIDEO", onClick = { openPicker() })
                    }
                }
            }

            // =================================================
            // STEP 2: VIDEO CHOSEN (preview + info + settings)
            // =================================================

            val currentUri = videoUri
            if (currentUri != null) {

                // Preview player
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(230.dp)
                        .clip(RoundedCornerShape(20.dp))
                        .background(Color.Black)
                        .border(
                            1.dp,
                            Color.White.copy(alpha = 0.2f),
                            RoundedCornerShape(20.dp)
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    AndroidView(
                        modifier = Modifier.fillMaxSize(),
                        factory = { ctx ->
                            VideoView(ctx).apply {
                                val controller = MediaController(ctx)
                                controller.setAnchorView(this)
                                setMediaController(controller)
                                setVideoURI(currentUri)
                                setOnPreparedListener {
                                    // Show the first frame instead of a black box
                                    seekTo(100)
                                }
                            }
                        }
                    )
                }

                Spacer(modifier = Modifier.height(14.dp))

                // File information
                info?.let { details ->
                    VideoCard {
                        Column {
                            Text(
                                text = details.name,
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Bold,
                                color = DeepNavy
                            )
                            Text(
                                text = "${formatTime(details.durationMs)} min  •  " +
                                        "${details.width}×${details.height}  •  " +
                                        formatSize(details.sizeBytes),
                                fontSize = 11.sp,
                                color = DeepCharcoal.copy(alpha = 0.70f),
                                modifier = Modifier.padding(top = 3.dp)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    // How often to take a frame
                    Text(
                        text = "Scan speed",
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        color = DeepNavy,
                        modifier = Modifier.padding(bottom = 8.dp)
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        listOf(
                            500L to "Every 0.5 s",
                            1000L to "Every 1 s",
                            2000L to "Every 2 s"
                        ).forEach { (value, label) ->
                            val selected = stepMs == value
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(
                                        if (selected) DeepNavy
                                        else SoftPink.copy(alpha = 0.90f)
                                    )
                                    .border(
                                        1.dp,
                                        DeepNavy.copy(alpha = 0.25f),
                                        RoundedCornerShape(12.dp)
                                    )
                                    .clickable(enabled = !isAnalyzing) { stepMs = value }
                                    .padding(vertical = 10.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = label,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = if (selected) SoftPink else DeepNavy
                                )
                            }
                        }
                    }

                    val frameCount = minOf(
                        MAX_FRAMES.toLong(),
                        (details.durationMs + stepMs - 1) / stepMs
                    )
                    Text(
                        text = "About $frameCount frames will be analysed. Faster = quicker, slower = fewer missed hazards.",
                        fontSize = 10.sp,
                        color = Color.White.copy(alpha = 0.8f),
                        modifier = Modifier.padding(top = 8.dp)
                    )

                    Spacer(modifier = Modifier.height(14.dp))

                    Text(
                        text = "Filtering",
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        color = DeepNavy,
                        modifier = Modifier.padding(bottom = 8.dp)
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        listOf(
                            false to "Balanced",
                            true to "Strict (fewer false alarms)"
                        ).forEach { (value, label) ->
                            val selected = strict == value
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(
                                        if (selected) DeepNavy
                                        else SoftPink.copy(alpha = 0.90f)
                                    )
                                    .border(
                                        1.dp,
                                        DeepNavy.copy(alpha = 0.25f),
                                        RoundedCornerShape(12.dp)
                                    )
                                    .clickable(enabled = !isAnalyzing) { strict = value }
                                    .padding(vertical = 10.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = label,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    textAlign = TextAlign.Center,
                                    color = if (selected) SoftPink else DeepNavy
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    // =============================================
                    // ANALYZE / PROGRESS
                    // =============================================

                    if (isAnalyzing) {
                        VideoCard {
                            Column(modifier = Modifier.fillMaxWidth()) {
                                Text(
                                    text = "Analyzing video…",
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = DeepNavy
                                )
                                Text(
                                    text = if (progressTotal > 0)
                                        "Frame $progressDone of $progressTotal"
                                    else "Loading model…",
                                    fontSize = 11.sp,
                                    color = DeepCharcoal.copy(alpha = 0.70f),
                                    modifier = Modifier.padding(top = 3.dp, bottom = 10.dp)
                                )
                                LinearProgressIndicator(
                                    progress = { progressFraction },
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(8.dp)
                                        .clip(RoundedCornerShape(4.dp)),
                                    color = DeepNavy,
                                    trackColor = DeepNavy.copy(alpha = 0.15f)
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(12.dp))

                        OutlinedButton(
                            onClick = { analysisJob?.cancel() },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(50.dp),
                            shape = RoundedCornerShape(15.dp),
                            colors = ButtonDefaults.outlinedButtonColors(
                                contentColor = Color.White
                            )
                        ) {
                            Text("CANCEL", fontSize = 13.sp, fontWeight = FontWeight.Bold)
                        }
                    } else {
                        PrimaryAction(
                            text = if (summary == null) "ANALYZE VIDEO" else "ANALYZE AGAIN",
                            onClick = { startAnalysis() }
                        )

                        Spacer(modifier = Modifier.height(10.dp))

                        OutlinedButton(
                            onClick = { openPicker() },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(50.dp),
                            shape = RoundedCornerShape(15.dp),
                            colors = ButtonDefaults.outlinedButtonColors(
                                contentColor = Color.White
                            )
                        ) {
                            Text(
                                "CHOOSE ANOTHER VIDEO",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }

            // =================================================
            // ERROR
            // =================================================

            errorMessage?.let { message ->
                Spacer(modifier = Modifier.height(14.dp))
                VideoCard {
                    Column(modifier = Modifier.fillMaxWidth()) {
                        Text(
                            text = message,
                            fontSize = 12.sp,
                            color = DeepNavy
                        )
                        if (videoUri == null) {
                            Spacer(modifier = Modifier.height(12.dp))
                            PrimaryAction(text = "SELECT VIDEO", onClick = { openPicker() })
                        }
                    }
                }
            }

            // =================================================
            // RESULTS
            // =================================================

            summary?.let { result ->

                Spacer(modifier = Modifier.height(22.dp))

                Text(
                    text = "Results",
                    fontSize = 17.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.White
                )

                Spacer(modifier = Modifier.height(10.dp))

                if (result.hits.isEmpty()) {
                    VideoCard {
                        Column(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text(
                                text = "No hazards detected",
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Bold,
                                color = DeepNavy
                            )
                            Text(
                                text = "${result.framesAnalyzed} frames were checked.",
                                fontSize = 11.sp,
                                color = DeepCharcoal.copy(alpha = 0.70f),
                                modifier = Modifier.padding(top = 4.dp)
                            )
                        }
                    }
                } else {

                    // Summary numbers
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(9.dp)
                    ) {
                        SummaryTile(
                            modifier = Modifier.weight(1f),
                            value = result.countByClass.values.sum().toString(),
                            label = "Detections"
                        )
                        SummaryTile(
                            modifier = Modifier.weight(1f),
                            value = result.hits.size.toString(),
                            label = "Frames with hazards"
                        )
                        SummaryTile(
                            modifier = Modifier.weight(1f),
                            value = result.framesAnalyzed.toString(),
                            label = "Frames checked"
                        )
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    // Per-hazard breakdown
                    VideoCard {
                        Column(modifier = Modifier.fillMaxWidth()) {
                            Text(
                                text = "Hazards found",
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold,
                                color = DeepNavy,
                                modifier = Modifier.padding(bottom = 6.dp)
                            )
                            result.countByClass.entries
                                .sortedByDescending { it.value }
                                .forEach { (name, count) ->
                                    val best = result.bestByClass[name] ?: 0f
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(vertical = 3.dp),
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Text(
                                            text = name.replace('_', ' ')
                                                .replaceFirstChar { it.uppercase() },
                                            fontSize = 12.sp,
                                            color = DeepNavy
                                        )
                                        Text(
                                            text = "$count × • best ${(best * 100).toInt()}%",
                                            fontSize = 12.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = DeepNavy
                                        )
                                    }
                                }
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    // Timeline of moments with hazards
                    Text(
                        text = "Tap a moment to see it",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White,
                        modifier = Modifier.padding(bottom = 8.dp)
                    )

                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        itemsIndexed(result.hits) { index, hit ->
                            val selected = index == selectedHit
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(
                                        if (selected) DeepNavy
                                        else SoftPink.copy(alpha = 0.92f)
                                    )
                                    .border(
                                        1.dp,
                                        DeepNavy.copy(alpha = 0.25f),
                                        RoundedCornerShape(12.dp)
                                    )
                                    .clickable { selectedHit = index }
                                    .padding(horizontal = 14.dp, vertical = 8.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = formatTime(hit.timeMs),
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = if (selected) SoftPink else DeepNavy
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    // Annotated frame
                    val hit = result.hits.getOrNull(selectedHit)
                    val bitmap = frameBitmap

                    if (hit != null) {
                        if (bitmap != null) {
                            // The box has the same shape as the frame, so the
                            // overlay's boxes line up exactly with the picture.
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .aspectRatio(bitmap.width.toFloat() / bitmap.height)
                                    .clip(RoundedCornerShape(16.dp))
                                    .background(Color.Black)
                            ) {
                                Image(
                                    bitmap = bitmap.asImageBitmap(),
                                    contentDescription = "Frame at ${formatTime(hit.timeMs)}",
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier.fillMaxSize()
                                )
                                DetectionOverlay(
                                    detections = hit.detections,
                                    modifier = Modifier.fillMaxSize()
                                )
                            }
                        } else {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(180.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = "Loading frame…",
                                    fontSize = 12.sp,
                                    color = Color.White.copy(alpha = 0.8f)
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(8.dp))

                        hit.detections.forEach { detection ->
                            Text(
                                text = "${formatTime(hit.timeMs)}  —  " +
                                        "${detection.className.replace('_', ' ')} " +
                                        "(${(detection.confidence * 100).toInt()}% confidence)",
                                fontSize = 12.sp,
                                color = Color.White
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(30.dp))
        }
    }
}

// =============================================================
// SMALL REUSABLE PIECES (private to this file)
// =============================================================

@Composable
private fun VideoCard(content: @Composable () -> Unit) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(18.dp))
            .background(SoftPink.copy(alpha = 0.94f))
            .border(1.dp, DeepNavy.copy(alpha = 0.15f), RoundedCornerShape(18.dp))
            .padding(18.dp)
    ) {
        content()
    }
}

@Composable
private fun PrimaryAction(text: String, onClick: () -> Unit) {
    Button(
        onClick = onClick,
        modifier = Modifier
            .fillMaxWidth()
            .height(55.dp),
        shape = RoundedCornerShape(15.dp),
        colors = ButtonDefaults.buttonColors(
            containerColor = DeepNavy,
            contentColor = SoftPink
        )
    ) {
        Text(
            text = text,
            fontSize = 13.sp,
            fontWeight = FontWeight.Bold,
            letterSpacing = 0.7.sp
        )
    }
}

@Composable
private fun SummaryTile(modifier: Modifier, value: String, label: String) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(16.dp))
            .background(SoftPink.copy(alpha = 0.92f))
            .border(1.dp, DeepNavy.copy(alpha = 0.12f), RoundedCornerShape(16.dp))
            .padding(vertical = 12.dp, horizontal = 4.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = value,
            fontSize = 19.sp,
            fontWeight = FontWeight.Bold,
            color = DeepNavy
        )
        Text(
            text = label,
            fontSize = 9.sp,
            textAlign = TextAlign.Center,
            color = DeepCharcoal.copy(alpha = 0.70f)
        )
    }
}