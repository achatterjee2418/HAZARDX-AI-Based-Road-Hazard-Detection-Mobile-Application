package com.example.hazardx.ai

object ModelConfig {

    const val MODEL_INPUT_SIZE = 640

    // Classes actually used by the app
    val ALLOWED_CLASS_IDS = setOf(
        0,  // fallen_tree
        1,  // pothole
        2,  // sinkhole
        3,  // cement_mixer
        6,  // open_manhole
        8,  // animals
        9,  // debris
        10  // heavy_vehicle
    )

    // Exact class names from the trained 11-class model
    val CLASS_NAMES = mapOf(
        0 to "fallen_tree",
        1 to "pothole",
        2 to "sinkhole",
        3 to "cement_mixer",
        4 to "accident_vehicle",
        5 to "fog",
        6 to "open_manhole",
        7 to "pedestrian",
        8 to "animals",
        9 to "debris",
        10 to "heavy_vehicle"
    )
}
