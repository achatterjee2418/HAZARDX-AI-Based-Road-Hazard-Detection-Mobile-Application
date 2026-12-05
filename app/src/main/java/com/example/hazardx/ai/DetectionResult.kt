package com.example.hazardx.ai

data class DetectionResult(
    val classId: Int,
    val className: String,
    val confidence: Float,
    val left: Float,
    val top: Float,
    val right: Float,
    val bottom: Float,
    val timestamp: Long,

    // Original camera frame information
    val frameWidth: Int,
    val frameHeight: Int,
    val rotationDegrees: Int
)