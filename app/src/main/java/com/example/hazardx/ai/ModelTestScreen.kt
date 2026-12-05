
package com.example.hazardx.ai

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

@Composable
fun ModelTestScreen() {

    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    var status by remember {
        mutableStateOf("Model has not been tested yet")
    }

    var loading by remember {
        mutableStateOf(false)
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {

        Text(
            text = "HazardX ML Model Test",
            style = MaterialTheme.typography.headlineSmall
        )

        Text(
            text = status,
            modifier = Modifier.padding(vertical = 20.dp)
        )

        if (loading) {
            CircularProgressIndicator()
        } else {
            Button(
                onClick = {
                    loading = true
                    status = "Loading model..."

                    scope.launch {
                        try {
                            val result = withContext(Dispatchers.IO) {
                                val session =
                                    ModelLoader(context).createSession()

                                try {
                                    """
                                    Model loaded successfully!

                                    Inputs:
                                    ${session.inputNames}

                                    Outputs:
                                    ${session.outputNames}
                                    """.trimIndent()
                                } finally {
                                    session.close()
                                }
                            }

                            status = result

                        } catch (e: Exception) {
                            status = "Model loading failed:\n" +
                                    (e.message ?: e.javaClass.simpleName)
                        } finally {
                            loading = false
                        }
                    }
                }
            ) {
                Text("Test Model")
            }
        }
    }
}
