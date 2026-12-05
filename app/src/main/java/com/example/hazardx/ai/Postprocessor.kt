
package com.example.hazardx.ai

import android.util.Log
import ai.onnxruntime.OnnxTensor
import ai.onnxruntime.OrtSession
import kotlin.math.max
import kotlin.math.min
import kotlin.math.roundToInt

object Postprocessor {

    const val CONFIDENCE_THRESHOLD = 0.25f
    const val IOU_THRESHOLD = 0.30f

    private const val CLASS_COUNT = 11
    private const val EXPECTED_VALUES = 15
    private const val TAG = "PostprocessorDebug"

    private const val POTHOLE_THRESHOLD = 0.15f
    private const val OPEN_MANHOLE_THRESHOLD = 0.50f
    private const val CEMENT_MIXER_THRESHOLD = 0.60f
    private const val DEBRIS_THRESHOLD = 0.40f
    private const val ANIMALS_THRESHOLD = 0.35f
    private const val HEAVY_VEHICLE_THRESHOLD = 0.30f

    fun process(
        result: OrtSession.Result,
        frameWidth: Int,
        frameHeight: Int,
        rotationDegrees: Int = 0,
        timestamp: Long = System.currentTimeMillis(),
        confidenceThreshold: Float = CONFIDENCE_THRESHOLD
    ): List<DetectionResult> {

        if (frameWidth <= 0 || frameHeight <= 0) return emptyList()

        val tensor = result.get(0) as? OnnxTensor ?: return emptyList()
        val output = tensor.value as? Array<*> ?: return emptyList()
        val batch = output.firstOrNull() as? Array<*> ?: return emptyList()
        val channels = batch.filterIsInstance<FloatArray>()

        if (channels.isEmpty()) return emptyList()

        val predictions: List<FloatArray> = when {
            channels.size == EXPECTED_VALUES &&
                    channels.all { it.size == channels[0].size } -> {
                List(channels[0].size) { index ->
                    FloatArray(EXPECTED_VALUES) { channel ->
                        channels[channel][index]
                    }
                }
            }

            channels.all { it.size == EXPECTED_VALUES } -> channels

            else -> return emptyList()
        }

        val baseThreshold = confidenceThreshold.coerceIn(0f, 1f)
        val modelSize = ModelConfig.MODEL_INPUT_SIZE

        val scale = min(
            modelSize.toFloat() / frameWidth,
            modelSize.toFloat() / frameHeight
        )

        val resizedWidth = (frameWidth * scale).roundToInt()
        val resizedHeight = (frameHeight * scale).roundToInt()

        val paddingX = (modelSize - resizedWidth) / 2f
        val paddingY = (modelSize - resizedHeight) / 2f

        val scaleX = resizedWidth.toFloat() / frameWidth
        val scaleY = resizedHeight.toFloat() / frameHeight

        val candidates = mutableListOf<DetectionResult>()

        for (row in predictions) {
            if (row.size != EXPECTED_VALUES) continue

            val centerX = row[0]
            val centerY = row[1]
            val boxWidth = row[2]
            val boxHeight = row[3]

            if (
                !centerX.isFinite() ||
                !centerY.isFinite() ||
                !boxWidth.isFinite() ||
                !boxHeight.isFinite() ||
                boxWidth <= 0f ||
                boxHeight <= 0f
            ) continue

            var bestClassId = -1
            var bestConfidence = 0f

            for (classId in 0 until CLASS_COUNT) {
                val score = row[4 + classId]

                if (score.isFinite() && score > bestConfidence) {
                    bestConfidence = score
                    bestClassId = classId
                }
            }

            if (bestClassId < 0) continue
            if (bestClassId !in ModelConfig.ALLOWED_CLASS_IDS) continue

            val requiredThreshold = when (bestClassId) {
                1 -> min(baseThreshold, POTHOLE_THRESHOLD)
                6 -> max(baseThreshold, OPEN_MANHOLE_THRESHOLD)
                3 -> max(baseThreshold, CEMENT_MIXER_THRESHOLD)
                9 -> max(baseThreshold, DEBRIS_THRESHOLD)
                8 -> max(baseThreshold, ANIMALS_THRESHOLD)
                10 -> max(baseThreshold, HEAVY_VEHICLE_THRESHOLD)
                else -> baseThreshold
            }

            if (bestConfidence < requiredThreshold) continue

            val left = (
                    (centerX - boxWidth / 2f - paddingX) / scaleX
                    ).coerceIn(0f, frameWidth.toFloat())

            val top = (
                    (centerY - boxHeight / 2f - paddingY) / scaleY
                    ).coerceIn(0f, frameHeight.toFloat())

            val right = (
                    (centerX + boxWidth / 2f - paddingX) / scaleX
                    ).coerceIn(0f, frameWidth.toFloat())

            val bottom = (
                    (centerY + boxHeight / 2f - paddingY) / scaleY
                    ).coerceIn(0f, frameHeight.toFloat())

            if (right <= left || bottom <= top) continue

            val className = ModelConfig.CLASS_NAMES[bestClassId] ?: continue

            Log.d(
                TAG,
                "RAW_TO_FRAME class=$className " +
                        "confidence=$bestConfidence " +
                        "inputFrame=${frameWidth}x${frameHeight} " +
                        "modelSize=${modelSize}x${modelSize} " +
                        "padding=($paddingX,$paddingY) " +
                        "rawBox=(${centerX},${centerY},${boxWidth},${boxHeight}) " +
                        "mappedBox=($left,$top,$right,$bottom)"
            )

            candidates.add(
                DetectionResult(
                    classId = bestClassId,
                    className = className,
                    confidence = bestConfidence.coerceIn(0f, 1f),
                    left = left,
                    top = top,
                    right = right,
                    bottom = bottom,
                    timestamp = timestamp,
                    frameWidth = frameWidth,
                    frameHeight = frameHeight,
                    rotationDegrees = rotationDegrees
                )
            )
        }

        val finalDetections = applyNms(candidates)

        Log.d(
            TAG,
            "FRAME_RESULT input=${frameWidth}x${frameHeight} " +
                    "candidates=${candidates.size} final=${finalDetections.size}"
        )

        return finalDetections
    }

    private fun applyNms(
        detections: List<DetectionResult>
    ): List<DetectionResult> {
        val selected = mutableListOf<DetectionResult>()

        for ((_, classDetections) in detections.groupBy { it.classId }) {
            val remaining = classDetections
                .sortedByDescending { it.confidence }
                .toMutableList()

            while (remaining.isNotEmpty()) {
                val best = remaining.removeAt(0)
                selected.add(best)

                remaining.removeAll { candidate ->
                    calculateIoU(best, candidate) > IOU_THRESHOLD
                }
            }
        }

        return selected
    }

    private fun calculateIoU(
        first: DetectionResult,
        second: DetectionResult
    ): Float {
        val intersectionLeft = max(first.left, second.left)
        val intersectionTop = max(first.top, second.top)
        val intersectionRight = min(first.right, second.right)
        val intersectionBottom = min(first.bottom, second.bottom)

        val intersectionWidth = max(0f, intersectionRight - intersectionLeft)
        val intersectionHeight = max(0f, intersectionBottom - intersectionTop)
        val intersectionArea = intersectionWidth * intersectionHeight

        val firstArea =
            max(0f, first.right - first.left) *
                    max(0f, first.bottom - first.top)

        val secondArea =
            max(0f, second.right - second.left) *
                    max(0f, second.bottom - second.top)

        val unionArea = firstArea + secondArea - intersectionArea

        return if (unionArea <= 0f) {
            0f
        } else {
            intersectionArea / unionArea
        }
    }
}
