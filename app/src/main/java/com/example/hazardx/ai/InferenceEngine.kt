
package com.example.hazardx.ai

import ai.onnxruntime.OnnxTensor
import ai.onnxruntime.OrtEnvironment
import ai.onnxruntime.OrtSession
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import androidx.core.graphics.createBitmap
import androidx.core.graphics.get
import androidx.core.graphics.scale
import java.nio.FloatBuffer
import kotlin.math.min
import kotlin.math.roundToInt

class InferenceEngine(
    private val session: OrtSession
) {
    private val environment = OrtEnvironment.getEnvironment()

    fun run(bitmap: Bitmap): OrtSession.Result {
        val inputSize = ModelConfig.MODEL_INPUT_SIZE

        val scaleFactor = min(
            inputSize.toFloat() / bitmap.width,
            inputSize.toFloat() / bitmap.height
        )

        val newWidth = (bitmap.width * scaleFactor).roundToInt()
        val newHeight = (bitmap.height * scaleFactor).roundToInt()

        val resizedBitmap = bitmap.scale(
            newWidth,
            newHeight,
            filter = true
        )

        val letterboxedBitmap = createBitmap(
            inputSize,
            inputSize,
            Bitmap.Config.ARGB_8888
        )

        try {
            val canvas = Canvas(letterboxedBitmap)
            canvas.drawColor(Color.rgb(114, 114, 114))

            val paint = Paint(Paint.ANTI_ALIAS_FLAG)
            val left = (inputSize - newWidth) / 2f
            val top = (inputSize - newHeight) / 2f

            canvas.drawBitmap(resizedBitmap, left, top, paint)

            val floatValues = FloatArray(3 * inputSize * inputSize)
            var index = 0

            for (channel in 0..2) {
                for (y in 0 until inputSize) {
                    for (x in 0 until inputSize) {
                        val pixel = letterboxedBitmap[x, y]

                        val value = when (channel) {
                            0 -> (pixel shr 16 and 0xFF) / 255.0f
                            1 -> (pixel shr 8 and 0xFF) / 255.0f
                            else -> (pixel and 0xFF) / 255.0f
                        }

                        floatValues[index++] = value
                    }
                }
            }

            val inputName = session.inputNames.first()

            return OnnxTensor.createTensor(
                environment,
                FloatBuffer.wrap(floatValues),
                longArrayOf(
                    1,
                    3,
                    inputSize.toLong(),
                    inputSize.toLong()
                )
            ).use { inputTensor ->
                session.run(mapOf(inputName to inputTensor))
            }
        } finally {
            if (resizedBitmap !== bitmap && !resizedBitmap.isRecycled) {
                resizedBitmap.recycle()
            }

            if (!letterboxedBitmap.isRecycled) {
                letterboxedBitmap.recycle()
            }
        }
    }
}
