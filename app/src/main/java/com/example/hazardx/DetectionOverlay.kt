
package com.example.hazardx

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.nativeCanvas
import com.example.hazardx.ai.DetectionResult

@Composable
fun DetectionOverlay(
    detections: List<DetectionResult>,
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier.fillMaxSize()) {
        detections.forEach { detection ->
            val frameWidth = detection.frameWidth.toFloat()
            val frameHeight = detection.frameHeight.toFloat()

            if (frameWidth <= 0f || frameHeight <= 0f) {
                return@forEach
            }

            // Match PreviewView's FILL_CENTER scaling and center crop.
            val scale = maxOf(
                size.width / frameWidth,
                size.height / frameHeight
            )

            val offsetX = (size.width - frameWidth * scale) / 2f
            val offsetY = (size.height - frameHeight * scale) / 2f

            val left = detection.left * scale + offsetX
            val top = detection.top * scale + offsetY
            val right = detection.right * scale + offsetX
            val bottom = detection.bottom * scale + offsetY

            if (
                right <= left ||
                bottom <= top ||
                right <= 0f ||
                bottom <= 0f ||
                left >= size.width ||
                top >= size.height
            ) {
                return@forEach
            }

            val clippedLeft = left.coerceIn(0f, size.width)
            val clippedTop = top.coerceIn(0f, size.height)
            val clippedRight = right.coerceIn(0f, size.width)
            val clippedBottom = bottom.coerceIn(0f, size.height)

            if (clippedRight <= clippedLeft || clippedBottom <= clippedTop) {
                return@forEach
            }

            drawRect(
                color = Color(0xFF39FF14),
                topLeft = Offset(clippedLeft, clippedTop),
                size = Size(
                    clippedRight - clippedLeft,
                    clippedBottom - clippedTop
                ),
                style = Stroke(width = 4f)
            )

            val label = "${detection.className.replace('_', ' ')} ${
                (detection.confidence * 100).toInt()
            }%"

            drawContext.canvas.nativeCanvas.drawText(
                label,
                clippedLeft,
                (clippedTop - 8f).coerceAtLeast(28f),
                android.graphics.Paint().apply {
                    color = android.graphics.Color.WHITE
                    textSize = 36f
                    isAntiAlias = true
                    typeface = android.graphics.Typeface.DEFAULT_BOLD
                    setShadowLayer(
                        4f,
                        1f,
                        1f,
                        android.graphics.Color.BLACK
                    )
                }
            )
        }
    }
}
