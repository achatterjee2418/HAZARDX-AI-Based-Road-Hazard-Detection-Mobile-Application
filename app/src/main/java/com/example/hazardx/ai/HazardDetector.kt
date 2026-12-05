
package com.example.hazardx.ai

import android.content.Context
import ai.onnxruntime.OrtSession

object HazardDetector {
    @Volatile
    private var session: OrtSession? = null

    @Volatile
    private var engine: InferenceEngine? = null

    @Synchronized
    fun initialize(context: Context): InferenceEngine {
        engine?.let { return it }

        val newSession = ModelLoader(context.applicationContext).createSession()

        return try {
            val newEngine = InferenceEngine(newSession)
            session = newSession
            engine = newEngine
            newEngine
        } catch (e: Exception) {
            newSession.close()
            throw e
        }
    }

    @Synchronized
    fun close() {
        engine = null
        session?.close()
        session = null
    }
}
