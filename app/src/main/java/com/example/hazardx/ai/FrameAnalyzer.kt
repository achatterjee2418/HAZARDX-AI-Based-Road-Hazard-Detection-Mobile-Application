
package com.example.hazardx.ai

import android.graphics.Bitmap
import android.graphics.Matrix
import android.util.Log
import androidx.camera.core.ImageAnalysis
import androidx.camera.core.ImageProxy
import java.util.concurrent.atomic.AtomicBoolean

class FrameAnalyzer(
    private val inferenceEngine: InferenceEngine,
    private val confidenceThreshold: Float = 0.25f,
    private val onResult: (List<DetectionResult>) -> Unit
) : ImageAnalysis.Analyzer {

    companion object {
        private const val TAG = "FrameAnalyzer"
    }

    private val isAnalyzing = AtomicBoolean(false)

    override fun analyze(imageProxy: ImageProxy) {
        if (!isAnalyzing.compareAndSet(false, true)) {
            imageProxy.close()
            return
        }

        var bitmap: Bitmap? = null
        var inferenceBitmap: Bitmap? = null

        try {
            bitmap = imageProxy.toBitmap()

            val rotation = imageProxy.imageInfo.rotationDegrees

            Log.d(
                TAG,
                "Original bitmap: ${bitmap.width}x${bitmap.height}, rotation=$rotation"
            )

            inferenceBitmap = if (rotation != 0) {
                val matrix = Matrix().apply {
                    postRotate(rotation.toFloat())
                }

                Bitmap.createBitmap(
                    bitmap,
                    0,
                    0,
                    bitmap.width,
                    bitmap.height,
                    matrix,
                    true
                )
            } else {
                bitmap
            }

            Log.d(
                TAG,
                "Inference bitmap: ${inferenceBitmap.width}x${inferenceBitmap.height}"
            )

            val inferenceWidth = inferenceBitmap.width
            val inferenceHeight = inferenceBitmap.height

            val detections = inferenceEngine.run(inferenceBitmap).use { result ->
                Postprocessor.process(
                    result = result,
                    frameWidth = inferenceWidth,
                    frameHeight = inferenceHeight,
                    rotationDegrees = 0,
                    confidenceThreshold = confidenceThreshold
                )
            }

            // Convert bounding boxes from the rotated inference bitmap
            // back to the original bitmap coordinate system.
            val originalWidth = bitmap.width.toFloat()
            val originalHeight = bitmap.height.toFloat()

            val mappedDetections = detections.mapNotNull { detection ->
                val left = detection.left
                val top = detection.top
                val right = detection.right
                val bottom = detection.bottom

                val mapped = when (rotation) {
                    90 -> floatArrayOf(
                        top,
                        originalHeight - right,
                        bottom,
                        originalHeight - left
                    )

                    180 -> floatArrayOf(
                        originalWidth - right,
                        originalHeight - bottom,
                        originalWidth - left,
                        originalHeight - top
                    )

                    270 -> floatArrayOf(
                        originalWidth - bottom,
                        left,
                        originalWidth - top,
                        right
                    )

                    else -> floatArrayOf(
                        left,
                        top,
                        right,
                        bottom
                    )
                }

                val mappedLeft = mapped[0].coerceIn(0f, originalWidth)
                val mappedTop = mapped[1].coerceIn(0f, originalHeight)
                val mappedRight = mapped[2].coerceIn(0f, originalWidth)
                val mappedBottom = mapped[3].coerceIn(0f, originalHeight)

                if (mappedRight <= mappedLeft || mappedBottom <= mappedTop) {
                    return@mapNotNull null
                }

                detection.copy(
                    left = mappedLeft,
                    top = mappedTop,
                    right = mappedRight,
                    bottom = mappedBottom,
                    frameWidth = bitmap.width,
                    frameHeight = bitmap.height,
                    rotationDegrees = rotation
                )
            }

            onResult(mappedDetections)

        } catch (exception: Exception) {
            Log.e(TAG, "Frame analysis failed", exception)
            onResult(emptyList())

        } finally {
            inferenceBitmap?.let {
                if (it !== bitmap && !it.isRecycled) {
                    it.recycle()
                }
            }

            bitmap?.let {
                if (!it.isRecycled) {
                    it.recycle()
                }
            }

            imageProxy.close()
            isAnalyzing.set(false)
        }
    }
}
