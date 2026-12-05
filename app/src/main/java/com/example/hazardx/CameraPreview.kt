
package com.example.hazardx

import android.util.Log
import androidx.camera.core.CameraSelector
import androidx.camera.core.ImageAnalysis
import androidx.camera.core.Preview
import androidx.camera.core.UseCase
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.camera.view.PreviewView
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.key
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLifecycleOwner
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.ContextCompat
import com.example.hazardx.ai.DetectionResult
import com.example.hazardx.ai.FrameAnalyzer
import com.example.hazardx.ai.HazardDetector
import java.util.concurrent.ExecutorService
import java.util.concurrent.Executors

@Composable
fun CameraPreview(
    modifier: Modifier = Modifier,
    isDetecting: Boolean = true,
    onDetections: (List<DetectionResult>) -> Unit = {}
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current

    key(isDetecting) {
        AndroidView(
            modifier = modifier.fillMaxSize(),
            factory = { ctx ->
                PreviewView(ctx).apply {
                    scaleType = PreviewView.ScaleType.FILL_CENTER
                }
            },
            update = { previewView ->
                val cameraProviderFuture =
                    ProcessCameraProvider.getInstance(context)

                cameraProviderFuture.addListener({
                    var executor: ExecutorService? = null

                    try {
                        val cameraProvider = cameraProviderFuture.get()

                        val preview = Preview.Builder().build().also {
                            it.setSurfaceProvider(previewView.surfaceProvider)
                        }

                        val previewUseCases = mutableListOf<UseCase>(preview)

                        if (isDetecting) {
                            val engine = HazardDetector.initialize(context)

                            val analysis = ImageAnalysis.Builder()
                                .setBackpressureStrategy(
                                    ImageAnalysis.STRATEGY_KEEP_ONLY_LATEST
                                )
                                .build()

                            executor = Executors.newSingleThreadExecutor()

                            analysis.setAnalyzer(
                                executor,
                                FrameAnalyzer(engine) { results ->
                                    ContextCompat.getMainExecutor(context).execute {
                                        onDetections(results)
                                    }
                                }
                            )

                            previewUseCases.add(analysis)
                        }

                        cameraProvider.unbindAll()
                        cameraProvider.bindToLifecycle(
                            lifecycleOwner,
                            CameraSelector.DEFAULT_BACK_CAMERA,
                            *previewUseCases.toTypedArray()
                        )

                        previewView.tag = executor
                    } catch (e: Exception) {
                        executor?.shutdown()
                        Log.e(
                            "HazardXCamera",
                            "Camera setup failed",
                            e
                        )
                    }
                }, ContextCompat.getMainExecutor(context))
            }
        )
    }
}
