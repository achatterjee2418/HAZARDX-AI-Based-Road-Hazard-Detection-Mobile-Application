
package com.example.hazardx.ai

import android.content.Context
import ai.onnxruntime.OrtEnvironment
import ai.onnxruntime.OrtSession

class ModelLoader(private val context: Context) {

    private val ortEnvironment = OrtEnvironment.getEnvironment()

    fun createSession(): OrtSession {
        val modelBytes = context.assets.open("best.onnx").use {
            it.readBytes()
        }

        val sessionOptions = OrtSession.SessionOptions()

        return ortEnvironment.createSession(
            modelBytes,
            sessionOptions
        )
    }
}
