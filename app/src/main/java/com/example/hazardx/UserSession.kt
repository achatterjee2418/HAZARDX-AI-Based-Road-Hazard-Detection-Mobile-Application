package com.example.hazardx

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue

// In-memory only. Replaced by real storage later.
object UserSession {
    var name by mutableStateOf("")

    val displayName: String
        get() = name.ifBlank { "HazardX User" }

    val initials: String
        get() = name.trim()
            .split(" ")
            .filter { it.isNotEmpty() }
            .take(2)
            .joinToString("") { it.first().uppercase() }
            .ifBlank { "HX" }
}

object AppPreferences {
    var confidenceThreshold by mutableFloatStateOf(0.5f)
    var showBoundingBoxes by mutableStateOf(true)
    var showLabels by mutableStateOf(true)
    var showConfidence by mutableStateOf(true)
    var saveResults by mutableStateOf(true)
    var hapticFeedback by mutableStateOf(true)
}